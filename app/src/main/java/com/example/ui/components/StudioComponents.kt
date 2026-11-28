package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CanvasAspectRatio
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldAmber

fun parseComposeColor(hex: String, fallback: Color = Color(0xFF131624)): Color {
    return try {
        if (hex.isBlank()) fallback else Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

fun ProjectCategory.icon(): ImageVector = when (this) {
    ProjectCategory.HTML_WEB -> Icons.Rounded.Code
    ProjectCategory.PRESENTATION -> Icons.Rounded.Slideshow
    ProjectCategory.POSTER -> Icons.Rounded.Brush
    ProjectCategory.AD -> Icons.Rounded.Campaign
}

fun ProjectCategory.accentColor(): Color = when (this) {
    ProjectCategory.HTML_WEB -> CyanElectric
    ProjectCategory.PRESENTATION -> GoldAmber
    ProjectCategory.POSTER -> CoralVibrant
    ProjectCategory.AD -> EmeraldMint
}

val StudioSwatchColors = listOf(
    "#131624", "#0F172A", "#18181B", "#1E1B2E", "#0B1D1B", "#2D1226",
    "#FFFFFF", "#F8FAFC", "#CBD5E1", "#22D3EE", "#FF5A5F", "#FBBF24",
    "#10B981", "#A78BFA", "#38BDF8", "#FB7185", "#00000000"
)

@Composable
fun ColorSwatchRow(
    selectedHex: String,
    includeTransparent: Boolean = false,
    onSelectHex: (String) -> Unit,
) {
    val swatches = if (includeTransparent) StudioSwatchColors else StudioSwatchColors.filter { it != "#00000000" }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        swatches.forEach { hex ->
            val isTransparent = hex == "#00000000"
            val isSelected = selectedHex.equals(hex, ignoreCase = true)
            val swatchColor = if (isTransparent) Color(0xFF1E293B) else parseComposeColor(hex)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) CyanElectric else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                    )
                    .clickable { onSelectHex(hex) },
                contentAlignment = Alignment.Center,
            ) {
                if (isTransparent) {
                    Text(
                        text = "∅",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "محدد",
                        tint = if (hex.equals("#FFFFFF", true) || hex.equals("#F8FAFC", true) || hex.equals("#FBBF24", true)) Color.Black else Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectPreviewThumbnail(
    project: DesignProject,
    modifier: Modifier = Modifier,
) {
    val bg = parseComposeColor(project.backgroundColorHex)
    val accent = parseComposeColor(project.accentColorHex, CyanElectric)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(bg, bg.copy(alpha = 0.85f), accent.copy(alpha = 0.20f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp)),
    ) {
        when (project.categoryEnum) {
            ProjectCategory.HTML_WEB -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(CoralVibrant))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(GoldAmber))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(EmeraldMint))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("HTML5", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = project.title,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(10.dp)
                            .align(Alignment.CenterHorizontally)
                            .clip(RoundedCornerShape(5.dp))
                            .background(accent)
                    )
                }
            }
            ProjectCategory.PRESENTATION -> {
                val firstSlide = project.slides.firstOrNull()
                val sBg = parseComposeColor(firstSlide?.bgHex ?: project.backgroundColorHex, bg)
                val sAccent = parseComposeColor(firstSlide?.accentHex ?: project.accentColorHex, accent)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(sBg)
                ) {
                    val w = maxWidth
                    val h = maxHeight
                    firstSlide?.elements?.forEach { el ->
                        val elX = w * el.xFraction.toFloat()
                        val elY = h * el.yFraction.toFloat()
                        val elW = (w * el.widthFraction.toFloat()).coerceAtLeast(14.dp)
                        val elH = (h * el.heightFraction.toFloat()).coerceAtLeast(10.dp)
                        Box(
                            modifier = Modifier
                                .offset(x = elX, y = elY)
                                .size(width = elW, height = elH)
                                .alpha(el.opacity.toFloat().coerceIn(0.15f, 1f)),
                        ) {
                            ReusableElementView(element = el, scaleFactor = 0.34f)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(sAccent)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = firstSlide?.title ?: project.title,
                            color = sAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${project.slides.size} شرائح • PPTX",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                        )
                    }
                }
            }
            ProjectCategory.POSTER, ProjectCategory.AD -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val w = maxWidth
                    val h = maxHeight
                    project.elements.forEach { el ->
                        val elX = w * el.xFraction.toFloat()
                        val elY = h * el.yFraction.toFloat()
                        val elW = (w * el.widthFraction.toFloat()).coerceAtLeast(16.dp)
                        val elH = (h * el.heightFraction.toFloat()).coerceAtLeast(10.dp)
                        Box(
                            modifier = Modifier
                                .offset(x = elX, y = elY)
                                .size(width = elW, height = elH)
                                .alpha(el.opacity.toFloat().coerceIn(0.1f, 1f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            ReusableElementView(
                                element = el,
                                scaleFactor = 0.32f,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewProjectDialog(
    initialCategory: ProjectCategory,
    onDismiss: () -> Unit,
    onConfirm: (ProjectCategory, String, CanvasAspectRatio) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var title by remember { mutableStateOf("") }
    var selectedRatio by remember {
        mutableStateOf(
            when (initialCategory) {
                ProjectCategory.POSTER -> CanvasAspectRatio.PORTRAIT_3_4
                ProjectCategory.AD -> CanvasAspectRatio.SQUARE_1_1
                else -> CanvasAspectRatio.WIDESCREEN_16_9
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "إنشاء تصميم جديد",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم المشروع") },
                    placeholder = { Text("مثال: إعلان افتتاح المتجر") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_project_title_input"),
                )

                Text(
                    text = "نوع التصميم",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ProjectCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = cat
                                selectedRatio = when (cat) {
                                    ProjectCategory.POSTER -> CanvasAspectRatio.PORTRAIT_3_4
                                    ProjectCategory.AD -> CanvasAspectRatio.SQUARE_1_1
                                    else -> CanvasAspectRatio.WIDESCREEN_16_9
                                }
                            },
                            label = { Text(cat.titleAr) },
                            leadingIcon = {
                                Icon(cat.icon(), contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                        )
                    }
                }

                if (selectedCategory == ProjectCategory.POSTER || selectedCategory == ProjectCategory.AD) {
                    Text(
                        text = "مقاس اللوحة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CanvasAspectRatio.entries.forEach { ratio ->
                            FilterChip(
                                selected = selectedRatio == ratio,
                                onClick = { selectedRatio = ratio },
                                label = { Text(ratio.labelAr) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedCategory, title, selectedRatio) },
                colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = Color(0xFF031922)),
                modifier = Modifier.testTag("confirm_create_project_button"),
            ) {
                Text("إنشاء وفتح المحرر", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )
}
