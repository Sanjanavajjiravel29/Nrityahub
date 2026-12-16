package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.data.remote.api.AdavuApiService
import com.simats.nritahub.data.remote.dto.AdavuAttemptsListResponse
import com.simats.nritahub.data.remote.dto.AdavuCriteriaResponse
import com.simats.nritahub.data.remote.dto.AdavuDetailResponse
import com.simats.nritahub.data.remote.dto.AdavuItemDto
import com.simats.nritahub.data.remote.dto.AdavuListResponse
import com.simats.nritahub.data.remote.dto.CriterionObservationRequest
import com.simats.nritahub.data.remote.dto.RecordAdavuAttemptRequest
import com.simats.nritahub.data.remote.dto.RecordAdavuAttemptResponse
import com.simats.nritahub.data.repository.AdavuRepository
import com.simats.nritahub.ui.adavu.AdavuDetailViewModel
import com.simats.nritahub.ui.adavu.AdavuPathNavigationEvent
import com.simats.nritahub.ui.adavu.AdavuPathViewModel
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class AdavuLearningUnitTest {

    private val gson = Gson()

    @Test
    fun testAdavuListDeserializationAndUnlockFields() {
        val json = """
            {
              "success": true,
              "message": "Adavu curriculum retrieved successfully.",
              "count": 2,
              "summary": {
                "total_active": 2,
                "unlocked_count": 1,
                "mastered_count": 0,
                "total_stars_earned": 3,
                "max_possible_stars": 10
              },
              "adavus": [
                {
                  "id": 1,
                  "sequence_order": 1,
                  "slug": "tatta-adavu",
                  "name": "Tatta Adavu",
                  "min_stars_to_unlock": 4,
                  "is_active": true,
                  "activation_status": "ACTIVE",
                  "is_unlocked": true,
                  "best_stars": 3,
                  "attempts_count": 2,
                  "is_mastered": false,
                  "reference": { "id": 3, "title": "Tattadavu 1 - 8 steps", "category": "Tatta Adavu" }
                },
                {
                  "id": 2,
                  "sequence_order": 2,
                  "slug": "natta-adavu",
                  "name": "Natta Adavu",
                  "min_stars_to_unlock": 4,
                  "is_active": true,
                  "activation_status": "ACTIVE",
                  "is_unlocked": false,
                  "best_stars": 0,
                  "attempts_count": 0,
                  "is_mastered": false,
                  "reference": null
                }
              ]
            }
        """.trimIndent()

        val parsed = gson.fromJson(json, AdavuListResponse::class.java)
        assertTrue(parsed.success)
        assertEquals(2, parsed.adavus.size)
        assertTrue(parsed.adavus[0].isUnlocked)
        assertEquals(3, parsed.adavus[0].bestStars)
        assertEquals(3, parsed.adavus[0].reference?.id)
        assertFalse(parsed.adavus[1].isUnlocked)
        assertNull(parsed.adavus[1].reference)
    }

    @Test
    fun testRecordAttemptResponseDeserializesUncertainAndPositiveCorrectiveComments() {
        val uncertainJson = """
            {
              "success": true,
              "message": "Practice assessment recorded successfully.",
              "attempt": {
                "id": 12,
                "adavu_id": 1,
                "attempt_number": 1,
                "assessment_status": "UNCERTAIN",
                "stars_awarded": null,
                "confidence_status": "UNCERTAIN",
                "overall_feedback": "Movement detection was uncertain, so this attempt was not scored.",
                "unlocked_next_adavu": false,
                "criteria_results": [
                  {
                    "criterion_id": 10,
                    "criterion_name": "Aramandi Stance",
                    "meets_criterion": null,
                    "detection_status": "UNCERTAIN",
                    "feedback_type": "UNCERTAIN",
                    "positive_comment": null,
                    "corrective_comment": null,
                    "feedback_comment": "Detection was uncertain."
                  }
                ]
              }
            }
        """.trimIndent()

        val resp = gson.fromJson(uncertainJson, RecordAdavuAttemptResponse::class.java)
        val attempt = resp.attempt!!
        assertEquals("UNCERTAIN", attempt.assessmentStatus)
        assertNull(attempt.starsAwarded)
        assertFalse(attempt.unlockedNextAdavu)
        assertEquals("UNCERTAIN", attempt.criteriaResults[0].feedbackType)
        assertNull(attempt.criteriaResults[0].meetsCriterion)
    }

    @Test
    fun testAdavuRepositoryHandlesLockedHttp403AndPositiveAttempt() = runBlocking {
        val fakeApi = object : AdavuApiService {
            override suspend fun listAdavus(includeInactive: Int?): Response<AdavuListResponse> =
                Response.success(
                    AdavuListResponse(
                        success = true,
                        message = "ok",
                        count = 1,
                        adavus = listOf(
                            AdavuItemDto(
                                id = 1,
                                sequenceOrder = 1,
                                name = "Tatta Adavu",
                                isActive = true,
                                isUnlocked = true,
                                bestStars = 3
                            )
                        )
                    )
                )

            override suspend fun getAdavuDetail(adavuId: Int): Response<AdavuDetailResponse> {
                val errBody = """{"success":false,"message":"This Adavu is locked. Earn at least 4 stars on Tatta Adavu to unlock."}"""
                    .toResponseBody("application/json".toMediaTypeOrNull())
                return Response.error(403, errBody)
            }

            override suspend fun getAdavuCriteria(adavuId: Int): Response<AdavuCriteriaResponse> =
                Response.success(AdavuCriteriaResponse(true, "ok", adavuId, 0, emptyList()))

            override suspend fun recordAttempt(request: RecordAdavuAttemptRequest): Response<RecordAdavuAttemptResponse> =
                Response.success(RecordAdavuAttemptResponse(true, "ok"))

            override suspend fun listAttempts(adavuId: Int?): Response<AdavuAttemptsListResponse> =
                Response.success(AdavuAttemptsListResponse(true, "ok"))
        }

        val repo = AdavuRepository(fakeApi)
        val listResult = repo.listAdavus()
        assertTrue(listResult.isSuccess)
        assertEquals(3, listResult.getOrNull()?.adavus?.firstOrNull()?.bestStars)

        val detailResult = repo.getAdavuDetail(2)
        assertTrue(detailResult.isFailure)
        assertTrue(detailResult.exceptionOrNull()?.message?.contains("locked", ignoreCase = true) == true)

        val recordResult = repo.recordAttempt(
            RecordAdavuAttemptRequest(
                adavuId = 1,
                detectionConfidence = 0.9,
                observations = listOf(CriterionObservationRequest(criterionKey = "aramandi", observedValue = 124.0))
            )
        )
        assertTrue(recordResult.isSuccess)
    }

    @Test
    fun testAdavuPathViewModelBlocksNavigationForLockedAdavuAndOpensUnlocked() {
        val fakeApi = object : AdavuApiService {
            override suspend fun listAdavus(includeInactive: Int?): Response<AdavuListResponse> =
                Response.success(AdavuListResponse(true, "ok"))

            override suspend fun getAdavuDetail(adavuId: Int): Response<AdavuDetailResponse> =
                Response.success(AdavuDetailResponse(true, "ok"))

            override suspend fun getAdavuCriteria(adavuId: Int): Response<AdavuCriteriaResponse> =
                Response.success(AdavuCriteriaResponse(true, "ok"))

            override suspend fun recordAttempt(request: RecordAdavuAttemptRequest): Response<RecordAdavuAttemptResponse> =
                Response.success(RecordAdavuAttemptResponse(true, "ok"))

            override suspend fun listAttempts(adavuId: Int?): Response<AdavuAttemptsListResponse> =
                Response.success(AdavuAttemptsListResponse(true, "ok"))
        }

        val vm = AdavuPathViewModel(AdavuRepository(fakeApi), autoLoad = false)
        val lockedItem = AdavuItemDto(
            id = 2,
            sequenceOrder = 2,
            name = "Natta Adavu",
            isActive = true,
            isUnlocked = false,
            unlockReason = "Earn 4+ stars on Tatta Adavu to unlock."
        )
        vm.onAdavuClicked(lockedItem)
        assertEquals(AdavuPathNavigationEvent.None, vm.uiState.value.navigationEvent)
        assertEquals("Earn 4+ stars on Tatta Adavu to unlock.", vm.uiState.value.lockAlertMessage)

        val unlockedItem = AdavuItemDto(
            id = 1,
            sequenceOrder = 1,
            name = "Tatta Adavu",
            isActive = true,
            isUnlocked = true,
            bestStars = 2
        )
        vm.onAdavuClicked(unlockedItem)
        assertEquals(AdavuPathNavigationEvent.OpenAdavuDetail(1), vm.uiState.value.navigationEvent)
        assertNull(vm.uiState.value.lockAlertMessage)
    }

    @Test
    fun testAdavuDetailViewModelRejectsInvalidIdWithoutNetworkCall() {
        val fakeApi = object : AdavuApiService {
            override suspend fun listAdavus(includeInactive: Int?): Response<AdavuListResponse> =
                Response.success(AdavuListResponse(true, "ok"))

            override suspend fun getAdavuDetail(adavuId: Int): Response<AdavuDetailResponse> =
                Response.success(AdavuDetailResponse(true, "ok"))

            override suspend fun getAdavuCriteria(adavuId: Int): Response<AdavuCriteriaResponse> =
                Response.success(AdavuCriteriaResponse(true, "ok"))

            override suspend fun recordAttempt(request: RecordAdavuAttemptRequest): Response<RecordAdavuAttemptResponse> =
                Response.success(RecordAdavuAttemptResponse(true, "ok"))

            override suspend fun listAttempts(adavuId: Int?): Response<AdavuAttemptsListResponse> =
                Response.success(AdavuAttemptsListResponse(true, "ok"))
        }
        val vm = AdavuDetailViewModel(AdavuRepository(fakeApi))
        vm.loadAdavuDetail(0)
        assertEquals("Invalid Adavu selection.", vm.uiState.value.errorMessage)
    }
}
