package com.example.cpen321application

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerCurrencyTest {
    @Test fun decimalAmountsAreExactAndCanonical() {
        assertEquals(29L, Money.requireMinor("0.29", "CAD"))
        assertEquals(1230L, Money.requireMinor("0012.3", "USD"))
        assertEquals(12L, Money.requireMinor("12", "JPY"))
        assertEquals("0.29", Money.format(29, "CAD"))
        assertEquals("-0.01", Money.format(-1, "EUR"))
        assertEquals("12.30", LedgerDomain.normalize(LedgerInput(amount = "0012.3", currency = "CAD")).amount)
        assertEquals(Money.MAX_MINOR, Money.requireMinor("10000000000.00", "CAD"))
        assertEquals(Money.MAX_MINOR, Money.requireMinor("1000000000000", "JPY"))
    }

    @Test fun moneyRejectsSignsScientificNotationAndExtraPrecision() {
        for (amount in listOf("0", "-1", "+1", "1e3", "NaN", "Infinity", "1,000.00", ".5", "1.", "1.001", "10000000000.01")) {
            assertThrows(amount, LedgerException::class.java) { Money.requireMinor(amount, "CAD") }
        }
        assertThrows(LedgerException::class.java) { Money.requireMinor("1.00", "JPY") }
        assertThrows(LedgerException::class.java) { Money.requireMinor("1", "ABC") }
    }

    @Test fun fxUsesDecimalHalfUpAndCurrencyPrecision() {
        assertEquals(1L, LedgerDomain.convertMinor(1, "USD", "CAD", "0.5"))
        assertEquals(0L, LedgerDomain.convertMinor(1, "USD", "JPY", "1"))
        assertEquals(2L, LedgerDomain.convertMinor(100, "USD", "JPY", "1.5"))
        assertEquals(125L, LedgerDomain.convertMinor(1, "JPY", "CAD", "1.25"))
        assertEquals(29L, LedgerDomain.convertMinor(29, "USD", "CAD", "1"))
        assertEquals(1375L, LedgerDomain.convertMinor(1000, "USD", "CAD", "1.375"))
    }

    @Test fun fxRejectsInvalidRatesAndUnsafeResults() {
        for (rate in listOf("0", "-1", "1e3", "NaN", "0.0000000000001")) {
            assertThrows(LedgerException::class.java) { LedgerDomain.convertMinor(100, "USD", "CAD", rate) }
        }
        assertThrows(LedgerException::class.java) { LedgerDomain.convertMinor(1_000_000_000_000, "JPY", "CAD", "1000000000") }
    }

    @Test fun addedCurrenciesUseTheirOwnPrecision() {
        assertEquals(listOf("CAD", "USD", "EUR", "GBP", "CNY", "JPY", "AUD", "HKD", "SGD", "KRW", "MXN", "INR"), LedgerDomain.currencies)
        assertEquals(listOf("JPY", "KRW"), LedgerDomain.currencies.filter { Money.digits(it) == 0 })
        assertEquals(15000L, Money.requireMinor("15000", "KRW"))
        assertThrows(LedgerException::class.java) { Money.requireMinor("15000.5", "KRW") }
        assertEquals(24999L, Money.requireMinor("249.99", "INR"))
        assertEquals("15000", Money.format(15000, "KRW"))
        assertEquals("249.99", Money.format(24999, "MXN"))
        assertEquals(1470L, LedgerDomain.convertMinor(15000, "KRW", "CAD", "0.00098"))
        assertTrue(LedgerDomain.validate(LedgerInput("expense", "15000.5", "KRW", "2026-10-10", "Shop", "Food", ""))
            .getValue("amount").contains("whole KRW"))
    }
}
