package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.domain.model.ContractDeductionDetail
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess

@Composable
fun ContractCascadeCard(
    contractDetails: List<ContractDeductionDetail>,
    modifier: Modifier = Modifier
) {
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "FIFO Cascade",
                    tint = CoopGreenDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "รายละเอียดการตัดยอดหนี้แบบ FIFO Cascade",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "เรียงลำดับตัดสัญญาเก่าสุดก่อน (Active Only) และตัดตามลำดับ: ดอกเบี้ยค้าง $\\rightarrow$ ค่าปรับ $\\rightarrow$ ดอกเบี้ยปัจจุบัน $\\rightarrow$ เงินต้น",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            if (contractDetails.isEmpty()) {
                Text(
                    text = "ไม่มีสัญญาหนี้คงค้าง (Active) สำหรับการตัดยอดในครั้งนี้",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                contractDetails.forEachIndexed { index, item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${index + 1}. สัญญา ${item.contractNo}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (item.isFullyClosed) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = CoopGreenLight
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Closed",
                                                    tint = CoopSuccess,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("ปิดสัญญาแล้ว", fontSize = 10.sp, color = CoopSuccess, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Deduction steps
                            PriorityDeductionRow("1. ดอกเบี้ยค้างสะสม", item.initialOverdueInterest, item.paidOverdueInterest, item.remainingOverdueInterest)
                            PriorityDeductionRow("2. ค่าปรับ", item.initialPenaltyFee, item.paidPenaltyFee, item.remainingPenaltyFee)
                            PriorityDeductionRow("3. ดอกเบี้ยปัจจุบัน", item.initialCurrentInterest, item.paidCurrentInterest, item.remainingCurrentInterest)
                            PriorityDeductionRow("4. เงินต้น", item.initialPrincipal, item.paidPrincipal, item.remainingPrincipal)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityDeductionRow(
    label: String,
    initial: Double,
    paid: Double,
    remaining: Double
) {
    if (initial > 0 || paid > 0) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 12.sp, color = Color.DarkGray)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ชำระ %,.2f".format(paid),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (paid > 0) CoopGreenDark else Color.Gray
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "(คงเหลือ %,.2f)".format(remaining),
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
