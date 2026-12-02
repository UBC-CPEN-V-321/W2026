package com.example.cpen321application

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
internal fun LeaveGroupConfirmation(
    groupName: String, isOwner: Boolean, busy: Boolean, error: String?,
    onConfirm: () -> Unit, onDismiss: () -> Unit,
) {
    if (isOwner) {
        GroupMembershipConfirmation(
            title = t("Delete group?"),
            dismissLabel = t("No"),
            confirmLabel = if (busy) t("Deleting…") else t("Yes"),
            busy = busy, error = error, onConfirm = onConfirm, onDismiss = onDismiss,
        )
    } else {
        GroupMembershipConfirmation(
            title = tf("Leave %1\$s?", groupName),
            message = t("You will no longer see this group or access its expenses. Saved expenses and items already claimed will be kept."),
            confirmLabel = if (busy) t("Leaving…") else t("Confirm leave"),
            busy = busy, error = error, onConfirm = onConfirm, onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun GroupMembershipConfirmation(
    title: String, message: String? = null, confirmLabel: String, busy: Boolean, error: String?,
    onConfirm: () -> Unit, onDismiss: () -> Unit, dismissLabel: String = t("Cancel"),
) {
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                message?.let { Text(it) }
                error?.let { Text(t(it), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            BarButton(onClick = onConfirm, enabled = !busy) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { BarButton(onClick = onDismiss, enabled = !busy) { Text(dismissLabel) } },
    )
}
