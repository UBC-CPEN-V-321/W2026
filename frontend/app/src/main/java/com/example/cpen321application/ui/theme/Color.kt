package com.example.cpen321application.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Warm Neutral Light Palette ("Coastal Paper & Stone") ---
val LightBackground = Color(0xFFF6F5F0)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF2F0EA)
val LightSurfaceContainer = Color(0xFFECEAE3)
val LightSurfaceContainerHigh = Color(0xFFE6E3DB)
val LightSurfaceContainerHighest = Color(0xFFDFDCD3)
val LightOnSurface = Color(0xFF161918)
val LightOnSurfaceVariant = Color(0xFF5B615E)
val LightOutline = Color(0xFFC8C5BC)
val LightOutlineVariant = Color(0xFFE2DFD7)

// --- Brand Primary ("Pacific Cedar") ---
val CedarLight = Color(0xFF185C49)
val OnCedarLight = Color(0xFFFFFFFF)
val CedarContainerLight = Color(0xFFE3F2EC)
val OnCedarContainerLight = Color(0xFF0F3D30)

val SlateSecondaryLight = Color(0xFF43534D)
val OnSlateSecondaryLight = Color(0xFFFFFFFF)
val SlateSecondaryContainerLight = Color(0xFFE7ECE9)
val OnSlateSecondaryContainerLight = Color(0xFF1E2925)

val CoastalTertiaryLight = Color(0xFF1C64D9)
val OnCoastalTertiaryLight = Color(0xFFFFFFFF)
val CoastalTertiaryContainerLight = Color(0xFFE7F0FD)
val OnCoastalTertiaryContainerLight = Color(0xFF0E3474)

val ErrorLight = Color(0xFFC62828)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFCEAEA)
val OnErrorContainerLight = Color(0xFF6E1414)

// --- Warm Neutral Dark Palette ("Warm Obsidian & Carbon Lift") ---
val DarkBackground = Color(0xFF111312)
val DarkSurface = Color(0xFF191C1B)
val DarkSurfaceContainerLowest = Color(0xFF0E100F)
val DarkSurfaceContainerLow = Color(0xFF1D201F)
val DarkSurfaceContainer = Color(0xFF232725)
val DarkSurfaceContainerHigh = Color(0xFF2A2F2D)
val DarkSurfaceContainerHighest = Color(0xFF323835)
val DarkOnSurface = Color(0xFFF2F1EC)
val DarkOnSurfaceVariant = Color(0xFFA0A6A2)
val DarkOutline = Color(0xFF474E4A)
val DarkOutlineVariant = Color(0xFF2E3431)

val CedarDark = Color(0xFF5AC4A1)
val OnCedarDark = Color(0xFF082C21)
val CedarContainerDark = Color(0xFF16382E)
val OnCedarContainerDark = Color(0xFFC5EFE0)

val SlateSecondaryDark = Color(0xFFB5C4BD)
val OnSlateSecondaryDark = Color(0xFF202D28)
val SlateSecondaryContainerDark = Color(0xFF2B3531)
val OnSlateSecondaryContainerDark = Color(0xFFDCE5E0)

val CoastalTertiaryDark = Color(0xFF7AAEFF)
val OnCoastalTertiaryDark = Color(0xFF0A2859)
val CoastalTertiaryContainerDark = Color(0xFF15315E)
val OnCoastalTertiaryContainerDark = Color(0xFFD7E6FF)

val ErrorDark = Color(0xFFF28B82)
val OnErrorDark = Color(0xFF520E0E)
val ErrorContainerDark = Color(0xFF4A1919)
val OnErrorContainerDark = Color(0xFFFFDAD6)

/**
 * Semantic colours for transport modes, wayfinding cues, and live telemetry.
 * Kept separate from Material's primary/secondary so transit and mode lines stay consistent
 * across Map, Planner, Preview, Navigation, and Commute Insights.
 */
@Immutable
data class TrailmixColors(
    val drive: Color,
    val driveContainer: Color,
    val onDriveContainer: Color,
    val bicycle: Color,
    val bicycleContainer: Color,
    val onBicycleContainer: Color,
    val transitFallback: Color,
    val walk: Color,
    val destination: Color,
    val savings: Color,
    val savingsContainer: Color,
    val onSavingsContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val liveOnTime: Color,
    val mapCasing: Color,
    val navBanner: Color,
    val onNavBanner: Color,
    val mutedInk: Color,
)

val LightTrailmixColors = TrailmixColors(
    drive = Color(0xFF1C64D9),
    driveContainer = Color(0xFFE8F0FE),
    onDriveContainer = Color(0xFF103E8C),
    bicycle = Color(0xFF217A4B),
    bicycleContainer = Color(0xFFE6F4EC),
    onBicycleContainer = Color(0xFF114B2C),
    transitFallback = Color(0xFF006B8F),
    walk = Color(0xFF6E7471),
    destination = Color(0xFFD93829),
    savings = Color(0xFF157347),
    savingsContainer = Color(0xFFE6F4EC),
    onSavingsContainer = Color(0xFF0E4D30),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3E2),
    onWarningContainer = Color(0xFF733304),
    liveOnTime = Color(0xFF16804B),
    mapCasing = Color(0xFFFFFFFF),
    navBanner = Color(0xFF154739),
    onNavBanner = Color(0xFFFFFFFF),
    mutedInk = Color(0xFF838985),
)

val DarkTrailmixColors = TrailmixColors(
    drive = Color(0xFF6DA3FF),
    driveContainer = Color(0xFF162D54),
    onDriveContainer = Color(0xFFD6E5FF),
    bicycle = Color(0xFF52C788),
    bicycleContainer = Color(0xFF153626),
    onBicycleContainer = Color(0xFFC5F2DA),
    transitFallback = Color(0xFF56B4D3),
    walk = Color(0xFF9CA39F),
    destination = Color(0xFFFF6B5B),
    savings = Color(0xFF5AD197),
    savingsContainer = Color(0xFF153326),
    onSavingsContainer = Color(0xFFC7F5DF),
    warning = Color(0xFFF5B041),
    warningContainer = Color(0xFF382711),
    onWarningContainer = Color(0xFFFFE1B0),
    liveOnTime = Color(0xFF52D18F),
    mapCasing = Color(0xFF141716),
    navBanner = Color(0xFF133A2F),
    onNavBanner = Color(0xFFF2F1EC),
    mutedInk = Color(0xFF767D79),
)

val LocalTrailmixColors = staticCompositionLocalOf { LightTrailmixColors }
