package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberSearchScreen(
    members: List<MemberEntity>,
    allContracts: List<LoanContractEntity>,
    transactionLogs: List<TransactionLogEntity>,
    onInitiateRepayment: (memberCode: String) -> Unit,
    onSelectMember: (memberCode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedDebtFilter by remember { mutableStateOf("ALL") } // ALL, WITH_DEBT, DEBT_FREE
    var selectedFarmFilter by remember { mutableStateOf("ALL") } // ALL or specific farmType
    var selectedMemberForTimeline by remember { mutableStateOf<MemberEntity?>(null) }

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }

    // Distinct farm types for quick filter chips
    val farmTypes = remember(members) {
        listOf("ALL") + members.map { it.farmType }.distinct().sorted()
    }

    // Calculation of debt per member
    val memberDebtMap = remember(allContracts) {
        allContracts.groupBy { it.memberCode }.mapValues { entry ->
            entry.value.filter { it.status.equals("Active", ignoreCase = true) }
                .sumOf { it.principal + it.overdueInterest + it.penaltyFee + it.currentInterest }
        }
    }

    // Calculation of active contracts count per member
    val memberActiveContractsCount = remember(allContracts) {
        allContracts.groupBy { it.memberCode }.mapValues { entry ->
            entry.value.count { it.status.equals("Active", ignoreCase = true) }
        }
    }

    // Calculation of transactions count per member
    val memberTransactionsCount = remember(transactionLogs) {
        transactionLogs.groupBy { it.memberCode }.mapValues { it.value.size }
    }

    // Filter members based on query and chips
    val filteredMembers = remember(members, searchQuery, selectedDebtFilter, selectedFarmFilter, memberDebtMap) {
        val query = searchQuery.trim().lowercase()
        members.filter { member ->
            // Search criteria: ID, Name, Phone, or FarmType
            val matchesQuery = query.isEmpty() ||
                    member.memberCode.lowercase().contains(query) ||
                    member.fullName.lowercase().contains(query) ||
                    member.phone.contains(query) ||
                    member.farmType.lowercase().contains(query)

            // Debt filter criteria
            val debt = memberDebtMap[member.memberCode] ?: 0.0
            val matchesDebt = when (selectedDebtFilter) {
                "WITH_DEBT" -> debt > 0.0
                "DEBT_FREE" -> debt <= 0.0
                else -> true
            }

            // Farm filter criteria
            val matchesFarm = selectedFarmFilter == "ALL" || member.farmType.equals(selectedFarmFilter, ignoreCase = true)

            matchesQuery && matchesDebt && matchesFarm
        }
    }

    // Timeline dialog
    if (selectedMemberForTimeline != null) {
        MemberPaymentTimelineReportDialog(
            member = selectedMemberForTimeline!!,
            contracts = allContracts,
            transactionLogs = transactionLogs,
            onDismiss = { selectedMemberForTimeline = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("member_search_screen")
    ) {
        // Screen Title & Header Summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ค้นหาสมาชิกและเริ่มชำระหนี้",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                }
                Text(
                    text = "ค้นหาด้วยรหัสสมาชิก, ชื่อ-นามสกุล หรือประเภทพืชผล เพื่อเริ่มขั้นตอนการตัดชำระ",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ค้นหา เช่น MB-001, สมหมาย, โคนม, 081...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Icon",
                    tint = CoopGreenDark
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("clear_search_query_button")
                    ) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CoopGreenDark,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("member_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedDebtFilter == "ALL",
                onClick = { selectedDebtFilter = "ALL" },
                label = { Text("ทั้งหมด (${members.size})", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CoopGreenDark,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("filter_all_members")
            )

            FilterChip(
                selected = selectedDebtFilter == "WITH_DEBT",
                onClick = { selectedDebtFilter = "WITH_DEBT" },
                label = {
                    val count = members.count { (memberDebtMap[it.memberCode] ?: 0.0) > 0.0 }
                    Text("มีหนี้ค้างชำระ ($count)", fontSize = 11.sp)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CoopDanger,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("filter_with_debt")
            )

            FilterChip(
                selected = selectedDebtFilter == "DEBT_FREE",
                onClick = { selectedDebtFilter = "DEBT_FREE" },
                label = {
                    val count = members.count { (memberDebtMap[it.memberCode] ?: 0.0) <= 0.0 }
                    Text("ปลอดหนี้แล้ว ($count)", fontSize = 11.sp)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CoopSuccess,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("filter_debt_free")
            )

            // Farm types chips
            farmTypes.filter { it != "ALL" }.forEach { farm ->
                FilterChip(
                    selected = selectedFarmFilter == farm,
                    onClick = {
                        selectedFarmFilter = if (selectedFarmFilter == farm) "ALL" else farm
                    },
                    label = { Text(farm, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoopGreenLight,
                        selectedLabelColor = CoopGreenDark
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Result Count Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "พบ ${filteredMembers.size} รายการ",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.DarkGray
            )

            if (searchQuery.isNotEmpty() || selectedDebtFilter != "ALL" || selectedFarmFilter != "ALL") {
                Text(
                    text = "รีเซ็ตตัวกรอง",
                    fontSize = 11.sp,
                    color = CoopGreenDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            searchQuery = ""
                            selectedDebtFilter = "ALL"
                            selectedFarmFilter = "ALL"
                        }
                        .padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Members List or Empty State
        if (filteredMembers.isEmpty()) {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Not Found",
                        tint = Color.LightGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "ไม่พบข้อมูลสมาชิกที่ค้นหา",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ลองค้นหาด้วยคำอื่น เช่น รหัสสมาชิก หรือชื่อพืชผล",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredMembers, key = { it.memberCode }) { member ->
                    val debt = memberDebtMap[member.memberCode] ?: 0.0
                    val activeContracts = memberActiveContractsCount[member.memberCode] ?: 0
                    val txCount = memberTransactionsCount[member.memberCode] ?: 0

                    MemberSearchResultCard(
                        member = member,
                        totalDebt = debt,
                        activeContractsCount = activeContracts,
                        transactionsCount = txCount,
                        currencyFormat = currencyFormat,
                        onInitiateRepayment = {
                            onSelectMember(member.memberCode)
                            onInitiateRepayment(member.memberCode)
                        },
                        onViewTimeline = {
                            selectedMemberForTimeline = member
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MemberSearchResultCard(
    member: MemberEntity,
    totalDebt: Double,
    activeContractsCount: Int,
    transactionsCount: Int,
    currencyFormat: NumberFormat,
    onInitiateRepayment: () -> Unit,
    onViewTimeline: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val hasDebt = totalDebt > 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_card_${member.memberCode}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row: Avatar, Member Code, Full Name, Status Chip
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
                        color = if (hasDebt) CoopGreenLight else CoopSuccess.copy(alpha = 0.2f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = if (hasDebt) CoopGreenDark else CoopSuccess,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CoopGreenDark.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = member.memberCode,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopGreenDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = member.fullName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "อาชีพ: ${member.farmType} | โทร: ${member.phone}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Debt Status Tag
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hasDebt) CoopDanger.copy(alpha = 0.12f) else CoopSuccess.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (hasDebt) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (hasDebt) CoopDanger else CoopSuccess,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hasDebt) "มีหนี้ค้าง" else "ปลอดหนี้",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasDebt) CoopDanger else CoopSuccess
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Debt & Savings Balance Summary Grid
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("หนี้คงค้างรวม:", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(totalDebt),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasDebt) CoopDanger else CoopSuccess
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("สัญญาที่เปิดอยู่:", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = "$activeContractsCount สัญญา",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CoopGreenDark
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("เงินสัจจะสะสม:", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(member.excessSavings),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF7A5C00)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Row: Initiate Repayment (Primary) + Timeline (Secondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onViewTimeline,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_timeline_${member.memberCode}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Timeline,
                        contentDescription = "Timeline",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ไทม์ไลน์ ($transactionsCount)", fontSize = 11.sp, color = CoopGreenDark, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onInitiateRepayment,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasDebt) CoopGreenDark else CoopSuccess
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("btn_repay_${member.memberCode}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = "Repay",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasDebt) "เริ่มบันทึกชำระหนี้" else "บันทึกยอดขาย",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
