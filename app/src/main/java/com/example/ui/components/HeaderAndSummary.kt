package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLang
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AppTheme
import com.example.ui.theme.Emerald500
import com.example.util.FormatUtils

@Composable
fun HeaderWithSummary(
  strings: AppStrings,
  lang: AppLang,
  todayKey: String,
  todayBalance: Double,
  todayIncome: Double,
  todayExpense: Double,
  allTimeBalance: Double,
  onToggleLanguage: () -> Unit,
  modifier: Modifier = Modifier
) {
  val semantic = AppTheme.semantic

  Box(modifier = modifier.fillMaxWidth()) {
    // Emerald-to-Teal Curved Gradient Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(
              semantic.headerStart,
              semantic.headerMid,
              semantic.headerEnd
            )
          )
        )
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 78.dp),
      contentAlignment = Alignment.TopCenter
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Brand Badge & Title
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Filled.AccountBalanceWallet,
              contentDescription = strings.appTitle,
              tint = semantic.walletGold,
              modifier = Modifier.size(24.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.appTitle,
              style = MaterialTheme.typography.headlineSmall,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = strings.appSubtitle,
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Language Toggle Pill (48dp minimum touch target)
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onToggleLanguage)
            .testTag("lang_toggle_button")
            .padding(horizontal = 12.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.Language,
              contentDescription = strings.langToggle,
              tint = Color.White,
              modifier = Modifier.size(16.dp)
            )
            Text(
              text = strings.langToggle,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
          }
        }
      }
    }

    // Overlapping Summary Dashboard Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 80.dp)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 16.dp),
      contentAlignment = Alignment.TopCenter
    ) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp)
          .shadow(
            elevation = 14.dp,
            shape = RoundedCornerShape(26.dp),
            ambientColor = Color.Black.copy(alpha = 0.12f),
            spotColor = Color.Black.copy(alpha = 0.12f)
          ),
        shape = RoundedCornerShape(26.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // Date badge + Offline safe dot
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = CircleShape,
              color = semantic.incomeBg,
              border = BorderStroke(1.dp, semantic.incomeBorder)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = Icons.Filled.CalendarToday,
                  contentDescription = null,
                  tint = semantic.incomeBadgeText,
                  modifier = Modifier.size(13.dp)
                )
                Text(
                  text = FormatUtils.formatDateLabel(todayKey, lang),
                  style = MaterialTheme.typography.labelMedium,
                  color = semantic.incomeBadgeText
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(Emerald500)
              )
              Text(
                text = strings.offlineSafe,
                style = MaterialTheme.typography.labelSmall,
                color = semantic.textMuted
              )
            }
          }

          HorizontalDivider(color = semantic.cardBorder, thickness = 1.dp)

          // Primary Highlight: Today's Net Balance
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = strings.todayBalance,
              style = MaterialTheme.typography.labelMedium,
              color = semantic.textMuted,
              letterSpacing = 0.4.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = FormatUtils.formatMoney(todayBalance, lang),
              style = MaterialTheme.typography.displaySmall,
              color = if (todayBalance < 0) semantic.expenseSolid else semantic.incomeText,
              modifier = Modifier.testTag("today_balance_text")
            )
          }

          // Income vs Expense Mini Cards
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // Today's Income
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(18.dp),
              color = semantic.incomeBg,
              border = BorderStroke(1.dp, semantic.incomeBorder)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(22.dp)
                      .clip(RoundedCornerShape(7.dp))
                      .background(semantic.incomeSolid),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.CallReceived,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(13.dp)
                    )
                  }
                  Text(
                    text = strings.todayIncome,
                    style = MaterialTheme.typography.labelMedium,
                    color = semantic.incomeBadgeText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = FormatUtils.formatMoney(todayIncome, lang),
                  style = MaterialTheme.typography.titleLarge,
                  color = semantic.incomeText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("today_income_text")
                )
              }
            }

            // Today's Expense
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(18.dp),
              color = semantic.expenseBg,
              border = BorderStroke(1.dp, semantic.expenseBorder)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(22.dp)
                      .clip(RoundedCornerShape(7.dp))
                      .background(semantic.expenseSolid),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.CallMade,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(13.dp)
                    )
                  }
                  Text(
                    text = strings.todayExpense,
                    style = MaterialTheme.typography.labelMedium,
                    color = semantic.expenseBadgeText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = FormatUtils.formatMoney(todayExpense, lang),
                  style = MaterialTheme.typography.titleLarge,
                  color = semantic.expenseText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("today_expense_text")
                )
              }
            }
          }

          // All-time total bar
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = semantic.subtleSurface,
            border = BorderStroke(1.dp, semantic.cardBorder)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = strings.allTimeBalance,
                style = MaterialTheme.typography.labelMedium,
                color = semantic.textMuted
              )
              Text(
                text = FormatUtils.formatMoney(allTimeBalance, lang),
                style = MaterialTheme.typography.labelLarge,
                color = if (allTimeBalance < 0) semantic.expenseSolid else semantic.textPrimary,
                modifier = Modifier.testTag("alltime_balance_text")
              )
            }
          }
        }
      }
    }
  }
}
