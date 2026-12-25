package com.example.util

import java.security.MessageDigest
import java.security.SecureRandom
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale

object BengaliUtils {
  val MONTHS = listOf(
    "জানুয়ারী",
    "ফেব্রুয়ারী",
    "মার্চ",
    "এপ্রিল",
    "মে",
    "জুন",
    "জুলাই",
    "আগস্ট",
    "সেপ্টেম্বর",
    "অক্টোবর",
    "নভেম্বর",
    "ডিসেম্বর",
  )

  val YEARS = listOf("২০২৪", "২০২৫", "২০২৬", "২০২৭", "২০২৮", "২০২৯", "২০৩০")

  private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

  fun toBengaliDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '0'..'9') {
        sb.append(BENGALI_DIGITS[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun toBengaliDigits(value: Int): String = toBengaliDigits(value.toString())

  fun formatAmount(amount: Double): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    val formatted = if (amount % 1.0 == 0.0) {
      DecimalFormat("#,##0", symbols).format(amount.toLong())
    } else {
      DecimalFormat("#,##0.##", symbols).format(amount)
    }
    return toBengaliDigits(formatted)
  }

  fun formatTaka(amount: Double): String = "৳ ${formatAmount(amount)}"

  fun periodKey(month: String, year: String): String = "$month-$year"

  fun periodDisplay(month: String, year: String): String = "$month, $year"

  fun currentBengaliMonth(): String {
    val cal = Calendar.getInstance()
    val idx = cal.get(Calendar.MONTH).coerceIn(0, MONTHS.lastIndex)
    return MONTHS[idx]
  }

  fun currentBengaliYear(): String {
    val cal = Calendar.getInstance()
    val bnYear = toBengaliDigits(cal.get(Calendar.YEAR))
    return if (bnYear in YEARS) bnYear else "২০২৬"
  }

  fun todayBengaliDate(): String {
    val cal = Calendar.getInstance()
    val day = toBengaliDigits(cal.get(Calendar.DAY_OF_MONTH))
    val month = toBengaliDigits(cal.get(Calendar.MONTH) + 1)
    val year = toBengaliDigits(cal.get(Calendar.YEAR))
    return "$day/$month/$year"
  }

  fun todayIsoDate(): String {
    val cal = Calendar.getInstance()
    val y = cal.get(Calendar.YEAR)
    val m = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
    val d = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
    return "$y-$m-$d"
  }

  fun normalizeNumberInput(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
      val bnIndex = BENGALI_DIGITS.indexOf(ch)
      when {
        bnIndex >= 0 -> sb.append(('0' + bnIndex))
        ch in '0'..'9' || ch == '.' -> sb.append(ch)
      }
    }
    return sb.toString()
  }
}

object PasswordHasher {
  private const val SALT_BYTES = 16

  fun generateSaltHex(): String {
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    return salt.joinToString("") { "%02x".format(it) }
  }

  fun hash(password: String, saltHex: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = digest.digest("$saltHex:$password".toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  fun verify(password: String, saltHex: String, expectedHashHex: String): Boolean {
    val computed = hash(password, saltHex)
    return MessageDigest.isEqual(
      computed.toByteArray(Charsets.UTF_8),
      expectedHashHex.toByteArray(Charsets.UTF_8),
    )
  }
}
