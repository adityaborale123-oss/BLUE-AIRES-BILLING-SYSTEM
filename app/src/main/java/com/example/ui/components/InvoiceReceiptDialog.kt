package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CompanyProfile
import com.example.data.model.EwayBillTransportInput
import com.example.data.model.InvoiceWithItems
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
import com.example.util.InvoicePdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceReceiptDialog(
    invoiceWithItems: InvoiceWithItems,
    company: CompanyProfile?,
    onDismiss: () -> Unit,
    onGenerateEway: (EwayBillTransportInput) -> Unit,
    onViewEwayJson: (String) -> Unit,
    onTogglePayment: (String) -> Unit
) {
    val context = LocalContext.current
    val inv = invoiceWithItems.invoice
    val items = invoiceWithItems.items
    val comp = company ?: CompanyProfile()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }
    var showTransportPrompt by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 24.dp)
                .testTag("invoice_receipt_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TAX INVOICE",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TallyNavy
                            )
                        )
                        Text(
                            text = "(Issued under Section 31 of CGST Act, 2017)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Slate700,
                                fontSize = 10.sp
                            )
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Quick PDF share icon
                        IconButton(
                            onClick = {
                                InvoicePdfExporter.shareInvoicePdf(context, invoiceWithItems, company)
                            },
                            modifier = Modifier.testTag("share_pdf_header_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share PDF", tint = TallyNavy)
                        }

                        // Quick PDF view icon
                        IconButton(
                            onClick = {
                                InvoicePdfExporter.viewInvoicePdf(context, invoiceWithItems, company)
                            },
                            modifier = Modifier.testTag("view_pdf_header_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "View PDF", tint = Color(0xFFDC2626))
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Supplier & Customer Details Box
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SUPPLIER (FROM):",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TallyNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = comp.companyName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = comp.address,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = "GSTIN: ${comp.gstin}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "State: ${comp.stateName} (Code: ${comp.stateCode})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "INVOICE DETAILS:",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TallyNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Invoice No: ${inv.invoiceNumber}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Date: ${dateFormat.format(Date(inv.invoiceDate))}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = "Place of Supply: ${inv.customerStateName} (${inv.customerStateCode})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = if (inv.isInterState) "Type: INTER-STATE (IGST)" else "Type: INTRA-STATE (CGST+SGST)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (inv.isInterState) GstInterStateColor else GstIntraStateColor
                                    )
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        // Customer Details
                        Column {
                            Text(
                                text = "BILLED TO / RECIPIENT:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TallyNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = inv.customerName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = inv.customerAddress,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                            )
                            Text(
                                text = "GSTIN: ${inv.customerGstin} | State: ${inv.customerStateName} (${inv.customerStateCode})",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // e-Way Bill Banner (if generated)
                if (!inv.ewayBillNumber.isNullOrEmpty() && inv.ewayBillStatus == "GENERATED") {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFF7ED),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EwayBillBadgeColor),
                        modifier = Modifier.fillMaxWidth().testTag("invoice_eway_section")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocalShipping,
                                        contentDescription = "e-Way Bill",
                                        tint = EwayBillBadgeColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "NIC e-WAY BILL GENERATED",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = EwayBillBadgeColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = EwayBillBadgeColor
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "E-Way Bill No: ${EwayBillGenerator.formatEwbNumber(inv.ewayBillNumber)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Vehicle No: ${inv.vehicleNumber ?: "N/A"}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = "Distance: ${inv.distanceKm ?: 100} km",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Doc/LR No: ${inv.docNumber ?: "N/A"}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                                Text(
                                    text = "Valid Till: ${inv.ewayBillValidTill?.let { dateFormat.format(Date(it)) } ?: "Active"}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else if (inv.requiresEwayBill) {
                    // e-Way Bill is required by law but not generated yet
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF2F2),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDC2626)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "e-Way Bill Required",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (inv.isInterState) "Inter-state amount exceeds ₹50,000 threshold" else "Intra-state amount exceeds ₹1,00,000 threshold",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                )
                            }
                            Button(
                                onClick = { showTransportPrompt = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EwayBillBadgeColor),
                                modifier = Modifier.testTag("generate_eway_modal_btn")
                            ) {
                                Text("Generate", fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Line Items Table
                Text(
                    text = "ITEMIZED PARTICULARS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TallyNavy
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                items.forEachIndexed { idx, itm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = "${idx + 1}. ${itm.itemName}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "HSN: ${itm.hsnCode} | ${itm.quantity} ${itm.unit} @ ₹${itm.unitPrice} | GST: ${itm.taxRate}%",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    color = Slate700
                                )
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₹${GstCalculator.formatCurrency(itm.taxableAmount)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (inv.isInterState) "IGST: ₹${GstCalculator.formatCurrency(itm.igstAmount)}" else "C+S: ₹${GstCalculator.formatCurrency(itm.cgstAmount + itm.sgstAmount)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    color = Slate700
                                )
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tax Calculation Total Box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(10.dp)
                ) {
                    ReceiptRow(label = "Total Taxable Value:", value = "₹${GstCalculator.formatCurrency(inv.subtotal)}")
                    if (inv.isInterState) {
                        ReceiptRow(
                            label = "Integrated GST (IGST):",
                            value = "₹${GstCalculator.formatCurrency(inv.igstTotal)}"
                        )
                    } else {
                        ReceiptRow(
                            label = "Central GST (CGST):",
                            value = "₹${GstCalculator.formatCurrency(inv.cgstTotal)}"
                        )
                        ReceiptRow(
                            label = "State GST (SGST):",
                            value = "₹${GstCalculator.formatCurrency(inv.sgstTotal)}"
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    ReceiptRow(
                        label = "GRAND TOTAL (INCL. TAXES):",
                        value = "₹${GstCalculator.formatCurrency(inv.grandTotal)}",
                        isBold = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bank & Payment status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Payment Status:",
                            style = MaterialTheme.typography.labelSmall.copy(color = Slate700)
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (inv.paymentStatus == "PAID") Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                        ) {
                            Text(
                                text = inv.paymentStatus,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (inv.paymentStatus == "PAID") Color(0xFF166534) else Color(0xFF991B1B)
                                )
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val newStat = if (inv.paymentStatus == "PAID") "UNPAID" else "PAID"
                            onTogglePayment(newStat)
                        }
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (inv.paymentStatus == "PAID") "Mark Unpaid" else "Mark Paid", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions Bar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Primary PDF Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                InvoicePdfExporter.shareInvoicePdf(context, invoiceWithItems, company)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TallyNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.2f).testTag("export_pdf_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PDF Document", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                InvoicePdfExporter.viewInvoicePdf(context, invoiceWithItems, company)
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(0.8f).testTag("view_pdf_btn")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("View PDF", fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!inv.ewayBillNumber.isNullOrEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    val json = EwayBillGenerator.buildNicJsonPayload(
                                        company = comp,
                                        invoice = inv,
                                        items = items,
                                        ewbNumber = inv.ewayBillNumber,
                                        ewbDate = inv.ewayBillDate ?: System.currentTimeMillis(),
                                        validTill = inv.ewayBillValidTill ?: System.currentTimeMillis()
                                    )
                                    onViewEwayJson(json)
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("NIC JSON", fontSize = 12.sp)
                            }
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Slate700),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }

    // Modal prompt for Transport info if generating e-Way bill
    if (showTransportPrompt) {
        TransportDetailsDialog(
            invoice = inv,
            onDismiss = { showTransportPrompt = false },
            onConfirm = { transport ->
                showTransportPrompt = false
                onGenerateEway(transport)
            }
        )
    }
}

@Composable
fun TransportDetailsDialog(
    invoice: com.example.data.model.InvoiceEntity,
    onDismiss: () -> Unit,
    onConfirm: (EwayBillTransportInput) -> Unit
) {
    var transporterId by remember { mutableStateOf("27AAACC4455P1Z8") }
    var transporterName by remember { mutableStateOf("VRL Logistics Cargo") }
    var vehicleNumber by remember { mutableStateOf("MH12AZ8899") }
    var distanceKm by remember { mutableStateOf("150") }
    var docNumber by remember { mutableStateOf("LR-${(10000..99999).random()}") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Generate NIC e-Way Bill",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Invoice #${invoice.invoiceNumber} (₹${GstCalculator.formatCurrency(invoice.grandTotal)})",
                    style = MaterialTheme.typography.bodySmall.copy(color = Slate700)
                )

                Spacer(modifier = Modifier.height(12.dp))

                androidx.compose.material3.OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it.uppercase() },
                    label = { Text("Vehicle Number (Part-B)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                androidx.compose.material3.OutlinedTextField(
                    value = distanceKm,
                    onValueChange = { distanceKm = it },
                    label = { Text("Approx Distance (in KM)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                androidx.compose.material3.OutlinedTextField(
                    value = transporterName,
                    onValueChange = { transporterName = it },
                    label = { Text("Transporter Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                androidx.compose.material3.OutlinedTextField(
                    value = transporterId,
                    onValueChange = { transporterId = it.uppercase() },
                    label = { Text("Transporter GSTIN / ID") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onConfirm(
                                EwayBillTransportInput(
                                    transporterId = transporterId,
                                    transporterName = transporterName,
                                    vehicleNumber = vehicleNumber,
                                    distanceKm = distanceKm.toIntOrNull() ?: 100,
                                    docNumber = docNumber
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EwayBillBadgeColor)
                    ) {
                        Text("Submit to NIC")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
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
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                fontSize = if (isBold) 13.sp else 12.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = if (isBold) 13.sp else 12.sp
            )
        )
    }
}
