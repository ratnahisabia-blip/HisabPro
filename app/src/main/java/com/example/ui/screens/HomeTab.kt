package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLang
import com.example.data.EntryMode
import com.example.data.PRESET_AMOUNTS
import com.example.data.TransactionEntity
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AppTheme
import com.example.util.FormatUtils

@Composable
fun HomeTabContent(
  strings: AppStrings,
  lang: AppLang,
  mode: EntryMode,
  noteInput: String,
  customAmountInput: String,
  todayTransactions: List<TransactionEntity>,
  onModeSelected: (EntryMode) -> Unit,
  onNoteChanged: (String) -> Unit,
  onCustomAmountChanged: (String) -> Unit,
  onPresetClick: (Long) -> Unit,
  onAddCustomClick: () -> Unit,
  onDeleteRequest: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val semantic = AppTheme.semantic
  val isExpense = mode == EntryMode.EXPENSE
  val accentColor by animateColorAsState(
    targetValue = if (isExpense) semantic.expenseSolid else semantic.incomeSolid,
    label = "mode_accent"
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Mode Switcher (Expense vs Income)
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
      color = semantic.segmentedTrack
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        ModeSegmentButton(
          label = strings.expenseMode,
          selected = isExpense,
          activeColor = semantic.expenseSolid,
          icon = Icons.Filled.RemoveCircleOutline,
          testTag = "mode_expense_button",
          onClick = { onModeSelected(EntryMode.EXPENSE) },
          modifier = Modifier.weight(1f)
        )
        ModeSegmentButton(
          label = strings.incomeMode,
          selected = !isExpense,
          activeColor = semantic.incomeSolid,
          icon = Icons.Filled.AddCircleOutline,
          testTag = "mode_income_button",
          onClick = { onModeSelected(EntryMode.INCOME) },
          modifier = Modifier.weight(1f)
        )
      }
    }

    // 2. Optional Note Input
    OutlinedTextField(
      value = noteInput,
      onValueChange = onNoteChanged,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("note_input"),
      placeholder = {
        Text(
          text = strings.notePlaceholder,
          style = MaterialTheme.typography.bodyMedium,
          color = semantic.textMuted
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Filled.EditNote,
          contentDescription = null,
          tint = semantic.textMuted
        )
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = semantic.cardSurface,
        unfocusedContainerColor = semantic.cardSurface,
        focusedBorderColor = accentColor,
        unfocusedBorderColor = semantic.cardBorder,
        focusedTextColor = semantic.textPrimary,
        unfocusedTextColor = semantic.textPrimary
      ),
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
    )

    // 3. One-Tap Quick Amount Buttons + Custom Input Card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = semantic.cardSurface,
      border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
              imageVector = Icons.Filled.Bolt,
              contentDescription = null,
              tint = semantic.zapAmber,
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = if (isExpense) strings.quickAddExpense else strings.quickAddIncome,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = semantic.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Surface(
            shape = CircleShape,
            color = if (isExpense) semantic.expenseBadgeBg else semantic.incomeBadgeBg
          ) {
            Text(
              text = if (isExpense) strings.expenseBadge else strings.incomeBadge,
              style = MaterialTheme.typography.labelSmall,
              color = if (isExpense) semantic.expenseBadgeText else semantic.incomeBadgeText,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
        }

        // Responsive Preset Amount Grid (3 cols compact, 4 cols wider)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val columns = if (maxWidth >= 420.dp) 4 else 3
          val rows = PRESET_AMOUNTS.chunked(columns)
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                rowItems.forEach { amount ->
                  QuickAmountTile(
                    amount = amount,
                    isExpense = isExpense,
                    lang = lang,
                    onClick = { onPresetClick(amount) },
                    modifier = Modifier.weight(1f)
                  )
                }
                repeat(columns - rowItems.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }

        HorizontalDivider(
          color = semantic.cardBorder,
          modifier = Modifier.padding(top = 4.dp)
        )

        // Custom Amount Entry
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.customAmountLabel,
            style = MaterialTheme.typography.labelMedium,
            color = semantic.textMuted
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = customAmountInput,
              onValueChange = onCustomAmountChanged,
              modifier = Modifier
                .weight(1f)
                .testTag("custom_amount_input"),
              placeholder = {
                Text(
                  text = strings.customPlaceholder,
                  style = MaterialTheme.typography.bodyMedium,
                  color = semantic.textMuted
                )
              },
              prefix = {
                Text(
                  text = "৳ ",
                  style = MaterialTheme.typography.titleMedium,
                  color = semantic.textMuted
                )
              },
              textStyle = MaterialTheme.typography.titleMedium.copy(
                color = semantic.textPrimary
              ),
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = semantic.subtleSurface,
                unfocusedContainerColor = semantic.subtleSurface,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = semantic.cardBorder
              ),
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
              ),
              keyboardActions = KeyboardActions(onDone = { onAddCustomClick() })
            )

            Button(
              onClick = onAddCustomClick,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color.White
              ),
              modifier = Modifier
                .height(56.dp)
                .testTag("custom_add_button")
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = strings.addBtn,
                style = MaterialTheme.typography.labelLarge
              )
            }
          }
        }
      }
    }

    // 4. Today's Transactions List Card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = semantic.cardSurface,
      border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
              contentDescription = null,
              tint = semantic.incomeSolid,
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = strings.todayLogsTitle,
              style = MaterialTheme.typography.titleMedium,
              color = semantic.textPrimary
            )
          }

          Surface(
            shape = CircleShape,
            color = semantic.subtleSurface,
            border = BorderStroke(1.dp, semantic.cardBorder)
          ) {
            Text(
              text = FormatUtils.toLocaleDigits(todayTransactions.size, lang),
              style = MaterialTheme.typography.labelMedium,
              color = semantic.textSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
          }
        }

        if (todayTransactions.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.Inbox,
              contentDescription = null,
              tint = semantic.navInactive.copy(alpha = 0.6f),
              modifier = Modifier.size(36.dp)
            )
            Text(
              text = strings.noTxToday,
              style = MaterialTheme.typography.bodyMedium,
              color = semantic.textMuted
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            todayTransactions.forEach { tx ->
              TransactionRowItem(
                tx = tx,
                strings = strings,
                lang = lang,
                onDeleteClick = { onDeleteRequest(tx.id) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ModeSegmentButton(
  label: String,
  selected: Boolean,
  activeColor: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val semantic = AppTheme.semantic
  val bgColor by animateColorAsState(
    targetValue = if (selected) activeColor else Color.Transparent,
    label = "seg_bg"
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) Color.White else semantic.textSecondary,
    label = "seg_fg"
  )

  Surface(
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    color = bgColor,
    shadowElevation = if (selected) 2.dp else 0.dp
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun QuickAmountTile(
  amount: Long,
  isExpense: Boolean,
  lang: AppLang,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val semantic = AppTheme.semantic
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed) 0.93f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "tile_scale"
  )

  val bgColor = if (isExpense) semantic.expenseBg else semantic.incomeBg
  val borderColor = if (isExpense) semantic.expenseBorder else semantic.incomeBorder
  val textColor = if (isExpense) semantic.expenseText else semantic.incomeText
  val sign = if (isExpense) "-৳" else "+৳"

  Surface(
    modifier = modifier
      .scale(scale)
      .height(54.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = androidx.compose.material3.ripple(),
        onClick = onClick
      )
      .testTag("preset_amount_$amount"),
    shape = RoundedCornerShape(16.dp),
    color = bgColor,
    border = BorderStroke(1.dp, borderColor)
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 4.dp)
    ) {
      Text(
        text = sign,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = textColor.copy(alpha = 0.72f)
      )
      Text(
        text = FormatUtils.formatPresetAmount(amount, lang),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun TransactionRowItem(
  tx: TransactionEntity,
  strings: AppStrings,
  lang: AppLang,
  onDeleteClick: () -> Unit
) {
  val semantic = AppTheme.semantic
  val isInc = tx.isIncome
  val iconBg = if (isInc) semantic.incomeBadgeBg else semantic.expenseBadgeBg
  val iconTint = if (isInc) semantic.incomeBadgeText else semantic.expenseBadgeText
  val amountColor = if (isInc) semantic.incomeBadgeText else semantic.expenseBadgeText

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = semantic.subtleSurface,
    border = BorderStroke(1.dp, semantic.cardBorder)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(iconBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isInc) {
              Icons.AutoMirrored.Filled.CallReceived
            } else {
              Icons.AutoMirrored.Filled.CallMade
            },
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Text(
              text = if (isInc) strings.incomeLabel else strings.expenseLabel,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = semantic.textPrimary
            )
            Text(
              text = "• ${FormatUtils.formatTime(tx.timestampMillis, lang)}",
              style = MaterialTheme.typography.labelSmall,
              color = semantic.textMuted,
              maxLines = 1
            )
          }
          if (tx.note.isNotEmpty()) {
            Text(
              text = tx.note,
              style = MaterialTheme.typography.bodySmall,
              color = semantic.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "${if (isInc) "+" else "-"}${FormatUtils.formatMoney(tx.amount, lang)}",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = amountColor
        )
        // Unsized IconButton preserves the 48.dp minimum touch target
        IconButton(
          onClick = onDeleteClick,
          modifier = Modifier.testTag("delete_tx_${tx.id}")
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = strings.confirmDeleteBtn,
            tint = semantic.navInactive,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}
