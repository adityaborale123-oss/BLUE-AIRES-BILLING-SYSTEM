package com.example.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class InvoiceWithItems(
    @Embedded val invoice: InvoiceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "invoiceId"
    )
    val items: List<InvoiceItemEntity>
)

data class TaxComputationResult(
    val isInterState: Boolean,
    val taxableSubtotal: Double,
    val cgstTotal: Double,
    val sgstTotal: Double,
    val igstTotal: Double,
    val totalTax: Double,
    val grandTotal: Double,
    val requiresEwayBill: Boolean,
    val ewayBillThreshold: Double,
    val ewayBillReason: String
)

data class EwayBillTransportInput(
    val transporterId: String = "",
    val transporterName: String = "",
    val vehicleNumber: String = "",
    val distanceKm: Int = 120,
    val docNumber: String = "",
    val transportMode: String = "ROAD" // ROAD, RAIL, AIR, SHIP
)

data class HsnTaxBreakdown(
    val hsnCode: String,
    val taxableAmount: Double,
    val taxRate: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val igstAmount: Double,
    val totalTax: Double
)

data class Gstr1Summary(
    val period: String,
    val totalB2bInvoices: Int,
    val totalTaxableValue: Double,
    val totalCgst: Double,
    val totalSgst: Double,
    val totalIgst: Double,
    val totalTaxLiability: Double,
    val hsnBreakdowns: List<HsnTaxBreakdown>,
    val ewayBillLinkedCount: Int,
    val filingStatus: String,
    val arn: String?
)

data class Gstr3bSummary(
    val period: String,
    val outwardTaxableValue: Double,
    val outwardIgst: Double,
    val outwardCgst: Double,
    val outwardSgst: Double,
    val eligibleItcIgst: Double,
    val eligibleItcCgst: Double,
    val eligibleItcSgst: Double,
    val netCashIgst: Double,
    val netCashCgst: Double,
    val netCashSgst: Double,
    val totalNetCashPayable: Double,
    val filingStatus: String,
    val arn: String?
)

enum class TallyScreen {
    GATEWAY,
    CREATE_INVOICE,
    INVOICE_LIST,
    EWAY_BILL_DASHBOARD,
    GST_FILING_DASHBOARD,
    LEDGERS,
    COMPANY_SETTINGS
}
