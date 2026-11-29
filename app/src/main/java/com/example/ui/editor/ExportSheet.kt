package com.example.ui.editor

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.export.DesignExportEngine
import com.example.export.ExportFormat
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    project: DesignProject,
    onDismiss: () -> Unit,
    onExportMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var pendingFormat by remember { mutableStateOf<ExportFormat?>(null) }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val format = pendingFormat
        if (uri != null && format != null) {
            try {
                val bytes = DesignExportEngine.generateExportBytes(context, project, format)
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(bytes)
                }
                onExportMessage("تم حفظ الملف بصيغة ${format.extension.uppercase()} بنجاح!")
                onDismiss()
            } catch (e: Exception) {
                onExportMessage("تعذر حفظ الملف: ${e.localizedMessage}")
            }
        }
    }

    val formats = remember(project.category) {
        when (project.categoryEnum) {
            ProjectCategory.HTML_WEB -> listOf(
                ExportFormat.HTML,
                ExportFormat.PNG,
                ExportFormat.PPTX,
                ExportFormat.PDF,
            )
            ProjectCategory.PRESENTATION -> listOf(
                ExportFormat.PPTX,
                ExportFormat.PDF,
                ExportFormat.HTML,
            )
            ProjectCategory.POSTER, ProjectCategory.AD -> listOf(
                ExportFormat.PNG,
                ExportFormat.JPG,
                ExportFormat.HTML,
                ExportFormat.PPTX,
                ExportFormat.PDF,
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "تصدير ومشاركة التصميم",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "اختر الصيغة المناسبة لحفظ الملف على جهازك أو مشاركته مباشرة.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            formats.forEach { format ->
                ExportFormatRow(
                    format = format,
                    onSaveToDevice = {
                        pendingFormat = format
                        saveFileLauncher.launch(DesignExportEngine.safeFileName(project, format))
                    },
                    onShare = {
                        try {
                            val shareIntent = DesignExportEngine.exportToCacheAndShare(context, project, format)
                            context.startActivity(Intent.createChooser(shareIntent, "مشاركة ${project.title}"))
                            onDismiss()
                        } catch (e: Exception) {
                            onExportMessage("تعذر مشاركة الملف: ${e.localizedMessage}")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ExportFormatRow(
    format: ExportFormat,
    onSaveToDevice: () -> Unit,
    onShare: () -> Unit,
) {
    val (icon: ImageVector, tint: Color, subtitle: String) = when (format) {
        ExportFormat.HTML -> Triple(Icons.Rounded.Code, CyanElectric, "صفحة ويب مستقلة HTML5 + CSS3")
        ExportFormat.PPTX -> Triple(Icons.Rounded.Slideshow, GoldAmber, "ملف PowerPoint حديث (OpenXML .pptx)")
        ExportFormat.PDF -> Triple(Icons.Rounded.PictureAsPdf, EmeraldMint, "ملف PDF قابل للطباعة والمشاركة")
        ExportFormat.PNG -> Triple(Icons.Rounded.Image, EmeraldMint, "صورة فائقة الوضوح بدون ضغط")
        ExportFormat.JPG -> Triple(Icons.Rounded.Image, CyanElectric, "صورة مضغوطة سريعة المشاركة")
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.16f),
                modifier = Modifier.size(44.dp),
            ) {
                BoxContentCenter(icon, tint)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = format.labelAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            FilledTonalIconButton(
                onClick = onSaveToDevice,
                modifier = Modifier.testTag("export_save_${format.extension}"),
            ) {
                Icon(Icons.Rounded.Download, contentDescription = "حفظ ${format.extension}")
            }
            Spacer(Modifier.width(4.dp))
            FilledTonalIconButton(
                onClick = onShare,
                modifier = Modifier.testTag("export_share_${format.extension}"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "مشاركة ${format.extension}")
            }
        }
    }
}

@Composable
private fun BoxContentCenter(icon: ImageVector, tint: Color) {
    androidx.compose.foundation.layout.Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(44.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}
