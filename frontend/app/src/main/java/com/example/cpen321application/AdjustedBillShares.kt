package com.example.cpen321application

/** Signed adjustment such as "8", "+8" or "-2.50" in cents; blank means none. Null when unreadable. */
internal fun adjustmentCents(text: String, digits: Int = 2): Long? {
    val trimmed = text.trim().replace('−', '-')
    if (trimmed.isEmpty()) return 0L
    if (!Regex("[+-]?[0-9]+(\\.[0-9]+)?").matches(trimmed)) return null
    val unsigned = if (trimmed.first() in "+-") trimmed.substring(1) else trimmed
    val cents = Money.parse(unsigned, allowZero = true, digits = digits) ?: return null
    return if (trimmed.startsWith("-")) -cents else cents
}

/** Text for an edit form: blank for no adjustment, "8.00" or "-2.00" otherwise. */
internal fun adjustmentText(cents: Long, digits: Int = 2): String =
    if (cents == 0L) "" else Money.format(cents, digits)

/**
 * Mirrors the backend "adjusted" split: set the adjustments aside, split the rest equally (extra cents by
 * ascending member ID), then add each adjustment back. Null when the adjustments exceed the total or a
 * deduction would make a share negative.
 */
internal fun adjustedBillShares(totalCents: Long, adjustments: List<Pair<String, Long>>): List<BillShare>? {
    require(totalCents in 1..Money.MAX_MINOR)
    require(adjustments.size in 1..100)
    require(adjustments.map { it.first }.distinct().size == adjustments.size)
    val sorted = adjustments.sortedBy { it.first }
    val pool = totalCents - sorted.sumOf { it.second }
    if (pool < 0) return null
    val allocations = allocateBillCents(pool, sorted.associate { it.first to 1L })
    val shares = sorted.map { (id, adjustment) ->
        BillShare(id, allocations.getValue(id) + adjustment, adjustmentCents = adjustment)
    }
    return shares.takeIf { it.all { share -> share.amountCents >= 0 } }
}
