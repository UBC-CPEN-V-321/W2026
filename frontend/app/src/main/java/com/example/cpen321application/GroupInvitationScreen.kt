package com.example.cpen321application

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun JoinGroupDialog(onOpen: (String) -> Unit, onDismiss: () -> Unit) {
    var link by rememberSaveable { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(t("Join group")) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(t("Paste an invitation link to see who invited you before joining."))
            OutlinedTextField(link, { link = it.take(2048); invalid = false }, label = { Text(t("Invitation link")) },
                isError = invalid, modifier = Modifier.fillMaxWidth())
            if (invalid) Text(t("Enter a valid Ledger invitation link."), color = MaterialTheme.colorScheme.error)
        }
    }, confirmButton = { BarButton(enabled = link.isNotBlank(), onClick = {
        if (invitationTokenFromLink(link) == null) invalid = true else onOpen(link.trim())
    }) { Text(t("Continue")) } }, dismissButton = { BarButton(onClick = onDismiss) { Text(t("Cancel")) } })
}

@Composable
internal fun InvitationScreen(session: Session, link: String, onAccepted: (String) -> Unit, onRejected: () -> Unit, onSessionExpired: () -> Unit) {
    val invitationToken = remember(link) { invitationTokenFromLink(link) }
    var preview by remember(link) { mutableStateOf<InvitationPreview?>(null) }
    var loading by remember { mutableStateOf(true) }
    val request = remember(session.token, link) { RequestState() }
    val busy = request.working && !loading
    var revision by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(session.token, link, revision) {
        loading = true
        try {
            request.run(onSessionExpired) {
                if (invitationToken == null) request.error = "Invalid invitation link."
                else preview = withContext(Dispatchers.IO) { GroupManagementApi.preview(session.token, invitationToken) }
            }
        } finally { loading = false }
    }
    BackHandler { if (!busy) onRejected() }
    Text(t("Group invitation"), style = MaterialTheme.typography.headlineMedium)
    if (loading || busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    request.error?.let { Text(t(it), color = MaterialTheme.colorScheme.error) }
    val details = preview
    if (details != null && !loading) {
        Text(tf("%1\$s invites you to %2\$s", details.inviterName, details.group.name), style = MaterialTheme.typography.titleLarge)
        if (details.group.description.isNotBlank()) Text(details.group.description)
        Text(tf("%1\$d members · %2\$s", details.group.memberCount, details.group.currency))
        if (details.alreadyMember) Text(t("You are already a member. Accept to open the group."))
        PrimaryBarButton(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
            scope.launch {
                request.run(onSessionExpired) {
                    onAccepted(withContext(Dispatchers.IO) { GroupManagementApi.accept(session.token, invitationToken!!) }.id)
                }
            }
        }) { Text(t("Accept")) }
    } else if (!loading && invitationToken != null) BarButton(onClick = { revision++ }, enabled = !busy) { Text(t("Retry")) }
    BarButton(onClick = onRejected, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(t("Reject — return home")) }
}
