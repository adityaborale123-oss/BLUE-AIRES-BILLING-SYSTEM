package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CustomerLedger
import com.example.data.model.CustomerProfileEntity
import com.example.data.model.IndianStates
import com.example.data.model.StockItem
import com.example.ui.theme.GstInterStateColor
import com.example.ui.theme.GstIntraStateColor
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.TallyAmber
import com.example.ui.theme.TallyNavy
import com.example.util.GstCalculator

@Composable
fun LedgersScreen(
    customers: List<CustomerLedger>,
    customerProfiles: List<CustomerProfileEntity>,
    stockItems: List<StockItem>,
    sellerStateCode: String,
    onCreateCustomer: (String, String, String, String, String, String) -> Unit,
    onCreateCustomerProfile: (String, String, String, String, String, String, String, String, String, String) -> Unit,
    onDeleteCustomerProfile: (Long) -> Unit,
    onCreateStockItem: (String, String, String, Double, Double, Double) -> Unit,
    onSelectProfileForInvoice: ((CustomerProfileEntity) -> Unit)? = null
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Customer Profiles (Auto-fill), 1: Party Ledgers, 2: Stock Items
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var showAddStockDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (activeTab) {
                        0 -> showAddProfileDialog = true
                        1 -> showAddCustomerDialog = true
                        else -> showAddStockDialog = true
                    }
                },
                containerColor = TallyAmber,
                contentColor = TallyNavy,
                modifier = Modifier.testTag("ledgers_fab_add")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Master")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("ledgers_screen")
        ) {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = TallyNavy
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Customer Profiles (${customerProfiles.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Party Ledgers (${customers.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("Stock Items (${stockItems.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }

            when (activeTab) {
                0 -> {
                    // Customer Profiles Tab (Full schema: GSTIN, Billing Address, Contact Details, Auto-Fill)
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFEFF6FF)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.People,
                                        contentDescription = null,
                                        tint = TallyNavy,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Room Customer Profiles for Auto-Filling",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TallyNavy
                                        )
                                        Text(
                                            text = "Profiles store statutory GSTIN, billing address, contact person, and phone for 1-tap invoice auto-fill.",
                                            fontSize = 11.sp,
                                            color = Slate700
                                        )
                                    }
                                }
                            }
                        }

                        items(customerProfiles) { profile ->
                            val isInter = GstCalculator.isInterState(sellerStateCode, profile.stateCode)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = profile.legalName,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            if (profile.tradeName.isNotBlank() && profile.tradeName != profile.legalName) {
                                                Text(
                                                    text = profile.tradeName,
                                                    style = MaterialTheme.typography.bodySmall.copy(color = Slate700)
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (isInter) GstInterStateColor.copy(alpha = 0.12f) else GstIntraStateColor.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = if (isInter) "INTER-STATE (IGST)" else "INTRA-STATE (CGST+SGST)",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (isInter) GstInterStateColor else GstIntraStateColor,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // GSTIN & State
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "GSTIN: ",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Slate800
                                        )
                                        Text(
                                            text = profile.gstin,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = TallyNavy
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "State: ${profile.stateName} (${profile.stateCode})",
                                            fontSize = 11.sp,
                                            color = Slate700
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Billing Address
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = Slate700
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${profile.billingAddress}${if (profile.city.isNotBlank()) ", " + profile.city else ""}${if (profile.pincode.isNotBlank()) " - " + profile.pincode else ""}",
                                            fontSize = 11.sp,
                                            color = Slate700
                                        )
                                    }

                                    // Contact details
                                    if (profile.contactPerson.isNotBlank() || profile.phone.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (profile.contactPerson.isNotBlank()) {
                                                Icon(
                                                    Icons.Default.Person,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = Slate700
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = profile.contactPerson,
                                                    fontSize = 11.sp,
                                                    color = Slate800,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                            }
                                            if (profile.phone.isNotBlank()) {
                                                Icon(
                                                    Icons.Default.Phone,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = Slate700
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = profile.phone,
                                                    fontSize = 11.sp,
                                                    color = Slate700
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = Color(0xFFE2E8F0))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { onDeleteCustomerProfile(profile.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color(0xFFDC2626),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Button(
                                            onClick = { onSelectProfileForInvoice?.invoke(profile) },
                                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp), tint = TallyAmber)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Auto-Fill Invoice", fontSize = 12.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Party Ledgers Tab
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(customers) { cust ->
                            val isInter = GstCalculator.isInterState(sellerStateCode, cust.stateCode)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cust.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (isInter) GstInterStateColor.copy(alpha = 0.12f) else GstIntraStateColor.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = if (isInter) "INTER-STATE (${cust.stateCode})" else "INTRA-STATE (${cust.stateCode})",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (isInter) GstInterStateColor else GstIntraStateColor,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = "GSTIN: ${cust.gstin}", fontSize = 12.sp, color = Slate700)
                                    Text(text = "State: ${cust.stateName} (Code ${cust.stateCode})", fontSize = 12.sp, color = Slate700)
                                    Text(text = "Address: ${cust.address}", fontSize = 12.sp, color = Slate700)
                                    if (cust.phone.isNotBlank()) {
                                        Text(text = "Phone: ${cust.phone}", fontSize = 12.sp, color = Slate700)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Stock Items Tab
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(stockItems) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = TallyAmber.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = "GST ${item.taxRate.toInt()}%",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = TallyNavy,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "HSN/SAC: ${item.hsnCode}", fontSize = 12.sp, color = Slate700)
                                        Text(text = "Unit: ${item.unit}", fontSize = 12.sp, color = Slate700)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Rate: ₹${GstCalculator.formatCurrency(item.unitPrice)} / ${item.unit}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TallyNavy
                                        )
                                        Text(
                                            text = "Stock: ${item.currentStock} ${item.unit}",
                                            fontSize = 12.sp,
                                            color = Slate700
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Dialog to Add Customer Profile ---
    if (showAddProfileDialog) {
        var legalName by remember { mutableStateOf("") }
        var tradeName by remember { mutableStateOf("") }
        var gstin by remember { mutableStateOf("") }
        var stateCode by remember { mutableStateOf(sellerStateCode) }
        var billingAddress by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        var pincode by remember { mutableStateOf("") }
        var contactPerson by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddProfileDialog = false }) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "New Customer Profile",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TallyNavy
                        )
                    )
                    Text(
                        text = "Store customer profile in Room DB for instant invoice auto-fill",
                        fontSize = 11.sp,
                        color = Slate700
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = legalName,
                        onValueChange = { legalName = it },
                        label = { Text("Company Legal Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = tradeName,
                        onValueChange = { tradeName = it },
                        label = { Text("Trade Name (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = gstin,
                        onValueChange = {
                            gstin = it.uppercase()
                            val detected = IndianStates.extractStateCodeFromGstin(it)
                            if (detected.isNotEmpty()) {
                                stateCode = detected
                            }
                        },
                        label = { Text("GSTIN (15 characters) *") },
                        placeholder = { Text("e.g. 27AABCT2390R1ZW") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stateCode,
                            onValueChange = { stateCode = it },
                            label = { Text("State Code (e.g. 27)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = billingAddress,
                        onValueChange = { billingAddress = it },
                        label = { Text("Billing Address *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it },
                        label = { Text("Pincode") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = contactPerson,
                            onValueChange = { contactPerson = it },
                            label = { Text("Contact Person") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(onClick = { showAddProfileDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (legalName.isNotBlank() && gstin.isNotBlank()) {
                                    onCreateCustomerProfile(
                                        legalName,
                                        tradeName,
                                        gstin,
                                        stateCode,
                                        billingAddress,
                                        city,
                                        pincode,
                                        contactPerson,
                                        phone,
                                        email
                                    )
                                    showAddProfileDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy)
                        ) {
                            Text("Save Profile")
                        }
                    }
                }
            }
        }
    }

    // --- Dialog to Add Customer / Party Ledger ---
    if (showAddCustomerDialog) {
        var name by remember { mutableStateOf("") }
        var gstin by remember { mutableStateOf("") }
        var stateCode by remember { mutableStateOf(sellerStateCode) }
        var address by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddCustomerDialog = false }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Add Party Account",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TallyNavy
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Party Name (e.g. Acme Corp)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = gstin,
                        onValueChange = {
                            gstin = it.uppercase()
                            val detected = IndianStates.extractStateCodeFromGstin(it)
                            if (detected.isNotEmpty()) {
                                stateCode = detected
                            }
                        },
                        label = { Text("GSTIN (15 Digits)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = stateCode,
                        onValueChange = { stateCode = it },
                        label = { Text("State Code (e.g. 27 for MH, 24 for GJ)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Billing Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(onClick = { showAddCustomerDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    onCreateCustomer(name, gstin, stateCode, address, phone, email)
                                    showAddCustomerDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy)
                        ) {
                            Text("Save Account")
                        }
                    }
                }
            }
        }
    }

    // --- Dialog to Add Stock Item ---
    if (showAddStockDialog) {
        var name by remember { mutableStateOf("") }
        var hsn by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("PCS") }
        var taxRate by remember { mutableStateOf("18.0") }
        var price by remember { mutableStateOf("") }
        var stock by remember { mutableStateOf("50.0") }

        Dialog(onDismissRequest = { showAddStockDialog = false }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Add Stock Item",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TallyNavy
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name (e.g. Electric Motor 5HP)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hsn,
                            onValueChange = { hsn = it },
                            label = { Text("HSN / SAC Code") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unit (PCS, SET, KG)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("Unit Price (₹)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = taxRate,
                            onValueChange = { taxRate = it },
                            label = { Text("GST Rate %") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(onClick = { showAddStockDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank() && price.toDoubleOrNull() != null) {
                                    onCreateStockItem(
                                        name,
                                        hsn,
                                        unit,
                                        taxRate.toDoubleOrNull() ?: 18.0,
                                        price.toDoubleOrNull() ?: 0.0,
                                        stock.toDoubleOrNull() ?: 0.0
                                    )
                                    showAddStockDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy)
                        ) {
                            Text("Save Item")
                        }
                    }
                }
            }
        }
    }
}
