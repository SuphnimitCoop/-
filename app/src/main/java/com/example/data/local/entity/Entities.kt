package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tb_members")
data class MemberEntity(
    @PrimaryKey val memberCode: String,
    val fullName: String,
    val phone: String,
    val farmType: String, // EGG or SWINE
    val totalAnimals: Int,
    val mortalityCount: Int,
    val feedBagsUsed: Int,
    val cumulativeYield: Double, // Number of egg trays or swine weight in kg
    val groupAvgYield: Double,
    val supplyCost: Double,
    val excessSavings: Double = 0.0
)

@Entity(tableName = "tb_loan_contracts")
data class LoanContractEntity(
    @PrimaryKey val contractNo: String,
    val memberCode: String,
    val contractDate: String, // YYYY-MM-DD
    val overdueInterest: Double,
    val penaltyFee: Double,
    val currentInterest: Double,
    val principal: Double,
    val status: String // "Active" or "Closed"
)

@Entity(tableName = "tb_transaction_log")
data class TransactionLogEntity(
    @PrimaryKey(autoGenerate = true) val transactionId: Long = 0,
    val saleId: String, // Checked for Idempotency Guard
    val memberCode: String,
    val memberName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String,
    val grossIncome: Double,
    val tierName: String,
    val tierRatePercent: Double,
    val rawDeduction: Double,
    val floorGuaranteeApplied: Boolean,
    val finalDeduction: Double,
    val memberNetIncome: Double,
    val excessAmount: Double,
    val jsonPayload: String,
    val status: String = "SUCCESS"
)

@Entity(tableName = "tb_staff_notifications")
data class StaffNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberCode: String,
    val memberName: String,
    val alertType: String, // BELOW_BREAKEVEN, HIGH_MORTALITY, HIGH_FCR, WEEKLY_TRIGGER
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String,
    val isRead: Boolean = false
)
