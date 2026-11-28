package com.example.ui.editor

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CanvasElementData
import com.example.data.model.ElementType
import com.example.data.model.SlideData
import com.example.data.model.SlideLayoutType
import com.example.data.templates.ReusableAssetCatalog
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.LiveIndicatorBadge
import com.example.ui.components.ReusableElementView
import com.example.ui.components.parseComposeColor
import com.example.ui.theme.CyanElectric
import kotlin.math.roundToInt

@Composable
fun SlideshowLivePreviewDialog(
    slides: List<SlideData>,
    initialIndex: Int,
    onDismiss: () -> Unit,
) {
    if (slides.isEmpty()) return
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, slides.lastIndex)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF090B14),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LiveIndicatorBadge(label = "عرض تقديمي مباشر")
                    Text(
                        text = "${currentIndex + 1} / ${slides.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق العرض", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = currentIndex,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "slideshow_transition",
                    ) { idx ->
                        val slide = slides[idx]
                        val bg = parseComposeColor(slide.bgHex)
                        val accent = parseComposeColor(slide.accentHex, CyanElectric)
                        val textColor = parseComposeColor(slide.textColorHex, Color.White)
                        val layout = SlideLayoutType.fromString(slide.layout)

                        BoxWithConstraints(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(bg)
                                .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                        ) {
                            val density = LocalDensity.current
                            val stageWidthPx = with(density) { maxWidth.toPx() }
                            val stageHeightPx = with(density) { maxHeight.toPx() }
                            val scaleFactor = (stageWidthPx / 420f).coerceIn(0.75f, 1.5f)

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .background(accent)
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 26.dp, vertical = 22.dp),
                                verticalArrangement = when (layout) {
                                    SlideLayoutType.COVER, SlideLayoutType.STAT_HIGHLIGHT, SlideLayoutType.QUOTE -> Arrangement.Center
                                    else -> Arrangement.Top
                                },
                                horizontalAlignment = when (layout) {
                                    SlideLayoutType.COVER, SlideLayoutType.STAT_HIGHLIGHT, SlideLayoutType.QUOTE -> Alignment.CenterHorizontally
                                    else -> Alignment.Start
                                },
                            ) {
                                val textAlign = if (layout == SlideLayoutType.COVER || layout == SlideLayoutType.STAT_HIGHLIGHT || layout == SlideLayoutType.QUOTE) {
                                    TextAlign.Center
                                } else {
                                    TextAlign.Start
                                }
                                Text(
                                    text = slide.title,
                                    color = accent,
                                    fontSize = (if (layout == SlideLayoutType.STAT_HIGHLIGHT) 34 else 24).sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = textAlign,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (slide.subtitle.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = slide.subtitle,
                                        color = textColor,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = textAlign,
                                    )
                                }
                                if (slide.body.isNotBlank()) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = slide.body,
                                        color = textColor.copy(alpha = 0.88f),
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        textAlign = textAlign,
                                    )
                                }
                            }

                            slide.elements.forEach { el ->
                                val xPx = (el.xFraction * stageWidthPx).roundToInt()
                                val yPx = (el.yFraction * stageHeightPx).roundToInt()
                                val wDp = maxWidth * el.widthFraction.toFloat()
                                val hDp = maxHeight * el.heightFraction.toFloat()
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(xPx, yPx) }
                                        .size(width = wDp.coerceAtLeast(32.dp), height = hDp.coerceAtLeast(24.dp))
                                        .alpha(el.opacity.toFloat().coerceIn(0.1f, 1f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ReusableElementView(element = el, scaleFactor = scaleFactor)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0,
                        modifier = Modifier.testTag("slideshow_prev_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("السابق")
                    }
                    Spacer(Modifier.width(16.dp))
                    FilledTonalButton(
                        onClick = { if (currentIndex < slides.lastIndex) currentIndex++ },
                        enabled = currentIndex < slides.lastIndex,
                        modifier = Modifier.testTag("slideshow_next_button"),
                    ) {
                        Text("التالي")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
fun SlideElementInspectorCard(
    element: CanvasElementData,
    onUpdate: (Boolean, (CanvasElementData) -> CanvasElementData) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    val elType = ElementType.fromString(element.type)
    val isChart = elType == ElementType.CHART_BAR ||
        elType == ElementType.CHART_PIE ||
        elType == ElementType.CHART_LINE
    val isImage = elType == ElementType.IMAGE_ART
    val isIcon = elType == ElementType.ICON
    val isShape = elType == ElementType.SHAPE_CIRCLE ||
        elType == ElementType.SHAPE_RECT ||
        elType == ElementType.SHAPE_TRIANGLE ||
        elType == ElementType.SHAPE_DIAMOND ||
        elType == ElementType.SHAPE_STAR ||
        elType == ElementType.SHAPE_PILL

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, CyanElectric.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "عنصر الشريحة: ${elType.labelAr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanElectric,
                )
                Row {
                    IconButton(onClick = onDuplicate) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ العنصر")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "حذف العنصر",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            when {
                isChart -> {
                    OutlinedTextField(
                        value = element.text,
                        onValueChange = { txt -> onUpdate(false) { it.copy(text = txt) } },
                        label = { Text("عنوان الرسم البياني") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = element.assetKey,
                        onValueChange = { data -> onUpdate(false) { it.copy(assetKey = data) } },
                        label = { Text("البيانات (مثال: ر1:35,ر2:65,ر3:95)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                isIcon -> {
                    Text("لون الأيقونة", style = MaterialTheme.typography.labelLarge)
                    Box(Modifier.horizontalScroll(rememberScrollState())) {
                        ColorSwatchRow(
                            selectedHex = element.colorHex,
                            onSelectHex = { hex -> onUpdate(true) { it.copy(colorHex = hex) } },
                        )
                    }
                }

                isImage -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReusableAssetCatalog.images.forEach { imgAsset ->
                            val isCurrent = element.assetKey == imgAsset.assetKey
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) CyanElectric else MaterialTheme.colorScheme.outline,
                                ),
                                modifier = Modifier
                                    .size(width = 80.dp, height = 54.dp)
                                    .clickable {
                                        onUpdate(true) { it.copy(assetKey = imgAsset.assetKey) }
                                    },
                            ) {
                                imgAsset.previewDrawableRes?.let { resId ->
                                    Image(
                                        painter = painterResource(resId),
                                        contentDescription = imgAsset.titleAr,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                    }
                }

                !isShape -> {
                    OutlinedTextField(
                        value = element.text,
                        onValueChange = { txt -> onUpdate(false) { it.copy(text = txt) } },
                        label = { Text("نص العنصر") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (isShape || isChart) {
                Text("لون التعبئة", style = MaterialTheme.typography.labelLarge)
                Box(Modifier.horizontalScroll(rememberScrollState())) {
                    ColorSwatchRow(
                        selectedHex = if (isChart) element.colorHex else element.bgColorHex,
                        includeTransparent = isShape,
                        onSelectHex = { hex ->
                            onUpdate(true) {
                                if (isChart) it.copy(colorHex = hex) else it.copy(bgColorHex = hex)
                            }
                        },
                    )
                }
            }

            Text(
                text = "العرض: ${(element.widthFraction * 100).roundToInt()}%  •  الارتفاع: ${(element.heightFraction * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
            )
            Slider(
                value = element.widthFraction.toFloat(),
                onValueChange = { w -> onUpdate(false) { it.copy(widthFraction = w.toDouble()) } },
                valueRange = 0.10f..0.90f,
            )
            Slider(
                value = element.heightFraction.toFloat(),
                onValueChange = { h -> onUpdate(false) { it.copy(heightFraction = h.toDouble()) } },
                valueRange = 0.08f..0.85f,
            )
        }
    }
}
