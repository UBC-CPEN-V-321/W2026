package com.example.cpen321application.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cpen321application.ui.planning.DRIVE_BLUE
import com.example.cpen321application.ui.theme.trailmixColors
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState

private val PARKING_BLUE = DRIVE_BLUE
private val P_MARKER_SIZE = 32.dp
private val P_MARKER_CORNER = 9.dp
private val P_MARKER_BORDER = 2.dp
private val P_MARKER_SELECTED_SIZE = 44.dp // the selected spot grows, like Google Maps' selected pin
private val P_MARKER_SELECTED_BORDER = 3.dp
private val P_LABEL_SIZE = 17.sp
private val P_LABEL_SELECTED_SIZE = 23.sp

/** What the map does when the user taps or long-presses it. */
class MapTaps(
    /** A place label, like a business or a station, with its Google place ID, name and location. */
    val onPoi: (placeId: String, name: String, location: LatLng) -> Unit,
    /** Empty map, which closes the sheet. */
    val onEmpty: () -> Unit,
    /** Anywhere, held down, to drop a pin there. */
    val onLongPress: (LatLng) -> Unit,
)

/**
 * The map: every saved spot as a P marker (the selected one larger), a minimalist pin
 * for an unsaved selected place, and the location dot when location is allowed.
 */
@Composable
fun ParkingMap(
    camera: CameraPositionState,
    showLocation: Boolean,
    spots: ParkingSpotsViewModel,
    padding: PaddingValues,
    taps: MapTaps,
) {
    val selected = spots.selected
    val selectedSpotId = spots.selectedSpot?.id
    val mapProperties = rememberTrailmixMapProperties(isMyLocationEnabled = showLocation)
    val destinationColor = MaterialTheme.trailmixColors.destination

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = camera,
        properties = mapProperties,
        // the screen draws its own recenter and zoom buttons, which can sit above the sheet;
        // the toolbar would offer to leave for the Google Maps app
        uiSettings = MapUiSettings(
            myLocationButtonEnabled = false,
            zoomControlsEnabled = false,
            mapToolbarEnabled = false,
        ),
        contentPadding = padding,
        onMapClick = { taps.onEmpty() },
        onMapLongClick = taps.onLongPress,
        onPOIClick = { taps.onPoi(it.placeId, it.name, it.latLng) },
    ) {
        spots.spots.forEach { spot ->
            val isSelected = spot.id == selectedSpotId
            MarkerComposable(
                spot.id,
                spot.details.label,
                isSelected,
                state = remember(spot.location) { MarkerState(position = spot.location) },
                title = spot.details.label,
                zIndex = if (isSelected) 1f else 0f, // the selected spot draws over its neighbours
                onClick = {
                    spots.tapSpot(spot)
                    true // the sheet replaces Google's info window
                },
            ) { ParkingMarker(isSelected) }
        }
        // a saved place already has its P marker
        if (selected != null && selectedSpotId == null) {
            val destinationIcon = rememberDestinationMarkerIcon(destinationColor)
            Marker(
                state = remember(selected.location) { MarkerState(position = selected.location) },
                title = selected.name,
                icon = destinationIcon,
                onClick = { true }, // the sheet is already open for it, so no info window
            )
        }
    }
}

// the P marker, drawn like a crisp wayfinding parking sign, and larger while its sheet is open
@Composable
private fun ParkingMarker(selected: Boolean) {
    val shape = RoundedCornerShape(P_MARKER_CORNER)
    Box(
        Modifier
            .size(if (selected) P_MARKER_SELECTED_SIZE else P_MARKER_SIZE)
            .shadow(if (selected) 6.dp else 2.dp, shape)
            .background(PARKING_BLUE, shape)
            .border(
                if (selected) P_MARKER_SELECTED_BORDER else P_MARKER_BORDER,
                Color.White,
                shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "P",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = if (selected) P_LABEL_SELECTED_SIZE else P_LABEL_SIZE,
        )
    }
}
