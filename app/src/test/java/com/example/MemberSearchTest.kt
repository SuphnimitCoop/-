package com.example

import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemberSearchTest {

    private val sampleMembers = listOf(
        MemberEntity(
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
        ),
        MemberEntity(
            memberCode = "MB-002",
            fullName = "นางสมศรี มีสุข",
            phone = "089-876-5432",
            farmType = "ข้าวโพดเลี้ยงสัตว์",
            totalAnimals = 600,
            mortalityCount = 15,
            feedBagsUsed = 30,
            cumulativeYield = 550.0,
            groupAvgYield = 500.0,
            supplyCost = 2000.0,
            excessSavings = 400.0
        ),
        MemberEntity(
            memberCode = "MB-003",
            fullName = "นายประเสริฐ ร่ำรวย",
            phone = "086-111-2233",
            farmType = "โคนม",
            totalAnimals = 20,
            mortalityCount = 0,
            feedBagsUsed = 100,
            cumulativeYield = 300.0,
            groupAvgYield = 280.0,
            supplyCost = 5000.0,
            excessSavings = 0.0
        )
    )

    private val sampleContracts = listOf(
        LoanContractEntity(
            contractNo = "CN-2024-001",
            memberCode = "MB-001",
            contractDate = "2024-02-01",
            principal = 15000.0,
            currentInterest = 120.0,
            overdueInterest = 0.0,
            penaltyFee = 0.0,
            status = "Active"
        ),
        LoanContractEntity(
            contractNo = "CN-2024-002",
            memberCode = "MB-002",
            contractDate = "2024-04-01",
            principal = 0.0,
            currentInterest = 0.0,
            overdueInterest = 0.0,
            penaltyFee = 0.0,
            status = "Closed"
        )
    )

    @Test
    fun searchByMemberId_matchesCorrectMember() {
        val query = "MB-001".lowercase()
        val result = sampleMembers.filter {
            it.memberCode.lowercase().contains(query) || it.fullName.lowercase().contains(query)
        }
        assertEquals(1, result.size)
        assertEquals("นายสมหมาย ใจดี", result.first().fullName)
    }

    @Test
    fun searchByName_matchesCorrectMember() {
        val query = "สมศรี".lowercase()
        val result = sampleMembers.filter {
            it.memberCode.lowercase().contains(query) || it.fullName.lowercase().contains(query)
        }
        assertEquals(1, result.size)
        assertEquals("MB-002", result.first().memberCode)
    }

    @Test
    fun calculateOutstandingDebt_accuratelyIdentifiesActiveContracts() {
        val debtMap = sampleContracts.groupBy { it.memberCode }.mapValues { entry ->
            entry.value.filter { it.status.equals("Active", ignoreCase = true) }
                .sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
        }

        assertEquals(15120.0, debtMap["MB-001"] ?: 0.0, 0.01)
        assertEquals(0.0, debtMap["MB-002"] ?: 0.0, 0.01)
        assertEquals(0.0, debtMap["MB-003"] ?: 0.0, 0.01)
    }

    @Test
    fun filterWithDebt_filtersAccurately() {
        val debtMap = sampleContracts.groupBy { it.memberCode }.mapValues { entry ->
            entry.value.filter { it.status.equals("Active", ignoreCase = true) }
                .sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
        }

        val withDebt = sampleMembers.filter { (debtMap[it.memberCode] ?: 0.0) > 0.0 }
        val debtFree = sampleMembers.filter { (debtMap[it.memberCode] ?: 0.0) <= 0.0 }

        assertEquals(1, withDebt.size)
        assertEquals("MB-001", withDebt.first().memberCode)
        assertEquals(2, debtFree.size)
    }
}
