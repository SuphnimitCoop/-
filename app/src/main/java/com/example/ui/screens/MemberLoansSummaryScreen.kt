package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.ui.components.MemberPaymentTimelineReportDialog
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberLoansSummaryScreen(
    members: List<MemberEntity>,
    allContracts: List<LoanContractEntity>,
    transactionLogs: List<TransactionLogEntity>,
    selectedMemberCode: String,
    onSelectMember: (String) -> Unit,
    onNavigateToPayment: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }

    // Status filter: "ALL", "ACTIVE", "CLOSED"
    var statusFilter by remember { mutableStateOf("ACTIVE") }
    // Selected member filter ("ALL_MEMBERS" or specific memberCode)
    var activeMemberFilter by remember { mutableStateOf(selectedMemberCode) }
    var selectedMemberForTimelineReport by remember { mutableStateOf<MemberEntity?>(null) }

    val currentMember = members.find { it.memberCode == activeMemberFilter }

    if (selectedMemberForTimelineReport != null) {
        MemberPaymentTimelineReportDialog(
            member = selectedMemberForTimelineReport!!,
            contracts = allContracts,
            transactionLogs = transactionLogs,
            onDismiss = { selectedMemberForTimelineReport = null }
        )
    }

    // Filtered contract list
    val memberContracts = remember(allContracts, activeMemberFilter, statusFilter) {
        allContracts.filter { contract ->
            val matchesMember = if (activeMemberFilter == "ALL_MEMBERS") true else contract.memberCode == activeMemberFilter
            val matchesStatus = when (statusFilter) {
                "ACTIVE" -> contract.status.equals("Active", ignoreCase = true)
                "CLOSED" -> contract.status.equals("Closed", ignoreCase = true)
                else -> true
            }
            matchesMember && matchesStatus
        }
    }

    // Member-specific debt totals
    val totalPrincipal = remember(memberContracts) { memberContracts.sumOf { it.principal } }
    val totalOverdueInterest = remember(memberContracts) { memberContracts.sumOf { it.overdueInterest } }
    val totalPenaltyFee = remember(memberContracts) { memberContracts.sumOf { it.penaltyFee } }
    val totalCurrentInterest = remember(memberContracts) { memberContracts.sumOf { it.currentInterest } }
    val totalCombinedDebt = remember(memberContracts) {
        memberContracts.sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
    }

    val activeCount = remember(memberContracts) { memberContracts.count { it.status.equals("Active", ignoreCase = true) } }
    val closedCount = remember(memberContracts) { memberContracts.count { it.status.equals("Closed", ignoreCase = true) } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Title Banner
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = CoopGreenLight,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = "Loans Summary",
                    tint = CoopGreenDark,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "สรุปสัญญาหนี้และรายการค้างชำระ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )
                Text(
                    text = "Member Active Loans & Outstanding Debt Portfolio",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Member Selector Chips
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Member Select",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "เลือกสมาชิกเพื่อดูภาระหนี้:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = activeMemberFilter == "ALL_MEMBERS",
                        onClick = {
                            activeMemberFilter = "ALL_MEMBERS"
                        },
                        label = { Text("สมาชิกทั้งหมด", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoopGreenDark,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_chip_all_members")
                    )

                    members.forEach { m ->
                        val isSelected = activeMemberFilter == m.memberCode
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                activeMemberFilter = m.memberCode
                                onSelectMember(m.memberCode)
                            },
                            label = { Text("${m.memberCode} - ${m.fullName}", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoopGreenDark,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("filter_chip_${m.memberCode}")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Member Profile & Debt Metrics Overview
        if (currentMember != null || activeMemberFilter == "ALL_MEMBERS") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (currentMember != null) "${currentMember.fullName} (${currentMember.memberCode})" else "รวมภาระหนี้สมาชิกทุกราย",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                            if (currentMember != null) {
                                Text(
                                    text = "ประเภทฟาร์ม: ${currentMember.farmType} | เบอร์โทร: ${currentMember.phone}",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            } else {
                                Text(
                                    text = "ภาพรวมสัญญาหนี้คงค้างทั้งระบบสหกรณ์",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        if (currentMember != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CoopGold.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = "Savings",
                                        tint = Color(0xFF7A5C00),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "สัจจะ: ${currencyFormat.format(currentMember.excessSavings)}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF523D00)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = CoopGreenDark.copy(alpha = 0.2f)
                    )

                    // Debt Summary Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total Combined Debt Box
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = CoopDanger.copy(alpha = 0.1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("รวมหนี้คงค้างทั้งสิ้น", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = currencyFormat.format(totalCombinedDebt),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopDanger
                                )
                                Text(
                                    text = "$activeCount สัญญา Active",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        // Principal Balance Box
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("เงินต้นคงเหลือ", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = currencyFormat.format(totalPrincipal),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopGreenDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Overdue Int & Penalty
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("ดอกเบี้ยตั้งค้าง & ค่าปรับ", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = currencyFormat.format(totalOverdueInterest + totalPenaltyFee),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC0392B)
                                )
                            }
                        }

                        // Current Interest
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("ดอกเบี้ยประจำงวด", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = currencyFormat.format(totalCurrentInterest),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD35400)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val targetMemberObj = currentMember ?: members.firstOrNull()
                    if (targetMemberObj != null) {
                        OutlinedButton(
                            onClick = { selectedMemberForTimelineReport = targetMemberObj },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("view_member_timeline_report_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = "Timeline Report",
                                tint = CoopGreenDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ดูรายงานสรุปประวัติและไทม์ไลน์การชำระหนี้ (${targetMemberObj.fullName})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                        }
                    }

                    if (onNavigateToPayment != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onNavigateToPayment,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoopGreenDark,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("go_to_payment_button")
                        ) {
                            Icon(imageVector = Icons.Default.Payments, contentDescription = "Payment", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("บันทึกการหักชำระหนี้จากผลผลิต", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Go", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Filter Row & Section Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter",
                    tint = CoopGreenDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "รายการสัญญาหนี้ (${memberContracts.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Status Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = statusFilter == "ACTIVE",
                    onClick = { statusFilter = "ACTIVE" },
                    label = { Text("เฉพาะค้างชำระ ($activeCount)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoopGreenDark,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_status_active")
                )
                FilterChip(
                    selected = statusFilter == "ALL",
                    onClick = { statusFilter = "ALL" },
                    label = { Text("ทั้งหมด", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoopGreenDark,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_status_all")
                )
                FilterChip(
                    selected = statusFilter == "CLOSED",
                    onClick = { statusFilter = "CLOSED" },
                    label = { Text("ชำระแล้ว ($closedCount)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoopGreenDark,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_status_closed")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card-Based List of Loans
        if (memberContracts.isEmpty()) {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "No Debt",
                        tint = CoopSuccess,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ไม่พบรายการสัญญาหนี้คงค้างตามเงื่อนไข",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                    Text(
                        text = "สมาชิกไม่มีภาระหนี้ค้างชำระในระบบสำหรับเงื่อนไขนี้",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                memberContracts.forEach { contract ->
                    MemberLoanCard(
                        contract = contract,
                        members = members,
                        recentTransactions = transactionLogs.filter { log ->
                            log.memberCode == contract.memberCode && log.jsonPayload.contains(contract.contractNo)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Payment Allocation Explanatory Card (FIFO Cascade Rule)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Rule Info",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "เกณฑ์การจัดสรรการหักชำระหนี้ (FIFO Debt Cascade Rule)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "ระบบสหกรณ์จะตัดจ่ายเงินหักชำระหนี้เรียงลำดับตามความสำคัญทางกฎหมายและระเบียบสหกรณ์ ดังนี้:",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(8.dp))

                val steps = listOf(
                    "1. ดอกเบี้ยตั้งค้างชำระ (Overdue Interest)" to "ชำระดอกเบี้ยที่ค้างจากงวดก่อนๆ ก่อนเป็นลำดับแรก",
                    "2. ค่าปรับติดตามหนี้ (Penalty Fee)" to "ชำระค่าปรับหรือค่าธรรมเนียมค้างชำระ",
                    "3. ดอกเบี้ยสัญญาประจำงวด (Current Interest)" to "ชำระดอกเบี้ยปกติตามสัญญาในรอบงวดปัจจุบัน",
                    "4. เงินต้นคงค้าง (Principal Balance)" to "เงินส่วนที่เหลือหลังตัดดอกเบี้ย จะนำไปตัดลดเงินต้นคงเหลือ"
                )

                steps.forEach { (title, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CoopGreenLight,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(top = 2.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = title.take(1),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopGreenDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = desc, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemberLoanCard(
    contract: LoanContractEntity,
    members: List<MemberEntity>,
    recentTransactions: List<TransactionLogEntity>
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }
    var isExpanded by remember { mutableStateOf(false) }

    val member = members.find { it.memberCode == contract.memberCode }
    val totalContractDebt = contract.principal + contract.overdueInterest + contract.penaltyFee + contract.currentInterest
    val isActive = contract.status.equals("Active", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_loan_card_${contract.contractNo}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Card Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (isActive) CoopDanger.copy(alpha = 0.15f) else CoopSuccess.copy(alpha = 0.15f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.AccountBalance else Icons.Default.CheckCircle,
                            contentDescription = contract.status,
                            tint = if (isActive) CoopDanger else CoopSuccess,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "สัญญาเลขที่: ${contract.contractNo}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "วันที่ทำสัญญา: ${contract.contractDate} | สมาชิก: ${member?.fullName ?: contract.memberCode}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isActive) CoopDanger.copy(alpha = 0.15f) else CoopSuccess.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (isActive) "ค้างชำระ (Active)" else "ปิดสัญญาแล้ว",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) CoopDanger else CoopSuccess,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            )

            // Main Total Balance Highlight
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(text = "ยอดหนี้คงค้างรวมสัญญานี้:", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = currencyFormat.format(totalContractDebt),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) CoopDanger else CoopSuccess
                    )
                }

                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CoopGold.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "ลำดับตัดจ่าย FIFO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7A5C00),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Debt Component Breakdown (Principal, Overdue Int, Penalty, Current Int)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Principal
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("เงินต้น", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(contract.principal),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Overdue Int
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = if (contract.overdueInterest > 0) CoopDanger.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("ดอกเบี้ยค้าง", fontSize = 10.sp, color = if (contract.overdueInterest > 0) CoopDanger else Color.Gray)
                        Text(
                            text = currencyFormat.format(contract.overdueInterest),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (contract.overdueInterest > 0) CoopDanger else Color.Unspecified
                        )
                    }
                }

                // Penalty
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = if (contract.penaltyFee > 0) CoopDanger.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("ค่าปรับ", fontSize = 10.sp, color = if (contract.penaltyFee > 0) CoopDanger else Color.Gray)
                        Text(
                            text = currencyFormat.format(contract.penaltyFee),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (contract.penaltyFee > 0) CoopDanger else Color.Unspecified
                        )
                    }
                }

                // Current Int
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("ดอกเบี้ยประจำงวด", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(contract.currentInterest),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Debt Health Progress Indicator
            val debtRatio = if (totalContractDebt > 0) (contract.principal / totalContractDebt).toFloat() else 1f
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "สัดส่วนเงินต้น / ดอกเบี้ยค้างรวม: ${(debtRatio * 100).toInt()}% เงินต้น",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { debtRatio.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = CoopGreenDark,
                trackColor = CoopDanger.copy(alpha = 0.3f)
            )

            // Expandable History Button
            if (recentTransactions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ประวัติการหักชำระหนี้สัญญานี้ (${recentTransactions.size} รายการ)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        recentTransactions.forEach { log ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CoopGreenLight.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("ยอดขาย #${log.saleId}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(log.formattedDate, fontSize = 10.sp, color = Color.Gray)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "-${currencyFormat.format(log.finalDeduction)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CoopGreenDark
                                        )
                                        Text("สุทธิสมาชิก: ${currencyFormat.format(log.memberNetIncome)}", fontSize = 10.sp, color = Color.DarkGray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
