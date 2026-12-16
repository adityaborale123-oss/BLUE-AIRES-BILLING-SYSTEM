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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanyProfile
import com.example.data.model.InvoiceWithItems
import com.example.ui.theme.EwayBillBadgeColor
import com.example.ui.theme.GstInterStateColor
import com.example.ui.theme.GstIntraStateColor
import com.example.ui.theme.Slate700
import com.example.ui.theme.TallyAmber
import com.example.ui.theme.TallyEmerald
import com.example.ui.theme.TallyNavy
import com.example.util.EwayBillGenerator
import com.example.util.GstCalculator
import com.example.util.InvoicePdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InvoiceListScreen(
    invoices: List<InvoiceWithItems>,
    company: CompanyProfile? = null,
    onOpenInvoice: (InvoiceWithItems) -> Unit,
    onStartNewInvoice: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, INTRA, INTER, EWAY, UNPAID

    val filteredInvoices = invoices.filter { item ->
        val matchesSearch = item.invoice.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                item.invoice.customerName.contains(searchQuery, ignoreCase = true) ||
                item.invoice.customerGstin.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "INTRA" -> !item.invoice.isInterState
            "INTER" -> item.invoice.isInterState
            "EWAY" -> !item.invoice.ewayBillNumber.isNullOrEmpty()
            "UNPAID" -> item.invoice.paymentStatus == "UNPAID"
            else -> true
        }

        matchesSearch && matchesFilter
    }

    val totalAmount = filteredInvoices.sumOf { it.invoice.grandTotal }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onStartNewInvoice,
                containerColor = TallyAmber,
                contentColor = TallyNavy,
                modifier = Modifier.testTag("invoices_fab_create")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Invoice")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("invoice_list_screen")
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by Invoice No, Customer, GSTIN...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("invoice_search_input")
            )

            // Filter Chips Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == "ALL",
                        onClick = { selectedFilter = "ALL" },
                        label = { Text("All (${invoices.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "INTRA",
                        onClick = { selectedFilter = "INTRA" },
                        label = { Text("Intra-State (CGST+SGST)") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "INTER",
                        onClick = { selectedFilter = "INTER" },
                        label = { Text("Inter-State (IGST)") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "EWAY",
                        onClick = { selectedFilter = "EWAY" },
                        label = { Text("With e-Way Bill") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "UNPAID",
                        onClick = { selectedFilter = "UNPAID" },
                        label = { Text("Unpaid Bills") }
                    )
                }
            }

            // Summary Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredInvoices.size} Vouchers Found",
                    style = MaterialTheme.typography.labelSmall.copy(color = Slate700)
                )
                Text(
                    text = "Total: ₹${GstCalculator.formatCurrency(totalAmount)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TallyNavy
                    )
                )
            }

            // Invoices List
            if (filteredInvoices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Receipt,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No invoices match the selected filter",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Slate700)
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredInvoices) { invItem ->
                        val inv = invItem.invoice
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenInvoice(invItem) }
                                .testTag("invoice_item_${inv.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Top row: Number and Date
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = inv.invoiceNumber,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TallyNavy
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (inv.paymentStatus == "PAID") Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                                        ) {
                                            Text(
                                                text = inv.paymentStatus,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (inv.paymentStatus == "PAID") Color(0xFF166534) else Color(0xFF991B1B)
                                                )
                                            )
                                        }
                                    }

                                    Text(
                                        text = dateFormat.format(Date(inv.invoiceDate)),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.sp,
                                            color = Slate700
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Customer row
                                Text(
                                    text = inv.customerName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = "GSTIN: ${inv.customerGstin} | State: ${inv.customerStateName} (${inv.customerStateCode})",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        color = Slate700
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Tax and Totals
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            // Tax type badge
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = if (inv.isInterState) GstInterStateColor.copy(alpha = 0.12f) else GstIntraStateColor.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = if (inv.isInterState) "IGST: ₹${GstCalculator.formatCurrency(inv.igstTotal)}" else "CGST+SGST: ₹${GstCalculator.formatCurrency(inv.cgstTotal + inv.sgstTotal)}",
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (inv.isInterState) GstInterStateColor else GstIntraStateColor
                                                    )
                                                )
                                            }

                                            // e-Way Bill badge
                                            if (!inv.ewayBillNumber.isNullOrEmpty()) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = EwayBillBadgeColor.copy(alpha = 0.12f)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.LocalShipping,
                                                            contentDescription = null,
                                                            tint = EwayBillBadgeColor,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "EWB: ${EwayBillGenerator.formatEwbNumber(inv.ewayBillNumber)}",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = EwayBillBadgeColor
                                                            )
                                                        )
                                                    }
                                                }
                                            } else if (inv.requiresEwayBill) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = Color(0xFFFEE2E2)
                                                ) {
                                                    Text(
                                                        text = "⚠️ EWB Pending",
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFFDC2626)
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = "Taxable: ₹${GstCalculator.formatCurrency(inv.subtotal)}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 11.sp,
                                                color = Slate700
                                            ),
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "₹${GstCalculator.formatCurrency(inv.grandTotal)}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TallyNavy
                                            )
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${invItem.items.size} item(s)",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 10.sp,
                                                    color = Slate700
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            IconButton(
                                                onClick = {
                                                    InvoicePdfExporter.shareInvoicePdf(context, invItem, company)
                                                },
                                                modifier = Modifier.size(24.dp).testTag("list_share_pdf_${inv.id}")
                                            ) {
                                                Icon(
                                                    Icons.Default.PictureAsPdf,
                                                    contentDescription = "PDF Export",
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(16.dp)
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
        }
    }
}
