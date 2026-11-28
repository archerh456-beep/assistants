package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun LiveIndicatorBadge(
    label: String = "معاينة فورية",
    isDraggingOver: Boolean = false,
    dragXPercent: Int? = null,
    dragYPercent: Int? = null,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val badgeColor = if (isDraggingOver) CyanElectric else EmeraldMint
    val text = if (isDraggingOver && dragXPercent != null && dragYPercent != null) {
        "إفلات مباشر ($dragXPercent%, $dragYPercent%)"
    } else {
        "$label • مباشر"
    }

    Surface(
        shape = RoundedCornerShape(99.dp),
        color = badgeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(badgeColor),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                color = badgeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
fun SmartAlignmentGuidesOverlay(
    xFraction: Float,
    yFraction: Float,
    modifier: Modifier = Modifier,
) {
    val nearCenterX = abs(xFraction - 0.5f) < 0.04f
    val nearCenterY = abs(yFraction - 0.5f) < 0.04f
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val px = (xFraction.coerceIn(0f, 1f) * size.width)
            val py = (yFraction.coerceIn(0f, 1f) * size.height)

            drawLine(
                color = if (nearCenterX) CyanElectric else CyanElectric.copy(alpha = 0.35f),
                start = Offset(if (nearCenterX) size.width / 2f else px, 0f),
                end = Offset(if (nearCenterX) size.width / 2f else px, size.height),
                strokeWidth = if (nearCenterX) 2.5f else 1.5f,
                pathEffect = if (nearCenterX) null else dash,
            )

            drawLine(
                color = if (nearCenterY) CyanElectric else CyanElectric.copy(alpha = 0.35f),
                start = Offset(0f, if (nearCenterY) size.height / 2f else py),
                end = Offset(size.width, if (nearCenterY) size.height / 2f else py),
                strokeWidth = if (nearCenterY) 2.5f else 1.5f,
                pathEffect = if (nearCenterY) null else dash,
            )
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xCC0D101D),
            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.6f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
        ) {
            val xp = (xFraction * 100f).roundToInt().coerceIn(0, 100)
            val yp = (yFraction * 100f).roundToInt().coerceIn(0, 100)
            Text(
                text = "X: $xp%  •  Y: $yp%" + if (nearCenterX || nearCenterY) "  ✓ محاذاة" else "",
                color = CyanElectric,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}
