package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PinAuthResult
import com.example.data.local.PinChangeResult
import com.example.data.local.PinSecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PinSecurityManagerTest {

    private lateinit var pinManager: PinSecurityManager
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        // Clear shared preferences
        context.getSharedPreferences("coop_security_pin_store", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        pinManager = PinSecurityManager(context)
    }

    @Test
    fun testDefaultPinVerification() {
        val result = pinManager.verifyPin("1234")
        assertTrue("Default PIN 1234 should verify successfully", result is PinAuthResult.Success)
    }

    @Test
    fun testIncorrectPinFails() {
        val result = pinManager.verifyPin("9999")
        assertTrue("Incorrect PIN should return PinAuthResult.IncorrectPin", result is PinAuthResult.IncorrectPin)
        assertEquals(4, (result as PinAuthResult.IncorrectPin).remainingAttempts)
    }

    @Test
    fun testChangePinSuccess() {
        val changeResult = pinManager.changePin(oldPin = "1234", newPin = "5678")
        assertTrue("Changing PIN with valid old PIN should succeed", changeResult is PinChangeResult.Success)

        val verifyNew = pinManager.verifyPin("5678")
        assertTrue("New PIN 5678 should verify successfully", verifyNew is PinAuthResult.Success)

        val verifyOld = pinManager.verifyPin("1234")
        assertTrue("Old PIN 1234 should now fail", verifyOld is PinAuthResult.IncorrectPin)
    }

    @Test
    fun testChangePinInvalidOldPin() {
        val changeResult = pinManager.changePin(oldPin = "0000", newPin = "5678")
        assertTrue("Changing PIN with wrong old PIN should fail", changeResult is PinChangeResult.InvalidOldPin)
    }

    @Test
    fun testResetToDefaultPin() {
        pinManager.changePin(oldPin = "1234", newPin = "9876")
        pinManager.resetToDefaultPin()

        val verifyDefault = pinManager.verifyPin("1234")
        assertTrue("After reset, default PIN 1234 should work", verifyDefault is PinAuthResult.Success)
    }
}
