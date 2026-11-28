package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ElementType
import com.example.data.templates.AssetCategory
import com.example.data.templates.ReusableAsset
import com.example.data.templates.ReusableAssetCatalog
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldAmber
import kotlin.math.roundToInt

@Composable
fun AssetLibraryTray(
    onTapAsset: (ReusableAsset) -> Unit,
    onDragStart: (ReusableAsset, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf(AssetCategory.ICONS) }
    val assets = remember(selectedCategory) { ReusableAssetCatalog.assetsFor(selectedCategory) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = null,
                    tint = CyanElectric,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "مكتبة العناصر القابلة للسحب والإفلات",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = "اضغط أو اسحب مطولاً",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Category Tabs: Icons, Images, Shapes, Charts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AssetCategory.entries.forEach { cat ->
                val icon = when (cat) {
                    AssetCategory.ICONS -> Icons.Rounded.Star
                    AssetCategory.IMAGES -> Icons.Rounded.Image
                    AssetCategory.SHAPES -> Icons.Rounded.Category
                    AssetCategory.CHARTS -> Icons.Rounded.BarChart
                }
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.titleAr) },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("asset_tab_${cat.name}"),
                )
            }
        }

        // Draggable & Tappable Asset Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            assets.forEach { asset ->
                DraggableAssetTile(
                    asset = asset,
                    onTap = { onTapAsset(asset) },
                    onDragStart = { rootPos -> onDragStart(asset, rootPos) },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel,
                )
            }
        }
    }
}

@Composable
private fun DraggableAssetTile(
    asset: ReusableAsset,
    onTap: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    var tileRootOrigin by remember { mutableStateOf(Offset.Zero) }
    val accent = parseComposeColor(asset.defaultColorHex, CyanElectric)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .size(width = 96.dp, height = 88.dp)
            .onGloballyPositioned { coords ->
                tileRootOrigin = coords.positionInRoot()
            }
            .pointerInput(asset.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { localOffset ->
                        onDragStart(tileRootOrigin + localOffset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        onDragMove(tileRootOrigin + change.position)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragCancel() },
                )
            }
            .clickable { onTap() }
            .testTag("asset_item_${asset.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF101526)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    asset.previewDrawableRes != null -> {
                        Image(
                            painter = painterResource(asset.previewDrawableRes),
                            contentDescription = asset.titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    asset.previewIcon != null -> {
                        Icon(
                            imageVector = asset.previewIcon,
                            contentDescription = asset.titleAr,
                            tint = accent,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    asset.elementType == ElementType.CHART_BAR -> {
                        Icon(Icons.Rounded.BarChart, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(26.dp))
                    }
                    asset.elementType == ElementType.CHART_PIE -> {
                        Icon(Icons.Rounded.DonutLarge, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(26.dp))
                    }
                    asset.elementType == ElementType.CHART_LINE -> {
                        Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(26.dp))
                    }
                    else -> {
                        val previewEl = remember(asset.id) {
                            ReusableAssetCatalog.toCanvasElement(asset)
                        }
                        ReusableElementView(
                            element = previewEl,
                            scaleFactor = 0.45f,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }

            Text(
                text = asset.titleAr,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FloatingDragOverlay(
    asset: ReusableAsset?,
    pointerInRoot: Offset,
    containerOriginInRoot: Offset,
) {
    if (asset == null) return
    val localX = (pointerInRoot.x - containerOriginInRoot.x - 110f).roundToInt()
    val localY = (pointerInRoot.y - containerOriginInRoot.y - 90f).roundToInt()
    val accent = parseComposeColor(asset.defaultColorHex, CyanElectric)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(2.dp, CyanElectric),
        shadowElevation = 12.dp,
        modifier = Modifier
            .offset { IntOffset(localX, localY) }
            .padding(4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (asset.previewIcon != null) {
                Icon(asset.previewIcon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = asset.titleAr,
                style = MaterialTheme.typography.labelLarge,
                color = CyanElectric,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
