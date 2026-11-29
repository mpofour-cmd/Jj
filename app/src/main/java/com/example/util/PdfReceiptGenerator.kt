package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.domain.OrderRecord
import com.example.domain.PricingAndDeliveryEngine
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReceiptGenerator {

    fun buildReceiptSummaryLines(order: OrderRecord): List<String> {
        val dateText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(
            Date((order.createdAt?.seconds ?: (System.currentTimeMillis() / 1000)) * 1000L)
        )
        val delivText = if (order.deliveryCharge == 0.0) "FREE" else PricingAndDeliveryEngine.formatRupees(order.deliveryCharge)
        return buildList {
            add("APNA KIRANA - Powered by G MART (APNA BAJAR)")
            add("Udaipura, Raisen, Madhya Pradesh - 464770")
            add("Order ID: ${order.orderNumber} | Date: $dateText | Payment: Cash on Delivery (COD)")
            add("Customer: ${order.customerName} | Mobile: ${order.mobileNumber}")
            add("Address: ${order.fullAddress}, ${order.locality}")
            order.items.forEach { item ->
                add("${item.quantity}x ${item.productName} (${item.variantLabel}) | MRP ${PricingAndDeliveryEngine.formatRupees(item.lineTotalMrp)} | Price ${PricingAndDeliveryEngine.formatRupees(item.lineTotalSelling)}")
            }
            add("Total MRP: ${PricingAndDeliveryEngine.formatRupees(order.totalMrp)}")
            add("Total Product Discount: -${PricingAndDeliveryEngine.formatRupees(order.totalDiscount)}")
            if (order.couponDiscount > 0.0) {
                add("Coupon (${order.couponCode ?: ""}): -${PricingAndDeliveryEngine.formatRupees(order.couponDiscount)}")
            }
            add("Delivery Charge: $delivText")
            add("Grand Total Payable (COD): ${PricingAndDeliveryEngine.formatRupees(order.grandTotal)}")
        }
    }

    fun generateReceiptPdf(context: Context, order: OrderRecord): File {
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "Receipt_${order.orderNumber}.pdf")

        val pdf = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val greenPaint = Paint().apply {
                color = Color.parseColor("#0C831F")
                style = Paint.Style.FILL
            }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val subtitlePaint = Paint().apply {
                color = Color.parseColor("#E7F6EA")
                textSize = 11f
                isAntiAlias = true
            }
            val headingPaint = Paint().apply {
                color = Color.parseColor("#142118")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#223328")
                textSize = 11f
                isAntiAlias = true
            }
            val mutedPaint = Paint().apply {
                color = Color.parseColor("#536458")
                textSize = 10f
                isAntiAlias = true
            }
            val boldBodyPaint = Paint().apply {
                color = Color.parseColor("#142118")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#DDE7DF")
                strokeWidth = 1f
            }

            // Brand Header Banner
            canvas.drawRect(0f, 0f, 595f, 92f, greenPaint)
            canvas.drawText("APNA KIRANA", 32f, 38f, titlePaint)
            canvas.drawText("Powered by G MART  •  APNA BAJAR", 32f, 56f, subtitlePaint)
            canvas.drawText("Udaipura, Raisen, Madhya Pradesh - 464770", 32f, 74f, subtitlePaint)

            var y = 122f
            val dateText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(
                Date((order.createdAt?.seconds ?: (System.currentTimeMillis() / 1000)) * 1000L)
            )
            canvas.drawText("TAX / DELIVERY RECEIPT", 32f, y, headingPaint)
            canvas.drawText("Order ID: ${order.orderNumber}", 360f, y, boldBodyPaint)
            y += 18f
            canvas.drawText("Date & Time: $dateText", 32f, y, mutedPaint)
            canvas.drawText("Payment: Cash on Delivery (COD)", 360f, y, mutedPaint)
            y += 14f
            canvas.drawLine(32f, y, 563f, y, linePaint)

            // Customer Details
            y += 22f
            canvas.drawText("Customer: ${order.customerName}", 32f, y, boldBodyPaint)
            canvas.drawText("Mobile: ${order.mobileNumber}", 360f, y, boldBodyPaint)
            y += 16f
            canvas.drawText("Address: ${order.fullAddress}", 32f, y, bodyPaint)
            y += 15f
            val landmarkStr = if (order.landmark.isNotBlank()) " • Landmark: ${order.landmark}" else ""
            canvas.drawText("Locality: ${order.locality}$landmarkStr", 32f, y, mutedPaint)
            y += 16f
            canvas.drawLine(32f, y, 563f, y, linePaint)

            // Table Header
            y += 22f
            canvas.drawText("Item", 32f, y, headingPaint)
            canvas.drawText("Qty", 290f, y, headingPaint)
            canvas.drawText("MRP", 345f, y, headingPaint)
            canvas.drawText("Price", 415f, y, headingPaint)
            canvas.drawText("Disc", 485f, y, headingPaint)
            y += 8f
            canvas.drawLine(32f, y, 563f, y, linePaint)
            y += 18f

            for (item in order.items.take(24)) {
                val label = "${item.productName} (${item.variantLabel})".take(38)
                canvas.drawText(label, 32f, y, bodyPaint)
                canvas.drawText("${item.quantity}", 295f, y, bodyPaint)
                canvas.drawText(PricingAndDeliveryEngine.formatRupees(item.lineTotalMrp), 345f, y, bodyPaint)
                canvas.drawText(PricingAndDeliveryEngine.formatRupees(item.lineTotalSelling), 415f, y, bodyPaint)
                canvas.drawText("-${PricingAndDeliveryEngine.formatRupees(item.lineTotalDiscount)}", 485f, y, bodyPaint)
                y += 18f
            }

            y += 6f
            canvas.drawLine(32f, y, 563f, y, linePaint)
            y += 22f

            // Totals Summary
            canvas.drawText("Total MRP:", 340f, y, bodyPaint)
            canvas.drawText(PricingAndDeliveryEngine.formatRupees(order.totalMrp), 485f, y, bodyPaint)
            y += 18f
            canvas.drawText("Total Product Discount:", 340f, y, bodyPaint)
            canvas.drawText("-${PricingAndDeliveryEngine.formatRupees(order.totalDiscount)}", 485f, y, bodyPaint)
            if (order.couponDiscount > 0.0) {
                y += 18f
                canvas.drawText("Coupon (${order.couponCode ?: ""}):", 340f, y, bodyPaint)
                canvas.drawText("-${PricingAndDeliveryEngine.formatRupees(order.couponDiscount)}", 485f, y, bodyPaint)
            }
            y += 18f
            val delivText = if (order.deliveryCharge == 0.0) "FREE" else PricingAndDeliveryEngine.formatRupees(order.deliveryCharge)
            canvas.drawText("Delivery Charge:", 340f, y, bodyPaint)
            canvas.drawText(delivText, 485f, y, bodyPaint)
            y += 12f
            canvas.drawLine(340f, y, 563f, y, linePaint)
            y += 22f
            canvas.drawText("Grand Total Payable (COD):", 300f, y, headingPaint)
            canvas.drawText(PricingAndDeliveryEngine.formatRupees(order.grandTotal), 485f, y, headingPaint)

            y += 45f
            canvas.drawText("Thank you for shopping with APNA KIRANA (G MART)!", 32f, y, boldBodyPaint)
            y += 16f
            canvas.drawText("Same-day delivery within 10 km of Udaipura, Raisen (MP - 464770).", 32f, y, mutedPaint)

            pdf.finishPage(page)
            FileOutputStream(file).use { out -> pdf.writeTo(out) }
        } catch (_: Throwable) {
            writeFallbackPdf(file, buildReceiptSummaryLines(order))
        } finally {
            try {
                pdf.close()
            } catch (_: Throwable) {}
        }
        return file
    }

    private fun writeFallbackPdf(file: File, lines: List<String>) {
        val textCommands = buildString {
            append("BT\n/F1 11 Tf\n40 780 Td\n16 TL\n")
            lines.forEach { line ->
                val escaped = line.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                append("($escaped) Tj T*\n")
            }
            append("ET\n")
        }
        val streamBytes = textCommands.toByteArray(Charsets.ISO_8859_1)
        val obj1 = "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n"
        val obj2 = "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n"
        val obj3 = "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n"
        val obj4 = "4 0 obj\n<< /Length ${streamBytes.size} >>\nstream\n$textCommands\nendstream\nendobj\n"
        val obj5 = "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n"
        val body = "%PDF-1.4\n$obj1$obj2$obj3$obj4$obj5%%EOF\n"
        file.writeBytes(body.toByteArray(Charsets.ISO_8859_1))
    }

    fun shareReceiptPdf(context: Context, order: OrderRecord): File {
        val file = generateReceiptPdf(context, order)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "APNA KIRANA Receipt ${order.orderNumber}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Receipt ${order.orderNumber}"))
        return file
    }

    fun printReceiptPdf(context: Context, order: OrderRecord) {
        val file = generateReceiptPdf(context, order)
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("Receipt_${order.orderNumber}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print("APNA_KIRANA_${order.orderNumber}", adapter, null)
    }
}
