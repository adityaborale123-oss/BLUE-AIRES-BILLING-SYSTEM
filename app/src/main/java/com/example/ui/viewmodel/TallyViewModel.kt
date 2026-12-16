package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.CompanyProfile
import com.example.data.model.CustomerLedger
import com.example.data.model.CustomerProfileEntity
import com.example.data.model.EwayBillTransportInput
import com.example.data.model.GstFilingRecord
import com.example.data.model.Gstr1Summary
import com.example.data.model.Gstr3bSummary
import com.example.data.model.IndianStates
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceWithItems
import com.example.data.model.StockItem
import com.example.data.model.TallyScreen
import com.example.data.model.TaxComputationResult
import com.example.data.repository.TallyRepository
import com.example.util.EwayBillGenerator
import com.example.util.GstCalculator
import com.example.util.GstFilingAutomator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DraftItem(
    val stockItem: StockItem,
    val quantity: Double,
    val unitPrice: Double,
    val discountPercent: Double = 0.0
)

class TallyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TallyRepository

    init {
        val db = AppDatabase.getInstance(application)
        repository = TallyRepository(db.invoiceDao())
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    // --- Navigation State ---
    private val _currentScreen = MutableStateFlow(TallyScreen.GATEWAY)
    val currentScreen: StateFlow<TallyScreen> = _currentScreen.asStateFlow()

    // --- Message Events ---
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    // --- Database Flows ---
    val companyProfile: StateFlow<CompanyProfile?> = repository.companyProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customers: StateFlow<List<CustomerLedger>> = repository.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerProfiles: StateFlow<List<CustomerProfileEntity>> = repository.customerProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stockItems: StateFlow<List<StockItem>> = repository.stockItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val invoicesWithItems: StateFlow<List<InvoiceWithItems>> = repository.invoicesWithItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gstFilings: StateFlow<List<GstFilingRecord>> = repository.gstFilings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Selected Item for Details / Modal ---
    private val _selectedInvoiceForView = MutableStateFlow<InvoiceWithItems?>(null)
    val selectedInvoiceForView: StateFlow<InvoiceWithItems?> = _selectedInvoiceForView.asStateFlow()

    private val _selectedEwayBillJson = MutableStateFlow<String?>(null)
    val selectedEwayBillJson: StateFlow<String?> = _selectedEwayBillJson.asStateFlow()

    private val _selectedGstJson = MutableStateFlow<String?>(null)
    val selectedGstJson: StateFlow<String?> = _selectedGstJson.asStateFlow()

    // --- e-Way Bill Portal Status Simulation ---
    private val _isNicPortalConnected = MutableStateFlow(true)
    val isNicPortalConnected: StateFlow<Boolean> = _isNicPortalConnected.asStateFlow()

    // --- Active GST Filing Period ---
    private val _activeGstPeriod = MutableStateFlow("OCT-2026")
    val activeGstPeriod: StateFlow<String> = _activeGstPeriod.asStateFlow()

    // --- Invoice Creation State ---
    val draftInvoiceNumber = MutableStateFlow("")
    val draftSelectedCustomer = MutableStateFlow<CustomerLedger?>(null)
    val draftCustomerName = MutableStateFlow("Tata Motors Logistics Ltd")
    val draftCustomerGstin = MutableStateFlow("27AABCT2390R1ZW")
    val draftCustomerStateCode = MutableStateFlow("27")
    val draftCustomerStateName = MutableStateFlow("Maharashtra")
    val draftCustomerAddress = MutableStateFlow("Survey 14/2, Chakan Industrial Phase II, Pune")
    val draftVoucherType = MutableStateFlow("SALES")
    val draftPaymentStatus = MutableStateFlow("UNPAID")
    val draftNotes = MutableStateFlow("Being goods sold on credit against PO")
    val draftItems = MutableStateFlow<List<DraftItem>>(emptyList())

    // e-Way Bill Transport input fields
    val draftTransporterName = MutableStateFlow("VRL Logistics Cargo")
    val draftTransporterId = MutableStateFlow("27AABCV3322Q1ZZ")
    val draftVehicleNumber = MutableStateFlow("MH12AZ4090")
    val draftDistanceKm = MutableStateFlow("150")
    val draftDocNumber = MutableStateFlow("")

    fun navigateTo(screen: TallyScreen) {
        _currentScreen.value = screen
    }

    fun openInvoiceView(invoice: InvoiceWithItems) {
        _selectedInvoiceForView.value = invoice
    }

    fun closeInvoiceView() {
        _selectedInvoiceForView.value = null
    }

    fun showEwayBillJson(json: String) {
        _selectedEwayBillJson.value = json
    }

    fun closeEwayBillJson() {
        _selectedEwayBillJson.value = null
    }

    fun showGstJson(json: String) {
        _selectedGstJson.value = json
    }

    fun closeGstJson() {
        _selectedGstJson.value = null
    }

    fun setGstPeriod(period: String) {
        _activeGstPeriod.value = period
    }

    fun toggleNicPortalConnection() {
        _isNicPortalConnected.value = !_isNicPortalConnected.value
        viewModelScope.launch {
            if (_isNicPortalConnected.value) {
                _userMessage.emit("Connected to NIC e-Way Bill Portal (ewaybillgst.gov.in) - Session Token Active")
            } else {
                _userMessage.emit("e-Way Bill Portal disconnected (Offline Mode)")
            }
        }
    }

    // --- Invoice Draft Methods ---
    fun initNewInvoiceDraft() {
        val nextSeq = (invoicesWithItems.value.size + 104)
        draftInvoiceNumber.value = "INV-2026-00$nextSeq"
        val firstCust = customers.value.firstOrNull()
        if (firstCust != null) {
            selectDraftCustomer(firstCust)
        } else {
            draftCustomerName.value = "Tata Motors Logistics Ltd"
            draftCustomerGstin.value = "27AABCT2390R1ZW"
            draftCustomerStateCode.value = "27"
            draftCustomerStateName.value = "Maharashtra"
            draftCustomerAddress.value = "Survey 14/2, Chakan Industrial Phase II, Pune"
        }
        draftVoucherType.value = "SALES"
        draftPaymentStatus.value = "UNPAID"
        draftNotes.value = "Being goods sold on credit against PO"
        draftItems.value = emptyList()
        draftDocNumber.value = "LR-${(10000..99999).random()}"
        navigateTo(TallyScreen.CREATE_INVOICE)
    }

    fun selectDraftCustomer(customer: CustomerLedger) {
        draftSelectedCustomer.value = customer
        draftCustomerName.value = customer.name
        draftCustomerGstin.value = customer.gstin
        draftCustomerStateCode.value = customer.stateCode
        draftCustomerStateName.value = customer.stateName
        draftCustomerAddress.value = customer.address
    }

    fun onCustomerGstinChanged(newGstin: String) {
        val clean = newGstin.uppercase()
        draftCustomerGstin.value = clean
        val extractedState = IndianStates.extractStateCodeFromGstin(clean)
        if (extractedState.isNotEmpty()) {
            draftCustomerStateCode.value = extractedState
            val stateObj = IndianStates.getStateByCode(extractedState)
            if (stateObj != null) {
                draftCustomerStateName.value = stateObj.name
            }
        }

        // Check if an existing customer profile matches this GSTIN for instant auto-fill
        val matchingProfile = customerProfiles.value.find { it.gstin.equals(clean, ignoreCase = true) }
        if (matchingProfile != null) {
            draftCustomerName.value = matchingProfile.legalName
            draftCustomerAddress.value = matchingProfile.billingAddress
            viewModelScope.launch {
                _userMessage.emit("Auto-filled details for ${matchingProfile.legalName}")
            }
        }
    }

    fun autoFillFromCustomerProfile(profile: CustomerProfileEntity) {
        draftCustomerName.value = profile.legalName
        draftCustomerGstin.value = profile.gstin
        draftCustomerStateCode.value = profile.stateCode
        draftCustomerStateName.value = profile.stateName
        draftCustomerAddress.value = profile.billingAddress
        viewModelScope.launch {
            repository.updateCustomerLastInvoiced(profile.id)
            _userMessage.emit("Auto-filled profile: ${profile.legalName} (GSTIN: ${profile.gstin})")
        }
    }

    fun saveCustomerProfile(
        legalName: String,
        tradeName: String,
        gstin: String,
        stateCode: String,
        billingAddress: String,
        city: String,
        pincode: String,
        contactPerson: String,
        phone: String,
        email: String
    ) {
        val cleanGstin = gstin.trim().uppercase()
        val st = IndianStates.getStateByCode(stateCode)
        val pan = if (cleanGstin.length >= 12) cleanGstin.substring(2, 12) else ""
        viewModelScope.launch {
            repository.saveCustomerProfile(
                CustomerProfileEntity(
                    legalName = legalName.trim(),
                    tradeName = tradeName.trim(),
                    gstin = cleanGstin,
                    pan = pan,
                    stateCode = stateCode,
                    stateName = st?.name ?: "State $stateCode",
                    billingAddress = billingAddress.trim(),
                    city = city.trim(),
                    pincode = pincode.trim(),
                    contactPerson = contactPerson.trim(),
                    phone = phone.trim(),
                    email = email.trim(),
                    gstRegistrationType = "Regular"
                )
            )
            _userMessage.emit("Customer profile saved: $legalName")
        }
    }

    fun deleteCustomerProfile(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomerProfile(id)
            _userMessage.emit("Customer profile removed")
        }
    }

    fun onCustomerNameChanged(newName: String) {
        draftCustomerName.value = newName
    }

    fun onCustomerAddressChanged(newAddress: String) {
        draftCustomerAddress.value = newAddress
    }

    fun onCustomerStateCodeChanged(newStateCode: String) {
        draftCustomerStateCode.value = newStateCode
        val st = IndianStates.getStateByCode(newStateCode)
        if (st != null) {
            draftCustomerStateName.value = st.name
        }
    }

    fun addDraftItem(stockItem: StockItem, qty: Double = 1.0) {
        val existingIndex = draftItems.value.indexOfFirst { it.stockItem.id == stockItem.id }
        if (existingIndex >= 0) {
            val updated = draftItems.value.toMutableList()
            val curr = updated[existingIndex]
            updated[existingIndex] = curr.copy(quantity = curr.quantity + qty)
            draftItems.value = updated
        } else {
            draftItems.value = draftItems.value + DraftItem(
                stockItem = stockItem,
                quantity = qty,
                unitPrice = stockItem.unitPrice
            )
        }
    }

    fun addCustomDraftItem(
        name: String,
        hsnCode: String,
        unit: String = "PCS",
        taxRate: Double = 18.0,
        qty: Double = 1.0,
        rate: Double = 1000.0
    ) {
        val virtualItem = StockItem(
            id = (System.currentTimeMillis() % 1000000) + 1000,
            name = name.ifBlank { "Stock Item" },
            hsnCode = hsnCode.ifBlank { "8471" },
            unit = unit.ifBlank { "PCS" },
            taxRate = taxRate,
            unitPrice = rate,
            currentStock = 100.0
        )
        draftItems.value = draftItems.value + DraftItem(
            stockItem = virtualItem,
            quantity = qty,
            unitPrice = rate
        )
    }

    fun updateDraftItemQty(index: Int, newQty: Double) {
        if (index in draftItems.value.indices) {
            if (newQty <= 0.0) {
                removeDraftItem(index)
            } else {
                val updated = draftItems.value.toMutableList()
                updated[index] = updated[index].copy(quantity = newQty)
                draftItems.value = updated
            }
        }
    }

    fun updateDraftItemRate(index: Int, newRate: Double) {
        if (index in draftItems.value.indices) {
            val updated = draftItems.value.toMutableList()
            updated[index] = updated[index].copy(unitPrice = newRate)
            draftItems.value = updated
        }
    }

    fun updateDraftItemTaxRate(index: Int, newTaxRate: Double) {
        if (index in draftItems.value.indices) {
            val updated = draftItems.value.toMutableList()
            val current = updated[index]
            updated[index] = current.copy(
                stockItem = current.stockItem.copy(taxRate = newTaxRate)
            )
            draftItems.value = updated
        }
    }

    fun removeDraftItem(index: Int) {
        if (index in draftItems.value.indices) {
            val updated = draftItems.value.toMutableList()
            updated.removeAt(index)
            draftItems.value = updated
        }
    }

    fun updateDraftItemDiscount(index: Int, newDiscount: Double) {
        if (index in draftItems.value.indices) {
            val updated = draftItems.value.toMutableList()
            updated[index] = updated[index].copy(discountPercent = newDiscount.coerceIn(0.0, 100.0))
            draftItems.value = updated
        }
    }

    fun updateDraftItemDetails(index: Int, name: String, hsnCode: String, unit: String, taxRate: Double, qty: Double, rate: Double) {
        if (index in draftItems.value.indices) {
            val updated = draftItems.value.toMutableList()
            val curr = updated[index]
            val updatedStockItem = curr.stockItem.copy(
                name = name.ifBlank { curr.stockItem.name },
                hsnCode = hsnCode.ifBlank { curr.stockItem.hsnCode },
                unit = unit.ifBlank { curr.stockItem.unit },
                taxRate = taxRate,
                unitPrice = rate
            )
            updated[index] = curr.copy(
                stockItem = updatedStockItem,
                quantity = qty.coerceAtLeast(0.01),
                unitPrice = rate.coerceAtLeast(0.0)
            )
            draftItems.value = updated
        }
    }

    fun clearAllDraftItems() {
        draftItems.value = emptyList()
    }

    /**
     * Computes the live tax details for the draft based on current seller and customer state.
     */
    fun computeDraftTax(): TaxComputationResult {
        val company = companyProfile.value ?: CompanyProfile()
        val custStateCode = draftCustomerStateCode.value
        val isInterState = custStateCode.isNotEmpty() && GstCalculator.isInterState(company.stateCode, custStateCode)

        val lineItems = draftItems.value.map { draft ->
            val taxable = draft.quantity * draft.unitPrice * (1.0 - (draft.discountPercent / 100.0))
            val (cgst, sgst, igst) = GstCalculator.calculateLineItem(taxable, draft.stockItem.taxRate, isInterState)
            val total = taxable + (if (isInterState) igst else (cgst + sgst))
            InvoiceItemEntity(
                invoiceId = 0L,
                itemId = draft.stockItem.id,
                itemName = draft.stockItem.name,
                hsnCode = draft.stockItem.hsnCode,
                quantity = draft.quantity,
                unit = draft.stockItem.unit,
                unitPrice = draft.unitPrice,
                discountPercent = draft.discountPercent,
                taxRate = draft.stockItem.taxRate,
                taxableAmount = GstCalculator.round2(taxable),
                cgstAmount = cgst,
                sgstAmount = sgst,
                igstAmount = igst,
                totalAmount = GstCalculator.round2(total)
            )
        }

        return GstCalculator.computeInvoiceTax(lineItems, isInterState)
    }

    fun saveDraftInvoice(forceGenerateEway: Boolean = false) {
        val company = companyProfile.value ?: CompanyProfile()
        val custName = draftCustomerName.value.ifBlank { "Cash Customer" }
        val custGstin = draftCustomerGstin.value.ifBlank { "27AAACB2154P1ZV" }
        val custStateCode = draftCustomerStateCode.value.ifBlank { company.stateCode }
        val custStateName = draftCustomerStateName.value.ifBlank { company.stateName }
        val custAddress = draftCustomerAddress.value.ifBlank { "Commercial Address" }

        if (draftItems.value.isEmpty()) {
            viewModelScope.launch { _userMessage.emit("Please add at least one line item in the Particulars table") }
            return
        }

        viewModelScope.launch {
            val isInterState = GstCalculator.isInterState(company.stateCode, custStateCode)
            val taxResult = computeDraftTax()

            val shouldGenerateEway = forceGenerateEway || taxResult.requiresEwayBill
            val ewbNo = if (shouldGenerateEway) EwayBillGenerator.generateEwbNumber(company.stateCode) else null
            val now = System.currentTimeMillis()
            val dist = draftDistanceKm.value.toIntOrNull() ?: 150
            val validTill = if (shouldGenerateEway) EwayBillGenerator.calculateValidityMillis(dist, now) else null

            // Find or associate customer ID
            val customerId = draftSelectedCustomer.value?.id ?: run {
                repository.saveCustomer(
                    CustomerLedger(
                        name = custName,
                        gstin = custGstin,
                        stateCode = custStateCode,
                        stateName = custStateName,
                        address = custAddress,
                        pincode = "400001",
                        phone = "+91 98000 00000",
                        email = "accounts@customer.in"
                    )
                )
            }

            val invoice = InvoiceEntity(
                invoiceNumber = draftInvoiceNumber.value.ifBlank { "INV-${System.currentTimeMillis()}" },
                invoiceDate = now,
                customerId = customerId,
                customerName = custName,
                customerGstin = custGstin,
                customerStateCode = custStateCode,
                customerStateName = custStateName,
                customerAddress = custAddress,
                isInterState = isInterState,
                subtotal = taxResult.taxableSubtotal,
                cgstTotal = taxResult.cgstTotal,
                sgstTotal = taxResult.sgstTotal,
                igstTotal = taxResult.igstTotal,
                grandTotal = taxResult.grandTotal,
                paymentStatus = draftPaymentStatus.value,
                voucherType = draftVoucherType.value,
                notes = draftNotes.value,
                requiresEwayBill = taxResult.requiresEwayBill,
                ewayBillNumber = ewbNo,
                ewayBillStatus = if (shouldGenerateEway) "GENERATED" else "NOT_GENERATED",
                ewayBillDate = if (shouldGenerateEway) now else null,
                ewayBillValidTill = validTill,
                transporterId = if (shouldGenerateEway) draftTransporterId.value else null,
                transporterName = if (shouldGenerateEway) draftTransporterName.value else null,
                vehicleNumber = if (shouldGenerateEway) draftVehicleNumber.value else null,
                distanceKm = if (shouldGenerateEway) dist else null,
                docNumber = if (shouldGenerateEway) draftDocNumber.value else null,
                gstr1Period = activeGstPeriod.value,
                gstr1Filed = false
            )

            val lineItems = draftItems.value.map { draft ->
                val taxable = draft.quantity * draft.unitPrice * (1.0 - (draft.discountPercent / 100.0))
                val (cgst, sgst, igst) = GstCalculator.calculateLineItem(taxable, draft.stockItem.taxRate, isInterState)
                val total = taxable + (if (isInterState) igst else (cgst + sgst))
                InvoiceItemEntity(
                    invoiceId = 0L,
                    itemId = draft.stockItem.id,
                    itemName = draft.stockItem.name,
                    hsnCode = draft.stockItem.hsnCode,
                    quantity = draft.quantity,
                    unit = draft.stockItem.unit,
                    unitPrice = draft.unitPrice,
                    discountPercent = draft.discountPercent,
                    taxRate = draft.stockItem.taxRate,
                    taxableAmount = GstCalculator.round2(taxable),
                    cgstAmount = cgst,
                    sgstAmount = sgst,
                    igstAmount = igst,
                    totalAmount = GstCalculator.round2(total)
                )
            }

            val invId = repository.createInvoice(invoice, lineItems)

            val msg = if (shouldGenerateEway) {
                "Invoice #${invoice.invoiceNumber} saved! e-Way Bill #$ewbNo generated automatically."
            } else {
                "Invoice #${invoice.invoiceNumber} saved successfully."
            }
            _userMessage.emit(msg)
            navigateTo(TallyScreen.INVOICE_LIST)
        }
    }

    // --- e-Way Bill Actions ---
    fun generateEwayBillForInvoice(invoiceWithItems: InvoiceWithItems, transport: EwayBillTransportInput) {
        val company = companyProfile.value ?: CompanyProfile()
        viewModelScope.launch {
            val ewb = repository.generateEwayBill(
                invoiceId = invoiceWithItems.invoice.id,
                transport = transport,
                sellerStateCode = company.stateCode
            )
            _userMessage.emit("e-Way Bill #$ewb successfully generated and linked to NIC portal!")
            // Update open dialog if open
            if (_selectedInvoiceForView.value?.invoice?.id == invoiceWithItems.invoice.id) {
                val updated = repository.invoicesWithItems.stateIn(viewModelScope).value
                    .find { it.invoice.id == invoiceWithItems.invoice.id }
                _selectedInvoiceForView.value = updated
            }
        }
    }

    fun cancelEwayBill(invoiceId: Long) {
        viewModelScope.launch {
            repository.cancelEwayBill(invoiceId)
            _userMessage.emit("e-Way Bill marked as CANCELLED on portal.")
            if (_selectedInvoiceForView.value?.invoice?.id == invoiceId) {
                closeInvoiceView()
            }
        }
    }

    // --- GST Filing Automation ---
    fun automateGstFiling(returnType: String) {
        val company = companyProfile.value ?: CompanyProfile()
        val period = activeGstPeriod.value
        val invoices = invoicesWithItems.value.filter { it.invoice.gstr1Period == period }

        viewModelScope.launch {
            _userMessage.emit("Validating GSTINs & running reconciliation against GST Portal...")
            val record = repository.automateGstFiling(
                returnType = returnType,
                period = period,
                invoices = invoices,
                stateCode = company.stateCode
            )
            _userMessage.emit("$returnType filed successfully! ARN Receipt: ${record.arnNumber}")
        }
    }

    fun updatePaymentStatus(invoiceId: Long, status: String) {
        viewModelScope.launch {
            repository.updatePaymentStatus(invoiceId, status)
            _userMessage.emit("Payment status updated to $status")
            val updated = invoicesWithItems.value.find { it.invoice.id == invoiceId }
            if (_selectedInvoiceForView.value?.invoice?.id == invoiceId && updated != null) {
                _selectedInvoiceForView.value = updated.copy(invoice = updated.invoice.copy(paymentStatus = status))
            }
        }
    }

    fun deleteInvoice(invoiceId: Long) {
        viewModelScope.launch {
            repository.deleteInvoice(invoiceId)
            _userMessage.emit("Voucher/Invoice deleted")
            if (_selectedInvoiceForView.value?.invoice?.id == invoiceId) {
                closeInvoiceView()
            }
        }
    }

    // --- Master / Ledger additions ---
    fun createCustomer(
        name: String,
        gstin: String,
        stateCode: String,
        address: String,
        phone: String,
        email: String
    ) {
        val st = IndianStates.getStateByCode(stateCode)
        viewModelScope.launch {
            repository.saveCustomer(
                CustomerLedger(
                    name = name,
                    gstin = gstin,
                    stateCode = stateCode,
                    stateName = st?.name ?: "State $stateCode",
                    address = address,
                    pincode = "400001",
                    phone = phone,
                    email = email,
                    ledgerType = "DEBTOR"
                )
            )
            _userMessage.emit("Customer Ledger created: $name")
        }
    }

    fun createStockItem(
        name: String,
        hsnCode: String,
        unit: String,
        taxRate: Double,
        price: Double,
        stock: Double
    ) {
        viewModelScope.launch {
            repository.saveStockItem(
                StockItem(
                    name = name,
                    hsnCode = hsnCode,
                    unit = unit,
                    taxRate = taxRate,
                    unitPrice = price,
                    currentStock = stock
                )
            )
            _userMessage.emit("Stock Item created: $name")
        }
    }

    fun updateCompanyProfile(company: CompanyProfile) {
        viewModelScope.launch {
            repository.saveCompanyProfile(company)
            _userMessage.emit("Company profile updated")
        }
    }
}
