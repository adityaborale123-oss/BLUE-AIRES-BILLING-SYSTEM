package com.example.util

import com.example.data.model.InvoiceItemEntity
import com.example.data.model.TaxComputationResult
import java.math.BigDecimal
import java.math.RoundingMode

object GstCalculator {

    const val THRESHOLD_INTRA_STATE_EWAY = 100_000.0 // 1 Lakh (₹1,00,000) for intra-state
    const val THRESHOLD_INTER_STATE_EWAY = 50_000.0  // 50 Thousand (₹50,000) for inter-state

    fun isInterState(sellerStateCode: String, buyerStateCode: String): Boolean {
        val s1 = sellerStateCode.trim().padStart(2, '0')
        val s2 = buyerStateCode.trim().padStart(2, '0')
        return s1.isNotEmpty() && s2.isNotEmpty() && s1 != s2
    }

    /**
     * Calculates tax amounts for an individual line item.
     * If intra-state: CGST = rate/2, SGST = rate/2, IGST = 0.
     * If inter-state: CGST = 0, SGST = 0, IGST = rate.
     */
    fun calculateLineItem(
        taxableAmount: Double,
        taxRate: Double,
        isInterState: Boolean
    ): Triple<Double, Double, Double> {
        val taxable = round2(taxableAmount)
        if (taxable <= 0.0) return Triple(0.0, 0.0, 0.0)

        return if (isInterState) {
            val igst = round2(taxable * (taxRate / 100.0))
            Triple(0.0, 0.0, igst)
        } else {
            val halfRate = taxRate / 2.0
            val cgst = round2(taxable * (halfRate / 100.0))
            val sgst = round2(taxable * (halfRate / 100.0))
            Triple(cgst, sgst, 0.0)
        }
    }

    /**
     * Computes the overall invoice taxes and assesses e-Way bill mandate.
     */
    fun computeInvoiceTax(
        items: List<InvoiceItemEntity>,
        isInterState: Boolean
    ): TaxComputationResult {
        var taxableTotal = 0.0
        var cgstTotal = 0.0
        var sgstTotal = 0.0
        var igstTotal = 0.0

        for (item in items) {
            taxableTotal += item.taxableAmount
            cgstTotal += item.cgstAmount
            sgstTotal += item.sgstAmount
            igstTotal += item.igstAmount
        }

        taxableTotal = round2(taxableTotal)
        cgstTotal = round2(cgstTotal)
        sgstTotal = round2(sgstTotal)
        igstTotal = round2(igstTotal)

        val totalTax = round2(if (isInterState) igstTotal else (cgstTotal + sgstTotal))
        val grandTotal = round2(taxableTotal + totalTax)

        val threshold = if (isInterState) THRESHOLD_INTER_STATE_EWAY else THRESHOLD_INTRA_STATE_EWAY
        val requiresEwayBill = grandTotal > threshold

        val reason = when {
            requiresEwayBill && isInterState ->
                "Inter-state bill (₹${formatCurrency(grandTotal)}) exceeds ₹50,000 threshold. e-Way Bill is MANDATORY."
            requiresEwayBill && !isInterState ->
                "Intra-state bill (₹${formatCurrency(grandTotal)}) exceeds ₹1,00,000 (1 Lakh) threshold. e-Way Bill is MANDATORY."
            isInterState ->
                "Inter-state bill (₹${formatCurrency(grandTotal)}) is under ₹50,000 threshold. e-Way Bill optional."
            else ->
                "Intra-state bill (₹${formatCurrency(grandTotal)}) is under ₹1,00,000 (1 Lakh) threshold. e-Way Bill optional."
        }

        return TaxComputationResult(
            isInterState = isInterState,
            taxableSubtotal = taxableTotal,
            cgstTotal = cgstTotal,
            sgstTotal = sgstTotal,
            igstTotal = igstTotal,
            totalTax = totalTax,
            grandTotal = grandTotal,
            requiresEwayBill = requiresEwayBill,
            ewayBillThreshold = threshold,
            ewayBillReason = reason
        )
    }

    fun round2(value: Double): Double {
        return BigDecimal(value.toString())
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }

    fun formatCurrency(value: Double): String {
        return String.format("%,.2f", value)
    }
}
