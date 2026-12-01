package com.example.cpen321application.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.cpen321application.R
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.MapProperties

/**
 * Builds calm, muted [MapProperties] tailored to light and dark themes so Trailmix's
 * coloured polylines, parking badges, and transit stations stand out cleanly.
 */
@Composable
fun rememberTrailmixMapProperties(
    isMyLocationEnabled: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
): MapProperties {
    val context = LocalContext.current
    val style = remember(context, darkTheme) {
        val resId = if (darkTheme) R.raw.map_style_dark else R.raw.map_style_light
        runCatching { MapStyleOptions.loadRawResourceStyle(context, resId) }.getOrNull()
    }
    return remember(isMyLocationEnabled, style) {
        MapProperties(
            isMyLocationEnabled = isMyLocationEnabled,
            mapStyleOptions = style,
        )
    }
}

/**
 * A subtle edge-to-edge gradient scrim behind the status bar over map canvases so
 * system clock and battery icons remain legible over bright map tiles.
 */
@Composable
fun MapStatusBarScrim(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val statusBarHeight = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
    val scrimColor = if (dark) Color(0xFF0E100F).copy(alpha = 0.45f) else Color(0xFF161918).copy(alpha = 0.14f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(statusBarHeight + 28.dp)
            .background(Brush.verticalGradient(listOf(scrimColor, Color.Transparent))),
    )
}
