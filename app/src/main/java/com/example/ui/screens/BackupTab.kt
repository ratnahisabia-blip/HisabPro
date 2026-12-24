package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AppTheme
import com.example.util.FormatUtils

@Composable
fun BackupTabContent(
  strings: AppStrings,
  lang: AppLang,
  totalEntriesCount: Int,
  onExportJsonClick: () -> Unit,
  onExportCsvClick: () -> Unit,
  onRestoreJsonClick: () -> Unit,
  onClearAllClick: () -> Unit,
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
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(semantic.incomeBadgeBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = null,
            tint = semantic.incomeBadgeText,
            modifier = Modifier.size(26.dp)
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.backupTitle,
            style = MaterialTheme.typography.titleLarge,
            color = semantic.textPrimary
          )
          Text(
            text = strings.backupSub,
            style = MaterialTheme.typography.bodySmall,
            color = semantic.textMuted
          )
        }
      }

      HorizontalDivider(color = semantic.cardBorder)

      // Offline Info Banner
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = semantic.infoBg,
        border = BorderStroke(1.dp, semantic.infoBorder)
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top
        ) {
          Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = semantic.incomeSolid,
            modifier = Modifier
              .size(18.dp)
              .padding(top = 1.dp)
          )
          Text(
            text = strings.backupInfoText,
            style = MaterialTheme.typography.bodySmall,
            color = semantic.infoText
          )
        }
      }

      // Action Buttons
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BackupActionButton(
          label = strings.downloadBackupBtn,
          leadingIcon = Icons.Filled.Download,
          trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          backgroundColor = semantic.incomeSolid,
          contentColor = Color.White,
          borderColor = null,
          testTag = "export_json_button",
          onClick = onExportJsonClick
        )

        BackupActionButton(
          label = strings.exportCsvBtn,
          leadingIcon = Icons.Filled.TableChart,
          trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          backgroundColor = semantic.exportSecondaryBg,
          contentColor = semantic.exportSecondaryText,
          borderColor = null,
          testTag = "export_csv_button",
          onClick = onExportCsvClick
        )

        BackupActionButton(
          label = strings.restoreBackupBtn,
          leadingIcon = Icons.Filled.Upload,
          trailingIcon = Icons.Filled.FolderOpen,
          backgroundColor = semantic.cardSurface,
          contentColor = semantic.restoreText,
          borderColor = semantic.restoreBorder,
          testTag = "restore_json_button",
          onClick = onRestoreJsonClick
        )
      }

      HorizontalDivider(color = semantic.cardBorder)

      // Storage Stats Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = strings.totalEntriesLabel,
          style = MaterialTheme.typography.bodySmall,
          color = semantic.textMuted
        )
        Text(
          text = FormatUtils.toLocaleDigits(totalEntriesCount, lang),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = semantic.textPrimary,
          modifier = Modifier.testTag("total_entries_count")
        )
      }

      // Danger Zone: Clear All Data
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable(onClick = onClearAllClick)
          .testTag("clear_all_button"),
        shape = RoundedCornerShape(16.dp),
        color = semantic.expenseBg,
        border = BorderStroke(1.dp, semantic.expenseBorder)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteForever,
            contentDescription = null,
            tint = semantic.expenseBadgeText,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.clearAllBtn,
            style = MaterialTheme.typography.labelLarge,
            color = semantic.expenseBadgeText
          )
        }
      }
    }
  }
}

@Composable
private fun BackupActionButton(
  label: String,
  leadingIcon: ImageVector,
  trailingIcon: ImageVector,
  backgroundColor: Color,
  contentColor: Color,
  borderColor: Color?,
  testTag: String,
  onClick: () -> Unit
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .height(56.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = backgroundColor,
    border = borderColor?.let { BorderStroke(1.5.dp, it) }
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f)
      ) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(21.dp)
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          color = contentColor
        )
      }
      Icon(
        imageVector = trailingIcon,
        contentDescription = null,
        tint = contentColor.copy(alpha = 0.85f),
        modifier = Modifier.size(20.dp)
      )
    }
  }
}
