package com.example.domain.engine

import com.example.data.local.entity.LoanContractEntity
import com.example.domain.model.BreakEvenAnalysis
import com.example.domain.model.ContractDeductionDetail
import com.example.domain.model.DeductionResult
import com.example.domain.model.RiskAnalysis
import com.example.domain.model.TierType

object CoopCalculationEngine {

    const val FEED_BAG_COST = 543.0 // Floor Guarantee Safety Net threshold (ราคาอาหารสัตว์ 1 กระสอบ)

    /**
     * Determine Gap-free Tiers based on gross income
     */
    fun determineTier(grossIncome: Double): TierType {
        return when {
            grossIncome >= 4000.0 -> TierType.TIER_1
            grossIncome >= 3000.0 -> TierType.TIER_2
            grossIncome >= 1.0 -> TierType.TIER_3
            else -> TierType.TIER_4
        }
    }

    /**
     * Calculate Deduction with Floor Guarantee Safety Net (543 THB)
     */
    fun calculateDeduction(grossIncome: Double): CalculationSummary {
        val tier = determineTier(grossIncome)
        val rawDeduction = grossIncome * tier.ratePercent
        val rawNetIncome = grossIncome - rawDeduction

        var floorGuaranteeApplied = false
        var finalDeduction = rawDeduction

        if (grossIncome > 0) {
            if (rawNetIncome < FEED_BAG_COST) {
                floorGuaranteeApplied = true
                // Adjust deduction so remaining income equals FEED_BAG_COST or max income available
                finalDeduction = (grossIncome - FEED_BAG_COST).coerceAtLeast(0.0)
            }
        } else {
            finalDeduction = 0.0
        }

        val memberNetIncome = grossIncome - finalDeduction

        return CalculationSummary(
            grossIncome = grossIncome,
            tier = tier,
            rawDeduction = rawDeduction,
            floorGuaranteeApplied = floorGuaranteeApplied,
            finalDeduction = finalDeduction,
            memberNetIncome = memberNetIncome
        )
    }

    data class CalculationSummary(
        val grossIncome: Double,
        val tier: TierType,
        val rawDeduction: Double,
        val floorGuaranteeApplied: Boolean,
        val finalDeduction: Double,
        val memberNetIncome: Double
    )

    /**
     * FIFO Cascade Debt Repayment System
     * Filters active contracts, sorts oldest first, and repays with priority:
     * 1. Overdue Interest (ดอกเบี้ยค้างสะสม)
     * 2. Penalty Fee (ค่าปรับ)
     * 3. Current Interest (ดอกเบี้ยปัจจุบัน)
     * 4. Principal (เงินต้น)
     */
    fun processFifoCascade(
        availableFund: Double,
        activeContracts: List<LoanContractEntity>
    ): CascadeResult {
        var remainingFund = availableFund
        val contractDetails = mutableListOf<ContractDeductionDetail>()
        val updatedContracts = mutableListOf<LoanContractEntity>()

        // Sort active contracts by contract date/id ascending (Oldest first - FIFO)
        val sortedContracts = activeContracts
            .filter { it.status == "Active" }
            .sortedBy { it.contractDate }

        for (contract in sortedContracts) {
            var currOverdue = contract.overdueInterest
            var currPenalty = contract.penaltyFee
            var currInterest = contract.currentInterest
            var currPrincipal = contract.principal

            var paidOverdue = 0.0
            var paidPenalty = 0.0
            var paidInterest = 0.0
            var paidPrincipal = 0.0

            if (remainingFund > 0) {
                // Priority 1: Overdue Interest
                if (currOverdue > 0) {
                    paidOverdue = minOf(remainingFund, currOverdue)
                    currOverdue -= paidOverdue
                    remainingFund -= paidOverdue
                }
            }

            if (remainingFund > 0) {
                // Priority 2: Penalty Fee
                if (currPenalty > 0) {
                    paidPenalty = minOf(remainingFund, currPenalty)
                    currPenalty -= paidPenalty
                    remainingFund -= paidPenalty
                }
            }

            if (remainingFund > 0) {
                // Priority 3: Current Interest
                if (currInterest > 0) {
                    paidInterest = minOf(remainingFund, currInterest)
                    currInterest -= paidInterest
                    remainingFund -= paidInterest
                }
            }

            if (remainingFund > 0) {
                // Priority 4: Principal
                if (currPrincipal > 0) {
                    paidPrincipal = minOf(remainingFund, currPrincipal)
                    currPrincipal -= paidPrincipal
                    remainingFund -= paidPrincipal
                }
            }

            val totalRemainingDebt = currOverdue + currPenalty + currInterest + currPrincipal
            val isClosed = totalRemainingDebt <= 0.01

            contractDetails.add(
                ContractDeductionDetail(
                    contractNo = contract.contractNo,
                    initialOverdueInterest = contract.overdueInterest,
                    initialPenaltyFee = contract.penaltyFee,
                    initialCurrentInterest = contract.currentInterest,
                    initialPrincipal = contract.principal,
                    paidOverdueInterest = paidOverdue,
                    paidPenaltyFee = paidPenalty,
                    paidCurrentInterest = paidInterest,
                    paidPrincipal = paidPrincipal,
                    remainingOverdueInterest = currOverdue,
                    remainingPenaltyFee = currPenalty,
                    remainingCurrentInterest = currInterest,
                    remainingPrincipal = currPrincipal,
                    isFullyClosed = isClosed
                )
            )

            updatedContracts.add(
                contract.copy(
                    overdueInterest = currOverdue,
                    penaltyFee = currPenalty,
                    currentInterest = currInterest,
                    principal = currPrincipal,
                    status = if (isClosed) "Closed" else "Active"
                )
            )
        }

        return CascadeResult(
            contractDetails = contractDetails,
            updatedContracts = updatedContracts,
            excessAmount = remainingFund // Surplus funds saved for member deposit
        )
    }

    data class CascadeResult(
        val contractDetails: List<ContractDeductionDetail>,
        val updatedContracts: List<LoanContractEntity>,
        val excessAmount: Double
    )

    /**
     * Perform Break-even Analysis
     */
    fun calculateBreakEven(
        grossIncome: Double,
        feedBagsUsed: Int,
        supplyCost: Double
    ): BreakEvenAnalysis {
        val feedCost = feedBagsUsed * FEED_BAG_COST
        val totalCost = feedCost + supplyCost
        val netProfit = grossIncome - totalCost
        return BreakEvenAnalysis(
            grossIncome = grossIncome,
            feedCost = feedCost,
            supplyCost = supplyCost,
            totalCost = totalCost,
            netProfit = netProfit,
            isAboveBreakEven = netProfit >= 0.0
        )
    }

    /**
     * Perform Risk Factor Analysis (Mortality & FCR)
     */
    fun analyzeRisk(
        totalAnimals: Int,
        mortalityCount: Int,
        feedBagsUsed: Int,
        yieldValue: Double,
        isAboveBreakEven: Boolean
    ): RiskAnalysis {
        val mortalityRate = if (totalAnimals > 0) (mortalityCount.toDouble() / totalAnimals) * 100 else 0.0
        val isHighMortality = mortalityRate > 5.0

        // FCR calculation: feed (bags * 30kg) / total yield output
        val totalFeedKg = feedBagsUsed * 30.0
        val fcrValue = if (yieldValue > 0) totalFeedKg / yieldValue else 0.0
        val isHighFCR = fcrValue > 3.2

        val isBelowBreakEven = !isAboveBreakEven
        val requiresAlert = isHighMortality || isHighFCR || isBelowBreakEven

        val risks = mutableListOf<String>()
        if (isHighMortality) risks.add("อัตราการตายสูง (%.1f%%)".format(mortalityRate))
        if (isHighFCR) risks.add("FCR สูงเกินเกณฑ์ (%.2f)".format(fcrValue))
        if (isBelowBreakEven) risks.add("ขาดทุน/ต่ำกว่าจุดคุ้มทุน")

        val riskSummary = if (risks.isNotEmpty()) risks.joinToString(" | ") else "ปกติ (ไม่มีความเสี่ยง)"

        return RiskAnalysis(
            mortalityRate = mortalityRate,
            isHighMortality = isHighMortality,
            fcrValue = fcrValue,
            isHighFCR = isHighFCR,
            isBelowBreakEven = isBelowBreakEven,
            requiresStaffAlert = requiresAlert,
            riskSummary = riskSummary
        )
    }

    /**
     * Check High Performer eligibility: Tier 1 + Yield > Group Avg + Excess Amount > 0
     */
    fun checkHighPerformer(
        grossIncome: Double,
        memberYield: Double,
        groupAvgYield: Double,
        excessAmount: Double
    ): Boolean {
        return (grossIncome >= 4000.0) && (memberYield > groupAvgYield) && (excessAmount > 0)
    }
}
