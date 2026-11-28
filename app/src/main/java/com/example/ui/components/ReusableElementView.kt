package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CanvasElementData
import com.example.data.model.ElementType
import com.example.data.templates.ReusableAssetCatalog
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.VioletSoft
import kotlin.math.cos
import kotlin.math.sin

private val ChartSeriesPalette = listOf(
    CyanElectric,
    CoralVibrant,
    GoldAmber,
    EmeraldMint,
    VioletSoft,
)

@Composable
fun ReusableElementView(
    element: CanvasElementData,
    scaleFactor: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val type = ElementType.fromString(element.type)
    val fgColor = parseComposeColor(element.colorHex, Color.White)
    val bgColor = parseComposeColor(element.bgColorHex, Color.Transparent)

    when (type) {
        ElementType.IMAGE_ART -> {
            val resId = ReusableAssetCatalog.drawableResForKey(element.assetKey)
            Image(
                painter = painterResource(resId),
                contentDescription = element.text.ifBlank { "صورة تصميم" },
                contentScale = ContentScale.Crop,
                modifier = modifier.fillMaxSize(),
            )
        }

        ElementType.ICON -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ReusableAssetCatalog.iconVectorForKey(element.assetKey),
                    contentDescription = element.text.ifBlank { "أيقونة" },
                    tint = fgColor,
                    modifier = Modifier.fillMaxSize(0.76f),
                )
            }
        }

        ElementType.SHAPE_CIRCLE -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(if (bgColor == Color.Transparent) CyanElectric else bgColor),
            )
        }

        ElementType.SHAPE_PILL -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(50))
                    .background(if (bgColor == Color.Transparent) CoralVibrant else bgColor),
            )
        }

        ElementType.SHAPE_RECT -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(element.cornerRadiusDp.dp))
                    .background(if (bgColor == Color.Transparent) Color(0xFF1E293B) else bgColor),
            )
        }

        ElementType.SHAPE_TRIANGLE -> {
            val fill = if (bgColor == Color.Transparent) GoldAmber else bgColor
            Canvas(modifier = modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path, color = fill)
            }
        }

        ElementType.SHAPE_DIAMOND -> {
            val fill = if (bgColor == Color.Transparent) VioletSoft else bgColor
            Canvas(modifier = modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(0f, size.height / 2f)
                    close()
                }
                drawPath(path, color = fill)
            }
        }

        ElementType.SHAPE_STAR -> {
            val fill = if (bgColor == Color.Transparent) GoldAmber else bgColor
            Canvas(modifier = modifier.fillMaxSize()) {
                val path = createStarPath(size.width, size.height)
                drawPath(path, color = fill)
            }
        }

        ElementType.CHART_BAR -> {
            val points = ReusableAssetCatalog.parseChartData(element.assetKey)
            val maxVal = points.maxOf { it.value }.coerceAtLeast(1f)
            val cardBg = if (bgColor == Color.Transparent) Color(0xCC14182B) else bgColor
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(element.cornerRadiusDp.dp))
                    .background(cardBg)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                if (element.text.isNotBlank()) {
                    Text(
                        text = element.text,
                        color = Color.White,
                        fontSize = (11f * scaleFactor).coerceAtLeast(8f).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    points.forEachIndexed { index, pt ->
                        val ratio = (pt.value / maxVal).coerceIn(0.08f, 1f)
                        val barColor = if (index == points.lastIndex) fgColor else ChartSeriesPalette[index % ChartSeriesPalette.size]
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .fillMaxHeight(ratio * 0.78f)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(barColor),
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = pt.label,
                                color = Color(0xFFCBD5E1),
                                fontSize = (9f * scaleFactor).coerceAtLeast(7f).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        ElementType.CHART_PIE -> {
            val points = ReusableAssetCatalog.parseChartData(element.assetKey)
            val total = points.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
            val cardBg = if (bgColor == Color.Transparent) Color(0xCC14182B) else bgColor
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(element.cornerRadiusDp.dp))
                    .background(cardBg)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                if (element.text.isNotBlank()) {
                    Text(
                        text = element.text,
                        color = Color.White,
                        fontSize = (11f * scaleFactor).coerceAtLeast(8f).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(0.85f),
                    ) {
                        val diameter = minOf(size.width, size.height)
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        var startAngle = -90f
                        points.forEachIndexed { idx, pt ->
                            val sweep = (pt.value / total) * 360f
                            drawArc(
                                color = ChartSeriesPalette[idx % ChartSeriesPalette.size],
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                            )
                            startAngle += sweep
                        }
                        drawCircle(
                            color = cardBg,
                            radius = diameter * 0.24f,
                            center = Offset(size.width / 2f, size.height / 2f),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        points.take(4).forEachIndexed { idx, pt ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(ChartSeriesPalette[idx % ChartSeriesPalette.size]),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${pt.label} ${pt.value.toInt()}",
                                    color = Color(0xFFE2E8F0),
                                    fontSize = (9f * scaleFactor).coerceAtLeast(7f).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        ElementType.CHART_LINE -> {
            val points = ReusableAssetCatalog.parseChartData(element.assetKey)
            val maxVal = points.maxOf { it.value }.coerceAtLeast(1f)
            val cardBg = if (bgColor == Color.Transparent) Color(0xCC14182B) else bgColor
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(element.cornerRadiusDp.dp))
                    .background(cardBg)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                if (element.text.isNotBlank()) {
                    Text(
                        text = element.text,
                        color = Color.White,
                        fontSize = (11f * scaleFactor).coerceAtLeast(8f).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    if (points.size >= 2) {
                        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                        val coords = points.mapIndexed { i, pt ->
                            val x = i * stepX
                            val y = size.height - (pt.value / maxVal) * (size.height * 0.85f)
                            Offset(x, y.coerceIn(4f, size.height - 4f))
                        }
                        val linePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            coords.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = linePath,
                            color = fgColor,
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round),
                        )
                        coords.forEach { pt ->
                            drawCircle(color = fgColor, radius = 5f, center = pt)
                            drawCircle(color = Color.White, radius = 2.2f, center = pt)
                        }
                    }
                }
            }
        }

        else -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(element.cornerRadiusDp.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center,
            ) {
                if (element.text.isNotBlank()) {
                    val align = when (element.alignment) {
                        "START" -> TextAlign.Start
                        "END" -> TextAlign.End
                        else -> TextAlign.Center
                    }
                    Text(
                        text = element.text,
                        color = fgColor,
                        fontSize = (element.fontSizeSp * scaleFactor).sp,
                        lineHeight = (element.fontSizeSp * scaleFactor * 1.26).sp,
                        fontWeight = if (element.bold) FontWeight.Bold else FontWeight.Normal,
                        textAlign = align,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

private fun createStarPath(width: Float, height: Float): Path {
    val cx = width / 2f
    val cy = height / 2f
    val outerR = minOf(width, height) / 2f
    val innerR = outerR * 0.42f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angleRad = Math.toRadians((i * 36.0) - 90.0)
        val x = (cx + r * cos(angleRad)).toFloat()
        val y = (cy + r * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
