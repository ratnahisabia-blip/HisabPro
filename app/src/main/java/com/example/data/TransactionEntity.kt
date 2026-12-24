package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EntryMode(val rawValue: String) {
  EXPENSE("expense"),
  INCOME("income");

  companion object {
    fun fromRaw(value: String?): EntryMode =
      if (value.equals("income", ignoreCase = true)) INCOME else EXPENSE
  }
}

val PRESET_AMOUNTS: List<Long> = listOf(
  10L, 20L, 50L, 100L,
  200L, 500L, 1_000L, 2_000L,
  5_000L, 10_000L, 50_000L, 100_000L
)

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey val id: String,
  val type: String, // "income" or "expense"
  val amount: Double,
  val note: String,
  val dateKey: String, // YYYY-MM-DD in local timezone
  val timestampMillis: Long
) {
  val isIncome: Boolean
    get() = type == EntryMode.INCOME.rawValue
}
