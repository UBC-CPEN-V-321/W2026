package com.example.cpen321application

/** Equal shares of the final total; leftover cents go to members in a fixed order. */
internal fun equalSplit(input: SplitInput): ModeSplit {
    val base = finalTotalSplit(input)
    val selected = input.draft.selected
    val shares = base.total?.takeIf { selected.isNotEmpty() }?.let { equalBillShares(it, selected) }
    return base.copy(shares = shares.orEmpty())
}

/** Shares by percentage, once every selected member has one and they add up to 100%. */
internal fun percentageSplit(input: SplitInput): ModeSplit {
    val draft = input.draft
    val base = finalTotalSplit(input)
    val values = input.chosen.withValues { percentageBasisPoints(draft.percentages[it].orEmpty()) }
    val complete = values.size == draft.selected.size && values.sumOf { it.second } == 10000
    val shares = base.total?.takeIf { complete }?.let { percentageBillShares(it, values) }
    return base.copy(
        shares = shares.orEmpty(), savable = complete, percentageComplete = complete, percentageValues = values,
    )
}

/**
 * Bills saved by older versions only: adjustments are set aside, the rest is split equally,
 * and each adjustment is added back. New bills cannot use this mode.
 */
internal fun adjustedSplit(input: SplitInput): ModeSplit {
    val draft = input.draft
    val base = finalTotalSplit(input)
    val values = input.chosen.withValues { adjustmentCents(draft.adjustments[it].orEmpty(), input.digits) }
    val everyoneTyped = values.isNotEmpty() && values.size == draft.selected.size
    val shares = base.total?.takeIf { everyoneTyped }?.let { adjustedBillShares(it, values) }
    val editingAdjustedBill = input.bill?.splitMode == "adjusted"
    return base.copy(
        shares = shares.orEmpty(), savable = shares != null && editingAdjustedBill,
        adjustedComplete = shares != null, adjustmentValues = values,
    )
}

/** Pairs each member ID with its parsed value, leaving out the ones that cannot be read. */
internal fun <V : Any> List<String>.withValues(parse: (String) -> V?): List<Pair<String, V>> =
    mapNotNull { id -> parse(id)?.let { id to it } }
