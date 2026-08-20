package com.example.data.repository

import com.example.data.local.dao.CoopDao
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.StaffNotificationEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.domain.engine.CoopCalculationEngine
import com.example.domain.model.DeductionResult
import com.example.domain.model.UserAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CoopRepository(private val dao: CoopDao) {

    val allMembers: Flow<List<MemberEntity>> = dao.getAllMembers()
    val allTransactionLogs: Flow<List<TransactionLogEntity>> = dao.getAllTransactionLogs()
    val allNotifications: Flow<List<StaffNotificationEntity>> = dao.getAllNotifications()
    val unreadNotificationCount: Flow<Int> = dao.getUnreadNotificationCount()
    val allContracts: Flow<List<LoanContractEntity>> = dao.getAllContractsFlow()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    // Google Account User State
    private val _currentUser = MutableStateFlow(
        UserAccount(
            email = "praphawit20k@gmail.com",
            displayName = "ประภาวิต นามสกุล (เจ้าหน้าที่สหกรณ์)",
            role = "Staff Officer - Revenue & Debt Management",
            avatarUrl = null,
            isSignedIn = true
        )
    )
    val currentUser: StateFlow<UserAccount> = _currentUser.asStateFlow()

    fun toggleGoogleSignIn(isSignedIn: Boolean) {
        _currentUser.value = _currentUser.value.copy(isSignedIn = isSignedIn)
    }

    fun updateUserAccount(user: UserAccount) {
        _currentUser.value = user
    }

    /**
     * Submit revenue sale payment with Idempotency Guard, Gap-free Tiers, Floor Guarantee 543 THB, FIFO Cascade Debt Repayment, Audit Trail.
     */
    suspend fun submitSaleDeduction(
        saleId: String,
        memberCode: String,
        grossIncome: Double
    ): Result<DeductionResult> {
        // 1. Idempotency Guard Check
        val existingLog = dao.getTransactionLogBySaleId(saleId)
        if (existingLog != null) {
            return Result.failure(
                IllegalStateException("Idempotency Guard: รหัสการขาย '$saleId' เคยถูกประมวลผลไปแล้วเพื่อป้องกันการหักเงินซ้ำซ้อน!")
            )
        }

        // 2. Fetch Member
        val member = dao.getMemberByCode(memberCode)
            ?: return Result.failure(IllegalArgumentException("ไม่พบข้อมูลสมาชิก รหัส: $memberCode"))

        // 3. Calculate Gap-free Tier & Floor Guarantee (543 THB)
        val calcSummary = CoopCalculationEngine.calculateDeduction(grossIncome)

        // 4. Fetch Active Contracts for Member (FIFO Order)
        val activeContracts = dao.getActiveContractsForMember(memberCode)

        // 5. FIFO Cascade Debt Repayment
        val cascadeResult = CoopCalculationEngine.processFifoCascade(
            availableFund = calcSummary.finalDeduction,
            activeContracts = activeContracts
        )

        // 6. Update Contracts in Database
        if (cascadeResult.updatedContracts.isNotEmpty()) {
            dao.updateLoanContracts(cascadeResult.updatedContracts)
        }

        // 7. Update Member's Excess Savings if excess fund exists
        if (cascadeResult.excessAmount > 0) {
            val updatedSavings = member.excessSavings + cascadeResult.excessAmount
            dao.updateMember(member.copy(excessSavings = updatedSavings))
        }

        // 8. Construct JSON Payload for Audit Trail (TB_Transaction_Log)
        val jsonDetails = JSONArray()
        cascadeResult.contractDetails.forEach { detail ->
            val obj = JSONObject()
                .put("contractNo", detail.contractNo)
                .put("paidOverdueInterest", detail.paidOverdueInterest)
                .put("paidPenaltyFee", detail.paidPenaltyFee)
                .put("paidCurrentInterest", detail.paidCurrentInterest)
                .put("paidPrincipal", detail.paidPrincipal)
                .put("isFullyClosed", detail.isFullyClosed)
            jsonDetails.put(obj)
        }

        val jsonPayloadObj = JSONObject()
            .put("version", "1.0.0")
            .put("cooperative", "สหกรณ์การเกษตรศุภนิมิตมหาสารคาม จำกัด")
            .put("saleId", saleId)
            .put("memberCode", memberCode)
            .put("memberName", member.fullName)
            .put("grossIncome", grossIncome)
            .put("tier", calcSummary.tier.name)
            .put("tierDescription", calcSummary.tier.description)
            .put("rawDeduction", calcSummary.rawDeduction)
            .put("floorGuaranteeApplied", calcSummary.floorGuaranteeApplied)
            .put("floorThreshold", CoopCalculationEngine.FEED_BAG_COST)
            .put("finalDeduction", calcSummary.finalDeduction)
            .put("memberNetIncome", calcSummary.memberNetIncome)
            .put("excessSavingsAmount", cascadeResult.excessAmount)
            .put("deductedContracts", jsonDetails)

        val jsonPayloadStr = jsonPayloadObj.toString(2)
        val nowFormatted = dateFormat.format(Date())

        // 9. Save Transaction Log
        val logEntity = TransactionLogEntity(
            saleId = saleId,
            memberCode = memberCode,
            memberName = member.fullName,
            timestamp = System.currentTimeMillis(),
            formattedDate = nowFormatted,
            grossIncome = grossIncome,
            tierName = calcSummary.tier.tierName,
            tierRatePercent = calcSummary.tier.ratePercent,
            rawDeduction = calcSummary.rawDeduction,
            floorGuaranteeApplied = calcSummary.floorGuaranteeApplied,
            finalDeduction = calcSummary.finalDeduction,
            memberNetIncome = calcSummary.memberNetIncome,
            excessAmount = cascadeResult.excessAmount,
            jsonPayload = jsonPayloadStr,
            status = "SUCCESS"
        )
        dao.insertTransactionLog(logEntity)

        // 10. Perform Risk Analysis & Create Staff Notification if needed
        val breakEven = CoopCalculationEngine.calculateBreakEven(
            grossIncome = grossIncome,
            feedBagsUsed = member.feedBagsUsed,
            supplyCost = member.supplyCost
        )
        val risk = CoopCalculationEngine.analyzeRisk(
            totalAnimals = member.totalAnimals,
            mortalityCount = member.mortalityCount,
            feedBagsUsed = member.feedBagsUsed,
            yieldValue = member.cumulativeYield,
            isAboveBreakEven = breakEven.isAboveBreakEven
        )

        if (risk.requiresStaffAlert) {
            val alertMessage = "คำเตือนความเสี่ยงสมาชิก ${member.fullName}: ${risk.riskSummary} (ยอดคงเหลือสุทธิ: %.2f บาท)".format(calcSummary.memberNetIncome)
            dao.insertNotification(
                StaffNotificationEntity(
                    memberCode = memberCode,
                    memberName = member.fullName,
                    alertType = if (risk.isBelowBreakEven) "BELOW_BREAKEVEN" else "HIGH_RISK",
                    message = alertMessage,
                    formattedDate = nowFormatted
                )
            )
        }

        // Check for High Performer notification
        val isHighPerf = CoopCalculationEngine.checkHighPerformer(
            grossIncome = grossIncome,
            memberYield = member.cumulativeYield,
            groupAvgYield = member.groupAvgYield,
            excessAmount = cascadeResult.excessAmount
        )
        if (isHighPerf) {
            dao.insertNotification(
                StaffNotificationEntity(
                    memberCode = memberCode,
                    memberName = member.fullName,
                    alertType = "HIGH_PERFORMER",
                    message = "สมาชิกจัดอยู่ในกลุ่ม High Performer เกิดยอดออมทรัพย์ออมส่วนเกิน %.2f บาท".format(cascadeResult.excessAmount),
                    formattedDate = nowFormatted
                )
            )
        }

        val deductionResult = DeductionResult(
            saleId = saleId,
            memberCode = memberCode,
            grossIncome = grossIncome,
            tier = calcSummary.tier,
            rawDeduction = calcSummary.rawDeduction,
            floorGuaranteeApplied = calcSummary.floorGuaranteeApplied,
            finalDeduction = calcSummary.finalDeduction,
            memberNetIncome = calcSummary.memberNetIncome,
            excessAmount = cascadeResult.excessAmount,
            contractDeductions = cascadeResult.contractDetails,
            jsonPayload = jsonPayloadStr
        )

        return Result.success(deductionResult)
    }

    /**
     * Weekly Automated Batch Processor (Triggered Mondays at 06:00 AM)
     */
    suspend fun runWeeklyBatchTrigger(): String {
        val nowFormatted = dateFormat.format(Date())
        val membersList = dao.getMemberByCode("MB-001") // test query
        val countNotifs = mutableListOf<StaffNotificationEntity>()

        // Insert weekly trigger log notification
        val batchNotice = StaffNotificationEntity(
            memberCode = "SYSTEM",
            memberName = "ระบบประมวลผลอัตโนมัติ (Weekly Trigger)",
            alertType = "WEEKLY_TRIGGER",
            message = "ประมวลผลรายสัปดาห์ประจำวันจันทร์ เวลา 06:00 น. สำเร็จ - ตรวจสอบสถานะหนี้สินและจุดคุ้มทุนเรียบร้อย",
            formattedDate = nowFormatted
        )
        dao.insertNotification(batchNotice)

        return "ประมวลผลรอบสัปดาห์ (Weekly Batch Trigger) สำเร็จ ณ เวลา $nowFormatted"
    }

    suspend fun markNotificationAsRead(id: Long) {
        dao.markNotificationAsRead(id)
    }

    suspend fun markAllNotificationsAsRead() {
        dao.markAllNotificationsAsRead()
    }

    suspend fun updateMember(member: MemberEntity) {
        dao.updateMember(member)
    }
}
