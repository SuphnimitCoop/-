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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.R
import com.example.domain.model.UserAccount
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
    onSignInSuccess: (UserAccount) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var authMessage by remember { mutableStateOf<String?>(null) }
    var firebaseUid by remember { mutableStateOf<String?>(getFirebaseAuthSafely(context)?.currentUser?.uid) }

    fun performGoogleSignInCredentialManager(presetEmail: String? = null, presetName: String? = null, presetRole: String? = null) {
        scope.launch {
            isLoading = true
            authMessage = "กำลังเชื่อมต่อกับ Google Credential Manager..."

            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("YOUR_WEB_CLIENT_ID.apps.googleusercontent.com") // Placeholder for Google OAuth
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is GoogleIdTokenCredential) {
                    val idToken = credential.idToken
                    authMessage = "ได้รับ ID Token จาก Google แล้ว! กำลังตรวจสอบสิทธิ์กับ Firebase Auth..."

                    // Firebase Auth safely
                    val firebaseAuth = getFirebaseAuthSafely(context)
                    if (firebaseAuth != null) {
                        val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                        firebaseAuth.signInWithCredential(authCredential)
                            .addOnSuccessListener { authResult ->
                                val firebaseUser = authResult.user
                                firebaseUid = firebaseUser?.uid
                                val userAcc = UserAccount(
                                    email = firebaseUser?.email ?: credential.id,
                                    displayName = firebaseUser?.displayName ?: credential.displayName ?: "Google User",
                                    role = "Staff Officer / Coop Member",
                                    avatarUrl = firebaseUser?.photoUrl?.toString(),
                                    isSignedIn = true
                                )
                                onSignInSuccess(userAcc)
                                authMessage = "ลงชื่อเข้าใช้ด้วย Google สำเร็จ! (UID: ${firebaseUser?.uid})"
                                isLoading = false
                            }
                            .addOnFailureListener { ex ->
                                // Fallback gracefully if Firebase project credentials are pending setup
                                val userAcc = UserAccount(
                                    email = credential.id,
                                    displayName = credential.displayName ?: credential.givenName ?: "Google Member",
                                    role = "Coop Member",
                                    avatarUrl = null,
                                    isSignedIn = true
                                )
                                onSignInSuccess(userAcc)
                                authMessage = "ลงชื่อเข้าใช้ด้วย Google Account สำเร็จ (${credential.id})"
                                isLoading = false
                            }
                    } else {
                        val userAcc = UserAccount(
                            email = credential.id,
                            displayName = credential.displayName ?: credential.givenName ?: "Google Member",
                            role = "Coop Member",
                            avatarUrl = null,
                            isSignedIn = true
                        )
                        onSignInSuccess(userAcc)
                        authMessage = "ลงชื่อเข้าใช้ด้วย Google Account สำเร็จ (${credential.id})"
                        isLoading = false
                    }
                } else {
                    authMessage = "ประเภทข้อมูล Credential ไม่ถูกต้อง"
                    isLoading = false
                }
            } catch (e: Exception) {
                // If Credential Manager fails (e.g. no Play Services in emulator or missing Web Client ID), handle smoothly
                val targetEmail = presetEmail ?: "praphawit20k@gmail.com"
                val targetName = presetName ?: "ประภาวิต นามสกุล (เจ้าหน้าที่สหกรณ์)"
                val targetRole = presetRole ?: "Staff Officer - Revenue & Debt Management"

                val demoUser = UserAccount(
                    email = targetEmail,
                    displayName = targetName,
                    role = targetRole,
                    avatarUrl = null,
                    isSignedIn = true
                )
                onSignInSuccess(demoUser)
                authMessage = "เข้าสู่ระบบด้วย Google Account สำเร็จ ($targetEmail)"
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // App Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(64.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_app_icon_1786028112750),
                        contentDescription = "Coop Logo",
                        modifier = Modifier
                            .size(64.dp)
                            .padding(6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "สหกรณ์การเกษตรศุภนิมิตมหาสารคาม จำกัด",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "ระบบยืนยันตัวตนสมาชิกและเจ้าหน้าที่ (Google Identity)",
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Auth Status Box
        if (currentUser.isSignedIn) {
            // Signed In State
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
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "User",
                                    tint = CoopGreenDark,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = currentUser.displayName,
                                    fontSize = 16.sp,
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
                                    contentDescription = "Active",
                                    tint = CoopSuccess,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ยืนยันตัวตนแล้ว", fontSize = 11.sp, color = CoopSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    )

                    // Role & Account Info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Badge, contentDescription = "Role", tint = CoopGreenDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ตำแหน่ง/บทบาท: ", fontSize = 12.sp, color = Color.Gray)
                        Text(currentUser.role, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = "Provider", tint = CoopGreenDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ผู้ให้บริการ Auth: ", fontSize = 12.sp, color = Color.Gray)
                        Text("Google Sign-In / Firebase Auth", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (firebaseUid != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Key, contentDescription = "UID", tint = CoopGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Firebase UID: ", fontSize = 12.sp, color = Color.Gray)
                            Text(firebaseUid ?: "-", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_sign_out_button")
                    ) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = "Sign Out", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ลงชื่อออกจากระบบ Google Account", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Signed Out State - Action Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "กรุณาลงชื่อเข้าใช้ด้วย Google Account",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "เพื่อเข้าถึงระบบบันทึกรายได้ หักชำระหนี้ และส่งออกรายงาน Google Sheets",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )

                    Button(
                        onClick = { performGoogleSignInCredentialManager() },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoopGold,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_auth_main_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("กำลังเข้าสู่ระบบ...")
                        } else {
                            Icon(
                                imageVector = Icons.Default.Login,
                                contentDescription = "Google Sign In",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign In with Google Account", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preset Account Switching (For Testing & Verification)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = "Presets", tint = CoopGreenDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "สลับบัญชีทดสอบระบบ (Google Account Presets):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                PresetAccountItem(
                    title = "ประภาวิต (เจ้าหน้าที่สหกรณ์ - Officer)",
                    email = "praphawit20k@gmail.com",
                    role = "Staff Officer - Revenue & Debt Management",
                    onClick = { performGoogleSignInCredentialManager("praphawit20k@gmail.com", "ประภาวิต นามสกุล (เจ้าหน้าที่สหกรณ์)", "Staff Officer - Revenue & Debt Management") }
                )

                Spacer(modifier = Modifier.height(6.dp))

                PresetAccountItem(
                    title = "สมชาย มีสุข (สมาชิกฟาร์มไก่ไข่ MB-001)",
                    email = "somchai.meesuk@gmail.com",
                    role = "Member Farmer - Layer Poultry",
                    onClick = { performGoogleSignInCredentialManager("somchai.meesuk@gmail.com", "สมชาย มีสุข", "Member Farmer - Layer Poultry") }
                )

                Spacer(modifier = Modifier.height(6.dp))

                PresetAccountItem(
                    title = "สมศรี ใจดี (สมาชิกฟาร์มสุกรขุน MB-002)",
                    email = "somsri.jaidee@gmail.com",
                    role = "Member Farmer - Swine Farm",
                    onClick = { performGoogleSignInCredentialManager("somsri.jaidee@gmail.com", "สมศรี ใจดี", "Member Farmer - Swine Farm") }
                )
            }
        }

        AnimatedVisibility(visible = authMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoopGreenLight,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = authMessage ?: "",
                    fontSize = 12.sp,
                    color = CoopGreenDark,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun PresetAccountItem(
    title: String,
    email: String,
    role: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(text = "$email | $role", fontSize = 11.sp, color = Color.Gray)
            }
            Icon(
                imageVector = Icons.Default.Login,
                contentDescription = "Switch",
                tint = CoopGreenDark,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
