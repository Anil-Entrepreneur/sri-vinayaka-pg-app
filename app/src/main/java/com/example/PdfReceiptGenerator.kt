package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object PdfReceiptGenerator {

    fun generateAndOpenPaymentReceiptPdf(
        context: Context,
        studentName: String,
        studentId: String,
        roomNumber: String,
        paymentMonth: String,
        amountPaid: Double,
        paymentMethod: String,
        utrNumber: String?,
        receiptNumber: String,
        paymentDate: String,
        status: String = "APPROVED",
        pgCategory: String = "Sri Vinayaka PG"
    ) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint()
            val textPaint = Paint().apply { isAntiAlias = true }

            // Draw Header Background
            paint.color = Color.parseColor("#1B5E20") // Emerald Green Header
            canvas.drawRect(0f, 0f, 595f, 110f, paint)

            // Header Text
            textPaint.color = Color.WHITE
            textPaint.textSize = 24f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("SRI VINAYAKA PG", 30f, 45f, textPaint)

            textPaint.textSize = 12f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("OFFICIAL PAYMENT RECEIPT", 30f, 70f, textPaint)
            canvas.drawText(if (pgCategory.isNotBlank()) pgCategory else "Sri Vinayaka PG", 30f, 88f, textPaint)

            // Receipt Number Badge
            textPaint.textSize = 12f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val receiptLabel = "Receipt #: $receiptNumber"
            canvas.drawText(receiptLabel, 565f - textPaint.measureText(receiptLabel), 45f, textPaint)

            val statusLabel = "Status: $status"
            canvas.drawText(statusLabel, 565f - textPaint.measureText(statusLabel), 70f, textPaint)

            // Divider
            paint.color = Color.parseColor("#E0E0E0")
            paint.strokeWidth = 2f

            var startY = 140f
            fun drawDetailRow(label: String, value: String, isBoldValue: Boolean = false) {
                textPaint.color = Color.parseColor("#616161")
                textPaint.textSize = 12f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(label, 30f, startY, textPaint)

                textPaint.color = Color.parseColor("#212121")
                textPaint.textSize = 12f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, if (isBoldValue) Typeface.BOLD else Typeface.NORMAL)
                canvas.drawText(value, 200f, startY, textPaint)

                canvas.drawLine(30f, startY + 10f, 565f, startY + 10f, paint)
                startY += 36f
            }

            val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            val formattedAmount = formatter.format(amountPaid).replace("INR", "₹")

            drawDetailRow("Student Name:", studentName, isBoldValue = true)
            drawDetailRow("Student ID:", studentId.ifBlank { "N/A" })
            drawDetailRow("Room Number:", roomNumber.ifBlank { "Unassigned" })
            drawDetailRow("Payment Month:", paymentMonth, isBoldValue = true)
            drawDetailRow("Amount Paid:", formattedAmount, isBoldValue = true)
            drawDetailRow("Payment Method:", paymentMethod.uppercase())
            if (!utrNumber.isNullOrBlank()) {
                drawDetailRow("UTR / Ref No:", utrNumber)
            }
            drawDetailRow("Payment Date:", paymentDate.ifBlank { "Recorded" })

            // Total Amount Box
            startY += 10f
            paint.color = Color.parseColor("#E8F5E9")
            canvas.drawRoundRect(30f, startY, 565f, startY + 70f, 16f, 16f, paint)

            textPaint.color = Color.parseColor("#2E7D32")
            textPaint.textSize = 14f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Total Received Amount:", 50f, startY + 32f, textPaint)

            textPaint.textSize = 22f
            canvas.drawText(formattedAmount, 545f - textPaint.measureText(formattedAmount), startY + 44f, textPaint)

            // Footer
            textPaint.color = Color.parseColor("#9E9E9E")
            textPaint.textSize = 10f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            val footerMsg = "Thank you for staying at Sri Vinayaka PG. This is a system-generated receipt."
            canvas.drawText(footerMsg, (595f - textPaint.measureText(footerMsg)) / 2f, 800f, textPaint)

            pdfDocument.finishPage(page)

            // Write to file
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
            if (!dir.exists()) dir.mkdirs()

            val cleanReceiptNo = receiptNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val pdfFile = File(dir, "Receipt_$cleanReceiptNo.pdf")
            val outputStream = FileOutputStream(pdfFile)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()

            // Launch Intent to open PDF
            val pdfUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val openIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(pdfUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            try {
                context.startActivity(Intent.createChooser(openIntent, "Open Payment Receipt PDF"))
                Toast.makeText(context, "✅ Receipt PDF downloaded: ${pdfFile.name}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "✅ Receipt PDF saved to Downloads: ${pdfFile.name}", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "❌ Error generating PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
