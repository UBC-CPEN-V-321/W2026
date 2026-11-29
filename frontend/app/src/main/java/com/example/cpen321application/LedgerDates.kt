package com.example.cpen321application

import java.time.DateTimeException
import java.time.LocalDate

private val earliestLedgerDate = LocalDate.of(1999, 1, 4)
private val isoDatePattern = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")

/** Strict ISO dates; business callers choose their upper and optional lower bounds. */
internal fun validLedgerDate(value: String, through: LocalDate, from: LocalDate = earliestLedgerDate): Boolean {
    if (!isoDatePattern.matches(value)) return false
    val date = try { LocalDate.parse(value) } catch (_: DateTimeException) { return false }
    return date in maxOf(from, earliestLedgerDate)..through
}
