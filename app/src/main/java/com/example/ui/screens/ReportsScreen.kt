package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.SamitiUiState
import com.example.ui.components.PeriodSelectorCard
import com.example.ui.theme.Emerald700
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Rose700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.util.BengaliUtils
import com.example.util.ReportPrintHelper

@Composable
fun ReportsScreen(
  uiState: SamitiUiState,
  onSelectMonth: (String) -> Unit,
  onSelectYear: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        PeriodSelectorCard(
          selectedMonth = uiState.selectedMonth,
          selectedYear = uiState.selectedYear,
          onMonthSelected = onSelectMonth,
          onYearSelected = onSelectYear,
        )

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "A4 সাইজ মেম্বারশিপ ও জমা প্রিন্ট প্রিভিউ",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "সরাসরি প্রিন্টারে প্রিন্ট অথবা PDF ফাইল হিসেবে মোবাইলে সংরক্ষণ করুন",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
              onClick = {
                ReportPrintHelper.printA4Report(
                  context = context,
                  orgConfig = uiState.orgConfig,
                  periodDisplay = uiState.periodDisplay,
                  generatedDate = uiState.generatedDate,
                  rows = uiState.rows,
                  totalCollected = uiState.totalCollected,
                )
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("print_a4_pdf_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Print,
                contentDescription = stringResource(R.string.cd_print_report),
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text("A4 প্রিন্ট / PDF নামান")
            }
          }
        }
      }
    }

    // Crisp White A4 Sheet Preview (always white paper look even in dark theme)
    item {
      Surface(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Slate300),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 22.dp),
        ) {
          // Org Header
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = uiState.orgConfig.title,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = Slate900,
              textAlign = TextAlign.Center,
            )
            if (uiState.orgConfig.subtitle.isNotBlank()) {
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = uiState.orgConfig.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Slate600,
                textAlign = TextAlign.Center,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Slate100,
              border = BorderStroke(1.dp, Slate300),
            ) {
              Text(
                text = "সদস্য চাঁদা জমা তালিকা: ${uiState.periodDisplay}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Emerald700,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(thickness = 2.dp, color = Slate900)
          Spacer(modifier = Modifier.height(10.dp))

          // Meta Summary
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "তারিখ: ${uiState.generatedDate}",
              style = MaterialTheme.typography.labelMedium,
              color = Slate900,
            )
            Text(
              text = "মোট আদায়: ${BengaliUtils.formatTaka(uiState.totalCollected)}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Slate900,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Scrollable 8-Column A4 Table
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
          ) {
            Column(
              modifier = Modifier
                .width(680.dp)
                .border(1.dp, Slate400),
            ) {
              // Header Row
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(Slate100)
                  .border(0.5.dp, Slate400),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                ReportCell("ক্র.", 44, true, TextAlign.Center)
                ReportCell("সদস্যের নাম", 136, true)
                ReportCell("মোবাইল", 104, true)
                ReportCell("দোকান/ফ্ল্যাট", 92, true)
                ReportCell("জমা (৳)", 84, true, TextAlign.End)
                ReportCell("রশিদ নং", 76, true)
                ReportCell("অবস্থা", 76, true, TextAlign.Center)
                ReportCell("স্বাক্ষর", 68, true, TextAlign.Center)
              }

              if (uiState.rows.isEmpty()) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "কোন সদস্য তথ্য পাওয়া যায়নি",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                  )
                }
              } else {
                uiState.rows.forEachIndexed { idx, row ->
                  val rowBg = if (idx % 2 == 0) Color.White else Slate100.copy(alpha = 0.55f)
                  val isPaid = row.payment.isPaid
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .background(rowBg)
                      .border(0.5.dp, Slate300),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    ReportCell(
                      BengaliUtils.toBengaliDigits(idx + 1),
                      44,
                      false,
                      TextAlign.Center,
                      isMono = true,
                    )
                    ReportCell(row.member.name, 136, true)
                    ReportCell(row.member.phone, 104, false, isMono = true)
                    ReportCell(row.member.unit.ifBlank { "-" }, 92, false)
                    ReportCell(
                      BengaliUtils.formatTaka(row.payment.amount),
                      84,
                      true,
                      TextAlign.End,
                    )
                    ReportCell(row.payment.receipt.ifBlank { "-" }, 76, false)
                    ReportCell(
                      if (isPaid) "পরিশোধিত" else "বকেয়া",
                      76,
                      true,
                      TextAlign.Center,
                      textColor = if (isPaid) Emerald700 else Rose700,
                    )
                    ReportCell("______", 68, false, TextAlign.Center, textColor = Slate400)
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(36.dp))

          // Official Signatures
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            SignatureSlot(uiState.orgConfig.sig1, Modifier.weight(1f))
            Spacer(modifier = Modifier.width(12.dp))
            SignatureSlot(uiState.orgConfig.sig2, Modifier.weight(1f))
            Spacer(modifier = Modifier.width(12.dp))
            SignatureSlot(uiState.orgConfig.sig3, Modifier.weight(1f))
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun ReportCell(
  text: String,
  widthDp: Int,
  bold: Boolean,
  align: TextAlign = TextAlign.Start,
  textColor: Color = Slate900,
  isMono: Boolean = false,
) {
  Text(
    text = text,
    style = if (isMono) {
      MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily)
    } else {
      MaterialTheme.typography.labelSmall
    },
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    color = textColor,
    textAlign = align,
    modifier = Modifier
      .width(widthDp.dp)
      .padding(horizontal = 6.dp, vertical = 8.dp),
  )
}

@Composable
private fun SignatureSlot(label: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HorizontalDivider(thickness = 1.dp, color = Slate900)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = Slate900,
      textAlign = TextAlign.Center,
    )
  }
}
