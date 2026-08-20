package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PinChangeResult
import com.example.data.local.entity.MemberEntity
import com.example.domain.engine.CoopCalculationEngine
import com.example.domain.model.DeductionResult
import com.example.ui.components.ChangePinDialog
import com.example.ui.components.ContractCascadeCard
import com.example.ui.components.DeductionBreakdownCard
import com.example.ui.components.PinPadView
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    members: List<MemberEntity>,
    selectedMemberCode: String,
    onSelectMember: (String) -> Unit,
    saleIdInput: String,
    onSaleIdChange: (String) -> Unit,
    onGenerateSaleId: () -> Unit,
    grossIncomeInput: String,
    onGrossIncomeChange: (String) -> Unit,
    liveCalculationPreview: CoopCalculationEngine.CalculationSummary?,
    lastDeductionResult: DeductionResult?,
    onSubmitPayment: () -> Unit,
    isPaymentUnlocked: Boolean,
    pinErrorMessage: String?,
    onUnlockWithPin: (String) -> Unit,
    onLockPayment: () -> Unit,
    onResetPinToDefault: () -> Unit,
    isChangePinDialogOpen: Boolean,
    onOpenChangePinDialog: (Boolean) -> Unit,
    onChangePin: (oldPin: String, newPin: String) -> PinChangeResult,
    onNavigateToSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expandedDropdown by remember { mutableStateOf(false) }
    val selectedMember = members.find { it.memberCode == selectedMemberCode }

    if (isChangePinDialogOpen) {
        ChangePinDialog(
            onDismiss = { onOpenChangePinDialog(false) },
            onChangePin = onChangePin
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (!isPaymentUnlocked) {
            // Locked State - Require PIN Authentication
            PinPadView(
                onPinEntered = onUnlockWithPin,
                errorMessage = pinErrorMessage,
                onResetPinToDefault = onResetPinToDefault,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // Unlocked State - Security Action Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CoopSuccess.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "PIN Verified",
                            tint = CoopSuccess,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ปลดล็อกความปลอดภัยแล้ว (PIN Verified)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoopGreenDark
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onOpenChangePinDialog(true) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("change_pin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockReset,
                                contentDescription = "Change PIN",
                                modifier = Modifier.size(14.dp),
                                tint = CoopGreenDark
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("เปลี่ยน PIN", fontSize = 11.sp, color = CoopGreenDark, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = onLockPayment,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = Color.DarkGray
                            ),
                            modifier = Modifier.testTag("lock_payment_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ล็อก", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Card Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "Payment Entry",
                            tint = CoopGreenDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "บันทึกรับชำระเงินรายได้โครงการ",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Select Member Dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "เลือกสมาชิกสหกรณ์:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (onNavigateToSearch != null) {
                            Surface(
                                onClick = onNavigateToSearch,
                                shape = RoundedCornerShape(8.dp),
                                color = CoopGreenLight,
                                modifier = Modifier.testTag("jump_to_member_search_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = CoopGreenDark,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "ค้นหาแบบละเอียด",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CoopGreenDark
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = !expandedDropdown },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedMember?.let { "${it.memberCode} - ${it.fullName}" } ?: "เลือกสมาชิก...",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Person, contentDescription = "Member", tint = CoopGreenDark)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CoopGreenDark,
                                unfocusedBorderColor = Color.LightGray
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("member_dropdown")
                        )

                        ExposedDropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("${m.memberCode} - ${m.fullName}", fontWeight = FontWeight.Bold)
                                            Text("ประเภท: ${m.farmType} | โทร: ${m.phone}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    },
                                    onClick = {
                                        onSelectMember(m.memberCode)
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sale ID Input (Idempotency Guard)
                    Text(
                        text = "รหัสรายการขาย (saleId - ตรวจสอบ Idempotency Guard):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = saleIdInput,
                        onValueChange = onSaleIdChange,
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Receipt, contentDescription = "Sale ID", tint = CoopGreenDark)
                        },
                        trailingIcon = {
                            IconButton(onClick = onGenerateSaleId) {
                                Icon(imageVector = Icons.Default.Autorenew, contentDescription = "New Sale ID", tint = CoopGreenDark)
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoopGreenDark,
                            unfocusedBorderColor = Color.LightGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sale_id_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Gross Income Input
                    Text(
                        text = "จำนวนเงินรายได้รวม (บาท):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = grossIncomeInput,
                        onValueChange = onGrossIncomeChange,
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Calculate, contentDescription = "Gross Income", tint = CoopGreenDark)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoopGreenDark,
                            unfocusedBorderColor = Color.LightGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gross_income_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Submit Button
                    Button(
                        onClick = onSubmitPayment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_payment_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoopGreenDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Submit")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ประมวลผลหักชำระหนี้ (Process Repayment)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live Preview Breakdown Card
            DeductionBreakdownCard(
                calculationSummary = liveCalculationPreview,
                deductionResult = lastDeductionResult
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Contract Cascade Breakdown
            if (lastDeductionResult != null) {
                ContractCascadeCard(contractDetails = lastDeductionResult.contractDeductions)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Logic Rules Reference Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Rules",
                            tint = CoopGreenDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "เกณฑ์คำนวณของสหกรณ์ศุภนิมิต (v1.0.0)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("1. Gap-free Tiers: รายได้ $\\ge$ 4,000 หัก 30% | 3,000-3,999 หัก 15% | 1-2,999 หัก 10% | 0 บาท หัก 0%", fontSize = 11.sp, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("2. Floor Guarantee: หลังหักหนี้ ต้องเหลือเงินรับเข้ากระเป๋าสมาชิกไม่ต่ำกว่า 543 บาท (ราคาอาหารสัตว์ 1 กระสอบ)", fontSize = 11.sp, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("3. FIFO Cascade: หักสัญญาเก่าสุดก่อน ลำดับ: ดอกเบี้ยค้าง $\\rightarrow$ ค่าปรับ $\\rightarrow$ ดอกเบี้ยปัจจุบัน $\\rightarrow$ เงินต้น", fontSize = 11.sp, color = Color.DarkGray)
                }
            }
        }
    }
}
