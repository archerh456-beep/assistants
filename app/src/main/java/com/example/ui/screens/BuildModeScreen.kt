package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brain
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DesktopMac
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiDesignRequest
import com.example.ai.AiDesignService
import com.example.ai.AiDesignResult
import com.example.data.model.CanvasAspectRatio
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.ProjectCategory
import com.example.ui.editor.HtmlWebEditor
import com.example.ui.editor.PosterCanvasEditor
import com.example.ui.editor.PresentationEditor
import com.example.ui.theme.CyanElectric
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildModeScreen(
    viewModel: EditorViewModel,
    project: DesignProject?,
    onNavigateBack: () -> Unit,
    onProjectReady: (DesignProject) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val aiService = remember(context) { AiDesignService(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Designer, 1: Code, 2: AI
    var codeHtml by remember { mutableStateOf("") }
    var aiPrompt by remember { mutableStateOf("") }
    var aiCategory by remember { mutableStateOf(ProjectCategory.POSTER.firestoreValue) }
    var aiAspectRatio by remember { mutableStateOf(CanvasAspectRatio.PORTRAIT_3_4.firestoreValue) }
    var isAiGenerating by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf<AiDesignResult?>(null) }
    var aiGeneratedProject by remember { mutableStateOf<DesignProject?>(null) }

    val projectState by viewModel.projectState.collectAsStateWithLifecycle()
    val activeProject = (projectState as? UiState.Success)?.data ?: project

    LaunchedEffect(activeProject, selectedTab) {
        if (activeProject != null && activeProject.htmlContent.isNotBlank() && selectedTab == 0) {
            codeHtml = activeProject.htmlContent
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                },
                title = {
                    Text(
                        text = "أنماط البناء",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth(),
                indicator = { tabPositions ->
                    Box(
                        modifier = Modifier
                            .width(tabPositions[0].size.width)
                            .background(CyanElectric)
                            .align(Alignment.BottomCenter)
                            .padding(start = tabPositions[0].size.width / 4),
                    )
                },
            ) {
                TabItem(
                    icon = Icons.Rounded.Palette,
                    label = "أدوات التصميم",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                )
                TabItem(
                    icon = Icons.Rounded.Code,
                    label = "لصق كود",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                )
                TabItem(
                    icon = Icons.Rounded.Brain,
                    label = "توليد بالذكاء الاصطناعي",
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                )
            }

            Spacer(Modifier.height(16.dp))

            when (selectedTab) {
                0 -> DesignerTab(
                    viewModel = viewModel,
                    project = activeProject,
                    onProjectReady = onProjectReady,
                )
                1 -> CodeBuilderTab(
                    codeHtml = codeHtml,
                    onCodeChange = { codeHtml = it },
                    onApply = { html ->
                        viewModel.updateHtmlContent(html)
                        val updated = activeProject?.copy(htmlContent = html)
                            ?: DesignProject(
                                title = "تصميم كود",
                                category = ProjectCategory.HTML_WEB.firestoreValue,
                                htmlContent = html,
                            )
                        onProjectReady(updated)
                        snackbarHostState.showSnackbar("تم تطبيق الكود على التصميم")
                    },
                )
2 -> AIGeneratorTab(
                    aiService = aiService,
                    prompt = aiPrompt,
                    onPromptChange = { aiPrompt = it },
                    category = aiCategory,
                    onCategoryChange = { aiCategory = it },
                    aspectRatio = aiAspectRatio,
                    onAspectRatioChange = { aiAspectRatio = it },
                    isGenerating = isAiGenerating,
                    onGenerate = {
                        isAiGenerating = true
                        scope.launch {
                            try {
                                val result = aiService.generateDesign(
                                    AiDesignRequest(
                                        prompt = aiPrompt,
                                        category = aiCategory,
                                        aspectRatio = aiAspectRatio,
                                    )
                                )
                                isAiGenerating = false
                                snackbarHostState.showSnackbar("تم توليد التصميم بواسطة الذكاء الاصطناعي")
                            } catch (e: Exception) {
                                isAiGenerating = false
                                snackbarHostState.showSnackbar("فشل التوليد: ${e.localizedMessage ?: "خطأ غير معروف"}")
                            }
                        },
                    onApply = { project ->
                        onProjectReady(project)
                        snackbarHostState.showSnackbar("تم تطبيق التصميم المولّد")
                    },
                )
            }
        }
    }
}

@Composable
private fun TabItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    androidx.compose.material3.Tab(
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) CyanElectric else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) CyanElectric else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        selected = selected,
        onClick = onClick,
    )
}

@Composable
private fun DesignerTab(
    viewModel: EditorViewModel,
    project: DesignProject?,
    onProjectReady: (DesignProject) -> Unit,
) {
    if (project == null) return

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "محرر التصميم التفاعلي",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "استخدم الأدوات الموجودة في الشريط العلوي لإضافة وتعديل العناصر",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun CodeBuilderTab(
    codeHtml: String,
    onCodeChange: (String) -> Unit,
    onApply: (String) -> Unit,
) {
    var showPreview by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "محرر الكود (HTML/CSS/JS)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FilledTonalButton(
                onClick = { showPreview = !showPreview },
                label = { Text(if (showPreview) "إخفاء المعاينة" else "معاينة مباشرة") },
            )
        }

        Spacer(Modifier.height(8.dp))

        androidx.compose.material3.TextField(
            value = codeHtml,
            onValueChange = onCodeChange,
            label = { Text("صق كود HTML/CSS هنا") },
            placeholder = { Text("<html><body>محتوى التصميم</body></html>") },
            singleLine = false,
            maxLines = 15,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .testTag("code_builder_input"),
            trailingIcon = {
                if (codeHtml.isNotBlank()) {
                    IconButton(onClick = { onCodeChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "مسح")
                    }
                }
            },
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FilledTonalButton(
                onClick = { onApply(codeHtml) },
                label = { Text("تطبيق على التصميم") },
            )
            IconButton(onClick = { showPreview = !showPreview }) {
                Icon(Icons.Rounded.DesktopMac, contentDescription = "معاينة")
            }
        }

        AnimatedVisibility(visible = showPreview) {
            Surface(
                modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                HtmlWebEditor(
                    project = com.example.data.model.DesignProject(
                        title = "معاينة الكود",
                        category = com.example.data.model.ProjectCategory.HTML_WEB.firestoreValue,
                        htmlContent = codeHtml,
                    ),
                    onUpdateHtml = { onCodeChange(it) },
                    onInsertAssetIntoHtml = { _, _ -> },
                    onRegenerateQuickHtml = { _, _, _, _, _, _ -> },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun AIGeneratorTab(
    aiService: AiDesignService,
    prompt: String,
    onPromptChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    aspectRatio: String,
    onAspectRatioChange: (String) -> Unit,
    isGenerating: Boolean,
    onGenerate: () -> Unit,
    onApply: (DesignProject) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
    ) {
        Text(
            text = "توليد تصميم بالذكاء الاصطناعي",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp),
        )

        Spacer(Modifier.height(12.dp))

        // Prompt input
        Text("وصف التصميم الذي تريده", style = MaterialTheme.typography.labelMedium)
        androidx.compose.material3.TextField(
            value = prompt,
            onValueChange = onPromptChange,
            label = { Text("مثال: بوستر فعالية تقنية بألوان نيون وخط عربي أنيق") },
            placeholder = { Text("اصف التصميم الذي ترغب في إنشاؤه...") },
            singleLine = false,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(16.dp))

        // Category and aspect ratio
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("نوع التصميم", style = MaterialTheme.typography.labelSmall)
                androidx.compose.material3.OutlinedTextField(
                    value = ProjectCategory.entries.firstOrNull { it.firestoreValue == category }?.titleAr ?: "بوستر",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("النوع") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = "اختيار النوع")
                        }
                    },
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("النسبة الأبعاد", style = MaterialTheme.typography.labelSmall)
                androidx.compose.material3.OutlinedTextField(
                    value = CanvasAspectRatio.entries.firstOrNull { it.firestoreValue == aspectRatio }?.labelAr ?: "بوستر 3:4",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("النسبة") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = "اختيار النسبة")
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Generate button
        FilledTonalButton(
            onClick = {
                if (prompt.isNotBlank()) onGenerate()
            },
            enabled = prompt.isNotBlank() && !isGenerating,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            label = {
                if (isGenerating) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text("توليد التصميم")
                }
            },
        )

        Spacer(Modifier.height(20.dp))

        // AI Result
        aiResult?.let { result ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    text = "نتيجة التوليد",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanElectric,
                )
                Text(
                    text = result.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                Spacer(Modifier.height(8.dp))

                // Preview of generated HTML
                AnimatedVisibility(visible = result.htmlContent.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxSize().height(300.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        HtmlWebEditor(
                            project = com.example.data.model.DesignProject(
                                title = "معاينة التصميم المولّد",
                                category = category,
                                htmlContent = result.htmlContent,
                            ),
                            onUpdateHtml = { },
                            onInsertAssetIntoHtml = { _, _ -> },
                            onRegenerateQuickHtml = { _, _, _, _, _, _ -> },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            val project = DesignProject(
                                title = prompt.take(120).ifBlank { "تصميم الذكاء الاصطناعي" },
                                category = category,
                                aspectRatio = aspectRatio,
                                htmlContent = result.htmlContent,
                                backgroundColorHex = "#0F172A",
                                accentColorHex = "#22D3EE",
                            )
                            onApply(project)
                        },
                        label = { Text("تطبيق على التصميم") },
                    )
                    FilledTonalButton(
                        onClick = { aiResult = null },
                        label = { Text("توليد جديد") },
                    )
                }
            }
        }
    }
}
