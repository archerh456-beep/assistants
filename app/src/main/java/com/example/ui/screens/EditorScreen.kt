package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.provider.MediaStore
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ProjectCategory
import com.example.ui.editor.ExportSheet
import com.example.ui.editor.HtmlWebEditor
import com.example.ui.editor.PosterCanvasEditor
import com.example.ui.editor.PresentationEditor
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.UiState
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.ActivityResultCallback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit,
) {
    val projectState by viewModel.projectState.collectAsStateWithLifecycle()
    val selectedElementId by viewModel.selectedElementId.collectAsStateWithLifecycle()
    val selectedSlideIndex by viewModel.selectedSlideIndex.collectAsStateWithLifecycle()
    val selectedSlideElementId by viewModel.selectedSlideElementId.collectAsStateWithLifecycle()
    val hasUnsavedChanges by viewModel.hasUnsavedChanges.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    var showExportSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // اختيار صورة من المعرض وإضافتها كعنصر في التصميم
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && activeProject != null) {
            viewModel.addGalleryImage(uri)
            selectedImageUri = null
        }
    }

    BackHandler {
        onNavigateBack()
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val activeProject = (projectState as? UiState.Success)?.data

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("editor_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                },
                title = {
                    if (activeProject != null) {
                        Column {
                            BasicTextField(
                                value = activeProject.title,
                                onValueChange = viewModel::updateTitle,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                ),
                                cursorBrush = SolidColor(CyanElectric),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_title_input"),
                            )
                            Text(
                                text = activeProject.categoryEnum.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Text("المحرر")
                    }
                },
                actions = {
                    IconButton(
                        onClick = viewModel::undo,
                        enabled = canUndo,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "تراجع")
                    }
                    IconButton(
                        onClick = viewModel::redo,
                        enabled = canRedo,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "إعادة")
                    }
                    IconButton(
                        onClick = viewModel::saveProject,
                        enabled = activeProject != null && !isSaving,
                        modifier = Modifier.testTag("editor_save_button"),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (hasUnsavedChanges) Icons.Rounded.Save else Icons.Rounded.CheckCircle,
                                contentDescription = "حفظ",
                                tint = if (hasUnsavedChanges) CyanElectric else EmeraldMint,
                            )
                        }
                    }
                    if (activeProject != null) {
                        FilledTonalButton(
                            onClick = { showExportSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("editor_export_button"),
                        ) {
                            Icon(
                                Icons.Rounded.IosShare,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("تصدير", style = MaterialTheme.typography.labelMedium)
                        }
                        IconButton(
                            onClick = { pickImageLauncher.launch(MediaStore.Images.Media.EXTERNAL_CONTENT_URI) },
                            modifier = Modifier.testTag("editor_pick_image_button"),
                        ) {
                            Icon(
                                Icons.Rounded.Image,
                                contentDescription = "اختيار صورة من المعرض",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val state = projectState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CyanElectric)
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(20.dp),
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val project = state.data
                    when (project.categoryEnum) {
                        ProjectCategory.HTML_WEB -> {
                            HtmlWebEditor(
                                project = project,
                                onUpdateHtml = viewModel::updateHtmlContent,
                                onInsertAssetIntoHtml = viewModel::insertAssetIntoHtml,
                                onRegenerateQuickHtml = viewModel::regenerateHtmlFromQuickFields,
                            )
                        }
                        ProjectCategory.PRESENTATION -> {
                            PresentationEditor(
                                project = project,
                                selectedSlideIndex = selectedSlideIndex,
                                selectedSlideElementId = selectedSlideElementId,
                                onSelectSlide = viewModel::selectSlide,
                                onSelectSlideElement = viewModel::selectSlideElement,
                                onAddSlide = viewModel::addSlide,
                                onDuplicateSlide = viewModel::duplicateCurrentSlide,
                                onDeleteSlide = viewModel::deleteCurrentSlide,
                                onUpdateSlide = viewModel::updateSlide,
                                onAddAssetToSlide = viewModel::addAssetToCurrentSlide,
                                onUpdateSlideElement = viewModel::updateSlideElement,
                                onDuplicateSlideElement = viewModel::duplicateSlideElement,
                                onDeleteSlideElement = viewModel::deleteSlideElement,
                            )
                        }
                        ProjectCategory.POSTER, ProjectCategory.AD -> {
                            PosterCanvasEditor(
                                project = project,
                                selectedElementId = selectedElementId,
                                onSelectElement = viewModel::selectElement,
                                onAddAsset = viewModel::addAssetToCanvas,
                                onUpdateElement = viewModel::updateElement,
                                onMoveLayer = viewModel::moveElementLayer,
                                onDuplicateElement = viewModel::duplicateElement,
                                onDeleteElement = viewModel::deleteElement,
                                onUpdateTheme = viewModel::updateThemeColors,
                                onUpdateAspectRatio = viewModel::updateAspectRatio,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExportSheet && activeProject != null) {
        ExportSheet(
            project = activeProject,
            onDismiss = { showExportSheet = false },
            onExportMessage = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
        )
    }
}
