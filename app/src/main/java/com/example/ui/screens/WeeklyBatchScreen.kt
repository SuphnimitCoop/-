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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.StaffNotificationEntity
import com.example.ui.theme.CoopDanger
import com.example.ui.theme.CoopGold
import com.example.ui.theme.CoopGreenDark
import com.example.ui.theme.CoopGreenLight
import com.example.ui.theme.CoopSuccess

@Composable
fun WeeklyBatchScreen(
    notifications: List<StaffNotificationEntity>,
    unreadCount: Int,
    onRunWeeklyBatch: () -> Unit,
    onMarkNotificationAsRead: (Long) -> Unit,
    onMarkAllAsRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Section Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Alarm,
                    contentDescription = "Weekly Batch",
                    tint = CoopGreenDark,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ประมวลผลสัปดาห์ & แจ้งเตือนเจ้าหน้าที่",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (unreadCount > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoopDanger
                ) {
                    Text(
                        text = "$unreadCount ใหม่",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Weekly Trigger Action Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = "Weekly Schedule",
                        tint = CoopGreenDark
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ระบบ Weekly Trigger (ประมวลผลอัตโนมัติวันจันทร์ 06:00 น.)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoopGreenDark
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ระบบจะคำนวณภาระหนี้สิน ตรวจสอบจุดคุ้มทุน และสร้างรายการแจ้งเตือนสัญญารายสัปดาห์ให้อัตโนมัติ",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onRunWeeklyBatch,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoopGreenDark,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("run_weekly_batch_button")
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("สั่งประมวลผลรอบสัปดาห์ทันที (Manual Weekly Trigger)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Staff Notifications Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = CoopGreenDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "รายการแจ้งเตือนเจ้าหน้าที่บันทึกรายได้ (Staff Alerts)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (unreadCount > 0) {
                OutlinedButton(
                    onClick = onMarkAllAsRead,
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(imageVector = Icons.Default.DoneAll, contentDescription = "Mark All Read", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("อ่านทั้งหมด", fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (notifications.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = "ยังไม่มีรายการแจ้งเตือนในระบบ",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            notifications.forEach { item ->
                val cardBg = if (!item.isRead) CoopGold.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when (item.alertType) {
                                        "HIGH_RISK" -> CoopDanger.copy(alpha = 0.2f)
                                        "BELOW_BREAKEVEN" -> CoopGold.copy(alpha = 0.2f)
                                        "HIGH_PERFORMER" -> CoopGreenLight
                                        else -> MaterialTheme.colorScheme.primaryContainer
                                    }
                                ) {
                                    Icon(
                                        imageVector = when (item.alertType) {
                                            "HIGH_RISK" -> Icons.Default.Warning
                                            "BELOW_BREAKEVEN" -> Icons.Default.Warning
                                            "HIGH_PERFORMER" -> Icons.Default.CheckCircle
                                            else -> Icons.Default.Notifications
                                        },
                                        contentDescription = item.alertType,
                                        tint = when (item.alertType) {
                                            "HIGH_RISK" -> CoopDanger
                                            "BELOW_BREAKEVEN" -> CoopGold
                                            "HIGH_PERFORMER" -> CoopGreenDark
                                            else -> CoopGreenDark
                                        },
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.memberName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = item.formattedDate,
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.message,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (!item.isRead) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = { onMarkNotificationAsRead(item.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.MarkEmailRead, contentDescription = "Read", modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("รับทราบแล้ว", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
