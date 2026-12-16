package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CompanyProfile
import com.example.data.model.CustomerLedger
import com.example.data.model.CustomerProfileEntity
import com.example.data.model.GstFilingRecord
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.StockItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CompanyProfile::class,
        CustomerLedger::class,
        CustomerProfileEntity::class,
        StockItem::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        GstFilingRecord::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tally_gst_database.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { database ->
                                    seedInitialData(database.invoiceDao())
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedInitialData(dao: InvoiceDao) {
            // 1. Company Profile (Maharashtra - State 27)
            dao.insertOrUpdateCompany(
                CompanyProfile(
                    id = 1L,
                    companyName = "BLUE AIRES ENTERPRISES PVT LTD",
                    tradeName = "Blue Aires Prime Industrial Tech",
                    gstin = "27AAACB2154P1ZV",
                    stateCode = "27",
                    stateName = "Maharashtra",
                    address = "Plot 42, GIDC Tech Park, MIDC Bhosari, Pune",
                    pincode = "411026",
                    phone = "+91 98220 12345",
                    email = "accounts@blueaires.com",
                    bankName = "HDFC Bank Ltd",
                    accountNumber = "50200034981290",
                    ifscCode = "HDFC0001234",
                    ewayBillUsername = "BLUEAIRES_NIC_EWB",
                    ewayBillClientId = "BLUEAIRES_EWB_8890",
                    gstnUsername = "BLUEAIRES_GSTN"
                )
            )

            // 2. Customers / Ledgers
            val c1Id = dao.insertCustomer(
                CustomerLedger(
                    name = "Tata Motors Logistics Ltd",
                    gstin = "27AABCT2390R1ZW",
                    stateCode = "27",
                    stateName = "Maharashtra",
                    address = "Survey 14/2, Chakan Industrial Phase II, Pune",
                    pincode = "410501",
                    phone = "+91 98200 55441",
                    email = "procurement@tatamotors.com",
                    ledgerType = "DEBTOR"
                )
            )

            val c2Id = dao.insertCustomer(
                CustomerLedger(
                    name = "Reliance Solar Industries",
                    gstin = "24AABCR4589H1ZN",
                    stateCode = "24",
                    stateName = "Gujarat",
                    address = "GIDC Estate, Phase IV, Naroda, Ahmedabad",
                    pincode = "382330",
                    phone = "+91 79228 90123",
                    email = "vendor.desk@reliance.com",
                    ledgerType = "DEBTOR"
                )
            )

            val c3Id = dao.insertCustomer(
                CustomerLedger(
                    name = "Pune Auto Spare Hub",
                    gstin = "27AAKFP4321A1ZT",
                    stateCode = "27",
                    stateName = "Maharashtra",
                    address = "Shop 12, Pimpri Market, Pune",
                    pincode = "411018",
                    phone = "+91 97654 32109",
                    email = "puneautospare@gmail.com",
                    ledgerType = "DEBTOR"
                )
            )

            val c4Id = dao.insertCustomer(
                CustomerLedger(
                    name = "Infosys Tech Infrastructure",
                    gstin = "29AAACI1234M1ZX",
                    stateCode = "29",
                    stateName = "Karnataka",
                    address = "Electronics City Phase 1, Hosur Road, Bengaluru",
                    pincode = "560100",
                    phone = "+91 80285 20364",
                    email = "infra.billing@infosys.com",
                    ledgerType = "DEBTOR"
                )
            )

            // Seed Rich Customer Profiles for Instant Auto-Fill
            dao.insertCustomerProfile(
                CustomerProfileEntity(
                    legalName = "Tata Motors Logistics Ltd",
                    tradeName = "Tata Motors Commercial Fleet",
                    gstin = "27AABCT2390R1ZW",
                    pan = "AABCT2390R",
                    stateCode = "27",
                    stateName = "Maharashtra",
                    billingAddress = "Survey 14/2, Chakan Industrial Phase II, Pune",
                    city = "Pune",
                    pincode = "410501",
                    contactPerson = "Rajesh Sharma (Procurement Lead)",
                    phone = "+91 98200 55441",
                    email = "procurement@tatamotors.com",
                    gstRegistrationType = "Regular",
                    bankName = "State Bank of India",
                    accountNumber = "30048199201",
                    ifscCode = "SBIN0001042"
                )
            )

            dao.insertCustomerProfile(
                CustomerProfileEntity(
                    legalName = "Reliance Solar Industries",
                    tradeName = "Reliance Clean Energy Division",
                    gstin = "24AABCR4589H1ZN",
                    pan = "AABCR4589H",
                    stateCode = "24",
                    stateName = "Gujarat",
                    billingAddress = "GIDC Estate, Phase IV, Naroda, Ahmedabad",
                    city = "Ahmedabad",
                    pincode = "382330",
                    contactPerson = "Amit Patel",
                    phone = "+91 79228 90123",
                    email = "vendor.desk@reliance.com",
                    gstRegistrationType = "Regular",
                    bankName = "ICICI Bank Ltd",
                    accountNumber = "001205004123",
                    ifscCode = "ICIC0000012"
                )
            )

            dao.insertCustomerProfile(
                CustomerProfileEntity(
                    legalName = "Pune Auto Spare Hub",
                    tradeName = "Pune Auto Spares & Engineering",
                    gstin = "27AAKFP4321A1ZT",
                    pan = "AAKFP4321A",
                    stateCode = "27",
                    stateName = "Maharashtra",
                    billingAddress = "Shop 12, Pimpri Market, Pune",
                    city = "Pune",
                    pincode = "411018",
                    contactPerson = "Sunil Deshmukh",
                    phone = "+91 97654 32109",
                    email = "puneautospare@gmail.com",
                    gstRegistrationType = "Regular"
                )
            )

            dao.insertCustomerProfile(
                CustomerProfileEntity(
                    legalName = "Infosys Tech Infrastructure",
                    tradeName = "Infosys DC & Facilities",
                    gstin = "29AAACI1234M1ZX",
                    pan = "AAACI1234M",
                    stateCode = "29",
                    stateName = "Karnataka",
                    billingAddress = "Electronics City Phase 1, Hosur Road, Bengaluru",
                    city = "Bengaluru",
                    pincode = "560100",
                    contactPerson = "Kavita Rao",
                    phone = "+91 80285 20364",
                    email = "infra.billing@infosys.com",
                    gstRegistrationType = "Regular"
                )
            )

            // 3. Stock Items
            val item1Id = dao.insertStockItem(
                StockItem(
                    name = "Industrial Automation PLC Kit",
                    hsnCode = "85371000",
                    unit = "SET",
                    taxRate = 18.0,
                    unitPrice = 95000.0,
                    currentStock = 25.0,
                    description = "Programmable logic controller with digital I/O expansion"
                )
            )

            val item2Id = dao.insertStockItem(
                StockItem(
                    name = "Server Rack Cabinet 42U",
                    hsnCode = "84718000",
                    unit = "PCS",
                    taxRate = 18.0,
                    unitPrice = 65000.0,
                    currentStock = 18.0,
                    description = "Standard 19-inch 42U datacenter server rack"
                )
            )

            val item3Id = dao.insertStockItem(
                StockItem(
                    name = "Industrial Servo Motor 15KW",
                    hsnCode = "85015210",
                    unit = "PCS",
                    taxRate = 18.0,
                    unitPrice = 48000.0,
                    currentStock = 40.0,
                    description = "Three phase AC industrial high precision servo motor"
                )
            )

            val item4Id = dao.insertStockItem(
                StockItem(
                    name = "High-Speed CNC Milling Bit Set",
                    hsnCode = "82077090",
                    unit = "BOX",
                    taxRate = 18.0,
                    unitPrice = 4500.0,
                    currentStock = 120.0,
                    description = "Tungsten carbide end mills for CNC precision work"
                )
            )

            // 4. Sample Invoice 1: Intra-state over 1 Lakh (Exceeds ₹1,00,000 -> e-Way bill generated!)
            // Item: 2 units of PLC Kit = 1,90,000 + 9% CGST (17,100) + 9% SGST (17,100) = 2,24,200
            val inv1 = InvoiceEntity(
                invoiceNumber = "INV-2026-00101",
                invoiceDate = System.currentTimeMillis() - (86400000L * 3),
                customerId = c1Id,
                customerName = "Tata Motors Logistics Ltd",
                customerGstin = "27AABCT2390R1ZW",
                customerStateCode = "27",
                customerStateName = "Maharashtra",
                customerAddress = "Survey 14/2, Chakan Industrial Phase II, Pune",
                isInterState = false,
                subtotal = 190000.0,
                cgstTotal = 17100.0,
                sgstTotal = 17100.0,
                igstTotal = 0.0,
                grandTotal = 224200.0,
                paymentStatus = "PAID",
                voucherType = "SALES",
                notes = "Machinery delivery for plant assembly line expansion",
                requiresEwayBill = true,
                ewayBillNumber = "271089456123",
                ewayBillStatus = "GENERATED",
                ewayBillDate = System.currentTimeMillis() - (86400000L * 3),
                ewayBillValidTill = System.currentTimeMillis() + (86400000L * 2),
                transporterId = "27AAACC4455P1Z8",
                transporterName = "BlueDart Express Surface",
                vehicleNumber = "MH14AZ8899",
                distanceKm = 145,
                docNumber = "LR-99881",
                gstr1Period = "OCT-2026",
                gstr1Filed = false
            )

            val inv1Items = listOf(
                InvoiceItemEntity(
                    invoiceId = 0L,
                    itemId = item1Id,
                    itemName = "Industrial Automation PLC Kit",
                    hsnCode = "85371000",
                    quantity = 2.0,
                    unit = "SET",
                    unitPrice = 95000.0,
                    discountPercent = 0.0,
                    taxRate = 18.0,
                    taxableAmount = 190000.0,
                    cgstAmount = 17100.0,
                    sgstAmount = 17100.0,
                    igstAmount = 0.0,
                    totalAmount = 224200.0
                )
            )
            dao.insertInvoiceWithItems(inv1, inv1Items)

            // 5. Sample Invoice 2: Inter-state over 50,000 (Exceeds ₹50,000 -> e-Way bill generated!)
            // Item: 1 unit Server Rack = 65,000 + 18% IGST (11,700) = 76,700
            val inv2 = InvoiceEntity(
                invoiceNumber = "INV-2026-00102",
                invoiceDate = System.currentTimeMillis() - (86400000L * 2),
                customerId = c2Id,
                customerName = "Reliance Solar Industries",
                customerGstin = "24AABCR4589H1ZN",
                customerStateCode = "24",
                customerStateName = "Gujarat",
                customerAddress = "GIDC Estate, Phase IV, Naroda, Ahmedabad",
                isInterState = true,
                subtotal = 65000.0,
                cgstTotal = 0.0,
                sgstTotal = 0.0,
                igstTotal = 11700.0,
                grandTotal = 76700.0,
                paymentStatus = "UNPAID",
                voucherType = "SALES",
                notes = "Interstate dispatch to Ahmedabad facility",
                requiresEwayBill = true,
                ewayBillNumber = "241087114920",
                ewayBillStatus = "GENERATED",
                ewayBillDate = System.currentTimeMillis() - (86400000L * 2),
                ewayBillValidTill = System.currentTimeMillis() + (86400000L * 4),
                transporterId = "24AABCV3322Q1ZZ",
                transporterName = "VRL Logistics Fleet",
                vehicleNumber = "GJ01XY4455",
                distanceKm = 660,
                docNumber = "VRL-778841",
                gstr1Period = "OCT-2026",
                gstr1Filed = false
            )

            val inv2Items = listOf(
                InvoiceItemEntity(
                    invoiceId = 0L,
                    itemId = item2Id,
                    itemName = "Server Rack Cabinet 42U",
                    hsnCode = "84718000",
                    quantity = 1.0,
                    unit = "PCS",
                    unitPrice = 65000.0,
                    discountPercent = 0.0,
                    taxRate = 18.0,
                    taxableAmount = 65000.0,
                    cgstAmount = 0.0,
                    sgstAmount = 0.0,
                    igstAmount = 11700.0,
                    totalAmount = 76700.0
                )
            )
            dao.insertInvoiceWithItems(inv2, inv2Items)

            // 6. Sample Invoice 3: Intra-state under 1 Lakh (3x CNC bit = 13,500 + 18% CGST/SGST = 15,930, e-Way bill optional/not generated)
            val inv3 = InvoiceEntity(
                invoiceNumber = "INV-2026-00103",
                invoiceDate = System.currentTimeMillis() - 86400000L,
                customerId = c3Id,
                customerName = "Pune Auto Spare Hub",
                customerGstin = "27AAKFP4321A1ZT",
                customerStateCode = "27",
                customerStateName = "Maharashtra",
                customerAddress = "Shop 12, Pimpri Market, Pune",
                isInterState = false,
                subtotal = 13500.0,
                cgstTotal = 1215.0,
                sgstTotal = 1215.0,
                igstTotal = 0.0,
                grandTotal = 15930.0,
                paymentStatus = "PAID",
                voucherType = "SALES",
                notes = "Local store supply",
                requiresEwayBill = false,
                ewayBillNumber = null,
                ewayBillStatus = "NOT_GENERATED",
                gstr1Period = "OCT-2026",
                gstr1Filed = false
            )

            val inv3Items = listOf(
                InvoiceItemEntity(
                    invoiceId = 0L,
                    itemId = item4Id,
                    itemName = "High-Speed CNC Milling Bit Set",
                    hsnCode = "82077090",
                    quantity = 3.0,
                    unit = "BOX",
                    unitPrice = 4500.0,
                    discountPercent = 0.0,
                    taxRate = 18.0,
                    taxableAmount = 13500.0,
                    cgstAmount = 1215.0,
                    sgstAmount = 1215.0,
                    igstAmount = 0.0,
                    totalAmount = 15930.0
                )
            )
            dao.insertInvoiceWithItems(inv3, inv3Items)

            // 7. Initial Gst Filing records
            dao.insertGstFiling(
                GstFilingRecord(
                    returnType = "GSTR-1",
                    period = "SEP-2026",
                    filingDate = System.currentTimeMillis() - (86400000L * 25),
                    status = "FILED",
                    arnNumber = "AA2709260012845",
                    taxableValue = 485000.0,
                    igstAmount = 34500.0,
                    cgstAmount = 26400.0,
                    sgstAmount = 26400.0,
                    netTaxPayable = 87300.0,
                    invoiceCount = 8
                )
            )

            dao.insertGstFiling(
                GstFilingRecord(
                    returnType = "GSTR-3B",
                    period = "SEP-2026",
                    filingDate = System.currentTimeMillis() - (86400000L * 20),
                    status = "FILED",
                    arnNumber = "AA2709260098411",
                    taxableValue = 485000.0,
                    igstAmount = 34500.0,
                    cgstAmount = 26400.0,
                    sgstAmount = 26400.0,
                    itcClaimed = 45000.0,
                    netTaxPayable = 42300.0,
                    invoiceCount = 8
                )
            )
        }
    }
}
