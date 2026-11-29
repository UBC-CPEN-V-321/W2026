package com.example.cpen321application

import java.math.BigInteger

internal data class BillShare(val userId: String, val amountCents: Long, val percentageBasisPoints: Int? = null,
                              val adjustmentCents: Long? = null)

internal fun equalBillShares(totalCents: Long, memberIds: List<String>): List<BillShare> {
    require(totalCents in 1..Money.MAX_MINOR)
    require(memberIds.size in 1..100 && memberIds.distinct().size == memberIds.size)
    return allocateBillCents(totalCents, memberIds.sorted().associateWith { 1L }).map { (id, amount) -> BillShare(id, amount) }
}

/** Percentages have at most two decimals; 10,000 basis points represent 100%. */
internal fun percentageBasisPoints(text: String): Int? =
    Money.parse(text, allowZero = true)?.takeIf { it <= 10000 }?.toInt()

internal fun percentageBillShares(totalCents: Long, percentages: List<Pair<String, Int>>): List<BillShare> {
    require(totalCents in 1..Money.MAX_MINOR)
    require(percentages.size in 1..100)
    require(percentages.map { it.first }.distinct().size == percentages.size)
    require(percentages.all { it.second in 0..10000 } && percentages.sumOf { it.second } == 10000)
    val weights = percentages.sortedBy { it.first }.associate { it.first to it.second.toLong() }
    return allocateBillCents(totalCents, weights).map { (id, amount) -> BillShare(id, amount, weights.getValue(id).toInt()) }
}

/**
 * Mirrors the backend: adds tax and tip to each amount in proportion to it. Extra cents go to the largest
 * remainders; ties use ascending keys. A share of nothing leaves the amounts unchanged.
 */
internal fun proportionalShares(amounts: Map<String, Long>, extraCents: Long): Map<String, Long> {
    val extra = allocateBillCents(extraCents, amounts)
    return amounts.mapValues { (id, cents) -> cents + extra.getValue(id) }
}

internal fun allocateBillCents(total: Long, weights: Map<String, Long>): Map<String, Long> {
    // BigInteger keeps products exact even when two maximum-size amounts are multiplied.
    val denominator = weights.values.sum().toBigInteger()
    if (denominator == BigInteger.ZERO) return weights.mapValues { 0L }
    val products = weights.mapValues { (_, weight) -> total.toBigInteger() * weight.toBigInteger() }
    // Each quotient is at most total, already bounded by the amount policy.
    val shares = products.mapValues { (_, product) -> (product / denominator).toLong() }
    val remaining = (total - shares.values.sum()).toInt()
    val extra = products.entries.sortedWith(compareByDescending<Map.Entry<String, BigInteger>> { it.value % denominator }
        .thenBy { it.key }).take(remaining).map { it.key }.toSet()
    return shares.mapValues { (id, amount) -> amount + if (id in extra) 1 else 0 }
}
