package com.example.cpen321application.ui.commute

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cpen321application.ui.components.DecimalDigitsField
import com.example.cpen321application.ui.components.SearchableDropdown

/** "Do you drive?" and, for Yes, the car fields. Used by the questionnaire and Edit vehicle. */
@Composable
fun DrivingFields(form: VehicleForm) {
    Text("Do you drive?", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoicePill(selected = form.drives == true, label = "Yes", onClick = { form.chooseDrives(true) })
        ChoicePill(selected = form.drives == false, label = "No", onClick = { form.chooseDrives(false) })
    }
    form.drivesError?.let { ErrorText(it) }
    if (form.drives != true) return

    SearchableDropdown(
        label = "Make",
        options = form.makes,
        selected = form.make,
        onSelect = form::chooseMake,
        error = if (form.makesFailed) "Couldn't load car makes" else form.makeError,
        onRetry = if (form.makesFailed) form::loadMakes else null,
    )
    SearchableDropdown(
        label = "Model",
        options = form.models,
        selected = form.model,
        onSelect = form::chooseModel,
        enabled = form.make != null,
        error = if (form.modelsFailed) "Couldn't load models" else form.modelError,
        onRetry = if (form.modelsFailed) form::loadModels else null,
    )
    SearchableDropdown(
        label = "Colour (optional)",
        options = COLOURS,
        selected = form.colour,
        onSelect = form::chooseColour,
    )
    DecimalDigitsField(
        digits = form.fuelDigits,
        onDigitsChange = form::changeFuelDigits,
        label = "Fuel consumption (L/100 km)",
        maxDigits = FUEL_MAX_DIGITS,
        error = form.fuelError,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** "How do you usually pay for transit?" and, for an adult monthly pass, its zones. */
@Composable
fun TransitFields(form: TransitForm) {
    Text("How do you usually pay for transit?", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TransitChoice.entries.forEach { choice ->
            val selected = form.choice == choice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else Color.Transparent,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(selected, role = Role.RadioButton) { form.choose(choice) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = selected, onClick = null)
                    Text(
                        choice.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
        }
    }
    form.choiceError?.let { ErrorText(it) }
    if (form.choice != TransitChoice.ADULT_MONTHLY_PASS) return

    Text("How many zones?", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PASS_ZONES.forEach { zones ->
            ChoicePill(
                selected = form.zones == zones,
                label = zonesLabel(zones),
                onClick = { form.chooseZones(zones) },
            )
        }
    }
    form.zonesError?.let { ErrorText(it) }
}

@Composable
private fun ChoicePill(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
        ),
    )
}

/** A validation or save error message under a question. */
@Composable
fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
