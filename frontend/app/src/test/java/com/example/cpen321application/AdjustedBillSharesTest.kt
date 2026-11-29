package com.example.cpen321application

import org.junit.Assert.*
import org.junit.Test

class AdjustedBillSharesTest {
    @Test fun adjustmentsParseSignedAmountsExactly() {
        assertEquals(800L, adjustmentCents("8"))
        assertEquals(800L, adjustmentCents("+8"))
        assertEquals(-250L, adjustmentCents("-2.5"))
        assertEquals(-250L, adjustmentCents("−2.50"))
        assertEquals(0L, adjustmentCents(""))
        assertEquals(0L, adjustmentCents("-0"))
        listOf("8.001", "1e2", "--1", "+-1", "8$", "NaN", "10000000000.01").forEach { assertNull(adjustmentCents(it)) }
        assertEquals("", adjustmentText(0))
        assertEquals("8.00", adjustmentText(800))
        assertEquals("-2.00", adjustmentText(-200))
    }

    @Test fun adjustedSplitMatchesTheBackendExamples() {
        // One member's 8.00 drink on a 40.00 bill: everyone else pays 8.00, that member pays 16.00.
        assertEquals(listOf(BillShare("a", 800, adjustmentCents = 0), BillShare("b", 1600, adjustmentCents = 800),
            BillShare("c", 800, adjustmentCents = 0), BillShare("d", 800, adjustmentCents = 0)),
            adjustedBillShares(4000, listOf("a" to 0L, "b" to 800L, "c" to 0L, "d" to 0L)))
        val expected = listOf(BillShare("a", 367, adjustmentCents = 0), BillShare("b", 367, adjustmentCents = 0),
            BillShare("c", 266, adjustmentCents = -100))
        assertEquals(expected, adjustedBillShares(1000, listOf("c" to -100L, "a" to 0L, "b" to 0L)))
        assertEquals(expected, adjustedBillShares(1000, listOf("b" to 0L, "c" to -100L, "a" to 0L)))
    }

    @Test fun adjustedSplitWithoutAdjustmentsEqualsEqualSplit() {
        val ids = listOf("c", "a", "b")
        assertEquals(equalBillShares(1000, ids), adjustedBillShares(1000, ids.map { it to 0L })!!.map { it.copy(adjustmentCents = null) })
    }

    @Test fun adjustedSplitKeepsExactTotalsAndRejectsImpossibleAdjustments() {
        for (count in 1..100 step 9) {
            val adjustments = List(count) { index -> "member-$index" to listOf(199L, -1L, 0L)[index % 3] }
            for (total in listOf(100_000L, 1_234_567L, Money.MAX_MINOR)) {
                val shares = requireNotNull(adjustedBillShares(total, adjustments))
                assertEquals(total, shares.sumOf { it.amountCents })
                assertTrue(shares.all { it.amountCents >= 0 })
            }
        }
        assertNull(adjustedBillShares(1000, listOf("a" to 1001L, "b" to 0L)))
        assertNull(adjustedBillShares(1000, listOf("a" to -1050L, "b" to 0L)))
        assertEquals(listOf(BillShare("a", 800, adjustmentCents = 800), BillShare("b", 0, adjustmentCents = 0)),
            adjustedBillShares(800, listOf("a" to 800L, "b" to 0L)))
    }
}
