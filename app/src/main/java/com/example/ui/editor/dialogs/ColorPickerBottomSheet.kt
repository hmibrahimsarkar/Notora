package com.example.ui.editor.dialogs

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class ColorTarget { TITLE, CONTENT }

data class ColorPreset(val hex: String, val name: String)

val PresetColors = listOf(
    ColorPreset("#FFFFFF", "সাদা"),
    ColorPreset("#121824", "কালো"),
    ColorPreset("#0F172A", "গাঢ় নেভি"),
    ColorPreset("#8B1E3F", "বার্গান্ডি"),
    ColorPreset("#14532D", "ফরেস্ট গ্রিন"),
    ColorPreset("#1E3A8A", "রয়্যাল ব্লু"),
    ColorPreset("#D4A017", "সোনালি"),
    ColorPreset("#581C87", "ডিপ পার্পল"),
    ColorPreset("#0D9488", "টিল"),
    ColorPreset("#E11D48", "কোরাল"),
    ColorPreset("#B76E79", "রোজ গোল্ড"),
    ColorPreset("#334155", "চারকোল")
)

val GoldAccent = Color(0xFFF4C842)
val GoldDark = Color(0xFFD4A017)
val DeepNavy = Color(0xFF121824)

@Composable
fun ColorPickerContent(
    initialTitleColor: String,
    initialContentColor: String,
    onColorSelected: (target: ColorTarget, hex: String) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf(ColorTarget.TITLE) }
    var titleColorHex by remember { mutableStateOf(initialTitleColor.ifBlank { "#D4A017" }) }
    var contentColorHex by remember { mutableStateOf(initialContentColor.ifBlank { "#121824" }) }

    val currentColorHex = if (activeTab == ColorTarget.TITLE) titleColorHex else contentColorHex
    var hexInputText by remember(currentColorHex) { mutableStateOf(currentColorHex) }

    // Convert hex string to HSV
    var hsvArray by remember(currentColorHex) {
        mutableStateOf(
            try {
                val parsed = AndroidColor.parseColor(currentColorHex)
                val hsv = FloatArray(3)
                AndroidColor.colorToHSV(parsed, hsv)
                hsv
            } catch (_: Exception) {
                floatArrayOf(45f, 0.8f, 0.9f)
            }
        )
    }

    fun updateColor(newHex: String) {
        if (activeTab == ColorTarget.TITLE) {
            titleColorHex = newHex
        } else {
            contentColorHex = newHex
        }
        hexInputText = newHex
        try {
            val parsed = AndroidColor.parseColor(newHex)
            val hsv = FloatArray(3)
            AndroidColor.colorToHSV(parsed, hsv)
            hsvArray = hsv
        } catch (_: Exception) {}
        onColorSelected(activeTab, newHex)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Drag Handle Bar
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Title Header
            Text(
                text = "রঙ নির্বাচন করুন",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tab Switcher: "টাইটেল রঙ" vs "লেখার রঙ"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    ColorTarget.TITLE to "টাইটেল রঙ",
                    ColorTarget.CONTENT to "লেখার রঙ"
                ).forEach { (target, label) ->
                    val selected = activeTab == target
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) GoldAccent else Color.Transparent
                            )
                            .clickable { activeTab = target },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) DeepNavy else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Preset Swatches Grid (6 columns)
            Text(
                text = "প্রিসেট কালার প্যালেট",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = GoldDark
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column {
                PresetColors.chunked(6).forEach { rowColors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowColors.forEach { preset ->
                            val isSelected = currentColorHex.equals(preset.hex, ignoreCase = true)
                            val parsedColor = remember(preset.hex) {
                                try { Color(AndroidColor.parseColor(preset.hex)) } catch (_: Exception) { Color.Gray }
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        brush = if (isSelected) SolidColor(GoldAccent) else SolidColor(Color.LightGray.copy(alpha = 0.5f)),
                                        shape = CircleShape
                                    )
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                parsedColor.copy(alpha = 0.95f),
                                                parsedColor
                                            ),
                                            center = Offset(12f, 12f)
                                        )
                                    )
                                    .clickable { updateColor(preset.hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    val isLight = (parsedColor.red * 0.299f + parsedColor.green * 0.587f + parsedColor.blue * 0.114f) > 0.5f
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = if (isLight) Color.Black else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Custom Color Section Header
            Text(
                text = "কাস্টম রঙ (HSV হুইল)",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = GoldDark
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // HSV Circular Color Wheel + Brightness Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Color Wheel Canvas
                HsvColorWheel(
                    hue = hsvArray[0],
                    saturation = hsvArray[1],
                    onHsvChanged = { h, s ->
                        val newHsv = floatArrayOf(h, s, hsvArray[2])
                        val colorInt = AndroidColor.HSVToColor(newHsv)
                        val hex = String.format("#%06X", (0xFFFFFF and colorInt))
                        updateColor(hex)
                    }
                )

                // Brightness Slider Vertical/Bar
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("উজ্জ্বলতা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Slider(
                        value = hsvArray[2],
                        onValueChange = { valValue ->
                            val newHsv = floatArrayOf(hsvArray[0], hsvArray[1], valValue)
                            val colorInt = AndroidColor.HSVToColor(newHsv)
                            val hex = String.format("#%06X", (0xFFFFFF and colorInt))
                            updateColor(hex)
                        },
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier.width(120.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hex Code Input & Swatch Preview Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Swatch Box
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, GoldAccent, RoundedCornerShape(12.dp))
                        .background(
                            try { Color(AndroidColor.parseColor(currentColorHex)) } catch (_: Exception) { Color.Gray }
                        )
                )

                // Hex Input Field
                OutlinedTextField(
                    value = hexInputText,
                    onValueChange = { input ->
                        hexInputText = input
                        if (input.matches(Regex("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})\$"))) {
                            updateColor(input)
                        }
                    },
                    label = { Text("HEX কোড") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        focusedLabelColor = GoldDark
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Live Preview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "লাইভ প্রিভিউ",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val previewTitleColor = try { Color(AndroidColor.parseColor(titleColorHex)) } catch (_: Exception) { GoldDark }
                    val previewContentColor = try { Color(AndroidColor.parseColor(contentColorHex)) } catch (_: Exception) { Color.Unspecified }

                    Text(
                        text = "Notora",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = previewTitleColor,
                            fontSize = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "আপনার লেখা এমন রঙে সুন্দরভাবে দেখাবে...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = previewContentColor,
                            fontSize = 14.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Done Button (সম্পন্ন)
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldDark
                )
            ) {
                Text(
                    text = "সম্পন্ন",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun HsvColorWheel(
    hue: Float,
    saturation: Float,
    onHsvChanged: (h: Float, s: Float) -> Unit
) {
    val sizePx = 140.dp

    Box(
        modifier = Modifier
            .size(sizePx)
            .pointerInput(Unit) {
                fun update(offset: Offset, width: Float) {
                    val radius = width / 2f
                    val dx = offset.x - radius
                    val dy = offset.y - radius
                    val dist = min(radius, kotlin.math.sqrt(dx * dx + dy * dy))
                    val sat = (dist / radius).coerceIn(0f, 1f)
                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                    if (angle < 0) angle += 360f
                    onHsvChanged(angle, sat)
                }

                detectTapGestures { offset ->
                    update(offset, size.width.toFloat())
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val radius = size.width / 2f
                    val dx = change.position.x - radius
                    val dy = change.position.y - radius
                    val dist = min(radius, kotlin.math.sqrt(dx * dx + dy * dy))
                    val sat = (dist / radius).coerceIn(0f, 1f)
                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                    if (angle < 0) angle += 360f
                    onHsvChanged(angle, sat)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.width / 2f

            // Draw Hue spectrum circle
            for (angle in 0 until 360 step 3) {
                val rad = Math.toRadians(angle.toDouble())
                val endX = center.x + radius * cos(rad).toFloat()
                val endY = center.y + radius * sin(rad).toFloat()
                val colorInt = AndroidColor.HSVToColor(floatArrayOf(angle.toFloat(), 1f, 1f))

                drawLine(
                    color = Color(colorInt),
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 6f
                )
            }

            // Radial gradient overlay for saturation (white center to transparent)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color.White.copy(alpha = 0f)),
                    center = center,
                    radius = radius
                )
            )

            // Current selector thumb indicator
            val thumbRad = Math.toRadians(hue.toDouble())
            val thumbDist = radius * saturation
            val thumbX = center.x + thumbDist * cos(thumbRad).toFloat()
            val thumbY = center.y + thumbDist * sin(thumbRad).toFloat()

            drawCircle(
                color = Color.White,
                radius = 10.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = Color.Black,
                radius = 8.dp.toPx(),
                center = Offset(thumbX, thumbY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }
    }
}

object ColorPickerBottomSheetHelper {
    fun show(
        context: Context,
        initialTitleColor: String,
        initialContentColor: String,
        onColorSelected: (target: ColorTarget, hex: String) -> Unit
    ) {
        val dialog = BottomSheetDialog(context)
        val composeView = ComposeView(context).apply {
            setContent {
                MaterialTheme {
                    ColorPickerContent(
                        initialTitleColor = initialTitleColor,
                        initialContentColor = initialContentColor,
                        onColorSelected = onColorSelected,
                        onDismiss = { dialog.dismiss() }
                    )
                }
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
    }
}
