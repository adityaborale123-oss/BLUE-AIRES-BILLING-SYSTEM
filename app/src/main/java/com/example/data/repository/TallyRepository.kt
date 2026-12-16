package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.InvoiceDao
import com.example.data.model.CompanyProfile
import com.example.data.model.CustomerLedger
import com.example.data.model.CustomerProfileEntity
import com.example.data.model.EwayBillTransportInput
import com.example.data.model.GstFilingRecord
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceWithItems
import com.example.data.model.StockItem
import com.example.util.EwayBillGenerator
import com.example.util.GstFilingAutomator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class TallyRepository(private val dao: InvoiceDao) {

    val companyProfile: Flow<CompanyProfile?> = dao.getCompanyProfile()
    val customers: Flow<List<CustomerLedger>> = dao.getAllCustomers()
    val customerProfiles: Flow<List<CustomerProfileEntity>> = dao.getAllCustomerProfiles()
    val stockItems: Flow<List<StockItem>> = dao.getAllStockItems()
    val invoicesWithItems: Flow<List<InvoiceWithItems>> = dao.getAllInvoicesWithItems()
    val gstFilings: Flow<List<GstFilingRecord>> = dao.getAllGstFilings()

    suspend fun ensureSeeded() {
        val existing = dao.getCompanyProfile().firstOrNull()
        if (existing == null) {
            AppDatabase.seedInitialData(dao)
        }
    }

    suspend fun saveCompanyProfile(company: CompanyProfile) {
        dao.insertOrUpdateCompany(company)
    }

    suspend fun saveCustomerProfile(profile: CustomerProfileEntity): Long {
        return dao.insertCustomerProfile(profile)
    }

    suspend fun findCustomerByGstin(gstin: String): CustomerProfileEntity? {
        return dao.findCustomerByGstin(gstin.trim().uppercase())
    }

    suspend fun deleteCustomerProfile(id: Long) {
        dao.deleteCustomerProfile(id)
    }

    suspend fun updateCustomerLastInvoiced(id: Long) {
        dao.updateCustomerLastInvoiced(id, System.currentTimeMillis())
    }

    suspend fun saveCustomer(customer: CustomerLedger): Long {
        return dao.insertCustomer(customer)
    }

    suspend fun deleteCustomer(id: Long) {
        dao.deleteCustomer(id)
    }

    suspend fun saveStockItem(item: StockItem): Long {
        return dao.insertStockItem(item)
    }

    suspend fun createInvoice(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>
    ): Long {
        return dao.insertInvoiceWithItems(invoice, items)
    }

    suspend fun deleteInvoice(id: Long) {
        dao.deleteInvoice(id)
    }

    suspend fun updatePaymentStatus(id: Long, status: String) {
        dao.updatePaymentStatus(id, status)
    }

    suspend fun generateEwayBill(
        invoiceId: Long,
        transport: EwayBillTransportInput,
        sellerStateCode: String
    ): String {
        val ewbNumber = EwayBillGenerator.generateEwbNumber(sellerStateCode)
        val now = System.currentTimeMillis()
        val validTill = EwayBillGenerator.calculateValidityMillis(transport.distanceKm, now)

        dao.updateEwayBill(
            invoiceId = invoiceId,
            ewbNo = ewbNumber,
            status = "GENERATED",
            date = now,
            validTill = validTill,
            transporterId = transport.transporterId.ifBlank { "27AAACC4455P1Z8" },
            transporterName = transport.transporterName.ifBlank { "Surface Express Cargo" },
            vehicleNumber = transport.vehicleNumber.ifBlank { "MH12AB9090" },
            distanceKm = transport.distanceKm,
            docNo = transport.docNumber.ifBlank { "LR-${(10000..99999).random()}" }
        )
        return ewbNumber
    }

    suspend fun cancelEwayBill(invoiceId: Long) {
        val now = System.currentTimeMillis()
        dao.updateEwayBill(
            invoiceId = invoiceId,
            ewbNo = "",
            status = "CANCELLED",
            date = now,
            validTill = now,
            transporterId = null,
            transporterName = null,
            vehicleNumber = null,
            distanceKm = null,
            docNo = null
        )
    }

    suspend fun automateGstFiling(
        returnType: String,
        period: String,
        invoices: List<InvoiceWithItems>,
        stateCode: String
    ): GstFilingRecord {
        val arn = GstFilingAutomator.generateArn(stateCode)
        val salesInvoices = invoices.filter { it.invoice.voucherType == "SALES" }

        val taxable = salesInvoices.sumOf { it.invoice.subtotal }
        val igst = salesInvoices.sumOf { it.invoice.igstTotal }
        val cgst = salesInvoices.sumOf { it.invoice.cgstTotal }
        val sgst = salesInvoices.sumOf { it.invoice.sgstTotal }
        val itc = if (returnType == "GSTR-3B") 15000.0 else 0.0 // Simulated purchases ITC
        val netPayable = if (returnType == "GSTR-3B") Math.max(0.0, (cgst + sgst + igst) - itc) else (cgst + sgst + igst)

        val record = GstFilingRecord(
            returnType = returnType,
            period = period,
            filingDate = System.currentTimeMillis(),
            status = "FILED",
            arnNumber = arn,
            taxableValue = taxable,
            igstAmount = igst,
            cgstAmount = cgst,
            sgstAmount = sgst,
            itcClaimed = itc,
            netTaxPayable = netPayable,
            invoiceCount = salesInvoices.size
        )
        val id = dao.insertGstFiling(record)
        return record.copy(id = id)
    }
}
