package com.example.cpen321application

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.delay

@Composable
internal fun TransientNotice(message: String, onDismiss: () -> Unit) {
    val dismiss by rememberUpdatedState(onDismiss)
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(message) {
        delay(accessibility?.calculateRecommendedTimeoutMillis(4000L, containsText = true, containsControls = true) ?: 4000L)
        dismiss()
    }
    Popup(alignment = Alignment.TopCenter) {
        Snackbar(modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp),
            action = { TextButton(onClick = onDismiss) { Text(t("Dismiss"), color = MaterialTheme.colorScheme.inversePrimary) } }) {
            Text(t(message))
        }
    }
}
