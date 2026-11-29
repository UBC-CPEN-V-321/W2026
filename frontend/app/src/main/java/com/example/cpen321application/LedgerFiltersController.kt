package com.example.cpen321application

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.YearMonth
import java.time.ZoneOffset

internal class LedgerFiltersController(private val model: LedgerViewModel) {
    private var filterJob: Job? = null

    fun changeMonth(value: String?) {
        with(model) {
            month = value; filterChanged()
        }
    }

    fun shiftMonth(offset: Long) {
        with(model) {
            changeMonth((month?.let(YearMonth::parse) ?: YearMonth.now(ZoneOffset.UTC)).plusMonths(offset).toString())
        }
    }

    fun changeKindFilter(value: String) {
        with(model) {
            kindFilter = value; filterChanged()
        }
    }

    fun changeSearch(value: String) {
        with(model) {
            search = value.take(160); filterChanged()
        }
    }

    private fun filterChanged() {
        with(model) {
            selection.cancelSelection()
            filterJob?.cancel()
            filterJob = viewModelScope.launch {
                try { rebuildVisible() }
                catch (e: LedgerException) { error = e.message ?: "Could not calculate these totals." }
            }
        }
    }

    suspend fun rebuildVisible() {
        with(model) {
            val source = records
            val filters = filterSnapshot()
            val (filtered, totals) = withContext(Dispatchers.IO) { filters.applyTo(source) }
            if (source === records && filters == filterSnapshot()) {
                visibleRecords = filtered
                summary = totals
            }
        }
    }

    private fun filterSnapshot() = with(model) { LedgerFilterSnapshot(month, kindFilter, search.trim(), baseCurrency) }
}
