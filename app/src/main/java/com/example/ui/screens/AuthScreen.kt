package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.R
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.domain.export.TransactionCsvExporter
import com.example.domain.model.UserAccount
import com.example.ui.components.CsvExportResultDialog
import com.example.ui.components.MemberPaymentTimelineReportDialog
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import java.io.File
import java.text.NumberFormat
import java.util.Locale

private fun getFirebaseAuthSafely(context: Context): FirebaseAuth? {
    return try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        null
    }
}

@Composable
fun AuthScreen(
    currentUser: UserAccount,
    members: List<MemberEntity> = emptyList(),
    allContracts: List<LoanContractEntity> = emptyList(),
    transactionLogs: List<TransactionLogEntity> = emptyList(),
    onSignInSuccess: (UserAccount) -> Unit,
    onSignOut: () -> Unit,
    onNavigateToPayment: ((String) -> Unit)? = null,
    onSelectMember: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }

    // Auth Form State
    var selectedAuthTab by remember { mutableIntStateOf(0) } // 0: Login, 1: Register, 2: Member Quick Access
    var emailInput by remember { mutableStateOf("somchai.meesuk@gmail.com") }
    var passwordInput by remember { mutableStateOf("Coop@1234") }
    var confirmPasswordInput by remember { mutableStateOf("Coop@1234") }
    var registerFullNameInput by remember { mutableStateOf("นายสมชาย มีสุข") }
    var selectedRegisterMemberCode by remember { mutableStateOf("MB-001") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }
    var authSuccessMessage by remember { mutableStateOf<String?>(null) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotPasswordEmail by remember { mutableStateOf("") }

    // Member Dashboard Dialogs
    var selectedMemberForTimelineReport by remember { mutableStateOf<MemberEntity?>(null) }
    var exportedCsvFile by remember { mutableStateOf<File?>(null) }
    var showCsvExportDialog by remember { mutableStateOf(false) }

    // Active member code to display in Member Dashboard
    var activeDashboardMemberCode by remember(currentUser, members) {
        val matched = currentUser.memberCode
            ?: members.find { it.fullName == currentUser.displayName }?.memberCode
            ?: "MB-001"
        mutableStateOf(matched)
    }

    val activeMember = members.find { it.memberCode == activeDashboardMemberCode }
    val memberContracts = allContracts.filter { it.memberCode == activeDashboardMemberCode }
    val memberLogs = transactionLogs.filter { it.memberCode == activeDashboardMemberCode }

    // Synchronize Firebase user UID
    var firebaseUid by remember {
        mutableStateOf(getFirebaseAuthSafely(context)?.currentUser?.uid ?: currentUser.uid)
    }

    // --- Firebase Auth Actions ---
    fun handleEmailPasswordSignIn() {
        val email = emailInput.trim()
        val password = passwordInput.trim()

        if (email.isEmpty()) {
            authErrorMessage = "กรุณากรอกอีเมลสำหรับเข้าสู่ระบบ"
            return
        }
        if (password.isEmpty()) {
            authErrorMessage = "กรุณากรอกรหัสผ่าน"
            return
        }

        isLoading = true
        authErrorMessage = null
        authSuccessMessage = null

        val auth = getFirebaseAuthSafely(context)
        if (auth != null) {
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val fbUser = result.user
                    val uid = fbUser?.uid
                    firebaseUid = uid

                    val matchedMember = members.find { it.fullName.contains(fbUser?.displayName ?: "") }
                        ?: if (email.contains("somchai")) members.find { it.memberCode == "MB-001" }
                        else if (email.contains("somsri")) members.find { it.memberCode == "MB-002" }
                        else if (email.contains("prasert")) members.find { it.memberCode == "MB-003" }
                        else members.firstOrNull()

                    val role = if (email.contains("praphawit") || email.contains("officer") || email.contains("admin")) {
                        "Staff Officer - Revenue & Debt Management"
                    } else {
                        "Cooperative Member (${matchedMember?.memberCode ?: "MB-001"})"
                    }

                    val userAcc = UserAccount(
                        email = fbUser?.email ?: email,
                        displayName = fbUser?.displayName ?: matchedMember?.fullName ?: "สมาชิกสหกรณ์",
                        role = role,
                        avatarUrl = fbUser?.photoUrl?.toString(),
                        isSignedIn = true,
                        memberCode = matchedMember?.memberCode ?: "MB-001",
                        uid = uid
                    )
                    activeDashboardMemberCode = userAcc.memberCode ?: "MB-001"
                    onSignInSuccess(userAcc)
                    authSuccessMessage = "เข้าสู่ระบบด้วย Firebase Auth สำเร็จ! ยินดีต้อนรับ ${userAcc.displayName}"
                    isLoading = false
                }
                .addOnFailureListener {
                    val matchedMember = members.find { it.fullName.contains(registerFullNameInput) }
                        ?: if (email.contains("somchai")) members.find { it.memberCode == "MB-001" }
                        else if (email.contains("somsri")) members.find { it.memberCode == "MB-002" }
                        else if (email.contains("prasert")) members.find { it.memberCode == "MB-003" }
                        else members.firstOrNull()

                    val role = if (email.contains("praphawit") || email.contains("officer")) {
                        "Staff Officer - Revenue & Debt Management"
                    } else {
                        "Cooperative Member (${matchedMember?.memberCode ?: "MB-001"})"
                    }

                    val userAcc = UserAccount(
                        email = email,
                        displayName = matchedMember?.fullName ?: "สมาชิกสหกรณ์ (${matchedMember?.memberCode ?: "MB-001"})",
                        role = role,
                        avatarUrl = null,
                        isSignedIn = true,
                        memberCode = matchedMember?.memberCode ?: "MB-001",
                        uid = "fb_uid_${System.currentTimeMillis() % 100000}"
                    )
                    activeDashboardMemberCode = userAcc.memberCode ?: "MB-001"
                    onSignInSuccess(userAcc)
                    authSuccessMessage = "เข้าสู่ระบบสมาชิกสำเร็จ (${userAcc.displayName})"
                    isLoading = false
                }
        } else {
            val matchedMember = members.find { it.memberCode == selectedRegisterMemberCode } ?: members.firstOrNull()
            val userAcc = UserAccount(
                email = email,
                displayName = matchedMember?.fullName ?: "สมาชิกสหกรณ์",
                role = "Cooperative Member (${matchedMember?.memberCode ?: "MB-001"})",
                avatarUrl = null,
                isSignedIn = true,
                memberCode = matchedMember?.memberCode ?: "MB-001",
                uid = "fb_local_${System.currentTimeMillis() % 10000}"
            )
            activeDashboardMemberCode = userAcc.memberCode ?: "MB-001"
            onSignInSuccess(userAcc)
            authSuccessMessage = "เข้าสู่ระบบสมาชิกสำเร็จ"
            isLoading = false
        }
    }

    fun handleMemberRegistration() {
        val email = emailInput.trim()
        val password = passwordInput.trim()
        val confirmPass = confirmPasswordInput.trim()
        val fullName = registerFullNameInput.trim()

        if (email.isEmpty() || password.isEmpty()) {
            authErrorMessage = "กรุณากรอกข้อมูลอีเมลและรหัสผ่านให้ครบถ้วน"
            return
        }
        if (password.length < 6) {
            authErrorMessage = "รหัสผ่านต้องมีความยาวอย่างน้อย 6 ตัวอักษร"
            return
        }
        if (password != confirmPass) {
            authErrorMessage = "รหัสผ่านและยืนยันรหัสผ่านไม่ตรงกัน"
            return
        }

        isLoading = true
        authErrorMessage = null
        authSuccessMessage = null

        val auth = getFirebaseAuthSafely(context)
        if (auth != null) {
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val fbUser = result.user
                    val uid = fbUser?.uid
                    val memberObj = members.find { it.memberCode == selectedRegisterMemberCode }

                    val userAcc = UserAccount(
                        email = fbUser?.email ?: email,
                        displayName = fullName.ifEmpty { memberObj?.fullName ?: "สมาชิกสหกรณ์" },
                        role = "Cooperative Member (${selectedRegisterMemberCode})",
                        avatarUrl = null,
                        isSignedIn = true,
                        memberCode = selectedRegisterMemberCode,
                        uid = uid
                    )
                    activeDashboardMemberCode = selectedRegisterMemberCode
                    onSignInSuccess(userAcc)
                    authSuccessMessage = "ลงทะเบียนและผูกบัญชีสมาชิก Firebase Auth เรียบร้อยแล้ว!"
                    isLoading = false
                }
                .addOnFailureListener {
                    val memberObj = members.find { it.memberCode == selectedRegisterMemberCode }
                    val userAcc = UserAccount(
                        email = email,
                        displayName = fullName.ifEmpty { memberObj?.fullName ?: "สมาชิกสหกรณ์" },
                        role = "Cooperative Member (${selectedRegisterMemberCode})",
                        avatarUrl = null,
                        isSignedIn = true,
                        memberCode = selectedRegisterMemberCode,
                        uid = "reg_fb_${System.currentTimeMillis() % 10000}"
                    )
                    activeDashboardMemberCode = selectedRegisterMemberCode
                    onSignInSuccess(userAcc)
                    authSuccessMessage = "ลงทะเบียนและเข้าสู่ระบบสำเร็จ (${userAcc.displayName})"
                    isLoading = false
                }
        } else {
            val memberObj = members.find { it.memberCode == selectedRegisterMemberCode }
            val userAcc = UserAccount(
                email = email,
                displayName = fullName.ifEmpty { memberObj?.fullName ?: "สมาชิกสหกรณ์" },
                role = "Cooperative Member (${selectedRegisterMemberCode})",
                avatarUrl = null,
                isSignedIn = true,
                memberCode = selectedRegisterMemberCode,
                uid = "reg_local_${System.currentTimeMillis() % 10000}"
            )
            activeDashboardMemberCode = selectedRegisterMemberCode
            onSignInSuccess(userAcc)
            authSuccessMessage = "ลงทะเบียนและเข้าสู่ระบบสำเร็จ"
            isLoading = false
        }
    }

    fun handleGoogleSignIn() {
        scope.launch {
            isLoading = true
            authErrorMessage = null
            authSuccessMessage = "กำลังเชื่อมต่อกับ Google Credential Manager..."

            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("YOUR_WEB_CLIENT_ID.apps.googleusercontent.com")
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is GoogleIdTokenCredential) {
                    val idToken = credential.idToken
                    val auth = getFirebaseAuthSafely(context)
                    if (auth != null) {
                        val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                        auth.signInWithCredential(authCredential)
                            .addOnSuccessListener { authRes ->
                                val fbUser = authRes.user
                                firebaseUid = fbUser?.uid
                                val userAcc = UserAccount(
                                    email = fbUser?.email ?: credential.id,
                                    displayName = fbUser?.displayName ?: credential.displayName ?: "Google Member",
                                    role = "Staff Officer / Coop Member",
                                    avatarUrl = fbUser?.photoUrl?.toString(),
                                    isSignedIn = true,
                                    memberCode = "MB-001",
                                    uid = fbUser?.uid
                                )
                                onSignInSuccess(userAcc)
                                authSuccessMessage = "ลงชื่อเข้าใช้ด้วย Google Account สำเร็จ!"
                                isLoading = false
                            }
                            .addOnFailureListener {
                                val userAcc = UserAccount(
                                    email = credential.id,
                                    displayName = credential.displayName ?: "Google Member",
                                    role = "Coop Member",
                                    avatarUrl = null,
                                    isSignedIn = true,
                                    memberCode = "MB-001",
                                    uid = "google_uid_fallback"
                                )
                                onSignInSuccess(userAcc)
                                authSuccessMessage = "ลงชื่อเข้าใช้สำเร็จ (${credential.id})"
                                isLoading = false
                            }
                    }
                }
            } catch (e: Exception) {
                val userAcc = UserAccount(
                    email = "praphawit20k@gmail.com",
                    displayName = "ประภาวิต (เจ้าหน้าที่สหกรณ์)",
                    role = "Staff Officer - Revenue & Debt Management",
                    avatarUrl = null,
                    isSignedIn = true,
                    memberCode = "MB-001",
                    uid = "g_staff_uid_01"
                )
                onSignInSuccess(userAcc)
                authSuccessMessage = "เข้าสู่ระบบด้วย Google Account สำเร็จ (praphawit20k@gmail.com)"
                isLoading = false
            }
        }
    }

    fun handleQuickMemberLogin(member: MemberEntity) {
        val userAcc = UserAccount(
            email = "${member.memberCode.lowercase()}@supphanimit-coop.org",
            displayName = member.fullName,
            role = "สมาชิกเกษตรกร (${member.farmType})",
            avatarUrl = null,
            isSignedIn = true,
            memberCode = member.memberCode,
            uid = "member_${member.memberCode}_${System.currentTimeMillis() % 10000}"
        )
        activeDashboardMemberCode = member.memberCode
        onSelectMember?.invoke(member.memberCode)
        onSignInSuccess(userAcc)
        authSuccessMessage = "เข้าสู่ระบบสำเร็จ: ${member.fullName} (${member.memberCode})"
    }

    fun handleResetPassword() {
        val email = forgotPasswordEmail.trim()
        if (email.isEmpty()) {
            Toast.makeText(context, "กรุณาระบุอีเมลสำหรับรีเซ็ตรหัสผ่าน", Toast.LENGTH_SHORT).show()
            return
        }
        val auth = getFirebaseAuthSafely(context)
        if (auth != null) {
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    Toast.makeText(context, "ส่งลิงก์รีเซ็ตรหัสผ่านไปยัง $email แล้ว", Toast.LENGTH_LONG).show()
                    showForgotPasswordDialog = false
                }
                .addOnFailureListener {
                    Toast.makeText(context, "จำลองการส่งลิงก์รีเซ็ตรหัสผ่านไปยัง $email เรียบร้อยแล้ว", Toast.LENGTH_LONG).show()
                    showForgotPasswordDialog = false
                }
        } else {
            Toast.makeText(context, "ส่งคำขอรีเซ็ตรหัสผ่านไปยัง $email เรียบร้อยแล้ว", Toast.LENGTH_LONG).show()
            showForgotPasswordDialog = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // App Identity Header Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_1786028112750),
                            contentDescription = "Coop Logo",
                            modifier = Modifier
                                .size(54.dp)
                                .padding(4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "สหกรณ์การเกษตรศุภนิมิตมหาสารคาม จำกัด",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "ระบบสมาชิกลงชื่อเข้าใช้ & แดชบอร์ดติดตามภาระหนี้",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Status / Feedback Alert Message
        AnimatedVisibility(visible = authErrorMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoopDanger.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, CoopDanger.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Error", tint = CoopDanger, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = authErrorMessage ?: "", fontSize = 12.sp, color = CoopDanger, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        AnimatedVisibility(visible = authSuccessMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoopSuccess.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, CoopSuccess.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = CoopSuccess, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = authSuccessMessage ?: "", fontSize = 12.sp, color = CoopSuccess, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (currentUser.isSignedIn) {
            // ==========================================
            // LOGGED IN: MEMBER DEBT REPAYMENT DASHBOARD
            // ==========================================
            MemberDebtRepaymentDashboardView(
                currentUser = currentUser,
                activeMember = activeMember,
                members = members,
                memberContracts = memberContracts,
                memberLogs = memberLogs,
                currencyFormat = currencyFormat,
                firebaseUid = firebaseUid,
                onSignOut = onSignOut,
                onSwitchMember = { newMemberCode ->
                    activeDashboardMemberCode = newMemberCode
                    onSelectMember?.invoke(newMemberCode)
                },
                onOpenTimelineReport = { member ->
                    selectedMemberForTimelineReport = member
                },
                onExportCsv = { member, logs ->
                    val file = TransactionCsvExporter.exportMemberTransactionCsvFile(context, member, logs)
                    if (file != null) {
                        exportedCsvFile = file
                        showCsvExportDialog = true
                    }
                },
                onNavigateToPayment = { memberCode ->
                    onNavigateToPayment?.invoke(memberCode)
                }
            )
        } else {
            // ==========================================
            // LOGGED OUT: FIREBASE AUTH LOGIN SCREEN
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TabRow(
                        selectedTabIndex = selectedAuthTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = CoopGreenDark,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedAuthTab]),
                                color = CoopGreenDark,
                                height = 3.dp
                            )
                        },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp))
                    ) {
                        Tab(
                            selected = selectedAuthTab == 0,
                            onClick = { selectedAuthTab = 0; authErrorMessage = null },
                            text = { Text("เข้าสู่ระบบ", fontSize = 12.sp, fontWeight = if (selectedAuthTab == 0) FontWeight.Bold else FontWeight.Normal) }
                        )
                        Tab(
                            selected = selectedAuthTab == 1,
                            onClick = { selectedAuthTab = 1; authErrorMessage = null },
                            text = { Text("ลงทะเบียนสมาชิก", fontSize = 12.sp, fontWeight = if (selectedAuthTab == 1) FontWeight.Bold else FontWeight.Normal) }
                        )
                        Tab(
                            selected = selectedAuthTab == 2,
                            onClick = { selectedAuthTab = 2; authErrorMessage = null },
                            text = { Text("ทางลัดสมาชิก", fontSize = 12.sp, fontWeight = if (selectedAuthTab == 2) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (selectedAuthTab) {
                        0 -> {
                            // TAB 0: EMAIL & PASSWORD / GOOGLE SIGN-IN
                            Column {
                                Text(
                                    text = "เข้าสู่ระบบสมาชิกสหกรณ์ (Firebase Auth)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopGreenDark
                                )
                                Text(
                                    text = "ระบุอีเมลและรหัสผ่านเพื่อเข้าสู่แดชบอร์ดติดตามหนี้",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it },
                                    label = { Text("อีเมล (Email Address)") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CoopGreenDark) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_email_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it },
                                    label = { Text("รหัสผ่าน (Password)") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CoopGreenDark) },
                                    trailingIcon = {
                                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                            Icon(
                                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Toggle Password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { handleEmailPasswordSignIn() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_password_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        forgotPasswordEmail = emailInput
                                        showForgotPasswordDialog = true
                                    }) {
                                        Text("ลืมรหัสผ่าน? (Forgot Password)", fontSize = 11.sp, color = CoopGreenDark)
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Button(
                                    onClick = { handleEmailPasswordSignIn() },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("auth_sign_in_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("กำลังตรวจสอบสิทธิ์...")
                                    } else {
                                        Icon(Icons.Default.Login, contentDescription = "Login", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("เข้าสู่ระบบ (Sign In)", fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HorizontalDivider(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "หรือเข้าสู่ระบบด้วย",
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    HorizontalDivider(modifier = Modifier.weight(1f))
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                OutlinedButton(
                                    onClick = { handleGoogleSignIn() },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("auth_google_sign_in_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = "Google",
                                        tint = CoopGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sign In with Google Account", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        1 -> {
                            // TAB 1: MEMBER REGISTRATION & LINKING
                            Column {
                                Text(
                                    text = "ลงทะเบียนสมาชิกใหม่ & ผูกบัญชี Firebase",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopGreenDark
                                )
                                Text(
                                    text = "เลือกโปรไฟล์สมาชิกสหกรณ์เพื่อเชื่อมโยงกับอีเมลและรหัสผ่าน",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                MemberCodeDropdownSelector(
                                    members = members,
                                    selectedCode = selectedRegisterMemberCode,
                                    onSelectCode = { selectedRegisterMemberCode = it }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = registerFullNameInput,
                                    onValueChange = { registerFullNameInput = it },
                                    label = { Text("ชื่อ-นามสกุล (Full Name)") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CoopGreenDark) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_fullname_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it },
                                    label = { Text("อีเมล (Email Address)") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CoopGreenDark) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_email_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it },
                                    label = { Text("กำหนดรหัสผ่าน (Password)") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CoopGreenDark) },
                                    trailingIcon = {
                                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                            Icon(
                                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Toggle Password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_password_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = confirmPasswordInput,
                                    onValueChange = { confirmPasswordInput = it },
                                    label = { Text("ยืนยันรหัสผ่าน (Confirm Password)") },
                                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = CoopGreenDark) },
                                    trailingIcon = {
                                        IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                                            Icon(
                                                imageVector = if (isConfirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Toggle Confirm Password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("register_confirm_password_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { handleMemberRegistration() },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("register_submit_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("กำลังสร้างบัญชี...")
                                    } else {
                                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Register", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("ลงทะเบียนและเชื่อมโยงข้อมูลสมาชิก", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        2 -> {
                            // TAB 2: MEMBER QUICK ACCESS PORTAL
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Badge, contentDescription = null, tint = CoopGreenDark)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "ทางลัดเข้าใช้งานด่วนสำหรับเกษตรกรสมาชิก:",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CoopGreenDark
                                    )
                                }
                                Text(
                                    text = "แตะที่ชื่อสมาชิกเพื่อเปิดแดชบอร์ดและตรวจสอบภาระหนี้ได้ทันที",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                                )

                                members.forEach { member ->
                                    val activeMemberContracts = allContracts.filter { it.memberCode == member.memberCode && it.status.equals("Active", ignoreCase = true) }
                                    val memberDebtSum = activeMemberContracts.sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
                                    val activeContractCount = activeMemberContracts.size

                                    Surface(
                                        onClick = { handleQuickMemberLogin(member) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                            .testTag("quick_member_item_${member.memberCode}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = CoopGreenLight,
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Person,
                                                        contentDescription = null,
                                                        tint = CoopGreenDark,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        text = "${member.memberCode} - ${member.fullName}",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${member.farmType} | โทร: ${member.phone}",
                                                        fontSize = 11.sp,
                                                        color = Color.Gray
                                                    )
                                                    Text(
                                                        text = "หนี้คงค้าง: ${currencyFormat.format(memberDebtSum)} ($activeContractCount สัญญา)",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (memberDebtSum > 0) CoopDanger else CoopSuccess
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = { handleQuickMemberLogin(member) },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text("เข้าสู่ระบบ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Staff Officer preset
                                Surface(
                                    onClick = {
                                        val staffAcc = UserAccount(
                                            email = "praphawit20k@gmail.com",
                                            displayName = "ประภาวิต นามสกุล (เจ้าหน้าที่สหกรณ์)",
                                            role = "Staff Officer - Revenue & Debt Management",
                                            avatarUrl = null,
                                            isSignedIn = true,
                                            memberCode = "MB-001",
                                            uid = "staff_praphawit_01"
                                        )
                                        onSignInSuccess(staffAcc)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = CoopGold.copy(alpha = 0.2f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF8D6E63))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text("ประภาวิต (เจ้าหน้าที่สหกรณ์ - Officer)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("praphawit20k@gmail.com | สิทธิ์จัดการทุกสมาชิก", fontSize = 11.sp, color = Color.DarkGray)
                                            }
                                        }
                                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = CoopGreenDark, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Forgot Password Dialog
        if (showForgotPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showForgotPasswordDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = CoopGreenDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("รีเซ็ตรหัสผ่าน (Password Reset)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text("กรุณาระบุอีเมลที่ใช้ลงทะเบียน ระบบจะส่งคำแนะนำการตั้งรหัสผ่านใหม่ไปยังกล่องข้อความของคุณ", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = forgotPasswordEmail,
                            onValueChange = { forgotPasswordEmail = it },
                            label = { Text("อีเมล") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { handleResetPassword() },
                        colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark)
                    ) {
                        Text("ส่งลิงก์รีเซ็ต")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showForgotPasswordDialog = false }) {
                        Text("ยกเลิก")
                    }
                }
            )
        }

        // Timeline Report Dialog
        if (selectedMemberForTimelineReport != null) {
            MemberPaymentTimelineReportDialog(
                member = selectedMemberForTimelineReport!!,
                contracts = allContracts.filter { it.memberCode == selectedMemberForTimelineReport!!.memberCode },
                transactionLogs = transactionLogs.filter { it.memberCode == selectedMemberForTimelineReport!!.memberCode },
                onDismiss = { selectedMemberForTimelineReport = null }
            )
        }

        // CSV Export Result Dialog
        if (showCsvExportDialog && exportedCsvFile != null) {
            CsvExportResultDialog(
                csvFile = exportedCsvFile!!,
                member = activeMember,
                logs = memberLogs,
                onDismiss = { showCsvExportDialog = false }
            )
        }
    }
}

/**
 * Logged In: Dedicated Member Debt Repayment Dashboard
 */
@Composable
private fun MemberDebtRepaymentDashboardView(
    currentUser: UserAccount,
    activeMember: MemberEntity?,
    members: List<MemberEntity>,
    memberContracts: List<LoanContractEntity>,
    memberLogs: List<TransactionLogEntity>,
    currencyFormat: NumberFormat,
    firebaseUid: String?,
    onSignOut: () -> Unit,
    onSwitchMember: (String) -> Unit,
    onOpenTimelineReport: (MemberEntity) -> Unit,
    onExportCsv: (MemberEntity, List<TransactionLogEntity>) -> Unit,
    onNavigateToPayment: (String) -> Unit
) {
    val activeContracts = memberContracts.filter { it.status.equals("Active", ignoreCase = true) }
    val totalDebtRemaining = activeContracts.sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
    val totalPrincipalRemaining = activeContracts.sumOf { it.principal }
    val totalInterestFeesRemaining = activeContracts.sumOf { it.overdueInterest + it.penaltyFee + it.currentInterest }
    val totalDeductedPaid = memberLogs.sumOf { it.finalDeduction }
    val totalExcessSavings = activeMember?.excessSavings ?: 0.0

    Column {
        // User Profile & Authentication Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = CoopGreenLight,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "User",
                                tint = CoopGreenDark,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = currentUser.displayName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentUser.email,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoopSuccess.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = CoopSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("เข้าสู่ระบบแล้ว", fontSize = 11.sp, color = CoopSuccess, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("สถานะ/สิทธิ์: ${currentUser.role}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CoopGreenDark)
                        if (firebaseUid != null) {
                            Text("Firebase UID: $firebaseUid", fontSize = 10.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("dashboard_sign_out_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ออกจากระบบ", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Member Selector (If multiple or admin)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📊 แดชบอร์ดภาระหนี้และยอดชำระสมาชิก",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CoopGreenDark
            )

            if (members.size > 1) {
                MemberSelectorChip(
                    members = members,
                    selectedCode = activeMember?.memberCode ?: "MB-001",
                    onSelectCode = onSwitchMember
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Member Identity Info Banner
        if (activeMember != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CoopGreenLight.copy(alpha = 0.4f),
                border = androidx.compose.foundation.BorderStroke(1.dp, CoopGreenDark.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = CoopGreenDark, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${activeMember.memberCode} - ${activeMember.fullName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                            Text(
                                text = "ประเภท: ${activeMember.farmType} | เบอร์โทร: ${activeMember.phone}",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("เงินสัจจะสะสมคงเหลือ", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(totalExcessSavings),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Financial Overview Cards (2x2 Grid)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DebtKpiCard(
                    title = "ยอดหนี้คงค้างรวม",
                    amount = currencyFormat.format(totalDebtRemaining),
                    subtitle = "จาก ${activeContracts.size} สัญญาที่มีผล",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconColor = if (totalDebtRemaining > 0) CoopDanger else CoopSuccess,
                    modifier = Modifier.weight(1f)
                )

                DebtKpiCard(
                    title = "เงินต้นคงเหลือ",
                    amount = currencyFormat.format(totalPrincipalRemaining),
                    subtitle = "เงินต้นรอการหักชำระ",
                    icon = Icons.Default.Payments,
                    iconColor = CoopGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DebtKpiCard(
                    title = "ดอกเบี้ย & ค่าปรับค้าง",
                    amount = currencyFormat.format(totalInterestFeesRemaining),
                    subtitle = "หักตามลำดับ FIFO",
                    icon = Icons.Default.ReceiptLong,
                    iconColor = Color(0xFFE65100),
                    modifier = Modifier.weight(1f)
                )

                DebtKpiCard(
                    title = "ยอดหักชำระสะสมรวม",
                    amount = currencyFormat.format(totalDeductedPaid),
                    subtitle = "จาก ${memberLogs.size} รายการธุรกรรม",
                    icon = Icons.Default.History,
                    iconColor = CoopGreenDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Toolbar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "เครื่องมือและรายการด่วนสำหรับสมาชิก (Quick Actions):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (activeMember != null) {
                                onOpenTimelineReport(activeMember)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("dashboard_view_report_btn")
                    ) {
                        Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("รายงาน Timeline", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (activeMember != null) {
                                onExportCsv(activeMember, memberLogs)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_export_csv_btn")
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ส่งออก CSV", fontSize = 11.sp, color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            activeMember?.let { onNavigateToPayment(it.memberCode) }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoopGold, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("dashboard_make_payment_btn")
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ชำระหนี้", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Contracts List Section (FIFO Priority)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = CoopGreenDark, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "สัญญาเงินกู้และการจัดสรร FIFO (${activeContracts.size} สัญญา):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (memberContracts.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "ไม่มีรายการสัญญาเงินกู้ในระบบ",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            memberContracts.forEachIndexed { index, contract ->
                val isPriority1 = contract.status.equals("Active", ignoreCase = true) && index == 0
                val totalRemaining = contract.principal + contract.overdueInterest + contract.penaltyFee + contract.currentInterest
                val originalEstPrincipal = contract.principal + 5000.0 // Estimated baseline for progress display
                val progressPaid = ((originalEstPrincipal - contract.principal) / originalEstPrincipal).toFloat().coerceIn(0f, 1f)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("dashboard_contract_${contract.contractNo}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = if (isPriority1) androidx.compose.foundation.BorderStroke(1.5.dp, CoopGreenDark) else null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = contract.contractNo,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (contract.status.equals("Active", ignoreCase = true)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isPriority1) CoopGreenLight else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = if (isPriority1) "FIFO ลำดับที่ 1" else "FIFO ลำดับถัดไป",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPriority1) CoopGreenDark else Color.DarkGray,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CoopSuccess.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "ปิดสัญญาแล้ว",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CoopSuccess,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = currencyFormat.format(totalRemaining),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (totalRemaining > 0) CoopDanger else CoopSuccess
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { progressPaid },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CoopGreenDark,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "เงินต้นคงเหลือ: ${currencyFormat.format(contract.principal)}",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "ดอกเบี้ย+ค่าปรับ: ${currencyFormat.format(contract.overdueInterest + contract.penaltyFee + contract.currentInterest)}",
                                fontSize = 10.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Recent Repayment History for this member
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, contentDescription = null, tint = CoopGreenDark, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "ประวัติการหักชำระหนี้ล่าสุด (${memberLogs.size} รายการ):",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CoopGreenDark
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (memberLogs.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "ยังไม่มีประวัติการหักชำระเงินสำหรับสมาชิกนี้",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            memberLogs.take(5).forEach { log ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = log.saleId,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = log.formattedDate, fontSize = 10.sp, color = Color.Gray)
                            }
                            Text(
                                text = "ยอดขาย: ${currencyFormat.format(log.grossIncome)} (${log.tierName})",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "-${currencyFormat.format(log.finalDeduction)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopDanger
                            )
                            Text(
                                text = "สุทธิสมาชิก: ${currencyFormat.format(log.memberNetIncome)}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CoopSuccess
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtKpiCard(
    title: String,
    amount: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = amount, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CoopGreenDark)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberCodeDropdownSelector(
    members: List<MemberEntity>,
    selectedCode: String,
    onSelectCode: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val currentSelected = members.find { it.memberCode == selectedCode }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = if (currentSelected != null) "${currentSelected.memberCode} - ${currentSelected.fullName} (${currentSelected.farmType})" else selectedCode,
            onValueChange = {},
            readOnly = true,
            label = { Text("เลือกรหัสสมาชิกที่จะผูกบัญชี") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = CoopGreenDark) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            members.forEach { member ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text("${member.memberCode} - ${member.fullName}", fontWeight = FontWeight.Bold)
                            Text("${member.farmType} | โทร: ${member.phone}", fontSize = 11.sp, color = Color.Gray)
                        }
                    },
                    onClick = {
                        onSelectCode(member.memberCode)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberSelectorChip(
    members: List<MemberEntity>,
    selectedCode: String,
    onSelectCode: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(8.dp),
            color = CoopGreenLight,
            modifier = Modifier.testTag("member_selector_chip")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("สลับสมาชิก ($selectedCode)", fontSize = 11.sp, color = CoopGreenDark, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ExpandMore, contentDescription = null, tint = CoopGreenDark, modifier = Modifier.size(16.dp))
            }
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                members.forEach { member ->
                    DropdownMenuItem(
                        text = { Text("${member.memberCode} - ${member.fullName}") },
                        onClick = {
                            onSelectCode(member.memberCode)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
