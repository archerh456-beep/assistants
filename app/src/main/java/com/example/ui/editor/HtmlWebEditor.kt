package com.example.ui.editor

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.net.Uri
import kotlin.text.Regex
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DesktopMac
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DesignProject
import com.example.data.templates.DesignTemplates
import com.example.data.templates.ReusableAsset
import com.example.data.templates.ReusableAssetCatalog
import com.example.ui.components.AssetLibraryTray
import com.example.ui.components.ColorSwatchRow
import com.example.ui.components.FloatingDragOverlay
import com.example.ui.components.LiveIndicatorBadge
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.JetBrainsMonoFontFamily
import org.json.JSONObject
import kotlin.math.roundToInt

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlWebEditor(
    project: DesignProject,
    onUpdateHtml: (String) -> Unit,
    onInsertAssetIntoHtml: (ReusableAsset, Double) -> Unit,
    onRegenerateQuickHtml: (
        brand: String,
        headline: String,
        subheadline: String,
        ctaText: String,
        bgHex: String,
        accentHex: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0: Live Preview, 1: Split Live+Code, 2: Visual Builder
    var mobileViewport by remember { mutableStateOf(false) }
    var showAssetLibrary by remember { mutableStateOf(true) }
    var showFullscreenPreview by remember { mutableStateOf(false) }

    var quickBrand by remember(project.id) { mutableStateOf(project.title) }
    var quickHeadline by remember(project.id) { mutableStateOf("ابنِ موقعك الاحترافي في دقائق") }
    var quickSub by remember(project.id) {
        mutableStateOf("صفحة ويب سريعة ومتجاوبة مع جميع الشاشات وجاهزة للتصدير كملف HTML.")
    }
    var quickCta by remember(project.id) { mutableStateOf("ابدأ الآن") }
    var quickBg by remember(project.backgroundColorHex) { mutableStateOf(project.backgroundColorHex) }
    var quickAccent by remember(project.accentColorHex) { mutableStateOf(project.accentColorHex) }

    var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var webPreviewBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var codeEditorBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var draggingAsset by remember { mutableStateOf<ReusableAsset?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

    val isHoveringWebPreview = draggingAsset != null && webPreviewBoundsInRoot.contains(dragPointerInRoot)
    val isHoveringCodeEditor = draggingAsset != null && modeIndex == 1 && codeEditorBoundsInRoot.contains(dragPointerInRoot)
    val isHoveringAnyDropZone = isHoveringWebPreview || isHoveringCodeEditor

    val hoverYFraction = remember(dragPointerInRoot, webPreviewBoundsInRoot, isHoveringWebPreview) {
        if (isHoveringWebPreview && webPreviewBoundsInRoot.height > 1f) {
            ((dragPointerInRoot.y - webPreviewBoundsInRoot.top) / webPreviewBoundsInRoot.height).coerceIn(0.02f, 0.98f)
        } else {
            0.85f
        }
    }
    val hoverXFraction = remember(dragPointerInRoot, webPreviewBoundsInRoot, isHoveringWebPreview) {
        if (isHoveringWebPreview && webPreviewBoundsInRoot.width > 1f) {
            ((dragPointerInRoot.x - webPreviewBoundsInRoot.left) / webPreviewBoundsInRoot.width).coerceIn(0.02f, 0.98f)
        } else {
            0.50f
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerOriginInRoot = coords.positionInRoot()
            },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Mode Switcher
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                SegmentedButton(
                    selected = modeIndex == 0,
                    onClick = { modeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    icon = { Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("معاينة فورية") },
                    modifier = Modifier.testTag("html_mode_preview"),
                )
                SegmentedButton(
                    selected = modeIndex == 1,
                    onClick = { modeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    icon = { Icon(Icons.Rounded.VerticalSplit, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("معاينة + كود") },
                    modifier = Modifier.testTag("html_mode_code"),
                )
                SegmentedButton(
                    selected = modeIndex == 2,
                    onClick = { modeIndex = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("بناء سريع") },
                    modifier = Modifier.testTag("html_mode_builder"),
                )
            }

            when (modeIndex) {
                0 -> {
                    HtmlPreviewToolbar(
                        mobileViewport = mobileViewport,
                        showAssetLibrary = showAssetLibrary,
                        isHoveringDropZone = isHoveringWebPreview,
                        hoverXFraction = hoverXFraction,
                        hoverYFraction = hoverYFraction,
                        onToggleViewport = { mobileViewport = it },
                        onToggleAssetLibrary = { showAssetLibrary = !showAssetLibrary },
                        onOpenFullscreen = { showFullscreenPreview = true },
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        LiveHtmlWebViewSurface(
                            htmlContent = project.htmlContent,
                            mobileViewport = mobileViewport,
                            draggingAsset = draggingAsset,
                            isHoveringDropZone = isHoveringWebPreview,
                            hoverYFraction = hoverYFraction,
                            onBoundsChanged = { webPreviewBoundsInRoot = it },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    AnimatedVisibility(visible = showAssetLibrary) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 10.dp)) {
                                AssetLibraryTray(
                                    onTapAsset = { asset -> onInsertAssetIntoHtml(asset, 0.85) },
                                    onDragStart = { asset, rootPos ->
                                        draggingAsset = asset
                                        dragPointerInRoot = rootPos
                                    },
                                    onDragMove = { rootPos ->
                                        dragPointerInRoot = rootPos
                                    },
                                    onDragEnd = {
                                        val dropped = draggingAsset
                                        if (dropped != null && webPreviewBoundsInRoot.contains(dragPointerInRoot)) {
                                            val yFrac = ((dragPointerInRoot.y - webPreviewBoundsInRoot.top) /
                                                webPreviewBoundsInRoot.height.coerceAtLeast(1f)).toDouble().coerceIn(0.05, 0.95)
                                            onInsertAssetIntoHtml(dropped, yFrac)
                                        }
                                        draggingAsset = null
                                    },
                                    onDragCancel = { draggingAsset = null },
                                )
                            }
                        }
                    }
                }

                1 -> {
                    // Split Live Preview + Real-Time Code Editor + Drag-and-Drop
                    HtmlPreviewToolbar(
                        mobileViewport = mobileViewport,
                        showAssetLibrary = showAssetLibrary,
                        isHoveringDropZone = isHoveringAnyDropZone,
                        hoverXFraction = hoverXFraction,
                        hoverYFraction = hoverYFraction,
                        onToggleViewport = { mobileViewport = it },
                        onToggleAssetLibrary = { showAssetLibrary = !showAssetLibrary },
                        onOpenFullscreen = { showFullscreenPreview = true },
                    )

                    val snippets = remember {
                        listOf(
                            "قسم جديد" to "\n<section class=\"hero\"><h2>قسم جديد</h2><p>أضف المحتوى هنا</p></section>",
                            "بطاقة" to "\n<div class=\"card\"><h3>عنوان البطاقة</h3><p>وصف الميزة</p></div>",
                            "زر" to "\n<a class=\"cta\" href=\"#\">اضغط هنا</a>",
                            "رسم بياني" to "\n<div class=\"card\"><h3>نمو الأرباح</h3><div style=\"display:flex;gap:8px;align-items:flex-end;height:80px;margin-top:8px;\"><div style=\"flex:1;height:45%;background:#22d3ee;border-radius:6px;\"></div><div style=\"flex:1;height:75%;background:#ff5a5f;border-radius:6px;\"></div><div style=\"flex:1;height:95%;background:#10b981;border-radius:6px;\"></div></div></div>",
                        )
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        val isWide = maxWidth >= 700.dp

                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.TopCenter,
                                ) {
                                    LiveHtmlWebViewSurface(
                                        htmlContent = project.htmlContent,
                                        mobileViewport = mobileViewport,
                                        draggingAsset = draggingAsset,
                                        isHoveringDropZone = isHoveringWebPreview || isHoveringCodeEditor,
                                        hoverYFraction = hoverYFraction,
                                        onBoundsChanged = { webPreviewBoundsInRoot = it },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    HtmlQuickSnippetsRow(
                                        snippets = snippets,
                                        htmlContent = project.htmlContent,
                                        onUpdateHtml = onUpdateHtml,
                                    )
                                    HtmlCodeTextField(
                                        htmlContent = project.htmlContent,
                                        isHoveringDropZone = isHoveringCodeEditor,
                                        onUpdateHtml = onUpdateHtml,
                                        onBoundsChanged = { codeEditorBoundsInRoot = it },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(0.46f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.TopCenter,
                                ) {
                                    LiveHtmlWebViewSurface(
                                        htmlContent = project.htmlContent,
                                        mobileViewport = mobileViewport,
                                        draggingAsset = draggingAsset,
                                        isHoveringDropZone = isHoveringWebPreview || isHoveringCodeEditor,
                                        hoverYFraction = hoverYFraction,
                                        onBoundsChanged = { webPreviewBoundsInRoot = it },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                HtmlQuickSnippetsRow(
                                    snippets = snippets,
                                    htmlContent = project.htmlContent,
                                    onUpdateHtml = onUpdateHtml,
                                )

                                HtmlCodeTextField(
                                    htmlContent = project.htmlContent,
                                    isHoveringDropZone = isHoveringCodeEditor,
                                    onUpdateHtml = onUpdateHtml,
                                    onBoundsChanged = { codeEditorBoundsInRoot = it },
                                    modifier = Modifier
                                        .weight(0.54f)
                                        .fillMaxWidth(),
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showAssetLibrary) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp)) {
                                AssetLibraryTray(
                                    onTapAsset = { asset -> onInsertAssetIntoHtml(asset, 0.85) },
                                    onDragStart = { asset, rootPos ->
                                        draggingAsset = asset
                                        dragPointerInRoot = rootPos
                                    },
                                    onDragMove = { rootPos ->
                                        dragPointerInRoot = rootPos
                                    },
                                    onDragEnd = {
                                        val dropped = draggingAsset
                                        if (dropped != null) {
                                            when {
                                                webPreviewBoundsInRoot.contains(dragPointerInRoot) -> {
                                                    val yFrac = ((dragPointerInRoot.y - webPreviewBoundsInRoot.top) /
                                                        webPreviewBoundsInRoot.height.coerceAtLeast(1f)).toDouble().coerceIn(0.05, 0.95)
                                                    onInsertAssetIntoHtml(dropped, yFrac)
                                                }
                                                codeEditorBoundsInRoot.contains(dragPointerInRoot) -> {
                                                    onInsertAssetIntoHtml(dropped, 0.85)
                                                }
                                            }
                                        }
                                        draggingAsset = null
                                    },
                                    onDragCancel = { draggingAsset = null },
                                )
                            }
                        }
                    }
                }

                2 -> {
                    val liveQuickHtml = remember(quickBrand, quickHeadline, quickSub, quickCta, quickBg, quickAccent) {
                        DesignTemplates.buildSaaSHtmlTemplate(
                            brand = quickBrand.ifBlank { "استوديو الويب" },
                            headline = quickHeadline,
                            subheadline = quickSub,
                            ctaText = quickCta,
                            bgHex = quickBg,
                            accentHex = quickAccent,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            LiveIndicatorBadge(label = "معاينة البناء السريع")
                            Text(
                                text = "يتحدث تلقائياً أثناء الكتابة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            LiveHtmlWebViewSurface(
                                htmlContent = liveQuickHtml,
                                mobileViewport = false,
                                draggingAsset = null,
                                isHoveringDropZone = false,
                                hoverYFraction = 0.5f,
                                onBoundsChanged = {},
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "توليد وتخصيص الصفحة تلقائياً",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CyanElectric,
                                    )
                                    OutlinedTextField(
                                        value = quickBrand,
                                        onValueChange = { quickBrand = it },
                                        label = { Text("اسم الموقع / العلامة التجارية") },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    OutlinedTextField(
                                        value = quickHeadline,
                                        onValueChange = { quickHeadline = it },
                                        label = { Text("العنوان الترحيبي الرئيسي") },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    OutlinedTextField(
                                        value = quickSub,
                                        onValueChange = { quickSub = it },
                                        label = { Text("الوصف المختصر") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    OutlinedTextField(
                                        value = quickCta,
                                        onValueChange = { quickCta = it },
                                        label = { Text("نص زر الإجراء (CTA)") },
                                        modifier = Modifier.fillMaxWidth(),
                                    )

                                    Text("لون خلفية الموقع", style = MaterialTheme.typography.labelLarge)
                                    Box(Modifier.horizontalScroll(rememberScrollState())) {
                                        ColorSwatchRow(selectedHex = quickBg, onSelectHex = { quickBg = it })
                                    }

                                    Text("لون التمييز والأزرار", style = MaterialTheme.typography.labelLarge)
                                    Box(Modifier.horizontalScroll(rememberScrollState())) {
                                        ColorSwatchRow(selectedHex = quickAccent, onSelectHex = { quickAccent = it })
                                    }

                                    Button(
                                        onClick = {
                                            onRegenerateQuickHtml(
                                                quickBrand,
                                                quickHeadline,
                                                quickSub,
                                                quickCta,
                                                quickBg,
                                                quickAccent,
                                            )
                                            modeIndex = 0
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyanElectric,
                                            contentColor = Color(0xFF031922),
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("apply_quick_html_button"),
                                    ) {
                                        Text("اعتماد التصميم في الصفحة", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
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

    if (showFullscreenPreview) {
        Dialog(
            onDismissRequest = { showFullscreenPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        LiveIndicatorBadge(label = "عرض كامل للموقع")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = mobileViewport,
                                onClick = { mobileViewport = !mobileViewport },
                                label = { Text(if (mobileViewport) "عرض الجوال" else "سطح المكتب") },
                                leadingIcon = {
                                    Icon(
                                        if (mobileViewport) Icons.Rounded.PhoneAndroid else Icons.Rounded.DesktopMac,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(onClick = { showFullscreenPreview = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "إغلاق المعاينة الكاملة")
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        LiveHtmlWebViewSurface(
                            htmlContent = project.htmlContent,
                            mobileViewport = mobileViewport,
                            draggingAsset = null,
                            isHoveringDropZone = false,
                            hoverYFraction = 0.5f,
                            onBoundsChanged = {},
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HtmlPreviewToolbar(
    mobileViewport: Boolean,
    showAssetLibrary: Boolean,
    isHoveringDropZone: Boolean,
    hoverXFraction: Float,
    hoverYFraction: Float,
    onToggleViewport: (Boolean) -> Unit,
    onToggleAssetLibrary: () -> Unit,
    onOpenFullscreen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LiveIndicatorBadge(
            label = "معاينة HTML",
            isDraggingOver = isHoveringDropZone,
            dragXPercent = (hoverXFraction * 100f).roundToInt(),
            dragYPercent = (hoverYFraction * 100f).roundToInt(),
        )
        FilterChip(
            selected = !mobileViewport,
            onClick = { onToggleViewport(false) },
            label = { Text("شاشة كاملة") },
            leadingIcon = { Icon(Icons.Rounded.DesktopMac, contentDescription = null, modifier = Modifier.size(16.dp)) },
        )
        FilterChip(
            selected = mobileViewport,
            onClick = { onToggleViewport(true) },
            label = { Text("الجوال") },
            leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
        )
        FilterChip(
            selected = showAssetLibrary,
            onClick = onToggleAssetLibrary,
            label = { Text("المكتبة") },
            leadingIcon = { Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("html_toggle_asset_tray"),
        )
        IconButton(
            onClick = onOpenFullscreen,
            modifier = Modifier.testTag("html_fullscreen_preview_button"),
        ) {
            Icon(
                Icons.Rounded.Fullscreen,
                contentDescription = "تكبير المعاينة",
                tint = CyanElectric,
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LiveHtmlWebViewSurface(
    htmlContent: String,
    mobileViewport: Boolean,
    draggingAsset: ReusableAsset?,
    isHoveringDropZone: Boolean,
    hoverYFraction: Float,
    onBoundsChanged: (Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastLoadedHtml by remember { mutableStateOf("") }

    val zoneBucket = when {
        hoverYFraction < 0.33f -> "top"
        hoverYFraction < 0.68f -> "mid"
        else -> "bot"
    }
    val zoneLabelAr = when (zoneBucket) {
        "top" -> "أعلى الصفحة"
        "mid" -> "وسط الصفحة"
        else -> "أسفل الصفحة"
    }

    LaunchedEffect(draggingAsset?.id, isHoveringDropZone, zoneBucket) {
        val wv = webViewRef ?: return@LaunchedEffect
        val asset = draggingAsset
        if (asset != null && isHoveringDropZone) {
            val snippet = ReusableAssetCatalog.toHtmlSnippet(asset)
            val ghostMarkup = """
                <div id="__live_drop_ghost__" style="max-width:960px;margin:14px auto;padding:12px;border-radius:16px;border:2.5px dashed #22d3ee;background:rgba(34,211,238,0.12);box-shadow:0 0 24px rgba(34,211,238,0.25);transition:all .15s ease;">
                  <div style="font-size:12px;font-weight:800;color:#22d3ee;margin-bottom:8px;text-align:center;">معاينة فورية للإدراج • $zoneLabelAr</div>
                  $snippet
                </div>
            """.trimIndent()
            val quoted = JSONObject.quote(ghostMarkup)
            val js = """
                (function() {
                  var old = document.getElementById('__live_drop_ghost__');
                  if (old) old.remove();
                  var wrap = document.createElement('div');
                  wrap.innerHTML = $quoted;
                  var ghost = wrap.firstElementChild;
                  if (!ghost || !document.body) return;
                  var zone = '$zoneBucket';
                  if (zone === 'top') {
                    document.body.insertBefore(ghost, document.body.firstChild);
                  } else if (zone === 'mid') {
                    var secs = document.querySelectorAll('section, header, .hero, .card');
                    if (secs.length > 0) {
                      var mid = secs[Math.floor(secs.length / 2)];
                      mid.parentNode.insertBefore(ghost, mid.nextSibling);
                    } else {
                      document.body.appendChild(ghost);
                    }
                  } else {
                    var foot = document.querySelector('footer');
                    if (foot && foot.parentNode) {
                      foot.parentNode.insertBefore(ghost, foot);
                    } else {
                      document.body.appendChild(ghost);
                    }
                  }
                  ghost.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
                })();
            """.trimIndent()
            wv.evaluateJavascript(js, null)
        } else {
            wv.evaluateJavascript("document.getElementById('__live_drop_ghost__')?.remove();", null)
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isHoveringDropZone) 2.5.dp else 1.dp,
            color = if (isHoveringDropZone) CyanElectric else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .then(if (mobileViewport) Modifier.widthIn(max = 360.dp) else Modifier.fillMaxWidth())
            .onGloballyPositioned { coords ->
                onBoundsChanged(coords.boundsInRoot())
            }
            .clip(RoundedCornerShape(18.dp)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowFileAccessFromFileURLs = false
                        settings.allowUniversalAccessFromFileURLs = false
                        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val url = request?.url?.toString() ?: ""
                                val uri = Uri.parse(url)
                                val scheme = uri.scheme
                                // السماح فقط بـ http/https على نطاقات موثوقة أو الروابط الداخلية (#, mailto, tel)
                                when (scheme) {
                                    "http", "https" -> {
                                        val host = uri.host ?: ""
                                        // نطاقات موثوقة فقط
                                        val trustedHosts = listOf("localhost", "127.0.0.1")
                                        if (host in trustedHosts || host.endsWith(".googleapis.com") || host.endsWith(".gstatic.com")) {
                                            return false
                                        }
                                        // حظر الروابط الخارجية الأخرى
                                        return true
                                    }
                                    "mailto", "tel", "sms" -> {
                                        // السماح بفتح النوايا الخارجية للأغراض التواصل
                                        return false
                                    }
                                    else -> return true
                                }
                            }
                        }
                        webViewRef = this
                    }
                },
                update = { webView ->
                    webViewRef = webView
                    if (htmlContent != lastLoadedHtml) {
                        lastLoadedHtml = htmlContent
                        val safeHtml = sanitizeHtml(htmlContent)
                        webView.loadDataWithBaseURL(
                            null,
                            safeHtml,
                            "text/html",
                            "UTF-8",
                            null,
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("html_webview_preview"),
            )

            if (isHoveringDropZone && draggingAsset != null) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = CyanElectric,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "سيتم الإدراج في: $zoneLabelAr",
                        color = Color(0xFF031922),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HtmlQuickSnippetsRow(
    snippets: List<Pair<String, String>>,
    htmlContent: String,
    onUpdateHtml: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        snippets.forEach { (label, snippet) ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.clickable {
                    val updated = if (htmlContent.contains("</body>", ignoreCase = true)) {
                        val idx = htmlContent.lastIndexOf("</body>", ignoreCase = true)
                        htmlContent.substring(0, idx) + "$snippet\n" + htmlContent.substring(idx)
                    } else {
                        htmlContent + snippet
                    }
                    onUpdateHtml(updated)
                },
            ) {
                Text(
                    text = "+ $label",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanElectric,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun HtmlCodeTextField(
    htmlContent: String,
    isHoveringDropZone: Boolean,
    onUpdateHtml: (String) -> Unit,
    onBoundsChanged: (Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isHoveringDropZone) 2.dp else 0.dp,
            color = if (isHoveringDropZone) CyanElectric else Color.Transparent,
        ),
        color = Color.Transparent,
        modifier = modifier.onGloballyPositioned { coords ->
            onBoundsChanged(coords.boundsInRoot())
        },
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = htmlContent,
                onValueChange = onUpdateHtml,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("html_code_editor"),
            )
        }
    }
}

/**
 * يزيل الأكواد الخطيرة من HTML قبل عرضه في WebView:
 * - يزيل وسوم <script> ومحتواها
 * - يزيل وسوم <iframe>, <object>, <embed>, <applet>, <form>, <input>, <button>, <link>, <meta>, <base>
 * - يزيل سمات event handler على* مثل onclick, onerror, onload, onmouseover...
 * - يزيل روابط javascript:, data:, vbscript: في سمة href/src
 */
fun sanitizeHtml(html: String): String {
    var cleaned = html

    // إزالة وسوم <script>...تاغ</script> بالكامل
    cleaned = cleaned.replace(Regex("(?i)<script[^>]*>.*?</script>", RegexOption.DOT_PERIODS_TO_MATCH_NEW_LINE), "")

    // إزالة وسوم خطيرة بالكامل
    cleaned = cleaned.replace(Regex("(?i)</?(iframe|object|embed|applet|form|input|button|link|meta|base)[^>]*>", RegexOption.DOT_PERIODS_TO_MATCH_NEW_LINE), "")

    // إزالة سمات event handler على* مثل onclick, onerror, onload, onmouseover...
    cleaned = cleaned.replace(Regex("(?i)\\s+on[a-z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)"), "")

    // إزالة روابط javascript:, data:, vbscript: في سمة href/src
    cleaned = cleaned.replace(Regex("(?i)\\s+(href|src)\\s*=\\s*\"(javascript|data|vbscript):[^\"]*\""), "")
    cleaned = cleaned.replace(Regex("(?i)\\s+(href|src)\\s*=\\s*'(javascript|data|vbscript):[^']*'"), "")
    cleaned = cleaned.replace(Regex("(?i)\\s+(href|src)\\s*=\\s*(javascript|data|vbscript):[^\\s>]+"), "")

    return cleaned
}
