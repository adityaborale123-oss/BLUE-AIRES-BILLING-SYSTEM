package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.data.model.GstFilingRecord
import com.example.data.model.Gstr1Summary
import com.example.data.model.Gstr3bSummary
import com.example.data.model.InvoiceWithItems
import com.example.ui.theme.GstInterStateColor
import com.example.ui.theme.GstIntraStateColor
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.TallyAmber
import com.example.ui.theme.TallyEmerald
import com.example.ui.theme.TallyNavy
import com.example.util.GstCalculator
import com.example.util.GstFilingAutomator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GstFilingDashboardScreen(
    company: CompanyProfile?,
    invoices: List<InvoiceWithItems>,
    filings: List<GstFilingRecord>,
    activePeriod: String,
    onSelectPeriod: (String) -> Unit,
    onAutoFile: (String) -> Unit,
    onViewGstJson: (String) -> Unit
) {
    val comp = company ?: CompanyProfile()
    val availablePeriods = listOf("OCT-2026", "SEP-2026", "AUG-2026")
    var activeTab by remember { mutableStateOf(0) } // 0: GSTR-1, 1: GSTR-3B, 2: Filing History & ARNs

    val gstr1FilingRecord = filings.find { it.returnType == "GSTR-1" && it.period == activePeriod }
    val gstr3bFilingRecord = filings.find { it.returnType == "GSTR-3B" && it.period == activePeriod }

    // Period specific invoices
    val periodInvoices = invoices.filter { it.invoice.gstr1Period == activePeriod }

    val gstr1Summary = remember(activePeriod, periodInvoices, gstr1FilingRecord) {
        GstFilingAutomator.compileGstr1(
            period = activePeriod,
            invoices = periodInvoices,
            currentArn = gstr1FilingRecord?.arnNumber,
            status = gstr1FilingRecord?.status ?: "READY_TO_FILE"
        )
    }

    val gstr3bSummary = remember(activePeriod, periodInvoices, gstr3bFilingRecord) {
        val sales = periodInvoices.filter { it.invoice.voucherType == "SALES" }
        val purchases = periodInvoices.filter { it.invoice.voucherType == "PURCHASE" }
        GstFilingAutomator.compileGstr3b(
            period = activePeriod,
            salesInvoices = sales,
            purchaseInvoices = purchases,
            currentArn = gstr3bFilingRecord?.arnNumber,
            status = gstr3bFilingRecord?.status ?: "READY_TO_FILE"
        )
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("gst_filing_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Return Period Selector Row
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "GST RETURN TAX PERIOD (FINANCIAL YEAR 2026-27):",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Slate700
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(availablePeriods) { p ->
                            FilterChip(
                                selected = p == activePeriod,
                                onClick = { onSelectPeriod(p) },
                                label = { Text(p, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
            }
        }

        // Statutory Filing Due Dates Banner
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = TallyNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "COMPLIANCE CALENDAR ($activePeriod)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TallyAmber,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = TallyEmerald, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("GSTN Auto-Sync", color = Color.White, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("GSTR-1 (Outward Supplies)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Due Date: 11th of Month", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(
                                text = if (gstr1FilingRecord?.status == "FILED") "✓ FILED (${gstr1FilingRecord.arnNumber})" else "Status: Ready to file",
                                color = if (gstr1FilingRecord?.status == "FILED") TallyEmerald else TallyAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("GSTR-3B (Summary Return)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Due Date: 20th of Month", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(
                                text = if (gstr3bFilingRecord?.status == "FILED") "✓ FILED (${gstr3bFilingRecord.arnNumber})" else "Status: Ready to file",
                                color = if (gstr3bFilingRecord?.status == "FILED") TallyEmerald else TallyAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Return Navigation Tabs
        item {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = TallyNavy
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("GSTR-1", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("GSTR-3B", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("ARN Tracker (${filings.size})", fontWeight = FontWeight.Bold) }
                )
            }
        }

        // TAB 0: GSTR-1
        if (activeTab == 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("gstr1_summary_card"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "GSTR-1 Outward Supplies",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Auto-compiled from sales vouchers",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Slate700, fontSize = 11.sp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (gstr1Summary.filingStatus == "FILED") Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = gstr1Summary.filingStatus,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (gstr1Summary.filingStatus == "FILED") Color(0xFF166534) else Color(0xFF92400E),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Metric blocks
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GstMetricBlock(
                                modifier = Modifier.weight(1f),
                                label = "Total B2B Bills",
                                value = "${gstr1Summary.totalB2bInvoices}",
                                sub = "${gstr1Summary.ewayBillLinkedCount} with e-Way Bill"
                            )
                            GstMetricBlock(
                                modifier = Modifier.weight(1f),
                                label = "Taxable Turnover",
                                value = "₹${GstCalculator.formatCurrency(gstr1Summary.totalTaxableValue)}",
                                sub = "Net Taxable Base"
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Tax Breakdowns
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(12.dp)
                        ) {
                            Text("Tax Liability Breakdown:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            FilingRow(label = "Central Tax (CGST)", value = "₹${GstCalculator.formatCurrency(gstr1Summary.totalCgst)}", color = GstIntraStateColor)
                            FilingRow(label = "State Tax (SGST)", value = "₹${GstCalculator.formatCurrency(gstr1Summary.totalSgst)}", color = GstIntraStateColor)
                            FilingRow(label = "Integrated Tax (IGST)", value = "₹${GstCalculator.formatCurrency(gstr1Summary.totalIgst)}", color = GstInterStateColor)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            FilingRow(label = "Total Output Tax Liability", value = "₹${GstCalculator.formatCurrency(gstr1Summary.totalTaxLiability)}", isBold = true)
                        }

                        // HSN Summary Section
                        if (gstr1Summary.hsnBreakdowns.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Table 12: HSN Summary of Outward Supplies",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Slate700)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            gstr1Summary.hsnBreakdowns.forEach { hsn ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("HSN: ${hsn.hsnCode}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("Tax Rate: ${hsn.taxRate}%", fontSize = 10.sp, color = Slate700)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Taxable: ₹${GstCalculator.formatCurrency(hsn.taxableAmount)}", fontSize = 11.sp)
                                        Text("Tax: ₹${GstCalculator.formatCurrency(hsn.totalTax)}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Actions
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val json = GstFilingAutomator.buildGstr1JsonPayload(
                                        company = comp,
                                        gstr1Summary = gstr1Summary,
                                        invoices = periodInvoices
                                    )
                                    onViewGstJson(json)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Export JSON", fontSize = 12.sp)
                            }

                            Button(
                                onClick = { onAutoFile("GSTR-1") },
                                colors = ButtonDefaults.buttonColors(containerColor = TallyEmerald),
                                modifier = Modifier.weight(1.2f).testTag("autofile_gstr1_btn")
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (gstr1Summary.filingStatus == "FILED") "Re-File GSTR-1" else "Auto-File GSTR-1", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else if (activeTab == 1) {
            // TAB 1: GSTR-3B
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("gstr3b_summary_card"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "GSTR-3B Monthly Return",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Summary of Output Tax vs Input Tax Credit (ITC)",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Slate700, fontSize = 11.sp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (gstr3bSummary.filingStatus == "FILED") Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = gstr3bSummary.filingStatus,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (gstr3bSummary.filingStatus == "FILED") Color(0xFF166534) else Color(0xFF92400E),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 3.1 Outward Taxable Supplies
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Table 3.1: Outward Taxable Supplies (Tax Liability)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = TallyNavy
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FilingRow(label = "Total Taxable Value", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.outwardTaxableValue)}")
                                FilingRow(label = "IGST Output Liability", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.outwardIgst)}", color = GstInterStateColor)
                                FilingRow(label = "CGST Output Liability", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.outwardCgst)}", color = GstIntraStateColor)
                                FilingRow(label = "SGST Output Liability", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.outwardSgst)}", color = GstIntraStateColor)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 4. Eligible ITC
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF0FDF4),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TallyEmerald.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Table 4: Eligible Input Tax Credit (ITC from Purchases)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = TallyEmerald
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FilingRow(label = "ITC - IGST Claimed", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.eligibleItcIgst)}")
                                FilingRow(label = "ITC - CGST Claimed", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.eligibleItcCgst)}")
                                FilingRow(label = "ITC - SGST Claimed", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.eligibleItcSgst)}")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Net Cash Payable (Table 5)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEF3C7),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TallyAmber.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Table 5 & 6: Net Tax Payable in Cash",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF92400E)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FilingRow(label = "Net IGST Payable", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.netCashIgst)}")
                                FilingRow(label = "Net CGST Payable", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.netCashCgst)}")
                                FilingRow(label = "Net SGST Payable", value = "₹${GstCalculator.formatCurrency(gstr3bSummary.netCashSgst)}")
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                FilingRow(
                                    label = "TOTAL CASH LEDGER PAYMENT",
                                    value = "₹${GstCalculator.formatCurrency(gstr3bSummary.totalNetCashPayable)}",
                                    isBold = true
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { onAutoFile("GSTR-3B") },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy),
                            modifier = Modifier.fillMaxWidth().testTag("autofile_gstr3b_btn")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (gstr3bSummary.filingStatus == "FILED") "Re-File & Offset GSTR-3B" else "Offset & Auto-File GSTR-3B")
                        }
                    }
                }
            }
        } else {
            // TAB 2: ARN History
            if (filings.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No filed returns on record yet", color = Slate700)
                    }
                }
            } else {
                items(filings) { rec ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("arn_record_${rec.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TallyEmerald, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${rec.returnType} (${rec.period})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Text(
                                        text = "FILED",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFF166534),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "ARN: ${rec.arnNumber ?: "N/A"}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TallyNavy)
                            )
                            Text(
                                text = "Filing Date: ${rec.filingDate?.let { dateFormat.format(Date(it)) } ?: "Recent"}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = Slate700)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Taxable: ₹${GstCalculator.formatCurrency(rec.taxableValue)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = "Net Tax Paid: ₹${GstCalculator.formatCurrency(rec.netTaxPayable)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TallyNavy)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GstMetricBlock(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sub: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 11.sp, color = Slate700)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TallyNavy)
            Text(sub, fontSize = 10.sp, color = Slate700)
        }
    }
}

@Composable
fun FilingRow(
    label: String,
    value: String,
    color: Color? = null,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = color ?: MaterialTheme.colorScheme.onSurface
        )
    }
}
