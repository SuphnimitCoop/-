package com.example

import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.domain.export.TransactionCsvExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionCsvExporterTest {

    private val sampleMember = MemberEntity(
        memberCode = "MB-001",
        fullName = "นายสมหมาย ใจดี",
        phone = "081-234-5678",
        farmType = "ข้าวหอมมะลิ",
        totalAnimals = 500,
        mortalityCount = 10,
        feedBagsUsed = 25,
        cumulativeYield = 420.0,
        groupAvgYield = 400.0,
        supplyCost = 1500.0,
        excessSavings = 1250.0
    )

    private val sampleLogs = listOf(
        TransactionLogEntity(
            transactionId = 101,
            saleId = "SL-2024-001",
            memberCode = "MB-001",
            memberName = "นายสมหมาย ใจดี",
            grossIncome = 15000.0,
            tierName = "Tier 3 (10,001 - 20,000 บาท)",
            tierRatePercent = 0.20,
            rawDeduction = 3000.0,
            floorGuaranteeApplied = false,
            finalDeduction = 3000.0,
            memberNetIncome = 12000.0,
            excessAmount = 250.0,
            status = "สำเร็จ (Settled)",
            jsonPayload = "หักชำระสัญญา CN-2024-001 ครบถ้วน",
            timestamp = 1708000000000L,
            formattedDate = "2024-02-15 10:30"
        ),
        TransactionLogEntity(
            transactionId = 102,
            saleId = "SL-2024-002",
            memberCode = "MB-001",
            memberName = "นายสมหมาย ใจดี",
            grossIncome = 2500.0,
            tierName = "Tier 1 (ต่ำกว่า 5,000 บาท)",
            tierRatePercent = 0.10,
            rawDeduction = 250.0,
            floorGuaranteeApplied = true,
            finalDeduction = 1500.0,
            memberNetIncome = 1000.0,
            excessAmount = 0.0,
            status = "สำเร็จ (Settled)",
            jsonPayload = "คุ้มครองรายได้ขั้นต่ำ 1,000 บาท",
            timestamp = 1708100000000L,
            formattedDate = "2024-02-16 14:15"
        )
    )

    @Test
    fun testGenerateMemberTransactionCsv_containsUtf8Bom() {
        val csv = TransactionCsvExporter.generateMemberTransactionCsv(sampleLogs, sampleMember)
        assertTrue("CSV must start with UTF-8 BOM for Excel Thai language support", csv.startsWith("\uFEFF"))
    }

    @Test
    fun testGenerateMemberTransactionCsv_containsHeadersAndMemberInfo() {
        val csv = TransactionCsvExporter.generateMemberTransactionCsv(sampleLogs, sampleMember)
        assertTrue(csv.contains("MB-001"))
        assertTrue(csv.contains("นายสมหมาย ใจดี"))
        assertTrue(csv.contains("ลำดับ (No.)"))
        assertTrue(csv.contains("รหัสธุรกรรม (Transaction ID)"))
        assertTrue(csv.contains("ยอดหักชำระหนี้สุทธิ (Final Debt Repayment THB)"))
        assertTrue(csv.contains("เงินสุทธิถึงสมาชิก (Member Net Payout THB)"))
    }

    @Test
    fun testGenerateMemberTransactionCsv_formatsAllColumnsCorrectly() {
        val csv = TransactionCsvExporter.generateMemberTransactionCsv(sampleLogs, sampleMember)
        assertTrue(csv.contains("SL-2024-001"))
        assertTrue(csv.contains("15000.00"))
        assertTrue(csv.contains("3000.00"))
        assertTrue(csv.contains("12000.00"))
        assertTrue(csv.contains("250.00"))
        assertTrue(csv.contains("20%"))

        assertTrue(csv.contains("SL-2024-002"))
        assertTrue(csv.contains("2500.00"))
        assertTrue(csv.contains("1000.00"))
        assertTrue(csv.contains("ใช่ (คุ้มครอง 1,000 บาท)"))
    }

    @Test
    fun testGenerateMemberTransactionCsv_handlesQuotesAndCommas() {
        val customLog = TransactionLogEntity(
            transactionId = 103,
            saleId = "SL-SPECIAL",
            memberCode = "MB-001",
            memberName = "นายสมหมาย ใจดี",
            grossIncome = 5000.0,
            tierName = "Tier 2",
            tierRatePercent = 0.15,
            rawDeduction = 750.0,
            floorGuaranteeApplied = false,
            finalDeduction = 750.0,
            memberNetIncome = 4250.0,
            excessAmount = 0.0,
            status = "สำเร็จ",
            jsonPayload = "บันทึกพิเศษ, มีเครื่องหมาย \"คำพูด\" และคอมม่า",
            timestamp = 1708200000000L,
            formattedDate = "2024-02-17 09:00"
        )
        val csv = TransactionCsvExporter.generateMemberTransactionCsv(listOf(customLog), sampleMember)
        assertTrue(csv.contains("\"บันทึกพิเศษ, มีเครื่องหมาย \"\"คำพูด\"\" และคอมม่า\""))
    }

    @Test
    fun testGenerateMemberTransactionCsv_emptyLogs() {
        val csv = TransactionCsvExporter.generateMemberTransactionCsv(emptyList(), sampleMember)
        assertTrue(csv.contains("จำนวนรายการธุรกรรมทั้งหมด: 0 รายการ"))
        assertTrue(csv.contains("รหัสธุรกรรม (Transaction ID)"))
    }
}
