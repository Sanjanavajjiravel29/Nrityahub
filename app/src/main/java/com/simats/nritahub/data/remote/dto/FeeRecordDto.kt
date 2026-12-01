package com.simats.nritahub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FeeRecordDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("record_type")
    val recordType: String,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("user_name")
    val userName: String? = null,

    @SerializedName("user_role")
    val userRole: String? = null,

    @SerializedName("staff_role")
    val staffRole: String? = null,

    @SerializedName("batch_id")
    val batchId: Int? = null,

    @SerializedName("batch_name")
    val batchName: String? = null,

    @SerializedName("title")
    val title: String,

    @SerializedName("amount")
    val amount: String,

    @SerializedName("amount_numeric")
    val amountNumeric: Int? = null,

    @SerializedName("due_date")
    val dueDate: String? = null,

    @SerializedName("status")
    val status: String,

    @SerializedName("is_paid")
    val isPaid: Boolean = false,

    @SerializedName("billing_period")
    val billingPeriod: String? = null,

    @SerializedName("period_label")
    val periodLabel: String? = null,

    @SerializedName("base_amount")
    val baseAmount: Int? = null,

    @SerializedName("allowance_amount")
    val allowanceAmount: Int? = null,

    @SerializedName("deduction_amount")
    val deductionAmount: Int? = null,

    @SerializedName("discount_amount")
    val discountAmount: Int? = null,

    @SerializedName("net_salary")
    val netSalary: Int? = null,

    @SerializedName("basic_salary_display")
    val basicSalaryDisplay: String? = null,

    @SerializedName("allowance_display")
    val allowanceDisplay: String? = null,

    @SerializedName("deduction_display")
    val deductionDisplay: String? = null,

    @SerializedName("net_salary_display")
    val netSalaryDisplay: String? = null,

    @SerializedName("paid_amount")
    val paidAmount: Int? = null,

    @SerializedName("outstanding_amount")
    val outstandingAmount: Int? = null,

    @SerializedName("payment_date")
    val paymentDate: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)
