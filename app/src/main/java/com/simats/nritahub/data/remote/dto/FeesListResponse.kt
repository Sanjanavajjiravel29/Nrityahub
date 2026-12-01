package com.simats.nritahub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BatchFeeSummaryDto(
    @SerializedName("batch_id")
    val batchId: Int? = null,

    @SerializedName("batch_name")
    val batchName: String,

    @SerializedName("total_billed")
    val totalBilled: Int = 0,

    @SerializedName("total_billed_text")
    val totalBilledText: String? = null,

    @SerializedName("total_collected")
    val totalCollected: Int = 0,

    @SerializedName("total_collected_text")
    val totalCollectedText: String? = null,

    @SerializedName("outstanding_amount")
    val outstandingAmount: Int = 0,

    @SerializedName("outstanding_amount_text")
    val outstandingAmountText: String? = null,

    @SerializedName("invoice_count")
    val invoiceCount: Int = 0,

    @SerializedName("paid_count")
    val paidCount: Int = 0,

    @SerializedName("unpaid_count")
    val unpaidCount: Int = 0
)

data class BillingPeriodOptionDto(
    @SerializedName("period")
    val period: String,

    @SerializedName("label")
    val label: String
)

data class FeeSummaryDto(
    @SerializedName("billing_period")
    val billingPeriod: String? = null,

    @SerializedName("period_label")
    val periodLabel: String? = null,

    @SerializedName("total_billed")
    val totalBilled: Int = 0,

    @SerializedName("total_billed_display")
    val totalBilledDisplay: String? = null,

    @SerializedName("total_collected")
    val totalCollected: Int = 0,

    @SerializedName("total_collected_display")
    val totalCollectedDisplay: String? = null,

    @SerializedName("pending_amount")
    val pendingAmount: Int = 0,

    @SerializedName("pending_amount_display")
    val pendingAmountDisplay: String? = null,

    @SerializedName("overdue_amount")
    val overdueAmount: Int = 0,

    @SerializedName("overdue_amount_display")
    val overdueAmountDisplay: String? = null,

    @SerializedName("outstanding_amount")
    val outstandingAmount: Int = 0,

    @SerializedName("outstanding_amount_display")
    val outstandingAmountDisplay: String? = null,

    @SerializedName("total_invoices")
    val totalInvoices: Int = 0,

    @SerializedName("paid_count")
    val paidCount: Int = 0,

    @SerializedName("pending_count")
    val pendingCount: Int = 0,

    @SerializedName("overdue_count")
    val overdueCount: Int = 0,

    @SerializedName("partially_paid_count")
    val partiallyPaidCount: Int = 0,

    @SerializedName("paid_students_count")
    val paidStudentsCount: Int = 0,

    @SerializedName("unpaid_students_count")
    val unpaidStudentsCount: Int = 0,

    @SerializedName("collection_pct")
    val collectionPct: Int = 0,

    @SerializedName("collection_progress")
    val collectionProgress: Float = 0f,

    @SerializedName("batch_summaries")
    val batchSummaries: List<BatchFeeSummaryDto> = emptyList()
)

data class SalarySummaryDto(
    @SerializedName("billing_period")
    val billingPeriod: String? = null,

    @SerializedName("period_label")
    val periodLabel: String? = null,

    @SerializedName("payroll_generated")
    val payrollGenerated: Boolean = false,

    @SerializedName("total_payable")
    val totalPayable: Int = 0,

    @SerializedName("total_payable_display")
    val totalPayableDisplay: String? = null,

    @SerializedName("total_paid")
    val totalPaid: Int = 0,

    @SerializedName("total_paid_display")
    val totalPaidDisplay: String? = null,

    @SerializedName("outstanding_salary")
    val outstandingSalary: Int = 0,

    @SerializedName("outstanding_salary_display")
    val outstandingSalaryDisplay: String? = null,

    @SerializedName("staff_count")
    val staffCount: Int = 0,

    @SerializedName("paid_count")
    val paidCount: Int = 0,

    @SerializedName("pending_count")
    val pendingCount: Int = 0
)

data class FeesListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("billing_period")
    val billingPeriod: String? = null,

    @SerializedName("period_label")
    val periodLabel: String? = null,

    @SerializedName("available_periods")
    val availablePeriods: List<BillingPeriodOptionDto> = emptyList(),

    @SerializedName("payroll_generated")
    val payrollGenerated: Boolean = true,

    @SerializedName("total_records")
    val totalRecords: Int = 0,

    @SerializedName("student_fees")
    val studentFees: List<FeeRecordDto> = emptyList(),

    @SerializedName("staff_salaries")
    val staffSalaries: List<FeeRecordDto> = emptyList(),

    @SerializedName("records")
    val records: List<FeeRecordDto> = emptyList(),

    @SerializedName("fee_summary")
    val feeSummary: FeeSummaryDto? = null,

    @SerializedName("salary_summary")
    val salarySummary: SalarySummaryDto? = null
)

data class GenerateMonthlyCycleRequest(
    @SerializedName("billing_period")
    val billingPeriod: String? = null,

    @SerializedName("include_salary")
    val includeSalary: Boolean = true
)

data class GenerateMonthlyCycleResultDto(
    @SerializedName("billing_period")
    val billingPeriod: String,

    @SerializedName("period_label")
    val periodLabel: String,

    @SerializedName("created_fees")
    val createdFees: Int = 0,

    @SerializedName("skipped_fees")
    val skippedFees: Int = 0,

    @SerializedName("created_salaries")
    val createdSalaries: Int = 0,

    @SerializedName("skipped_salaries")
    val skippedSalaries: Int = 0
)

data class GenerateMonthlyCycleResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("generation")
    val generation: GenerateMonthlyCycleResultDto? = null
)
