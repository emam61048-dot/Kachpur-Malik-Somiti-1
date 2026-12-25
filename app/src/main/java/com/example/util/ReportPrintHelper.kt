package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.MemberPaymentRow
import com.example.data.model.OrgConfig

object ReportPrintHelper {
  // Retain active WebView reference until print job starts so it is not GC'd early.
  private var activePrintWebView: WebView? = null

  fun printA4Report(
    context: Context,
    orgConfig: OrgConfig,
    periodDisplay: String,
    generatedDate: String,
    rows: List<MemberPaymentRow>,
    totalCollected: Double,
  ) {
    val html = buildA4Html(
      orgConfig = orgConfig,
      periodDisplay = periodDisplay,
      generatedDate = generatedDate,
      rows = rows,
      totalCollected = totalCollected,
    )

    val webView = WebView(context).apply {
      settings.javaScriptEnabled = false
      settings.allowFileAccess = false
      settings.allowContentAccess = false
      webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
          view: WebView?,
          request: WebResourceRequest?,
        ): Boolean = true

        override fun onPageFinished(view: WebView, url: String?) {
          val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
          if (printManager != null) {
            val jobName = "${orgConfig.title} - $periodDisplay"
            val adapter = view.createPrintDocumentAdapter(jobName)
            val attrs = PrintAttributes.Builder()
              .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
              .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
              .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
              .build()
            printManager.print(jobName, adapter, attrs)
          }
          activePrintWebView = null
        }
      }
    }
    activePrintWebView = webView
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
  }

  fun shareMemberReceipt(
    context: Context,
    orgConfig: OrgConfig,
    periodDisplay: String,
    row: MemberPaymentRow,
  ) {
    val statusText = if (row.payment.isPaid) "পরিশোধিত" else "বকেয়া"
    val receiptText = buildString {
      appendLine("══ ${orgConfig.title} ══")
      if (orgConfig.subtitle.isNotBlank()) appendLine(orgConfig.subtitle)
      appendLine("────────────────────────")
      appendLine("মাস: $periodDisplay")
      appendLine("আইডি: ${row.member.id}")
      appendLine("সদস্যের নাম: ${row.member.name}")
      if (row.member.unit.isNotBlank()) appendLine("দোকান/ফ্ল্যাট: ${row.member.unit}")
      appendLine("মোবাইল: ${row.member.phone}")
      appendLine("জমার পরিমাণ: ${BengaliUtils.formatTaka(row.payment.amount)}")
      if (row.payment.receipt.isNotBlank()) appendLine("রশিদ নং: ${row.payment.receipt}")
      appendLine("অবস্থা: $statusText")
      appendLine("তারিখ: ${BengaliUtils.todayBengaliDate()}")
      appendLine("────────────────────────")
      append("ধন্যবাদ।")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, receiptText)
      putExtra(Intent.EXTRA_SUBJECT, "${orgConfig.title} - রশিদ (${row.member.name})")
    }
    context.startActivity(Intent.createChooser(intent, "রশিদ শেয়ার করুন"))
  }

  private fun esc(value: String): String = TextUtils.htmlEncode(value)

  private fun buildA4Html(
    orgConfig: OrgConfig,
    periodDisplay: String,
    generatedDate: String,
    rows: List<MemberPaymentRow>,
    totalCollected: Double,
  ): String {
    val tableRowsHtml = if (rows.isEmpty()) {
      """<tr><td colspan="8" style="text-align:center;padding:16px;color:#64748b;">কোন সদস্য তথ্য পাওয়া যায়নি</td></tr>"""
    } else {
      rows.mapIndexed { idx, row ->
        val bg = if (idx % 2 == 0) "#ffffff" else "#f8fafc"
        val isPaid = row.payment.isPaid
        val statusColor = if (isPaid) "#047857" else "#be123c"
        val statusText = if (isPaid) "পরিশোধিত" else "বকেয়া"
        val unitText = row.member.unit.ifBlank { "-" }
        val receiptText = row.payment.receipt.ifBlank { "-" }
        """
        <tr style="background:$bg;">
          <td style="text-align:center;font-weight:700;">${esc(BengaliUtils.toBengaliDigits(idx + 1))}</td>
          <td style="font-weight:700;">${esc(row.member.name)}</td>
          <td style="font-family:monospace;">${esc(row.member.phone)}</td>
          <td>${esc(unitText)}</td>
          <td style="text-align:right;font-weight:700;">${esc(BengaliUtils.formatTaka(row.payment.amount))}</td>
          <td>${esc(receiptText)}</td>
          <td style="text-align:center;font-weight:700;color:$statusColor;">$statusText</td>
          <td style="text-align:center;color:#94a3b8;">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</td>
        </tr>
        """.trimIndent()
      }.joinToString("\n")
    }

    return """
      <!DOCTYPE html>
      <html lang="bn">
      <head>
        <meta charset="UTF-8" />
        <style>
          @page { size: A4 portrait; margin: 12mm; }
          body {
            font-family: sans-serif;
            color: #0f172a;
            margin: 0;
            padding: 12mm;
            font-size: 12px;
          }
          .header {
            text-align: center;
            border-bottom: 2px solid #0f172a;
            padding-bottom: 10px;
            margin-bottom: 14px;
          }
          .header h1 {
            margin: 0;
            font-size: 22px;
            font-weight: 800;
          }
          .header p {
            margin: 4px 0 0 0;
            font-size: 12px;
            color: #475569;
          }
          .badge {
            display: inline-block;
            margin-top: 8px;
            padding: 4px 14px;
            border: 1px solid #cbd5e1;
            border-radius: 999px;
            background: #f1f5f9;
            font-weight: 700;
            font-size: 12px;
          }
          .meta {
            display: flex;
            justify-content: space-between;
            margin-bottom: 10px;
            font-size: 12px;
          }
          table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 52px;
          }
          th, td {
            border: 1px solid #64748b;
            padding: 6px 8px;
            text-align: left;
            font-size: 11px;
          }
          th {
            background: #f1f5f9;
            font-weight: 700;
          }
          .signatures {
            display: flex;
            justify-content: space-between;
            margin-top: 40px;
            page-break-inside: avoid;
          }
          .sig-box {
            width: 28%;
            text-align: center;
            border-top: 1px solid #0f172a;
            padding-top: 6px;
            font-weight: 700;
            font-size: 12px;
          }
        </style>
      </head>
      <body>
        <div class="header">
          <h1>${esc(orgConfig.title)}</h1>
          <p>${esc(orgConfig.subtitle)}</p>
          <div class="badge">মাস ও বছরের সদস্য চাঁদা জমা রশিদ তালিকা: <span style="color:#047857;">${esc(periodDisplay)}</span></div>
        </div>
        <div class="meta">
          <div><strong>রিপোর্ট তারিখ:</strong> ${esc(generatedDate)}</div>
          <div><strong>মোট আদায়কৃত চাঁদা:</strong> <strong>${esc(BengaliUtils.formatTaka(totalCollected))}</strong></div>
        </div>
        <table>
          <thead>
            <tr>
              <th style="text-align:center;width:36px;">ক্র.</th>
              <th>সদস্যের নাম</th>
              <th>মোবাইল</th>
              <th>দোকান/ফ্ল্যাট</th>
              <th style="text-align:right;">জমা (৳)</th>
              <th>রশিদ নম্বর</th>
              <th style="text-align:center;">অবস্থা</th>
              <th style="text-align:center;">স্বাক্ষর</th>
            </tr>
          </thead>
          <tbody>
            $tableRowsHtml
          </tbody>
        </table>
        <div class="signatures">
          <div class="sig-box">${esc(orgConfig.sig1)}</div>
          <div class="sig-box">${esc(orgConfig.sig2)}</div>
          <div class="sig-box">${esc(orgConfig.sig3)}</div>
        </div>
      </body>
      </html>
    """.trimIndent()
  }
}
