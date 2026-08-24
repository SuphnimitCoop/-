package com.example.domain.model

enum class FarmType(val displayName: String, val unitName: String, val peerAvgDefault: Double) {
    EGG("ฟาร์มไก่ไข่ (Egg Farm)", "แผง (Trays)", 120.0),
    SWINE("ฟาร์มสุกรขุน (Swine Farm)", "กิโลกรัม (kg)", 850.0)
}

enum class TierType(val tierName: String, val ratePercent: Double, val description: String) {
    TIER_1("Tier 1: Normal", 0.30, "รายได้ 4,000 บาทขึ้นไป (หัก 30%)"),
    TIER_2("Tier 2: Safety Net-Moderate", 0.15, "รายได้ 3,000 - 3,999 บาท (หัก 15%)"),
    TIER_3("Tier 3: Safety Net-Low", 0.10, "รายได้ 1 - 2,999 บาท (หัก 10%)"),
    TIER_4("Tier 4: No Income", 0.00, "รายได้ 0 บาท (หัก 0%)")
}

data class ContractDeductionDetail(
    val contractNo: String,
    val initialOverdueInterest: Double,
    val initialPenaltyFee: Double,
    val initialCurrentInterest: Double,
    val initialPrincipal: Double,
    val paidOverdueInterest: Double,
    val paidPenaltyFee: Double,
    val paidCurrentInterest: Double,
    val paidPrincipal: Double,
    val remainingOverdueInterest: Double,
    val remainingPenaltyFee: Double,
    val remainingCurrentInterest: Double,
    val remainingPrincipal: Double,
    val isFullyClosed: Boolean
)

data class DeductionResult(
    val saleId: String,
    val memberCode: String,
    val grossIncome: Double,
    val tier: TierType,
    val rawDeduction: Double,
    val floorGuaranteeApplied: Boolean,
    val finalDeduction: Double,
    val memberNetIncome: Double,
    val excessAmount: Double,
    val contractDeductions: List<ContractDeductionDetail>,
    val jsonPayload: String
)

data class BreakEvenAnalysis(
    val grossIncome: Double,
    val feedCost: Double,
    val supplyCost: Double,
    val totalCost: Double,
    val netProfit: Double,
    val isAboveBreakEven: Boolean
)

data class RiskAnalysis(
    val mortalityRate: Double,
    val isHighMortality: Boolean,
    val fcrValue: Double,
    val isHighFCR: Boolean,
    val isBelowBreakEven: Boolean,
    val requiresStaffAlert: Boolean,
    val riskSummary: String
)

data class UserAccount(
    val email: String,
    val displayName: String,
    val role: String,
    val avatarUrl: String?,
    val isSignedIn: Boolean,
    val memberCode: String? = null,
    val uid: String? = null
)
