package com.example.cpen321application

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionDateDialog(date: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val today = LocalDate.now(ZoneOffset.UTC)
    val initial = date.takeIf { validLedgerDate(it, today) }?.let(LocalDate::parse)
        ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    val state = rememberDatePickerState(initialSelectedDateMillis = initial,
        yearRange = 1999..today.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val candidate = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
                return validLedgerDate(candidate.toString(), today)
            }
        })
    DatePickerDialog(onDismissRequest = onDismiss,
        confirmButton = { BarButton(enabled = state.selectedDateMillis != null, onClick = {
            state.selectedDateMillis?.let { millis -> onSelect(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()) }
            onDismiss()
        }) { Text(t("Use date")) } },
        dismissButton = { BarButton(onClick = onDismiss) { Text(t("Cancel")) } },
    ) { DatePicker(state = state) }
}
