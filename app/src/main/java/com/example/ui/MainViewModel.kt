package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppLang
import com.example.data.EntryMode
import com.example.data.PreferencesRepository
import com.example.data.TransactionEntity
import com.example.data.TransactionRepository
import com.example.ui.i18n.stringsFor
import com.example.util.FormatUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
  HOME,
  HISTORY,
  BACKUP
}

enum class ToastKind {
  INCOME,
  EXPENSE,
  INFO,
  ERROR
}

data class ToastMessage(
  val message: String,
  val kind: ToastKind,
  val showUndo: Boolean = false
)

data class DailyGroupSummary(
  val dateKey: String,
  val income: Double,
  val expense: Double,
  val count: Int
) {
  val net: Double
    get() = income - expense
}

sealed interface PendingDialog {
  data class DeleteEntry(val id: String) : PendingDialog
  data object ClearAll : PendingDialog
}

data class MainUiState(
  val lang: AppLang = AppLang.BN,
  val activeTab: AppTab = AppTab.HOME,
  val mode: EntryMode = EntryMode.EXPENSE,
  val noteInput: String = "",
  val customAmountInput: String = "",
  val todayKey: String = FormatUtils.getTodayKey(),
  val todayIncome: Double = 0.0,
  val todayExpense: Double = 0.0,
  val allTimeIncome: Double = 0.0,
  val allTimeExpense: Double = 0.0,
  val todayTransactions: List<TransactionEntity> = emptyList(),
  val dailyGroups: List<DailyGroupSummary> = emptyList(),
  val totalEntriesCount: Int = 0,
  val toast: ToastMessage? = null,
  val pendingDialog: PendingDialog? = null
) {
  val todayBalance: Double
    get() = todayIncome - todayExpense

  val allTimeBalance: Double
    get() = allTimeIncome - allTimeExpense
}

private data class LocalFormState(
  val activeTab: AppTab = AppTab.HOME,
  val mode: EntryMode = EntryMode.EXPENSE,
  val noteInput: String = "",
  val customAmountInput: String = "",
  val toast: ToastMessage? = null,
  val pendingDialog: PendingDialog? = null
)

class MainViewModel(
  private val transactionRepository: TransactionRepository,
  private val preferencesRepository: PreferencesRepository
) : ViewModel() {

  private val formState = MutableStateFlow(LocalFormState())
  private var lastAddedId: String? = null
  private var toastJob: Job? = null

  val uiState: StateFlow<MainUiState> = combine(
    transactionRepository.allTransactions,
    preferencesRepository.languageFlow,
    formState
  ) { transactions, lang, form ->
    val todayKey = FormatUtils.getTodayKey()
    var todayInc = 0.0
    var todayExp = 0.0
    var allInc = 0.0
    var allExp = 0.0
    val todayList = mutableListOf<TransactionEntity>()
    val groupMap = LinkedHashMap<String, MutableList<TransactionEntity>>()

    for (tx in transactions) {
      if (tx.isIncome) {
        allInc += tx.amount
        if (tx.dateKey == todayKey) todayInc += tx.amount
      } else {
        allExp += tx.amount
        if (tx.dateKey == todayKey) todayExp += tx.amount
      }
      if (tx.dateKey == todayKey) {
        todayList.add(tx)
      }
      groupMap.getOrPut(tx.dateKey) { mutableListOf() }.add(tx)
    }

    val dailyGroups = groupMap.entries
      .sortedByDescending { it.key }
      .map { (dateKey, list) ->
        var inc = 0.0
        var exp = 0.0
        for (item in list) {
          if (item.isIncome) inc += item.amount else exp += item.amount
        }
        DailyGroupSummary(
          dateKey = dateKey,
          income = inc,
          expense = exp,
          count = list.size
        )
      }

    MainUiState(
      lang = lang,
      activeTab = form.activeTab,
      mode = form.mode,
      noteInput = form.noteInput,
      customAmountInput = form.customAmountInput,
      todayKey = todayKey,
      todayIncome = todayInc,
      todayExpense = todayExp,
      allTimeIncome = allInc,
      allTimeExpense = allExp,
      todayTransactions = todayList,
      dailyGroups = dailyGroups,
      totalEntriesCount = transactions.size,
      toast = form.toast,
      pendingDialog = form.pendingDialog
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = MainUiState()
  )

  fun toggleLanguage() {
    val next = if (uiState.value.lang == AppLang.BN) AppLang.EN else AppLang.BN
    viewModelScope.launch {
      preferencesRepository.setLanguage(next)
    }
  }

  fun selectTab(tab: AppTab) {
    formState.value = formState.value.copy(activeTab = tab)
  }

  fun setMode(mode: EntryMode) {
    formState.value = formState.value.copy(mode = mode)
  }

  fun onNoteChanged(text: String) {
    formState.value = formState.value.copy(noteInput = text)
  }

  fun onCustomAmountChanged(text: String) {
    val filtered = text.filter { it.isDigit() || it == '.' }
    val dotCount = filtered.count { it == '.' }
    if (dotCount <= 1) {
      formState.value = formState.value.copy(customAmountInput = filtered)
    }
  }

  fun addPresetAmount(amount: Long) {
    addAmount(amount.toDouble())
  }

  fun addCustomAmount() {
    val raw = formState.value.customAmountInput.trim()
    val normalized = normalizeDigitsToEnglish(raw)
    val parsed = normalized.toDoubleOrNull()
    if (parsed == null || parsed <= 0.0) {
      val s = stringsFor(uiState.value.lang)
      showToast(s.invalidAmount, ToastKind.ERROR, showUndo = false)
      return
    }
    addAmount(parsed)
  }

  private fun addAmount(amount: Double) {
    val current = formState.value
    val lang = uiState.value.lang
    val s = stringsFor(lang)
    val note = current.noteInput.trim()
    val mode = current.mode

    viewModelScope.launch {
      val saved = transactionRepository.addTransaction(mode, amount, note)
      lastAddedId = saved.id
      formState.value = formState.value.copy(
        noteInput = "",
        customAmountInput = ""
      )
      val prefix = if (mode == EntryMode.INCOME) s.addedIncomeToast else s.addedExpenseToast
      val kind = if (mode == EntryMode.INCOME) ToastKind.INCOME else ToastKind.EXPENSE
      showToast(
        message = "$prefix ${FormatUtils.formatMoney(amount, lang)}",
        kind = kind,
        showUndo = true
      )
    }
  }

  fun undoLastTransaction() {
    val idToUndo = lastAddedId ?: return
    lastAddedId = null
    val s = stringsFor(uiState.value.lang)
    viewModelScope.launch {
      transactionRepository.deleteById(idToUndo)
      showToast(s.undoneToast, ToastKind.INFO, showUndo = false)
    }
  }

  fun requestDeleteEntry(id: String) {
    formState.value = formState.value.copy(pendingDialog = PendingDialog.DeleteEntry(id))
  }

  fun requestClearAll() {
    formState.value = formState.value.copy(pendingDialog = PendingDialog.ClearAll)
  }

  fun dismissDialog() {
    formState.value = formState.value.copy(pendingDialog = null)
  }

  fun confirmPendingDialog() {
    val dialog = formState.value.pendingDialog ?: return
    val s = stringsFor(uiState.value.lang)
    formState.value = formState.value.copy(pendingDialog = null)

    viewModelScope.launch {
      when (dialog) {
        is PendingDialog.DeleteEntry -> {
          transactionRepository.deleteById(dialog.id)
          if (lastAddedId == dialog.id) lastAddedId = null
        }
        is PendingDialog.ClearAll -> {
          transactionRepository.clearAll()
          lastAddedId = null
        }
      }
      showToast(s.deletedToast, ToastKind.INFO, showUndo = false)
    }
  }

  suspend fun buildJsonBackup(): String = transactionRepository.exportToJson()

  suspend fun buildCsvBackup(): String = transactionRepository.exportToCsv()

  fun notifyBackupResult(success: Boolean) {
    val s = stringsFor(uiState.value.lang)
    if (success) {
      showToast(s.backupSuccess, ToastKind.INCOME, showUndo = false)
    } else {
      showToast(s.backupError, ToastKind.ERROR, showUndo = false)
    }
  }

  fun importJsonBackup(rawJson: String) {
    val lang = uiState.value.lang
    val s = stringsFor(lang)
    viewModelScope.launch {
      val result = transactionRepository.importFromJson(rawJson)
      result.fold(
        onSuccess = { importedCount ->
          if (importedCount > 0) {
            val countStr = FormatUtils.toLocaleDigits(importedCount, lang)
            showToast("${s.restoreSuccessPrefix} $countStr", ToastKind.INCOME, showUndo = false)
          } else {
            showToast(s.restoreNothingNew, ToastKind.INFO, showUndo = false)
          }
        },
        onFailure = {
          showToast(s.restoreError, ToastKind.ERROR, showUndo = false)
        }
      )
    }
  }

  fun showToast(message: String, kind: ToastKind, showUndo: Boolean) {
    toastJob?.cancel()
    formState.value = formState.value.copy(
      toast = ToastMessage(message = message, kind = kind, showUndo = showUndo)
    )
    toastJob = viewModelScope.launch {
      delay(if (showUndo) 4_000L else 2_600L)
      formState.value = formState.value.copy(toast = null)
    }
  }

  private fun normalizeDigitsToEnglish(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      when (ch) {
        in '০'..'৯' -> sb.append(('0' + (ch - '০')))
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  class Factory(
    private val transactionRepository: TransactionRepository,
    private val preferencesRepository: PreferencesRepository
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
        return MainViewModel(transactionRepository, preferencesRepository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
