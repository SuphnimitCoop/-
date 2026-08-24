package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.HeaderBanner
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuditLogScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GoogleSheetsSyncScreen
import com.example.ui.screens.MemberLoansSummaryScreen
import com.example.ui.screens.MemberSearchScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.TransactionHistoryScreen
import com.example.ui.screens.WeeklyBatchScreen
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.SupphanimitCoopTheme
import com.example.ui.viewmodel.CoopViewModel

enum class NavigationTab(val title: String, val icon: ImageVector, val tag: String) {
    SEARCH("ค้นหาสมาชิก", Icons.Default.Search, "tab_search"),
    PAYMENT("รับชำระหนี้", Icons.Default.Payments, "tab_payment"),
    LOANS("สรุปสัญญาหนี้", Icons.Default.ReceiptLong, "tab_loans"),
    HISTORY("ประวัติหักชำระ", Icons.Default.Receipt, "tab_history"),
    ANALYTICS("วิเคราะห์ผลผลิต", Icons.Default.Analytics, "tab_analytics"),
    WEEKLY("ประมวลผลสัปดาห์", Icons.Default.Alarm, "tab_weekly"),
    AUDIT("สัญญา & Audit", Icons.Default.History, "tab_audit"),
    AUTH("สมาชิก & แดชบอร์ด", Icons.Default.AccountCircle, "tab_auth"),
    SHEETS("Google Sheets", Icons.Default.CloudSync, "tab_sheets")
}

class MainActivity : ComponentActivity() {

    private val viewModel: CoopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
                com.google.firebase.FirebaseApp.initializeApp(this)
            }
        } catch (_: Exception) {
            // Safely ignore if google-services.json is not configured in environment
        }

        setContent {
            SupphanimitCoopTheme {
                CoopMainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CoopMainApp(viewModel: CoopViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(NavigationTab.PAYMENT) }
    val snackbarHostState = remember { SnackbarHostState() }

    val members by viewModel.members.collectAsStateWithLifecycle()
    val selectedMemberCode by viewModel.selectedMemberCode.collectAsStateWithLifecycle()
    val saleIdInput by viewModel.saleIdInput.collectAsStateWithLifecycle()
    val grossIncomeInput by viewModel.grossIncomeInput.collectAsStateWithLifecycle()
    val livePreview by viewModel.liveCalculationPreview.collectAsStateWithLifecycle()
    val lastDeductionResult by viewModel.lastDeductionResult.collectAsStateWithLifecycle()
    val transactionLogs by viewModel.transactionLogs.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotifCount by viewModel.unreadNotifCount.collectAsStateWithLifecycle()
    val allContracts by viewModel.allContracts.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isPaymentUnlocked by viewModel.isPaymentUnlocked.collectAsStateWithLifecycle()
    val pinErrorMessage by viewModel.pinErrorMessage.collectAsStateWithLifecycle()
    val isChangePinDialogOpen by viewModel.isChangePinDialogOpen.collectAsStateWithLifecycle()
    val googleSheetUrl by viewModel.googleSheetUrl.collectAsStateWithLifecycle()
    val isSheetsSyncing by viewModel.isSheetsSyncing.collectAsStateWithLifecycle()
    val uiEventMessage by viewModel.uiEventMessage.collectAsStateWithLifecycle()

    // Handle Toast / Snackbar Messages
    LaunchedEffect(uiEventMessage) {
        uiEventMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            viewModel.clearUiEventMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                NavigationTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = {
                            if (tab == NavigationTab.WEEKLY && unreadNotifCount > 0) {
                                BadgedBox(badge = { Badge { Text("$unreadNotifCount") } }) {
                                    Icon(imageVector = tab.icon, contentDescription = tab.title)
                                }
                            } else {
                                Icon(imageVector = tab.icon, contentDescription = tab.title)
                            }
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CoopGreenDark,
                            selectedTextColor = CoopGreenDark,
                            indicatorColor = CoopGreenLight
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Banner
            HeaderBanner(
                currentUser = currentUser,
                onToggleSignIn = { viewModel.toggleGoogleSignIn(it) },
                onOpenAuthScreen = { currentTab = NavigationTab.AUTH },
                modifier = Modifier.padding(12.dp)
            )

            // Screen Content Switcher
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (currentTab) {
                    NavigationTab.SEARCH -> MemberSearchScreen(
                        members = members,
                        allContracts = allContracts,
                        transactionLogs = transactionLogs,
                        onInitiateRepayment = { code ->
                            viewModel.setSelectedMemberCode(code)
                            currentTab = NavigationTab.PAYMENT
                        },
                        onSelectMember = { code -> viewModel.setSelectedMemberCode(code) }
                    )

                    NavigationTab.PAYMENT -> PaymentScreen(
                        members = members,
                        selectedMemberCode = selectedMemberCode,
                        onSelectMember = { viewModel.setSelectedMemberCode(it) },
                        saleIdInput = saleIdInput,
                        onSaleIdChange = { viewModel.setSaleIdInput(it) },
                        onGenerateSaleId = { viewModel.generateNewSaleId() },
                        grossIncomeInput = grossIncomeInput,
                        onGrossIncomeChange = { viewModel.setGrossIncomeInput(it) },
                        liveCalculationPreview = livePreview,
                        lastDeductionResult = lastDeductionResult,
                        onSubmitPayment = { viewModel.submitPayment() },
                        isPaymentUnlocked = isPaymentUnlocked,
                        pinErrorMessage = pinErrorMessage,
                        onUnlockWithPin = { viewModel.unlockPaymentWithPin(it) },
                        onLockPayment = { viewModel.lockPayment() },
                        onResetPinToDefault = { viewModel.resetPaymentPinToDefault() },
                        isChangePinDialogOpen = isChangePinDialogOpen,
                        onOpenChangePinDialog = { viewModel.setChangePinDialogOpen(it) },
                        onChangePin = { oldPin, newPin -> viewModel.changePaymentPin(oldPin, newPin) },
                        onNavigateToSearch = { currentTab = NavigationTab.SEARCH }
                    )

                    NavigationTab.LOANS -> MemberLoansSummaryScreen(
                        members = members,
                        allContracts = allContracts,
                        transactionLogs = transactionLogs,
                        selectedMemberCode = selectedMemberCode,
                        onSelectMember = { viewModel.setSelectedMemberCode(it) },
                        onNavigateToPayment = { currentTab = NavigationTab.PAYMENT }
                    )

                    NavigationTab.HISTORY -> TransactionHistoryScreen(
                        members = members,
                        transactionLogs = transactionLogs,
                        selectedMemberCode = selectedMemberCode,
                        onSelectMember = { viewModel.setSelectedMemberCode(it) },
                        allContracts = allContracts
                    )

                    NavigationTab.ANALYTICS -> AnalyticsScreen(
                        members = members,
                        allContracts = allContracts,
                        transactionLogs = transactionLogs,
                        selectedMemberCode = selectedMemberCode,
                        onSelectMember = { viewModel.setSelectedMemberCode(it) }
                    )

                    NavigationTab.WEEKLY -> WeeklyBatchScreen(
                        notifications = notifications,
                        unreadCount = unreadNotifCount,
                        onRunWeeklyBatch = { viewModel.runWeeklyBatch() },
                        onMarkNotificationAsRead = { viewModel.markNotificationAsRead(it) },
                        onMarkAllAsRead = { viewModel.markAllNotificationsAsRead() }
                    )

                    NavigationTab.AUDIT -> AuditLogScreen(
                        allContracts = allContracts,
                        transactionLogs = transactionLogs
                    )

                    NavigationTab.AUTH -> AuthScreen(
                        currentUser = currentUser,
                        members = members,
                        allContracts = allContracts,
                        transactionLogs = transactionLogs,
                        onSignInSuccess = { viewModel.updateUserAccount(it) },
                        onSignOut = { viewModel.toggleGoogleSignIn(false) },
                        onNavigateToPayment = { memberCode ->
                            viewModel.setSelectedMemberCode(memberCode)
                            currentTab = NavigationTab.PAYMENT
                        },
                        onSelectMember = { memberCode ->
                            viewModel.setSelectedMemberCode(memberCode)
                        }
                    )

                    NavigationTab.SHEETS -> GoogleSheetsSyncScreen(
                        currentUser = currentUser,
                        onToggleSignIn = { viewModel.toggleGoogleSignIn(it) },
                        googleSheetUrl = googleSheetUrl,
                        onGoogleSheetUrlChange = { viewModel.setGoogleSheetUrl(it) },
                        isSheetsSyncing = isSheetsSyncing,
                        onSyncToGoogleSheets = { viewModel.syncToGoogleSheets() },
                        transactionLogs = transactionLogs,
                        generateCsv = { viewModel.generateGoogleSheetsCsv(it) }
                    )
                }
            }
        }
    }
}
