package com.example.util

import com.example.data.model.CompanyProfile
import com.example.data.model.Gstr1Summary
import com.example.data.model.Gstr3bSummary
import com.example.data.model.HsnTaxBreakdown
import com.example.data.model.InvoiceItemEntity
import com.example.data.model.InvoiceWithItems
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GstFilingAutomator {

    /**
     * Compiles GSTR-1 summary for a tax period.
     */
    fun compileGstr1(
        period: String,
        invoices: List<InvoiceWithItems>,
        currentArn: String? = null,
        status: String = "READY_TO_FILE"
    ): Gstr1Summary {
        val salesInvoices = invoices.filter { it.invoice.voucherType == "SALES" }

        var totalTaxable = 0.0
        var totalCgst = 0.0
        var totalSgst = 0.0
        var totalIgst = 0.0
        var ewayLinked = 0

        val hsnMap = mutableMapOf<String, MutableList<InvoiceItemEntity>>()

        for (inv in salesInvoices) {
            totalTaxable += inv.invoice.subtotal
            totalCgst += inv.invoice.cgstTotal
            totalSgst += inv.invoice.sgstTotal
            totalIgst += inv.invoice.igstTotal
            if (!inv.invoice.ewayBillNumber.isNullOrEmpty()) {
                ewayLinked++
            }

            for (item in inv.items) {
                val list = hsnMap.getOrPut(item.hsnCode) { mutableListOf() }
                list.add(item)
            }
        }

        val hsnBreakdowns = hsnMap.map { (hsn, items) ->
            val taxable = items.sumOf { it.taxableAmount }
            val cgst = items.sumOf { it.cgstAmount }
            val sgst = items.sumOf { it.sgstAmount }
            val igst = items.sumOf { it.igstAmount }
            val avgRate = if (items.isNotEmpty()) items[0].taxRate else 18.0
            HsnTaxBreakdown(
                hsnCode = hsn,
                taxableAmount = GstCalculator.round2(taxable),
                taxRate = avgRate,
                cgstAmount = GstCalculator.round2(cgst),
                sgstAmount = GstCalculator.round2(sgst),
                igstAmount = GstCalculator.round2(igst),
                totalTax = GstCalculator.round2(cgst + sgst + igst)
            )
        }

        totalTaxable = GstCalculator.round2(totalTaxable)
        totalCgst = GstCalculator.round2(totalCgst)
        totalSgst = GstCalculator.round2(totalSgst)
        totalIgst = GstCalculator.round2(totalIgst)
        val totalLiability = GstCalculator.round2(totalCgst + totalSgst + totalIgst)

        return Gstr1Summary(
            period = period,
            totalB2bInvoices = salesInvoices.size,
            totalTaxableValue = totalTaxable,
            totalCgst = totalCgst,
            totalSgst = totalSgst,
            totalIgst = totalIgst,
            totalTaxLiability = totalLiability,
            hsnBreakdowns = hsnBreakdowns,
            ewayBillLinkedCount = ewayLinked,
            filingStatus = status,
            arn = currentArn
        )
    }

    /**
     * Compiles GSTR-3B monthly summary.
     */
    fun compileGstr3b(
        period: String,
        salesInvoices: List<InvoiceWithItems>,
        purchaseInvoices: List<InvoiceWithItems>,
        currentArn: String? = null,
        status: String = "READY_TO_FILE"
    ): Gstr3bSummary {
        val outTaxable = salesInvoices.sumOf { it.invoice.subtotal }
        val outIgst = salesInvoices.sumOf { it.invoice.igstTotal }
        val outCgst = salesInvoices.sumOf { it.invoice.cgstTotal }
        val outSgst = salesInvoices.sumOf { it.invoice.sgstTotal }

        // Eligible ITC from purchases (Input Tax Credit)
        val itcIgst = purchaseInvoices.sumOf { it.invoice.igstTotal }
        val itcCgst = purchaseInvoices.sumOf { it.invoice.cgstTotal }
        val itcSgst = purchaseInvoices.sumOf { it.invoice.sgstTotal }

        // Net payable via Cash Ledger after ITC offset
        val netIgst = Math.max(0.0, outIgst - itcIgst)
        val netCgst = Math.max(0.0, outCgst - itcCgst)
        val netSgst = Math.max(0.0, outSgst - itcSgst)
        val netCashPayable = GstCalculator.round2(netIgst + netCgst + netSgst)

        return Gstr3bSummary(
            period = period,
            outwardTaxableValue = GstCalculator.round2(outTaxable),
            outwardIgst = GstCalculator.round2(outIgst),
            outwardCgst = GstCalculator.round2(outCgst),
            outwardSgst = GstCalculator.round2(outSgst),
            eligibleItcIgst = GstCalculator.round2(itcIgst),
            eligibleItcCgst = GstCalculator.round2(itcCgst),
            eligibleItcSgst = GstCalculator.round2(itcSgst),
            netCashIgst = GstCalculator.round2(netIgst),
            netCashCgst = GstCalculator.round2(netCgst),
            netCashSgst = GstCalculator.round2(netSgst),
            totalNetCashPayable = netCashPayable,
            filingStatus = status,
            arn = currentArn
        )
    }

    /**
     * Generates a 15-character official Indian GST Application Reference Number (ARN).
     * e.g., AA2710260049213
     */
    fun generateArn(stateCode: String): String {
        val st = stateCode.trim().padStart(2, '0')
        val monthYear = SimpleDateFormat("MMyy", Locale.US).format(Date())
        val randomSeq = (1000000..9999999).random().toString()
        return "AA$st$monthYear$randomSeq"
    }

    /**
     * Builds GST Portal compliant GSTR-1 JSON export format.
     */
    fun buildGstr1JsonPayload(
        company: CompanyProfile,
        gstr1Summary: Gstr1Summary,
        invoices: List<InvoiceWithItems>
    ): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.US)
        val b2bList = invoices.filter { it.invoice.voucherType == "SALES" }.joinToString(",\n    ") { inv ->
            """{
      "ctin": "${inv.invoice.customerGstin}",
      "inv": [
        {
          "inum": "${inv.invoice.invoiceNumber}",
          "idt": "${dateFormat.format(Date(inv.invoice.invoiceDate))}",
          "val": ${inv.invoice.grandTotal},
          "pos": "${inv.invoice.customerStateCode}",
          "rchrg": "N",
          "inv_typ": "R",
          "itms": [
            ${inv.items.joinToString(",\n            ") { item ->
                """{
              "num": ${item.id},
              "itm_det": {
                "txval": ${item.taxableAmount},
                "rt": ${item.taxRate},
                "iamt": ${item.igstAmount},
                "camt": ${item.cgstAmount},
                "samt": ${item.sgstAmount},
                "csamt": 0.0
              }
            }"""
            }}
          ]
        }
      ]
    }"""
        }

        return """{
  "gstin": "${company.gstin}",
  "fp": "${gstr1Summary.period}",
  "gt": ${gstr1Summary.totalTaxableValue},
  "cur_gt": ${gstr1Summary.totalTaxLiability},
  "b2b": [
    $b2bList
  ],
  "hsn": {
    "data": [
      ${gstr1Summary.hsnBreakdowns.joinToString(",\n      ") { hsn ->
        """{
        "num": 1,
        "hsn_sc": "${hsn.hsnCode}",
        "txval": ${hsn.taxableAmount},
        "rt": ${hsn.taxRate},
        "iamt": ${hsn.igstAmount},
        "camt": ${hsn.cgstAmount},
        "samt": ${hsn.sgstAmount},
        "csamt": 0.0
      }"""
      }}
    ]
  }
}"""
    }
}
