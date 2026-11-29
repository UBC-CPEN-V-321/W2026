package com.example.cpen321application

internal data class MealMember(val userId: String, val subtotalCents: Long, val extraTaxRate: String = "0")
internal data class MealCalculation(val tipRate: String, val members: List<MealMember>)
internal data class MealTotals(val subtotal: Long, val tax: Long, val tip: Long, val shares: List<BillShare>) {
    val total get() = subtotal + tax + tip
}
internal fun calculateMeal(input: MealCalculation): MealTotals? {
    if (input.members.size !in 1..100 || input.members.map { it.userId }.distinct().size != input.members.size) return null
    var subtotal = 0L
    var tax = 0L
    var tip = 0L
    val shares = input.members.sortedBy { it.userId }.map { member ->
        val gst = tipCents(member.subtotalCents, "5") ?: return null
        val extra = tipCents(member.subtotalCents, member.extraTaxRate) ?: return null
        val gratuity = tipCents(member.subtotalCents, input.tipRate) ?: return null
        subtotal += member.subtotalCents
        tax += gst + extra
        tip += gratuity
        BillShare(member.userId, member.subtotalCents + gst + extra + gratuity)
    }
    return MealTotals(subtotal, tax, tip, shares).takeIf { it.subtotal > 0 && it.total <= Money.MAX_MINOR }
}

/** Percentage text to hundredths of a percent; round the resulting tip half up to cents. */
internal fun tipCents(subtotalCents: Long, percent: String): Long? {
    val basisPoints = percentageBasisPoints(percent) ?: return null
    if (subtotalCents !in 0..Money.MAX_MINOR) return null
    return (subtotalCents * basisPoints + 5_000) / 10_000
}
