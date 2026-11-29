package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiDesignRequest
import com.example.ai.AiDesignService
import com.example.ai.AiDesignResult
import com.example.data.model.CanvasAspectRatio
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.ui.editor.HtmlWebEditor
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

    var selectedTab by remember { mutableIntStateOf(0) }
    var codeHtml by remember { mutableStateOf(project?.htmlContent.orEmpty()) }
    var aiPrompt by remember { mutableStateOf("") }
    var isAiGenerating by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf<AiDesignResult?>(null) }

    val projectState by viewModel.projectState.collectAsStateWithLifecycle()
    val activeProject = (projectState as? UiState.Success)?.data ?: project

    LaunchedEffect(activeProject) {
        if (activeProject?.htmlContent?.isNotBlank() == true) {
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
                title = { Text("أنماط البناء", style = MaterialTheme.typography.titleLarge) },
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    text = { Text("أدوات التصميم") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Code, contentDescription = null) },
                    text = { Text("لصق كود") },
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.DesktopMac, contentDescription = null) },
                    text = { Text("التوليد بالذكاء الاصطناعي") },
                )
            }

            Spacer(Modifier.height(12.dp))
            when (selectedTab) {
                0 -> DesignerTab(project = activeProject)
                1 -> CodeBuilderTab(
                    codeHtml = codeHtml,
                    onCodeChange = { codeHtml = it },
                    onApply = { html ->
                        viewModel.updateHtmlContent(html)
                        val updated = activeProject?.copy(htmlContent = html) ?: DesignProject(
                            title = "تصميم كود",
                            category = ProjectCategory.HTML_WEB.firestoreValue,
                            htmlContent = html,
                        )
                        onProjectReady(updated)
                        scope.launch {
                            snackbarHostState.showSnackbar("تم تطبيق الكود على التصميم")
                        }
                    },
                )
                else -> AIGeneratorTab(
                    prompt = aiPrompt,
                    onPromptChange = { aiPrompt = it },
                    isGenerating = isAiGenerating,
                    result = aiResult,
                    onGenerate = {
                        if (aiPrompt.isNotBlank() && !isAiGenerating) {
                            isAiGenerating = true
                            scope.launch {
                                try {
                                    aiResult = aiService.generateDesign(
                                        AiDesignRequest(
                                            prompt = aiPrompt,
                                            category = ProjectCategory.POSTER.firestoreValue,
                                            aspectRatio = CanvasAspectRatio.PORTRAIT_3_4.firestoreValue,
                                        ),
                                    )
                                    snackbarHostState.showSnackbar("تم توليد التصميم بواسطة الذكاء الاصطناعي")
                                } catch (error: Exception) {
                                    snackbarHostState.showSnackbar(
                                        "فشل التوليد: ${error.localizedMessage ?: "خطأ غير معروف"}",
                                    )
                                } finally {
                                    isAiGenerating = false
                                }
                            }
                        }
                    },
                    onApply = { generatedResult ->
                        val generated = DesignProject(
                            title = aiPrompt.take(120).ifBlank { "تصميم الذكاء الاصطناعي" },
                            category = ProjectCategory.POSTER.firestoreValue,
                            aspectRatio = CanvasAspectRatio.PORTRAIT_3_4.firestoreValue,
                            htmlContent = generatedResult.htmlContent,
                            backgroundColorHex = "#0F172A",
                            accentColorHex = "#22D3EE",
                        )
                        onProjectReady(generated)
                        scope.launch {
                            snackbarHostState.showSnackbar("تم تطبيق التصميم المولّد")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DesignerTab(project: DesignProject?) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = project?.title ?: "لا يوجد مشروع مفتوح",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "يمكنك تحرير عناصر التصميم من المحرر، أو الانتقال إلى تبويب الكود أو توليد تصميم جديد بالذكاء الاصطناعي.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("محرر الكود HTML/CSS/JS", style = MaterialTheme.typography.titleMedium)
            FilledTonalButton(onClick = { showPreview = !showPreview }) {
                Text(if (showPreview) "إخفاء المعاينة" else "معاينة مباشرة")
            }
        }
        Spacer(Modifier.height(8.dp))
        TextField(
            value = codeHtml,
            onValueChange = onCodeChange,
            label = { Text("الصق كود HTML/CSS هنا") },
            placeholder = { Text("<html><body>محتوى التصميم</body></html>") },
            modifier = Modifier.fillMaxWidth().height(220.dp).testTag("code_builder_input"),
            maxLines = 15,
        )
        Spacer(Modifier.height(12.dp))
        FilledTonalButton(
            onClick = { onApply(codeHtml) },
            enabled = codeHtml.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("تطبيق على التصميم")
        }
        AnimatedVisibility(visible = showPreview && codeHtml.isNotBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(320.dp).padding(top = 12.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                HtmlWebEditor(
                    project = DesignProject(
                        title = "معاينة الكود",
                        category = ProjectCategory.HTML_WEB.firestoreValue,
                        htmlContent = codeHtml,
                    ),
                    onUpdateHtml = onCodeChange,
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
    prompt: String,
    onPromptChange: (String) -> Unit,
    isGenerating: Boolean,
    result: AiDesignResult?,
    onGenerate: () -> Unit,
    onApply: (AiDesignResult) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        Text("توليد تصميم بالذكاء الاصطناعي", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        TextField(
            value = prompt,
            onValueChange = onPromptChange,
            label = { Text("وصف التصميم") },
            placeholder = { Text("مثال: بوستر عربي لفعالية تقنية بألوان حديثة") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
        )
        Spacer(Modifier.height(16.dp))
        FilledTonalButton(
            onClick = onGenerate,
            enabled = prompt.isNotBlank() && !isGenerating,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isGenerating) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text("توليد التصميم")
            }
        }
        result?.let { generated ->
            Spacer(Modifier.height(16.dp))
            Text("نتيجة التوليد", style = MaterialTheme.typography.titleMedium, color = CyanElectric)
            Text(generated.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().height(320.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                HtmlWebEditor(
                    project = DesignProject(
                        title = "معاينة التصميم المولّد",
                        category = ProjectCategory.HTML_WEB.firestoreValue,
                        htmlContent = generated.htmlContent,
                    ),
                    onUpdateHtml = { },
                    onInsertAssetIntoHtml = { _, _ -> },
                    onRegenerateQuickHtml = { _, _, _, _, _, _ -> },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                onClick = { onApply(generated) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("تطبيق على التصميم")
            }
        }
    }
}
