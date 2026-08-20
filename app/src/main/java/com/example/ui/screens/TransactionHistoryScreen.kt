package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
import androidx.core.content.FileProvider
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.domain.export.TransactionCsvExporter
import com.example.ui.components.CsvExportResultDialog
import com.example.ui.components.MemberPaymentTimelineReportDialog
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionHistoryScreen(
    members: List<MemberEntity>,
    transactionLogs: List<TransactionLogEntity>,
    selectedMemberCode: String,
    onSelectMember: (String) -> Unit,
    allContracts: List<LoanContractEntity> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }

    var searchQuery by remember { mutableStateOf("") }
    var activeMemberFilter by remember { mutableStateOf(selectedMemberCode) }
    var floorFilterOnly by remember { mutableStateOf(false) }

    var exportedPdfFile by remember { mutableStateOf<File?>(null) }
    var showPdfExportDialog by remember { mutableStateOf(false) }
    var exportedCsvFile by remember { mutableStateOf<File?>(null) }
    var showCsvExportDialog by remember { mutableStateOf(false) }
    var targetExportMember by remember { mutableStateOf<MemberEntity?>(null) }
    var selectedMemberForTimelineReport by remember { mutableStateOf<MemberEntity?>(null) }

    if (selectedMemberForTimelineReport != null) {
        MemberPaymentTimelineReportDialog(
            member = selectedMemberForTimelineReport!!,
            contracts = allContracts,
            transactionLogs = transactionLogs,
            onDismiss = { selectedMemberForTimelineReport = null }
        )
    }

    // Filtered Transaction Logs
    val filteredLogs = remember(transactionLogs, activeMemberFilter, searchQuery, floorFilterOnly) {
        transactionLogs.filter { log ->
            val matchesMember = if (activeMemberFilter == "ALL_MEMBERS") true else log.memberCode == activeMemberFilter
            val matchesSearch = searchQuery.isBlank() ||
                    log.saleId.contains(searchQuery, ignoreCase = true) ||
                    log.memberName.contains(searchQuery, ignoreCase = true) ||
                    log.formattedDate.contains(searchQuery, ignoreCase = true) ||
                    log.memberCode.contains(searchQuery, ignoreCase = true)
            val matchesFloor = if (floorFilterOnly) log.floorGuaranteeApplied else true

            matchesMember && matchesSearch && matchesFloor
        }
    }

    // Portfolio Totals for Filtered Transactions
    val totalGrossSales = remember(filteredLogs) { filteredLogs.sumOf { it.grossIncome } }
    val totalDebtDeducted = remember(filteredLogs) { filteredLogs.sumOf { it.finalDeduction } }
    val totalMemberNet = remember(filteredLogs) { filteredLogs.sumOf { it.memberNetIncome } }
    val totalSavingsAccumulated = remember(filteredLogs) { filteredLogs.sumOf { it.excessAmount } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Section Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CoopGreenLight,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = "Transaction History",
                        tint = CoopGreenDark,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "ประวัติการหักชำระหนี้ (TB_Transaction_Log)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                    Text(
                        text = "Member Payment Records & Historical Deductions Audit",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val currentTargetMember = members.find { it.memberCode == activeMemberFilter } ?: members.firstOrNull()
                if (currentTargetMember != null) {
                    OutlinedButton(
                        onClick = { selectedMemberForTimelineReport = currentTargetMember },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_timeline_report_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Timeline Report",
                            modifier = Modifier.size(16.dp),
                            tint = CoopGreenDark
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("สรุปไทม์ไลน์", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CoopGreenDark)
                    }
                }

                Button(
                    onClick = {
                        val memberNameStr = if (activeMemberFilter == "ALL_MEMBERS") "สมาชิกทั้งหมด" else activeMemberFilter
                        val file = generateTransactionHistoryPdf(context, memberNameStr, filteredLogs)
                        if (file != null) {
                            exportedPdfFile = file
                            showPdfExportDialog = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                    modifier = Modifier.testTag("export_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "Export PDF",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val targetMember = members.find { it.memberCode == activeMemberFilter }
                        val file = TransactionCsvExporter.exportMemberTransactionCsvFile(context, targetMember, filteredLogs)
                        if (file != null) {
                            exportedCsvFile = file
                            targetExportMember = targetMember
                            showCsvExportDialog = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                    modifier = Modifier.testTag("export_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Export CSV",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search & Filter Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ค้นหาด้วยเลขที่ใบขาย (Sale ID), วันที่, หรือชื่อสมาชิก...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = CoopGreenDark) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_transaction_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Member Filter Chips
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Filter Member",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "กรองรายชื่อสมาชิก:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = activeMemberFilter == "ALL_MEMBERS",
                        onClick = { activeMemberFilter = "ALL_MEMBERS" },
                        label = { Text("สมาชิกทั้งหมด", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoopGreenDark,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("tx_filter_chip_all")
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
                            modifier = Modifier.testTag("tx_filter_chip_${m.memberCode}")
                        )
                    }

                    FilterChip(
                        selected = floorFilterOnly,
                        onClick = { floorFilterOnly = !floorFilterOnly },
                        label = { Text("เฉพาะสิทธิ์ประกันรายได้ 543 บ.", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoopGold,
                            selectedLabelColor = Color.Black
                        ),
                        modifier = Modifier.testTag("tx_filter_chip_floor_543")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Portfolio Financial Highlights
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
                    Text(
                        text = "สรุปยอดรายการชำระ (${filteredLogs.size} รายการ)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoopGreenLight
                    ) {
                        Text(
                            text = if (activeMemberFilter == "ALL_MEMBERS") "สมาชิกทั้งหมด" else activeMemberFilter,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = CoopGreenDark.copy(alpha = 0.2f)
                )

                // Stats Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("ยอดขายรวม (Gross)", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(totalGrossSales),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("หักชำระหนี้รวม", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(totalDebtDeducted),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopDanger
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("สุทธิตกถึงสมาชิก", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(totalMemberNet),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopSuccess
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("เงินออมสัจจะสมทบ", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = currencyFormat.format(totalSavingsAccumulated),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7A5C00)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val memberNameStr = if (activeMemberFilter == "ALL_MEMBERS") "สมาชิกทั้งหมด" else activeMemberFilter
                        val file = generateTransactionHistoryPdf(context, memberNameStr, filteredLogs)
                        if (file != null) {
                            exportedPdfFile = file
                            showPdfExportDialog = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_pdf_summary_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "Export PDF Statement",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ส่งออกรายงานสรุปประวัติชำระหนี้ (PDF Statement)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showPdfExportDialog && exportedPdfFile != null) {
            val pdfFile = exportedPdfFile!!
            AlertDialog(
                onDismissRequest = { showPdfExportDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Export Success",
                        tint = CoopSuccess,
                        modifier = Modifier.size(40.dp)
                    )
                },
                title = {
                    Text(
                        text = "ส่งออกรายงาน PDF สำเร็จ!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "สร้างเอกสารรายงานประวัติการหักชำระหนี้ (${filteredLogs.size} รายการ) สำเร็จแล้ว สำหรับนำไปใช้อ้างอิงทางการเงินส่วนบุคคล",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("📄 ชื่อไฟล์: ${pdfFile.name}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("📁 ขนาดไฟล์: ${pdfFile.length() / 1024} KB", fontSize = 11.sp, color = Color.Gray)
                                Text("👤 กรองสมาชิก: ${if (activeMemberFilter == "ALL_MEMBERS") "ทั้งหมด" else activeMemberFilter}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                },
                confirmButton = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { openPdfFile(context, pdfFile) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoopGreenDark),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "Open", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("เปิดไฟล์", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { sharePdfFile(context, pdfFile) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("แชร์ PDF", fontSize = 12.sp)
                        }
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showPdfExportDialog = false },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("ปิด", fontSize = 12.sp)
                    }
                }
            )
        }

        // CSV Export Result Dialog
        if (showCsvExportDialog && exportedCsvFile != null) {
            CsvExportResultDialog(
                csvFile = exportedCsvFile!!,
                member = targetExportMember,
                logs = filteredLogs,
                onDismiss = { showCsvExportDialog = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Transaction List Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "รายการบันทึกประวัติการรับชำระ",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "เรียงจากล่าสุด",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Transaction Card List
        if (filteredLogs.isEmpty()) {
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
                        imageVector = Icons.Default.Info,
                        contentDescription = "No Logs",
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ไม่พบประวัติการหักชำระหนี้",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                    Text(
                        text = "ไม่มีข้อมูลประวัติการทำรายการในระบบตามเงื่อนไขการค้นหา",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filteredLogs.forEach { log ->
                    val memberObj = members.find { it.memberCode == log.memberCode }
                    TransactionRecordCard(
                        log = log,
                        onViewMemberTimeline = {
                            if (memberObj != null) {
                                selectedMemberForTimelineReport = memberObj
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionRecordCard(
    log: TransactionLogEntity,
    onViewMemberTimeline: (() -> Unit)? = null
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }
    var isPayloadExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_card_${log.saleId}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = CoopGreenLight,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "Sale",
                            tint = CoopGreenDark,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "เลขที่ใบขาย: #${log.saleId}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "${log.formattedDate} | สมาชิก: ${log.memberName} (${log.memberCode})",
                            fontSize = 11.sp,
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
                            contentDescription = "Success",
                            tint = CoopSuccess,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = log.status,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopSuccess
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            )

            // Gross & Deduction Highlight Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(text = "ยอดขายผลผลิตรวม (Gross Sales)", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = currencyFormat.format(log.grossIncome),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "ยอดหักชำระหนี้สุทธิ", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "-${currencyFormat.format(log.finalDeduction)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopDanger
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tier & Floor Guarantee Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Tier: ${log.tierName} (${(log.tierRatePercent * 100).toInt()}%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (log.floorGuaranteeApplied) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CoopGold.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
                                text = "คุ้มครองรายได้ขั้นต่ำ 543 บาท",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF523D00)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Net Income & Savings Outcome Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoopGreenLight.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("รายได้สุทธิตกถึงสมาชิก", fontSize = 11.sp, color = Color.DarkGray)
                        Text(
                            text = currencyFormat.format(log.memberNetIncome),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopSuccess
                        )
                    }

                    if (log.excessAmount > 0) {
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = "Savings",
                                    tint = Color(0xFF7A5C00),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("นำฝากสัจจะสมทบ", fontSize = 11.sp, color = Color.DarkGray)
                            }
                            Text(
                                text = "+${currencyFormat.format(log.excessAmount)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7A5C00)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Row: View Member Timeline & Expand JSON Payload
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onViewMemberTimeline != null) {
                    Surface(
                        onClick = onViewMemberTimeline,
                        shape = RoundedCornerShape(8.dp),
                        color = CoopGreenDark.copy(alpha = 0.1f),
                        modifier = Modifier.testTag("view_member_timeline_chip_${log.saleId}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = "Timeline",
                                tint = CoopGreenDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ดูไทม์ไลน์สมาชิกรายนี้",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(
                    modifier = Modifier
                        .clickable { isPayloadExpanded = !isPayloadExpanded }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = "Audit Payload",
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPayloadExpanded) "ซ่อน Audit" else "ดู Audit Payload",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Icon(
                        imageVector = if (isPayloadExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AnimatedVisibility(visible = isPayloadExpanded) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Text(
                        text = log.jsonPayload,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

fun generateTransactionHistoryPdf(
    context: Context,
    memberNameFilter: String,
    logs: List<TransactionLogEntity>
): File? {
    try {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points

        val titlePaint = Paint().apply {
            color = android.graphics.Color.rgb(18, 80, 52)
            textSize = 15f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val subTitlePaint = Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 10f
            isAntiAlias = true
        }

        val headerBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(232, 245, 233)
            style = Paint.Style.FILL
        }

        val tableHeaderPaint = Paint().apply {
            color = android.graphics.Color.rgb(26, 82, 118)
            textSize = 9f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 8.5f
            isAntiAlias = true
        }

        val boldTextPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 8.5f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val borderPaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
        }

        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("th", "TH"))
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        var currentPageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNum).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Header Banner
        canvas.drawRect(20f, 20f, (pageWidth - 20).toFloat(), 85f, headerBgPaint)
        canvas.drawRect(20f, 20f, (pageWidth - 20).toFloat(), 85f, borderPaint)

        canvas.drawText("สหกรณ์ผู้เลี้ยงไก่ไข่ - รายงานประวัติการหักชำระหนี้ (Payment History)", 32f, 45f, titlePaint)
        canvas.drawText("Supphanimit Egg Farmer Cooperative | เอกสารสรุปประวัติการชำระหนี้สำหรับสมาชิก", 32f, 62f, subTitlePaint)
        canvas.drawText("วันที่ออกเอกสาร: $dateStr | สมาชิก: $memberNameFilter | จำนวนรายการ: ${logs.size}", 32f, 76f, subTitlePaint)

        var yPos = 100f

        // Draw Summary Box
        val totalGross = logs.sumOf { it.grossIncome }
        val totalDeduction = logs.sumOf { it.finalDeduction }
        val totalNet = logs.sumOf { it.memberNetIncome }
        val totalSavings = logs.sumOf { it.excessAmount }

        val summaryBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(245, 247, 248)
            style = Paint.Style.FILL
        }
        canvas.drawRect(20f, yPos, (pageWidth - 20).toFloat(), yPos + 45f, summaryBgPaint)
        canvas.drawRect(20f, yPos, (pageWidth - 20).toFloat(), yPos + 45f, borderPaint)

        canvas.drawText("สรุปยอดรวมทางการเงิน:", 30f, yPos + 18f, boldTextPaint)
        canvas.drawText("ยอดขายรวม: ${currencyFormat.format(totalGross)}", 30f, yPos + 34f, textPaint)
        canvas.drawText("หักชำระหนี้รวม: ${currencyFormat.format(totalDeduction)}", 170f, yPos + 34f, textPaint)
        canvas.drawText("สุทธิตกถึงสมาชิก: ${currencyFormat.format(totalNet)}", 320f, yPos + 34f, textPaint)
        canvas.drawText("ฝากสัจจะสมทบ: ${currencyFormat.format(totalSavings)}", 460f, yPos + 34f, textPaint)

        yPos += 58f

        // Table Column Header positions
        val colSaleId = 25f
        val colDate = 85f
        val colMember = 165f
        val colGross = 270f
        val colTier = 345f
        val colDeduction = 405f
        val colNet = 475f
        val colStatus = 540f

        fun drawTableHeader(c: Canvas, y: Float) {
            val thBg = Paint().apply {
                color = android.graphics.Color.rgb(220, 237, 226)
                style = Paint.Style.FILL
            }
            c.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 20f, thBg)
            c.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 20f, borderPaint)

            c.drawText("ใบขาย #", colSaleId, y + 14f, tableHeaderPaint)
            c.drawText("วันที่", colDate, y + 14f, tableHeaderPaint)
            c.drawText("สมาชิก", colMember, y + 14f, tableHeaderPaint)
            c.drawText("ยอดขายรวม", colGross, y + 14f, tableHeaderPaint)
            c.drawText("Tier %", colTier, y + 14f, tableHeaderPaint)
            c.drawText("หักชำระหนี้", colDeduction, y + 14f, tableHeaderPaint)
            c.drawText("สุทธิสมาชิก", colNet, y + 14f, tableHeaderPaint)
            c.drawText("สถานะ", colStatus, y + 14f, tableHeaderPaint)
        }

        drawTableHeader(canvas, yPos)
        yPos += 20f

        logs.forEachIndexed { index, log ->
            if (yPos > pageHeight - 50f) {
                pdfDocument.finishPage(page)
                currentPageNum++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNum).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPos = 30f
                drawTableHeader(canvas, yPos)
                yPos += 20f
            }

            val rowBg = Paint().apply {
                color = if (index % 2 == 0) android.graphics.Color.WHITE else android.graphics.Color.rgb(250, 250, 250)
                style = Paint.Style.FILL
            }
            canvas.drawRect(20f, yPos, (pageWidth - 20).toFloat(), yPos + 18f, rowBg)
            canvas.drawRect(20f, yPos, (pageWidth - 20).toFloat(), yPos + 18f, borderPaint)

            canvas.drawText("#${log.saleId}", colSaleId, yPos + 13f, textPaint)
            canvas.drawText(log.formattedDate, colDate, yPos + 13f, textPaint)
            val truncatedName = if (log.memberName.length > 14) log.memberName.take(12) + ".." else log.memberName
            canvas.drawText(truncatedName, colMember, yPos + 13f, textPaint)
            canvas.drawText(currencyFormat.format(log.grossIncome), colGross, yPos + 13f, textPaint)
            canvas.drawText("${(log.tierRatePercent * 100).toInt()}%", colTier, yPos + 13f, textPaint)
            canvas.drawText(currencyFormat.format(log.finalDeduction), colDeduction, yPos + 13f, boldTextPaint)
            canvas.drawText(currencyFormat.format(log.memberNetIncome), colNet, yPos + 13f, textPaint)
            canvas.drawText(log.status, colStatus, yPos + 13f, textPaint)

            yPos += 18f
        }

        canvas.drawText("หน้า $currentPageNum | สหกรณ์ผู้เลี้ยงไก่ไข่ จำกัด - เอกสารประวัติการหักชำระหนี้", 20f, pageHeight - 20f, subTitlePaint)

        pdfDocument.finishPage(page)

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Coop_Payment_History_$timeStamp.pdf"
        val pdfFile = File(context.cacheDir, fileName)

        FileOutputStream(pdfFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return pdfFile
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

fun sharePdfFile(context: Context, pdfFile: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "แชร์รายงานประวัติชำระหนี้ (PDF)")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun openPdfFile(context: Context, pdfFile: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "เปิดเอกสาร PDF")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
