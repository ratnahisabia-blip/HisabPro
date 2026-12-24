package com.example.util

import com.example.data.AppLang
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object FormatUtils {
  private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

  fun toLocaleDigits(input: String, lang: AppLang): String {
    if (lang != AppLang.BN) return input
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '0'..'9') {
        sb.append(bnDigits[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun toLocaleDigits(value: Int, lang: AppLang): String =
    toLocaleDigits(value.toString(), lang)

  /**
   * Formats a number using the South Asian / Indian grouping system (e.g. 1,00,000 for 1 Lakh,
   * 1,00,00,000 for 1 Crore), matching `toLocaleString('en-IN')`.
   */
  fun formatSouthAsianNumber(value: Double): String {
    val absVal = abs(value)
    val symbols = DecimalFormatSymbols(Locale.US)
    val decFormat = DecimalFormat("0.##", symbols)
    val plain = decFormat.format(absVal)
    val parts = plain.split('.')
    val intPart = parts[0]
    val fracPart = if (parts.size > 1) parts[1] else null

    val groupedInt = groupSouthAsian(intPart)
    return if (fracPart != null && fracPart.isNotEmpty()) {
      "$groupedInt.$fracPart"
    } else {
      groupedInt
    }
  }

  private fun groupSouthAsian(digits: String): String {
    val len = digits.length
    if (len <= 3) return digits
    val lastThree = digits.substring(len - 3)
    var remaining = digits.substring(0, len - 3)
    val groups = mutableListOf<String>()
    while (remaining.length > 2) {
      groups.add(0, remaining.substring(remaining.length - 2))
      remaining = remaining.substring(0, remaining.length - 2)
    }
    if (remaining.isNotEmpty()) {
      groups.add(0, remaining)
    }
    return groups.joinToString(",") + "," + lastThree
  }

  fun formatMoney(amount: Double, lang: AppLang): String {
    val sign = if (amount < 0) "-" else ""
    val formatted = formatSouthAsianNumber(amount)
    return "${sign}৳ ${toLocaleDigits(formatted, lang)}"
  }

  fun formatPresetAmount(amount: Long, lang: AppLang): String {
    return toLocaleDigits(formatSouthAsianNumber(amount.toDouble()), lang)
  }

  fun getTodayKey(nowMillis: Long = System.currentTimeMillis()): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date(nowMillis))
  }

  fun formatDateLabel(dateKey: String, lang: AppLang): String {
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val date = try {
      parser.parse(dateKey)
    } catch (_: Exception) {
      null
    } ?: return toLocaleDigits(dateKey, lang)

    val locale = if (lang == AppLang.BN) Locale("bn", "BD") else Locale("en", "IN")
    val formatter = SimpleDateFormat("EEE, d MMM yyyy", locale)
    return toLocaleDigits(formatter.format(date), lang)
  }

  fun formatTime(timestampMillis: Long, lang: AppLang): String {
    val locale = if (lang == AppLang.BN) Locale("bn", "BD") else Locale("en", "IN")
    val formatter = SimpleDateFormat("h:mm a", locale)
    return toLocaleDigits(formatter.format(Date(timestampMillis)), lang)
  }

  fun formatCsvTime(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.US)
    return formatter.format(Date(timestampMillis))
  }

  fun toIsoUtc(timestampMillis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(timestampMillis))
  }

  fun parseIsoToMillis(iso: String?, fallbackDateKey: String? = null): Long {
    if (!iso.isNullOrBlank()) {
      val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss"
      )
      for (pattern in patterns) {
        try {
          val sdf = SimpleDateFormat(pattern, Locale.US)
          if (pattern.endsWith("'Z'")) {
            sdf.timeZone = TimeZone.getTimeZone("UTC")
          }
          val parsed = sdf.parse(iso)
          if (parsed != null) return parsed.time
        } catch (_: Exception) {
          // try next pattern
        }
      }
      iso.toLongOrNull()?.let { return it }
    }
    if (!fallbackDateKey.isNullOrBlank()) {
      try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = sdf.parse(fallbackDateKey)
        if (parsed != null) return parsed.time
      } catch (_: Exception) {
        // ignore
      }
    }
    return System.currentTimeMillis()
  }
}
