package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.PendingDialog
import com.example.ui.ToastKind
import com.example.ui.ToastMessage
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AppTheme
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Rose400

@Composable
fun FloatingUndoToast(
  toast: ToastMessage?,
  undoLabel: String,
  onUndoClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val semantic = AppTheme.semantic

  AnimatedVisibility(
    visible = toast != null,
    enter = fadeIn() + slideInVertically(
      initialOffsetY = { it / 2 },
      animationSpec = spring(stiffness = Spring.StiffnessMedium)
    ),
    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
    modifier = modifier
  ) {
    val activeToast = toast ?: return@AnimatedVisibility
    val dotColor = when (activeToast.kind) {
      ToastKind.INCOME -> Emerald400
      ToastKind.EXPENSE, ToastKind.ERROR -> Rose400
      ToastKind.INFO -> semantic.walletGold
    }

    Surface(
      modifier = Modifier
        .padding(horizontal = 16.dp)
        .fillMaxWidth()
        .widthIn(max = 420.dp)
        .shadow(16.dp, RoundedCornerShape(18.dp))
        .testTag("toast_banner"),
      shape = RoundedCornerShape(18.dp),
      color = semantic.toastBg
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(dotColor)
          )
          Text(
            text = activeToast.message,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = semantic.toastText
          )
        }

        if (activeToast.showUndo) {
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.18f))
              .clickable(onClick = onUndoClick)
              .testTag("toast_undo_button")
              .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = undoLabel,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = semantic.walletGold
            )
          }
        }
      }
    }
  }
}

@Composable
fun ConfirmActionDialog(
  pendingDialog: PendingDialog?,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit
) {
  if (pendingDialog == null) return
  val semantic = AppTheme.semantic

  val title = when (pendingDialog) {
    is PendingDialog.DeleteEntry -> strings.deleteConfirmTitle
    is PendingDialog.ClearAll -> strings.clearConfirmTitle
  }
  val desc = when (pendingDialog) {
    is PendingDialog.DeleteEntry -> strings.deleteConfirmDesc
    is PendingDialog.ClearAll -> strings.clearConfirmDesc
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .padding(horizontal = 28.dp)
        .fillMaxWidth()
        .widthIn(max = 340.dp)
        .testTag("confirm_dialog"),
      shape = RoundedCornerShape(28.dp),
      color = semantic.cardSurface,
      shadowElevation = 24.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(semantic.expenseBadgeBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Filled.WarningAmber,
            contentDescription = null,
            tint = semantic.expenseSolid,
            modifier = Modifier.size(28.dp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = semantic.textPrimary,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = desc,
          style = MaterialTheme.typography.bodySmall,
          color = semantic.textMuted,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = semantic.subtleSurface,
              contentColor = semantic.textSecondary
            ),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("dialog_cancel_button")
          ) {
            Text(
              text = strings.cancelBtn,
              style = MaterialTheme.typography.labelLarge
            )
          }

          Button(
            onClick = onConfirm,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = semantic.expenseSolid,
              contentColor = Color.White
            ),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("dialog_confirm_button")
          ) {
            Text(
              text = strings.confirmDeleteBtn,
              style = MaterialTheme.typography.labelLarge
            )
          }
        }
      }
    }
  }
}
