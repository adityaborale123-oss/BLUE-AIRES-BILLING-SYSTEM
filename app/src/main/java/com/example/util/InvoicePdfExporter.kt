package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.CompanyProfile
import com.example.data.model.InvoiceWithItems
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InvoicePdfExporter {

    private const val PAGE_WIDTH = 595  // Standard A4 width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // Standard A4 height in points (72 dpi)

    // Palette
    private const val COLOR_PRIMARY = 0xFF0F2038.toInt()      // Tally Navy #0F2038
    private const val COLOR_SECONDARY = 0xFFD97706.toInt()   // Amber Gold #D97706
    private const val COLOR_TEXT_DARK = 0xFF1E293B.toInt()    // Slate 800
    private const val COLOR_TEXT_MUTED = 0xFF64748B.toInt() // Slate 500
    private const val COLOR_BORDER = 0xFFCBD5E1.toInt()    // Slate 300
    private const val COLOR_ROW_ALT = 0xFFF8FAFC.toInt()   // Slate 50
    private const val COLOR_EWAY_BG = 0xFFFFFBEB.toInt()   // Light Amber
    private const val COLOR_EWAY_BORDER = 0xFFEA580C.toInt() // Orange

    /**
     * Generates an official GST Tax Invoice PDF file with Company Letterhead and GST Summary.
     */
    fun createInvoicePdf(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        company: CompanyProfile?
    ): File {
        val comp = company ?: CompanyProfile()
        val inv = invoiceWithItems.invoice
        val items = invoiceWithItems.items
        val dateFormat = SimpleDateFormat("dd-MMM-yyyy", Locale.US)

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rectPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        val margin = 28f
        val contentWidth = PAGE_WIDTH - (margin * 2)
        var y = margin

        // --- 1. COMPANY LETTERHEAD BANNER ---
        // Top Navy Accent Bar
        rectPaint.color = COLOR_PRIMARY
        rectPaint.style = Paint.Style.FILL
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 4f, rectPaint)
        y += 8f

        // Company Name
        paint.color = COLOR_PRIMARY
        paint.textSize = 15f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(comp.companyName, margin, y + 12f, paint)

        // Trade Name / Slogan
        paint.color = COLOR_SECONDARY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(comp.tradeName, margin, y + 24f, paint)

        // Address & Contacts (Right aligned on letterhead)
        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        val addrText = comp.address
        val contactText = "Tel: ${comp.phone} | Email: ${comp.email}"
        canvas.drawText(addrText, margin, y + 36f, paint)
        canvas.drawText(contactText, margin, y + 46f, paint)

        // Supplier GSTIN Badge on Letterhead
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val gstinText = "GSTIN: ${comp.gstin} | State: ${comp.stateName} (Code ${comp.stateCode})"
        canvas.drawText(gstinText, margin, y + 57f, paint)

        y += 66f

        // Thin Separator
        rectPaint.color = COLOR_BORDER
        canvas.drawLine(margin, y, PAGE_WIDTH - margin, y, rectPaint)
        y += 6f

        // --- 2. TAX INVOICE HEADER & METADATA BAR ---
        rectPaint.color = Color.rgb(241, 245, 249)
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 38f, rectPaint)

        rectPaint.style = Paint.Style.STROKE
        rectPaint.color = COLOR_BORDER
        rectPaint.strokeWidth = 1f
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 38f, rectPaint)

        // Title: TAX INVOICE
        paint.color = COLOR_PRIMARY
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("TAX INVOICE", margin + 8f, y + 15f, paint)

        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("(Issued under Section 31 of CGST Act, 2017)", margin + 8f, y + 27f, paint)

        // Invoice Number & Date
        paint.color = COLOR_TEXT_DARK
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val invNoText = "Invoice No: ${inv.invoiceNumber}"
        val invDateText = "Date: ${dateFormat.format(Date(inv.invoiceDate))}"
        canvas.drawText(invNoText, margin + 220f, y + 15f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(invDateText, margin + 220f, y + 27f, paint)

        // Supply Classification Badge
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val supplyType = if (inv.isInterState) "INTER-STATE (IGST)" else "INTRA-STATE (CGST+SGST)"
        canvas.drawText("Supply Type: $supplyType", margin + 370f, y + 15f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Place of Supply: ${inv.customerStateName} (${inv.customerStateCode})", margin + 370f, y + 27f, paint)

        y += 44f

        // --- 3. BILLED TO (CUSTOMER / RECIPIENT) BOX ---
        rectPaint.style = Paint.Style.FILL
        rectPaint.color = Color.WHITE
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 42f, rectPaint)
        rectPaint.style = Paint.Style.STROKE
        rectPaint.color = COLOR_BORDER
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 42f, rectPaint)

        paint.color = COLOR_PRIMARY
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("BILLED TO / RECIPIENT DETAILS:", margin + 8f, y + 12f, paint)

        paint.color = COLOR_TEXT_DARK
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(inv.customerName, margin + 8f, y + 24f, paint)

        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Address: ${inv.customerAddress}", margin + 8f, y + 34f, paint)

        paint.color = COLOR_TEXT_DARK
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val custGstinText = "GSTIN: ${inv.customerGstin} | State: ${inv.customerStateName} (${inv.customerStateCode})"
        canvas.drawText(custGstinText, margin + 280f, y + 24f, paint)

        y += 48f

        // --- 4. e-WAY BILL CERTIFICATE BOX (IF GENERATED) ---
        if (!inv.ewayBillNumber.isNullOrEmpty() && inv.ewayBillStatus == "GENERATED") {
            rectPaint.style = Paint.Style.FILL
            rectPaint.color = COLOR_EWAY_BG
            canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 30f, rectPaint)
            rectPaint.style = Paint.Style.STROKE
            rectPaint.color = COLOR_EWAY_BORDER
            canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 30f, rectPaint)

            paint.color = COLOR_EWAY_BORDER
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val ewbFormatted = EwayBillGenerator.formatEwbNumber(inv.ewayBillNumber)
            canvas.drawText("NIC e-WAY BILL NO: $ewbFormatted", margin + 8f, y + 13f, paint)

            paint.color = COLOR_TEXT_DARK
            paint.textSize = 7.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val ewbValidStr = inv.ewayBillValidTill?.let { dateFormat.format(Date(it)) } ?: "Active"
            canvas.drawText("Valid Till: $ewbValidStr | Distance: ${inv.distanceKm ?: 100} Km", margin + 8f, y + 23f, paint)

            val transportDetails = "Vehicle: ${inv.vehicleNumber ?: "N/A"} | Transporter: ${inv.transporterName ?: "Direct"}"
            canvas.drawText(transportDetails, margin + 280f, y + 13f, paint)
            canvas.drawText("Doc / LR No: ${inv.docNumber ?: "N/A"}", margin + 280f, y + 23f, paint)

            y += 36f
        }

        // --- 5. ITEMIZED PARTICULARS TABLE ---
        val colSr = margin + 6f
        val colDesc = margin + 26f
        val colHsn = margin + 230f
        val colQty = margin + 300f
        val colRate = margin + 380f
        val colAmount = PAGE_WIDTH - margin - 8f

        // Table Header Bar
        rectPaint.style = Paint.Style.FILL
        rectPaint.color = COLOR_PRIMARY
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 18f, rectPaint)

        paint.color = Color.WHITE
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Sr.", colSr, y + 12f, paint)
        canvas.drawText("Description of Goods / Services", colDesc, y + 12f, paint)
        canvas.drawText("HSN/SAC", colHsn, y + 12f, paint)
        canvas.drawText("Qty & Unit", colQty, y + 12f, paint)
        canvas.drawText("Rate (₹)", colRate, y + 12f, paint)
        drawRightText(canvas, paint, "Taxable Value (₹)", colAmount, y + 12f)

        y += 18f

        // Table Rows
        items.forEachIndexed { idx, item ->
            val rowHeight = 16f
            if (idx % 2 == 1) {
                rectPaint.style = Paint.Style.FILL
                rectPaint.color = COLOR_ROW_ALT
                canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + rowHeight, rectPaint)
            }

            paint.color = COLOR_TEXT_DARK
            paint.textSize = 7.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

            canvas.drawText("${idx + 1}", colSr, y + 11f, paint)
            canvas.drawText(item.itemName.take(38), colDesc, y + 11f, paint)
            canvas.drawText(item.hsnCode, colHsn, y + 11f, paint)
            canvas.drawText("${item.quantity.toInt()} ${item.unit}", colQty, y + 11f, paint)
            canvas.drawText(GstCalculator.formatCurrency(item.unitPrice), colRate, y + 11f, paint)
            drawRightText(canvas, paint, GstCalculator.formatCurrency(item.taxableAmount), colAmount, y + 11f)

            rectPaint.style = Paint.Style.STROKE
            rectPaint.color = COLOR_BORDER
            rectPaint.strokeWidth = 0.5f
            canvas.drawLine(margin, y + rowHeight, PAGE_WIDTH - margin, y + rowHeight, rectPaint)

            y += rowHeight
        }

        // Outer box border for items table
        rectPaint.style = Paint.Style.STROKE
        rectPaint.color = COLOR_BORDER
        rectPaint.strokeWidth = 1f
        canvas.drawRect(margin, y - (items.size * 16f) - 18f, PAGE_WIDTH - margin, y, rectPaint)

        y += 10f

        // --- 6. STATUTORY GST SUMMARY TABLE (BY HSN) ---
        paint.color = COLOR_PRIMARY
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("STATUTORY GST TAX BREAKDOWN SUMMARY (By HSN/SAC):", margin, y + 8f, paint)
        y += 12f

        // GST Summary Header
        val hsnCol = margin + 6f
        val taxValCol = margin + 70f
        val cgstCol = margin + 160f
        val sgstCol = margin + 260f
        val igstCol = margin + 360f
        val totalTaxCol = PAGE_WIDTH - margin - 8f

        rectPaint.style = Paint.Style.FILL
        rectPaint.color = Color.rgb(226, 232, 240)
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 16f, rectPaint)

        paint.color = COLOR_PRIMARY
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("HSN/SAC", hsnCol, y + 11f, paint)
        canvas.drawText("Taxable Value (₹)", taxValCol, y + 11f, paint)
        canvas.drawText("Central Tax (CGST)", cgstCol, y + 11f, paint)
        canvas.drawText("State Tax (SGST)", sgstCol, y + 11f, paint)
        canvas.drawText("Integrated Tax (IGST)", igstCol, y + 11f, paint)
        drawRightText(canvas, paint, "Total Tax (₹)", totalTaxCol, y + 11f)

        y += 16f

        // Group items by HSN for statutory GST summary
        val hsnGroups = items.groupBy { it.hsnCode }
        hsnGroups.forEach { (hsn, hsnItems) ->
            val taxable = hsnItems.sumOf { it.taxableAmount }
            val cgst = hsnItems.sumOf { it.cgstAmount }
            val sgst = hsnItems.sumOf { it.sgstAmount }
            val igst = hsnItems.sumOf { it.igstAmount }
            val totTax = cgst + sgst + igst
            val rate = if (hsnItems.isNotEmpty()) hsnItems[0].taxRate else 18.0

            paint.color = COLOR_TEXT_DARK
            paint.textSize = 7.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

            canvas.drawText(hsn, hsnCol, y + 10f, paint)
            canvas.drawText("₹${GstCalculator.formatCurrency(taxable)}", taxValCol, y + 10f, paint)
            canvas.drawText(
                if (inv.isInterState) "0.0%" else "${rate / 2}% (₹${GstCalculator.formatCurrency(cgst)})",
                cgstCol,
                y + 10f,
                paint
            )
            canvas.drawText(
                if (inv.isInterState) "0.0%" else "${rate / 2}% (₹${GstCalculator.formatCurrency(sgst)})",
                sgstCol,
                y + 10f,
                paint
            )
            canvas.drawText(
                if (inv.isInterState) "$rate% (₹${GstCalculator.formatCurrency(igst)})" else "0.0%",
                igstCol,
                y + 10f,
                paint
            )
            drawRightText(canvas, paint, "₹${GstCalculator.formatCurrency(totTax)}", totalTaxCol, y + 10f)

            rectPaint.style = Paint.Style.STROKE
            rectPaint.color = COLOR_BORDER
            rectPaint.strokeWidth = 0.5f
            canvas.drawLine(margin, y + 14f, PAGE_WIDTH - margin, y + 14f, rectPaint)

            y += 14f
        }

        rectPaint.style = Paint.Style.STROKE
        rectPaint.color = COLOR_BORDER
        rectPaint.strokeWidth = 1f
        canvas.drawRect(margin, y - (hsnGroups.size * 14f) - 16f, PAGE_WIDTH - margin, y, rectPaint)

        y += 10f

        // --- 7. TOTALS & FINANCIAL SUMMARY BOX ---
        val totalsBoxWidth = 220f
        val totalsBoxLeft = PAGE_WIDTH - margin - totalsBoxWidth

        rectPaint.style = Paint.Style.FILL
        rectPaint.color = Color.rgb(248, 250, 252)
        canvas.drawRect(totalsBoxLeft, y, PAGE_WIDTH - margin, y + 60f, rectPaint)
        rectPaint.style = Paint.Style.STROKE
        rectPaint.color = COLOR_BORDER
        canvas.drawRect(totalsBoxLeft, y, PAGE_WIDTH - margin, y + 60f, rectPaint)

        paint.color = COLOR_TEXT_DARK
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Taxable Subtotal:", totalsBoxLeft + 8f, y + 12f, paint)
        drawRightText(canvas, paint, "₹${GstCalculator.formatCurrency(inv.subtotal)}", PAGE_WIDTH - margin - 8f, y + 12f)

        if (inv.isInterState) {
            canvas.drawText("Integrated Tax (IGST):", totalsBoxLeft + 8f, y + 24f, paint)
            drawRightText(canvas, paint, "₹${GstCalculator.formatCurrency(inv.igstTotal)}", PAGE_WIDTH - margin - 8f, y + 24f)
        } else {
            canvas.drawText("Central Tax (CGST):", totalsBoxLeft + 8f, y + 24f, paint)
            drawRightText(canvas, paint, "₹${GstCalculator.formatCurrency(inv.cgstTotal)}", PAGE_WIDTH - margin - 8f, y + 24f)

            canvas.drawText("State Tax (SGST):", totalsBoxLeft + 8f, y + 36f, paint)
            drawRightText(canvas, paint, "₹${GstCalculator.formatCurrency(inv.sgstTotal)}", PAGE_WIDTH - margin - 8f, y + 36f)
        }

        canvas.drawText("Round Off:", totalsBoxLeft + 8f, y + 46f, paint)
        drawRightText(canvas, paint, "₹0.00", PAGE_WIDTH - margin - 8f, y + 46f)

        rectPaint.color = COLOR_PRIMARY
        canvas.drawLine(totalsBoxLeft, y + 49f, PAGE_WIDTH - margin, y + 49f, rectPaint)

        paint.color = COLOR_PRIMARY
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("TOTAL AMOUNT:", totalsBoxLeft + 8f, y + 58f, paint)
        drawRightText(canvas, paint, "₹${GstCalculator.formatCurrency(inv.grandTotal)}", PAGE_WIDTH - margin - 8f, y + 58f)

        // Amount in words on the left of totals box
        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Amount Chargeable (in words):", margin, y + 14f, paint)

        paint.color = COLOR_PRIMARY
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val amountInWords = convertAmountToIndianWords(inv.grandTotal)
        canvas.drawText(amountInWords, margin, y + 26f, paint)

        // Payment status badge
        paint.color = if (inv.paymentStatus == "PAID") Color.rgb(22, 101, 52) else Color.rgb(153, 27, 27)
        paint.textSize = 8.5f
        canvas.drawText("Payment Status: ${inv.paymentStatus}", margin, y + 42f, paint)

        y += 68f

        // --- 8. BANK DETAILS & AUTHORIZED SIGNATORY (FOOTER) ---
        rectPaint.style = Paint.Style.STROKE
        rectPaint.color = COLOR_BORDER
        rectPaint.strokeWidth = 0.8f
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 56f, rectPaint)

        // Bank details on Left
        paint.color = COLOR_PRIMARY
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Bank Remittance Details:", margin + 8f, y + 12f, paint)

        paint.color = COLOR_TEXT_DARK
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Bank: ${comp.bankName}", margin + 8f, y + 22f, paint)
        canvas.drawText("A/C No: ${comp.accountNumber}", margin + 8f, y + 32f, paint)
        canvas.drawText("IFSC Code: ${comp.ifscCode}", margin + 8f, y + 42f, paint)

        // Declaration
        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 6.5f
        canvas.drawText("Declaration: Certified that all particulars are true and correct.", margin + 8f, y + 51f, paint)

        // Signatory on Right
        paint.color = COLOR_PRIMARY
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        drawRightText(canvas, paint, "For ${comp.companyName}", PAGE_WIDTH - margin - 8f, y + 14f)

        paint.color = COLOR_TEXT_MUTED
        paint.textSize = 7f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        drawRightText(canvas, paint, "(Authorized Signatory)", PAGE_WIDTH - margin - 8f, y + 48f)

        // Finish Page & Save to Cache
        doc.finishPage(page)

        val invoicesDir = File(context.cacheDir, "invoices")
        if (!invoicesDir.exists()) invoicesDir.mkdirs()

        val safeInvoiceName = inv.invoiceNumber.replace("/", "_").replace(" ", "_")
        val pdfFile = File(invoicesDir, "${safeInvoiceName}.pdf")
        val outStream = FileOutputStream(pdfFile)
        doc.writeTo(outStream)
        outStream.flush()
        outStream.close()
        doc.close()

        return pdfFile
    }

    /**
     * Shares the generated invoice PDF via Android standard Intent chooser (WhatsApp, Gmail, etc.)
     */
    fun shareInvoicePdf(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        company: CompanyProfile?
    ) {
        try {
            val pdfFile = createInvoicePdf(context, invoiceWithItems, company)
            val uri = getUriForFile(context, pdfFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Tax Invoice ${invoiceWithItems.invoice.invoiceNumber}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Tax Invoice #${invoiceWithItems.invoice.invoiceNumber} from ${company?.companyName ?: "Balaji Enterprises"} for ₹${GstCalculator.formatCurrency(invoiceWithItems.invoice.grandTotal)}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Share Tax Invoice PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Error exporting PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Opens the generated invoice PDF using standard Android PDF viewer.
     */
    fun viewInvoicePdf(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        company: CompanyProfile?
    ) {
        try {
            val pdfFile = createInvoicePdf(context, invoiceWithItems, company)
            val uri = getUriForFile(context, pdfFile)

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(viewIntent)
        } catch (e: Exception) {
            // Fallback to sharing if no dedicated viewer application
            shareInvoicePdf(context, invoiceWithItems, company)
        }
    }

    private fun getUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun drawRightText(canvas: Canvas, paint: Paint, text: String, rightX: Float, y: Float) {
        val width = paint.measureText(text)
        canvas.drawText(text, rightX - width, y, paint)
    }

    /**
     * Converts a numeric Rupee amount to words following Indian numbering standard (Lakhs, Crores).
     */
    fun convertAmountToIndianWords(amount: Double): String {
        val longVal = amount.toLong()
        if (longVal == 0L) return "Indian Rupees Zero Only"

        fun numToWords(n: Long): String {
            val units = arrayOf(
                "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
                "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
                "Seventeen", "Eighteen", "Nineteen"
            )
            val tens = arrayOf(
                "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
            )

            return when {
                n < 20 -> units[n.toInt()]
                n < 100 -> tens[(n / 10).toInt()] + (if (n % 10 != 0L) " " + units[(n % 10).toInt()] else "")
                n < 1000 -> numToWords(n / 100) + " Hundred" + (if (n % 100 != 0L) " and " + numToWords(n % 100) else "")
                n < 100000 -> numToWords(n / 1000) + " Thousand" + (if (n % 1000 != 0L) " " + numToWords(n % 1000) else "")
                n < 10000000 -> numToWords(n / 100000) + " Lakh" + (if (n % 100000 != 0L) " " + numToWords(n % 100000) else "")
                else -> numToWords(n / 10000000) + " Crore" + (if (n % 10000000 != 0L) " " + numToWords(n % 10000000) else "")
            }
        }

        val words = numToWords(longVal)
        val paise = Math.round((amount - longVal) * 100).toInt()
        val paiseStr = if (paise > 0) " and $paise/100 Paise" else ""
        return "INR $words$paiseStr Only"
    }
}
