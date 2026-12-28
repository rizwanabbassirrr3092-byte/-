package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.AppConfigEntity
import com.example.data.local.CommitteeSlotEntity
import com.example.data.local.MemberEntity
import com.example.data.local.PaymentEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.RefundStatus
import com.example.data.local.SlotStatus
import com.example.data.local.WithdrawalEntity
import java.io.File
import java.io.FileOutputStream

object ReportExporter {

    private fun getReportsDir(context: Context): File {
        val dir = File(context.cacheDir, "reports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun exportAndShareCsv(
        context: Context,
        title: String,
        headers: List<String>,
        rows: List<List<String>>
    ): Boolean {
        return try {
            val file = File(getReportsDir(context), "committee_report_${System.currentTimeMillis()}.csv")
            val sb = StringBuilder()
            // UTF-8 BOM ensures Excel renders Urdu text properly
            sb.append('\uFEFF')
            sb.append("\"$title\"\n")
            sb.append("\"تاریخ: ${PakistanTimeUtils.currentDateUrdu()}\"\n\n")
            sb.append(headers.joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" }).append("\n")
            rows.forEach { row ->
                sb.append(row.joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" }).append("\n")
            }
            FileOutputStream(file).use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
            }
            shareFile(context, file, "text/csv", "ایکسل / CSV رپورٹ شیئر کریں")
            true
        } catch (_: Exception) {
            false
        }
    }

    fun exportAndSharePdf(
        context: Context,
        reportTitle: String,
        lines: List<String>
    ): Boolean {
        return try {
            val doc = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 36f
            val contentWidth = (pageWidth - margin * 2).toInt()

            val arabicTypeface = ResourcesCompat.getFont(context, R.font.noto_sans_arabic)
                ?: Typeface.DEFAULT

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(6, 33, 31)
                textSize = 18f
                typeface = Typeface.create(arabicTypeface, Typeface.BOLD)
            }
            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(125, 98, 42)
                textSize = 11f
                typeface = arabicTypeface
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(24, 36, 34)
                textSize = 11f
                typeface = arabicTypeface
            }
            val dividerPaint = Paint().apply {
                color = Color.rgb(217, 175, 86)
                strokeWidth = 2f
            }

            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas
            var y = margin

            // Header Banner
            val headerRectPaint = Paint().apply { color = Color.rgb(6, 33, 31) }
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 92f, headerRectPaint)
            canvas.drawLine(0f, 92f, pageWidth.toFloat(), 92f, dividerPaint)

            titlePaint.color = Color.rgb(242, 210, 135)
            val appTitleLayout = StaticLayout.Builder.obtain(
                "(لاکھوں کی کمیٹی) — $reportTitle",
                0,
                "(لاکھوں کی کمیٹی) — $reportTitle".length,
                titlePaint,
                contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_OPPOSITE).build()
            canvas.save()
            canvas.translate(margin, 20f)
            appTitleLayout.draw(canvas)
            canvas.restore()

            metaPaint.color = Color.rgb(225, 232, 229)
            val dateText = "تاریخِ اجراء: ${PakistanTimeUtils.currentDateUrdu()}  |  پاکستان وقت (PKT)"
            val dateLayout = StaticLayout.Builder.obtain(
                dateText,
                0,
                dateText.length,
                metaPaint,
                contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_OPPOSITE).build()
            canvas.save()
            canvas.translate(margin, 58f)
            dateLayout.draw(canvas)
            canvas.restore()

            y = 114f
            titlePaint.color = Color.rgb(6, 33, 31)

            for (line in lines) {
                val isSection = line.startsWith("===")
                val text = line.removePrefix("===").trim()
                val paint = if (isSection) titlePaint.apply { textSize = 13f } else bodyPaint
                val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                    .build()

                if (y + layout.height + 16f > pageHeight - margin) {
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    y = margin
                }

                if (isSection) {
                    canvas.drawLine(margin, y + 2f, pageWidth - margin, y + 2f, dividerPaint)
                    y += 10f
                }

                canvas.save()
                canvas.translate(margin, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + 8f
            }

            doc.finishPage(page)
            val file = File(getReportsDir(context), "committee_report_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { out -> doc.writeTo(out) }
            doc.close()

            shareFile(context, file, "application/pdf", "PDF رپورٹ شیئر کریں")
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "(لاکھوں کی کمیٹی) رپورٹ")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun buildMonthlyReportLines(
        config: AppConfigEntity,
        month: Int,
        year: Int,
        slots: List<CommitteeSlotEntity>,
        payments: List<PaymentEntity>
    ): Pair<List<String>, Pair<List<String>, List<List<String>>>> {
        val monthPayments = payments.filter { it.month == month && it.year == year }
        val paidSum = monthPayments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amount }
        val expectedPool = slots.size * config.monthlyAmount
        val lines = mutableListOf(
            "=== ماہانہ رپورٹ: ${PakistanTimeUtils.monthNameUrdu(month)} ${year}ء",
            "کل کمیٹیاں: ${slots.size}  |  فی ممبر قسط: ${PakistanTimeUtils.formatPkrUrdu(config.monthlyAmount)}",
            "ماہانہ کل ہدف: ${PakistanTimeUtils.formatPkrUrdu(expectedPool)}",
            "وصول شدہ رقم: ${PakistanTimeUtils.formatPkrUrdu(paidSum)}",
            "باقی رقم: ${PakistanTimeUtils.formatPkrUrdu((expectedPool - paidSum).coerceAtLeast(0L))}",
            "=== ممبرز ادائیگی کی تفصیل"
        )
        val csvRows = mutableListOf<List<String>>()
        slots.forEach { slot ->
            val p = monthPayments.find { it.slotNumber == slot.slotNumber }
            val statusStr = if (p != null) PaymentStatus.toUrdu(p.status) else "باقی"
            val receipt = p?.receiptNumber?.ifBlank { "—" } ?: "—"
            val pDate = p?.paymentDate?.ifBlank { "—" } ?: "—"
            lines.add(
                "نمبر ${slot.slotNumber}: ${slot.memberName.ifBlank { "خالی" }} — $statusStr — رقم: ${PakistanTimeUtils.formatPkrUrdu(p?.amount ?: config.monthlyAmount)} — رسید: $receipt"
            )
            csvRows.add(
                listOf(
                    slot.slotNumber.toString(),
                    slot.memberName.ifBlank { "خالی" },
                    statusStr,
                    (p?.amount ?: config.monthlyAmount).toString(),
                    pDate,
                    receipt,
                    p?.notes ?: ""
                )
            )
        }
        val headers = listOf("نمبر", "نام", "اسٹیٹس", "رقم", "تاریخ", "رسید نمبر", "نوٹس")
        return lines to (headers to csvRows)
    }

    fun buildMemberReportLines(
        members: List<MemberEntity>,
        payments: List<PaymentEntity>
    ): Pair<List<String>, Pair<List<String>, List<List<String>>>> {
        val lines = mutableListOf("=== ممبر وار خلاصہ رپورٹ")
        val csvRows = mutableListOf<List<String>>()
        members.forEach { m ->
            val mPaid = payments.filter { it.memberId == m.id && it.status == PaymentStatus.PAID }.sumOf { it.amount }
            val mPending = payments.filter { it.memberId == m.id && it.status != PaymentStatus.PAID }.sumOf { it.amount }
            lines.add(
                "${m.name} (${m.slotCount} کمیٹی) — فون: ${m.phone.ifBlank { "—" }} — ادا شدہ: ${PakistanTimeUtils.formatPkrUrdu(mPaid)} — باقی: ${PakistanTimeUtils.formatPkrUrdu(mPending)}"
            )
            csvRows.add(
                listOf(m.name, m.phone, m.business, m.slotCount.toString(), mPaid.toString(), mPending.toString(), if (m.isActive) "فعال" else "منقطع")
            )
        }
        return lines to (listOf("نام", "فون", "کاروبار", "کمیٹیاں", "ادا شدہ", "باقی", "حیثیت") to csvRows)
    }

    fun buildWithdrawnReportLines(
        withdrawals: List<WithdrawalEntity>
    ): Pair<List<String>, Pair<List<String>, List<List<String>>>> {
        val lines = mutableListOf(
            "=== کمیٹی توڑنے والے ممبرز کی رپورٹ",
            "اہم اصول: کمیٹی توڑنے والے ممبرز کے پیسے کمیٹی کے اختتام پر واپس ملیں گے۔"
        )
        val csvRows = mutableListOf<List<String>>()
        if (withdrawals.isEmpty()) {
            lines.add("کوئی کمیٹی توڑنے والا ممبر درج نہیں۔")
        }
        withdrawals.forEach { w ->
            lines.add(
                "نمبر ${w.slotNumber}: ${w.memberName} — محفوظ رقم: ${PakistanTimeUtils.formatPkrUrdu(w.totalDeposited)} — انخلا: ${w.withdrawalDate} — حالت: ${RefundStatus.toUrdu(w.refundStatus)}"
            )
            csvRows.add(
                listOf(w.slotNumber.toString(), w.memberName, w.totalDeposited.toString(), w.withdrawalDate, RefundStatus.toUrdu(w.refundStatus), w.refundDate, w.reason)
            )
        }
        return lines to (listOf("نمبر", "نام", "محفوظ رقم", "تاریخ انخلا", "واپسی حالت", "تاریخ واپسی", "وجہ") to csvRows)
    }

    fun buildYearlyScheduleLines(
        config: AppConfigEntity,
        slots: List<CommitteeSlotEntity>,
        payments: List<PaymentEntity>
    ): Pair<List<String>, Pair<List<String>, List<List<String>>>> {
        val totalCollected = payments.filter { it.status == PaymentStatus.PAID }.sumOf { it.amount }
        val lines = mutableListOf(
            "=== مکمل کمیٹی شیڈول / سالانہ رپورٹ",
            "کل کمیٹیاں / دورانیہ: ${slots.size} مہینے",
            "اب تک کل جمع شدہ رقم: ${PakistanTimeUtils.formatPkrUrdu(totalCollected)}"
        )
        val csvRows = mutableListOf<List<String>>()
        slots.forEach { s ->
            val mName = PakistanTimeUtils.monthNameUrdu(s.scheduledMonth)
            lines.add(
                "نمبر ${s.slotNumber} | $mName ${s.scheduledYear}ء | ${s.memberName.ifBlank { "خالی" }} | ادائیگی: ${s.payoutDate.ifBlank { "—" }} | مقام: ${s.location.ifBlank { "بعد میں اطلاع" }} | ${SlotStatus.toUrdu(s.status)}"
            )
            csvRows.add(
                listOf(s.slotNumber.toString(), "$mName ${s.scheduledYear}", s.memberName, s.payoutDate, s.location, SlotStatus.toUrdu(s.status))
            )
        }
        return lines to (listOf("نمبر", "مہینہ", "وصول کنندہ", "ادائیگی کی تاریخ", "مقام", "حالت") to csvRows)
    }
}
