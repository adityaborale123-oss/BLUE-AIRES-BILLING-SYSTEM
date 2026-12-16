package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TaxComputationResult
import com.example.ui.theme.EwayBillBadgeColor
import com.example.ui.theme.GstInterStateColor
import com.example.ui.theme.GstIntraStateColor
import com.example.ui.theme.Slate700
import com.example.ui.theme.TallyEmerald
import com.example.util.GstCalculator

@Composable
fun GstCalculationCard(
    taxResult: TaxComputationResult,
    sellerState: String,
    buyerState: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("gst_calculation_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Header: Transaction Classification Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GST Tax Calculation",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )

                if (taxResult.isInterState) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GstInterStateColor.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GstInterStateColor)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(GstInterStateColor, shape = RoundedCornerShape(3.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "INTER-STATE (IGST)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GstInterStateColor,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GstIntraStateColor.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GstIntraStateColor)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(GstIntraStateColor, shape = RoundedCornerShape(3.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "INTRA-STATE (CGST + SGST)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GstIntraStateColor,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // State origin and place of supply
            Text(
                text = "Supplier ($sellerState) ➔ Recipient ($buyerState)",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Slate700,
                    fontSize = 12.sp
                ),
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            // Tax Breakdown Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            ) {
                TaxRow(label = "Taxable Subtotal", value = "₹${GstCalculator.formatCurrency(taxResult.taxableSubtotal)}")

                if (taxResult.isInterState) {
                    TaxRow(
                        label = "Integrated GST (IGST)",
                        value = "₹${GstCalculator.formatCurrency(taxResult.igstTotal)}",
                        highlightColor = GstInterStateColor
                    )
                } else {
                    TaxRow(
                        label = "Central GST (CGST)",
                        value = "₹${GstCalculator.formatCurrency(taxResult.cgstTotal)}",
                        highlightColor = GstIntraStateColor
                    )
                    TaxRow(
                        label = "State GST (SGST)",
                        value = "₹${GstCalculator.formatCurrency(taxResult.sgstTotal)}",
                        highlightColor = GstIntraStateColor
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                TaxRow(
                    label = "Total Invoice Amount",
                    value = "₹${GstCalculator.formatCurrency(taxResult.grandTotal)}",
                    isBold = true,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // e-Way Bill Threshold Compliance Box
            val ewayBoxColor = if (taxResult.requiresEwayBill) {
                Color(0xFFFFF7ED) // Amber/Orange light background
            } else {
                Color(0xFFF0FDF4) // Light green
            }
            val ewayBorderColor = if (taxResult.requiresEwayBill) EwayBillBadgeColor else TallyEmerald

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ewayBoxColor,
                border = androidx.compose.foundation.BorderStroke(1.dp, ewayBorderColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().testTag("eway_compliance_box")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (taxResult.requiresEwayBill) Icons.Default.LocalShipping else Icons.Default.CheckCircle,
                        contentDescription = "e-Way Bill status",
                        tint = if (taxResult.requiresEwayBill) EwayBillBadgeColor else TallyEmerald,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (taxResult.requiresEwayBill) {
                                    "E-WAY BILL MANDATORY"
                                } else {
                                    "e-Way Bill Not Required (Optional)"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (taxResult.requiresEwayBill) EwayBillBadgeColor else TallyEmerald
                                )
                            )
                        }

                        Text(
                            text = taxResult.ewayBillReason,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaxRow(
    label: String,
    value: String,
    highlightColor: Color? = null,
    isBold: Boolean = false,
    fontSize: androidx.compose.ui.unit.TextUnit = 13.sp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = fontSize,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = fontSize,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
                color = highlightColor ?: MaterialTheme.colorScheme.onSurface
            )
        )
    }
}
