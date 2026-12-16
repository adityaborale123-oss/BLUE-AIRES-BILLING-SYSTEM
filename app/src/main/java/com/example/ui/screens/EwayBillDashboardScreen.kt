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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanyProfile
import com.example.data.model.EwayBillTransportInput
import com.example.data.model.InvoiceWithItems
import com.example.ui.components.TransportDetailsDialog
import com.example.ui.theme.EwayBillBadgeColor
import com.example.ui.theme.GstInterStateColor
import com.example.ui.theme.GstIntraStateColor
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.TallyAmber
import com.example.ui.theme.TallyEmerald
import com.example.ui.theme.TallyNavy
import com.example.util.EwayBillGenerator
import com.example.util.GstCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EwayBillDashboardScreen(
    company: CompanyProfile?,
    invoices: List<InvoiceWithItems>,
    isNicConnected: Boolean,
    onToggleNicConnection: () -> Unit,
    onOpenInvoice: (InvoiceWithItems) -> Unit,
    onGenerateEway: (InvoiceWithItems, EwayBillTransportInput) -> Unit,
    onCancelEway: (Long) -> Unit,
    onViewEwayJson: (String) -> Unit
) {
    val comp = company ?: CompanyProfile()
    val activeEwayBills = invoices.filter { !it.invoice.ewayBillNumber.isNullOrEmpty() && it.invoice.ewayBillStatus == "GENERATED" }
    val pendingEwayBills = invoices.filter { it.invoice.requiresEwayBill && it.invoice.ewayBillNumber.isNullOrEmpty() }

    var selectedTab by remember { mutableStateOf(0) } // 0: Active e-Way Bills, 1: Pending Threshold Invoices
    var invoiceToGenerateEway by remember { mutableStateOf<InvoiceWithItems?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("eway_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // NIC Portal Connectivity Banner
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isNicConnected) Color(0xFF0F2B48) else Color(0xFF3B1212)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(if (isNicConnected) TallyEmerald else Color(0xFFEF4444), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "e-Way Bill India System (ewaybillgst.gov.in)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }

                        Button(
                            onClick = onToggleNicConnection,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isNicConnected) Color(0xFF1E3A5F) else Color(0xFF991B1B)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("nic_test_handshake_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isNicConnected) "Sync NIC" else "Reconnect", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Registered GSTIN: ${comp.gstin}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "Portal User: ${comp.ewayBillUsername} | Client: ${comp.ewayBillClientId}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isNicConnected) Color(0xFF064E3B) else Color(0xFF7F1D1D)
                        ) {
                            Text(
                                text = if (isNicConnected) "API v1.03 ONLINE" else "DISCONNECTED",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isNicConnected) Color(0xFFA7F3D0) else Color(0xFFFECACA),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // Compliance Threshold Explanations (Strict statutory rules)
        item {
            Text(
                text = "STATUTORY E-WAY BILL THRESHOLDS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Slate700,
                    letterSpacing = 1.sp
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Same State Card (₹1 Lakh)
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = GstIntraStateColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "SAME STATE (INTRA)",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GstIntraStateColor,
                                    fontSize = 10.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Threshold: ₹1,00,000",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TallyNavy
                            )
                        )
                        Text(
                            text = "Taxes: CGST (50%) + SGST (50%)\ne-Way Bill generated automatically when bill exceeds ₹1 Lakh.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = Slate700
                            )
                        )
                    }
                }

                // Interstate Card (₹50,000)
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = GstInterStateColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "INTER-STATE (IGST)",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GstInterStateColor,
                                    fontSize = 10.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Threshold: ₹50,000",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TallyNavy
                            )
                        )
                        Text(
                            text = "Taxes: IGST (100%)\ne-Way Bill generated automatically when bill exceeds ₹50,000.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = Slate700
                            )
                        )
                    }
                }
            }
        }

        // Tabs: Active e-Way Bills vs Pending Threshold Breached
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = TallyNavy
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Active e-Way Bills (${activeEwayBills.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pending Action (${pendingEwayBills.size})", fontWeight = FontWeight.Bold)
                            if (pendingEwayBills.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFFDC2626), CircleShape)
                                )
                            }
                        }
                    }
                )
            }
        }

        // Tab Content
        if (selectedTab == 0) {
            if (activeEwayBills.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No active e-Way Bills found",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Slate700)
                        )
                    }
                }
            } else {
                items(activeEwayBills) { itemWithItems ->
                    val inv = itemWithItems.invoice
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("active_eway_item_${inv.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = EwayBillBadgeColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = EwayBillGenerator.formatEwbNumber(inv.ewayBillNumber ?: ""),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TallyNavy
                                        )
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534)
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Invoice: ${inv.invoiceNumber} | Recipient: ${inv.customerName}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "Consignee GSTIN: ${inv.customerGstin} | ${inv.customerStateName} (${inv.customerStateCode})",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = Slate700)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Vehicle: ${inv.vehicleNumber ?: "N/A"}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = "Distance: ${inv.distanceKm ?: 100} km",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = "Value: ₹${GstCalculator.formatCurrency(inv.grandTotal)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TallyNavy
                                    )
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val json = EwayBillGenerator.buildNicJsonPayload(
                                                company = comp,
                                                invoice = inv,
                                                items = itemWithItems.items,
                                                ewbNumber = inv.ewayBillNumber ?: "",
                                                ewbDate = inv.ewayBillDate ?: System.currentTimeMillis(),
                                                validTill = inv.ewayBillValidTill ?: System.currentTimeMillis()
                                            )
                                            onViewEwayJson(json)
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("NIC JSON", fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = { onOpenInvoice(itemWithItems) },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TallyNavy)
                                    ) {
                                        Text("View Slip", fontSize = 11.sp)
                                    }
                                }

                                IconButton(
                                    onClick = { onCancelEway(inv.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Cancel,
                                        contentDescription = "Cancel EWB",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Pending Invoices needing e-Way bill
            if (pendingEwayBills.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TallyEmerald, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "All invoices are compliant! No pending e-Way bills.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            } else {
                items(pendingEwayBills) { invItem ->
                    val inv = invItem.invoice
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = inv.invoiceNumber,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFFEE2E2)
                                ) {
                                    Text(
                                        text = if (inv.isInterState) "INTER-STATE > ₹50k" else "INTRA-STATE > ₹1 Lakh",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFDC2626),
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = inv.customerName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "Total Invoice Value: ₹${GstCalculator.formatCurrency(inv.grandTotal)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TallyNavy
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { invoiceToGenerateEway = invItem },
                                colors = ButtonDefaults.buttonColors(containerColor = EwayBillBadgeColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate e-Way Bill on NIC Portal")
                            }
                        }
                    }
                }
            }
        }
    }

    if (invoiceToGenerateEway != null) {
        TransportDetailsDialog(
            invoice = invoiceToGenerateEway!!.invoice,
            onDismiss = { invoiceToGenerateEway = null },
            onConfirm = { transport ->
                val target = invoiceToGenerateEway!!
                invoiceToGenerateEway = null
                onGenerateEway(target, transport)
            }
        )
    }
}
