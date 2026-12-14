package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.RequestType
import com.example.domain.model.SpecialLeaveSubtype
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object OfficialPdfReceiptGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in PostScript points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height

    suspend fun generateReceiptPdf(
        context: Context,
        request: LeaveRequestEntity,
        employee: EmployeeEntity?
    ): File = withContext(Dispatchers.IO) {
        val cairoTypeface = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
        val tajawalTypeface = ResourcesCompat.getFont(context, R.font.tajawal) ?: Typeface.DEFAULT

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        drawReceiptPage(context, canvas, request, employee, cairoTypeface, tajawalTypeface)

        document.finishPage(page)

        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val safeRef = request.referenceNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "Receipt_$safeRef.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        file
    }

    private fun drawReceiptPage(
        context: Context,
        canvas: Canvas,
        request: LeaveRequestEntity,
        employee: EmployeeEntity?,
        titleFont: Typeface,
        bodyFont: Typeface
    ) {
        val navy = Color.parseColor("#193F42")
        val teal = Color.parseColor("#26736E")
        val gold = Color.parseColor("#C8A65C")
        val green = Color.parseColor("#126B4A")
        val greenBg = Color.parseColor("#D9F3E7")
        val cardBg = Color.parseColor("#FFFFFF")
        val borderColor = Color.parseColor("#E2DDD1")
        val darkText = Color.parseColor("#132A1E")
        val mutedText = Color.parseColor("#476354")

        // Ivory Background
        canvas.drawColor(Color.parseColor("#F2F2EA"))

        // Outer decorative frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = navy
        }
        canvas.drawRoundRect(RectF(20f, 20f, PAGE_WIDTH - 20f, PAGE_HEIGHT - 20f), 14f, 14f, framePaint)

        // Header Navy Banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy }
        canvas.drawRoundRect(RectF(28f, 28f, PAGE_WIDTH - 28f, 142f), 10f, 10f, headerPaint)

        // Gold accent stripe under header
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        canvas.drawRect(28f, 136f, PAGE_WIDTH - 28f, 142f, goldPaint)

        // Emblem on right side (RTL start)
        val emblemBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.ic_syrian_eagle)
        if (emblemBitmap != null) {
            val emblemRect = Rect(PAGE_WIDTH - 122, 42, PAGE_WIDTH - 44, 120)
            canvas.drawBitmap(emblemBitmap, null, emblemRect, null)
        }

        // QR Code on left side (RTL end)
        val qrPayload = "HTSD|${request.referenceNumber}|${request.employeeName}|${request.type}|${request.startDateIso}|APPROVED"
        val qrBitmap = QrCodeGenerator.generateQrBitmap(qrPayload, 160)
        if (qrBitmap != null) {
            val qrBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(RectF(42f, 40f, 122f, 120f), 8f, 8f, qrBgPaint)
            canvas.drawBitmap(qrBitmap, null, Rect(46, 44, 118, 116), null)
        }

        // Header Arabic Texts (centered between QR & Emblem)
        drawRtlText(
            canvas = canvas,
            text = "الجمهورية العربية السورية",
            x = 132f,
            y = 44f,
            width = PAGE_WIDTH - 264,
            font = bodyFont,
            sizeSp = 12f,
            color = Color.parseColor("#EDE1C3"),
            alignment = Layout.Alignment.ALIGN_CENTER
        )
        drawRtlText(
            canvas = canvas,
            text = "مديرية الخدمات الفنية بحماة",
            x = 132f,
            y = 64f,
            width = PAGE_WIDTH - 264,
            font = titleFont,
            sizeSp = 19f,
            color = Color.WHITE,
            alignment = Layout.Alignment.ALIGN_CENTER
        )
        drawRtlText(
            canvas = canvas,
            text = "بوابة المهام والإجازات • وثيقة اعتماد إلكترونية رسمية",
            x = 132f,
            y = 95f,
            width = PAGE_WIDTH - 264,
            font = bodyFont,
            sizeSp = 12f,
            color = Color.parseColor("#EDE1C3"),
            alignment = Layout.Alignment.ALIGN_CENTER
        )

        // Status Pill & Reference Strip
        var currentY = 160f
        val statusRect = RectF(36f, currentY, PAGE_WIDTH - 36f, currentY + 56f)
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            color = borderColor
        }
        canvas.drawRoundRect(statusRect, 10f, 10f, cardFill)
        canvas.drawRoundRect(statusRect, 10f, 10f, cardStroke)

        // Green "معتمد أصولاً" badge on left
        val badgeRect = RectF(48f, currentY + 11f, 178f, currentY + 45f)
        val badgeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = greenBg }
        val badgeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = green
        }
        canvas.drawRoundRect(badgeRect, 18f, 18f, badgeFill)
        canvas.drawRoundRect(badgeRect, 18f, 18f, badgeStroke)
        drawRtlText(
            canvas = canvas,
            text = "✓  معتمد أصولاً",
            x = 48f,
            y = currentY + 18f,
            width = 130,
            font = titleFont,
            sizeSp = 13f,
            color = green,
            alignment = Layout.Alignment.ALIGN_CENTER
        )

        // Reference Number on right
        drawRtlText(
            canvas = canvas,
            text = "الرقم المرجعي للوثيقة:  ${request.referenceNumber}",
            x = 190f,
            y = currentY + 10f,
            width = PAGE_WIDTH - 238,
            font = titleFont,
            sizeSp = 14f,
            color = navy,
            alignment = Layout.Alignment.ALIGN_NORMAL
        )
        drawRtlText(
            canvas = canvas,
            text = "تاريخ إصدار الإيصال: ${HrRulesEngine.nowReadable()}  |  المعرّف: ${request.id}",
            x = 190f,
            y = currentY + 32f,
            width = PAGE_WIDTH - 238,
            font = bodyFont,
            sizeSp = 10.5f,
            color = mutedText,
            alignment = Layout.Alignment.ALIGN_NORMAL
        )

        // Employee Info Card
        currentY += 74f
        drawSectionTitle(canvas, "أولاً: بيانات الموظف والرصيد", currentY, titleFont, teal)
        currentY += 26f

        val empDuration = employee?.let { HrRulesEngine.calculateServiceDuration(it.hireDateIso) }
        val annualEntitlement = empDuration?.let { HrRulesEngine.annualLeaveEntitlement(it.years) } ?: 30
        val annualRemaining = ((annualEntitlement) - (employee?.annualDaysUsed ?: 0)).coerceAtLeast(0)
        val hourlyRemaining = (8.0 - (employee?.monthlyHoursUsed ?: 0.0)).coerceAtLeast(0.0)

        val empCardHeight = 114f
        val empCardRect = RectF(36f, currentY, PAGE_WIDTH - 36f, currentY + empCardHeight)
        canvas.drawRoundRect(empCardRect, 10f, 10f, cardFill)
        canvas.drawRoundRect(empCardRect, 10f, 10f, cardStroke)

        drawKeyValueRow(canvas, "الاسم الكامل:", request.employeeName, 310f, currentY + 14f, 240, titleFont, bodyFont, darkText, mutedText)
        drawKeyValueRow(canvas, "الرقم الوظيفي:", employee?.employeeCode ?: request.employeeId, 48f, currentY + 14f, 240, titleFont, bodyFont, darkText, mutedText)
        drawKeyValueRow(canvas, "القسم:", request.departmentName, 310f, currentY + 46f, 240, titleFont, bodyFont, darkText, mutedText)
        drawKeyValueRow(canvas, "المسمى الوظيفي:", request.employeeJobTitle, 48f, currentY + 46f, 240, titleFont, bodyFont, darkText, mutedText)
        drawKeyValueRow(canvas, "رصيد الإجازات المتبقي:", "$annualRemaining يوم سنوي", 310f, currentY + 78f, 240, titleFont, bodyFont, green, mutedText)
        drawKeyValueRow(canvas, "رصيد الساعيات الشهري:", "$hourlyRemaining ساعة متبقية", 48f, currentY + 78f, 240, titleFont, bodyFont, teal, mutedText)

        // Request Details Card
        currentY += empCardHeight + 20f
        drawSectionTitle(canvas, "ثانياً: تفاصيل الطلب المعتمد", currentY, titleFont, teal)
        currentY += 26f

        val reqType = runCatching { RequestType.valueOf(request.type) }.getOrNull()
        val subtypeText = request.specialSubtype?.let {
            runCatching { SpecialLeaveSubtype.valueOf(it).arabicTitle }.getOrNull()
        }
        val durationText = when (reqType) {
            RequestType.HOURLY_LEAVE -> "${request.hoursCount} ساعة (${request.startTime ?: "--"} - ${request.endTime ?: "--"})"
            else -> "${request.daysCount} يوم (${request.startDateIso} إلى ${request.endDateIso})"
        }

        val detailCardHeight = 165f
        val detailRect = RectF(36f, currentY, PAGE_WIDTH - 36f, currentY + detailCardHeight)
        canvas.drawRoundRect(detailRect, 10f, 10f, cardFill)
        canvas.drawRoundRect(detailRect, 10f, 10f, cardStroke)

        drawKeyValueRow(canvas, "نوع الطلب:", reqType?.arabicTitle ?: request.type, 310f, currentY + 14f, 240, titleFont, bodyFont, navy, mutedText)
        drawKeyValueRow(canvas, "المدة / التوقيت:", durationText, 48f, currentY + 14f, 240, titleFont, bodyFont, darkText, mutedText)

        var detailRowY = currentY + 48f
        if (!request.destination.isNullOrBlank()) {
            drawKeyValueRow(canvas, "الوجهة:", request.destination, 48f, detailRowY, PAGE_WIDTH - 96, titleFont, bodyFont, darkText, mutedText)
            detailRowY += 28f
        }
        if (!request.missionReason.isNullOrBlank()) {
            drawKeyValueRow(canvas, "سبب المهمة:", request.missionReason, 48f, detailRowY, PAGE_WIDTH - 96, titleFont, bodyFont, darkText, mutedText)
            detailRowY += 28f
        }
        if (!request.participantNamesCsv.isNullOrBlank()) {
            drawKeyValueRow(canvas, "المشاركون:", request.participantNamesCsv, 48f, detailRowY, PAGE_WIDTH - 96, titleFont, bodyFont, darkText, mutedText)
            detailRowY += 28f
        }
        if (!request.medicalReportNumber.isNullOrBlank()) {
            drawKeyValueRow(canvas, "التقرير الطبي:", "${request.medicalReportNumber} (${request.medicalAuthority ?: ""})", 48f, detailRowY, PAGE_WIDTH - 96, titleFont, bodyFont, darkText, mutedText)
            detailRowY += 28f
        }
        if (!subtypeText.isNullOrBlank()) {
            val extra = request.specialOtherNote?.takeIf { it.isNotBlank() }?.let { " - $it" } ?: ""
            drawKeyValueRow(canvas, "التصنيف الخاص:", "$subtypeText$extra", 48f, detailRowY, PAGE_WIDTH - 96, titleFont, bodyFont, darkText, mutedText)
            detailRowY += 28f
        }
        if (request.notes.isNotBlank()) {
            drawKeyValueRow(canvas, "ملاحظات:", request.notes, 48f, detailRowY, PAGE_WIDTH - 96, titleFont, bodyFont, darkText, mutedText)
        }

        // Electronic Signatures Section
        currentY += detailCardHeight + 24f
        drawSectionTitle(canvas, "ثالثاً: التواقيع والأختام الإلكترونية المعتمدة", currentY, titleFont, teal)
        currentY += 26f

        val sigWidth = (PAGE_WIDTH - 88f) / 2f
        val sigHeight = 148f

        // Right box: Department Head Signature
        val deptSigRect = RectF(PAGE_WIDTH - 36f - sigWidth, currentY, PAGE_WIDTH - 36f, currentY + sigHeight)
        canvas.drawRoundRect(deptSigRect, 12f, 12f, cardFill)
        canvas.drawRoundRect(deptSigRect, 12f, 12f, cardStroke)

        drawRtlText(
            canvas, "موافقة رئيس القسم",
            deptSigRect.left + 12f, currentY + 12f, (sigWidth - 24).toInt(),
            titleFont, 13f, teal, Layout.Alignment.ALIGN_CENTER
        )
        drawStampCircle(
            canvas,
            cx = deptSigRect.left + 58f,
            cy = currentY + 84f,
            color = teal,
            label = "موافق\nقسمياً",
            font = titleFont
        )
        drawRtlText(
            canvas, request.deptActionBy ?: "رئيس القسم المختص",
            deptSigRect.left + 96f, currentY + 52f, (sigWidth - 108).toInt(),
            titleFont, 12f, darkText, Layout.Alignment.ALIGN_NORMAL
        )
        drawRtlText(
            canvas, "التاريخ: ${request.deptActionAtIso ?: request.createdAtIso}",
            deptSigRect.left + 96f, currentY + 88f, (sigWidth - 108).toInt(),
            bodyFont, 10.5f, mutedText, Layout.Alignment.ALIGN_NORMAL
        )

        // Left box: General Manager Final Seal
        val mgrSigRect = RectF(36f, currentY, 36f + sigWidth, currentY + sigHeight)
        canvas.drawRoundRect(mgrSigRect, 12f, 12f, cardFill)
        canvas.drawRoundRect(mgrSigRect, 12f, 12f, cardStroke)

        drawRtlText(
            canvas, "اعتماد المدير العام",
            mgrSigRect.left + 12f, currentY + 12f, (sigWidth - 24).toInt(),
            titleFont, 13f, green, Layout.Alignment.ALIGN_CENTER
        )
        drawStampCircle(
            canvas,
            cx = mgrSigRect.left + 58f,
            cy = currentY + 84f,
            color = green,
            label = "معتمد\nأصولاً",
            font = titleFont
        )
        drawRtlText(
            canvas, request.managerActionBy ?: "المدير العام",
            mgrSigRect.left + 96f, currentY + 52f, (sigWidth - 108).toInt(),
            titleFont, 12f, darkText, Layout.Alignment.ALIGN_NORMAL
        )
        drawRtlText(
            canvas, "التاريخ: ${request.managerActionAtIso ?: HrRulesEngine.nowReadable()}",
            mgrSigRect.left + 96f, currentY + 88f, (sigWidth - 108).toInt(),
            bodyFont, 10.5f, mutedText, Layout.Alignment.ALIGN_NORMAL
        )

        // Footer verification line
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(6f, 6f), 0f)
        }
        canvas.drawLine(36f, PAGE_HEIGHT - 64f, PAGE_WIDTH - 36f, PAGE_HEIGHT - 64f, dashPaint)
        drawRtlText(
            canvas = canvas,
            text = "صدرت هذه الوثيقة إلكترونياً عن نظام الموارد البشرية في مديرية الخدمات الفنية بحماة • رمز التحقق: ${request.referenceNumber}",
            x = 36f,
            y = PAGE_HEIGHT - 50f,
            width = PAGE_WIDTH - 72,
            font = bodyFont,
            sizeSp = 10f,
            color = mutedText,
            alignment = Layout.Alignment.ALIGN_CENTER
        )
    }

    private fun drawSectionTitle(
        canvas: Canvas,
        title: String,
        y: Float,
        font: Typeface,
        color: Int
    ) {
        drawRtlText(
            canvas = canvas,
            text = title,
            x = 36f,
            y = y,
            width = PAGE_WIDTH - 72,
            font = font,
            sizeSp = 14f,
            color = color,
            alignment = Layout.Alignment.ALIGN_NORMAL
        )
    }

    private fun drawKeyValueRow(
        canvas: Canvas,
        label: String,
        value: String,
        x: Float,
        y: Float,
        width: Int,
        labelFont: Typeface,
        valueFont: Typeface,
        valueColor: Int,
        labelColor: Int
    ) {
        drawRtlText(
            canvas = canvas,
            text = "$label  $value",
            x = x,
            y = y,
            width = width,
            font = valueFont,
            sizeSp = 11.5f,
            color = valueColor,
            alignment = Layout.Alignment.ALIGN_NORMAL
        )
    }

    private fun drawStampCircle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        color: Int,
        label: String,
        font: Typeface
    ) {
        val outer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            this.color = color
        }
        val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            this.color = color
        }
        canvas.drawCircle(cx, cy, 32f, outer)
        canvas.drawCircle(cx, cy, 26f, inner)
        drawRtlText(
            canvas = canvas,
            text = label,
            x = cx - 26f,
            y = cy - 16f,
            width = 52,
            font = font,
            sizeSp = 10.5f,
            color = color,
            alignment = Layout.Alignment.ALIGN_CENTER
        )
    }

    private fun drawRtlText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        font: Typeface,
        sizeSp: Float,
        color: Int,
        alignment: Layout.Alignment
    ) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            textSize = sizeSp
            this.color = color
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
            .setAlignment(alignment)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(2f, 1.05f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    fun getFileProviderUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun openPdfExternally(context: Context, file: File): Boolean {
        return try {
            val uri = getFileProviderUri(context, file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "فتح إيصال الموافقة (PDF)"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun sharePdf(context: Context, file: File): Boolean {
        return try {
            val uri = getFileProviderUri(context, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "مشاركة إيصال الموافقة الرسمي"))
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun saveToDownloads(context: Context, sourceFile: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, sourceFile.name)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/HamaTechnicalServices")
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(IllegalStateException("تعذّر إنشاء ملف التنزيل"))
                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { input -> input.copyTo(out) }
                }
                Result.success("تم حفظ الإيصال في مجلد التنزيلات (${sourceFile.name})")
            } else {
                val appFiles = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "receipts").apply { mkdirs() }
                val dest = File(appFiles, sourceFile.name)
                sourceFile.copyTo(dest, overwrite = true)
                Result.success("تم حفظ الإيصال في مستندات التطبيق (${dest.name})")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
