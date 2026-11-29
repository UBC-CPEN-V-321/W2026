package com.example.cpen321application

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class LedgerSelectionController(private val model: LedgerViewModel) {

    // Selection changes are ignored while another ledger operation is running.
    private fun whenIdle(change: () -> Unit) {
        if (!model.busy) change()
    }

    fun startSelection() = whenIdle {
        model.selectingRecords = true
        model.selectedRecordIds = emptySet()
    }

    fun cancelSelection() {
        model.selectingRecords = false
        model.selectedRecordIds = emptySet()
        model.deletingRecords = emptyList()
    }

    fun toggleSelected(id: String) = whenIdle {
        val selectable = model.selectingRecords && model.visibleRecords.any { it.id == id }
        val selected = model.selectedRecordIds
        if (selectable) model.selectedRecordIds = if (id in selected) selected - id else selected + id
    }

    fun selectAllVisible() = whenIdle {
        if (model.selectingRecords) model.selectedRecordIds = model.visibleRecords.map { it.id }.toSet()
    }

    fun clearSelected() = whenIdle { model.selectedRecordIds = emptySet() }

    fun askDeleteSelected() = whenIdle {
        model.deletingRecords = model.visibleRecords.filter { it.id in model.selectedRecordIds }
    }

    fun dismissBatchDelete() {
        model.deletingRecords = emptyList()
    }

    fun deleteSelectedConfirmed() {
        val selected = model.deletingRecords
        if (selected.isEmpty()) return
        model.deletingRecords = emptyList()
        model.runOperation("Deleting selected transactions…") {
            val count = withContext(Dispatchers.IO) { model.repository.deleteMany(selected) }
            val ids = selected.map { it.id }.toSet()
            model.records = model.records.filterNot { it.id in ids }
            cancelSelection()
            model.notice = "$count transactions deleted."
            model.filters.rebuildVisible()
            model.reload()
        }
    }
}
