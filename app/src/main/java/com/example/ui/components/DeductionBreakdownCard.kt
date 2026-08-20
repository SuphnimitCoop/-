package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.engine.CoopCalculationEngine
import com.example.domain.model.DeductionResult
import com.example.domain.model.TierType
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess

@Composable
fun DeductionBreakdownCard(
    calculationSummary: CoopCalculationEngine.CalculationSummary?,
    deductionResult: DeductionResult? = null,
    modifier: Modifier = Modifier
) {
    val grossIncome = deductionResult?.grossIncome ?: calculationSummary?.grossIncome ?: 0.0
    val tier = deductionResult?.tier ?: calculationSummary?.tier ?: TierType.TIER_4
    val rawDeduction = deductionResult?.rawDeduction ?: calculationSummary?.rawDeduction ?: 0.0
    val floorApplied = deductionResult?.floorGuaranteeApplied ?: calculationSummary?.floorGuaranteeApplied ?: false
    val finalDeduction = deductionResult?.finalDeduction ?: calculationSummary?.finalDeduction ?: 0.0
    val memberNetIncome = deductionResult?.memberNetIncome ?: calculationSummary?.memberNetIncome ?: 0.0
    val excessAmount = deductionResult?.excessAmount ?: 0.0

    val tierBadgeColor = when (tier) {
        TierType.TIER_1 -> CoopGreenDark
        TierType.TIER_2 -> Color(0xFF1565C0)
        TierType.TIER_3 -> Color(0xFFEF6C00)
        TierType.TIER_4 -> Color.Gray
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "สรุปการคำนวณหักชำระหนี้ (Gap-free Tiers)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = tierBadgeColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = tier.tierName,
                        color = tierBadgeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Gross Income Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("รายได้รวมก่อนหัก (Gross Income):", fontSize = 13.sp, color = Color.Gray)
                Text(
                    text = "%,.2f บาท".format(grossIncome),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Raw Tier Calculation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "หักตาม Tier (%.0f%%):".format(tier.ratePercent * 100),
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Text(
                    text = "%,.2f บาท".format(rawDeduction),
                    fontSize = 14.sp,
                    color = CoopDanger,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Floor Guarantee Banner if applied
            AnimatedVisibility(visible = floorApplied) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CoopGold.copy(alpha = 0.15f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Floor Guarantee",
                            tint = CoopGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "เปิดใช้กฎ Floor Guarantee (Safety Net 543 บาท)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "ปรับลดการหักหนี้ลง เพื่อให้สมาชิกคงเหลือเงินไม่น้อยกว่า 543 บาท (ราคาอาหารสัตว์ 1 กระสอบ)",
                                fontSize = 11.sp,
                                color = Color(0xFF5D4037)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            )

            // Final Adjusted Deduction
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ยอดหักชำระหนี้สุทธิ (Final Deduction):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "%,.2f บาท".format(finalDeduction),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopDanger
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Member Net Income Remaining
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "เงินคงเหลือรับเข้ากระเป๋าสมาชิก:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "%,.2f บาท".format(memberNetIncome),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoopSuccess
                )
            }

            if (excessAmount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CoopGreenLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Savings,
                            contentDescription = "Excess Savings",
                            tint = CoopGreenDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "มีเงินส่วนเกินหลังตัดหนี้ครบทุกสัญญา ออมเพิ่ม: %,.2f บาท".format(excessAmount),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                    }
                }
            }
        }
    }
}
