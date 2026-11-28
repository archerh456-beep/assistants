package com.example.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.SlideData
import com.example.data.model.SlideLayoutType
import com.example.data.templates.ReusableAsset
import com.example.data.templates.ReusableAssetCatalog
import com.example.ui.components.AssetLibraryTray
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.FloatingDragOverlay
import com.example.ui.components.LiveIndicatorBadge
import com.example.ui.components.ReusableElementView
import com.example.ui.components.SmartAlignmentGuidesOverlay
import com.example.ui.components.parseComposeColor
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.GoldAmber
import kotlin.math.roundToInt

@Composable
fun PresentationEditor(
    project: DesignProject,
    selectedSlideIndex: Int,
    selectedSlideElementId: String?,
    onSelectSlide: (Int) -> Unit,
    onSelectSlideElement: (String?) -> Unit,
    onAddSlide: () -> Unit,
    onDuplicateSlide: () -> Unit,
    onDeleteSlide: () -> Unit,
    onUpdateSlide: (Int, (SlideData) -> SlideData) -> Unit,
    onAddAssetToSlide: (ReusableAsset, Double, Double) -> Unit,
    onUpdateSlideElement: (Int, String, Boolean, (CanvasElementData) -> CanvasElementData) -> Unit,
    onDuplicateSlideElement: (Int, String) -> Unit,
    onDeleteSlideElement: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val slides = project.slides
    val safeIndex = selectedSlideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0))
    val currentSlide = slides.getOrNull(safeIndex)
    val selectedElement = currentSlide?.elements?.firstOrNull { it.id == selectedSlideElementId }

    var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var slideBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var draggingAsset by remember { mutableStateOf<ReusableAsset?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var activeCanvasDragId by remember { mutableStateOf<String?>(null) }
    var showSlideshowPreview by remember { mutableStateOf(false) }

    val isHoveringDropZone = draggingAsset != null && slideBoundsInRoot.contains(dragPointerInRoot)
    val hoverXFraction = remember(dragPointerInRoot, slideBoundsInRoot, isHoveringDropZone) {
        if (isHoveringDropZone && slideBoundsInRoot.width > 1f) {
            ((dragPointerInRoot.x - slideBoundsInRoot.left) / slideBoundsInRoot.width).coerceIn(0.05f, 0.95f)
        } else {
            0.5f
        }
    }
    val hoverYFraction = remember(dragPointerInRoot, slideBoundsInRoot, isHoveringDropZone) {
        if (isHoveringDropZone && slideBoundsInRoot.height > 1f) {
            ((dragPointerInRoot.y - slideBoundsInRoot.top) / slideBoundsInRoot.height).coerceIn(0.05f, 0.95f)
        } else {
            0.5f
        }
    }

    val liveGhostElement = remember(draggingAsset, isHoveringDropZone, hoverXFraction, hoverYFraction) {
        val asset = draggingAsset
        if (asset != null && isHoveringDropZone) {
            ReusableAssetCatalog.toCanvasElement(
                asset = asset,
                xFraction = hoverXFraction.toDouble(),
                yFraction = hoverYFraction.toDouble(),
                isWidescreen = true,
            )
        } else {
            null
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerOriginInRoot = coords.positionInRoot()
            },
    ) {
        val isWideScreen = maxWidth >= 740.dp

        if (isWideScreen) {
            // Side-by-side Live Studio on Tablets/Wide Screens
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LiveSlideHeaderBar(
                        isHoveringDropZone = isHoveringDropZone,
                        hoverXFraction = hoverXFraction,
                        hoverYFraction = hoverYFraction,
                        onOpenSlideshow = { showSlideshowPreview = true },
                    )
                    if (currentSlide != null) {
                        SlideCanvasPreview(
                            slide = currentSlide,
                            slideNumber = safeIndex + 1,
                            totalSlides = slides.size,
                            selectedElementId = selectedSlideElementId,
                            activeCanvasDragId = activeCanvasDragId,
                            liveGhostElement = liveGhostElement,
                            isHoveringDropZone = isHoveringDropZone,
                            hoverXFraction = hoverXFraction,
                            hoverYFraction = hoverYFraction,
                            onSelectElement = onSelectSlideElement,
                            onDragElementStateChange = { activeCanvasDragId = it },
                            onDragElement = { elId, dx, dy ->
                                onUpdateSlideElement(safeIndex, elId, false) { cur ->
                                    cur.copy(
                                        xFraction = (cur.xFraction + dx).coerceIn(-0.15, 0.90),
                                        yFraction = (cur.yFraction + dy).coerceIn(-0.15, 0.90),
                                    )
                                }
                            },
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .widthIn(max = 560.dp)
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .onGloballyPositioned { slideBoundsInRoot = it.boundsInRoot() }
                                .testTag("presentation_slide_canvas"),
                        )
                    }
                    SlideFilmstripSection(
                        slides = slides,
                        safeIndex = safeIndex,
                        onSelectSlide = onSelectSlide,
                        onAddSlide = onAddSlide,
                        onDuplicateSlide = onDuplicateSlide,
                        onDeleteSlide = onDeleteSlide,
                    )
                    AssetLibraryTray(
                        onTapAsset = { asset -> onAddAssetToSlide(asset, 0.72, 0.56) },
                        onDragStart = { asset, rootPos ->
                            draggingAsset = asset
                            dragPointerInRoot = rootPos
                        },
                        onDragMove = { dragPointerInRoot = it },
                        onDragEnd = {
                            val dropped = draggingAsset
                            if (dropped != null && slideBoundsInRoot.contains(dragPointerInRoot)) {
                                onAddAssetToSlide(dropped, hoverXFraction.toDouble(), hoverYFraction.toDouble())
                            }
                            draggingAsset = null
                        },
                        onDragCancel = { draggingAsset = null },
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (selectedElement != null) {
                        SlideElementInspectorCard(
                            element = selectedElement,
                            onUpdate = { recordUndo, transform ->
                                onUpdateSlideElement(safeIndex, selectedElement.id, recordUndo, transform)
                            },
                            onDuplicate = { onDuplicateSlideElement(safeIndex, selectedElement.id) },
                            onDelete = { onDeleteSlideElement(safeIndex, selectedElement.id) },
                        )
                    }
                    if (currentSlide != null) {
                        SlideContentEditorCard(
                            slide = currentSlide,
                            slideNumber = safeIndex + 1,
                            onUpdateSlide = { transform -> onUpdateSlide(safeIndex, transform) },
                        )
                    }
                }
            }
        } else {
            // Compact Portrait: Pinned Live Preview Stage at Top + Scrollable Controls Below
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(top = 6.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        LiveSlideHeaderBar(
                            isHoveringDropZone = isHoveringDropZone,
                            hoverXFraction = hoverXFraction,
                            hoverYFraction = hoverYFraction,
                            onOpenSlideshow = { showSlideshowPreview = true },
                        )
                        if (currentSlide != null) {
                            SlideCanvasPreview(
                                slide = currentSlide,
                                slideNumber = safeIndex + 1,
                                totalSlides = slides.size,
                                selectedElementId = selectedSlideElementId,
                                activeCanvasDragId = activeCanvasDragId,
                                liveGhostElement = liveGhostElement,
                                isHoveringDropZone = isHoveringDropZone,
                                hoverXFraction = hoverXFraction,
                                hoverYFraction = hoverYFraction,
                                onSelectElement = onSelectSlideElement,
                                onDragElementStateChange = { activeCanvasDragId = it },
                                onDragElement = { elId, dx, dy ->
                                    onUpdateSlideElement(safeIndex, elId, false) { cur ->
                                        cur.copy(
                                            xFraction = (cur.xFraction + dx).coerceIn(-0.15, 0.90),
                                            yFraction = (cur.yFraction + dy).coerceIn(-0.15, 0.90),
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .widthIn(max = 390.dp)
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .onGloballyPositioned { slideBoundsInRoot = it.boundsInRoot() }
                                    .testTag("presentation_slide_canvas"),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SlideFilmstripSection(
                        slides = slides,
                        safeIndex = safeIndex,
                        onSelectSlide = onSelectSlide,
                        onAddSlide = onAddSlide,
                        onDuplicateSlide = onDuplicateSlide,
                        onDeleteSlide = onDeleteSlide,
                    )

                    AssetLibraryTray(
                        onTapAsset = { asset -> onAddAssetToSlide(asset, 0.72, 0.56) },
                        onDragStart = { asset, rootPos ->
                            draggingAsset = asset
                            dragPointerInRoot = rootPos
                        },
                        onDragMove = { dragPointerInRoot = it },
                        onDragEnd = {
                            val dropped = draggingAsset
                            if (dropped != null && slideBoundsInRoot.contains(dragPointerInRoot)) {
                                onAddAssetToSlide(dropped, hoverXFraction.toDouble(), hoverYFraction.toDouble())
                            }
                            draggingAsset = null
                        },
                        onDragCancel = { draggingAsset = null },
                    )

                    if (selectedElement != null) {
                        SlideElementInspectorCard(
                            element = selectedElement,
                            onUpdate = { recordUndo, transform ->
                                onUpdateSlideElement(safeIndex, selectedElement.id, recordUndo, transform)
                            },
                            onDuplicate = { onDuplicateSlideElement(safeIndex, selectedElement.id) },
                            onDelete = { onDeleteSlideElement(safeIndex, selectedElement.id) },
                        )
                    }

                    if (currentSlide != null) {
                        SlideContentEditorCard(
                            slide = currentSlide,
                            slideNumber = safeIndex + 1,
                            onUpdateSlide = { transform -> onUpdateSlide(safeIndex, transform) },
                        )
                    }
                }
            }
        }

        FloatingDragOverlay(
            asset = draggingAsset,
            pointerInRoot = dragPointerInRoot,
            containerOriginInRoot = containerOriginInRoot,
        )
    }

    if (showSlideshowPreview) {
        SlideshowLivePreviewDialog(
            slides = slides,
            initialIndex = safeIndex,
            onDismiss = { showSlideshowPreview = false },
        )
    }
}

@Composable
private fun LiveSlideHeaderBar(
    isHoveringDropZone: Boolean,
    hoverXFraction: Float,
    hoverYFraction: Float,
    onOpenSlideshow: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        LiveIndicatorBadge(
            label = "معاينة الشريحة",
            isDraggingOver = isHoveringDropZone,
            dragXPercent = (hoverXFraction * 100f).roundToInt(),
            dragYPercent = (hoverYFraction * 100f).roundToInt(),
        )
        FilledTonalButton(
            onClick = onOpenSlideshow,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("presentation_slideshow_button"),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("تشغيل العرض", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SlideFilmstripSection(
    slides: List<SlideData>,
    safeIndex: Int,
    onSelectSlide: (Int) -> Unit,
    onAddSlide: () -> Unit,
    onDuplicateSlide: () -> Unit,
    onDeleteSlide: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("الشرائح (${slides.size})", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onAddSlide, modifier = Modifier.testTag("add_slide_button")) {
                    Icon(Icons.Rounded.Add, contentDescription = "إضافة شريحة", tint = GoldAmber)
                }
                IconButton(onClick = onDuplicateSlide) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الشريحة")
                }
                IconButton(onClick = onDeleteSlide, enabled = slides.size > 1) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "حذف الشريحة",
                        tint = if (slides.size > 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            slides.forEachIndexed { index, slide ->
                val isSelected = index == safeIndex
                val sBg = parseComposeColor(slide.bgHex)
                val sAccent = parseComposeColor(slide.accentHex, GoldAmber)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = sBg,
                    border = BorderStroke(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) GoldAmber else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .size(width = 136.dp, height = 78.dp)
                        .clickable { onSelectSlide(index) }
                        .testTag("slide_thumb_$index"),
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val tw = maxWidth
                        val th = maxHeight
                        slide.elements.forEach { el ->
                            Box(
                                modifier = Modifier
                                    .offset(x = tw * el.xFraction.toFloat(), y = th * el.yFraction.toFloat())
                                    .size(
                                        width = (tw * el.widthFraction.toFloat()).coerceAtLeast(12.dp),
                                        height = (th * el.heightFraction.toFloat()).coerceAtLeast(8.dp),
                                    )
                                    .alpha(el.opacity.toFloat().coerceIn(0.2f, 1f)),
                            ) {
                                ReusableElementView(element = el, scaleFactor = 0.28f)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(sAccent)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = slide.title.ifBlank { "شريحة ${index + 1}" },
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "#${index + 1}${if (slide.elements.isNotEmpty()) " • ${slide.elements.size}" else ""}",
                                color = sAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideContentEditorCard(
    slide: SlideData,
    slideNumber: Int,
    onUpdateSlide: ((SlideData) -> SlideData) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "تحرير محتوى الشريحة #$slideNumber",
                style = MaterialTheme.typography.titleMedium,
                color = GoldAmber,
            )

            Text("تخطيط الشريحة", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SlideLayoutType.entries.forEach { layoutType ->
                    FilterChip(
                        selected = slide.layout == layoutType.value,
                        onClick = { onUpdateSlide { it.copy(layout = layoutType.value) } },
                        label = { Text(layoutType.labelAr) },
                    )
                }
            }

            OutlinedTextField(
                value = slide.title,
                onValueChange = { valStr -> onUpdateSlide { it.copy(title = valStr) } },
                label = { Text("العنوان الرئيسي للشريحة") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slide_title_input"),
            )

            OutlinedTextField(
                value = slide.subtitle,
                onValueChange = { valStr -> onUpdateSlide { it.copy(subtitle = valStr) } },
                label = { Text("العنوان الفرعي") },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = slide.body,
                onValueChange = { valStr -> onUpdateSlide { it.copy(body = valStr) } },
                label = { Text("النص / النقاط التفصيلية") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("لون خلفية الشريحة", style = MaterialTheme.typography.labelLarge)
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                ColorSwatchRow(
                    selectedHex = slide.bgHex,
                    onSelectHex = { hex -> onUpdateSlide { it.copy(bgHex = hex) } },
                )
            }

            Text("لون التمييز والعناوين", style = MaterialTheme.typography.labelLarge)
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                ColorSwatchRow(
                    selectedHex = slide.accentHex,
                    onSelectHex = { hex -> onUpdateSlide { it.copy(accentHex = hex) } },
                )
            }
        }
    }
}

@Composable
private fun SlideCanvasPreview(
    slide: SlideData,
    slideNumber: Int,
    totalSlides: Int,
    selectedElementId: String?,
    activeCanvasDragId: String?,
    liveGhostElement: CanvasElementData?,
    isHoveringDropZone: Boolean,
    hoverXFraction: Float,
    hoverYFraction: Float,
    onSelectElement: (String?) -> Unit,
    onDragElementStateChange: (String?) -> Unit,
    onDragElement: (String, Double, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = parseComposeColor(slide.bgHex)
    val accent = parseComposeColor(slide.accentHex, CyanElectric)
    val textColor = parseComposeColor(slide.textColorHex, Color.White)
    val layout = SlideLayoutType.fromString(slide.layout)
    val activeDraggedElement = slide.elements.firstOrNull { it.id == activeCanvasDragId }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(
                width = if (isHoveringDropZone) 2.5.dp else 1.dp,
                color = if (isHoveringDropZone) CyanElectric else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable { onSelectElement(null) },
    ) {
        val density = LocalDensity.current
        val stageWidthPx = with(density) { maxWidth.toPx() }
        val stageHeightPx = with(density) { maxHeight.toPx() }
        val scaleFactor = (stageWidthPx / 420f).coerceIn(0.55f, 1.3f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(accent)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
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
                fontSize = if (layout == SlideLayoutType.STAT_HIGHLIGHT) 28.sp else 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = textAlign,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (slide.subtitle.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = slide.subtitle,
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = textAlign,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (slide.body.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = slide.body,
                    color = textColor.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    textAlign = textAlign,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Interactive Slide Elements
        slide.elements.forEach { el ->
            val isSelected = el.id == selectedElementId
            val xPx = (el.xFraction * stageWidthPx).roundToInt()
            val yPx = (el.yFraction * stageHeightPx).roundToInt()
            val wDp = maxWidth * el.widthFraction.toFloat()
            val hDp = maxHeight * el.heightFraction.toFloat()
            val shape = if (el.type == ElementType.SHAPE_CIRCLE.value) CircleShape
            else RoundedCornerShape(el.cornerRadiusDp.dp)

            Box(
                modifier = Modifier
                    .offset { IntOffset(xPx, yPx) }
                    .size(width = wDp.coerceAtLeast(28.dp), height = hDp.coerceAtLeast(22.dp))
                    .alpha(el.opacity.toFloat().coerceIn(0.1f, 1f))
                    .clip(shape)
                    .then(if (isSelected) Modifier.border(2.dp, CyanElectric, shape) else Modifier)
                    .pointerInput(el.id, stageWidthPx, stageHeightPx) {
                        detectDragGestures(
                            onDragStart = {
                                onSelectElement(el.id)
                                onDragElementStateChange(el.id)
                            },
                            onDragEnd = { onDragElementStateChange(null) },
                            onDragCancel = { onDragElementStateChange(null) },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val dx = dragAmount.x / stageWidthPx.coerceAtLeast(1f)
                                val dy = dragAmount.y / stageHeightPx.coerceAtLeast(1f)
                                onDragElement(el.id, dx.toDouble(), dy.toDouble())
                            },
                        )
                    }
                    .clickable { onSelectElement(el.id) },
                contentAlignment = Alignment.Center,
            ) {
                ReusableElementView(element = el, scaleFactor = scaleFactor)
            }
        }

        // Real-Time In-Slide Ghost Preview & Smart Alignment Guides during Drag-and-Drop
        if (liveGhostElement != null && isHoveringDropZone) {
            SmartAlignmentGuidesOverlay(
                xFraction = hoverXFraction,
                yFraction = hoverYFraction,
            )
            val gxPx = (liveGhostElement.xFraction * stageWidthPx).roundToInt()
            val gyPx = (liveGhostElement.yFraction * stageHeightPx).roundToInt()
            val gwDp = maxWidth * liveGhostElement.widthFraction.toFloat()
            val ghDp = maxHeight * liveGhostElement.heightFraction.toFloat()
            Box(
                modifier = Modifier
                    .offset { IntOffset(gxPx, gyPx) }
                    .size(width = gwDp.coerceAtLeast(28.dp), height = ghDp.coerceAtLeast(22.dp))
                    .alpha(0.80f)
                    .border(2.dp, CyanElectric, RoundedCornerShape(10.dp))
                    .background(CyanElectric.copy(alpha = 0.08f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                ReusableElementView(element = liveGhostElement, scaleFactor = scaleFactor)
            }
        } else if (activeDraggedElement != null) {
            SmartAlignmentGuidesOverlay(
                xFraction = (activeDraggedElement.xFraction + activeDraggedElement.widthFraction / 2.0).toFloat(),
                yFraction = (activeDraggedElement.yFraction + activeDraggedElement.heightFraction / 2.0).toFloat(),
            )
        }

        Text(
            text = "$slideNumber / $totalSlides • PPTX",
            color = textColor.copy(alpha = 0.55f),
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
