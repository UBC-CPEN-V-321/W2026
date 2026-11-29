package com.example.cpen321application

internal data class LedgerFilterSnapshot(
    val month: String?,
    val kind: String,
    val query: String,
    val baseCurrency: String,
) {
    fun applyTo(records: List<LedgerRecord>): Pair<List<LedgerRecord>, LedgerSummary> {
        val filtered = records.filter { matches(it.input) }
            .sortedWith(compareByDescending<LedgerRecord> { it.input.date }.thenByDescending { it.createdAt })
        return filtered to LedgerDomain.summary(filtered, baseCurrency)
    }

    private fun matches(input: LedgerInput): Boolean =
        (month == null || input.date.startsWith(month)) &&
            (kind == "all" || input.kind == kind) &&
            (query.isBlank() || listOf(input.merchant, input.category, input.notes).any { it.contains(query, ignoreCase = true) })
}
