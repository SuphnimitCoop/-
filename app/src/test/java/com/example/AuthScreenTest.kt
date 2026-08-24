package com.example

import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.domain.model.UserAccount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthScreenTest {

    private val sampleMember = MemberEntity(
        memberCode = "MB-001",
        fullName = "นายสมชาย มีสุข",
        phone = "081-234-5678",
        farmType = "ฟาร์มไก่ไข่ (Egg Farm)",
        totalAnimals = 500,
        mortalityCount = 10,
        feedBagsUsed = 25,
        cumulativeYield = 420.0,
        groupAvgYield = 400.0,
        supplyCost = 1500.0,
        excessSavings = 1250.0
    )

    private val sampleContracts = listOf(
        LoanContractEntity(
            contractNo = "CN-2024-001",
            memberCode = "MB-001",
            contractDate = "2024-01-10",
            overdueInterest = 200.0,
            penaltyFee = 50.0,
            currentInterest = 150.0,
            principal = 15000.0,
            status = "Active"
        ),
        LoanContractEntity(
            contractNo = "CN-2024-002",
            memberCode = "MB-001",
            contractDate = "2024-02-15",
            overdueInterest = 0.0,
            penaltyFee = 0.0,
            currentInterest = 100.0,
            principal = 8000.0,
            status = "Active"
        )
    )

    @Test
    fun testUserAccountModel_withMemberAssociation() {
        val user = UserAccount(
            email = "somchai.meesuk@gmail.com",
            displayName = "นายสมชาย มีสุข",
            role = "Cooperative Member (MB-001)",
            avatarUrl = null,
            isSignedIn = true,
            memberCode = "MB-001",
            uid = "fb_uid_test_12345"
        )

        assertEquals("somchai.meesuk@gmail.com", user.email)
        assertEquals("นายสมชาย มีสุข", user.displayName)
        assertEquals("MB-001", user.memberCode)
        assertEquals("fb_uid_test_12345", user.uid)
        assertTrue(user.isSignedIn)
    }

    @Test
    fun testUserAccount_signOutToggle() {
        val activeUser = UserAccount(
            email = "somchai.meesuk@gmail.com",
            displayName = "นายสมชาย มีสุข",
            role = "Cooperative Member (MB-001)",
            avatarUrl = null,
            isSignedIn = true,
            memberCode = "MB-001",
            uid = "fb_uid_test_12345"
        )
        assertTrue(activeUser.isSignedIn)

        val signedOutUser = activeUser.copy(isSignedIn = false)
        org.junit.Assert.assertFalse(signedOutUser.isSignedIn)
        assertEquals("somchai.meesuk@gmail.com", signedOutUser.email)
    }

    @Test
    fun testDebtCalculations_forActiveMember() {
        val activeContracts = sampleContracts.filter { it.status.equals("Active", ignoreCase = true) }
        val totalDebtRemaining = activeContracts.sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
        val totalPrincipalRemaining = activeContracts.sumOf { it.principal }
        val totalInterestFees = activeContracts.sumOf { it.overdueInterest + it.penaltyFee + it.currentInterest }

        // CN-2024-001: 15000 + 200 + 50 + 150 = 15400
        // CN-2024-002: 8000 + 0 + 0 + 100 = 8100
        // Total: 23500
        assertEquals(23500.0, totalDebtRemaining, 0.01)
        assertEquals(23000.0, totalPrincipalRemaining, 0.01)
        assertEquals(500.0, totalInterestFees, 0.01)
    }
}
