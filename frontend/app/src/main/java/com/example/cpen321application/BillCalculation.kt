package com.example.cpen321application

/** Amounts and shares derived from a [BillDraft]; [valid] says whether it can be saved. */
internal data class BillCalculation(
    val total: Long?, val amounts: BillAmounts?, val meal: MealCalculation?, val mealTotals: MealTotals?,
    val assignedCents: Long, val percentageValues: List<Pair<String, Int>>, val percentageComplete: Boolean,
    val adjustmentValues: List<Pair<String, Long>>, val adjustedComplete: Boolean,
    val missingParticipants: List<String>, val shares: List<BillShare>, val valid: Boolean,
)

private val NEW_BILL_MODES = setOf("equal", "custom", "percentage")

// What one split mode produces. A mode leaves the fields it does not use at their defaults.
private data class ModeSplit(
    val total: Long?, val amounts: BillAmounts?, val shares: List<BillShare> = emptyList(),
    val complete: Boolean = true, val meal: MealCalculation? = null, val mealTotals: MealTotals? = null,
    val assignedCents: Long = 0, val percentageValues: List<Pair<String, Int>> = emptyList(),
    val adjustmentValues: List<Pair<String, Long>> = emptyList(),
)

/**
 * Only the chosen mode's inputs are read. Payer, participants and the share total are then checked
 * the same way for every mode.
 */
internal fun BillDraft.calculate(summary: GroupExpenseSummary, digits: Int, bill: GroupBill?): BillCalculation {
    val memberIds = summary.members.map { it.id }
    val chosen = memberIds.filter { it in selected }
    val split = when (mode) {
        "equal" -> equalSplit(digits)
        "percentage" -> percentageSplit(chosen, digits)
        "adjusted" -> adjustedSplit(chosen, digits)
        "custom" -> customSplit(chosen, digits)
        else -> finalTotalSplit(digits)
    }
    val missing = selected.filter { it !in memberIds }
    return BillCalculation(
        split.total, split.amounts, split.meal, split.mealTotals, split.assignedCents,
        split.percentageValues, mode == "percentage" && split.complete,
        split.adjustmentValues, mode != "adjusted" || split.complete,
        missing, split.shares, isSavable(split, memberIds, missing, bill),
    )
}

private fun BillDraft.isSavable(
    split: ModeSplit, memberIds: List<String>, missing: List<String>, bill: GroupBill?,
): Boolean {
    val total = split.total ?: return false
    val sharesMatch = split.shares.size == selected.size && split.shares.sumOf { it.amountCents } == total
    val peopleReady = selected.isNotEmpty() && missing.isEmpty() && paidBy in memberIds
    val inputsReady = description.trim().isNotEmpty() && split.complete && split.amounts != null
    return inputsReady && peopleReady && modeAllowed(bill) && sharesMatch
}

// Adjusted bills from older versions can still be edited, but new bills cannot use the mode.
private fun BillDraft.modeAllowed(bill: GroupBill?): Boolean =
    mode in NEW_BILL_MODES || (mode == "adjusted" && bill?.splitMode == "adjusted")

// The typed final total with its tax and tip, before any shares.
private fun BillDraft.finalTotalSplit(digits: Int): ModeSplit {
    val total = Money.parse(amount, digits = digits)
    return ModeSplit(total, typedAmounts(total, digits))
}

private fun BillDraft.equalSplit(digits: Int): ModeSplit {
    val base = finalTotalSplit(digits)
    val total = base.total ?: return base
    return if (selected.isEmpty()) base else base.copy(shares = equalBillShares(total, selected))
}

private fun BillDraft.percentageSplit(chosen: List<String>, digits: Int): ModeSplit {
    val base = finalTotalSplit(digits)
    val values = chosen.mapNotNull { id -> percentageBasisPoints(percentages[id].orEmpty())?.let { id to it } }
    val complete = values.size == selected.size && values.sumOf { it.second } == 10000
    val total = base.total
    val shares = if (total != null && complete && selected.isNotEmpty()) {
        percentageBillShares(total, values)
    } else {
        emptyList()
    }
    return base.copy(shares = shares, complete = complete, percentageValues = values)
}

// Legacy bills only: adjustments are set aside, the rest is split equally, and each adjustment is added back.
private fun BillDraft.adjustedSplit(chosen: List<String>, digits: Int): ModeSplit {
    val base = finalTotalSplit(digits)
    val values = chosen.mapNotNull { id -> adjustmentCents(adjustments[id].orEmpty(), digits)?.let { id to it } }
    val total = base.total
    val shares = if (total != null && selected.isNotEmpty() && values.size == selected.size) {
        adjustedBillShares(total, values)
    } else {
        null
    }
    return base.copy(shares = shares.orEmpty(), complete = shares != null, adjustmentValues = values)
}

// Custom amounts are a pretax meal, a split of the receipt's own tax and tip, or final shares from an older version.
private fun BillDraft.customSplit(chosen: List<String>, digits: Int): ModeSplit {
    val members = chosen.mapNotNull { id ->
        Money.parse(custom[id].orEmpty(), true, digits)?.let { MealMember(id, it, extraTaxRate(id)) }
    }
    val assigned = members.sumOf { it.subtotalCents }
    if (!usesFinalTotal) return mealSplit(members).copy(assignedCents = assigned)
    val base = finalTotalSplit(digits)
    val shares = if (legacy) {
        members.map { BillShare(it.userId, it.subtotalCents) }
    } else {
        receiptShares(members, base.amounts)
    }
    return base.copy(shares = shares, assignedCents = assigned)
}

private fun BillDraft.extraTaxRate(id: String): String = if (extraEnabled[id] == true) extraRates[id] ?: "7" else "0"

// A meal is calculated once every selected member has a pretax amount.
private fun BillDraft.mealSplit(members: List<MealMember>): ModeSplit {
    val meal = MealCalculation(tipChoice, members).takeIf { members.size == selected.size }
    val totals = meal?.let { calculateMeal(it) }
    val amounts = totals?.let { BillAmounts(it.total, it.subtotal, it.tax, it.tip) }
    return ModeSplit(totals?.total, amounts, totals?.shares.orEmpty(), meal = meal, mealTotals = totals)
}

// The total with its typed tax and tip; null when they are unreadable or leave no subtotal.
private fun BillDraft.typedAmounts(total: Long?, digits: Int): BillAmounts? {
    val taxCents = Money.optional(tax, digits)
    val tipCents = Money.optional(tip, digits)
    if (total == null || taxCents == null || tipCents == null) return null
    return BillAmounts(total, total - taxCents - tipCents, taxCents, tipCents).takeIf { it.subtotalCents > 0 }
}

// Each person's pretax amount plus their share of the receipt's tax and tip.
private fun receiptShares(members: List<MealMember>, amounts: BillAmounts?): List<BillShare> {
    if (amounts == null || members.sumOf { it.subtotalCents } != amounts.subtotalCents) return emptyList()
    return proportionalShares(members.associate { it.userId to it.subtotalCents }, amounts.taxCents + amounts.tipCents)
        .map { (id, cents) -> BillShare(id, cents) }
}
