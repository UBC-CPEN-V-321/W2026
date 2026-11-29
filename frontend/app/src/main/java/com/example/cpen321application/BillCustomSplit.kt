package com.example.cpen321application

/**
 * Custom amounts are a pretax meal, a split of the receipt's own tax and tip,
 * or the final shares of a bill saved by an older version.
 */
internal fun customSplit(input: SplitInput): ModeSplit {
    val draft = input.draft
    val members = input.chosen.withValues { Money.parse(draft.custom[it].orEmpty(), true, input.digits) }
        .map { (id, cents) -> MealMember(id, cents, draft.extraTaxRate(id)) }
    val assigned = members.sumOf { it.subtotalCents }
    if (!draft.usesFinalTotal) return mealSplit(draft, members).copy(assignedCents = assigned)
    val base = finalTotalSplit(input)
    val shares = if (draft.legacy) {
        members.map { BillShare(it.userId, it.subtotalCents) }
    } else {
        receiptShares(members, base.amounts)
    }
    return base.copy(shares = shares, assignedCents = assigned)
}

private fun BillDraft.extraTaxRate(id: String): String =
    if (extraEnabled[id] == true) extraRates.getOrDefault(id, "7") else "0"

// A meal is calculated once every selected member has a pretax amount.
private fun mealSplit(draft: BillDraft, members: List<MealMember>): ModeSplit {
    val meal = MealCalculation(draft.tipChoice, members).takeIf { members.size == draft.selected.size }
    val totals = meal?.let(::calculateMeal)
    return ModeSplit(totals?.total, totals?.amounts(), totals?.shares.orEmpty(), meal = meal, mealTotals = totals)
}

private fun MealTotals.amounts() = BillAmounts(total, subtotal, tax, tip)

// Each person's pretax amount plus their share of the receipt's tax and tip.
private fun receiptShares(members: List<MealMember>, amounts: BillAmounts?): List<BillShare> {
    if (amounts == null || members.sumOf { it.subtotalCents } != amounts.subtotalCents) return emptyList()
    return proportionalShares(members.associate { it.userId to it.subtotalCents }, amounts.taxCents + amounts.tipCents)
        .map { (id, cents) -> BillShare(id, cents) }
}
