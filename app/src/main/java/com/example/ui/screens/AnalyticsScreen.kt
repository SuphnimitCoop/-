package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import com.example.domain.engine.CoopCalculationEngine
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGoldLight
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopGreenMedium
import com.example.ui.theme.CoopSuccess
import com.example.ui.theme.CoopTeal
import com.example.ui.theme.CoopTealLight
import com.example.ui.theme.CoopWarning
import java.text.NumberFormat
import java.util.Locale

data class MonthlyTrendItem(
    val monthLabel: String,
    val grossIncome: Double,
    val debtDeducted: Double,
    val memberNetIncome: Double,
    val transactionCount: Int
)

data class ProductionHistoryItem(
    val monthLabel: String,
    val memberOutput: Double,
    val peerAverageOutput: Double,
    val unit: String
)

enum class DashboardTab(val title: String) {
    MEMBER_PERFORMANCE("ผลผลิตรายบุคคล"),
    PEER_COMPARISON("เปรียบเทียบกลุ่ม"),
    PAYMENT_TRENDS("แนวโน้มชำระหนี้")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyticsScreen(
    members: List<MemberEntity>,
    allContracts: List<LoanContractEntity> = emptyList(),
    transactionLogs: List<TransactionLogEntity> = emptyList(),
    selectedMemberCode: String = "ALL_MEMBERS",
    onSelectMember: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedDashboardTab by remember { mutableIntStateOf(0) }
    var activeMemberCode by remember {
        mutableStateOf(if (selectedMemberCode == "ALL_MEMBERS") members.firstOrNull()?.memberCode ?: "MB-001" else selectedMemberCode)
    }
    var farmTypeFilter by remember { mutableStateOf("ALL") } // "ALL", "EGG", "SWINE"

    // Active selected member
    val currentMember = remember(members, activeMemberCode) {
        members.find { it.memberCode == activeMemberCode } ?: members.firstOrNull()
    }

    // Filtered members list based on farm type
    val filteredMemberList = remember(members, farmTypeFilter) {
        when (farmTypeFilter) {
            "EGG" -> members.filter { it.farmType == "EGG" }
            "SWINE" -> members.filter { it.farmType == "SWINE" }
            else -> members
        }
    }

    // Monthly Trends for Payment Screen
    val monthlyTrends = remember(transactionLogs, activeMemberCode) {
        val baseMonths = listOf("มี.ค.", "เม.ย.", "พ.ค.", "มิ.ย.", "ก.ค.", "ส.ค.")
        val sampleMockTrends = mapOf(
            "มี.ค." to Triple(3800.0, 1500.0, 2300.0),
            "เม.ย." to Triple(4200.0, 1800.0, 2400.0),
            "พ.ค." to Triple(4500.0, 2050.0, 2450.0),
            "มิ.ย." to Triple(4900.0, 2200.0, 2700.0),
            "ก.ค." to Triple(5100.0, 2350.0, 2750.0),
            "ส.ค." to Triple(5400.0, 2500.0, 2900.0)
        )

        val filteredLogs = transactionLogs.filter { it.memberCode == activeMemberCode }

        baseMonths.mapIndexed { _, monthName ->
            val monthLogs = filteredLogs.filter { it.formattedDate.contains(monthName) }
            val (gross, debt, net) = if (monthLogs.isNotEmpty()) {
                Triple(
                    monthLogs.sumOf { it.grossIncome },
                    monthLogs.sumOf { it.finalDeduction },
                    monthLogs.sumOf { it.memberNetIncome }
                )
            } else {
                val base = sampleMockTrends[monthName] ?: Triple(4000.0, 1800.0, 2200.0)
                val multiplier = when (activeMemberCode) {
                    "MB-002" -> 0.85
                    "MB-003" -> 1.25
                    "MB-004" -> 0.90
                    else -> 1.05
                }
                Triple(base.first * multiplier, base.second * multiplier, base.third * multiplier)
            }

            MonthlyTrendItem(
                monthLabel = monthName,
                grossIncome = gross,
                debtDeducted = debt,
                memberNetIncome = net,
                transactionCount = if (monthLogs.isNotEmpty()) monthLogs.size else (1..3).random()
            )
        }
    }

    // Debt reduction data for current member
    val selectedMemberContracts = remember(allContracts, activeMemberCode) {
        allContracts.filter { it.memberCode == activeMemberCode }
    }
    val totalContractPrincipal = remember(selectedMemberContracts) {
        if (selectedMemberContracts.isNotEmpty()) {
            selectedMemberContracts.sumOf { it.principal + 15000.0 }
        } else {
            35000.0
        }
    }
    val totalPaidSoFar = remember(monthlyTrends) {
        monthlyTrends.sumOf { it.debtDeducted }
    }
    val remainingDebt = (totalContractPrincipal - totalPaidSoFar).coerceAtLeast(0.0)
    val debtPaidPercentage = if (totalContractPrincipal > 0) {
        (totalPaidSoFar / totalContractPrincipal * 100).coerceIn(0.0, 100.0)
    } else 0.0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Main Screen Header Banner
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = CoopGreenLight,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Dashboard,
                    contentDescription = "Performance Dashboard",
                    tint = CoopGreenDark,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "แดชบอร์ดผลผลิตสมาชิก & สถิติกลุ่ม",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )
                Text(
                    text = "Member Production Metrics & Peer Group Benchmark Dashboard",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Dashboard Sub-navigation Tabs
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DashboardTab.entries.forEachIndexed { index, tab ->
                    val isSelected = selectedDashboardTab == index
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) CoopGreenDark else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedDashboardTab = index }
                            .testTag("dashboard_subtab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Member Selector Chips
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            imageVector = Icons.Default.Person,
                            contentDescription = "Member",
                            tint = CoopGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "เลือกเกษตรกรสมาชิก:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                    }

                    // Farm Type Filter Chips (Egg / Swine / All)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FarmFilterPill(
                            label = "ทั้งหมด",
                            isSelected = farmTypeFilter == "ALL",
                            onClick = { farmTypeFilter = "ALL" },
                            testTag = "filter_farm_all"
                        )
                        FarmFilterPill(
                            label = "🐔 ไก่ไข่",
                            isSelected = farmTypeFilter == "EGG",
                            onClick = { farmTypeFilter = "EGG" },
                            testTag = "filter_farm_egg"
                        )
                        FarmFilterPill(
                            label = "🐷 สุกรขุน",
                            isSelected = farmTypeFilter == "SWINE",
                            onClick = { farmTypeFilter = "SWINE" },
                            testTag = "filter_farm_swine"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    filteredMemberList.forEach { m ->
                        val isSelected = activeMemberCode == m.memberCode
                        val farmIcon = if (m.farmType == "EGG") "🐔" else "🐷"
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                activeMemberCode = m.memberCode
                                onSelectMember(m.memberCode)
                            },
                            label = {
                                Text(
                                    text = "$farmIcon ${m.memberCode} ${m.fullName.substringBefore(" ")}",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoopGreenDark,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("member_chip_${m.memberCode}")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // RENDER CONTENT BASED ON SELECTED TAB
        when (selectedDashboardTab) {
            0 -> {
                // TAB 0: MEMBER PERFORMANCE INDIVIDUAL DEEP-DIVE
                if (currentMember != null) {
                    MemberIndividualPerformanceView(
                        member = currentMember,
                        allMembersInGroup = members.filter { it.farmType == currentMember.farmType }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("ไม่พบข้อมูลสมาชิก กรุณาเลือกสมาชิกใหม่", color = Color.Gray)
                    }
                }
            }

            1 -> {
                // TAB 1: PEER COMPARISON & GROUP BENCHMARK MATRIX
                PeerComparisonGroupView(
                    members = members,
                    activeFarmTypeFilter = farmTypeFilter,
                    selectedMemberCode = activeMemberCode,
                    onSelectMember = {
                        activeMemberCode = it
                        onSelectMember(it)
                        selectedDashboardTab = 0 // jump to details
                    }
                )
            }

            2 -> {
                // TAB 2: RECHARTS MONTHLY PAYMENT & DEBT REDUCTION TRENDS
                RechartsMonthlyBarChartCard(
                    memberName = "${currentMember?.memberCode ?: ""} ${currentMember?.fullName ?: ""}",
                    monthlyTrends = monthlyTrends
                )

                Spacer(modifier = Modifier.height(16.dp))

                TotalDebtReductionProgressCard(
                    memberName = currentMember?.fullName,
                    totalPrincipal = totalContractPrincipal,
                    totalPaidSoFar = totalPaidSoFar,
                    remainingDebt = remainingDebt,
                    debtPaidPercentage = debtPaidPercentage
                )
            }
        }
    }
}

/**
 * Farm Type Filter Pill Small Button
 */
@Composable
fun FarmFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) CoopGreenLight else MaterialTheme.colorScheme.surfaceVariant,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, CoopGreenDark) else null,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) CoopGreenDark else Color.DarkGray,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/**
 * INDIVIDUAL MEMBER PERFORMANCE COMPONENT
 * Shows comprehensive production metrics (Egg production or Swine weight),
 * peer benchmark comparison charts, FCR efficiency, flock mortality, and historical trend.
 */
@Composable
fun MemberIndividualPerformanceView(
    member: MemberEntity,
    allMembersInGroup: List<MemberEntity>
) {
    val isEgg = member.farmType == "EGG"
    val unitLabel = if (isEgg) "แผง (Trays)" else "กิโลกรัม (kg)"
    val unitShort = if (isEgg) "แผง" else "kg"
    val animalLabel = if (isEgg) "แม่ไก่ไข่" else "สุกรขุน"
    val animalUnit = if (isEgg) "ตัว" else "ตัว"

    // Peer group stats
    val peerAvgYield = member.groupAvgYield
    val yieldDiff = member.cumulativeYield - peerAvgYield
    val yieldDiffPercent = if (peerAvgYield > 0) (yieldDiff / peerAvgYield) * 100 else 0.0
    val isAbovePeer = yieldDiff >= 0

    // Feed and FCR metrics
    val totalFeedKg = member.feedBagsUsed * 30.0
    val fcrValue = if (member.cumulativeYield > 0) totalFeedKg / member.cumulativeYield else 0.0
    val fcrOptimal = fcrValue <= 3.2

    // Mortality rate
    val mortalityRate = if (member.totalAnimals > 0) (member.mortalityCount.toDouble() / member.totalAnimals) * 100 else 0.0
    val isMortalitySafe = mortalityRate <= 5.0
    val survivingAnimals = (member.totalAnimals - member.mortalityCount).coerceAtLeast(0)

    // Break-even & High Performer status
    val breakEven = CoopCalculationEngine.calculateBreakEven(
        grossIncome = if (member.cumulativeYield >= member.groupAvgYield) 4500.0 else 3200.0,
        feedBagsUsed = member.feedBagsUsed,
        supplyCost = member.supplyCost
    )
    val isHighPerf = CoopCalculationEngine.checkHighPerformer(
        grossIncome = breakEven.grossIncome,
        memberYield = member.cumulativeYield,
        groupAvgYield = member.groupAvgYield,
        excessAmount = member.excessSavings
    )

    // Peer Rank
    val rankInGroup = allMembersInGroup.sortedByDescending { it.cumulativeYield }.indexOfFirst { it.memberCode == member.memberCode } + 1
    val totalInGroup = allMembersInGroup.size

    // Mock Historical Monthly Yield Production (6 Cycles)
    val productionHistory = remember(member) {
        val months = listOf("มี.ค.", "เม.ย.", "พ.ค.", "มิ.ย.", "ก.ค.", "ส.ค.")
        val stepRatio = member.cumulativeYield / 6.0
        val peerStepRatio = member.groupAvgYield / 6.0

        months.mapIndexed { idx, m ->
            val factor = 0.85 + (idx * 0.06)
            val variation = if (idx % 2 == 0) 1.05 else 0.95
            ProductionHistoryItem(
                monthLabel = m,
                memberOutput = (stepRatio * factor * variation * (if (isAbovePeer) 1.1 else 0.95)),
                peerAverageOutput = (peerStepRatio * factor),
                unit = unitShort
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_performance_dashboard_${member.memberCode}"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. HERO MEMBER PROFILE & BADGE CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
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
                            color = if (isEgg) CoopGoldLight else CoopTealLight,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(
                                imageVector = if (isEgg) Icons.Default.Egg else Icons.Default.Pets,
                                contentDescription = "Farm Type",
                                tint = if (isEgg) CoopGold else CoopTeal,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = member.fullName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopGreenDark
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = member.memberCode,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.DarkGray,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "กลุ่มผู้เลี้ยง: ${if (isEgg) "ไก่ไข่ระบบฟาร์มปิด" else "สุกรขุนคุณภาพ"} | สัตว์เลี้ยง: ${member.totalAnimals} $animalUnit",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Rank Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (rankInGroup == 1) CoopGold.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (rankInGroup == 1) Icons.Default.EmojiEvents else Icons.Default.Group,
                                contentDescription = "Rank",
                                tint = if (rankInGroup == 1) CoopGold else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "อันดับ $rankInGroup / $totalInGroup",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (rankInGroup == 1) CoopGold else Color.DarkGray
                            )
                        }
                    }
                }

                // High Performer / Risk Alert Banners
                if (isHighPerf) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoopGold.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CoopGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "High Performer",
                                tint = CoopGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🌟 สมาชิกผลผลิตยอดเยี่ยม (High Performer): ผลผลิตสูงกว่าค่าเฉลี่ยกลุ่มและมีเงินฝากสัจจะสมทบ",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9E5C00)
                            )
                        }
                    }
                } else if (!isMortalitySafe || !isAbovePeer) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoopDanger.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CoopDanger.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Attention",
                                tint = CoopDanger,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (!isMortalitySafe) "⚠️ แจ้งเตือน: อัตราการตายสูง (%.1f%%) สูงกว่าเกณฑ์ 5%% ควรส่งเจ้าหน้าที่แนะนำ".format(mortalityRate)
                                else "⚠️ ผลผลิตสะสมต่ำกว่าเกณฑ์เฉลี่ยกลุ่ม (%.1f %s)".format(yieldDiff, unitShort),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopDanger
                            )
                        }
                    }
                }
            }
        }

        // 2. KEY PRODUCTION METRICS 4-STAT GRID
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card 1: Cumulative Production
            MetricKpiCard(
                modifier = Modifier
                    .weight(1f)
                    .testTag("metric_card_cumulative_yield"),
                title = if (isEgg) "ผลผลิตไข่ไก่สะสม" else "น้ำหนักสุกรขุนสะสม",
                value = "%,.1f".format(member.cumulativeYield),
                unit = unitShort,
                badgeText = if (isAbovePeer) "+%.1f%% จากกลุ่ม".format(yieldDiffPercent) else "%.1f%% จากกลุ่ม".format(yieldDiffPercent),
                badgeIsPositive = isAbovePeer,
                icon = if (isEgg) Icons.Default.Egg else Icons.Default.Scale,
                iconColor = if (isEgg) CoopGold else CoopTeal
            )

            // Card 2: Peer Group Average
            MetricKpiCard(
                modifier = Modifier
                    .weight(1f)
                    .testTag("metric_card_peer_average"),
                title = "ค่าเฉลี่ยกลุ่มสหกรณ์",
                value = "%,.1f".format(peerAvgYield),
                unit = unitShort,
                badgeText = "Benchmark",
                badgeIsPositive = null,
                icon = Icons.Default.Group,
                iconColor = CoopGreenDark
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card 3: FCR (Feed Conversion Ratio)
            MetricKpiCard(
                modifier = Modifier
                    .weight(1f)
                    .testTag("metric_card_fcr"),
                title = "ประสิทธิภาพอาหาร (FCR)",
                value = "%.2f".format(fcrValue),
                unit = "kg อาหาร/ผลผลิต",
                badgeText = if (fcrOptimal) "เกณฑ์ปกติ (<=3.2)" else "ใช้อาหารสูง",
                badgeIsPositive = fcrOptimal,
                icon = Icons.Default.Speed,
                iconColor = if (fcrOptimal) CoopSuccess else CoopWarning
            )

            // Card 4: Survival / Mortality Rate
            MetricKpiCard(
                modifier = Modifier
                    .weight(1f)
                    .testTag("metric_card_mortality"),
                title = "อัตราการรอดชีวิต",
                value = "%.1f%%".format(100.0 - mortalityRate),
                unit = "รอด $survivingAnimals/$animalUnit",
                badgeText = "ตาย $mortalityRate% (${member.mortalityCount} ตัว)",
                badgeIsPositive = isMortalitySafe,
                icon = Icons.Default.Pets,
                iconColor = if (isMortalitySafe) CoopSuccess else CoopDanger
            )
        }

        // 3. PEER COMPARISON GRAPHICAL BENCHMARK BAR CHART
        PeerComparisonGraphicCard(
            member = member,
            peerAvgYield = peerAvgYield,
            allMembersInGroup = allMembersInGroup,
            unitLabel = unitShort
        )

        // 4. HISTORICAL 6-MONTH PRODUCTION TIMELINE CHART
        HistoricalProductionTrendCard(
            memberName = member.fullName.substringBefore(" "),
            isEgg = isEgg,
            historyItems = productionHistory
        )

        // 5. FEED CONSUMPTION & ECONOMIC PRODUCTIVITY CARD
        FeedAndEconomicBreakdownCard(
            member = member,
            breakEven = breakEven,
            isEgg = isEgg
        )
    }
}

/**
 * Metric KPI Card Component
 */
@Composable
fun MetricKpiCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    unit: String,
    badgeText: String,
    badgeIsPositive: Boolean?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = value,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )
                Text(
                    text = unit,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (badgeIsPositive) {
                    true -> CoopSuccess.copy(alpha = 0.12f)
                    false -> CoopDanger.copy(alpha = 0.12f)
                    null -> MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when (badgeIsPositive) {
                        true -> CoopSuccess
                        false -> CoopDanger
                        null -> Color.DarkGray
                    },
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * PEER COMPARISON GRAPHIC CARD
 * Visually displays the individual member yield vs peer group average vs highest in peer cluster.
 */
@Composable
fun PeerComparisonGraphicCard(
    member: MemberEntity,
    peerAvgYield: Double,
    allMembersInGroup: List<MemberEntity>,
    unitLabel: String
) {
    val topYieldInGroup = allMembersInGroup.maxOfOrNull { it.cumulativeYield } ?: (peerAvgYield * 1.25)
    val maxChartVal = maxOf(member.cumulativeYield, peerAvgYield, topYieldInGroup) * 1.2

    val memberRatio = (member.cumulativeYield / maxChartVal).toFloat().coerceIn(0.05f, 1f)
    val peerAvgRatio = (peerAvgYield / maxChartVal).toFloat().coerceIn(0.05f, 1f)
    val topRatio = (topYieldInGroup / maxChartVal).toFloat().coerceIn(0.05f, 1f)

    val isTopPerformer = member.cumulativeYield >= topYieldInGroup

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("peer_comparison_graphic_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Peer Comparison",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "กราฟเปรียบเทียบผลผลิตกับกลุ่มสหกรณ์ (Peer Benchmark)",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "Individual Yield vs. Cluster Average vs. Best in Class",
                            fontSize = 10.5.sp,
                            color = Color.Gray
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (member.cumulativeYield >= peerAvgYield) CoopSuccess.copy(alpha = 0.12f) else CoopDanger.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (member.cumulativeYield >= peerAvgYield) "สูงกว่าค่าเฉลี่ย" else "ต่ำกว่าค่าเฉลี่ย",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (member.cumulativeYield >= peerAvgYield) CoopSuccess else CoopDanger,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Comparative Bars Layout
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // 1. Current Member Bar
                ComparisonBarRow(
                    label = "ผลผลิต ${member.fullName.substringBefore(" ")} (คุณ)",
                    subLabel = "สมาชิก MB-${member.memberCode.takeLast(3)}",
                    value = "%,.1f %s".format(member.cumulativeYield, unitLabel),
                    ratio = memberRatio,
                    barColor = if (member.cumulativeYield >= peerAvgYield) CoopGreenDark else CoopDanger,
                    isHighlighted = true
                )

                // 2. Peer Group Average Bar
                ComparisonBarRow(
                    label = "ค่าเฉลี่ยกลุ่ม (${if (member.farmType == "EGG") "ผู้เลี้ยงไก่ไข่" else "ผู้เลี้ยงสุกรขุน"})",
                    subLabel = "Peer Average Benchmark",
                    value = "%,.1f %s".format(peerAvgYield, unitLabel),
                    ratio = peerAvgRatio,
                    barColor = Color(0xFF64748B),
                    isHighlighted = false
                )

                // 3. Top Performer Bar
                ComparisonBarRow(
                    label = "ฟาร์มผลผลิตสูงสุดในกลุ่ม (Top Farm)",
                    subLabel = if (isTopPerformer) "ฟาร์มของคุณครองอันดับ 1 🏆" else "Best Practice Benchmark",
                    value = "%,.1f %s".format(topYieldInGroup, unitLabel),
                    ratio = topRatio,
                    barColor = CoopGold,
                    isHighlighted = false
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Summary Insight Pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Insight",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (member.cumulativeYield >= peerAvgYield) {
                            "💡 ฟาร์มของคุณทำผลผลิตได้เกินเป้าหมายกลุ่ม (+%,.1f %s) ช่วยรักษาเสถียรภาพรายได้และอัตราหักชำระหนี้ Tier 1 อย่างต่อเนื่อง".format(
                                member.cumulativeYield - peerAvgYield,
                                unitLabel
                            )
                        } else {
                            "💡 ฟาร์มของคุณตามหลังค่าเฉลี่ยกลุ่ม (%,.1f %s) ควรตรวจสอบคุณภาพอาหาร การจัดการโรงเรือน หรือขอรับคำปรึกษาจากทีมสัตวแพทย์สหกรณ์".format(
                                member.cumulativeYield - peerAvgYield,
                                unitLabel
                            )
                        },
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun ComparisonBarRow(
    label: String,
    subLabel: String,
    value: String,
    ratio: Float,
    barColor: Color,
    isHighlighted: Boolean
) {
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(900),
        label = "BarRatio"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                    color = if (isHighlighted) CoopGreenDark else Color.DarkGray
                )
                Text(
                    text = subLabel,
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = value,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isHighlighted) 12.dp else 9.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.LightGray.copy(alpha = 0.25f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio)
                    .fillMaxHeight()
                    .background(barColor, shape = RoundedCornerShape(6.dp))
            )
        }
    }
}

/**
 * HISTORICAL PRODUCTION TREND CARD (6-MONTH TIMELINE)
 */
@Composable
fun HistoricalProductionTrendCard(
    memberName: String,
    isEgg: Boolean,
    historyItems: List<ProductionHistoryItem>
) {
    var selectedIndex by remember { mutableIntStateOf(historyItems.lastIndex) }
    val activeItem = historyItems.getOrNull(selectedIndex) ?: historyItems.lastOrNull()
    val maxVal = remember(historyItems) {
        historyItems.maxOfOrNull { maxOf(it.memberOutput, it.peerAverageOutput) }?.times(1.25) ?: 100.0
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("historical_production_trend_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timeline,
                        contentDescription = "Trend",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "แนวโน้มผลผลิตย้อนหลัง 6 รอบ ($memberName)",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "Production Cycles: Individual Output vs. Target Line",
                            fontSize = 10.5.sp,
                            color = Color.Gray
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CoopGreenLight
                ) {
                    Text(
                        text = if (isEgg) "หน่วย: แผง" else "หน่วย: kg",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Chart Legends
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendBadge(color = CoopGreenDark, label = "ผลผลิตฟาร์ม ($memberName)")
                Spacer(modifier = Modifier.width(16.dp))
                ChartLegendBadge(color = Color(0xFF94A3B8), label = "เป้าหมายเฉลี่ยกลุ่ม (Peer Target)")
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bar Chart Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    historyItems.forEachIndexed { idx, item ->
                        val isSelected = selectedIndex == idx
                        val memberHeightRatio = (item.memberOutput / maxVal).toFloat().coerceIn(0.08f, 1f)
                        val peerHeightRatio = (item.peerAverageOutput / maxVal).toFloat().coerceIn(0.08f, 1f)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { selectedIndex = idx }
                                .padding(horizontal = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                CoopGreenLight.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 3.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    // Member bar
                                    Box(
                                        modifier = Modifier
                                            .width(8.dp)
                                            .fillMaxHeight(memberHeightRatio)
                                            .background(
                                                if (isSelected) CoopGreenDark else CoopGreenMedium,
                                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                            )
                                    )

                                    // Peer avg bar
                                    Box(
                                        modifier = Modifier
                                            .width(8.dp)
                                            .fillMaxHeight(peerHeightRatio)
                                            .background(
                                                Color(0xFFCBD5E1),
                                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.monthLabel,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) CoopGreenDark else Color.DarkGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Tooltip Detail
            if (activeItem != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "รอบประจำเดือน: ${activeItem.monthLabel}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "ฟาร์ม: %,.1f %s".format(activeItem.memberOutput, activeItem.unit),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                            Text(
                                text = "กลุ่ม: %,.1f %s".format(activeItem.peerAverageOutput, activeItem.unit),
                                fontSize = 11.5.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * FEED CONSUMPTION & ECONOMIC PRODUCTIVITY CARD
 */
@Composable
fun FeedAndEconomicBreakdownCard(
    member: MemberEntity,
    breakEven: com.example.domain.model.BreakEvenAnalysis,
    isEgg: Boolean
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feed_economic_breakdown_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalAtm,
                        contentDescription = "Economics",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "การวิเคราะห์ต้นทุนอาหารและจุดคุ้มทุน (Cost & Break-even)",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "Feed Consumption Cost vs. Revenue Contribution",
                            fontSize = 10.5.sp,
                            color = Color.Gray
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (breakEven.isAboveBreakEven) CoopSuccess.copy(alpha = 0.12f) else CoopDanger.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (breakEven.isAboveBreakEven) "มีกำไรเหนือนิรภัย" else "ต่ำกว่าจุดคุ้มทุน",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (breakEven.isAboveBreakEven) CoopSuccess else CoopDanger,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Economic Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("อาหารที่ใช้ (${member.feedBagsUsed} ถุง)", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(breakEven.feedCost),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("อุปกรณ์/เวชภัณฑ์", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(member.supplyCost),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (breakEven.isAboveBreakEven) CoopSuccess.copy(alpha = 0.1f) else CoopDanger.copy(alpha = 0.1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("กำไรสุทธิคาดการณ์", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(breakEven.netProfit),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (breakEven.isAboveBreakEven) CoopSuccess else CoopDanger
                        )
                    }
                }
            }
        }
    }
}

/**
 * PEER COMPARISON GROUP VIEW (ALL MEMBERS COMPARATIVE RANKING MATRIX)
 */
@Composable
fun PeerComparisonGroupView(
    members: List<MemberEntity>,
    activeFarmTypeFilter: String,
    selectedMemberCode: String,
    onSelectMember: (String) -> Unit
) {
    val eggMembers = members.filter { it.farmType == "EGG" }.sortedByDescending { it.cumulativeYield }
    val swineMembers = members.filter { it.farmType == "SWINE" }.sortedByDescending { it.cumulativeYield }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("peer_comparison_group_view"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section: Egg Farming Cluster
        if (activeFarmTypeFilter == "ALL" || activeFarmTypeFilter == "EGG") {
            PeerClusterCard(
                title = "🐔 กลุ่มผู้เลี้ยงไก่ไข่ (Egg Layers Cluster)",
                unit = "แผง (Trays)",
                members = eggMembers,
                selectedMemberCode = selectedMemberCode,
                onSelectMember = onSelectMember
            )
        }

        // Section: Swine Farming Cluster
        if (activeFarmTypeFilter == "ALL" || activeFarmTypeFilter == "SWINE") {
            PeerClusterCard(
                title = "🐷 กลุ่มผู้เลี้ยงสุกรขุน (Fattened Swine Cluster)",
                unit = "กิโลกรัม (kg)",
                members = swineMembers,
                selectedMemberCode = selectedMemberCode,
                onSelectMember = onSelectMember
            )
        }
    }
}

/**
 * Peer Cluster Ranking Card Component
 */
@Composable
fun PeerClusterCard(
    title: String,
    unit: String,
    members: List<MemberEntity>,
    selectedMemberCode: String,
    onSelectMember: (String) -> Unit
) {
    val avgYield = if (members.isNotEmpty()) members.map { it.cumulativeYield }.average() else 0.0
    val maxYield = (members.maxOfOrNull { it.cumulativeYield } ?: 1.0) * 1.15

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopGreenDark
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CoopGreenLight
                ) {
                    Text(
                        text = "เฉลี่ยกลุ่ม: %,.1f %s".format(avgYield, unit),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            )

            // Ranked Member Rows
            members.forEachIndexed { rank, member ->
                val isSelected = selectedMemberCode == member.memberCode
                val ratio = (member.cumulativeYield / maxYield).toFloat().coerceIn(0.05f, 1f)
                val isAboveAvg = member.cumulativeYield >= avgYield
                val mortalityRate = if (member.totalAnimals > 0) (member.mortalityCount.toDouble() / member.totalAnimals) * 100 else 0.0

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) CoopGreenLight.copy(alpha = 0.4f) else Color.Transparent,
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, CoopGreenDark) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectMember(member.memberCode) }
                        .padding(vertical = 4.dp)
                        .testTag("peer_row_${member.memberCode}")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (rank == 0) CoopGold else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${rank + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (rank == 0) Color.White else Color.DarkGray
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${member.memberCode} - ${member.fullName}",
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) CoopGreenDark else Color.Black
                                    )
                                    Text(
                                        text = "สัตว์เลี้ยง: ${member.totalAnimals} ตัว | ตาย: %.1f%% (%d ตัว)".format(mortalityRate, member.mortalityCount),
                                        fontSize = 10.5.sp,
                                        color = if (mortalityRate > 5.0) CoopDanger else Color.Gray
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "%,.1f %s".format(member.cumulativeYield, unit),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAboveAvg) CoopGreenDark else CoopDanger
                                )
                                Text(
                                    text = if (isAboveAvg) "+%.1f%% จากเฉลี่ย".format((member.cumulativeYield - avgYield) / avgYield * 100)
                                    else "%.1f%% จากเฉลี่ย".format((member.cumulativeYield - avgYield) / avgYield * 100),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAboveAvg) CoopSuccess else CoopDanger
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Visual Mini Progress Bar
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (rank == 0) CoopGold else if (isAboveAvg) CoopGreenDark else CoopDanger,
                            trackColor = Color.LightGray.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * RECHARTS MONTHLY PAYMENT & DEBT REDUCTION BAR CHART
 */
@Composable
fun RechartsMonthlyBarChartCard(
    memberName: String,
    monthlyTrends: List<MonthlyTrendItem>
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }
    var selectedMonthIndex by remember { mutableStateOf<Int?>(monthlyTrends.lastIndex) }

    val activeItem = remember(selectedMonthIndex, monthlyTrends) {
        selectedMonthIndex?.let { idx -> monthlyTrends.getOrNull(idx) } ?: monthlyTrends.lastOrNull()
    }

    val maxVal = remember(monthlyTrends) {
        monthlyTrends.maxOfOrNull { maxOf(it.grossIncome, it.debtDeducted, it.memberNetIncome) }?.times(1.2) ?: 6000.0
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recharts_bar_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Chart Title & Recharts Badge Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Chart",
                        tint = CoopGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "แนวโน้มการชำระหนี้รายเดือน ($memberName)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "Monthly Gross Sales vs. Debt Deduction Trends",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E293B)
                ) {
                    Text(
                        text = "Recharts Engine",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            )

            // Recharts Legend Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendBadge(color = CoopGreenDark, label = "ยอดขายรวม (Gross)")
                Spacer(modifier = Modifier.width(12.dp))
                ChartLegendBadge(color = CoopDanger, label = "หักชำระหนี้ (Debt)")
                Spacer(modifier = Modifier.width(12.dp))
                ChartLegendBadge(color = CoopSuccess, label = "สุทธิสมาชิก (Net)")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // RECHARTS CANVAS / BAR CHART DRAWING
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    monthlyTrends.forEachIndexed { index, item ->
                        val isSelected = selectedMonthIndex == index

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { selectedMonthIndex = index }
                                .padding(horizontal = 2.dp)
                        ) {
                            // Column Container for the 3 Bars
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                CoopGreenLight.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    // 1. Gross Income Bar (Green)
                                    val grossHeightRatio = (item.grossIncome / maxVal).toFloat().coerceIn(0.05f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .fillMaxHeight(grossHeightRatio)
                                            .background(
                                                if (isSelected) CoopGreenDark else CoopGreenDark.copy(alpha = 0.7f),
                                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                            )
                                    )

                                    // 2. Debt Deducted Bar (Danger/Red)
                                    val debtHeightRatio = (item.debtDeducted / maxVal).toFloat().coerceIn(0.05f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .fillMaxHeight(debtHeightRatio)
                                            .background(
                                                if (isSelected) CoopDanger else CoopDanger.copy(alpha = 0.7f),
                                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                            )
                                    )

                                    // 3. Member Net Income Bar (Success/Light Green)
                                    val netHeightRatio = (item.memberNetIncome / maxVal).toFloat().coerceIn(0.05f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .fillMaxHeight(netHeightRatio)
                                            .background(
                                                if (isSelected) CoopSuccess else CoopSuccess.copy(alpha = 0.7f),
                                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.monthLabel,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) CoopGreenDark else Color.DarkGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // RECHARTS TOOLTIP DETAILED METRICS CARD
            if (activeItem != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recharts_tooltip_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📊 ข้อมูลจำลองประจำเดือน: ${activeItem.monthLabel}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoopGreenDark
                            )
                            Text(
                                text = "ทำรายการ ${activeItem.transactionCount} รอบ",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("ยอดขายผลผลิต (Gross):", fontSize = 11.sp, color = Color.DarkGray)
                                Text(
                                    text = currencyFormat.format(activeItem.grossIncome),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopGreenDark
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("หักชำระหนี้ (Debt):", fontSize = 11.sp, color = Color.DarkGray)
                                Text(
                                    text = "-${currencyFormat.format(activeItem.debtDeducted)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopDanger
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("สุทธิตกถึงสมาชิก (Net):", fontSize = 11.sp, color = Color.DarkGray)
                                Text(
                                    text = currencyFormat.format(activeItem.memberNetIncome),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoopSuccess
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChartLegendBadge(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = Color.DarkGray)
    }
}

/**
 * Total Debt Reduction Progress Card Component
 */
@Composable
fun TotalDebtReductionProgressCard(
    memberName: String?,
    totalPrincipal: Double,
    totalPaidSoFar: Double,
    remainingDebt: Double,
    debtPaidPercentage: Double
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("th", "TH")) }
    val animatedProgress by animateFloatAsState(
        targetValue = (debtPaidPercentage / 100).toFloat(),
        animationSpec = tween(1000),
        label = "DebtProgress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("total_debt_reduction_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp)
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
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingDown,
                            contentDescription = "Debt Reduction Progress",
                            tint = CoopGreenDark,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ความคืบหน้าการลดหนี้รวม (Debt Reduction Progress)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                        Text(
                            text = "สมาชิก: ${memberName ?: "ทั้งหมด"}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoopSuccess.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "ชำระแล้ว %.1f%%".format(debtPaidPercentage),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopSuccess,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Debt Progress Bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ยอดหนี้ที่ชำระสะสมแล้ว:", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = currencyFormat.format(totalPaidSoFar),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopSuccess
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = CoopSuccess,
                    trackColor = Color.LightGray.copy(alpha = 0.3f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ยอดเงินกู้ตั้งต้น: ${currencyFormat.format(totalPrincipal)}", fontSize = 11.sp, color = Color.Gray)
                    Text("คงเหลือ: ${currencyFormat.format(remainingDebt)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CoopDanger)
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            )

            // Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("หนี้สะสมตั้งต้น", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(totalPrincipal),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = CoopSuccess.copy(alpha = 0.1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("หักชำระสะสม", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(totalPaidSoFar),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopSuccess
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = CoopDanger.copy(alpha = 0.1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("ภาระหนี้คงเหลือ", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = currencyFormat.format(remainingDebt),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopDanger
                        )
                    }
                }
            }
        }
    }
}
