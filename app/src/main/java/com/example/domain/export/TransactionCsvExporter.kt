package com.example.domain.export

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.TransactionLogEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TransactionCsvExporter {

    private val numberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
        isGroupingUsed = false
    }

    /**
     * Generates a standard RFC-4180 CSV string with UTF-8 BOM for maximum compatibility
     * with Microsoft Excel, Google Sheets, Apple Numbers, and external data analysis tools.
     */
    fun generateMemberTransactionCsv(
        logs: List<TransactionLogEntity>,
        member: MemberEntity? = null,
        includeSummaryHeader: Boolean = true
    ): String {
        val sb = StringBuilder()

        // Prepend UTF-8 Byte Order Mark (BOM) so Excel properly detects Thai script
        sb.append("\uFEFF")

        if (includeSummaryHeader) {
            sb.append("# =========================================================================\n")
            sb.append("# สหกรณ์ผู้เลี้ยงไก่ไข่ - รายงานประวัติธุรกรรมสมาชิก (Member Transaction Export)\n")
            sb.append("# Supphanimit Cooperative | ระบบส่งออกประวัติการหักชำระหนี้สำหรับสำรองข้อมูลและวิเคราะห์ภายนอก\n")
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale("th", "TH"))
            sb.append("# วันที่ส่งออกข้อมูล: ${dateFormat.format(Date())}\n")
            if (member != null) {
                sb.append("# รหัสสมาชิก: ${member.memberCode} | ชื่อ-สกุล: ${member.fullName}\n")
                sb.append("# โทรศัพท์: ${member.phone} | ประเภทเกษตรกรรม: ${member.farmType}\n")
                sb.append("# เงินสัจจะสะสมคงเหลือ: ${numberFormat.format(member.excessSavings)} บาท\n")
            } else {
                sb.append("# ขอบเขตข้อมูล: สมาชิกทั้งหมด (All Members)\n")
            }
            sb.append("# จำนวนรายการธุรกรรมทั้งหมด: ${logs.size} รายการ\n")

            val totalGross = logs.sumOf { it.grossIncome }
            val totalDeducted = logs.sumOf { it.finalDeduction }
            val totalNetPayout = logs.sumOf { it.memberNetIncome }
            val totalSavings = logs.sumOf { it.excessAmount }

            sb.append("# ยอดขายรวม: ${numberFormat.format(totalGross)} บาท | ยอดหักชำระหนี้รวม: ${numberFormat.format(totalDeducted)} บาท\n")
            sb.append("# ยอดสุทธิถึงสมาชิก: ${numberFormat.format(totalNetPayout)} บาท | เงินสัจจะสะสมเพิ่มรวม: ${numberFormat.format(totalSavings)} บาท\n")
            sb.append("# =========================================================================\n\n")
        }

        // CSV Column Headers
        val headers = listOf(
            "ลำดับ (No.)",
            "รหัสธุรกรรม (Transaction ID)",
            "รหัสใบเสร็จ/การขาย (Sale ID)",
            "วันที่ทำรายการ (Date)",
            "รหัสสมาชิก (Member Code)",
            "ชื่อ-สกุล สมาชิก (Member Name)",
            "ยอดรายได้รวม/ชำระ (Gross Amount THB)",
            "ระดับอัตราหักหนี้ (Tier Name)",
            "อัตราหักหนี้ % (Tier Rate)",
            "ยอดคำนวณหักหนี้ (Raw Deduction THB)",
            "ใช้เกณฑ์คุ้มครองรายได้ขั้นต่ำ (Floor Guarantee Applied)",
            "ยอดหักชำระหนี้สุทธิ (Final Debt Repayment THB)",
            "เงินสุทธิถึงสมาชิก (Member Net Payout THB)",
            "เงินสัจจะสะสมเพิ่ม (Excess Savings Added THB)",
            "สถานะรายการ (Status)",
            "หมายเหตุ/สรุปการจัดสรร (Audit Notes)"
        )

        sb.append(headers.joinToString(",") { escapeCsvCell(it) }).append("\n")

        // CSV Data Rows
        logs.forEachIndexed { index, log ->
            val tierPercentStr = "${(log.tierRatePercent * 100).toInt()}%"
            val floorStr = if (log.floorGuaranteeApplied) "ใช่ (คุ้มครอง 1,000 บาท)" else "ไม่ใช้"

            val rowValues = listOf(
                (index + 1).toString(),
                log.transactionId.toString(),
                log.saleId,
                log.formattedDate,
                log.memberCode,
                log.memberName,
                numberFormat.format(log.grossIncome),
                log.tierName,
                tierPercentStr,
                numberFormat.format(log.rawDeduction),
                floorStr,
                numberFormat.format(log.finalDeduction),
                numberFormat.format(log.memberNetIncome),
                numberFormat.format(log.excessAmount),
                log.status,
                log.jsonPayload
            )

            sb.append(rowValues.joinToString(",") { escapeCsvCell(it) }).append("\n")
        }

        return sb.toString()
    }

    /**
     * Exports the transaction history to a CSV file in the app's cache directory.
     * Returns the generated File or null if an error occurred.
     */
    fun exportMemberTransactionCsvFile(
        context: Context,
        member: MemberEntity?,
        logs: List<TransactionLogEntity>
    ): File? {
        return try {
            val csvContent = generateMemberTransactionCsv(logs, member)
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val memberIdentifier = member?.memberCode?.replace("[^a-zA-Z0-9_-]".toRegex(), "") ?: "ALL_MEMBERS"
            val fileName = "Coop_TxHistory_${memberIdentifier}_$timeStamp.csv"

            val csvFile = File(context.cacheDir, fileName)
            FileOutputStream(csvFile).use { fos ->
                OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                    writer.write(csvContent)
                    writer.flush()
                }
            }
            csvFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Shares the CSV file with other apps (Google Drive, Gmail, WhatsApp, Files, etc.)
     */
    fun shareCsvFile(context: Context, csvFile: File, title: String = "แชร์ไฟล์ประวัติธุรกรรมสมาชิก (CSV)") {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                csvFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "รายงานประวัติธุรกรรม - ${csvFile.name}")
                putExtra(Intent.EXTRA_TEXT, "ไฟล์สำรองประวัติธุรกรรมการหักชำระหนี้ สหกรณ์ผู้เลี้ยงไก่ไข่ (${csvFile.name})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, title)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "ไม่สามารถแชร์ไฟล์ CSV ได้: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens the CSV file in an external spreadsheet/viewer application.
     */
    fun openCsvFile(context: Context, csvFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                csvFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "text/csv")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "เปิดดูไฟล์ CSV")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "ไม่พบแอปพลิเคชันสำหรับเปิดไฟล์ CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Copies the raw CSV string into the system clipboard.
     */
    fun copyCsvToClipboard(context: Context, csvString: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Transaction_History_CSV", csvString)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "คัดลอกข้อมูล CSV ลงคลิปบอร์ดแล้ว", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun escapeCsvCell(cell: String): String {
        val containsSpecial = cell.contains(",") || cell.contains("\"") || cell.contains("\n") || cell.contains("\r")
        return if (containsSpecial) {
            "\"" + cell.replace("\"", "\"\"") + "\""
        } else {
            "\"$cell\""
        }
    }
}
