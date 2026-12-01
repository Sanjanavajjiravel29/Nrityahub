package com.simats.nritahub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FeeCollectionDto(
    @SerializedName("title")
    val title: String? = null,

    @SerializedName("billing_period")
    val billingPeriod: String? = null,

    @SerializedName("period_label")
    val periodLabel: String? = null,

    @SerializedName("fee_percentage_text")
    val feePercentageText: String? = null,

    @SerializedName("total_collected_amount")
    val totalCollectedAmount: String? = null,

    @SerializedName("total_billed_text")
    val totalBilledText: String? = null,

    @SerializedName("collection_progress")
    val collectionProgress: Float? = null,

    @SerializedName("pending_amount_text")
    val pendingAmountText: String? = null,

    @SerializedName("overdue_amount_text")
    val overdueAmountText: String? = null,

    @SerializedName("paid_students_count")
    val paidStudentsCount: Int? = null,

    @SerializedName("unpaid_students_count")
    val unpaidStudentsCount: Int? = null
)

data class QuickControlDto(
    @SerializedName("title")
    val title: String,

    @SerializedName("subtitle")
    val subtitle: String,

    @SerializedName("action")
    val action: String
)

data class AdminDashboardStatsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("overview_badge")
    val overviewBadge: String? = null,

    @SerializedName("billing_period")
    val billingPeriod: String? = null,

    @SerializedName("period_label")
    val periodLabel: String? = null,

    @SerializedName("payroll_generated")
    val payrollGenerated: Boolean? = null,

    @SerializedName("enrolled_students_count")
    val enrolledStudentsCount: String? = null,

    @SerializedName("batch_enrollments_count")
    val batchEnrollmentsCount: String? = null,

    @SerializedName("active_instructors_count")
    val activeInstructorsCount: String? = null,

    @SerializedName("active_staff_count")
    val activeStaffCount: String? = null,

    @SerializedName("active_batches_count")
    val activeBatchesCount: String? = null,

    @SerializedName("calculated_salary_total")
    val calculatedSalaryTotal: String? = null,

    @SerializedName("salary_paid_total")
    val salaryPaidTotal: String? = null,

    @SerializedName("salary_outstanding_total")
    val salaryOutstandingTotal: String? = null,

    @SerializedName("fee_collection")
    val feeCollection: FeeCollectionDto? = null,

    @SerializedName("quick_controls")
    val quickControls: List<QuickControlDto>? = null,

    @SerializedName("recital_notice")
    val recitalNotice: String? = null
)
