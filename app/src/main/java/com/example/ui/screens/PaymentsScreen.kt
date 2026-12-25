package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MemberPaymentRow
import com.example.data.model.STATUS_PAID
import com.example.data.model.STATUS_UNPAID
import com.example.ui.PaymentDraft
import com.example.ui.PaymentFilter
import com.example.ui.SamitiUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MemberIdBadge
import com.example.ui.components.PeriodSelectorCard
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald900
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose700
import com.example.util.BengaliUtils
import com.example.util.ReportPrintHelper

@Composable
fun PaymentsScreen(
  uiState: SamitiUiState,
  onSelectMonth: (String) -> Unit,
  onSelectYear: (String) -> Unit,
  onFilterChange: (PaymentFilter) -> Unit,
  onDraftChange: (memberId: String, amountText: String, receipt: String, status: String) -> Unit,
  onSaveSingle: (memberId: String) -> Unit,
  onSaveAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val rows = uiState.filteredPaymentRows

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .imePadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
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

        // Header + Save All Action
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "মাসিক জমার এন্ট্রি: ${uiState.periodDisplay}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
              text = "সদস্যদের টাকার পরিমাণ, রশিদ নম্বর ও স্ট্যাটাস লিখে সেভ করুন",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
            )
            if (uiState.members.isNotEmpty()) {
              Button(
                onClick = onSaveAll,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("save_all_payments_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Save,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("সব পরিবর্তন একসাথে সংরক্ষণ করুন")
              }
            }
          }
        }

        // Filter Chips
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = uiState.paymentFilter == PaymentFilter.ALL,
            onClick = { onFilterChange(PaymentFilter.ALL) },
            label = { Text("সব (${BengaliUtils.toBengaliDigits(uiState.totalMembers)})") },
            modifier = Modifier.testTag("filter_payments_all"),
          )
          FilterChip(
            selected = uiState.paymentFilter == PaymentFilter.PAID,
            onClick = { onFilterChange(PaymentFilter.PAID) },
            label = { Text("পরিশোধিত (${BengaliUtils.toBengaliDigits(uiState.paidCount)})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Emerald100,
              selectedLabelColor = Emerald900,
            ),
            modifier = Modifier.testTag("filter_payments_paid"),
          )
          FilterChip(
            selected = uiState.paymentFilter == PaymentFilter.UNPAID,
            onClick = { onFilterChange(PaymentFilter.UNPAID) },
            label = { Text("বকেয়া (${BengaliUtils.toBengaliDigits(uiState.unpaidCount)})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Rose100,
              selectedLabelColor = Rose700,
            ),
            modifier = Modifier.testTag("filter_payments_unpaid"),
          )
        }
      }
    }

    if (rows.isEmpty()) {
      item {
        EmptyStateView(
          icon = Icons.Rounded.Groups,
          title = "এই তালিকায় কোন সদস্য নেই",
          subtitle = "অন্য ফিল্টার বাছাই করুন অথবা সদস্য যোগ করুন",
        )
      }
    } else {
      items(rows, key = { it.member.id }) { row ->
        val draft = uiState.paymentDrafts[row.member.id] ?: PaymentDraft(
          amountText = "",
          receipt = "",
          status = row.payment.status,
        )
        PaymentEntryCard(
          row = row,
          draft = draft,
          onDraftChange = { amount, receipt, status ->
            onDraftChange(row.member.id, amount, receipt, status)
          },
          onSave = { onSaveSingle(row.member.id) },
          onShare = {
            val latestRow = row.copy(
              payment = row.payment.copy(
                amount = draft.amountText.toDoubleOrNull() ?: row.payment.amount,
                receipt = draft.receipt.trim(),
                status = draft.status,
              )
            )
            ReportPrintHelper.shareMemberReceipt(
              context = context,
              orgConfig = uiState.orgConfig,
              periodDisplay = uiState.periodDisplay,
              row = latestRow,
            )
          },
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun PaymentEntryCard(
  row: MemberPaymentRow,
  draft: PaymentDraft,
  onDraftChange: (amount: String, receipt: String, status: String) -> Unit,
  onSave: () -> Unit,
  onShare: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isPaid = draft.isPaid
  val statusBg = if (isPaid) Emerald100 else Rose100
  val statusFg = if (isPaid) Emerald900 else Rose700

  Surface(
    modifier = modifier.testTag("payment_card_${row.member.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(
      width = 1.dp,
      color = if (isPaid) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
      else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MemberIdBadge(id = row.member.id)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = row.member.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = buildString {
              append(row.member.phone)
              if (row.member.unit.isNotBlank()) append(" • ${row.member.unit}")
            },
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          onClick = {
            val next = if (isPaid) STATUS_UNPAID else STATUS_PAID
            onDraftChange(draft.amountText, draft.receipt, next)
          },
          shape = RoundedCornerShape(12.dp),
          color = statusBg,
          modifier = Modifier.testTag("payment_toggle_${row.member.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = if (isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
              contentDescription = null,
              tint = statusFg,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (isPaid) "জমা হয়েছে" else "বকেয়া",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = statusFg,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = draft.amountText,
          onValueChange = { onDraftChange(it, draft.receipt, draft.status) },
          label = { Text("টাকা (৳)") },
          placeholder = { Text("500") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("payment_amount_${row.member.id}"),
        )
        OutlinedTextField(
          value = draft.receipt,
          onValueChange = { onDraftChange(draft.amountText, it, draft.status) },
          label = { Text("রশিদ নং") },
          placeholder = { Text("R-101") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("payment_receipt_${row.member.id}"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
      ) {
        IconButton(
          onClick = onShare,
          modifier = Modifier.testTag("payment_share_${row.member.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = stringResource(R.string.cd_share_receipt),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.size(4.dp))
        Button(
          onClick = onSave,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.testTag("payment_save_${row.member.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Save,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text("সেভ")
        }
      }
    }
  }
}
