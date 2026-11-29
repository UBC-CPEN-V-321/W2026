package com.example.cpen321application

/** Amounts and shares derived from a [BillDraft]; [valid] says whether it can be saved. */
internal data class BillCalculation(
    val total: Long?, val amounts: BillAmounts?, val meal: MealCalculation?, val mealTotals: MealTotals?,
    val assignedCents: Long, val percentageValues: List<Pair<String, Int>>, val percentageComplete: Boolean,
    val adjustmentValues: List<Pair<String, Long>>, val adjustedComplete: Boolean,
    val missingParticipants: List<String>, val shares: List<BillShare>, val valid: Boolean,
)

/** What one split mode produces. A mode leaves the fields it does not use at their defaults. */
internal data class ModeSplit(
    val total: Long?, val amounts: BillAmounts?, val shares: List<BillShare> = emptyList(),
    val savable: Boolean = true, val percentageComplete: Boolean = false, val adjustedComplete: Boolean = true,
    val meal: MealCalculation? = null, val mealTotals: MealTotals? = null, val assignedCents: Long = 0,
    val percentageValues: List<Pair<String, Int>> = emptyList(),
    val adjustmentValues: List<Pair<String, Long>> = emptyList(),
)

/** The draft and the selected participants who are still in the group. */
internal class SplitInput(val draft: BillDraft, val chosen: List<String>, val digits: Int, val bill: GroupBill?)

private val MODE_SPLITS: Map<String, (SplitInput) -> ModeSplit> = mapOf(
    "equal" to ::equalSplit,
    "percentage" to ::percentageSplit,
    "adjusted" to ::adjustedSplit,
    "custom" to ::customSplit,
)

/**
 * Only the chosen mode's inputs are read. Payer, participants and the share total are then checked
 * the same way for every mode.
 */
internal fun BillDraft.calculate(summary: GroupExpenseSummary, digits: Int, bill: GroupBill?): BillCalculation {
    val memberIds = summary.members.map { it.id }
    val input = SplitInput(this, memberIds.filter { it in selected }, digits, bill)
    val split = MODE_SPLITS.getOrDefault(mode, ::unknownModeSplit)(input)
    val missing = selected.filter { it !in memberIds }
    return BillCalculation(
        split.total, split.amounts, split.meal, split.mealTotals, split.assignedCents,
        split.percentageValues, split.percentageComplete, split.adjustmentValues, split.adjustedComplete,
        missing, split.shares, isSavable(split, memberIds, missing),
    )
}

private fun BillDraft.isSavable(split: ModeSplit, memberIds: List<String>, missing: List<String>): Boolean = listOf(
    split.savable,
    split.amounts != null,
    description.trim().isNotEmpty(),
    paidBy in memberIds,
    selected.isNotEmpty(),
    missing.isEmpty(),
    split.shares.size == selected.size,
    split.shares.sumOf { it.amountCents } == split.total,
).all { it }

// A mode this version does not know is shown with its total but cannot be saved.
private fun unknownModeSplit(input: SplitInput): ModeSplit = finalTotalSplit(input).copy(savable = false)

/** The typed final total with its tax and tip, before any shares. */
internal fun finalTotalSplit(input: SplitInput): ModeSplit {
    val total = Money.parse(input.draft.amount, digits = input.digits)
    return ModeSplit(total, typedAmounts(input.draft, total, input.digits))
}

// The total with its typed tax and tip; null when they are unreadable or leave no subtotal.
private fun typedAmounts(draft: BillDraft, total: Long?, digits: Int): BillAmounts? {
    val taxCents = Money.optional(draft.tax, digits)
    val tipCents = Money.optional(draft.tip, digits)
    if (total == null || taxCents == null || tipCents == null) return null
    return BillAmounts(total, total - taxCents - tipCents, taxCents, tipCents).takeIf { it.subtotalCents > 0 }
}
