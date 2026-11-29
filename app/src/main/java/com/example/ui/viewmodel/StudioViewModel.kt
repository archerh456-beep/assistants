package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalProjectRepository
import com.example.data.model.CanvasAspectRatio
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import com.example.data.model.SlideLayoutType
import com.example.data.repository.DesignProjectRepository
import com.example.data.templates.DesignTemplate
import com.example.data.templates.DesignTemplates
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class StudioViewModel(
    private val repository: LocalProjectRepository,
    private val currentUserId: String,
    private val isGuest: Boolean = false,
    private val remoteRepository: DesignProjectRepository? = null,
) : ViewModel() {

    val projectsState: StateFlow<UiState<List<DesignProject>>> =
        repository.observeLocalProjects(currentUserId)
            .map<List<DesignProject>, UiState<List<DesignProject>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing projects", rootError)
                emit(UiState.Error(rootError.message ?: "تعذر تحميل المشاريع."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    private val _selectedCategory = MutableStateFlow<ProjectCategory?>(null)
    val selectedCategory: StateFlow<ProjectCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    val templates: List<DesignTemplate> = DesignTemplates.allTemplates()

    init {
        // Rehydrate Room from Firestore after reinstall, database loss, or older
        // builds that stored different local and Firestore document IDs.
        if (!isGuest && remoteRepository != null) {
            viewModelScope.launch {
                runCatching {
                    val cloudProjects = remoteRepository.observeProjects(currentUserId).first()
                    val unmatchedLocalProjects = repository.observeLocalProjects(currentUserId)
                        .first()
                        .toMutableList()

                    cloudProjects.filter { it.id.isNotBlank() }.forEach { cloudProject ->
                        val existingIndex = unmatchedLocalProjects.indexOfFirst {
                            it.id == cloudProject.id
                        }
                        if (existingIndex >= 0) {
                            unmatchedLocalProjects.removeAt(existingIndex)
                            return@forEach
                        }

                        // Migrate legacy rows whose local UUID differed from the
                        // Firestore document ID. Match only identical content so
                        // locally edited/unsynced work is never overwritten.
                        val legacyIndex = unmatchedLocalProjects.indexOfFirst { local ->
                            local.title == cloudProject.title &&
                                local.category == cloudProject.category &&
                                local.aspectRatio == cloudProject.aspectRatio &&
                                local.backgroundColorHex == cloudProject.backgroundColorHex &&
                                local.accentColorHex == cloudProject.accentColorHex &&
                                local.htmlContent == cloudProject.htmlContent &&
                                local.slides == cloudProject.slides &&
                                local.elements == cloudProject.elements
                        }

                        repository.saveProjectLocally(cloudProject, currentUserId)
                        repository.markProjectSynced(cloudProject.id, currentUserId)

                        if (legacyIndex >= 0) {
                            val legacyProject = unmatchedLocalProjects.removeAt(legacyIndex)
                            repository.deleteProjectLocally(legacyProject.id, currentUserId)
                        }
                    }
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                    Log.w(TAG, "Could not restore cloud projects to local storage", error)
                }
            }
        }
    }

    fun selectCategory(category: ProjectCategory?) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun createFromTemplate(
        template: DesignTemplate,
        onCreated: (String) -> Unit,
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val project = template.buildProject()
            val result = repository.createProject(project, currentUserId)
            _isBusy.value = false
            result.onSuccess { newId ->
                onCreated(newId)
            }.onFailure { err ->
                _actionMessage.value = when {
                    err.message?.contains("network", ignoreCase = true) == true ->
                        "لا يوجد اتصال بالإنترنت. سيتم الإنشاء محلياً."
                    err.message?.contains("permission", ignoreCase = true) == true ->
                        "لا يمكنك إنشاء مشاريع في هذه الحالة. تأكد من تسجيل الدخول."
                    else -> err.localizedMessage ?: "فشل إنشاء المشروع"
                }
            }
        }
    }

    fun createBlankProject(
        category: ProjectCategory,
        title: String,
        aspectRatio: CanvasAspectRatio,
        onCreated: (String) -> Unit,
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val cleanTitle = title.trim().ifBlank { "مشروع ${category.titleAr}" }
            val project = when (category) {
                ProjectCategory.HTML_WEB -> DesignProject(
                    title = cleanTitle,
                    category = category.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#0F172A",
                    accentColorHex = "#22D3EE",
                    htmlContent = DesignTemplates.buildSaaSHtmlTemplate(
                        brand = cleanTitle,
                        headline = "مرحباً بك في موقعنا الجديد",
                        subheadline = "يمكنك تعديل هذا التصميم مباشرة أو تحرير كود HTML/CSS بالكامل.",
                        ctaText = "اكتشف المزيد",
                        bgHex = "#0F172A",
                        accentHex = "#22D3EE",
                    ),
                    elements = listOf(
                        CanvasElementData("h1", ElementType.BADGE.value, "موقع جديد", colorHex = "#0F172A", bgColorHex = "#22D3EE"),
                        CanvasElementData("h2", ElementType.HEADING.value, cleanTitle, colorHex = "#F8FAFC"),
                        CanvasElementData("h3", ElementType.BODY.value, "صفحة ويب تفاعلية قابلة للتخصيص والتصدير.", colorHex = "#94A3B8"),
                        CanvasElementData("h4", ElementType.BUTTON.value, "اكتشف المزيد", colorHex = "#0F172A", bgColorHex = "#22D3EE"),
                    ),
                )
                ProjectCategory.PRESENTATION -> DesignProject(
                    title = cleanTitle,
                    category = category.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#131624",
                    accentColorHex = "#22D3EE",
                    slides = listOf(
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = cleanTitle,
                            subtitle = "عرض تقديمي احترافي",
                            body = "أضف النقاط والأفكار الرئيسية هنا",
                            layout = SlideLayoutType.COVER.value,
                            bgHex = "#131624",
                            accentHex = "#22D3EE",
                            textColorHex = "#F8FAFC",
                        ),
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "المحاور الرئيسية",
                            subtitle = "ملخص النقاط الأساسية",
                            body = "• الفكرة الأولى\n• الفكرة الثانية\n• النتائج المتوقعة",
                            layout = SlideLayoutType.BULLETS.value,
                            bgHex = "#171C30",
                            accentHex = "#FF5A5F",
                            textColorHex = "#F8FAFC",
                        ),
                    ),
                )
                ProjectCategory.POSTER, ProjectCategory.AD -> DesignProject(
                    title = cleanTitle,
                    category = category.firestoreValue,
                    aspectRatio = aspectRatio.firestoreValue,
                    backgroundColorHex = "#131624",
                    accentColorHex = if (category == ProjectCategory.POSTER) "#22D3EE" else "#FF5A5F",
                    elements = listOf(
                        CanvasElementData(
                            id = UUID.randomUUID().toString(),
                            type = ElementType.BADGE.value,
                            text = if (category == ProjectCategory.POSTER) "فعالية مميزة" else "عرض حصري",
                            xFraction = 0.25,
                            yFraction = 0.14,
                            widthFraction = 0.50,
                            heightFraction = 0.08,
                            fontSizeSp = 15.0,
                            colorHex = "#0F172A",
                            bgColorHex = "#FBBF24",
                            cornerRadiusDp = 24.0,
                        ),
                        CanvasElementData(
                            id = UUID.randomUUID().toString(),
                            type = ElementType.HEADING.value,
                            text = cleanTitle,
                            xFraction = 0.08,
                            yFraction = 0.28,
                            widthFraction = 0.84,
                            heightFraction = 0.18,
                            fontSizeSp = 32.0,
                            colorHex = "#FFFFFF",
                        ),
                        CanvasElementData(
                            id = UUID.randomUUID().toString(),
                            type = ElementType.BODY.value,
                            text = "اسحب العناصر لتغيير موضعها وعدّل الألوان والنصوص بحرية.",
                            xFraction = 0.10,
                            yFraction = 0.50,
                            widthFraction = 0.80,
                            heightFraction = 0.14,
                            fontSizeSp = 16.0,
                            colorHex = "#CBD5E1",
                            bold = false,
                        ),
                        CanvasElementData(
                            id = UUID.randomUUID().toString(),
                            type = ElementType.BUTTON.value,
                            text = "ابدأ الآن",
                            xFraction = 0.22,
                            yFraction = 0.76,
                            widthFraction = 0.56,
                            heightFraction = 0.10,
                            fontSizeSp = 18.0,
                            colorHex = "#FFFFFF",
                            bgColorHex = if (category == ProjectCategory.POSTER) "#22D3EE" else "#FF5A5F",
                            cornerRadiusDp = 20.0,
                        ),
                    ),
                )
            }
            val result = repository.createProject(project, currentUserId)
            _isBusy.value = false
            result.onSuccess { newId ->
                onCreated(newId)
            }.onFailure { err ->
                _actionMessage.value = when {
                    err.message?.contains("network", ignoreCase = true) == true ->
                        "لا يوجد اتصال بالإنترنت. سيتم الإنشاء محلياً."
                    err.message?.contains("permission", ignoreCase = true) == true ->
                        "لا يمكنك إنشاء مشاريع في هذه الحالة. تأكد من تسجيل الدخول."
                    else -> err.localizedMessage ?: "تعذر إنشاء المشروع"
                }
            }
        }
    }

    fun duplicateProject(project: DesignProject) {
        viewModelScope.launch {
            val copy = project.copy(
                id = "",
                title = "${project.title} (نسخة)",
                createdAt = null,
                updatedAt = null,
            )
            repository.createProject(copy, currentUserId)
                .onSuccess { _actionMessage.value = "تمت مضاعفة المشروع بنجاح" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "تعذر النسخ" }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProjectLocally(projectId, currentUserId)
            val remote = remoteRepository
            if (remote != null) {
                remote.deleteProject(projectId)
                    .onSuccess { _actionMessage.value = "تم حذف المشروع" }
                    .onFailure { _actionMessage.value = it.localizedMessage ?: "تعذر الحذف" }
            } else {
                _actionMessage.value = "تم حذف المشروع محلياً"
            }
        }
    }

    private companion object {
        const val TAG = "StudioVM"
    }
}
