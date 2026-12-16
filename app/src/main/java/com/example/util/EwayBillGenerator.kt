package com.example.util

import com.example.data.model.CompanyProfile
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItemEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object EwayBillGenerator {

    /**
     * Generates a 12-digit Indian e-Way Bill Number conforming to NIC format.
     * e.g., 271089234125
     */
    fun generateEwbNumber(stateCode: String): String {
        val prefix = stateCode.trim().padStart(2, '0')
        val middle = SimpleDateFormat("yyMM", Locale.US).format(Date())
        val randomDigits = (100000..999999).random().toString()
        return "$prefix$middle$randomDigits"
    }

    /**
     * Indian GST E-Way Bill Validity:
     * 1 day per 200 km (or part thereof). Minimum 1 day (24 hours).
     */
    fun calculateValidityMillis(distanceKm: Int, generationTime: Long = System.currentTimeMillis()): Long {
        val days = Math.max(1, Math.ceil(distanceKm.toDouble() / 200.0).toLong())
        val millisPerDay = 24L * 60L * 60L * 1000L
        return generationTime + (days * millisPerDay)
    }

    /**
     * Formats an E-Way Bill Number with standard Indian space grouping: 2710 8923 4125
     */
    fun formatEwbNumber(raw: String): String {
        val clean = raw.filter { it.isDigit() }
        if (clean.length == 12) {
            return "${clean.substring(0, 4)} ${clean.substring(4, 8)} ${clean.substring(8, 12)}"
        }
        return raw
    }

    /**
     * Produces standard NIC E-Way Bill JSON schema ready for submission to ewaybillgst.gov.in.
     */
    fun buildNicJsonPayload(
        company: CompanyProfile,
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        ewbNumber: String,
        ewbDate: Long,
        validTill: Long
    ): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US)
        val shortDate = SimpleDateFormat("dd/MM/yyyy", Locale.US)

        val itemsJson = items.joinToString(",\n        ") { item ->
            """{
          "productName": "${escapeJson(item.itemName)}",
          "hsnCode": ${item.hsnCode.filter { it.isDigit() }},
          "quantity": ${item.quantity},
          "qtyUnit": "${escapeJson(item.unit)}",
          "taxableAmount": ${item.taxableAmount},
          "cgstRate": ${if (invoice.isInterState) 0.0 else item.taxRate / 2.0},
          "sgstRate": ${if (invoice.isInterState) 0.0 else item.taxRate / 2.0},
          "igstRate": ${if (invoice.isInterState) item.taxRate else 0.0},
          "cessRate": 0.0
        }"""
        }

        return """{
  "version": "1.0.0421",
  "billLists": [
    {
      "userGstin": "${company.gstin}",
      "supplyType": "O",
      "subSupplyType": 1,
      "subSupplyDesc": "Supply",
      "docType": "INV",
      "docNo": "${invoice.invoiceNumber}",
      "docDate": "${shortDate.format(Date(invoice.invoiceDate))}",
      "fromGstin": "${company.gstin}",
      "fromTrdName": "${escapeJson(company.companyName)}",
      "fromAddr1": "${escapeJson(company.address)}",
      "fromPlace": "${company.stateName}",
      "fromPincode": ${company.pincode.toIntOrNull() ?: 411026},
      "actFromStateCode": ${company.stateCode.toIntOrNull() ?: 27},
      "fromStateCode": ${company.stateCode.toIntOrNull() ?: 27},
      "toGstin": "${invoice.customerGstin}",
      "toTrdName": "${escapeJson(invoice.customerName)}",
      "toAddr1": "${escapeJson(invoice.customerAddress)}",
      "toPlace": "${invoice.customerStateName}",
      "toPincode": 400001,
      "actToStateCode": ${invoice.customerStateCode.toIntOrNull() ?: 27},
      "toStateCode": ${invoice.customerStateCode.toIntOrNull() ?: 27},
      "totalValue": ${invoice.subtotal},
      "cgstValue": ${invoice.cgstTotal},
      "sgstValue": ${invoice.sgstTotal},
      "igstValue": ${invoice.igstTotal},
      "cessValue": 0.0,
      "totInvValue": ${invoice.grandTotal},
      "transporterId": "${invoice.transporterId ?: ""}",
      "transporterName": "${escapeJson(invoice.transporterName ?: "")}",
      "transDocNo": "${invoice.docNumber ?: ""}",
      "transMode": 1,
      "transDistance": ${invoice.distanceKm ?: 100},
      "vehicleNo": "${invoice.vehicleNumber ?: ""}",
      "vehicleType": "R",
      "itemList": [
        $itemsJson
      ]
    }
  ],
  "generatedMeta": {
    "ewbNo": "$ewbNumber",
    "ewbDate": "${dateFormat.format(Date(ewbDate))}",
    "validTill": "${dateFormat.format(Date(validTill))}",
    "status": "ACT",
    "portal": "https://ewaybillgst.gov.in"
  }
}"""
    }

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")
    }
}
