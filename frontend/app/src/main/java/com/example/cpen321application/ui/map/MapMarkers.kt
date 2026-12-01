package com.example.cpen321application.ui.map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.maps.android.compose.GoogleMapComposable

/**
 * Custom lightweight Canvas-rendered map markers replacing stock Google Maps teardrops:
 * - Origin: crisp white-ringed dot with subtle shadow
 * - Transit stop: small white dot ringed in the transit line's colour
 * - Parking transfer: rounded cobalt "P" badge matching [ParkingMap]
 * - Destination: minimalist pinhead with short stem in crimson
 *
 * Must be called inside a `GoogleMap` content block so Maps SDK has initialized [BitmapDescriptorFactory].
 */
@Composable
@GoogleMapComposable
fun rememberOriginMarkerIcon(coreColor: Color): BitmapDescriptor {
    val argb = coreColor.toArgb()
    return remember(argb) { BitmapDescriptorFactory.fromBitmap(circlePinBitmap(size = 44, fillArgb = argb, ringWidth = 7f)) }
}

@Composable
@GoogleMapComposable
fun rememberStopMarkerIcon(lineColor: Color): BitmapDescriptor {
    val argb = lineColor.toArgb()
    return remember(argb) { BitmapDescriptorFactory.fromBitmap(stopDotBitmap(size = 34, strokeArgb = argb)) }
}

@Composable
@GoogleMapComposable
fun rememberParkingTransferMarkerIcon(bgColor: Color): BitmapDescriptor {
    val argb = bgColor.toArgb()
    return remember(argb) { BitmapDescriptorFactory.fromBitmap(parkingBadgeBitmap(size = 64, bgArgb = argb)) }
}

@Composable
@GoogleMapComposable
fun rememberDestinationMarkerIcon(pinColor: Color): BitmapDescriptor {
    val argb = pinColor.toArgb()
    return remember(argb) { BitmapDescriptorFactory.fromBitmap(destinationPinBitmap(argb)) }
}

private fun circlePinBitmap(size: Int, fillArgb: Int, ringWidth: Float): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33000000 }
    canvas.drawCircle(cx, cy + 2f, cx - 3f, shadow)
    val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    canvas.drawCircle(cx, cy, cx - 4f, ring)
    val core = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillArgb }
    canvas.drawCircle(cx, cy, cx - 4f - ringWidth, core)
    return bitmap
}

private fun stopDotBitmap(size: Int, strokeArgb: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26000000 }
    canvas.drawCircle(cx, cy + 1.5f, cx - 3f, shadow)
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = strokeArgb }
    canvas.drawCircle(cx, cy, cx - 4f, border)
    val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    canvas.drawCircle(cx, cy, cx - 9f, inner)
    return bitmap
}

private fun parkingBadgeBitmap(size: Int, bgArgb: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val pad = 5f
    val radius = 14f
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33000000 }
    canvas.drawRoundRect(pad, pad + 2f, size - pad, size - pad + 2f, radius, radius, shadow)
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    canvas.drawRoundRect(pad, pad, size - pad, size - pad, radius, radius, border)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgArgb }
    canvas.drawRoundRect(pad + 4f, pad + 4f, size - pad - 4f, size - pad - 4f, radius - 3f, radius - 3f, fill)
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 31f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val baseline = (size / 2f) - ((text.descent() + text.ascent()) / 2f)
    canvas.drawText("P", size / 2f, baseline, text)
    return bitmap
}

private fun destinationPinBitmap(pinArgb: Int): Bitmap {
    val width = 56
    val height = 70
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = width / 2f
    val headCy = 24f
    val headR = 19f
    // subtle ground dot
    val groundShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33000000 }
    canvas.drawOval(cx - 10f, height - 10f, cx + 10f, height - 3f, groundShadow)
    // stem
    val stem = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pinArgb
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawLine(cx, headCy + headR - 4f, cx, height - 7f, stem)
    // white outer ring + crimson pinhead + clean white center dot
    val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    canvas.drawCircle(cx, headCy, headR + 3f, white)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pinArgb }
    canvas.drawCircle(cx, headCy, headR, fill)
    canvas.drawCircle(cx, headCy, 6.5f, white)
    return bitmap
}
