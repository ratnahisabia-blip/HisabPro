package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.ui.DailyGroupSummary
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AppTheme
import com.example.util.FormatUtils

@Composable
fun HistoryTabContent(
  strings: AppStrings,
  lang: AppLang,
  allTimeIncome: Double,
  allTimeExpense: Double,
  dailyGroups: List<DailyGroupSummary>,
  modifier: Modifier = Modifier
) {
  val semantic = AppTheme.semantic

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = semantic.cardSurface,
    border = BorderStroke(1.dp, semantic.cardBorder)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Section header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.dailyHistoryTitle,
            style = MaterialTheme.typography.titleLarge,
            color = semantic.textPrimary
          )
          Text(
            text = strings.dailyHistorySub,
            style = MaterialTheme.typography.bodySmall,
            color = semantic.textMuted
          )
        }
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(semantic.incomeBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Filled.CalendarMonth,
            contentDescription = null,
            tint = semantic.incomeBadgeText,
            modifier = Modifier.size(22.dp)
          )
        }
      }

      // All-Time Income & Expense Cards
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(16.dp),
          color = semantic.incomeBg,
          border = BorderStroke(1.dp, semantic.incomeBorder)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = strings.totalIncomeAll,
              style = MaterialTheme.typography.labelSmall,
              color = semantic.incomeBadgeText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = FormatUtils.formatMoney(allTimeIncome, lang),
              style = MaterialTheme.typography.titleMedium,
              color = semantic.incomeText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(16.dp),
          color = semantic.expenseBg,
          border = BorderStroke(1.dp, semantic.expenseBorder)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = strings.totalExpenseAll,
              style = MaterialTheme.typography.labelSmall,
              color = semantic.expenseBadgeText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = FormatUtils.formatMoney(allTimeExpense, lang),
              style = MaterialTheme.typography.titleMedium,
              color = semantic.expenseText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      if (dailyGroups.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Filled.EventBusy,
            contentDescription = null,
            tint = semantic.navInactive.copy(alpha = 0.6f),
            modifier = Modifier.size(38.dp)
          )
          Text(
            text = strings.noHistory,
            style = MaterialTheme.typography.bodyMedium,
            color = semantic.textMuted
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          dailyGroups.forEach { group ->
            DailySummaryCard(group = group, strings = strings, lang = lang)
          }
        }
      }
    }
  }
}

@Composable
private fun DailySummaryCard(
  group: DailyGroupSummary,
  strings: AppStrings,
  lang: AppLang
) {
  val semantic = AppTheme.semantic
  val countLabel = "${FormatUtils.toLocaleDigits(group.count, lang)} ${strings.entriesSuffix}"

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = semantic.subtleSurface,
    border = BorderStroke(1.dp, semantic.cardBorder)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Filled.CalendarToday,
            contentDescription = null,
            tint = semantic.incomeSolid,
            modifier = Modifier.size(14.dp)
          )
          Text(
            text = FormatUtils.formatDateLabel(group.dateKey, lang),
            style = MaterialTheme.typography.labelLarge,
            color = semantic.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Surface(
          shape = CircleShape,
          color = semantic.cardSurface,
          border = BorderStroke(1.dp, semantic.cardBorder)
        ) {
          Text(
            text = countLabel,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.textMuted,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
          )
        }
      }

      HorizontalDivider(color = semantic.cardBorder)

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = strings.incomeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.incomeBadgeText
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = FormatUtils.formatMoney(group.income, lang),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = semantic.incomeText,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Box(
          modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(semantic.cardBorder)
        )

        Column(
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = strings.expenseLabel,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.expenseBadgeText
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = FormatUtils.formatMoney(group.expense, lang),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = semantic.expenseText,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Box(
          modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(semantic.cardBorder)
        )

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = strings.netLabel,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.textSecondary
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = FormatUtils.formatMoney(group.net, lang),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (group.net < 0) semantic.expenseSolid else semantic.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}
