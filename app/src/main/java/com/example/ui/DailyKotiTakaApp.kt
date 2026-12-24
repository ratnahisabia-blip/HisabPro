package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLang
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.FloatingUndoToast
import com.example.ui.components.HeaderWithSummary
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.BackupTabContent
import com.example.ui.screens.HistoryTabContent
import com.example.ui.screens.HomeTabContent
import com.example.ui.theme.AppTheme
import com.example.ui.theme.DailyKotiTakaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DailyKotiTakaApp(viewModel: MainViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val isBengali = uiState.lang == AppLang.BN
  val strings = stringsFor(uiState.lang)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val scrollState = rememberScrollState()

  // Handle back press on secondary tabs by returning to Home
  BackHandler(enabled = uiState.activeTab != AppTab.HOME) {
    viewModel.selectTab(AppTab.HOME)
  }

  // Smoothly scroll to top when switching tabs
  LaunchedEffect(uiState.activeTab) {
    scrollState.animateScrollTo(0)
  }

  // SAF Launcher: Export JSON (zero storage permissions needed)
  val exportJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch {
        val ok = runCatching {
          val json = viewModel.buildJsonBackup()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(json.toByteArray(Charsets.UTF_8))
              out.flush()
            } ?: error("Failed to open output stream")
          }
        }.isSuccess
        viewModel.notifyBackupResult(ok)
      }
    }
  }

  // SAF Launcher: Export CSV for Excel (zero storage permissions needed)
  val exportCsvLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch {
        val ok = runCatching {
          val csv = viewModel.buildCsvBackup()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(csv.toByteArray(Charsets.UTF_8))
              out.flush()
            } ?: error("Failed to open output stream")
          }
        }.isSuccess
        viewModel.notifyBackupResult(ok)
      }
    }
  }

  // SAF Launcher: Restore JSON Backup (zero storage permissions needed)
  val importJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch {
        val text = runCatching {
          withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
              it.readText()
            } ?: ""
          }
        }.getOrDefault("")
        viewModel.importJsonBackup(text)
      }
    }
  }

  DailyKotiTakaTheme(isBengali = isBengali) {
    val semantic = AppTheme.semantic

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        Column {
          HorizontalDivider(color = semantic.cardBorder, thickness = 1.dp)
          NavigationBar(
            containerColor = semantic.cardSurface,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 0.dp
          ) {
            NavigationBarItem(
              selected = uiState.activeTab == AppTab.HOME,
              onClick = { viewModel.selectTab(AppTab.HOME) },
              icon = {
                Icon(
                  imageVector = if (uiState.activeTab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                  contentDescription = strings.navHome
                )
              },
              label = {
                Text(
                  text = strings.navHome,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (uiState.activeTab == AppTab.HOME) FontWeight.Bold else FontWeight.Medium
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = semantic.incomeBadgeText,
                selectedTextColor = semantic.incomeBadgeText,
                indicatorColor = semantic.incomeBg,
                unselectedIconColor = semantic.navInactive,
                unselectedTextColor = semantic.navInactive
              ),
              modifier = Modifier.testTag("nav_home")
            )

            NavigationBarItem(
              selected = uiState.activeTab == AppTab.HISTORY,
              onClick = { viewModel.selectTab(AppTab.HISTORY) },
              icon = {
                Icon(
                  imageVector = if (uiState.activeTab == AppTab.HISTORY) Icons.Filled.History else Icons.Outlined.History,
                  contentDescription = strings.navHistory
                )
              },
              label = {
                Text(
                  text = strings.navHistory,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (uiState.activeTab == AppTab.HISTORY) FontWeight.Bold else FontWeight.Medium
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = semantic.incomeBadgeText,
                selectedTextColor = semantic.incomeBadgeText,
                indicatorColor = semantic.incomeBg,
                unselectedIconColor = semantic.navInactive,
                unselectedTextColor = semantic.navInactive
              ),
              modifier = Modifier.testTag("nav_history")
            )

            NavigationBarItem(
              selected = uiState.activeTab == AppTab.BACKUP,
              onClick = { viewModel.selectTab(AppTab.BACKUP) },
              icon = {
                Icon(
                  imageVector = if (uiState.activeTab == AppTab.BACKUP) Icons.Filled.Storage else Icons.Outlined.Storage,
                  contentDescription = strings.navBackup
                )
              },
              label = {
                Text(
                  text = strings.navBackup,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (uiState.activeTab == AppTab.BACKUP) FontWeight.Bold else FontWeight.Medium
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = semantic.incomeBadgeText,
                selectedTextColor = semantic.incomeBadgeText,
                indicatorColor = semantic.incomeBg,
                unselectedIconColor = semantic.navInactive,
                unselectedTextColor = semantic.navInactive
              ),
              modifier = Modifier.testTag("nav_backup")
            )
          }
        }
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(bottom = innerPadding.calculateBottomPadding())
          .imePadding()
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          HeaderWithSummary(
            strings = strings,
            lang = uiState.lang,
            todayKey = uiState.todayKey,
            todayBalance = uiState.todayBalance,
            todayIncome = uiState.todayIncome,
            todayExpense = uiState.todayExpense,
            allTimeBalance = uiState.allTimeBalance,
            onToggleLanguage = viewModel::toggleLanguage
          )

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 560.dp)
              .padding(horizontal = 16.dp, vertical = 16.dp)
          ) {
            Crossfade(
              targetState = uiState.activeTab,
              label = "tab_crossfade"
            ) { tab ->
              when (tab) {
                AppTab.HOME -> HomeTabContent(
                  strings = strings,
                  lang = uiState.lang,
                  mode = uiState.mode,
                  noteInput = uiState.noteInput,
                  customAmountInput = uiState.customAmountInput,
                  todayTransactions = uiState.todayTransactions,
                  onModeSelected = viewModel::setMode,
                  onNoteChanged = viewModel::onNoteChanged,
                  onCustomAmountChanged = viewModel::onCustomAmountChanged,
                  onPresetClick = viewModel::addPresetAmount,
                  onAddCustomClick = viewModel::addCustomAmount,
                  onDeleteRequest = viewModel::requestDeleteEntry
                )

                AppTab.HISTORY -> HistoryTabContent(
                  strings = strings,
                  lang = uiState.lang,
                  allTimeIncome = uiState.allTimeIncome,
                  allTimeExpense = uiState.allTimeExpense,
                  dailyGroups = uiState.dailyGroups
                )

                AppTab.BACKUP -> BackupTabContent(
                  strings = strings,
                  lang = uiState.lang,
                  totalEntriesCount = uiState.totalEntriesCount,
                  onExportJsonClick = {
                    exportJsonLauncher.launch("daily_koti_taka_backup_${uiState.todayKey}.json")
                  },
                  onExportCsvClick = {
                    exportCsvLauncher.launch("daily_koti_taka_${uiState.todayKey}.csv")
                  },
                  onRestoreJsonClick = {
                    importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                  },
                  onClearAllClick = viewModel::requestClearAll
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(72.dp))
        }

        // Floating Toast with Undo above the Bottom Navigation Bar
        FloatingUndoToast(
          toast = uiState.toast,
          undoLabel = strings.undoBtn,
          onUndoClick = viewModel::undoLastTransaction,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 14.dp)
        )

        // Confirmation Dialog for Single Entry Delete / Clear All Data
        ConfirmActionDialog(
          pendingDialog = uiState.pendingDialog,
          strings = strings,
          onDismiss = viewModel::dismissDialog,
          onConfirm = viewModel::confirmPendingDialog
        )
      }
    }
  }
}
