package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.domain.export.TransactionCsvExporter
import com.example.ui.components.CsvExportResultDialog
import com.example.ui.screens.generateTransactionHistoryPdf
import com.example.ui.screens.openPdfFile
import com.example.ui.screens.sharePdfFile
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess
import java.io.File
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MemberPaymentTimelineReportDialog(
    member: MemberEntity,
    contracts: List<LoanContractEntity>,
    transactionLogs: List<TransactionLogEntity>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }

    // Filter logs strictly for this member and sort chronologically (oldest to newest for timeline tracking)
    val memberLogs = remember(transactionLogs, member.memberCode) {
        transactionLogs.filter { it.memberCode == member.memberCode }
            .sortedBy { it.timestamp }
    }

    val memberContracts = remember(contracts, member.memberCode) {
        contracts.filter { it.memberCode == member.memberCode }
    }

    // Cumulative Aggregations
    val totalGrossSales = remember(memberLogs) { memberLogs.sumOf { it.grossIncome } }
    val totalDebtDeducted = remember(memberLogs) { memberLogs.sumOf { it.finalDeduction } }
    val totalMemberNet = remember(memberLogs) { memberLogs.sumOf { it.memberNetIncome } }
    val totalSavingsFromExcess = remember(memberLogs) { memberLogs.sumOf { it.excessAmount } }
    val totalFloorProtectedCount = remember(memberLogs) { memberLogs.count { it.floorGuaranteeApplied } }

    val totalCurrentDebt = remember(memberContracts) {
        memberContracts.sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
    }

    var exportedPdfFile by remember { mutableStateOf<File?>(null) }
    var exportedCsvFile by remember { mutableStateOf<File?>(null) }
    var showCsvExportDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Timeline Journey, 1: Summary Statement, 2: Contracts Progress

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .widthIn(max = 700.dp)
                .testTag("member_payment_timeline_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Top Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CoopGreenLight,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = "Payment Timeline",
                                tint = CoopGreenDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "รายงานสรุปประวัติและไทม์ไลน์การชำระหนี้",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                            Text(
                                text = "${member.memberCode} - ${member.fullName} (${member.farmType})",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_timeline_dialog_button")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation Tabs within Report
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReportTabButton(
                        title = "ไทม์ไลน์การชำระ (${memberLogs.size})",
                        icon = Icons.Default.Timeline,
                        isSelected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    ReportTabButton(
                        title = "สรุปยอดสะสม",
                        icon = Icons.Default.Receipt,
                        isSelected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    ReportTabButton(
                        title = "สถานะสัญญา (${memberContracts.size})",
                        icon = Icons.Default.AccountBalance,
                        isSelected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Scrollable Content Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    when (selectedTab) {
                        0 -> {
                            // Timeline Journey View
                            TimelineJourneySection(
                                member = member,
                                memberLogs = memberLogs,
                                currencyFormat = currencyFormat,
                                totalFloorProtectedCount = totalFloorProtectedCount
                            )
                        }
                        1 -> {
                            // Summary Statement & Financial Highlights View
                            SummaryStatementSection(
                                member = member,
                                totalGrossSales = totalGrossSales,
                                totalDebtDeducted = totalDebtDeducted,
                                totalMemberNet = totalMemberNet,
                                totalSavingsFromExcess = totalSavingsFromExcess,
                                totalCurrentDebt = totalCurrentDebt,
                                memberLogs = memberLogs,
                                currencyFormat = currencyFormat
                            )
                        }
                        2 -> {
                            // Contracts Progress View
                            ContractsProgressSection(
                                memberContracts = memberContracts,
                                currencyFormat = currencyFormat
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Action Footer
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            val file = TransactionCsvExporter.exportMemberTransactionCsvFile(context, member, memberLogs)
                            if (file != null) {
                                exportedCsvFile = file
                                showCsvExportDialog = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_member_csv_button")
                    ) {
                        Icon(imageVector = Icons.Default.Description, contentDescription = "CSV", modifier = Modifier.size(16.dp), tint = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ส่งออก CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    }

                    OutlinedButton(
                        onClick = {
                            val file = generateTransactionHistoryPdf(context, "${member.memberCode} - ${member.fullName}", memberLogs)
                            if (file != null) {
                                exportedPdfFile = file
                                sharePdfFile(context, file)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_member_report_pdf_button")
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("แชร์ PDF", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            val file = generateTransactionHistoryPdf(context, "${member.memberCode} - ${member.fullName}", memberLogs)
                            if (file != null) {
                                exportedPdfFile = file
                                openPdfFile(context, file)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("view_member_report_pdf_button")
                    ) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Open PDF", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("เปิด PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCsvExportDialog && exportedCsvFile != null) {
        CsvExportResultDialog(
            csvFile = exportedCsvFile!!,
            member = member,
            logs = memberLogs,
            onDismiss = { showCsvExportDialog = false }
        )
    }
}

@Composable
private fun ReportTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) CoopGreenDark else Color.Transparent,
        contentColor = if (isSelected) Color.White else Color.DarkGray,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TimelineJourneySection(
    member: MemberEntity,
    memberLogs: List<TransactionLogEntity>,
    currencyFormat: NumberFormat,
    totalFloorProtectedCount: Int
) {
    if (memberLogs.isEmpty()) {
        OutlinedCard(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "No History",
                    tint = Color.Gray,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ยังไม่มีประวัติการหักชำระเงิน",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )
                Text(
                    text = "สมาชิกรายนี้ยังไม่มีรายการขายผลผลิตที่ถูกหักชำระหนี้ผ่านระบบ",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    // Timeline Summary Banner
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CoopGreenLight.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = "Progress",
                tint = CoopGreenDark,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "เส้นทางการชำระหนี้ต่อเนื่อง (${memberLogs.size} รอบการขาย)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )
                Text(
                    text = "ช่วงเวลา: ${memberLogs.first().formattedDate.split(" ").firstOrNull() ?: ""} ถึง ${memberLogs.last().formattedDate.split(" ").firstOrNull() ?: ""}${if (totalFloorProtectedCount > 0) " | คุ้มครอง Floor 543 บาท ($totalFloorProtectedCount ครั้ง)" else ""}",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
            }
        }
    }

    // Vertical Timeline Events
    Column(modifier = Modifier.fillMaxWidth()) {
        memberLogs.forEachIndexed { index, log ->
            TimelineEventItem(
                log = log,
                index = index + 1,
                totalCount = memberLogs.size,
                isLast = index == memberLogs.lastIndex,
                currencyFormat = currencyFormat
            )
        }
    }
}

@Composable
private fun TimelineEventItem(
    log: TransactionLogEntity,
    index: Int,
    totalCount: Int,
    isLast: Boolean,
    currencyFormat: NumberFormat
) {
    var isExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (isLast) 8.dp else 0.dp)
    ) {
        // Left Timeline Indicator Column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            // Node Bubble
            Surface(
                shape = CircleShape,
                color = if (log.floorGuaranteeApplied) CoopGold else CoopGreenDark,
                modifier = Modifier.size(26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$index",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (log.floorGuaranteeApplied) Color.Black else Color.White
                    )
                }
            }

            // Connecting Vertical Line
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(90.dp)
                        .background(CoopGreenDark.copy(alpha = 0.25f))
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Right Event Card
        Card(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
                .clickable { isExpanded = !isExpanded },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "รอบที่ #$index: ใบขาย #${log.saleId}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = log.formattedDate,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CoopSuccess.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "-${currencyFormat.format(log.finalDeduction)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopDanger,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Gross & Net Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ยอดขายรวม", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(log.grossIncome),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Tier หัก", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = "${(log.tierRatePercent * 100).toInt()}% (${log.tierName})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CoopGreenDark
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("สุทธิรับเงิน", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(log.memberNetIncome),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopSuccess
                        )
                    }
                }

                // Floor Guarantee Badge
                if (log.floorGuaranteeApplied) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CoopGold.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Floor 543",
                                tint = Color(0xFF7A5C00),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ปรับลดการหักเพื่อคุ้มครองรายได้ขั้นต่ำ 543 บาท (ราคาอาหารสัตว์ 1 ถุง)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF523D00)
                            )
                        }
                    }
                }

                // Excess Savings Badge
                if (log.excessAmount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "+ นำฝากสัจจะสมทบ: ${currencyFormat.format(log.excessAmount)} บาท (หนี้ทุกสัญญาปิดหมดแล้ว)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF7A5C00)
                    )
                }

                // Expandable Audit Payload
                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("รายละเอียดการตัดจ่ายสัญญา (FIFO Audit):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = log.jsonPayload,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.DarkGray,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatementSection(
    member: MemberEntity,
    totalGrossSales: Double,
    totalDebtDeducted: Double,
    totalMemberNet: Double,
    totalSavingsFromExcess: Double,
    totalCurrentDebt: Double,
    memberLogs: List<TransactionLogEntity>,
    currencyFormat: NumberFormat
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "สรุปภาพรวมทางการเงินสะสมของสมาชิก",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CoopGreenDark
            )
            Text(
                text = "คำนวณจากประวัติการทำรายการชำระหนี้ทั้งหมด ${memberLogs.size} ครั้ง",
                fontSize = 11.sp,
                color = Color.DarkGray
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = CoopGreenDark.copy(alpha = 0.2f)
            )

            // 2x2 Financial Metric Matrix
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricSummaryCard(
                    title = "ยอดขายสะสม (Gross)",
                    value = currencyFormat.format(totalGrossSales),
                    valueColor = CoopGreenDark,
                    modifier = Modifier.weight(1f)
                )
                MetricSummaryCard(
                    title = "หักชำระหนี้สะสม",
                    value = currencyFormat.format(totalDebtDeducted),
                    valueColor = CoopDanger,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricSummaryCard(
                    title = "สุทธิรับเงินสะสม",
                    value = currencyFormat.format(totalMemberNet),
                    valueColor = CoopSuccess,
                    modifier = Modifier.weight(1f)
                )
                MetricSummaryCard(
                    title = "เงินสัจจะสะสม",
                    value = currencyFormat.format(member.excessSavings),
                    valueColor = Color(0xFF7A5C00),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Outstanding Debt vs Total Repaid Bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("ภาระหนี้คงค้างปัจจุบัน:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = currencyFormat.format(totalCurrentDebt),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (totalCurrentDebt > 0) CoopDanger else CoopSuccess
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val totalObligation = totalDebtDeducted + totalCurrentDebt
                    val paidPercent = if (totalObligation > 0) (totalDebtDeducted / totalObligation).toFloat() else 1f

                    LinearProgressIndicator(
                        progress = { paidPercent.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CoopSuccess,
                        trackColor = CoopDanger.copy(alpha = 0.2f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ชำระแล้ว ${(paidPercent * 100).toInt()}% (${currencyFormat.format(totalDebtDeducted)})",
                            fontSize = 10.sp,
                            color = CoopSuccess,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "คงเหลือ ${(100 - (paidPercent * 100).toInt())}% (${currencyFormat.format(totalCurrentDebt)})",
                            fontSize = 10.sp,
                            color = CoopDanger,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricSummaryCard(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@Composable
private fun ContractsProgressSection(
    memberContracts: List<LoanContractEntity>,
    currencyFormat: NumberFormat
) {
    if (memberContracts.isEmpty()) {
        OutlinedCard(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text("ไม่มีข้อมูลสัญญาเงินกู้", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CoopGreenDark)
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        memberContracts.forEach { contract ->
            val isClosed = contract.status.equals("Closed", ignoreCase = true)
            val contractTotal = contract.principal + contract.overdueInterest + contract.penaltyFee + contract.currentInterest

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isClosed) CoopGreenLight.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isClosed) Icons.Default.CheckCircle else Icons.Default.Receipt,
                                contentDescription = null,
                                tint = if (isClosed) CoopSuccess else CoopGreenDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "สัญญา #${contract.contractNo}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isClosed) CoopSuccess.copy(alpha = 0.2f) else CoopDanger.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (isClosed) "ปิดสัญญาแล้ว (Closed)" else "ค้างชำระ (Active)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isClosed) CoopSuccess else CoopDanger,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "วันที่ทำสัญญา: ${contract.contractDate} (ลำดับชำระ FIFO)",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("เงินต้นคงเหลือ", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(contract.principal),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text("ดอกเบี้ยค้าง", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(contract.overdueInterest),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text("ค่าปรับ", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(contract.penaltyFee),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ยอดรวมคงค้าง", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(contractTotal),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isClosed) CoopSuccess else CoopDanger
                            )
                        }
                    }
                }
            }
        }
    }
}
