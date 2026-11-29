package com.example.cpen321application

import androidx.compose.foundation.layout.*
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// The groups a bill can go to. Without this list it can still go to the group it was opened from.
@Composable
internal fun rememberBillGroups(session: Session?): List<ExpenseGroup> {
    var groups by remember { mutableStateOf(emptyList<ExpenseGroup>()) }
    LaunchedEffect(session?.token) {
        session?.token?.let { token ->
            handleRequestFailures({}) { groups = withContext(Dispatchers.IO) { GroupExpenseApi.groups(token) } }
        }
    }
    return groups
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BillTargetChips(model: LedgerViewModel, groups: List<ExpenseGroup>) {
    val chosen = model.bills.target
    val choices = if (chosen == null || groups.any { it.id == chosen.id }) groups else groups + chosen
    if (choices.isEmpty()) return
    Text(t("Who is this bill for?"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = chosen == null, enabled = !model.busy, onClick = { model.bills.choose(null) }, label = { Text(t("Just me")) })
        choices.forEach { group ->
            FilterChip(selected = chosen?.id == group.id, enabled = !model.busy, onClick = { model.bills.choose(group) }, label = { Text(group.name) })
        }
    }
}
