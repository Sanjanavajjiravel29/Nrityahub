package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.data.remote.ApiConfig
import com.simats.nritahub.data.remote.RetrofitClient
import com.simats.nritahub.data.remote.api.AdminApiService
import com.simats.nritahub.data.remote.api.AuthApiService
import com.simats.nritahub.data.remote.dto.LoginRequest
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.data.repository.AdminStatsResult
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.data.repository.AuthResult
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Sprint 1: Comprehensive Unit & Integration Tests for Networking,
 * Multi-Mode API Connectivity, Token Handling, and Role Authorization.
 */
class Sprint1NetworkingIntegrationUnitTest {

    @Before
    fun setUp() {
        // Ensure tests default to the local LAN workstation endpoint
        ApiConfig.setEnvironment(ApiConfig.EnvironmentMode.LOCAL_LAN)
    }

    // --- 1. ApiConfig Multi-Mode & URL Sanitization Tests ---

    @Test
    fun testApiConfig_environmentSwitchingAndSanitization() {
        // Local LAN
        ApiConfig.setEnvironment(ApiConfig.EnvironmentMode.LOCAL_LAN)
        assertEquals("http://172.23.51.40/nrityahub_backend/", ApiConfig.BASE_URL)
        assertTrue(ApiConfig.BASE_URL.endsWith("/"))

        // Android Emulator loopback
        ApiConfig.setEnvironment(ApiConfig.EnvironmentMode.EMULATOR)
        assertEquals("http://10.0.2.2/nrityahub_backend/", ApiConfig.BASE_URL)
        assertTrue(ApiConfig.BASE_URL.endsWith("/"))

        // ngrok HTTPS tunnel
        ApiConfig.setEnvironment(ApiConfig.EnvironmentMode.NGROK)
        assertEquals("https://headcount-briskly-mockup.ngrok-free.dev/nrityahub_backend/", ApiConfig.BASE_URL)
        assertTrue(ApiConfig.BASE_URL.endsWith("/"))

        // Custom URL with missing trailing slash - must be automatically sanitized
        ApiConfig.setCustomUrl("http://192.168.1.100/nrityahub_backend")
        assertEquals("http://192.168.1.100/nrityahub_backend/", ApiConfig.BASE_URL)
        assertTrue(ApiConfig.BASE_URL.endsWith("/"))

        // Reset back to LOCAL_LAN
        ApiConfig.setEnvironment(ApiConfig.EnvironmentMode.LOCAL_LAN)
        assertEquals("http://172.23.51.40/nrityahub_backend/", ApiConfig.BASE_URL)
    }

    @Test
    fun testRetrofitClient_resetClientRebuildsRetrofit() {
        val initialRetrofit = RetrofitClient.retrofit
        assertNotNull(initialRetrofit)

        // Switch environment
        ApiConfig.setEnvironment(ApiConfig.EnvironmentMode.NGROK)
        val newRetrofit = RetrofitClient.retrofit
        assertNotNull(newRetrofit)
        assertEquals("https://headcount-briskly-mockup.ngrok-free.dev/nrityahub_backend/", newRetrofit.baseUrl().toString())

        // Reset back to LOCAL_LAN
        ApiConfig.setEnvironment(ApiConfig.EnvironmentMode.LOCAL_LAN)
        val lanRetrofit = RetrofitClient.retrofit
        assertEquals("http://172.23.51.40/nrityahub_backend/", lanRetrofit.baseUrl().toString())
    }

    // --- 2. Live Authentication Across All Three Roles ---

    @Test
    fun testLiveAuth_adminLoginSuccess() = runBlocking {
        val authRepo = AuthRepository()
        val result = authRepo.login("rukmini.admin", "Password123!")

        assertTrue("Admin login should succeed", result is AuthResult.Success)
        val success = result as AuthResult.Success
        assertEquals("admin", success.response.role?.lowercase())
        assertEquals("Dr. Rukmini Devi", success.response.user?.fullName)
        assertNotNull(success.response.token)
        assertEquals(64, success.response.token?.length)
    }

    @Test
    fun testLiveAuth_instructorLoginSuccess() = runBlocking {
        val authRepo = AuthRepository()
        val result = authRepo.login("meera.iyer", "Password123!")

        assertTrue("Instructor login should succeed", result is AuthResult.Success)
        val success = result as AuthResult.Success
        assertEquals("instructor", success.response.role?.lowercase())
        assertEquals("Meera Iyer", success.response.user?.fullName)
        assertNotNull(success.response.token)
        assertEquals(64, success.response.token?.length)
    }

    @Test
    fun testLiveAuth_studentLoginSuccess() = runBlocking {
        val authRepo = AuthRepository()
        val result = authRepo.login("arjun.varma", "Password123!")

        assertTrue("Student login should succeed", result is AuthResult.Success)
        val success = result as AuthResult.Success
        assertEquals("student", success.response.role?.lowercase())
        assertEquals("Arjun Varma", success.response.user?.fullName)
        assertNotNull(success.response.token)
        assertEquals(64, success.response.token?.length)
    }

    @Test
    fun testLiveAuth_invalidCredentialsRejectedWithClearMessage() = runBlocking {
        val authRepo = AuthRepository()
        val result = authRepo.login("rukmini.admin", "IncorrectPassword999!")

        assertTrue("Invalid credentials must produce AuthResult.Error", result is AuthResult.Error)
        val error = result as AuthResult.Error
        assertTrue(
            "Expected 'Invalid' in error message, got: '${error.message}'",
            error.message.contains("Invalid", ignoreCase = true)
        )
    }

    // --- 3. Live Admin Dashboard Statistics & Token Authorization ---

    @Test
    fun testLiveAdminDashboardStats_withBearerToken() = runBlocking {
        // Step 1: Log in as admin to obtain live Bearer token
        val authRepo = AuthRepository()
        val loginResult = authRepo.login("rukmini.admin", "Password123!")
        assertTrue(loginResult is AuthResult.Success)
        val token = (loginResult as AuthResult.Success).response.token
        assertNotNull(token)

        // Step 2: Build OkHttpClient that injects this authenticated Bearer token
        val clientWithToken = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
                chain.proceed(req)
            }
            .build()

        val adminRetrofit = Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(clientWithToken)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val adminApi = adminRetrofit.create(AdminApiService::class.java)
        val repo = AdminRepository(adminApiService = adminApi)

        // Step 3: Fetch dashboard statistics
        val result = repo.getDashboardStats()
        assertTrue("Admin dashboard stats should return Success, got $result", result is AdminStatsResult.Success)
        val success = result as AdminStatsResult.Success

        assertEquals("ADMIN CONTROL PANEL", success.stats.overviewBadge)
        assertNotNull("Enrolled students count must not be null", success.stats.enrolledStudentsCount)
        assertNotNull("Active staff count must not be null", success.stats.activeStaffCount)
        assertNotNull("Active batches count must not be null", success.stats.activeBatchesCount)
        assertNotNull("Calculated salary total must not be null", success.stats.calculatedSalaryTotal)
        assertNotNull("Fee collection metrics must not be null", success.stats.feeCollection)
        assertNotNull("Recital notice must not be null", success.stats.recitalNotice)
    }

    @Test
    fun testRoleAuthorization_instructorForbiddenFromAdminDashboard() = runBlocking {
        // Step 1: Log in as instructor
        val authRepo = AuthRepository()
        val loginResult = authRepo.login("meera.iyer", "Password123!")
        assertTrue(loginResult is AuthResult.Success)
        val instructorToken = (loginResult as AuthResult.Success).response.token
        assertNotNull(instructorToken)

        // Step 2: Attempt to call Admin dashboard_stats.php with instructor token
        val client = OkHttpClient()
        val request = Request.Builder()
            .url(ApiConfig.BASE_URL + "admin/dashboard_stats.php")
            .header("Authorization", "Bearer $instructorToken")
            .get()
            .build()

        val response = client.newCall(request).execute()
        // Backend must return HTTP 403 Forbidden
        assertEquals(403, response.code)
        val bodyStr = response.body?.string().orEmpty()
        assertTrue(bodyStr.contains("Access denied", ignoreCase = true))
        assertTrue(bodyStr.contains("instructor", ignoreCase = true))
    }

    @Test
    fun testRoleAuthorization_unauthenticatedRequestRejectedWith401() {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url(ApiConfig.BASE_URL + "admin/dashboard_stats.php")
            .get()
            .build()

        val response = client.newCall(request).execute()
        // Missing Bearer token must return HTTP 401 Unauthorized
        assertEquals(401, response.code)
        val bodyStr = response.body?.string().orEmpty()
        assertTrue(bodyStr.contains("Authorization token is missing", ignoreCase = true))
    }

    @Test
    fun testErrorHandling_htmlErrorResponseHandledGracefully() {
        val htmlError = """
            <!DOCTYPE html>
            <html>
            <head><title>404 Not Found</title></head>
            <body><h1>Tunnel headcount-briskly-mockup.ngrok-free.dev not found</h1></body>
            </html>
        """.trimIndent()

        // AdminRepository parseErrorMessage must return a user-friendly message, not crash Gson
        val repo = AdminRepository()
        val method = AdminRepository::class.java.getDeclaredMethod("parseErrorMessage", String::class.java)
        method.isAccessible = true
        val parsed = method.invoke(repo, htmlError) as? String

        assertNotNull(parsed)
        assertTrue(
            "Parsed error should explain HTML error response gracefully, got: '$parsed'",
            parsed!!.contains("HTML response", ignoreCase = true)
        )
    }
}
