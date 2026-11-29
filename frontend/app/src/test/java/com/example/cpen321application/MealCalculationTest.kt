package com.example.cpen321application

import org.junit.Assert.*
import org.junit.Test

class MealCalculationTest {
    @Test fun mealUsesIndividualExtraRatesAndPretaxTips() {
        val result = calculateMeal(MealCalculation("15", listOf(MealMember("a", 2000), MealMember("b", 3000, "10"))))!!
        assertEquals(5000L, result.subtotal)
        assertEquals(550L, result.tax)
        assertEquals(750L, result.tip)
        assertEquals(listOf(BillShare("a", 2400), BillShare("b", 3900)), result.shares)
        assertEquals(result.total, result.shares.sumOf { it.amountCents })
    }

    @Test fun mealRoundsEachComponentAndValidatesInputs() {
        val result = calculateMeal(MealCalculation("10", listOf(MealMember("b", 5, "10"), MealMember("a", 0))))!!
        assertEquals(listOf(BillShare("a", 0), BillShare("b", 7)), result.shares)
        assertNull(calculateMeal(MealCalculation("101", listOf(MealMember("a", 100)))))
        assertNull(calculateMeal(MealCalculation("0", listOf(MealMember("a", 100, "-1")))))
        assertNull(calculateMeal(MealCalculation("0", listOf(MealMember("a", 0)))))
        assertNull(calculateMeal(MealCalculation("0", listOf(MealMember("a", Money.MAX_MINOR)))))
        assertNull(calculateMeal(MealCalculation("0", listOf(MealMember("a", 1), MealMember("a", 1)))))
    }

    @Test fun tipsUsePretaxCentsAndRoundHalfUp() {
        assertEquals(0L, tipCents(1000, "0"))
        assertEquals(100L, tipCents(1000, "10"))
        assertEquals(150L, tipCents(1000, "15"))
        assertEquals(200L, tipCents(1000, "20"))
        assertEquals(1L, tipCents(5, "10"))
        assertEquals(175L, tipCents(1000, "17.5"))
        assertEquals(Money.MAX_MINOR, tipCents(Money.MAX_MINOR, "100"))
        listOf("-1", "100.01", "1.001", "", "NaN").forEach { assertNull(tipCents(1000, it)) }
        val finalTotal = 1000L + 123L + tipCents(1000, "15")!!
        assertEquals(1273L, equalBillShares(finalTotal, listOf("a", "b", "c")).sumOf { it.amountCents })
    }

    @Test fun parsesDecimalMoneyExactly() {
        assertEquals(1L, Money.parse("0.01"))
        assertEquals(120L, Money.parse("1.2"))
        assertEquals(Money.MAX_MINOR, Money.parse("10000000000.00"))
        assertEquals(0L, Money.parse("0", true))
        listOf("0", "-1", "1.001", "1e3", "10000000000.01", "", "NaN").forEach { assertNull(Money.parse(it)) }
    }

    @Test fun moneyFormattingDoesNotDependOnDeviceLocale() {
        assertEquals("10.01", Money.format(1001))
        assertEquals("CAD 0.01", Money.display(1, "CAD"))
    }

    @Test fun groupAmountsFollowTheCurrencyDecimals() {
        assertEquals(0, Money.digits("KRW"))
        assertEquals(2, Money.digits("AUD"))
        assertEquals(15000L, Money.parse("15000", digits = 0))
        assertEquals(Money.MAX_MINOR, Money.parse("1000000000000", digits = 0))
        assertNull(Money.parse("15000.50", digits = 0))
        assertNull(Money.parse("1000000000001", digits = 0))
        assertEquals(1050L, Money.parse("10.50", digits = 2))
        assertEquals("15000", Money.format(15000, 0))
        assertEquals("KRW 15000", Money.display(15000, "KRW"))
        assertEquals("SGD 12.30", Money.display(1230, "SGD"))
    }
}
