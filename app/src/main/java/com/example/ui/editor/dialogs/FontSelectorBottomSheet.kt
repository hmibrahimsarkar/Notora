package com.example.ui.editor.dialogs

import android.content.Context
import android.os.Vibrator
import android.widget.TextView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.utils.FontInfo
import com.example.utils.FontManager
import com.google.android.material.bottomsheet.BottomSheetDialog

val FilterCategories = listOf("সব", "ক্যালিগ্রাফি", "আধুনিক", "ক্লাসিক", "হাতের লেখা")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontSelectorContent(
    initialFontId: String,
    sampleSnippet: String,
    onFontSelected: (fontId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedFontId by remember { mutableStateOf(initialFontId.ifBlank { "default" }) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("সব") }

    val allFonts = remember { FontManager.fonts }

    val filteredFonts by remember(searchQuery, selectedCategory) {
        derivedStateOf {
            allFonts.filter { font ->
                val matchesSearch = searchQuery.isBlank() ||
                        font.name.contains(searchQuery, ignoreCase = true) ||
                        font.description.contains(searchQuery, ignoreCase = true) ||
                        font.tag.contains(searchQuery, ignoreCase = true)

                val matchesCategory = when (selectedCategory) {
                    "ক্যালিগ্রাফি" -> font.tag.contains("ক্যালোগ্রাফি") || font.tag.contains("শৈল্পিক লিপি") || font.tag.contains("বসন্ত লিপি") || font.tag.contains("আলপনাময়") || font.tag.contains("নান্দনিক")
                    "আধুনিক" -> font.tag.contains("আধুনিক") || font.tag.contains("ডিজিটাল") || font.tag.contains("অনলাইন লিপি") || font.tag.contains("সহজ লিপি") || font.tag.contains("পঠন লিপি")
                    "ক্লাসিক" -> font.tag.contains("সাহিত্যিক") || font.tag.contains("পুথিশৈলী") || font.tag.contains("ঐতিহ্যবাহী") || font.tag.contains("চিরায়ত") || font.tag.contains("মুদ্রিত লিপি") || font.tag.contains("ভাবগম্ভীর") || font.tag.contains("কল্পনালিপি")
                    "হাতের লেখা" -> font.tag.contains("ডায়েরি লিপি") || font.tag.contains("সূক্ষ্ম বর্ণ")
                    else -> true
                }

                matchesSearch && matchesCategory
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.88f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Drag Handle Bar
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Header Title
            Text(
                text = "ফন্ট নির্বাচন করুন",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ফন্টের নাম দিয়ে খুঁজুন...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GoldDark) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldAccent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Tabs (Horizontal Scrollable Chips)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(FilterCategories.size) { index ->
                    val cat = FilterCategories[index]
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAccent,
                            selectedLabelColor = DeepNavy,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) GoldDark else Color.Transparent
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fixed Live Preview Banner Pinned at Top
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "লাইভ ফন্ট প্রিভিউ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val selectedFontInfo = remember(selectedFontId) {
                        allFonts.find { it.id == selectedFontId } ?: allFonts.first()
                    }
                    val currentTypeface = remember(selectedFontId) {
                        FontManager.getTypeface(context, selectedFontId)
                    }

                    // Render Preview using AndroidView for 100% native Bengali font support
                    val previewTextToShow = if (sampleSnippet.isNotBlank()) sampleSnippet else "আপনার চিন্তা ও নোট মনের মতো করে লিখুন"
                    val textColorInt = MaterialTheme.colorScheme.onSurface.toArgb()

                    AndroidView(
                        factory = { ctx ->
                            TextView(ctx).apply {
                                textSize = 18f
                                setTextColor(textColorInt)
                                textAlignment = android.view.View.TEXT_ALIGNMENT_CENTER
                                maxLines = 2
                                ellipsize = android.text.TextUtils.TruncateAt.END
                            }
                        },
                        update = { tv ->
                            tv.typeface = currentTypeface
                            tv.text = previewTextToShow
                            tv.setTextColor(textColorInt)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = selectedFontInfo.name + " • " + selectedFontInfo.tag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable Font Cards List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                itemsIndexed(filteredFonts) { index, fontInfo ->
                    val isSelected = selectedFontId == fontInfo.id
                    val typeface = remember(fontInfo.id) {
                        FontManager.getTypeface(context, fontInfo.id)
                    }

                    // Staggered Entrance Animation
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically(
                            initialOffsetY = { 30 * (index % 5 + 1) }
                        )
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    selectedFontId = fontInfo.id
                                    onFontSelected(fontInfo.id)
                                    // Subtle haptic feedback
                                    try {
                                        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                                        vibrator?.vibrate(30)
                                    } catch (_: Exception) {}
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected)
                                    GoldAccent.copy(alpha = 0.15f)
                                else
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left: Font Name & Tag
                                Column(
                                    modifier = Modifier.width(110.dp)
                                ) {
                                    Text(
                                        text = fontInfo.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = GoldDark.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = fontInfo.tag,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                color = GoldDark,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Center: Native Bengali Sample Line Preview
                                val itemTextColorInt = MaterialTheme.colorScheme.onSurface.toArgb()
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    AndroidView(
                                        factory = { ctx ->
                                            TextView(ctx).apply {
                                                textSize = 15f
                                                setTextColor(itemTextColorInt)
                                                maxLines = 1
                                                ellipsize = android.text.TextUtils.TruncateAt.END
                                            }
                                        },
                                        update = { tv ->
                                            tv.typeface = typeface
                                            tv.text = fontInfo.sampleText
                                            tv.setTextColor(itemTextColorInt)
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Right: Selection Checkmark
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(GoldAccent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = DeepNavy,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Done Button
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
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

object FontSelectorBottomSheetHelper {
    fun show(
        context: Context,
        initialFontId: String,
        sampleSnippet: String,
        onFontSelected: (fontId: String) -> Unit
    ) {
        val dialog = BottomSheetDialog(context)
        val composeView = ComposeView(context).apply {
            setContent {
                MaterialTheme {
                    FontSelectorContent(
                        initialFontId = initialFontId,
                        sampleSnippet = sampleSnippet,
                        onFontSelected = onFontSelected,
                        onDismiss = { dialog.dismiss() }
                    )
                }
            }
        }
        dialog.setContentView(composeView)
        dialog.show()
    }
}
