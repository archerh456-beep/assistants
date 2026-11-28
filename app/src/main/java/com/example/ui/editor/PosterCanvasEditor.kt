package com.example.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.CanvasAspectRatio
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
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
import kotlin.math.roundToInt

@Composable
fun PosterCanvasEditor(
    project: DesignProject,
    selectedElementId: String?,
    onSelectElement: (String?) -> Unit,
    onAddAsset: (ReusableAsset, Double, Double) -> Unit,
    onUpdateElement: (String, Boolean, (CanvasElementData) -> CanvasElementData) -> Unit,
    onMoveLayer: (String, Boolean) -> Unit,
    onDuplicateElement: (String) -> Unit,
    onDeleteElement: (String) -> Unit,
    onUpdateTheme: (String, String) -> Unit,
    onUpdateAspectRatio: (CanvasAspectRatio) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedElement = project.elements.firstOrNull { it.id == selectedElementId }
    var activeInspectorTab by remember { mutableStateOf(0) } // 0: Layer Properties, 1: Canvas Settings

    var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var canvasBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var draggingAsset by remember { mutableStateOf<ReusableAsset?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

    val isHoveringDropZone = draggingAsset != null && canvasBoundsInRoot.contains(dragPointerInRoot)
    val hoverXFraction = remember(dragPointerInRoot, canvasBoundsInRoot, isHoveringDropZone) {
        if (isHoveringDropZone && canvasBoundsInRoot.width > 1f) {
            ((dragPointerInRoot.x - canvasBoundsInRoot.left) / canvasBoundsInRoot.width).coerceIn(0.05f, 0.95f)
        } else 0.5f
    }
    val hoverYFraction = remember(dragPointerInRoot, canvasBoundsInRoot, isHoveringDropZone) {
        if (isHoveringDropZone && canvasBoundsInRoot.height > 1f) {
            ((dragPointerInRoot.y - canvasBoundsInRoot.top) / canvasBoundsInRoot.height).coerceIn(0.05f, 0.95f)
        } else 0.5f
    }
    val liveGhostElement = remember(draggingAsset, isHoveringDropZone, hoverXFraction, hoverYFraction, project.aspectRatio) {
        val asset = draggingAsset
        if (asset != null && isHoveringDropZone) {
            ReusableAssetCatalog.toCanvasElement(
                asset = asset,
                xFraction = hoverXFraction.toDouble(),
                yFraction = hoverYFraction.toDouble(),
                isWidescreen = project.aspectRatioEnum == CanvasAspectRatio.WIDESCREEN_16_9,
            )
        } else null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerOriginInRoot = coords.positionInRoot()
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val ratio = project.aspectRatioEnum
            val bg = parseComposeColor(project.backgroundColorHex)
            val accent = parseComposeColor(project.accentColorHex, CyanElectric)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.Start,
            ) {
                LiveIndicatorBadge(
                    label = "معاينة التصميم",
                    isDraggingOver = isHoveringDropZone,
                    dragXPercent = (hoverXFraction * 100f).roundToInt(),
                    dragYPercent = (hoverYFraction * 100f).roundToInt(),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .aspectRatio(ratio.ratioFloat)
                        .onGloballyPositioned { coords ->
                            canvasBoundsInRoot = coords.boundsInRoot()
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(bg, bg.copy(alpha = 0.92f), accent.copy(alpha = 0.16f))
                            )
                        )
                        .border(
                            width = if (isHoveringDropZone) 2.5.dp else 1.dp,
                            color = if (isHoveringDropZone) CyanElectric else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(18.dp),
                        )
                        .clickable { onSelectElement(null) }
                        .testTag("poster_canvas_stage"),
                ) {
                    val density = LocalDensity.current
                    val stageWidthPx = with(density) { maxWidth.toPx() }
                    val stageHeightPx = with(density) { maxHeight.toPx() }
                    val scaleFactor = (stageWidthPx / 360f).coerceIn(0.6f, 1.5f)

                    project.elements.forEach { el ->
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
                                .size(width = wDp.coerceAtLeast(36.dp), height = hDp.coerceAtLeast(28.dp))
                                .rotate(el.rotationDeg.toFloat())
                                .alpha(el.opacity.toFloat().coerceIn(0.05f, 1f))
                                .clip(shape)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.dp, CyanElectric, shape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .pointerInput(el.id, stageWidthPx, stageHeightPx) {
                                    detectDragGestures(
                                        onDragStart = { onSelectElement(el.id) },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val dx = dragAmount.x / stageWidthPx.coerceAtLeast(1f)
                                            val dy = dragAmount.y / stageHeightPx.coerceAtLeast(1f)
                                            onUpdateElement(el.id, false) { current ->
                                                current.copy(
                                                    xFraction = (current.xFraction + dx).coerceIn(-0.25, 0.92),
                                                    yFraction = (current.yFraction + dy).coerceIn(-0.25, 0.92),
                                                )
                                            }
                                        }
                                    )
                                }
                                .clickable { onSelectElement(el.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            ReusableElementView(
                                element = el,
                                scaleFactor = scaleFactor,
                            )
                        }
                    }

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
                                .size(width = gwDp.coerceAtLeast(36.dp), height = ghDp.coerceAtLeast(28.dp))
                                .alpha(0.80f)
                                .border(2.dp, CyanElectric, RoundedCornerShape(12.dp))
                                .background(CyanElectric.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            ReusableElementView(
                                element = liveGhostElement,
                                scaleFactor = scaleFactor,
                            )
                        }
                    }
                }
            }

            // Reusable Elements Library (Drag & Drop or Tap to Insert)
            AssetLibraryTray(
                onTapAsset = { asset -> onAddAsset(asset, 0.5, 0.5) },
                onDragStart = { asset, rootPos ->
                    draggingAsset = asset
                    dragPointerInRoot = rootPos
                },
                onDragMove = { rootPos ->
                    dragPointerInRoot = rootPos
                },
                onDragEnd = {
                    val dropped = draggingAsset
                    if (dropped != null && canvasBoundsInRoot.contains(dragPointerInRoot)) {
                        val xFrac = ((dragPointerInRoot.x - canvasBoundsInRoot.left) /
                            canvasBoundsInRoot.width.coerceAtLeast(1f)).toDouble().coerceIn(0.05, 0.95)
                        val yFrac = ((dragPointerInRoot.y - canvasBoundsInRoot.top) /
                            canvasBoundsInRoot.height.coerceAtLeast(1f)).toDouble().coerceIn(0.05, 0.95)
                        onAddAsset(dropped, xFrac, yFrac)
                    }
                    draggingAsset = null
                },
                onDragCancel = { draggingAsset = null },
            )

            Spacer(Modifier.height(14.dp))

            // Inspector Mode Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = activeInspectorTab == 0,
                    onClick = { activeInspectorTab = 0 },
                    label = { Text("خصائص العنصر المحدد") },
                )
                FilterChip(
                    selected = activeInspectorTab == 1,
                    onClick = { activeInspectorTab = 1 },
                    label = { Text("إعدادات اللوحة والمقاس") },
                )
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                if (activeInspectorTab == 1 || selectedElement == null) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (selectedElement == null && activeInspectorTab == 0) {
                            Text(
                                text = "اضغط على أي عنصر داخل اللوحة لتعديله، أو اسحب أي أيقونة/صورة/رسم بياني من المكتبة أعلاه وأفلته داخل اللوحة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text("مقاس التصميم", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CanvasAspectRatio.entries.forEach { r ->
                                FilterChip(
                                    selected = project.aspectRatioEnum == r,
                                    onClick = { onUpdateAspectRatio(r) },
                                    label = { Text(r.labelAr) },
                                )
                            }
                        }

                        Text("لون الخلفية", style = MaterialTheme.typography.labelLarge)
                        Box(Modifier.horizontalScroll(rememberScrollState())) {
                            ColorSwatchRow(
                                selectedHex = project.backgroundColorHex,
                                onSelectHex = { onUpdateTheme(it, project.accentColorHex) },
                            )
                        }

                        Text("اللون الثانوي / الإضاءة", style = MaterialTheme.typography.labelLarge)
                        Box(Modifier.horizontalScroll(rememberScrollState())) {
                            ColorSwatchRow(
                                selectedHex = project.accentColorHex,
                                onSelectHex = { onUpdateTheme(project.backgroundColorHex, it) },
                            )
                        }
                    }
                } else {
                    val elType = ElementType.fromString(selectedElement.type)
                    val isShape = elType == ElementType.SHAPE_CIRCLE ||
                        elType == ElementType.SHAPE_RECT ||
                        elType == ElementType.SHAPE_TRIANGLE ||
                        elType == ElementType.SHAPE_DIAMOND ||
                        elType == ElementType.SHAPE_STAR ||
                        elType == ElementType.SHAPE_PILL
                    val isChart = elType == ElementType.CHART_BAR ||
                        elType == ElementType.CHART_PIE ||
                        elType == ElementType.CHART_LINE
                    val isIcon = elType == ElementType.ICON
                    val isImage = elType == ElementType.IMAGE_ART

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = elType.labelAr,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyanElectric,
                            )
                            Row {
                                IconButton(onClick = { onMoveLayer(selectedElement.id, true) }) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "تقديم للأمام")
                                }
                                IconButton(onClick = { onMoveLayer(selectedElement.id, false) }) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "إرجاع للخلف")
                                }
                                IconButton(onClick = { onDuplicateElement(selectedElement.id) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ العنصر")
                                }
                                IconButton(onClick = { onDeleteElement(selectedElement.id) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "حذف العنصر",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }

                        when {
                            isIcon -> {
                                Text("تبديل الأيقونة", style = MaterialTheme.typography.labelLarge)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ReusableAssetCatalog.icons.forEach { ico ->
                                        val isCurrent = selectedElement.assetKey == ico.assetKey
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isCurrent) CyanElectric.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(
                                                width = if (isCurrent) 2.dp else 1.dp,
                                                color = if (isCurrent) CyanElectric else MaterialTheme.colorScheme.outline,
                                            ),
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clickable {
                                                    onUpdateElement(selectedElement.id, true) {
                                                        it.copy(assetKey = ico.assetKey)
                                                    }
                                                },
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                ico.previewIcon?.let { vec ->
                                                    Icon(
                                                        vec,
                                                        contentDescription = ico.titleAr,
                                                        tint = if (isCurrent) CyanElectric else MaterialTheme.colorScheme.onSurface,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Text("لون الأيقونة", style = MaterialTheme.typography.labelLarge)
                                Box(Modifier.horizontalScroll(rememberScrollState())) {
                                    ColorSwatchRow(
                                        selectedHex = selectedElement.colorHex,
                                        onSelectHex = { hex ->
                                            onUpdateElement(selectedElement.id, true) { it.copy(colorHex = hex) }
                                        },
                                    )
                                }
                            }

                            isImage -> {
                                Text("اختيار الصورة / الخلفية", style = MaterialTheme.typography.labelLarge)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ReusableAssetCatalog.images.forEach { imgAsset ->
                                        val isCurrent = selectedElement.assetKey == imgAsset.assetKey ||
                                            (selectedElement.assetKey.isBlank() && imgAsset.assetKey == "bauhaus")
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                width = if (isCurrent) 2.5.dp else 1.dp,
                                                color = if (isCurrent) CyanElectric else MaterialTheme.colorScheme.outline,
                                            ),
                                            modifier = Modifier
                                                .size(width = 96.dp, height = 64.dp)
                                                .clickable {
                                                    onUpdateElement(selectedElement.id, true) {
                                                        it.copy(assetKey = imgAsset.assetKey)
                                                    }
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

                            isChart -> {
                                OutlinedTextField(
                                    value = selectedElement.text,
                                    onValueChange = { txt ->
                                        onUpdateElement(selectedElement.id, false) { it.copy(text = txt) }
                                    },
                                    label = { Text("عنوان الرسم البياني") },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = selectedElement.assetKey,
                                    onValueChange = { data ->
                                        onUpdateElement(selectedElement.id, false) { it.copy(assetKey = data) }
                                    },
                                    label = { Text("بيانات القيم (مثال: ر1:40,ر2:70,ر3:95)") },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Text("لون السلسلة الرئيسي", style = MaterialTheme.typography.labelLarge)
                                Box(Modifier.horizontalScroll(rememberScrollState())) {
                                    ColorSwatchRow(
                                        selectedHex = selectedElement.colorHex,
                                        onSelectHex = { hex ->
                                            onUpdateElement(selectedElement.id, true) { it.copy(colorHex = hex) }
                                        },
                                    )
                                }
                            }

                            !isShape -> {
                                OutlinedTextField(
                                    value = selectedElement.text,
                                    onValueChange = { txt ->
                                        onUpdateElement(selectedElement.id, false) { it.copy(text = txt) }
                                    },
                                    label = { Text("النص") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("element_text_input"),
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilterChip(
                                        selected = selectedElement.bold,
                                        onClick = {
                                            onUpdateElement(selectedElement.id, true) { it.copy(bold = !it.bold) }
                                        },
                                        label = { Text("عريض") },
                                        leadingIcon = { Icon(Icons.Rounded.FormatBold, contentDescription = null) },
                                    )
                                    FilterChip(
                                        selected = selectedElement.alignment == "START",
                                        onClick = {
                                            onUpdateElement(selectedElement.id, true) { it.copy(alignment = "START") }
                                        },
                                        label = { Icon(Icons.AutoMirrored.Rounded.FormatAlignRight, contentDescription = "يمين") },
                                    )
                                    FilterChip(
                                        selected = selectedElement.alignment == "CENTER",
                                        onClick = {
                                            onUpdateElement(selectedElement.id, true) { it.copy(alignment = "CENTER") }
                                        },
                                        label = { Icon(Icons.Rounded.FormatAlignCenter, contentDescription = "وسط") },
                                    )
                                    FilterChip(
                                        selected = selectedElement.alignment == "END",
                                        onClick = {
                                            onUpdateElement(selectedElement.id, true) { it.copy(alignment = "END") }
                                        },
                                        label = { Icon(Icons.AutoMirrored.Rounded.FormatAlignLeft, contentDescription = "يسار") },
                                    )
                                }

                                Text(
                                    text = "حجم الخط: ${selectedElement.fontSizeSp.roundToInt()} pt",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                Slider(
                                    value = selectedElement.fontSizeSp.toFloat(),
                                    onValueChange = { sz ->
                                        onUpdateElement(selectedElement.id, false) { it.copy(fontSizeSp = sz.toDouble()) }
                                    },
                                    valueRange = 11f..58f,
                                )

                                Text("لون النص", style = MaterialTheme.typography.labelLarge)
                                Box(Modifier.horizontalScroll(rememberScrollState())) {
                                    ColorSwatchRow(
                                        selectedHex = selectedElement.colorHex,
                                        onSelectHex = { hex ->
                                            onUpdateElement(selectedElement.id, true) { it.copy(colorHex = hex) }
                                        },
                                    )
                                }
                            }
                        }

                        if (!isImage) {
                            Text("لون التعبئة / الخلفية", style = MaterialTheme.typography.labelLarge)
                            Box(Modifier.horizontalScroll(rememberScrollState())) {
                                ColorSwatchRow(
                                    selectedHex = selectedElement.bgColorHex,
                                    includeTransparent = true,
                                    onSelectHex = { hex ->
                                        onUpdateElement(selectedElement.id, true) { it.copy(bgColorHex = hex) }
                                    },
                                )
                            }
                        }

                        Text(
                            text = "العرض: ${(selectedElement.widthFraction * 100).roundToInt()}%  •  الارتفاع: ${(selectedElement.heightFraction * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Slider(
                            value = selectedElement.widthFraction.toFloat(),
                            onValueChange = { w ->
                                onUpdateElement(selectedElement.id, false) { it.copy(widthFraction = w.toDouble()) }
                            },
                            valueRange = 0.12f..1.0f,
                        )
                        Slider(
                            value = selectedElement.heightFraction.toFloat(),
                            onValueChange = { h ->
                                onUpdateElement(selectedElement.id, false) { it.copy(heightFraction = h.toDouble()) }
                            },
                            valueRange = 0.05f..0.95f,
                        )

                        Text(
                            text = "الاستدارة: ${selectedElement.rotationDeg.roundToInt()}°  •  الشفافية: ${(selectedElement.opacity * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Slider(
                            value = selectedElement.rotationDeg.toFloat(),
                            onValueChange = { rot ->
                                onUpdateElement(selectedElement.id, false) { it.copy(rotationDeg = rot.toDouble()) }
                            },
                            valueRange = -45f..45f,
                        )
                        Slider(
                            value = selectedElement.opacity.toFloat(),
                            onValueChange = { op ->
                                onUpdateElement(selectedElement.id, false) { it.copy(opacity = op.toDouble()) }
                            },
                            valueRange = 0.1f..1.0f,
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
}
