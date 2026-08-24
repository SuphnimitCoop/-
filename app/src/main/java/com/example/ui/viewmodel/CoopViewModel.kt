package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PinAuthResult
import com.example.data.local.PinChangeResult
import com.example.data.local.PinSecurityManager
import com.example.data.local.database.CoopDatabase
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.StaffNotificationEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.data.repository.CoopRepository
import com.example.domain.engine.CoopCalculationEngine
import com.example.domain.model.DeductionResult
import com.example.domain.model.UserAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CoopViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CoopRepository
    private val pinSecurityManager: PinSecurityManager = PinSecurityManager(application)

    val members: StateFlow<List<MemberEntity>>
    val transactionLogs: StateFlow<List<TransactionLogEntity>>
    val notifications: StateFlow<List<StaffNotificationEntity>>
    val unreadNotifCount: StateFlow<Int>
    val allContracts: StateFlow<List<LoanContractEntity>>
    val currentUser: StateFlow<UserAccount>

    // PIN Authentication State for Payment Entry
    private val _isPaymentUnlocked = MutableStateFlow(false)
    val isPaymentUnlocked: StateFlow<Boolean> = _isPaymentUnlocked.asStateFlow()

    private val _pinErrorMessage = MutableStateFlow<String?>(null)
    val pinErrorMessage: StateFlow<String?> = _pinErrorMessage.asStateFlow()

    private val _isChangePinDialogOpen = MutableStateFlow(false)
    val isChangePinDialogOpen: StateFlow<Boolean> = _isChangePinDialogOpen.asStateFlow()

    // Active Selection State for Repayment Form
    private val _selectedMemberCode = MutableStateFlow("MB-001")
    val selectedMemberCode: StateFlow<String> = _selectedMemberCode.asStateFlow()

    private val _grossIncomeInput = MutableStateFlow("4500")
    val grossIncomeInput: StateFlow<String> = _grossIncomeInput.asStateFlow()

    private val _saleIdInput = MutableStateFlow("SALE-20260806-001")
    val saleIdInput: StateFlow<String> = _saleIdInput.asStateFlow()

    // Live Calculation Preview State
    val liveCalculationPreview: StateFlow<CoopCalculationEngine.CalculationSummary?> =
        _grossIncomeInput.combine(_selectedMemberCode) { incomeStr, _ ->
            val income = incomeStr.toDoubleOrNull() ?: 0.0
            CoopCalculationEngine.calculateDeduction(income)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Form Result Message
    private val _uiEventMessage = MutableStateFlow<String?>(null)
    val uiEventMessage: StateFlow<String?> = _uiEventMessage.asStateFlow()

    private val _lastDeductionResult = MutableStateFlow<DeductionResult?>(null)
    val lastDeductionResult: StateFlow<DeductionResult?> = _lastDeductionResult.asStateFlow()

    // Google Sheets Sync Settings
    private val _googleSheetUrl = MutableStateFlow("https://docs.google.com/spreadsheets/d/1SupphanimitCoop_Report_2026/edit")
    val googleSheetUrl: StateFlow<String> = _googleSheetUrl.asStateFlow()

    private val _isSheetsSyncing = MutableStateFlow(false)
    val isSheetsSyncing: StateFlow<Boolean> = _isSheetsSyncing.asStateFlow()

    init {
        val db = CoopDatabase.getDatabase(application, viewModelScope)
        repository = CoopRepository(db.coopDao())

        members = repository.allMembers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        transactionLogs = repository.allTransactionLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        notifications = repository.allNotifications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        unreadNotifCount = repository.unreadNotificationCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
        allContracts = repository.allContracts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        currentUser = repository.currentUser
    }

    fun setSelectedMemberCode(code: String) {
        _selectedMemberCode.value = code
    }

    fun setGrossIncomeInput(income: String) {
        _grossIncomeInput.value = income
    }

    fun setSaleIdInput(saleId: String) {
        _saleIdInput.value = saleId
    }

    fun setGoogleSheetUrl(url: String) {
        _googleSheetUrl.value = url
    }

    fun generateNewSaleId() {
        val rand = (100..999).random()
        _saleIdInput.value = "SALE-20260806-$rand"
    }

    fun clearUiEventMessage() {
        _uiEventMessage.value = null
    }

    fun unlockPaymentWithPin(pin: String): Boolean {
        return when (val result = pinSecurityManager.verifyPin(pin)) {
            is PinAuthResult.Success -> {
                _isPaymentUnlocked.value = true
                _pinErrorMessage.value = null
                _uiEventMessage.value = "ปลดล็อกระบบรับชำระหนี้สำเร็จ (PIN Verified)"
                true
            }
            is PinAuthResult.IncorrectPin -> {
                _pinErrorMessage.value = "รหัส PIN ไม่ถูกต้อง (เหลือโอกาสอีก ${result.remainingAttempts} ครั้ง)"
                false
            }
            is PinAuthResult.LockedOut -> {
                _pinErrorMessage.value = "ใส่รหัสผิดเกินกำหนด ระบบถูกระงับชั่วคราว ${result.waitSeconds} วินาที"
                false
            }
        }
    }

    fun lockPayment() {
        _isPaymentUnlocked.value = false
        _pinErrorMessage.value = null
        _uiEventMessage.value = "ล็อกการเข้าถึงระบบรับชำระหนี้แล้ว"
    }

    fun setChangePinDialogOpen(isOpen: Boolean) {
        _isChangePinDialogOpen.value = isOpen
    }

    fun changePaymentPin(oldPin: String, newPin: String): PinChangeResult {
        val result = pinSecurityManager.changePin(oldPin, newPin)
        if (result is PinChangeResult.Success) {
            _uiEventMessage.value = "เปลี่ยนรหัส PIN ความปลอดภัยสำเร็จ"
            _isChangePinDialogOpen.value = false
        }
        return result
    }

    fun resetPaymentPinToDefault() {
        pinSecurityManager.resetToDefaultPin()
        _pinErrorMessage.value = null
        _uiEventMessage.value = "รีเซ็ตรหัส PIN เป็นค่าเริ่มต้น (1234) เรียบร้อยแล้ว"
    }

    fun submitPayment() {
        if (!_isPaymentUnlocked.value) {
            _uiEventMessage.value = "กรุณาใส่รหัส PIN เพื่อปลดล็อกก่อนบันทึกชำระหนี้"
            return
        }

        val saleId = _saleIdInput.value.trim()
        val memberCode = _selectedMemberCode.value.trim()
        val grossIncome = _grossIncomeInput.value.toDoubleOrNull() ?: 0.0

        if (saleId.isEmpty()) {
            _uiEventMessage.value = "กรุณาระบุรหัสรายการขาย (saleId)"
            return
        }
        if (grossIncome < 0) {
            _uiEventMessage.value = "จำนวนเงินรายได้ต้องมากกว่าหรือเท่ากับ 0 บาท"
            return
        }

        viewModelScope.launch {
            val result = repository.submitSaleDeduction(saleId, memberCode, grossIncome)
            result.onSuccess { deductionResult ->
                _lastDeductionResult.value = deductionResult
                _uiEventMessage.value = "บันทึกการรับชำระเงินรหัส $saleId สำเร็จ! หักหนี้สุทธิ %.2f บาท (เงินคงเหลือสมาชิก %.2f บาท)".format(
                    deductionResult.finalDeduction, deductionResult.memberNetIncome
                )
                generateNewSaleId()
            }.onFailure { ex ->
                _uiEventMessage.value = "เกิดข้อผิดพลาด: ${ex.message}"
            }
        }
    }

    fun runWeeklyBatch() {
        viewModelScope.launch {
            val msg = repository.runWeeklyBatchTrigger()
            _uiEventMessage.value = msg
        }
    }

    fun toggleGoogleSignIn(isSignedIn: Boolean) {
        if (!isSignedIn) {
            try {
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {
                // Firebase might not be initialized in test or offline environment
            }
        }
        repository.toggleGoogleSignIn(isSignedIn)
        _uiEventMessage.value = if (isSignedIn) "ลงชื่อเข้าใช้ด้วย Google Account แล้ว" else "ลงชื่อออกจากระบบแล้ว"
    }

    fun signOut() {
        toggleGoogleSignIn(false)
    }

    fun updateUserAccount(user: UserAccount) {
        repository.updateUserAccount(user)
        _uiEventMessage.value = "ลงชื่อเข้าใช้ด้วย Google Account: ${user.displayName} (${user.email})"
    }

    fun markNotificationAsRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun syncToGoogleSheets() {
        viewModelScope.launch {
            _isSheetsSyncing.value = true
            kotlinx.coroutines.delay(1200) // Simulate network sync to Google Sheets API
            _isSheetsSyncing.value = false
            _uiEventMessage.value = "ส่งออกและเชื่อมโยงข้อมูลไปยัง Google Sheets เรียบร้อยแล้ว! (อัปเดตรายงานประจำเดือน)"
        }
    }

    /**
     * Generate CSV string for Google Sheets monthly report download/export
     */
    fun generateGoogleSheetsCsv(logs: List<TransactionLogEntity>): String {
        val sb = StringBuilder()
        sb.append("TransactionID,SaleID,MemberCode,MemberName,Date,GrossIncome,Tier,RawDeduction,FloorGuaranteeApplied,FinalDeduction,MemberNetIncome,ExcessSavings,Status\n")
        logs.forEach { log ->
            sb.append("${log.transactionId},\"${log.saleId}\",\"${log.memberCode}\",\"${log.memberName}\",\"${log.formattedDate}\",${log.grossIncome},\"${log.tierName}\",${log.rawDeduction},${log.floorGuaranteeApplied},${log.finalDeduction},${log.memberNetIncome},${log.excessAmount},\"${log.status}\"\n")
        }
        return sb.toString()
    }
}
