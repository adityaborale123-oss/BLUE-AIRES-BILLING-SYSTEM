package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "company_profile")
data class CompanyProfile(
    @PrimaryKey val id: Long = 1L,
    val companyName: String = "BLUE AIRES ENTERPRISES PVT LTD",
    val tradeName: String = "Blue Aires Prime GST Tech",
    val gstin: String = "27AAACB2154P1ZV", // Maharashtra (Code 27)
    val stateCode: String = "27",
    val stateName: String = "Maharashtra",
    val address: String = "Plot 42, GIDC Tech Park, MIDC Bhosari, Pune",
    val pincode: String = "411026",
    val phone: String = "+91 98220 12345",
    val email: String = "accounts@blueaires.com",
    val bankName: String = "HDFC Bank Ltd",
    val accountNumber: String = "50200034981290",
    val ifscCode: String = "HDFC0001234",
    val ewayBillUsername: String = "BLUEAIRES_NIC_EWB",
    val ewayBillClientId: String = "BLUEAIRES_EWB_8890",
    val gstnUsername: String = "BLUEAIRES_GSTN"
)

@Entity(tableName = "customers")
data class CustomerLedger(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val gstin: String,
    val stateCode: String,
    val stateName: String,
    val address: String,
    val pincode: String,
    val phone: String,
    val email: String,
    val ledgerType: String = "DEBTOR" // DEBTOR (Customer) or CREDITOR (Supplier)
)

@Entity(tableName = "stock_items")
data class StockItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val hsnCode: String,
    val unit: String = "PCS",
    val taxRate: Double = 18.0,
    val unitPrice: Double,
    val currentStock: Double = 100.0,
    val description: String = ""
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val invoiceNumber: String,
    val invoiceDate: Long = System.currentTimeMillis(),
    val customerId: Long,
    val customerName: String,
    val customerGstin: String,
    val customerStateCode: String,
    val customerStateName: String,
    val customerAddress: String,
    val isInterState: Boolean,
    val subtotal: Double, // Taxable amount
    val cgstTotal: Double,
    val sgstTotal: Double,
    val igstTotal: Double,
    val grandTotal: Double,
    val paymentStatus: String = "UNPAID", // PAID, UNPAID, PARTIAL
    val voucherType: String = "SALES", // SALES, PURCHASE
    val notes: String = "",
    val requiresEwayBill: Boolean,
    val ewayBillNumber: String? = null,
    val ewayBillStatus: String = "NOT_GENERATED", // NOT_GENERATED, GENERATED, CANCELLED
    val ewayBillDate: Long? = null,
    val ewayBillValidTill: Long? = null,
    val transporterId: String? = null,
    val transporterName: String? = null,
    val vehicleNumber: String? = null,
    val distanceKm: Int? = null,
    val docNumber: String? = null,
    val gstr1Period: String = "OCT-2026",
    val gstr1Filed: Boolean = false
)

@Entity(
    tableName = "invoice_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["invoiceId"])]
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val invoiceId: Long,
    val itemId: Long,
    val itemName: String,
    val hsnCode: String,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val discountPercent: Double = 0.0,
    val taxRate: Double,
    val taxableAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val igstAmount: Double,
    val totalAmount: Double
)

@Entity(tableName = "gst_filing_records")
data class GstFilingRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val returnType: String, // GSTR-1, GSTR-3B
    val period: String, // e.g., OCT-2026, SEP-2026
    val filingDate: Long? = null,
    val status: String = "READY_TO_FILE", // FILED, READY_TO_FILE, PENDING
    val arnNumber: String? = null,
    val taxableValue: Double = 0.0,
    val igstAmount: Double = 0.0,
    val cgstAmount: Double = 0.0,
    val sgstAmount: Double = 0.0,
    val itcClaimed: Double = 0.0,
    val netTaxPayable: Double = 0.0,
    val invoiceCount: Int = 0
)
