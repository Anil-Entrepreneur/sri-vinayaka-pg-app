package com.example

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Pure, testable helpers for fee validation, date/month formatting, and strict student-level
 * payment matching so one student's payment can never leak into another student's status.
 */
object PaymentSyncHelper {

    private val MONTH_TAG_REGEX = Regex("""Month\s*:\s*([A-Za-z]+\s+\d{4})""", RegexOption.IGNORE_CASE)
    private val MONTH_YEAR_REGEX = Regex("""\b(January|February|March|April|May|June|July|August|September|October|November|December)\s+(\d{4})\b""", RegexOption.IGNORE_CASE)

    fun normalizePhoneDigits(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.length > 10) digits.takeLast(10) else digits
    }

    /**
     * Validates a positive fee amount entered by the admin.
     * Returns parsed Double if valid (> 0), or null otherwise.
     */
    fun parseValidPositiveAmount(rawInput: String): Double? {
        val cleaned = rawInput.replace(",", "").replace("₹", "").trim()
        if (cleaned.isBlank()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (value.isNaN() || value.isInfinite() || value <= 0.0) return null
        return value
    }

    /**
     * Normalizes supported payment method labels to existing app conventions ("UPI" / "Cash").
     */
    fun normalizePaymentMethod(method: String): String {
        return when {
            method.trim().equals("Cash", ignoreCase = true) -> "Cash"
            else -> "UPI"
        }
    }

    /**
     * Converts a month string such as "December 2026" to a safe key like "2026_12".
     */
    fun monthKey(monthLabel: String): String {
        val parsed = runCatching {
            SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).apply { isLenient = false }.parse(monthLabel.trim())
        }.getOrNull()
        return if (parsed != null) {
            SimpleDateFormat("yyyy_MM", Locale.ENGLISH).format(parsed)
        } else {
            monthLabel.trim().lowercase(Locale.ENGLISH).replace(Regex("[^a-z0-9]+"), "_").trim('_')
        }
    }

    /**
     * Derives display month label ("MMMM yyyy") from a date or calendar.
     */
    fun formatMonthYear(date: Date): String {
        return SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(date)
    }

    fun formatDisplayDate(date: Date): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(date)
    }

    fun formatDisplayDate(year: Int, monthZeroIndexed: Int, dayOfMonth: Int): Pair<String, String> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
        return Pair(formatDisplayDate(cal.time), formatMonthYear(cal.time))
    }

    /**
     * Extracts billing month ("MMMM yyyy") from an income row's explicit month field,
     * remarks tag ("Month: December 2026"), or payment date ("21 Dec 2026" / "21 Dec 2026, 10:00 AM").
     */
    fun extractMonthFromIncomeFields(monthField: String, remarks: String, dateStr: String): String {
        val explicit = monthField.trim()
        if (explicit.isNotBlank() && MONTH_YEAR_REGEX.containsMatchIn(explicit)) {
            return normalizeMonthCapitalization(explicit)
        }

        val tagMatch = MONTH_TAG_REGEX.find(remarks)
        if (tagMatch != null) {
            return normalizeMonthCapitalization(tagMatch.groupValues[1])
        }

        val remarkMatch = MONTH_YEAR_REGEX.find(remarks)
        if (remarkMatch != null) {
            return normalizeMonthCapitalization(remarkMatch.value)
        }

        val trimmedDate = dateStr.trim()
        val formats = listOf(
            "dd MMM yyyy, hh:mm a",
            "dd MMM yyyy",
            "dd MMMM yyyy",
            "MMMM yyyy",
            "yyyy-MM-dd",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (pattern in formats) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.ENGLISH).apply { isLenient = true }
                val parsed = parser.parse(trimmedDate.replace("Sept ", "Sep "))
                if (parsed != null) {
                    return SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(parsed)
                }
            } catch (_: Exception) {
                // try next format
            }
        }
        return ""
    }

    private fun normalizeMonthCapitalization(raw: String): String {
        val parts = raw.trim().split(Regex("\\s+"))
        if (parts.size < 2) return raw.trim()
        val month = parts[0].lowercase(Locale.ENGLISH).replaceFirstChar { it.uppercase(Locale.ENGLISH) }
        return "$month ${parts[1]}"
    }

    /**
     * Checks whether a payment record strictly belongs to the specified student.
     * When [recordStudentId] is present, ONLY an exact ID match is accepted so two students
     * with similar names can never share payment statuses.
     */
    fun matchesStudentStrict(
        targetStudentId: String,
        targetStudentName: String,
        targetStudentPhone: String,
        recordStudentId: String,
        recordStudentName: String,
        recordStudentPhone: String = ""
    ): Boolean {
        val targetId = targetStudentId.trim()
        val recId = recordStudentId.trim()
        if (recId.isNotBlank() && targetId.isNotBlank()) {
            return recId.equals(targetId, ignoreCase = true)
        }
        val cleanTargetPhone = normalizePhoneDigits(targetStudentPhone)
        val cleanRecPhone = normalizePhoneDigits(recordStudentPhone)
        if (cleanTargetPhone.isNotBlank() && cleanRecPhone.isNotBlank()) {
            return cleanTargetPhone == cleanRecPhone
        }
        return targetStudentName.trim().isNotBlank() &&
            recordStudentName.trim().equals(targetStudentName.trim(), ignoreCase = true)
    }

    fun isSameMonth(recordMonth: String, recordDate: String, targetMonth: String): Boolean {
        val cleanTarget = targetMonth.trim()
        if (cleanTarget.isBlank()) return false
        if (recordMonth.trim().equals(cleanTarget, ignoreCase = true)) return true
        val derived = extractMonthFromIncomeFields(recordMonth, "", recordDate)
        return derived.equals(cleanTarget, ignoreCase = true)
    }
}
