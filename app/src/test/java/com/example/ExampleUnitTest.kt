package com.example

import com.example.data.model.InvoiceItemEntity
import com.example.util.EwayBillGenerator
import com.example.util.GstCalculator
import com.example.util.GstFilingAutomator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testIntraStateTaxCalculation() {
        // Same state: Seller 27 (Maharashtra) and Buyer 27 (Maharashtra)
        val isInterState = GstCalculator.isInterState("27", "27")
        assertFalse("Same state should not be interstate", isInterState)

        // Line item: 10,000 taxable at 18% GST -> 9% CGST (900) + 9% SGST (900) + 0 IGST
        val (cgst, sgst, igst) = GstCalculator.calculateLineItem(10000.0, 18.0, isInterState)
        assertEquals(900.0, cgst, 0.01)
        assertEquals(900.0, sgst, 0.01)
        assertEquals(0.0, igst, 0.01)
    }

    @Test
    fun testInterStateTaxCalculation() {
        // Inter-state: Seller 27 (Maharashtra) and Buyer 24 (Gujarat)
        val isInterState = GstCalculator.isInterState("27", "24")
        assertTrue("Different state must be interstate", isInterState)

        // Line item: 10,000 taxable at 18% GST -> 0 CGST + 0 SGST + 18% IGST (1,800)
        val (cgst, sgst, igst) = GstCalculator.calculateLineItem(10000.0, 18.0, isInterState)
        assertEquals(0.0, cgst, 0.01)
        assertEquals(0.0, sgst, 0.01)
        assertEquals(1800.0, igst, 0.01)
    }

    @Test
    fun testIntraStateEwayBillThreshold_Exceeds1Lakh() {
        // Intra-state bill exceeding 1 Lakh: 1,00,000 taxable + 18% (18,000) = 1,18,000 gross
        val items = listOf(
            InvoiceItemEntity(
                invoiceId = 1L,
                itemId = 1L,
                itemName = "Heavy Machinery",
                hsnCode = "8471",
                quantity = 1.0,
                unit = "PCS",
                unitPrice = 100000.0,
                taxRate = 18.0,
                taxableAmount = 100000.0,
                cgstAmount = 9000.0,
                sgstAmount = 9000.0,
                igstAmount = 0.0,
                totalAmount = 118000.0
            )
        )

        val result = GstCalculator.computeInvoiceTax(items, isInterState = false)
        assertEquals(118000.0, result.grandTotal, 0.01)
        assertTrue(
            "Intra-state bill exceeding ₹1 Lakh MUST require e-Way Bill",
            result.requiresEwayBill
        )
    }

    @Test
    fun testIntraStateEwayBillThreshold_Under1Lakh() {
        // Intra-state bill below 1 Lakh: 50,000 taxable + 18% = 59,000 gross (Under ₹1,00,000)
        val items = listOf(
            InvoiceItemEntity(
                invoiceId = 1L,
                itemId = 1L,
                itemName = "Spare Parts",
                hsnCode = "8471",
                quantity = 1.0,
                unit = "PCS",
                unitPrice = 50000.0,
                taxRate = 18.0,
                taxableAmount = 50000.0,
                cgstAmount = 4500.0,
                sgstAmount = 4500.0,
                igstAmount = 0.0,
                totalAmount = 59000.0
            )
        )

        val result = GstCalculator.computeInvoiceTax(items, isInterState = false)
        assertEquals(59000.0, result.grandTotal, 0.01)
        assertFalse(
            "Intra-state bill under ₹1 Lakh should NOT mandate e-Way Bill",
            result.requiresEwayBill
        )
    }

    @Test
    fun testInterStateEwayBillThreshold_Exceeds50k() {
        // Inter-state bill exceeding 50,000: 45,000 taxable + 18% (8,100) = 53,100 gross (> 50,000)
        val items = listOf(
            InvoiceItemEntity(
                invoiceId = 1L,
                itemId = 1L,
                itemName = "Electronic Sensors",
                hsnCode = "8504",
                quantity = 1.0,
                unit = "PCS",
                unitPrice = 45000.0,
                taxRate = 18.0,
                taxableAmount = 45000.0,
                cgstAmount = 0.0,
                sgstAmount = 0.0,
                igstAmount = 8100.0,
                totalAmount = 53100.0
            )
        )

        val result = GstCalculator.computeInvoiceTax(items, isInterState = true)
        assertEquals(53100.0, result.grandTotal, 0.01)
        assertTrue(
            "Inter-state bill exceeding ₹50,000 MUST require e-Way Bill",
            result.requiresEwayBill
        )
    }

    @Test
    fun testInterStateEwayBillThreshold_Under50k() {
        // Inter-state bill under 50,000: 30,000 taxable + 18% (5,400) = 35,400 gross (< 50,000)
        val items = listOf(
            InvoiceItemEntity(
                invoiceId = 1L,
                itemId = 1L,
                itemName = "Electronic Small Sensors",
                hsnCode = "8504",
                quantity = 1.0,
                unit = "PCS",
                unitPrice = 30000.0,
                taxRate = 18.0,
                taxableAmount = 30000.0,
                cgstAmount = 0.0,
                sgstAmount = 0.0,
                igstAmount = 5400.0,
                totalAmount = 35400.0
            )
        )

        val result = GstCalculator.computeInvoiceTax(items, isInterState = true)
        assertEquals(35400.0, result.grandTotal, 0.01)
        assertFalse(
            "Inter-state bill under ₹50,000 should NOT mandate e-Way Bill",
            result.requiresEwayBill
        )
    }

    @Test
    fun testEwayBillNumberGeneration() {
        val ewb = EwayBillGenerator.generateEwbNumber("27")
        assertEquals(12, ewb.length)
        assertTrue(ewb.startsWith("27"))
    }

    @Test
    fun testArnNumberGeneration() {
        val arn = GstFilingAutomator.generateArn("27")
        assertEquals(15, arn.length)
        assertTrue(arn.startsWith("AA27"))
    }

    @Test
    fun testIndianRupeeAmountToWords() {
        val words1 = com.example.util.InvoicePdfExporter.convertAmountToIndianWords(224200.0)
        assertTrue("Should contain Lakh: $words1", words1.contains("Two Lakh Twenty Four Thousand Two Hundred"))

        val words2 = com.example.util.InvoicePdfExporter.convertAmountToIndianWords(76700.0)
        assertTrue("Should contain Seventy Six Thousand: $words2", words2.contains("Seventy Six Thousand Seven Hundred"))
    }

    @Test
    fun testDynamicMultiItemIntraStateTaxCalculation() {
        // Seller 27 (MH), Buyer 27 (MH) -> Intra-state
        val isInterState = GstCalculator.isInterState("27", "27")
        assertFalse(isInterState)

        // Item 1: 50,000 @ 18% -> CGST: 4500, SGST: 4500
        val (cgst1, sgst1, igst1) = GstCalculator.calculateLineItem(50000.0, 18.0, isInterState)
        assertEquals(4500.0, cgst1, 0.01)
        assertEquals(4500.0, sgst1, 0.01)
        assertEquals(0.0, igst1, 0.01)

        // Item 2: 20,000 @ 28% -> CGST: 2800, SGST: 2800
        val (cgst2, sgst2, igst2) = GstCalculator.calculateLineItem(20000.0, 28.0, isInterState)
        assertEquals(2800.0, cgst2, 0.01)
        assertEquals(2800.0, sgst2, 0.01)
        assertEquals(0.0, igst2, 0.01)

        val items = listOf(
            InvoiceItemEntity(
                invoiceId = 1L, itemId = 1L, itemName = "Item 1", hsnCode = "8471",
                quantity = 1.0, unit = "PCS", unitPrice = 50000.0, taxRate = 18.0,
                taxableAmount = 50000.0, cgstAmount = cgst1, sgstAmount = sgst1, igstAmount = 0.0,
                totalAmount = 59000.0
            ),
            InvoiceItemEntity(
                invoiceId = 1L, itemId = 2L, itemName = "Item 2", hsnCode = "8708",
                quantity = 1.0, unit = "NOS", unitPrice = 20000.0, taxRate = 28.0,
                taxableAmount = 20000.0, cgstAmount = cgst2, sgstAmount = sgst2, igstAmount = 0.0,
                totalAmount = 25600.0
            )
        )
        val result = GstCalculator.computeInvoiceTax(items, isInterState)
        assertEquals(70000.0, result.taxableSubtotal, 0.01)
        assertEquals(7300.0, result.cgstTotal, 0.01)
        assertEquals(7300.0, result.sgstTotal, 0.01)
        assertEquals(0.0, result.igstTotal, 0.01)
        assertEquals(84600.0, result.grandTotal, 0.01)
        assertFalse("Under ₹1 Lakh intra-state", result.requiresEwayBill)
    }

    @Test
    fun testDynamicMultiItemInterStateTaxCalculation() {
        // Seller 27 (MH), Buyer 24 (Gujarat) -> Inter-state
        val isInterState = GstCalculator.isInterState("27", "24")
        assertTrue(isInterState)

        // Item 1: 30,000 @ 18% -> IGST: 5400
        val (cgst1, sgst1, igst1) = GstCalculator.calculateLineItem(30000.0, 18.0, isInterState)
        assertEquals(0.0, cgst1, 0.01)
        assertEquals(0.0, sgst1, 0.01)
        assertEquals(5400.0, igst1, 0.01)

        // Item 2: 20,000 @ 12% -> IGST: 2400
        val (cgst2, sgst2, igst2) = GstCalculator.calculateLineItem(20000.0, 12.0, isInterState)
        assertEquals(0.0, cgst2, 0.01)
        assertEquals(0.0, sgst2, 0.01)
        assertEquals(2400.0, igst2, 0.01)

        val items = listOf(
            InvoiceItemEntity(
                invoiceId = 1L, itemId = 1L, itemName = "Item 1", hsnCode = "8471",
                quantity = 1.0, unit = "PCS", unitPrice = 30000.0, taxRate = 18.0,
                taxableAmount = 30000.0, cgstAmount = 0.0, sgstAmount = 0.0, igstAmount = igst1,
                totalAmount = 35400.0
            ),
            InvoiceItemEntity(
                invoiceId = 1L, itemId = 2L, itemName = "Item 2", hsnCode = "3002",
                quantity = 1.0, unit = "BOX", unitPrice = 20000.0, taxRate = 12.0,
                taxableAmount = 20000.0, cgstAmount = 0.0, sgstAmount = 0.0, igstAmount = igst2,
                totalAmount = 22400.0
            )
        )
        val result = GstCalculator.computeInvoiceTax(items, isInterState)
        assertEquals(50000.0, result.taxableSubtotal, 0.01)
        assertEquals(0.0, result.cgstTotal, 0.01)
        assertEquals(0.0, result.sgstTotal, 0.01)
        assertEquals(7800.0, result.igstTotal, 0.01)
        assertEquals(57800.0, result.grandTotal, 0.01)
        assertTrue("Exceeds ₹50k threshold for interstate", result.requiresEwayBill)
    }
}
