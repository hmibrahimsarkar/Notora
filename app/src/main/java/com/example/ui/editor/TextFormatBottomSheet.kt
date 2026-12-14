package com.example.ui.editor

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.bottomsheet.BottomSheetDialog

val AmberAccentColor = Color(0xFFC9971F)
val AmberLightBgColor = Color(0xFFFFF9E6)
val GrayLabelColor = Color(0xFF718096)
val BorderColor = Color(0xFFE2E8F0)

fun showTextFormatBottomSheet(
    context: Context,
    initialBold: Boolean,
    initialItalic: Boolean,
    initialUnderline: Boolean,
    initialStrikethrough: Boolean,
    initialTextAlign: String,
    initialLineBreakMode: String,
    initialFontSize: Int,
    initialLineSpacing: Float,
    onFormatChanged: (
        isBold: Boolean,
        isItalic: Boolean,
        isUnderline: Boolean,
        isStrikethrough: Boolean,
        textAlign: String,
        lineBreakMode: String,
        fontSize: Int,
        lineSpacing: Float
    ) -> Unit
) {
    val dialog = BottomSheetDialog(context)
    val composeView = ComposeView(context).apply {
        setContent {
            MaterialTheme {
                TextFormatBottomSheetContent(
                    initialBold = initialBold,
                    initialItalic = initialItalic,
                    initialUnderline = initialUnderline,
                    initialStrikethrough = initialStrikethrough,
                    initialTextAlign = initialTextAlign,
                    initialLineBreakMode = initialLineBreakMode,
                    initialFontSize = initialFontSize,
                    initialLineSpacing = initialLineSpacing,
                    onUpdateLive = { b, i, u, s, align, breakMode, size, spacing ->
                        onFormatChanged(b, i, u, s, align, breakMode, size, spacing)
                    },
                    onDismiss = {
                        dialog.dismiss()
                    }
                )
            }
        }
    }
    dialog.setContentView(composeView)
    dialog.show()
}

@Composable
fun TextFormatBottomSheetContent(
    initialBold: Boolean,
    initialItalic: Boolean,
    initialUnderline: Boolean,
    initialStrikethrough: Boolean,
    initialTextAlign: String,
    initialLineBreakMode: String,
    initialFontSize: Int,
    initialLineSpacing: Float,
    onUpdateLive: (
        isBold: Boolean,
        isItalic: Boolean,
        isUnderline: Boolean,
        isStrikethrough: Boolean,
        textAlign: String,
        lineBreakMode: String,
        fontSize: Int,
        lineSpacing: Float
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var isBold by remember { mutableStateOf(initialBold) }
    var isItalic by remember { mutableStateOf(initialItalic) }
    var isUnderline by remember { mutableStateOf(initialUnderline) }
    var isStrikethrough by remember { mutableStateOf(initialStrikethrough) }
    var textAlignState by remember { mutableStateOf(initialTextAlign) }
    var lineBreakModeState by remember { mutableStateOf(initialLineBreakMode) }
    var fontSizeState by remember { mutableIntStateOf(initialFontSize) }
    var lineSpacingState by remember { mutableFloatStateOf(initialLineSpacing) }

    fun notifyChange() {
        onUpdateLive(
            isBold,
            isItalic,
            isUnderline,
            isStrikethrough,
            textAlignState,
            lineBreakModeState,
            fontSizeState,
            lineSpacingState
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Drag Handle
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(4.dp)
                .background(BorderColor, shape = RoundedCornerShape(2.dp))
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Header Title
        Text(
            text = "টেক্সট ফরম্যাটিং",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section 1: Text Style
        SectionLabel(text = "টেক্সট স্টাইল")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StyleToggleButton(
                modifier = Modifier.weight(1f),
                label = "B",
                isSelected = isBold,
                fontWeight = FontWeight.Bold,
                onClick = {
                    isBold = !isBold
                    notifyChange()
                }
            )
            StyleToggleButton(
                modifier = Modifier.weight(1f),
                label = "I",
                isSelected = isItalic,
                fontStyle = FontStyle.Italic,
                onClick = {
                    isItalic = !isItalic
                    notifyChange()
                }
            )
            StyleToggleButton(
                modifier = Modifier.weight(1f),
                label = "U",
                isSelected = isUnderline,
                textDecoration = TextDecoration.Underline,
                onClick = {
                    isUnderline = !isUnderline
                    notifyChange()
                }
            )
            StyleToggleButton(
                modifier = Modifier.weight(1f),
                label = "S",
                isSelected = isStrikethrough,
                textDecoration = TextDecoration.LineThrough,
                onClick = {
                    isStrikethrough = !isStrikethrough
                    notifyChange()
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 2: Text Alignment
        SectionLabel(text = "সারিবদ্ধকরণ")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AlignIconButton(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                isSelected = textAlignState.equals("LEFT", ignoreCase = true),
                onClick = {
                    textAlignState = "LEFT"
                    notifyChange()
                }
            )
            AlignIconButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.FormatAlignCenter,
                isSelected = textAlignState.equals("CENTER", ignoreCase = true),
                onClick = {
                    textAlignState = "CENTER"
                    notifyChange()
                }
            )
            AlignIconButton(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                isSelected = textAlignState.equals("RIGHT", ignoreCase = true),
                onClick = {
                    textAlignState = "RIGHT"
                    notifyChange()
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 3: Auto Line Break
        SectionLabel(text = "অটো লাইন ব্রেক")
        Spacer(modifier = Modifier.height(8.dp))
        val lineBreakOptions = listOf("LINE_BY_LINE" to "লাইন বাই লাইন", "OFF" to "বন্ধ", "WORD_WRAP" to "শব্দ অনুযায়ী")
        val currentBreakLabel = lineBreakOptions.find { it.first == lineBreakModeState }?.second ?: "লাইন বাই লাইন"
        DropdownSelectorBox(
            selectedLabel = currentBreakLabel,
            options = lineBreakOptions.map { it.second },
            onOptionSelected = { label ->
                val code = lineBreakOptions.find { it.second == label }?.first ?: "LINE_BY_LINE"
                lineBreakModeState = code
                notifyChange()
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section 4: Font Size
        SectionLabel(text = "ফন্ট সাইজ")
        Spacer(modifier = Modifier.height(8.dp))
        val fontSizes = listOf(12, 16, 18, 20, 24, 28, 32)
        DropdownSelectorBox(
            selectedLabel = "${fontSizeState}px",
            options = fontSizes.map { "${it}px" },
            onOptionSelected = { label ->
                val size = label.replace("px", "").toIntOrNull() ?: 18
                fontSizeState = size
                notifyChange()
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section 5: Line Spacing
        SectionLabel(text = "লাইন স্পেসিং")
        Spacer(modifier = Modifier.height(8.dp))
        val lineSpacings = listOf(1.0f, 1.2f, 1.4f, 1.6f, 1.8f, 2.0f)
        DropdownSelectorBox(
            selectedLabel = "${String.format("%.1f", lineSpacingState)}x",
            options = lineSpacings.map { "${String.format("%.1f", it)}x" },
            onOptionSelected = { label ->
                val spacing = label.replace("x", "").toFloatOrNull() ?: 1.6f
                lineSpacingState = spacing
                notifyChange()
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Bottom Done Button
        Button(
            onClick = {
                notifyChange()
                onDismiss()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberAccentColor,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "সম্পন্ন",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = GrayLabelColor
    )
}

@Composable
fun StyleToggleButton(
    modifier: Modifier = Modifier,
    label: String,
    isSelected: Boolean,
    fontWeight: FontWeight = FontWeight.Normal,
    fontStyle: FontStyle = FontStyle.Normal,
    textDecoration: TextDecoration = TextDecoration.None,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(
                color = if (isSelected) AmberLightBgColor else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) AmberAccentColor else BorderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 17.sp,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            textDecoration = textDecoration,
            color = if (isSelected) AmberAccentColor else Color(0xFF2D3748)
        )
    }
}

@Composable
fun AlignIconButton(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(
                color = if (isSelected) AmberLightBgColor else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) AmberAccentColor else BorderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) AmberAccentColor else Color(0xFF4A5568),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun DropdownSelectorBox(
    selectedLabel: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Color.White, shape = RoundedCornerShape(12.dp))
            .border(1.dp, BorderColor, shape = RoundedCornerShape(12.dp))
            .clickable { expanded = true }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedLabel,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2D3748)
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = Color(0xFF718096)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(Color.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            fontSize = 15.sp,
                            color = if (option == selectedLabel) AmberAccentColor else Color(0xFF2D3748),
                            fontWeight = if (option == selectedLabel) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
