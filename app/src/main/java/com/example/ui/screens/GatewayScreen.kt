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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanyProfile
import com.example.data.model.InvoiceWithItems
import com.example.data.model.TallyScreen
import com.example.ui.theme.EwayBillBadgeColor
import com.example.ui.theme.GstInterStateColor
import com.example.ui.theme.GstIntraStateColor
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.TallyAmber
import com.example.ui.theme.TallyEmerald
import com.example.ui.theme.TallyNavy
import com.example.util.GstCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GatewayScreen(
    company: CompanyProfile?,
    invoices: List<InvoiceWithItems>,
    onNavigateTo: (TallyScreen) -> Unit,
    onOpenInvoice: (InvoiceWithItems) -> Unit,
    onStartNewInvoice: () -> Unit
) {
    val totalSales = invoices.sumOf { it.invoice.grandTotal }
    val totalTax = invoices.sumOf { it.invoice.cgstTotal + it.invoice.sgstTotal + it.invoice.igstTotal }
    val ewayCount = invoices.count { !it.invoice.ewayBillNumber.isNullOrEmpty() }
    val pendingEwayCount = invoices.count { it.invoice.requiresEwayBill && it.invoice.ewayBillNumber.isNullOrEmpty() }
    val dateFormat = SimpleDateFormat("dd MMM", Locale.US)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("gateway_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Financial Overview Card
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = TallyNavy)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GST COMPLIANCE SUMMARY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TallyAmber,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = "₹${GstCalculator.formatCurrency(totalSales)}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Gross B2B / B2C Turnover",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            )
                        }

                        Button(
                            onClick = onStartNewInvoice,
                            colors = ButtonDefaults.buttonColors(containerColor = TallyAmber),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("gateway_create_invoice_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = TallyNavy)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Bill", color = TallyNavy, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metrics Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricItem(
                            label = "GST Tax Liability",
                            value = "₹${GstCalculator.formatCurrency(totalTax)}",
                            subText = "CGST+SGST+IGST"
                        )
                        MetricItem(
                            label = "Active e-Way Bills",
                            value = "$ewayCount Generated",
                            subText = if (pendingEwayCount > 0) "⚠️ $pendingEwayCount pending" else "100% Compliant",
                            highlightColor = if (pendingEwayCount > 0) TallyAmber else TallyEmerald
                        )
                        MetricItem(
                            label = "Filing Status",
                            value = "GSTR-1 Ready",
                            subText = "Due 11th Oct",
                            highlightColor = TallyEmerald
                        )
                    }
                }
            }
        }

        // Tally Prime Gateway Menu
        item {
            Text(
                text = "BLUE AIRES - GATEWAY OF TALLY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Slate700,
                    letterSpacing = 1.sp
                )
            )
        }

        // Section 1: Transactions & Vouchers
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "VOUCHERS & BILLING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TallyNavy
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    TallyMenuItem(
                        shortcut = "F8",
                        title = "Sales Voucher (Create Tax Invoice)",
                        subtitle = "Auto SGST/CGST or IGST with smart e-Way Bill check",
                        icon = Icons.Default.PointOfSale,
                        iconTint = TallyNavy,
                        onClick = onStartNewInvoice
                    )

                    TallyMenuItem(
                        shortcut = "F9",
                        title = "Daybook & Invoices",
                        subtitle = "Browse all tax invoices, payment statuses, and print receipts",
                        icon = Icons.Default.ReceiptLong,
                        iconTint = Color(0xFF2563EB),
                        badge = "${invoices.size} bills",
                        onClick = { onNavigateTo(TallyScreen.INVOICE_LIST) }
                    )
                }
            }
        }

        // Section 2: Statutory Compliance (e-Way Bill & GST Return Filing)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "STATUTORY & COMPLIANCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TallyNavy
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    TallyMenuItem(
                        shortcut = "EWB",
                        title = "e-Way Bill India System",
                        subtitle = "Thresholds: Intra > ₹1 Lakh | Inter > ₹50k (NIC Portal Sync)",
                        icon = Icons.Default.LocalShipping,
                        iconTint = EwayBillBadgeColor,
                        badge = "$ewayCount Active",
                        onClick = { onNavigateTo(TallyScreen.EWAY_BILL_DASHBOARD) }
                    )

                    TallyMenuItem(
                        shortcut = "GST",
                        title = "GST Filing Automation",
                        subtitle = "GSTR-1, GSTR-3B auto-calculation, ARN generation & JSON export",
                        icon = Icons.Default.Assessment,
                        iconTint = TallyEmerald,
                        badge = "Auto-Filing",
                        onClick = { onNavigateTo(TallyScreen.GST_FILING_DASHBOARD) }
                    )
                }
            }
        }

        // Section 3: Masters
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "MASTERS & LEDGERS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TallyNavy
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    TallyMenuItem(
                        shortcut = "ACC",
                        title = "Accounts & Ledgers",
                        subtitle = "Debtors (Customers), Creditors & State GSTIN profiles",
                        icon = Icons.Default.People,
                        iconTint = Color(0xFF7C3AED),
                        onClick = { onNavigateTo(TallyScreen.LEDGERS) }
                    )

                    TallyMenuItem(
                        shortcut = "STK",
                        title = "Stock & Inventory",
                        subtitle = "Item master, HSN/SAC codes, and tax rate classifications",
                        icon = Icons.Default.Inventory2,
                        iconTint = Color(0xFFD97706),
                        onClick = { onNavigateTo(TallyScreen.LEDGERS) }
                    )
                }
            }
        }

        // Recent Invoices / Daybook Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT DAYBOOK ENTRIES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Slate700,
                        letterSpacing = 1.sp
                    )
                )

                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TallyNavy,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.clickable { onNavigateTo(TallyScreen.INVOICE_LIST) }
                )
            }
        }

        items(invoices.take(4)) { inv ->
            InvoiceCardCompact(
                invoiceWithItems = inv,
                onClick = { onOpenInvoice(inv) }
            )
        }
    }
}

@Composable
fun InvoiceCardCompact(
    invoiceWithItems: InvoiceWithItems,
    onClick: () -> Unit
) {
    val inv = invoiceWithItems.invoice
    val dateFormat = SimpleDateFormat("dd MMM", Locale.US)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.3f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = inv.invoiceNumber,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateFormat.format(Date(inv.invoiceDate)),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = Slate700)
                    )
                }

                Text(
                    text = inv.customerName,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1
                )

                // Tax Badge & Eway bill indicator
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (inv.isInterState) GstInterStateColor.copy(alpha = 0.12f) else GstIntraStateColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = if (inv.isInterState) "IGST (${inv.customerStateCode})" else "CGST+SGST (${inv.customerStateCode})",
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (inv.isInterState) GstInterStateColor else GstIntraStateColor
                            )
                        )
                    }

                    if (!inv.ewayBillNumber.isNullOrEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = EwayBillBadgeColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "e-Way Bill",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EwayBillBadgeColor
                                )
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${GstCalculator.formatCurrency(inv.grandTotal)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TallyNavy
                    )
                )

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (inv.paymentStatus == "PAID") Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = inv.paymentStatus,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (inv.paymentStatus == "PAID") Color(0xFF166534) else Color(0xFF991B1B)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun TallyMenuItem(
    shortcut: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    badge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shortcut key badge like in Tally
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = shortcut,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TallyAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                if (badge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = badge,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = Slate700
                )
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun MetricItem(
    label: String,
    value: String,
    subText: String,
    highlightColor: Color = Color.White
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF94A3B8),
                fontSize = 10.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = highlightColor
            )
        )
        Text(
            text = subText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF64748B),
                fontSize = 9.sp
            )
        )
    }
}
