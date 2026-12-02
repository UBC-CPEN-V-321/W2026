package com.example.cpen321application

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

internal class GroupSettingsActions(
    val onRemoveMember: (String) -> Unit, val onLeave: () -> Unit,
    val onInvite: () -> Unit = {}, val onRename: () -> Unit = {},
)

@Composable
internal fun GroupSettingsScreen(summary: GroupExpenseSummary, selfId: String, busy: Boolean, error: String?,
                                 actions: GroupSettingsActions) {
    val isOwner = summary.group.ownerId == selfId
    var removingId by rememberSaveable(summary.group.id) { mutableStateOf<String?>(null) }
    var leaving by rememberSaveable(summary.group.id) { mutableStateOf(false) }
    val removing = summary.members.find { it.id == removingId }

    Text(summary.group.name, style = MaterialTheme.typography.titleLarge)
    Text(tf("Members (%1\$d)", summary.members.size), style = MaterialTheme.typography.titleMedium)
    error?.let { Text(t(it), color = MaterialTheme.colorScheme.error) }
    summary.members.forEach { member ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(member.displayName + if (member.id == selfId) t(" (you)") else "")
                Text(if (member.id == summary.group.ownerId) t("Owner") else t("Member"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            if (isOwner && member.id != selfId) BarButton(
                onClick = { removingId = member.id }, enabled = !busy,
                modifier = Modifier.testTag("remove-member-${member.id}"),
            ) { Text(t("Remove"), color = MaterialTheme.colorScheme.error) }
        }
    }
    BarButton(onClick = actions.onInvite, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(t("Invite member")) }
    BarButton(onClick = actions.onRename, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(t("Rename group")) }
    HorizontalDivider()
    if (!isOwner) Text(t("Leaving removes your access. Saved expenses and items already claimed remain in the group."),
        style = MaterialTheme.typography.bodyMedium)
    BarButton(onClick = { leaving = true }, enabled = !busy,
        modifier = Modifier.fillMaxWidth().testTag("leave-group")) {
        Text(if (isOwner) t("Delete group") else t("Leave group"), color = MaterialTheme.colorScheme.error)
    }

    if (removing != null) GroupMembershipConfirmation(
        title = tf("Remove %1\$s?", removing.displayName),
        message = t("They will lose access to this group. Saved expenses and items already claimed will be kept."),
        labels = ConfirmationLabels(if (busy) t("Removing…") else t("Remove member")), busy = busy, error = error,
        onConfirm = { actions.onRemoveMember(removing.id) }, onDismiss = { removingId = null },
    )
    if (leaving) LeaveGroupConfirmation(summary.group.name, isOwner, busy, error, actions.onLeave) { leaving = false }
}
