package com.example.data

import com.example.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

class TransactionRepository(private val dao: TransactionDao) {
  val allTransactions: Flow<List<TransactionEntity>> = dao.observeAll()

  suspend fun addTransaction(
    mode: EntryMode,
    amount: Double,
    note: String
  ): TransactionEntity {
    val now = System.currentTimeMillis()
    val id = "tx_${now}_${Random.nextInt(100, 999)}"
    val entity = TransactionEntity(
      id = id,
      type = mode.rawValue,
      amount = amount,
      note = note.trim(),
      dateKey = FormatUtils.getTodayKey(now),
      timestampMillis = now
    )
    dao.insert(entity)
    return entity
  }

  suspend fun deleteById(id: String) {
    dao.deleteById(id)
  }

  suspend fun clearAll() {
    dao.deleteAll()
  }

  suspend fun exportToJson(): String = withContext(Dispatchers.Default) {
    val items = dao.getAllOnce()
    val txArray = JSONArray()
    for (tx in items) {
      val obj = JSONObject()
      obj.put("id", tx.id)
      obj.put("type", tx.type)
      obj.put("amount", tx.amount)
      obj.put("note", tx.note)
      obj.put("dateKey", tx.dateKey)
      obj.put("timestamp", FormatUtils.toIsoUtc(tx.timestampMillis))
      txArray.put(obj)
    }
    val payload = JSONObject()
    payload.put("app", "Daily Koti Taka")
    payload.put("version", 1)
    payload.put("exportedAt", FormatUtils.toIsoUtc(System.currentTimeMillis()))
    payload.put("transactions", txArray)
    payload.toString(2)
  }

  suspend fun exportToCsv(): String = withContext(Dispatchers.Default) {
    val items = dao.getAllOnce()
    val sb = StringBuilder()
    // UTF-8 BOM so Excel displays Bengali notes properly
    sb.append('\uFEFF')
    sb.append("Date,Time,Type,Amount,Note\n")
    for (tx in items) {
      val escapedNote = tx.note.replace("\"", "\"\"")
      val amountStr = if (tx.amount % 1.0 == 0.0) {
        tx.amount.toLong().toString()
      } else {
        tx.amount.toString()
      }
      sb.append(tx.dateKey).append(',')
        .append(FormatUtils.formatCsvTime(tx.timestampMillis)).append(',')
        .append(tx.type).append(',')
        .append(amountStr).append(',')
        .append('"').append(escapedNote).append('"')
        .append('\n')
    }
    sb.toString()
  }

  /**
   * Parses and merges JSON backups exported from either this Android app or the web version.
   * Deduplicates entries by `id` and skips malformed rows.
   * Returns the count of newly imported entries.
   */
  suspend fun importFromJson(rawJson: String): Result<Int> = withContext(Dispatchers.IO) {
    runCatching {
      val trimmed = rawJson.trim().removePrefix("\uFEFF")
      val array: JSONArray = when {
        trimmed.startsWith("[") -> JSONArray(trimmed)
        trimmed.startsWith("{") -> {
          val obj = JSONObject(trimmed)
          obj.optJSONArray("transactions")
            ?: throw IllegalArgumentException("Missing transactions array")
        }
        else -> throw IllegalArgumentException("Invalid JSON format")
      }

      val existingIds = dao.getAllIds().toHashSet()
      val toInsert = mutableListOf<TransactionEntity>()

      for (i in 0 until array.length()) {
        val item = array.optJSONObject(i) ?: continue
        val id = item.optString("id", "").trim()
        if (id.isEmpty() || !existingIds.add(id)) continue

        val amount = item.optDouble("amount", Double.NaN)
        if (amount.isNaN() || amount <= 0.0) continue

        val type = EntryMode.fromRaw(item.optString("type", "expense")).rawValue
        val note = item.optString("note", "").trim()
        val rawTimestamp = item.optString("timestamp", "")
        val dateKeyRaw = item.optString("dateKey", "")
        val millis = if (rawTimestamp.isNotEmpty()) {
          FormatUtils.parseIsoToMillis(rawTimestamp, dateKeyRaw)
        } else {
          val numericTs = item.optLong("timestampMillis", -1L)
          if (numericTs > 0L) numericTs else FormatUtils.parseIsoToMillis(null, dateKeyRaw)
        }
        val dateKey = if (dateKeyRaw.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
          dateKeyRaw
        } else {
          FormatUtils.getTodayKey(millis)
        }

        toInsert.add(
          TransactionEntity(
            id = id,
            type = type,
            amount = amount,
            note = note,
            dateKey = dateKey,
            timestampMillis = millis
          )
        )
      }

      if (toInsert.isNotEmpty()) {
        dao.insertAllIgnoreConflicts(toInsert)
      }
      toInsert.size
    }
  }
}
