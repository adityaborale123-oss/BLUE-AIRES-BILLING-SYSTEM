package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanyProfile
import com.example.data.model.TallyScreen
import com.example.ui.components.InvoiceReceiptDialog
import com.example.ui.components.JsonPayloadDialog
import com.example.ui.components.TallyAppBar
import com.example.ui.screens.CompanySettingsScreen
import com.example.ui.screens.EwayBillDashboardScreen
import com.example.ui.screens.GatewayScreen
import com.example.ui.screens.GstFilingDashboardScreen
import com.example.ui.screens.InvoiceCreateScreen
import com.example.ui.screens.InvoiceListScreen
import com.example.ui.screens.LedgersScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TallyAmber
import com.example.ui.theme.TallyNavy
import com.example.ui.viewmodel.TallyViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TallyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                TallyPrimeApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun TallyPrimeApp(viewModel: TallyViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val company by viewModel.companyProfile.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val customerProfiles by viewModel.customerProfiles.collectAsState()
    val stockItems by viewModel.stockItems.collectAsState()
    val invoices by viewModel.invoicesWithItems.collectAsState()
    val filings by viewModel.gstFilings.collectAsState()
    val isNicConnected by viewModel.isNicPortalConnected.collectAsState()
    val activeGstPeriod by viewModel.activeGstPeriod.collectAsState()

    val selectedInvoice by viewModel.selectedInvoiceForView.collectAsState()
    val selectedEwayJson by viewModel.selectedEwayBillJson.collectAsState()
    val selectedGstJson by viewModel.selectedGstJson.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Listen to user messages
    LaunchedEffect(Unit) {
        viewModel.userMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Android Back Button handler
    BackHandler(enabled = currentScreen != TallyScreen.GATEWAY) {
        viewModel.navigateTo(TallyScreen.GATEWAY)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TallyAppBar(
                currentScreen = currentScreen,
                company = company,
                isNicConnected = isNicConnected,
                onToggleNic = { viewModel.toggleNicPortalConnection() },
                onNavigateBack = { viewModel.navigateTo(TallyScreen.GATEWAY) },
                onNavigateTo = { viewModel.navigateTo(it) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = TallyNavy,
                modifier = Modifier.testTag("tally_bottom_nav")
            ) {
                NavigationBarItem(
                    selected = currentScreen == TallyScreen.GATEWAY,
                    onClick = { viewModel.navigateTo(TallyScreen.GATEWAY) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Gateway") },
                    label = { Text("Gateway", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TallyAmber,
                        selectedTextColor = TallyAmber,
                        indicatorColor = Color(0xFF1E3A5F),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == TallyScreen.INVOICE_LIST || currentScreen == TallyScreen.CREATE_INVOICE,
                    onClick = { viewModel.navigateTo(TallyScreen.INVOICE_LIST) },
                    icon = { Icon(Icons.Default.Receipt, contentDescription = "Vouchers") },
                    label = { Text("Vouchers", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TallyAmber,
                        selectedTextColor = TallyAmber,
                        indicatorColor = Color(0xFF1E3A5F),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == TallyScreen.EWAY_BILL_DASHBOARD,
                    onClick = { viewModel.navigateTo(TallyScreen.EWAY_BILL_DASHBOARD) },
                    icon = { Icon(Icons.Default.LocalShipping, contentDescription = "e-Way Bill") },
                    label = { Text("e-Way Bill", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TallyAmber,
                        selectedTextColor = TallyAmber,
                        indicatorColor = Color(0xFF1E3A5F),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == TallyScreen.GST_FILING_DASHBOARD,
                    onClick = { viewModel.navigateTo(TallyScreen.GST_FILING_DASHBOARD) },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = "GST Returns") },
                    label = { Text("GST Returns", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TallyAmber,
                        selectedTextColor = TallyAmber,
                        indicatorColor = Color(0xFF1E3A5F),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )

                NavigationBarItem(
                    selected = currentScreen == TallyScreen.LEDGERS,
                    onClick = { viewModel.navigateTo(TallyScreen.LEDGERS) },
                    icon = { Icon(Icons.Default.People, contentDescription = "Masters") },
                    label = { Text("Masters", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TallyAmber,
                        selectedTextColor = TallyAmber,
                        indicatorColor = Color(0xFF1E3A5F),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                TallyScreen.GATEWAY -> {
                    GatewayScreen(
                        company = company,
                        invoices = invoices,
                        onNavigateTo = { viewModel.navigateTo(it) },
                        onOpenInvoice = { viewModel.openInvoiceView(it) },
                        onStartNewInvoice = { viewModel.initNewInvoiceDraft() }
                    )
                }

                TallyScreen.CREATE_INVOICE -> {
                    InvoiceCreateScreen(
                        viewModel = viewModel,
                        company = company,
                        customers = customers,
                        stockItems = stockItems,
                        onSaveSuccess = { viewModel.navigateTo(TallyScreen.INVOICE_LIST) }
                    )
                }

                TallyScreen.INVOICE_LIST -> {
                    InvoiceListScreen(
                        invoices = invoices,
                        company = company,
                        onOpenInvoice = { viewModel.openInvoiceView(it) },
                        onStartNewInvoice = { viewModel.initNewInvoiceDraft() }
                    )
                }

                TallyScreen.EWAY_BILL_DASHBOARD -> {
                    EwayBillDashboardScreen(
                        company = company,
                        invoices = invoices,
                        isNicConnected = isNicConnected,
                        onToggleNicConnection = { viewModel.toggleNicPortalConnection() },
                        onOpenInvoice = { viewModel.openInvoiceView(it) },
                        onGenerateEway = { inv, tr -> viewModel.generateEwayBillForInvoice(inv, tr) },
                        onCancelEway = { viewModel.cancelEwayBill(it) },
                        onViewEwayJson = { viewModel.showEwayBillJson(it) }
                    )
                }

                TallyScreen.GST_FILING_DASHBOARD -> {
                    GstFilingDashboardScreen(
                        company = company,
                        invoices = invoices,
                        filings = filings,
                        activePeriod = activeGstPeriod,
                        onSelectPeriod = { viewModel.setGstPeriod(it) },
                        onAutoFile = { viewModel.automateGstFiling(it) },
                        onViewGstJson = { viewModel.showGstJson(it) }
                    )
                }

                TallyScreen.LEDGERS -> {
                    LedgersScreen(
                        customers = customers,
                        customerProfiles = customerProfiles,
                        stockItems = stockItems,
                        sellerStateCode = company?.stateCode ?: "27",
                        onCreateCustomer = { name, gstin, stateCode, address, phone, email ->
                            viewModel.createCustomer(name, gstin, stateCode, address, phone, email)
                        },
                        onCreateCustomerProfile = { legal, trade, gstin, stateCode, address, city, pincode, contact, phone, email ->
                            viewModel.saveCustomerProfile(legal, trade, gstin, stateCode, address, city, pincode, contact, phone, email)
                        },
                        onDeleteCustomerProfile = { id ->
                            viewModel.deleteCustomerProfile(id)
                        },
                        onCreateStockItem = { name, hsn, unit, rate, price, stock ->
                            viewModel.createStockItem(name, hsn, unit, rate, price, stock)
                        },
                        onSelectProfileForInvoice = { profile ->
                            viewModel.autoFillFromCustomerProfile(profile)
                            viewModel.navigateTo(TallyScreen.CREATE_INVOICE)
                        }
                    )
                }

                TallyScreen.COMPANY_SETTINGS -> {
                    CompanySettingsScreen(
                        company = company,
                        onSaveCompany = {
                            viewModel.updateCompanyProfile(it)
                            viewModel.navigateTo(TallyScreen.GATEWAY)
                        }
                    )
                }
            }

            // Dialog: Printable GST Tax Invoice
            if (selectedInvoice != null) {
                InvoiceReceiptDialog(
                    invoiceWithItems = selectedInvoice!!,
                    company = company,
                    onDismiss = { viewModel.closeInvoiceView() },
                    onGenerateEway = { transport ->
                        viewModel.generateEwayBillForInvoice(selectedInvoice!!, transport)
                    },
                    onViewEwayJson = { json ->
                        viewModel.showEwayBillJson(json)
                    },
                    onTogglePayment = { status ->
                        viewModel.updatePaymentStatus(selectedInvoice!!.invoice.id, status)
                    }
                )
            }

            // Dialog: NIC e-Way Bill JSON Payload Viewer & Exporter
            if (selectedEwayJson != null) {
                JsonPayloadDialog(
                    title = "NIC e-Way Bill JSON (Bulk Upload)",
                    jsonContent = selectedEwayJson!!,
                    onDismiss = { viewModel.closeEwayBillJson() }
                )
            }

            // Dialog: GST GSTR-1 JSON Payload Viewer & Exporter
            if (selectedGstJson != null) {
                JsonPayloadDialog(
                    title = "GSTR-1 Portal Schema JSON",
                    jsonContent = selectedGstJson!!,
                    onDismiss = { viewModel.closeGstJson() }
                )
            }
        }
    }
}
