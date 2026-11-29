package com.example.cpen321application

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun ImportRowCard(index: Int, review: LedgerRowReview, model: LedgerViewModel) {
    val row = review.row
    val input = row.input
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = row.selected, enabled = !model.busy, onCheckedChange = { model.imports.selectImportRow(row.rowId, it) },
                    modifier = Modifier.semantics { contentDescription = tf("Include transaction %1\$d, %2\$s", index + 1, input.merchant) })
                Column(Modifier.weight(1f)) {
                    Text("${index + 1}. ${input.merchant.ifBlank { t("No merchant") }}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(if (row.selected) t("Selected for import") else t("Skipped"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BarButton(enabled = !model.busy, onClick = { model.imports.editImportRow(row.rowId) }) { Text(t("Edit")) }
            }
            Text("${input.currency} ${input.amount.ifBlank { "—" }} · ${if (input.kind == "income") t("Income") else t("Expense")}",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${input.date.ifBlank { t("Missing date") }} · ${t(input.category)}", style = MaterialTheme.typography.bodyMedium)
            if (input.notes.isNotBlank()) Text(input.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (review.errors.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = PanelShape, border = inkBorder()) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(t("Needs correction"), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onErrorContainer)
                        review.errors.values.forEach { message -> Text("• ${t(message)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer) }
                    }
                }
            }
            row.warnings.distinct().forEach { warning ->
                Text(tf("Review: %1\$s", t(warning)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (review.duplicates.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = PanelShape, border = inkBorder()) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (review.duplicates.size == 1) t("Possible duplicate") else t("Possible duplicates"), style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer)
                        review.duplicates.forEach { duplicate ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${duplicate.merchant} · ${duplicate.currency} ${duplicate.amount}", style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer)
                                Text("${duplicate.date} · ${if (duplicate.withinImport) t("In this import") else t("Already in your ledger")}\n${t(duplicate.reason)}",
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                            }
                        }
                        Text(t("Uncheck the row to skip it, or acknowledge below if this is a separate transaction."), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = row.acknowledgeDuplicate, enabled = !model.busy && row.selected,
                                onCheckedChange = { model.imports.acknowledgeDuplicate(row.rowId, it) },
                                modifier = Modifier.semantics { contentDescription = tf("Keep transaction %1\$d despite possible duplicates", index + 1) })
                            Text(t("Keep this transaction anyway"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                    }
                }
            }
        }
    }
}
