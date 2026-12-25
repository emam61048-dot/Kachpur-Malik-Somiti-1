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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MemberPaymentRow
import com.example.ui.SamitiUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MemberIdBadge
import com.example.ui.components.PeriodSelectorCard
import com.example.ui.components.StatCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.Blue100
import com.example.ui.theme.Blue600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose600
import com.example.util.BengaliUtils

@Composable
fun DashboardScreen(
  uiState: SamitiUiState,
  onSelectMonth: (String) -> Unit,
  onSelectYear: (String) -> Unit,
  onOpenPayments: () -> Unit,
  onOpenMembers: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progress = if (uiState.totalMembers > 0) {
    uiState.paidCount.toFloat() / uiState.totalMembers.toFloat()
  } else {
    0f
  }
  val progressPercent = (progress * 100f).toInt()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        PeriodSelectorCard(
          selectedMonth = uiState.selectedMonth,
          selectedYear = uiState.selectedYear,
          onMonthSelected = onSelectMonth,
          onYearSelected = onSelectYear,
        )

        // 2x2 Stat Grid
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          StatCard(
            title = "মোট নিবন্ধিত সদস্য",
            value = BengaliUtils.toBengaliDigits(uiState.totalMembers),
            icon = Icons.Rounded.Groups,
            iconTint = Blue600,
            iconBg = Blue100,
            modifier = Modifier.weight(1f),
          )
          StatCard(
            title = "মোট আদায়",
            value = BengaliUtils.formatTaka(uiState.totalCollected),
            icon = Icons.Rounded.AccountBalanceWallet,
            iconTint = Emerald700,
            iconBg = Emerald100,
            valueColor = Emerald700,
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          StatCard(
            title = "পরিশোধিত সদস্য",
            value = "${BengaliUtils.toBengaliDigits(uiState.paidCount)} জন",
            icon = Icons.Rounded.CheckCircle,
            iconTint = Emerald600,
            iconBg = Emerald100,
            valueColor = Emerald600,
            modifier = Modifier.weight(1f),
          )
          StatCard(
            title = "বকেয়া সদস্য",
            value = "${BengaliUtils.toBengaliDigits(uiState.unpaidCount)} জন",
            icon = Icons.Rounded.Schedule,
            iconTint = Rose600,
            iconBg = Rose100,
            valueColor = Rose600,
            modifier = Modifier.weight(1f),
          )
        }

        // Collection Progress Bar Card
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "আদায় অগ্রগতি (${uiState.periodDisplay})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${BengaliUtils.toBengaliDigits(progressPercent)}%",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            LinearProgressIndicator(
              progress = { progress },
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(8.dp)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              strokeCap = StrokeCap.Round,
            )
            Text(
              text = "${BengaliUtils.toBengaliDigits(uiState.totalMembers)} জন সদস্যের মধ্যে ${BengaliUtils.toBengaliDigits(uiState.paidCount)} জন পরিশোধ করেছেন",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Recent Collections Summary Section Header
    item {
      Surface(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Rounded.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "জমার সারসংক্ষেপ",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            TextButton(
              onClick = onOpenPayments,
              modifier = Modifier.testTag("dashboard_manage_payments_button"),
            ) {
              Text("সকল জমা")
              Spacer(modifier = Modifier.size(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          if (uiState.rows.isEmpty()) {
            EmptyStateView(
              icon = Icons.Rounded.Groups,
              title = "কোন সদস্য পাওয়া যায়নি",
              subtitle = "নতুন সদস্য যোগ করতে সদস্য ট্যাবে যান",
            )
            TextButton(
              onClick = onOpenMembers,
              modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 12.dp),
            ) {
              Text("সদস্য তালিকা খুলুন")
            }
          } else {
            val preview = uiState.rows.take(8)
            preview.forEachIndexed { idx, row ->
              DashboardSummaryRow(row = row)
              if (idx < preview.lastIndex) {
                HorizontalDivider(
                  modifier = Modifier.padding(horizontal = 16.dp),
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                )
              }
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun DashboardSummaryRow(row: MemberPaymentRow) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    MemberIdBadge(id = row.member.id)
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = row.member.name,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      val meta = buildString {
        if (row.member.unit.isNotBlank()) {
          append(row.member.unit)
          append(" • ")
        }
        append(row.member.phone)
      }
      Text(
        text = meta,
        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = BengaliUtils.formatTaka(row.payment.amount),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      StatusPill(isPaid = row.payment.isPaid)
    }
  }
}
