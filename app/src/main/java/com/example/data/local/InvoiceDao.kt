package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.CompanyProfile
import com.example.data.model.CustomerLedger
import com.example.data.model.CustomerProfileEntity
import com.example.data.model.GstFilingRecord
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceWithItems
import com.example.data.model.StockItem
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {

    // --- Company Profile ---
    @Query("SELECT * FROM company_profile WHERE id = 1 LIMIT 1")
    fun getCompanyProfile(): Flow<CompanyProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateCompany(company: CompanyProfile)

    // --- Customers / Ledgers ---
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<CustomerLedger>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerLedger): Long

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteCustomer(id: Long)

    // --- Customer Profiles (For Auto-Filling Invoices) ---
    @Query("SELECT * FROM customer_profiles WHERE is_active = 1 ORDER BY last_invoiced_at DESC")
    fun getAllCustomerProfiles(): Flow<List<CustomerProfileEntity>>

    @Query("SELECT * FROM customer_profiles WHERE id = :id LIMIT 1")
    suspend fun getCustomerProfileById(id: Long): CustomerProfileEntity?

    @Query("SELECT * FROM customer_profiles WHERE gstin = :gstin LIMIT 1")
    suspend fun findCustomerByGstin(gstin: String): CustomerProfileEntity?

    @Query("SELECT * FROM customer_profiles WHERE legal_name LIKE '%' || :query || '%' OR trade_name LIKE '%' || :query || '%' OR gstin LIKE '%' || :query || '%' ORDER BY last_invoiced_at DESC LIMIT 20")
    fun searchCustomerProfiles(query: String): Flow<List<CustomerProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerProfile(profile: CustomerProfileEntity): Long

    @Update
    suspend fun updateCustomerProfile(profile: CustomerProfileEntity)

    @Query("UPDATE customer_profiles SET last_invoiced_at = :timestamp WHERE id = :id")
    suspend fun updateCustomerLastInvoiced(id: Long, timestamp: Long)

    @Query("DELETE FROM customer_profiles WHERE id = :id")
    suspend fun deleteCustomerProfile(id: Long)

    // --- Stock Items ---
    @Query("SELECT * FROM stock_items ORDER BY name ASC")
    fun getAllStockItems(): Flow<List<StockItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockItem(item: StockItem): Long

    // --- Invoices & Items ---
    @Transaction
    @Query("SELECT * FROM invoices ORDER BY invoiceDate DESC")
    fun getAllInvoicesWithItems(): Flow<List<InvoiceWithItems>>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :id LIMIT 1")
    suspend fun getInvoiceWithItemsById(id: Long): InvoiceWithItems?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItems(items: List<InvoiceItemEntity>)

    @Transaction
    suspend fun insertInvoiceWithItems(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>
    ): Long {
        val invoiceId = insertInvoice(invoice)
        val itemsWithId = items.map { it.copy(invoiceId = invoiceId) }
        insertInvoiceItems(itemsWithId)
        return invoiceId
    }

    @Query("UPDATE invoices SET ewayBillNumber = :ewbNo, ewayBillStatus = :status, ewayBillDate = :date, ewayBillValidTill = :validTill, transporterId = :transporterId, transporterName = :transporterName, vehicleNumber = :vehicleNumber, distanceKm = :distanceKm, docNumber = :docNo WHERE id = :invoiceId")
    suspend fun updateEwayBill(
        invoiceId: Long,
        ewbNo: String,
        status: String,
        date: Long,
        validTill: Long,
        transporterId: String?,
        transporterName: String?,
        vehicleNumber: String?,
        distanceKm: Int?,
        docNo: String?
    )

    @Query("UPDATE invoices SET paymentStatus = :status WHERE id = :invoiceId")
    suspend fun updatePaymentStatus(invoiceId: Long, status: String)

    @Query("DELETE FROM invoices WHERE id = :invoiceId")
    suspend fun deleteInvoice(invoiceId: Long)

    // --- GST Filings ---
    @Query("SELECT * FROM gst_filing_records ORDER BY id DESC")
    fun getAllGstFilings(): Flow<List<GstFilingRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGstFiling(record: GstFilingRecord): Long

    @Update
    suspend fun updateGstFiling(record: GstFilingRecord)
}
