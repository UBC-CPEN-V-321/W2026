package com.example.cpen321application

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LedgerDomainTest {
    private val today = LocalDate.of(2026, 10, 16)
    private fun input(amount: String = "12.34", currency: String = "CAD", date: String = "2026-10-15", merchant: String = "Coffee Corner") =
        LedgerInput(amount = amount, currency = currency, date = date, merchant = merchant, category = "Food")

    private fun record(id: String = "saved", input: LedgerInput = input(), converted: Long = 1234, base: String = "CAD") =
        LedgerRecord(id, input, Money.requireMinor(input.amount, input.currency),
            LedgerFx(base, "1", input.date, "Test rate", converted), createdAt = "2026-10-16T00:00:00Z", updatedAt = "2026-10-16T00:00:00Z")

    @Test fun validationUsesRealCalendarDatesAndUtcBoundary() {
        assertTrue(LedgerDomain.validate(input(date = "2024-02-29"), today).isEmpty())
        assertTrue(LedgerDomain.validate(input(date = "1999-01-04"), today).isEmpty())
        assertTrue(LedgerDomain.validate(input(date = "2026-10-16"), today).isEmpty())
        for (date in listOf("2026-02-29", "2026-04-31", "2026-13-01", "1999-01-03", "2026-10-17", "10/15/2026", "2026-1-01")) {
            assertTrue(date, LedgerDomain.validate(input(date = date), today).containsKey("date"))
        }
    }

    @Test fun normalizationRetainsMeaningWhileValidationCatchesUnsupportedValues() {
        val normalized = LedgerDomain.normalize(input().copy(kind = " Income ", currency = " cad ", merchant = "  Coffee   Corner ", category = " food ", notes = " note "))
        assertEquals("income", normalized.kind)
        assertEquals("CAD", normalized.currency)
        assertEquals("Coffee Corner", normalized.merchant)
        assertEquals("Food", normalized.category)
        assertEquals("note", normalized.notes)
        assertTrue(LedgerDomain.validate(normalized, today).isEmpty())
        val errors = LedgerDomain.validate(input().copy(kind = "refund", currency = "CHF", merchant = "x".repeat(121), category = "Unknown", notes = "a".repeat(1001)), today)
        assertTrue(errors.keys.containsAll(listOf("kind", "currency", "merchant", "category", "notes")))
    }

    @Test fun summaryUsesConvertedAmountsAndOnlyExpensesInCategories() {
        val expense = record(input = input(currency = "USD"), converted = 1700)
        val income = record("salary", input().copy(kind = "income", amount = "50.00", category = "Salary"), converted = 5000)
        val secondExpense = record("bus", input().copy(category = "Transport"), converted = 300)
        val summary = LedgerDomain.summary(listOf(expense, income, secondExpense), "CAD")
        assertEquals(2000L, summary.expenseMinor)
        assertEquals(5000L, summary.incomeMinor)
        assertEquals(3000L, summary.netMinor)
        assertEquals(mapOf("Food" to 1700L, "Transport" to 300L), summary.categories)
        assertEquals(listOf("2026-10-15"), summary.exchangeDates)
        assertEquals(3, summary.count)
        assertFalse(summary.categories.containsKey("Salary"))
    }

    @Test fun summariesRejectMixedReportingCurrenciesAndOverflow() {
        assertThrows(LedgerException::class.java) { LedgerDomain.summary(listOf(record(base = "USD")), "CAD") }
        assertThrows(LedgerException::class.java) { LedgerDomain.summary(listOf(record(converted = Long.MAX_VALUE), record("two", converted = 1)), "CAD") }
        assertEquals(0L, LedgerDomain.summary(emptyList(), "CAD").netMinor)
    }

    @Test fun duplicatesMatchMerchantVariantsAndNearbyDatesButRequireSameOriginalMoney() {
        val original = input(merchant = "Café Corner")
        assertEquals(100, LedgerDomain.duplicateScore(original, original.copy(merchant = "CAFE CORNER"))?.first)
        assertEquals(85, LedgerDomain.duplicateScore(original, original.copy(date = "2026-10-12"))?.first)
        assertNotNull(LedgerDomain.duplicateScore(original, original.copy(merchant = "POS Cafe Corner #123")))
        assertNull(LedgerDomain.duplicateScore(original, original.copy(date = "2026-10-11")))
        assertNull(LedgerDomain.duplicateScore(original, original.copy(kind = "income")))
        assertNull(LedgerDomain.duplicateScore(original, original.copy(currency = "USD")))
        assertNull(LedgerDomain.duplicateScore(original, original.copy(amount = "12.35")))
    }

    @Test fun blankMerchantIsOptionalButLengthIsBounded() {
        assertTrue(LedgerDomain.validate(input(merchant = ""), today).isEmpty())
        assertTrue(LedgerDomain.validate(input(merchant = "x".repeat(121)), today).containsKey("merchant"))
    }

    @Test fun genericMerchantTokensDoNotCreateFalseDuplicates() {
        assertNull(LedgerDomain.duplicateScore(input(merchant = "Blue Restaurant Shop"), input(merchant = "Red Restaurant Shop")))
        assertNull(LedgerDomain.duplicateScore(input(merchant = "POS VISA 123"), input(merchant = "CREDIT VISA 123")))
        assertNull(LedgerDomain.duplicateScore(input(merchant = " "), input(merchant = " ")))
    }

    @Test fun reviewFindsExistingAndSelectedBatchDuplicatesWithoutChangingSelection() {
        val first = LedgerImportRow("row1", input())
        val second = LedgerImportRow("row2", input())
        val review = LedgerDomain.review(listOf(first, second), listOf(record()))
        assertEquals(2, review.first().duplicates.size)
        assertTrue(review.first().duplicates.any { it.withinImport && it.id == "row2" })
        assertTrue(review.first().duplicates.any { !it.withinImport && it.id == "saved" })
        assertTrue(review.all { it.row.selected && !it.row.acknowledgeDuplicate })
        assertTrue(LedgerDomain.review(listOf(first, second.copy(selected = false)), emptyList()).first().duplicates.isEmpty())
    }
}
