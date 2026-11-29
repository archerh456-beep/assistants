package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.data.templates.DesignTemplate
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.components.NewProjectDialog
import com.example.ui.components.ProjectPreviewThumbnail
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.components.parseComposeColor
import com.example.ui.editor.ExportSheet
import com.example.ui.theme.CyanElectric
import com.example.ui.viewmodel.StudioViewModel
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: StudioViewModel,
    userEmail: String?,
    isGuest: Boolean = false,
    onOpenProject: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) } // 0: Studio, 1: My Projects
    var newDialogCategory by remember { mutableStateOf<ProjectCategory?>(null) }
    var exportTargetProject by remember { mutableStateOf<DesignProject?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CyanElectric.copy(alpha = 0.16f),
                                modifier = Modifier.size(36.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = CyanElectric,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "استوديو التصميم",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                if (!userEmail.isNullOrBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (!isGuest) {
                            IconButton(
                                onClick = {
                                    GoogleAuthHelper.signOut(credentialManager, scope)
                                },
                                modifier = Modifier.testTag("sign_out_button"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "تسجيل الخروج",
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NavigationBarItem(
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                            label = { Text("الاستوديو والقوالب") },
                            modifier = Modifier.testTag("nav_studio_tab"),
                        )
                        NavigationBarItem(
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 },
                            icon = { Icon(Icons.Rounded.Folder, contentDescription = null) },
                            label = { Text("مشاريعي") },
                            modifier = Modifier.testTag("nav_projects_tab"),
                        )
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { newDialogCategory = ProjectCategory.POSTER },
                    containerColor = CyanElectric,
                    contentColor = Color(0xFF031922),
                    modifier = Modifier.testTag("create_project_fab"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "تصميم جديد")
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(Modifier.height(12.dp))
                        NavigationRailItem(
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                            label = { Text("الاستوديو") },
                        )
                        NavigationRailItem(
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 },
                            icon = { Icon(Icons.Rounded.Folder, contentDescription = null) },
                            label = { Text("مشاريعي") },
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (currentTab == 0) {
                        StudioExploreTab(
                            templates = viewModel.templates,
                            selectedCategory = selectedCategory,
                            projectsState = projectsState,
                            onSelectCategory = viewModel::selectCategory,
                            onQuickCreate = { category -> newDialogCategory = category },
                            onUseTemplate = { tpl ->
                                viewModel.createFromTemplate(tpl, onOpenProject)
                            },
                            onOpenProject = onOpenProject,
                            onSeeAllProjects = { currentTab = 1 },
                        )
                    } else {
                        MyProjectsTab(
                            projectsState = projectsState,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchChange = viewModel::updateSearchQuery,
                            onOpenProject = onOpenProject,
                            onExportProject = { exportTargetProject = it },
                            onDuplicateProject = viewModel::duplicateProject,
                            onDeleteProject = { viewModel.deleteProject(it.id) },
                        )
                    }

                    if (isBusy) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = CyanElectric)
                        }
                    }
                }
            }
        }
    }

    if (newDialogCategory != null) {
        NewProjectDialog(
            initialCategory = newDialogCategory!!,
            onDismiss = { newDialogCategory = null },
            onConfirm = { category, title, ratio ->
                newDialogCategory = null
                viewModel.createBlankProject(category, title, ratio, onOpenProject)
            },
        )
    }

    if (exportTargetProject != null) {
        ExportSheet(
            project = exportTargetProject!!,
            onDismiss = { exportTargetProject = null },
            onExportMessage = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
        )
    }
}

@Composable
private fun StudioExploreTab(
    templates: List<DesignTemplate>,
    selectedCategory: ProjectCategory?,
    projectsState: UiState<List<DesignProject>>,
    onSelectCategory: (ProjectCategory?) -> Unit,
    onQuickCreate: (ProjectCategory) -> Unit,
    onUseTemplate: (DesignTemplate) -> Unit,
    onOpenProject: (String) -> Unit,
    onSeeAllProjects: () -> Unit,
) {
    var selectedPurpose by remember { mutableStateOf<String?>(null) }

    val availablePurposes = remember(templates, selectedCategory) {
        val base = if (selectedCategory == null) templates else templates.filter { it.category == selectedCategory }
        base.map { it.purposeLabelAr }.distinct()
    }

    val filteredTemplates = remember(templates, selectedCategory, selectedPurpose) {
        templates.filter { tpl ->
            val catOk = selectedCategory == null || tpl.category == selectedCategory
            val purpOk = selectedPurpose == null || tpl.purposeLabelAr == selectedPurpose
            catOk && purpOk
        }
    }
    val recentProjects = (projectsState as? UiState.Success)?.data?.take(4) ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                    Image(
                        painter = painterResource(R.drawable.img_studio_hero_1794642341288),
                        contentDescription = "بانر استوديو التصميم",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xE60D101D), Color(0x660D101D))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "صمّم وصدّر باحترافية",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "مواقع HTML، عروض PPT / PPTX، بوسترات وإعلانات سوشيال ميديا",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1),
                        )
                    }
                }
            }
        }

        item {
            Text("ابدأ تصميماً جديداً", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProjectCategory.entries.forEach { cat ->
                    val accent = cat.accentColor()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .width(156.dp)
                            .clickable { onQuickCreate(cat) }
                            .testTag("quick_create_${cat.firestoreValue}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(cat.icon(), contentDescription = null, tint = accent)
                                }
                            }
                            Text(
                                text = cat.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = cat.subtitleAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (recentProjects.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("آخر مشاريعك", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "عرض الكل",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyanElectric,
                        modifier = Modifier
                            .clickable { onSeeAllProjects() }
                            .padding(4.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    recentProjects.forEach { proj ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .width(170.dp)
                                .clickable { onOpenProject(proj.id) },
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                ProjectPreviewThumbnail(
                                    project = proj,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = proj.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = proj.categoryEnum.titleAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = proj.categoryEnum.accentColor(),
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("مكتبة القوالب الجاهزة", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${filteredTemplates.size} قالب",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanElectric,
                )
            }
            Spacer(Modifier.height(8.dp))
            CategoryFilterChips(
                selectedCategory = selectedCategory,
                onSelectCategory = { cat ->
                    selectedPurpose = null
                    onSelectCategory(cat)
                },
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedPurpose == null,
                    onClick = { selectedPurpose = null },
                    label = { Text("كل الأغراض والأساليب") },
                )
                availablePurposes.forEach { purpose ->
                    FilterChip(
                        selected = selectedPurpose == purpose,
                        onClick = { selectedPurpose = if (selectedPurpose == purpose) null else purpose },
                        label = { Text(purpose) },
                    )
                }
            }
        }

        items(filteredTemplates, key = { it.id }) { tpl ->
            val accent = parseComposeColor(tpl.accentHex, CyanElectric)
            val bg = parseComposeColor(tpl.bgHex)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUseTemplate(tpl) }
                    .testTag("template_card_${tpl.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = tpl.category.icon(),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = tpl.category.badgeText,
                                    color = accent,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = tpl.styleLabelAr,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            ) {
                                Text(
                                    text = tpl.purposeLabelAr,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tpl.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = tpl.descriptionAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MyProjectsTab(
    projectsState: UiState<List<DesignProject>>,
    selectedCategory: ProjectCategory?,
    searchQuery: String,
    onSelectCategory: (ProjectCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenProject: (String) -> Unit,
    onExportProject: (DesignProject) -> Unit,
    onDuplicateProject: (DesignProject) -> Unit,
    onDeleteProject: (DesignProject) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("ابحث في مشاريعك...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("projects_search_input"),
        )
        Spacer(Modifier.height(10.dp))
        CategoryFilterChips(
            selectedCategory = selectedCategory,
            onSelectCategory = onSelectCategory,
        )
        Spacer(Modifier.height(10.dp))

        when (projectsState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CyanElectric)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(projectsState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val filtered = remember(projectsState.data, selectedCategory, searchQuery) {
                    projectsState.data.filter { proj ->
                        val catOk = selectedCategory == null || proj.categoryEnum == selectedCategory
                        val qOk = searchQuery.isBlank() || proj.title.contains(searchQuery, ignoreCase = true)
                        catOk && qOk
                    }
                }

                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(52.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "لا توجد مشاريع مطابقة بعد",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "اضغط على زر + لإنشاء موقع HTML أو عرض PPTX أو بوستر جديد",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 260.dp),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filtered, key = { it.id }) { proj ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenProject(proj.id) }
                                    .testTag("project_card_${proj.id}"),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    ProjectPreviewThumbnail(
                                        project = proj,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(136.dp),
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = proj.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = proj.categoryEnum.titleAr,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = proj.categoryEnum.accentColor(),
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = { onExportProject(proj) }) {
                                                Icon(Icons.Rounded.IosShare, contentDescription = "تصدير")
                                            }
                                            IconButton(onClick = { onDuplicateProject(proj) }) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ")
                                            }
                                            IconButton(onClick = { onDeleteProject(proj) }) {
                                                Icon(
                                                    Icons.Rounded.Delete,
                                                    contentDescription = "حذف",
                                                    tint = MaterialTheme.colorScheme.error,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChips(
    selectedCategory: ProjectCategory?,
    onSelectCategory: (ProjectCategory?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) },
            label = { Text("الكل") },
        )
        ProjectCategory.entries.forEach { cat ->
            FilterChip(
                selected = selectedCategory == cat,
                onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                label = { Text(cat.titleAr) },
                leadingIcon = {
                    Icon(cat.icon(), contentDescription = null, modifier = Modifier.size(16.dp))
                },
            )
        }
    }
}
