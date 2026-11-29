package com.example.cpen321application

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CreateGroupForm(busy: Boolean, error: String?, onSubmit: (String, String, String, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var currency by rememberSaveable { mutableStateOf("CAD") }
    val requestId = rememberSaveable { UUID.randomUUID().toString() }
    Text(t("Create group"), style = MaterialTheme.typography.headlineMedium)
    Text(t("You will be the owner. Invite your friends after creating the group."))
    OutlinedTextField(name, { name = it.take(60) }, label = { Text(t("Group name *")) }, enabled = !busy,
        singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(description, { description = it.take(240) }, label = { Text(t("Description (optional)")) },
        enabled = !busy, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
    Text(t("Group currency"), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LedgerDomain.currencies.forEach { item ->
            FilterChip(selected = currency == item, onClick = { currency = item }, label = { Text(item) }, enabled = !busy)
        }
    }
    Text(t("All expenses in this group use the same currency."), style = MaterialTheme.typography.bodyMedium)
    error?.let { Text(t(it), color = MaterialTheme.colorScheme.error) }
    PrimaryBarButton(onClick = { onSubmit(name.trim(), description.trim(), currency, requestId) }, enabled = !busy && name.trim().isNotEmpty(),
        modifier = Modifier.fillMaxWidth()) { Text(if (busy) t("Creating…") else t("Create group")) }
}

@Composable
internal fun InviteShareDialog(groupName: String, inviterName: String, invitation: GroupInvitationLink?, busy: Boolean,
                              error: String?, onRetry: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val link = invitation?.link
    val expiresAt = invitation?.expiresAt
    var copied by remember(link) { mutableStateOf(false) }
    AlertDialog(onDismissRequest = { if (!busy) onClose() }, title = { Text(tf("Invite to %1\$s", groupName)) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(t(it), color = MaterialTheme.colorScheme.error) }
            if (link != null) {
                Text(t("Share this invitation with the people you want to join."))
                OutlinedTextField(link, {}, readOnly = true, label = { Text(t("Invitation link")) }, modifier = Modifier.fillMaxWidth(), maxLines = 4)
                val expiry = runCatching { DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(L10n.locale).withZone(ZoneId.systemDefault()).format(Instant.parse(expiresAt)) }.getOrNull()
                if (expiry != null) Text(tf("Expires %1\$s", expiry), style = MaterialTheme.typography.bodySmall)
                Text(t("You can also paste this link into Join group in Ledger."), style = MaterialTheme.typography.bodyMedium)
                if (copied) Text(t("Link copied"), color = MaterialTheme.colorScheme.primary)
            }
        }
    }, confirmButton = {
        if (link != null) {
            BarButton(onClick = {
                (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(t("Ledger invitation"), link))
                copied = true
            }) { Text(t("Copy link")) }
            BarButton(onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, tf("%1\$s invites you to %2\$s on Ledger.\n%3\$s\nCopy this link into the Ledger app (Group > Join group) to join.", inviterName, groupName, link))
                }
                context.startActivity(Intent.createChooser(share, t("Share invitation")))
            }) { Text(t("Share")) }
        } else if (!busy) BarButton(onClick = onRetry) { Text(t("Retry")) }
    }, dismissButton = { BarButton(onClick = onClose, enabled = !busy) { Text(t("Done")) } })
}
