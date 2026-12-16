package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CompanyProfile
import com.example.data.model.CustomerLedger
import com.example.data.model.IndianStates
import com.example.data.model.StockItem
import com.example.ui.theme.EwayBillBadgeColor
import com.example.ui.theme.GstInterStateColor
import com.example.ui.theme.GstIntraStateColor
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.TallyAmber
import com.example.ui.theme.TallyEmerald
import com.example.ui.theme.TallyNavy
import com.example.ui.viewmodel.DraftItem
import com.example.ui.viewmodel.TallyViewModel
import com.example.util.GstCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InvoiceCreateScreen(
    viewModel: TallyViewModel,
    company: CompanyProfile?,
    customers: List<CustomerLedger>,
    stockItems: List<StockItem>,
    onSaveSuccess: () -> Unit
) {
    val draftInvoiceNumber by viewModel.draftInvoiceNumber.collectAsState()
    val draftCustomerName by viewModel.draftCustomerName.collectAsState()
    val draftCustomerGstin by viewModel.draftCustomerGstin.collectAsState()
    val draftCustomerStateCode by viewModel.draftCustomerStateCode.collectAsState()
    val draftCustomerStateName by viewModel.draftCustomerStateName.collectAsState()
    val draftCustomerAddress by viewModel.draftCustomerAddress.collectAsState()
    val draftItems by viewModel.draftItems.collectAsState()
    val draftNotes by viewModel.draftNotes.collectAsState()
    val customerProfiles by viewModel.customerProfiles.collectAsState()

    // Transport states
    val transporterName by viewModel.draftTransporterName.collectAsState()
    val transporterId by viewModel.draftTransporterId.collectAsState()
    val vehicleNumber by viewModel.draftVehicleNumber.collectAsState()
    val distanceKm by viewModel.draftDistanceKm.collectAsState()
    val docNumber by viewModel.draftDocNumber.collectAsState()

    val comp = company ?: CompanyProfile()
    val taxResult = viewModel.computeDraftTax()

    var customerPickerExpanded by remember { mutableStateOf(false) }
    var stockPickerExpanded by remember { mutableStateOf(false) }
    var statePickerExpanded by remember { mutableStateOf(false) }
    var showCustomItemDialog by remember { mutableStateOf(false) }
    var editingItemIndex by remember { mutableStateOf<Int?>(null) }
    var showClearAllConfirmation by remember { mutableStateOf(false) }
    var showAcceptConfirmation by remember { mutableStateOf(false) }
    var forceEwayOnAccept by remember { mutableStateOf(false) }
    var provideEwayDetailsExpanded by remember { mutableStateOf(taxResult.requiresEwayBill) }

    val currentDateStr = remember {
        SimpleDateFormat("dd-MMM-yyyy | EEEE", Locale.US).format(Date())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
            .testTag("invoice_create_screen"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- 1. TALLY PRIME TOP VOUCHER RIBBON ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = TallyNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gateway of Tally > Accounting Voucher Creation",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TallyAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                        Text(
                            text = currentDateStr,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = TallyAmber
                            ) {
                                Text(
                                    text = "Sales",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = TallyNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "No. $draftInvoiceNumber",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }

                        // Supplier Origin indicator
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF1E3A5F)
                        ) {
                            Text(
                                text = "Supplier: ${comp.stateCode} (${comp.stateName.take(8)})",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF93C5FD),
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // --- 2. PARTY A/C & GSTIN DATA ENTRY PANEL ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "PARTY DETAILS & BUYER GSTIN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TallyNavy,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )

                    // 1-Tap Auto-fill from Customer Profiles
                    if (customerProfiles.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1-Tap Auto-Fill from Customer Profiles:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Slate700,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(customerProfiles) { profile ->
                                val isInter = GstCalculator.isInterState(comp.stateCode, profile.stateCode)
                                val isSelected = draftCustomerGstin.equals(profile.gstin, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) TallyNavy else Color(0xFFF1F5F9),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) TallyAmber else Color(0xFFCBD5E1)
                                    ),
                                    modifier = Modifier
                                        .clickable {
                                            viewModel.autoFillFromCustomerProfile(profile)
                                        }
                                        .testTag("autofill_chip_${profile.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = profile.legalName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else Slate800
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isInter) "IGST (${profile.stateCode})" else "CGST+SGST (${profile.stateCode})",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) TallyAmber else if (isInter) GstInterStateColor else GstIntraStateColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Party Account Name Field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Party A/c Name:",
                            modifier = Modifier.width(110.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Slate800,
                                fontSize = 12.sp
                            )
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = draftCustomerName,
                                onValueChange = { viewModel.onCustomerNameChanged(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tally_party_name_input"),
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                trailingIcon = {
                                    IconButton(onClick = { customerPickerExpanded = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Ledger")
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TallyNavy,
                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                )
                            )

                            // Quick Dropdown of existing Accounts / Ledgers & Profiles
                            DropdownMenu(
                                expanded = customerPickerExpanded,
                                onDismissRequest = { customerPickerExpanded = false }
                            ) {
                                if (customerProfiles.isNotEmpty()) {
                                    Text(
                                        text = "Saved Customer Profiles (Auto-Fill):",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TallyNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    HorizontalDivider()
                                    customerProfiles.forEach { profile ->
                                        val isInter = GstCalculator.isInterState(comp.stateCode, profile.stateCode)
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(profile.legalName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text("GSTIN: ${profile.gstin} | ${profile.stateName} (${profile.stateCode})", fontSize = 11.sp, color = Slate700)
                                                        Text(profile.billingAddress, fontSize = 10.sp, color = Color(0xFF64748B), maxLines = 1)
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = if (isInter) GstInterStateColor.copy(alpha = 0.12f) else GstIntraStateColor.copy(alpha = 0.12f)
                                                    ) {
                                                        Text(
                                                            text = if (isInter) "IGST (${profile.stateCode})" else "CGST+SGST (${profile.stateCode})",
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isInter) GstInterStateColor else GstIntraStateColor
                                                        )
                                                    }
                                                }
                                            },
                                            onClick = {
                                                viewModel.autoFillFromCustomerProfile(profile)
                                                customerPickerExpanded = false
                                            }
                                        )
                                    }
                                    HorizontalDivider()
                                }

                                Text(
                                    text = "List of Ledger Accounts:",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TallyNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                HorizontalDivider()
                                customers.forEach { cust ->
                                    val isInter = GstCalculator.isInterState(comp.stateCode, cust.stateCode)
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("GSTIN: ${cust.gstin} | ${cust.stateName} (${cust.stateCode})", fontSize = 11.sp, color = Slate700)
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = if (isInter) GstInterStateColor.copy(alpha = 0.12f) else GstIntraStateColor.copy(alpha = 0.12f)
                                                ) {
                                                    Text(
                                                        text = if (isInter) "IGST (${cust.stateCode})" else "CGST+SGST (${cust.stateCode})",
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isInter) GstInterStateColor else GstIntraStateColor
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.selectDraftCustomer(cust)
                                            customerPickerExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Customer GSTIN/UIN Field (Live editable, triggers auto-state classification!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GSTIN / UIN:",
                            modifier = Modifier.width(110.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Slate800,
                                fontSize = 12.sp
                            )
                        )

                        OutlinedTextField(
                            value = draftCustomerGstin,
                            onValueChange = { viewModel.onCustomerGstinChanged(it) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tally_customer_gstin_input"),
                            singleLine = true,
                            placeholder = { Text("15-digit GSTIN (e.g. 27AABCT2390R1ZW)") },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (taxResult.isInterState) GstInterStateColor else GstIntraStateColor,
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dedicated Place of Supply (POS) / Buyer State Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Place of Supply:",
                            modifier = Modifier.width(110.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Slate800,
                                fontSize = 12.sp
                            )
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (taxResult.isInterState) GstInterStateColor else GstIntraStateColor
                                ),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { statePickerExpanded = true }
                                    .testTag("pos_state_selector")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = if (taxResult.isInterState) GstInterStateColor else GstIntraStateColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "$draftCustomerStateCode - $draftCustomerStateName",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Slate800
                                            )
                                        )
                                    }
                                    Icon(
                                        Icons.Default.ArrowDropDown,
                                        contentDescription = "Select State",
                                        tint = Slate700
                                    )
                                }
                            }

                            // 38 Indian States & UTs Dropdown
                            DropdownMenu(
                                expanded = statePickerExpanded,
                                onDismissRequest = { statePickerExpanded = false },
                                modifier = Modifier.height(320.dp)
                            ) {
                                Text(
                                    text = "Select Buyer State / Place of Supply:",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TallyNavy
                                    )
                                )
                                HorizontalDivider()
                                IndianStates.STATES.forEach { state ->
                                    val isInter = GstCalculator.isInterState(comp.stateCode, state.code)
                                    val isSelected = draftCustomerStateCode == state.code
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${state.code} - ${state.name}",
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) TallyNavy else Slate800,
                                                    fontSize = 12.sp
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = if (isInter) GstInterStateColor.copy(alpha = 0.1f) else GstIntraStateColor.copy(alpha = 0.1f)
                                                ) {
                                                    Text(
                                                        text = if (isInter) "INTER (IGST)" else "INTRA (CGST+SGST)",
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isInter) GstInterStateColor else GstIntraStateColor
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.onCustomerStateCodeChanged(state.code)
                                            statePickerExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick State Switcher Chips for 1-Tap Inter/Intra Testing
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick State:",
                            modifier = Modifier.width(110.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Slate700,
                                fontSize = 11.sp
                            )
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val quickStates = listOf(
                                Triple(comp.stateCode, comp.stateName, "Intra-State"),
                                Triple("24", "Gujarat", "Inter-State"),
                                Triple("29", "Karnataka", "Inter-State"),
                                Triple("07", "Delhi", "Inter-State"),
                                Triple("33", "Tamil Nadu", "Inter-State")
                            )
                            items(quickStates) { (code, name, type) ->
                                val isSelected = draftCustomerStateCode == code
                                val isInter = GstCalculator.isInterState(comp.stateCode, code)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        if (isInter) GstInterStateColor else GstIntraStateColor
                                    } else Color(0xFFF1F5F9),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color.Transparent else Color(0xFFCBD5E1)
                                    ),
                                    modifier = Modifier
                                        .clickable { viewModel.onCustomerStateCodeChanged(code) }
                                        .testTag("quick_state_chip_$code")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$code $name",
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else Slate800
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isInter) "(IGST)" else "(CGST+SGST)",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color(0xFFE2E8F0) else if (isInter) GstInterStateColor else GstIntraStateColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Comprehensive Automatic GST Tax Classification Banner
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gst_classification_banner"),
                        shape = RoundedCornerShape(6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (taxResult.isInterState) Color(0xFFEFF6FF) else Color(0xFFECFDF5)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (taxResult.isInterState) GstInterStateColor else GstIntraStateColor
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (taxResult.isInterState) Icons.Default.SwapHoriz else Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (taxResult.isInterState) GstInterStateColor else GstIntraStateColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (taxResult.isInterState) "INTER-STATE SUPPLY DETECTED" else "INTRA-STATE SUPPLY DETECTED",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (taxResult.isInterState) GstInterStateColor else GstIntraStateColor,
                                            fontSize = 11.sp
                                        )
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (taxResult.isInterState) GstInterStateColor else GstIntraStateColor
                                ) {
                                    Text(
                                        text = if (taxResult.isInterState) "IGST (100%)" else "CGST (50%) + SGST (50%)",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (taxResult.isInterState)
                                    "Origin: ${comp.stateName} (${comp.stateCode}) ≠ POS: $draftCustomerStateName ($draftCustomerStateCode). Full tax credited to Integrated Goods and Services Tax (IGST)."
                                else
                                    "Origin: ${comp.stateName} (${comp.stateCode}) = POS: $draftCustomerStateName ($draftCustomerStateCode). Tax split equally into Central GST (CGST) and State GST (SGST).",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    color = Slate700,
                                    lineHeight = 14.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // e-Way Bill Requirement Indicator Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (taxResult.isInterState)
                                        "e-Way Bill Rule: Threshold ₹50,000 (Interstate)"
                                    else
                                        "e-Way Bill Rule: Threshold ₹1,00,000 (Intra-state)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Slate800
                                )

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (taxResult.requiresEwayBill) EwayBillBadgeColor else Color(0xFFE2E8F0)
                                ) {
                                    Text(
                                        text = if (taxResult.requiresEwayBill) "e-Way Bill Mandatory" else "Below Threshold",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (taxResult.requiresEwayBill) Color.White else Slate700,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Buyer Dispatch Address
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Buyer Address:",
                            modifier = Modifier.width(110.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Slate800,
                                fontSize = 12.sp
                            )
                        )
                        OutlinedTextField(
                            value = draftCustomerAddress,
                            onValueChange = { viewModel.onCustomerAddressChanged(it) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TallyNavy,
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )
                    }
                }
            }
        }

        // --- 3. THE ICONIC TALLY PRIME ITEM ENTRY GRID TABLE ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("tally_items_grid"),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF94A3B8))
            ) {
                Column {
                    // Tally Grid Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(TallyNavy)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PARTICULARS (INVENTORY / GOODS)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            if (draftItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = TallyAmber
                                ) {
                                    Text(
                                        text = "${draftItems.size} items",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TallyNavy,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                        }

                        if (draftItems.isNotEmpty()) {
                            Text(
                                text = "Clear All",
                                modifier = Modifier
                                    .clickable { showClearAllConfirmation = true }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("clear_all_items_btn"),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFFCA5A5),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    // Empty Table placeholder
                    if (draftItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No item rows in voucher yet.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Slate800
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap '+ Add Custom Line' or select from stock inventory to begin automatic GST calculation.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Slate700,
                                        textAlign = TextAlign.Center,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    } else {
                        // Dynamic Table Rows
                        draftItems.forEachIndexed { index, draftItem ->
                            TallyItemGridRow(
                                index = index,
                                item = draftItem,
                                isInterState = taxResult.isInterState,
                                onUpdateQty = { newQ -> viewModel.updateDraftItemQty(index, newQ) },
                                onUpdateRate = { newR -> viewModel.updateDraftItemRate(index, newR) },
                                onUpdateTaxRate = { newT -> viewModel.updateDraftItemTaxRate(index, newT) },
                                onEditDetails = { editingItemIndex = index },
                                onRemove = { viewModel.removeDraftItem(index) }
                            )
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                        }
                    }

                    // Quick Presets Row for fast entry
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Quick 1-Tap Preset Line Items:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Slate700,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val presets = listOf(
                                Triple("Server IT Hardware", "8471", Pair(45000.0, 18.0)),
                                Triple("Industrial Assembly", "8412", Pair(60000.0, 18.0)),
                                Triple("Automotive Gears", "8708", Pair(32000.0, 28.0)),
                                Triple("Pharma Diagnostic Kit", "3002", Pair(15000.0, 12.0)),
                                Triple("Agri Grains Pack", "1006", Pair(5000.0, 5.0))
                            )
                            items(presets) { (pName, pHsn, pValues) ->
                                val (pRate, pTax) = pValues
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .clickable {
                                            viewModel.addCustomDraftItem(
                                                name = pName,
                                                hsnCode = pHsn,
                                                unit = "PCS",
                                                taxRate = pTax,
                                                qty = 1.0,
                                                rate = pRate
                                            )
                                        }
                                        .testTag("preset_${pHsn}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "+ $pName",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TallyNavy
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = TallyAmber.copy(alpha = 0.3f)
                                        ) {
                                            Text(
                                                text = "${pTax.toInt()}%",
                                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TallyNavy
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Table Action Buttons: "+ Pick from Stock" & "+ Custom Line"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { stockPickerExpanded = true },
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("pick_from_stock_btn")
                        ) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick from Stock Item", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showCustomItemDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_custom_item_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Custom Line", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Stock Items Picker Dropdown
                    DropdownMenu(
                        expanded = stockPickerExpanded,
                        onDismissRequest = { stockPickerExpanded = false }
                    ) {
                        Text(
                            text = "List of Stock Items (Inventory):",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TallyNavy)
                        )
                        HorizontalDivider()
                        stockItems.forEach { stock ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(stock.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("HSN: ${stock.hsnCode} | GST: ${stock.taxRate}%", fontSize = 11.sp, color = Slate700)
                                        }
                                        Text(
                                            "₹${GstCalculator.formatCurrency(stock.unitPrice)} / ${stock.unit}",
                                            fontWeight = FontWeight.Bold,
                                            color = TallyNavy
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.addDraftItem(stock, 1.0)
                                    stockPickerExpanded = false
                                }
                            )
                        }
                    }

                    // --- 4. TALLY ACCOUNTING TAX LEDGERS (BOTTOM OF TABLE) ---
                    HorizontalDivider(thickness = 2.dp, color = TallyNavy)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        // Subtotal line
                        TallyAccountingLedgerRow(
                            ledgerName = "Subtotal (Taxable Value)",
                            amount = "₹${GstCalculator.formatCurrency(taxResult.taxableSubtotal)}"
                        )

                        // Tax Ledger Lines
                        if (taxResult.isInterState) {
                            TallyAccountingLedgerRow(
                                ledgerName = "Output IGST (Interstate Sales)",
                                amount = "₹${GstCalculator.formatCurrency(taxResult.igstTotal)}",
                                color = GstInterStateColor
                            )
                        } else {
                            TallyAccountingLedgerRow(
                                ledgerName = "Output CGST (Central Tax)",
                                amount = "₹${GstCalculator.formatCurrency(taxResult.cgstTotal)}",
                                color = GstIntraStateColor
                            )
                            TallyAccountingLedgerRow(
                                ledgerName = "Output SGST (State Tax)",
                                amount = "₹${GstCalculator.formatCurrency(taxResult.sgstTotal)}",
                                color = GstIntraStateColor
                            )
                        }

                        TallyAccountingLedgerRow(
                            ledgerName = "Round Off A/c",
                            amount = "₹0.00"
                        )

                        HorizontalDivider(thickness = 2.dp, color = TallyNavy, modifier = Modifier.padding(vertical = 4.dp))

                        // Grand Total Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL (Current Balance):",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TallyNavy,
                                    fontSize = 14.sp
                                )
                            )
                            Text(
                                text = "₹${GstCalculator.formatCurrency(taxResult.grandTotal)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TallyNavy,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // --- 5. TALLY "PROVIDE E-WAY BILL DETAILS" PANEL ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("tally_eway_section"),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (taxResult.requiresEwayBill) Color(0xFFFFFBEB) else Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (taxResult.requiresEwayBill) EwayBillBadgeColor else Color(0xFFCBD5E1)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { provideEwayDetailsExpanded = !provideEwayDetailsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = if (taxResult.requiresEwayBill) EwayBillBadgeColor else TallyNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Provide e-Way Bill Details: ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (taxResult.requiresEwayBill) EwayBillBadgeColor else TallyNavy
                            ) {
                                Text(
                                    text = if (taxResult.requiresEwayBill) "YES (MANDATORY)" else "YES (OPTIONAL)",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = Slate800
                        )
                    }

                    // Explanatory Threshold Text
                    Text(
                        text = taxResult.ewayBillReason,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            color = if (taxResult.requiresEwayBill) EwayBillBadgeColor else Slate700
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    AnimatedVisibility(visible = provideEwayDetailsExpanded || taxResult.requiresEwayBill) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = vehicleNumber,
                                    onValueChange = { viewModel.draftVehicleNumber.value = it.uppercase() },
                                    label = { Text("Vehicle No. (Part-B)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.2f).testTag("tally_vehicle_no_input"),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                                )

                                OutlinedTextField(
                                    value = distanceKm,
                                    onValueChange = { viewModel.draftDistanceKm.value = it },
                                    label = { Text("Distance (Km)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = transporterName,
                                    onValueChange = { viewModel.draftTransporterName.value = it },
                                    label = { Text("Transporter Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = transporterId,
                                    onValueChange = { viewModel.draftTransporterId.value = it.uppercase() },
                                    label = { Text("Transporter ID / GSTIN") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = docNumber,
                                onValueChange = { viewModel.draftDocNumber.value = it },
                                label = { Text("Transporter Doc / LR Number") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // --- 6. NARRATION BOX (CLASSIC TALLY PROMPT) ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Narration:",
                        modifier = Modifier.width(80.dp),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Slate800)
                    )
                    OutlinedTextField(
                        value = draftNotes,
                        onValueChange = { viewModel.draftNotes.value = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("Being goods sold on credit against PO") },
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // --- 7. TALLY ACTION BUTTONS ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (taxResult.requiresEwayBill) {
                    Button(
                        onClick = {
                            forceEwayOnAccept = true
                            showAcceptConfirmation = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EwayBillBadgeColor),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("accept_and_generate_eway_btn")
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Accept + e-Way Bill", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = {
                        forceEwayOnAccept = false
                        showAcceptConfirmation = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TallyNavy),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("accept_voucher_btn")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Accept (Ctrl+A)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    // --- DIALOG 1: ADD CUSTOM ITEM ROW (NAME, HSN, QTY, RATE, GST RATE) ---
    if (showCustomItemDialog) {
        var customName by remember { mutableStateOf("") }
        var customHsn by remember { mutableStateOf("8471") }
        var customUnit by remember { mutableStateOf("PCS") }
        var customTaxRate by remember { mutableStateOf(18.0) }
        var customQty by remember { mutableStateOf("1") }
        var customRate by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showCustomItemDialog = false }) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("custom_item_entry_dialog")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Add Stock Item to Voucher",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TallyNavy)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Name of Item / Goods") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_item_name_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customHsn,
                            onValueChange = { customHsn = it },
                            label = { Text("HSN/SAC Code") },
                            modifier = Modifier.weight(1f).testTag("dialog_item_hsn_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = customUnit,
                            onValueChange = { customUnit = it.uppercase() },
                            label = { Text("Unit (PCS/BOX)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customQty,
                            onValueChange = { customQty = it },
                            label = { Text("Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("dialog_item_qty_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = customRate,
                            onValueChange = { customRate = it },
                            label = { Text("Rate (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("dialog_item_rate_input"),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Select GST Tax Rate %:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Slate700)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.0, 5.0, 12.0, 18.0, 28.0).forEach { rate ->
                            val isSel = customTaxRate == rate
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) TallyNavy else Color(0xFFF1F5F9),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) TallyAmber else Color(0xFFCBD5E1)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { customTaxRate = rate }
                            ) {
                                Text(
                                    text = "${rate.toInt()}%",
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else Slate800
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(onClick = { showCustomItemDialog = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val rateVal = customRate.toDoubleOrNull() ?: 0.0
                                val qtyVal = customQty.toDoubleOrNull() ?: 1.0
                                if (customName.isNotBlank() && rateVal > 0.0) {
                                    viewModel.addCustomDraftItem(
                                        name = customName,
                                        hsnCode = customHsn,
                                        unit = customUnit,
                                        taxRate = customTaxRate,
                                        qty = qtyVal,
                                        rate = rateVal
                                    )
                                    showCustomItemDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy),
                            modifier = Modifier.testTag("dialog_insert_item_btn")
                        ) {
                            Text("Insert Row")
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG 2: EDIT EXISTING ITEM ROW DETAILS ---
    if (editingItemIndex != null && editingItemIndex!! in draftItems.indices) {
        val targetIdx = editingItemIndex!!
        val targetItem = draftItems[targetIdx]
        var editName by remember { mutableStateOf(targetItem.stockItem.name) }
        var editHsn by remember { mutableStateOf(targetItem.stockItem.hsnCode) }
        var editUnit by remember { mutableStateOf(targetItem.stockItem.unit) }
        var editTaxRate by remember { mutableStateOf(targetItem.stockItem.taxRate) }
        var editQty by remember { mutableStateOf(targetItem.quantity.toInt().toString()) }
        var editRate by remember { mutableStateOf(targetItem.unitPrice.toString()) }

        Dialog(onDismissRequest = { editingItemIndex = null }) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_item_dialog")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Edit Item Details (#${targetIdx + 1})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TallyNavy)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Name of Item") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editHsn,
                            onValueChange = { editHsn = it },
                            label = { Text("HSN/SAC") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editUnit,
                            onValueChange = { editUnit = it.uppercase() },
                            label = { Text("Unit") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editQty,
                            onValueChange = { editQty = it },
                            label = { Text("Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editRate,
                            onValueChange = { editRate = it },
                            label = { Text("Rate (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "GST Tax Rate %:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Slate700)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.0, 5.0, 12.0, 18.0, 28.0).forEach { rate ->
                            val isSel = editTaxRate == rate
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) TallyNavy else Color(0xFFF1F5F9),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) TallyAmber else Color(0xFFCBD5E1)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { editTaxRate = rate }
                            ) {
                                Text(
                                    text = "${rate.toInt()}%",
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else Slate800
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(onClick = { editingItemIndex = null }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val r = editRate.toDoubleOrNull() ?: targetItem.unitPrice
                                val q = editQty.toDoubleOrNull() ?: targetItem.quantity
                                viewModel.updateDraftItemDetails(
                                    index = targetIdx,
                                    name = editName,
                                    hsnCode = editHsn,
                                    unit = editUnit,
                                    taxRate = editTaxRate,
                                    qty = q,
                                    rate = r
                                )
                                editingItemIndex = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy)
                        ) {
                            Text("Update Item")
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG 3: CLEAR ALL ROWS CONFIRMATION ---
    if (showClearAllConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirmation = false },
            title = { Text("Clear All Items?", fontWeight = FontWeight.Bold, color = TallyNavy) },
            text = { Text("This will remove all item rows from the current voucher draft.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllDraftItems()
                        showClearAllConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearAllConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- DIALOG 4: TALLY PRIME "ACCEPT? YES / NO" CONFIRMATION ---
    if (showAcceptConfirmation) {
        AlertDialog(
            onDismissRequest = { showAcceptConfirmation = false },
            title = {
                Text(
                    text = "Accept?",
                    fontWeight = FontWeight.Bold,
                    color = TallyNavy
                )
            },
            text = {
                Column {
                    Text(
                        text = "Voucher No: $draftInvoiceNumber",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Customer: $draftCustomerName (GSTIN: $draftCustomerGstin)",
                        fontSize = 12.sp,
                        color = Slate700
                    )
                    Text(
                        text = "Grand Total: ₹${GstCalculator.formatCurrency(taxResult.grandTotal)}",
                        fontWeight = FontWeight.Bold,
                        color = TallyNavy,
                        fontSize = 14.sp
                    )
                    if (forceEwayOnAccept || taxResult.requiresEwayBill) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = EwayBillBadgeColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "✓ e-Way Bill will be generated automatically on NIC Portal",
                                color = EwayBillBadgeColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAcceptConfirmation = false
                        viewModel.saveDraftInvoice(forceGenerateEway = forceEwayOnAccept)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TallyNavy)
                ) {
                    Text("Yes (Enter)")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAcceptConfirmation = false }) {
                    Text("No (Esc)")
                }
            }
        )
    }
}

/**
 * Dynamic Row inside the Tally Prime Item Entry Grid
 * Displays interactive quantity (+/- and text input), rate editing,
 * selectable GST rate pills (0, 5, 12, 18, 28%),
 * live line tax split (CGST+SGST or IGST based on state), and row total.
 */
@Composable
fun TallyItemGridRow(
    index: Int,
    item: DraftItem,
    isInterState: Boolean,
    onUpdateQty: (Double) -> Unit,
    onUpdateRate: (Double) -> Unit,
    onUpdateTaxRate: (Double) -> Unit,
    onEditDetails: () -> Unit,
    onRemove: () -> Unit
) {
    val taxableAmount = item.quantity * item.unitPrice * (1.0 - (item.discountPercent / 100.0))
    val (cgst, sgst, igst) = GstCalculator.calculateLineItem(taxableAmount, item.stockItem.taxRate, isInterState)
    val rowTotal = taxableAmount + if (isInterState) igst else (cgst + sgst)

    var isEditingRate by remember { mutableStateOf(false) }
    var tempRateStr by remember { mutableStateOf(item.unitPrice.toString()) }
    var isEditingQty by remember { mutableStateOf(false) }
    var tempQtyStr by remember { mutableStateOf(item.quantity.toInt().toString()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("item_row_$index"),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            // Row 1: Item Name, HSN badge, and action icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = TallyNavy
                    ) {
                        Text(
                            text = "#${index + 1}",
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = item.stockItem.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Slate800,
                                fontSize = 13.sp
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "HSN: ${item.stockItem.hsnCode}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Slate700,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = Color(0xFFE2E8F0)
                            ) {
                                Text(
                                    text = item.stockItem.unit,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Slate800,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditDetails,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit Item Details",
                            tint = Slate700,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("delete_item_row_$index")
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Remove row",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Row 2: Quantity Controls + Rate / Unit Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity with [-] [input] [+]
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Qty:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Slate700,
                            fontSize = 11.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = { onUpdateQty(item.quantity - 1.0) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(14.dp))
                    }

                    if (isEditingQty) {
                        OutlinedTextField(
                            value = tempQtyStr,
                            onValueChange = { tempQtyStr = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            keyboardActions = KeyboardActions(onDone = {
                                tempQtyStr.toDoubleOrNull()?.let { onUpdateQty(it) }
                                isEditingQty = false
                            }),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .width(54.dp)
                                .testTag("item_qty_input_$index")
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier
                                .clickable {
                                    tempQtyStr = item.quantity.toInt().toString()
                                    isEditingQty = true
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${item.quantity.toInt()}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = { onUpdateQty(item.quantity + 1.0) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = item.stockItem.unit,
                        style = MaterialTheme.typography.labelSmall.copy(color = Slate700, fontSize = 10.sp)
                    )
                }

                // Rate / Price (₹)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Rate:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Slate700,
                            fontSize = 11.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    if (isEditingRate) {
                        OutlinedTextField(
                            value = tempRateStr,
                            onValueChange = { tempRateStr = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            keyboardActions = KeyboardActions(onDone = {
                                tempRateStr.toDoubleOrNull()?.let { onUpdateRate(it) }
                                isEditingRate = false
                            }),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                textAlign = TextAlign.End,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .width(80.dp)
                                .testTag("item_rate_input_$index")
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier
                                .clickable {
                                    tempRateStr = item.unitPrice.toString()
                                    isEditingRate = true
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "₹${GstCalculator.formatCurrency(item.unitPrice)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TallyNavy
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Row 3: Selectable GST Tax Rate Chips (0, 5, 12, 18, 28%)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GST %:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Slate700,
                        fontSize = 10.sp
                    ),
                    modifier = Modifier.width(45.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(0.0, 5.0, 12.0, 18.0, 28.0).forEach { rate ->
                        val isSelected = item.stockItem.taxRate == rate
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isSelected) TallyNavy else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) TallyAmber else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUpdateTaxRate(rate) }
                                .testTag("item_${index}_tax_${rate.toInt()}")
                        ) {
                            Text(
                                text = "${rate.toInt()}%",
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 3.dp),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Slate800
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Row 4: Live Line-Item Tax Calculation & Total Sub-bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isInterState) GstInterStateColor.copy(alpha = 0.08f) else GstIntraStateColor.copy(alpha = 0.08f),
                        RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Taxable: ₹${GstCalculator.formatCurrency(taxableAmount)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = Slate700
                        )
                    )
                    Text(
                        text = if (isInterState)
                            "IGST (${item.stockItem.taxRate.toInt()}%): ₹${GstCalculator.formatCurrency(igst)}"
                        else
                            "CGST: ₹${GstCalculator.formatCurrency(cgst)} | SGST: ₹${GstCalculator.formatCurrency(sgst)} (${(item.stockItem.taxRate / 2).toInt()}%)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isInterState) GstInterStateColor else GstIntraStateColor
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Line Total",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = Slate700)
                    )
                    Text(
                        text = "₹${GstCalculator.formatCurrency(rowTotal)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TallyNavy,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun TallyAccountingLedgerRow(
    ledgerName: String,
    amount: String,
    color: Color = Slate800
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = ledgerName,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = color
            )
        )
    }
}
