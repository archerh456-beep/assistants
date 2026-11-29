package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalProjectRepository
import com.example.data.model.CanvasAspectRatio
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.SlideData
import com.example.data.model.SlideLayoutType
import com.example.data.repository.DesignProjectRepository
import com.example.data.templates.DesignTemplates
import com.example.data.templates.ReusableAsset
import com.example.data.templates.ReusableAssetCatalog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import java.util.UUID
import kotlin.coroutines.CoroutineContext

class EditorViewModel(
    private val repository: LocalProjectRepository,
    private val currentUserId: String,
    private val projectId: String,
    private val isGuest: Boolean = false,
    private val remoteRepository: DesignProjectRepository? = null,
) : ViewModel() {

    private val _projectState = MutableStateFlow<UiState<DesignProject>>(UiState.Loading)
    val projectState: StateFlow<UiState<DesignProject>> = _projectState.asStateFlow()

    private val _selectedElementId = MutableStateFlow<String?>(null)
    val selectedElementId: StateFlow<String?> = _selectedElementId.asStateFlow()

    private val _selectedSlideIndex = MutableStateFlow(0)
    val selectedSlideIndex: StateFlow<Int> = _selectedSlideIndex.asStateFlow()

    private val _selectedSlideElementId = MutableStateFlow<String?>(null)
    val selectedSlideElementId: StateFlow<String?> = _selectedSlideElementId.asStateFlow()

    private val _hasUnsavedChanges = MutableStateFlow(false)
    val hasUnsavedChanges: StateFlow<Boolean> = _hasUnsavedChanges.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _syncStatus = MutableStateFlow<String>("محدث محلياً")
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val undoStack = mutableListOf<DesignProject>()
    private val redoStack = mutableListOf<DesignProject>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var initialLoaded = false
    private var autoSaveJob: kotlinx.coroutines.Job? = null

    init {
        viewModelScope.launch {
            repository.observeLocalProject(projectId, currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing project", rootError)
                    _projectState.value = UiState.Error(rootError.message ?: "تعذر تحميل المشروع")
                }
                .collect { project ->
                    if (project == null) {
                        // Older builds could create different local and Firestore IDs.
                        // Recover the cloud copy when the local row is missing.
                        val remoteResult = if (isGuest) null else remoteRepository?.getProject(projectId)
                        val recoveredProject = remoteResult?.getOrNull()
                        if (recoveredProject != null) {
                            runCatching {
                                repository.saveProjectLocally(recoveredProject, currentUserId)
                                repository.markProjectSynced(recoveredProject.id, currentUserId)
                            }.onFailure { error ->
                                Log.w(TAG, "Could not cache recovered cloud project", error)
                            }
                            initialLoaded = true
                            _projectState.value = UiState.Success(recoveredProject)
                            if (_selectedElementId.value == null && recoveredProject.elements.isNotEmpty()) {
                                _selectedElementId.value = recoveredProject.elements.lastOrNull()?.id
                            }
                            _syncStatus.value = "تم استرداد المشروع من السحابة"
                        } else {
                            _projectState.value = UiState.Error(
                                remoteResult?.exceptionOrNull()?.localizedMessage
                                    ?: "المشروع غير موجود محلياً أو في السحابة."
                            )
                        }
                    } else if (!initialLoaded || !_hasUnsavedChanges.value) {
                        initialLoaded = true
                        _projectState.value = UiState.Success(project)
                        if (_selectedElementId.value == null && project.elements.isNotEmpty()) {
                            _selectedElementId.value = project.elements.lastOrNull()?.id
                        }
                        _syncStatus.value = if (isGuest) "محفوظ محلياً (وضع ضيف)" else "محدث"
                    }
                }
        }

        startAutoSave()
    }

    private fun startAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            while (isActive) {
                delay(30000) // الحفظ التلقائي كل 30 ثانية
                if (_hasUnsavedChanges.value) {
                    saveProject(auto = true)
                }
            }
        }
    }

    private fun currentProject(): DesignProject? =
        (_projectState.value as? UiState.Success)?.data

    private fun mutateProject(recordUndo: Boolean = true, transform: (DesignProject) -> DesignProject) {
        val current = currentProject() ?: return
        if (recordUndo) {
            undoStack.add(current)
            if (undoStack.size > 25) undoStack.removeAt(0)
            redoStack.clear()
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = false
        }
        _projectState.value = UiState.Success(transform(current))
        _hasUnsavedChanges.value = true
        _syncStatus.value = "يتم الحفظ..."
        viewModelScope.launch { repository.markProjectDirty(projectId, currentUserId) }
    }

    fun undo() {
        val current = currentProject() ?: return
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.add(current)
        _projectState.value = UiState.Success(prev)
        _hasUnsavedChanges.value = true
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun redo() {
        val current = currentProject() ?: return
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.add(current)
        _projectState.value = UiState.Success(next)
        _hasUnsavedChanges.value = true
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun updateTitle(newTitle: String) {
        mutateProject(recordUndo = false) { it.copy(title = newTitle.take(120)) }
    }

    fun updateThemeColors(bgHex: String, accentHex: String) {
        mutateProject { it.copy(backgroundColorHex = bgHex, accentColorHex = accentHex) }
    }

    fun updateAspectRatio(ratio: CanvasAspectRatio) {
        mutateProject { it.copy(aspectRatio = ratio.firestoreValue) }
    }

    // --- Poster / Ad Canvas Operations ---

    fun selectElement(elementId: String?) {
        _selectedElementId.value = elementId
    }

    fun addAssetToCanvas(
        asset: ReusableAsset,
        xFraction: Double = 0.5,
        yFraction: Double = 0.5,
    ) {
        val proj = currentProject() ?: return
        val isWide = proj.aspectRatioEnum == CanvasAspectRatio.WIDESCREEN_16_9
        val newEl = ReusableAssetCatalog.toCanvasElement(
            asset = asset,
            xFraction = xFraction,
            yFraction = yFraction,
            isWidescreen = isWide,
        )
        mutateProject { project ->
            project.copy(elements = project.elements + newEl)
        }
        _selectedElementId.value = newEl.id
    }

    fun addElement(type: ElementType) {
        val proj = currentProject() ?: return
        val id = UUID.randomUUID().toString()
        val accent = proj.accentColorHex.ifBlank { "#22D3EE" }
        val isWide = proj.aspectRatioEnum == CanvasAspectRatio.WIDESCREEN_16_9
        val newEl = when (type) {
            ElementType.HEADING -> CanvasElementData(
                id = id,
                type = type.value,
                text = "عنوان بارز جديد",
                xFraction = 0.10,
                yFraction = 0.35,
                widthFraction = 0.80,
                heightFraction = 0.16,
                fontSizeSp = 30.0,
                colorHex = "#FFFFFF",
            )
            ElementType.SUBHEADING -> CanvasElementData(
                id = id,
                type = type.value,
                text = "وصف تعريفي قصير",
                xFraction = 0.12,
                yFraction = 0.48,
                widthFraction = 0.76,
                heightFraction = 0.12,
                fontSizeSp = 18.0,
                colorHex = "#CBD5E1",
            )
            ElementType.BODY -> CanvasElementData(
                id = id,
                type = type.value,
                text = "أضف التفاصيل أو التاريخ أو العنوان هنا",
                xFraction = 0.12,
                yFraction = 0.60,
                widthFraction = 0.76,
                heightFraction = 0.12,
                fontSizeSp = 15.0,
                colorHex = "#94A3B8",
                bold = false,
            )
            ElementType.BADGE -> CanvasElementData(
                id = id,
                type = type.value,
                text = "جديد 2026",
                xFraction = 0.28,
                yFraction = 0.16,
                widthFraction = 0.44,
                heightFraction = 0.08,
                fontSizeSp = 14.0,
                colorHex = "#0F172A",
                bgColorHex = "#FBBF24",
                cornerRadiusDp = 24.0,
            )
            ElementType.BUTTON -> CanvasElementData(
                id = id,
                type = type.value,
                text = "اشترك الآن",
                xFraction = 0.22,
                yFraction = 0.76,
                widthFraction = 0.56,
                heightFraction = 0.10,
                fontSizeSp = 18.0,
                colorHex = "#FFFFFF",
                bgColorHex = accent,
                cornerRadiusDp = 20.0,
            )
            ElementType.SHAPE_CIRCLE -> CanvasElementData(
                id = id,
                type = type.value,
                text = "",
                xFraction = 0.30,
                yFraction = 0.25,
                widthFraction = 0.40,
                heightFraction = 0.30,
                bgColorHex = accent,
                opacity = 0.28,
            )
            ElementType.SHAPE_RECT -> CanvasElementData(
                id = id,
                type = type.value,
                text = "",
                xFraction = 0.15,
                yFraction = 0.25,
                widthFraction = 0.70,
                heightFraction = 0.30,
                bgColorHex = "#1E293B",
                cornerRadiusDp = 22.0,
                opacity = 0.85,
            )
            ElementType.IMAGE_ART -> CanvasElementData(
                id = id,
                type = type.value,
                text = "",
                assetKey = "bauhaus",
                xFraction = 0.08,
                yFraction = 0.08,
                widthFraction = 0.84,
                heightFraction = 0.42,
                cornerRadiusDp = 20.0,
                opacity = 0.90,
            )
            ElementType.ICON -> ReusableAssetCatalog.toCanvasElement(
                ReusableAssetCatalog.icons.first(),
                xFraction = 0.5,
                yFraction = 0.35,
                isWidescreen = isWide,
            )
            ElementType.CHART_BAR -> ReusableAssetCatalog.toCanvasElement(
                ReusableAssetCatalog.charts[0],
                xFraction = 0.5,
                yFraction = 0.5,
                isWidescreen = isWide,
            )
            ElementType.CHART_PIE -> ReusableAssetCatalog.toCanvasElement(
                ReusableAssetCatalog.charts[1],
                xFraction = 0.5,
                yFraction = 0.5,
                isWidescreen = isWide,
            )
            ElementType.CHART_LINE -> ReusableAssetCatalog.toCanvasElement(
                ReusableAssetCatalog.charts[2],
                xFraction = 0.5,
                yFraction = 0.5,
                isWidescreen = isWide,
            )
            ElementType.SHAPE_TRIANGLE,
            ElementType.SHAPE_DIAMOND,
            ElementType.SHAPE_STAR,
            ElementType.SHAPE_PILL -> {
                val matching = ReusableAssetCatalog.shapes.firstOrNull { it.elementType == type }
                    ?: ReusableAssetCatalog.shapes.first()
                ReusableAssetCatalog.toCanvasElement(matching, xFraction = 0.5, yFraction = 0.45, isWidescreen = isWide)
            }
        }
        mutateProject { project ->
            project.copy(elements = project.elements + newEl)
        }
        _selectedElementId.value = newEl.id
    }

    fun updateElement(elementId: String, recordUndo: Boolean = true, transform: (CanvasElementData) -> CanvasElementData) {
        mutateProject(recordUndo = recordUndo) { project ->
            project.copy(
                elements = project.elements.map { el ->
                    if (el.id == elementId) transform(el) else el
                }
            )
        }
    }

    fun moveElementLayer(elementId: String, forward: Boolean) {
        mutateProject { project ->
            val list = project.elements.toMutableList()
            val idx = list.indexOfFirst { it.id == elementId }
            if (idx == -1) return@mutateProject project
            val targetIdx = if (forward) (idx + 1).coerceAtMost(list.lastIndex) else (idx - 1).coerceAtLeast(0)
            if (idx != targetIdx) {
                val item = list.removeAt(idx)
                list.add(targetIdx, item)
            }
            project.copy(elements = list)
        }
    }

    fun duplicateElement(elementId: String) {
        val current = currentProject() ?: return
        val el = current.elements.firstOrNull { it.id == elementId } ?: return
        val newId = UUID.randomUUID().toString()
        val copy = el.copy(
            id = newId,
            xFraction = (el.xFraction + 0.04).coerceAtMost(0.85),
            yFraction = (el.yFraction + 0.04).coerceAtMost(0.85),
        )
        mutateProject { it.copy(elements = it.elements + copy) }
        _selectedElementId.value = newId
    }

    fun deleteElement(elementId: String) {
        mutateProject { project ->
            val remaining = project.elements.filterNot { it.id == elementId }
            _selectedElementId.value = remaining.lastOrNull()?.id
            project.copy(elements = remaining)
        }
    }

    fun addGalleryImage(imageUri: android.net.Uri) {
        val proj = currentProject() ?: return
        val id = java.util.UUID.randomUUID().toString()
        val newEl = CanvasElementData(
            id = id,
            type = ElementType.IMAGE_ART.value,
            text = "",
            assetKey = imageUri.toString(),
            xFraction = 0.10,
            yFraction = 0.10,
            widthFraction = 0.80,
            heightFraction = 0.40,
            cornerRadiusDp = 16.0,
            opacity = 1.0,
        )
        mutateProject { project ->
            project.copy(elements = project.elements + newEl)
        }
        _selectedElementId.value = newEl.id
        _statusBanner.value = "تمت إضافة الصورة من المعرض"
    }

    // --- Presentation (PPT / PPTX) Operations ---

    fun selectSlide(index: Int) {
        val count = currentProject()?.slides?.size ?: 0
        if (index in 0 until count) {
            _selectedSlideIndex.value = index
            _selectedSlideElementId.value = null
        }
    }

    fun selectSlideElement(elementId: String?) {
        _selectedSlideElementId.value = elementId
    }

    fun addAssetToCurrentSlide(
        asset: ReusableAsset,
        xFraction: Double = 0.72,
        yFraction: Double = 0.56,
    ) {
        val idx = _selectedSlideIndex.value
        val newEl = ReusableAssetCatalog.toCanvasElement(
            asset = asset,
            xFraction = xFraction,
            yFraction = yFraction,
            isWidescreen = true,
        )
        mutateProject { project ->
            val list = project.slides.mapIndexed { i, slide ->
                if (i == idx) slide.copy(elements = slide.elements + newEl) else slide
            }
            project.copy(slides = list)
        }
        _selectedSlideElementId.value = newEl.id
    }

    fun updateSlideElement(
        slideIdx: Int,
        elementId: String,
        recordUndo: Boolean = true,
        transform: (CanvasElementData) -> CanvasElementData,
    ) {
        mutateProject(recordUndo = recordUndo) { project ->
            val list = project.slides.mapIndexed { i, slide ->
                if (i == slideIdx) {
                    slide.copy(
                        elements = slide.elements.map { el ->
                            if (el.id == elementId) transform(el) else el
                        }
                    )
                } else slide
            }
            project.copy(slides = list)
        }
    }

    fun duplicateSlideElement(slideIdx: Int, elementId: String) {
        val current = currentProject() ?: return
        val slide = current.slides.getOrNull(slideIdx) ?: return
        val el = slide.elements.firstOrNull { it.id == elementId } ?: return
        val newId = UUID.randomUUID().toString()
        val copy = el.copy(
            id = newId,
            xFraction = (el.xFraction + 0.04).coerceAtMost(0.85),
            yFraction = (el.yFraction + 0.04).coerceAtMost(0.85),
        )
        mutateProject { project ->
            val list = project.slides.mapIndexed { i, s ->
                if (i == slideIdx) s.copy(elements = s.elements + copy) else s
            }
            project.copy(slides = list)
        }
        _selectedSlideElementId.value = newId
    }

    fun deleteSlideElement(slideIdx: Int, elementId: String) {
        mutateProject { project ->
            val list = project.slides.mapIndexed { i, slide ->
                if (i == slideIdx) {
                    slide.copy(elements = slide.elements.filterNot { it.id == elementId })
                } else slide
            }
            project.copy(slides = list)
        }
        if (_selectedSlideElementId.value == elementId) {
            _selectedSlideElementId.value = null
        }
    }

    fun addSlide() {
        mutateProject { project ->
            val newSlide = SlideData(
                slideId = UUID.randomUUID().toString(),
                title = "عنوان الشريحة الجديدة",
                subtitle = "فكرة فرعية داعمة",
                body = "• النقطة الأولى\n• النقطة الثانية\n• النقطة الثالثة",
                layout = SlideLayoutType.BULLETS.value,
                bgHex = project.backgroundColorHex,
                accentHex = project.accentColorHex,
                textColorHex = "#F8FAFC",
            )
            val updated = project.slides + newSlide
            _selectedSlideIndex.value = updated.lastIndex
            _selectedSlideElementId.value = null
            project.copy(slides = updated)
        }
    }

    fun duplicateCurrentSlide() {
        val idx = _selectedSlideIndex.value
        mutateProject { project ->
            val slide = project.slides.getOrNull(idx) ?: return@mutateProject project
            val copy = slide.copy(
                slideId = UUID.randomUUID().toString(),
                title = "${slide.title} (نسخة)",
                elements = slide.elements.map { it.copy(id = UUID.randomUUID().toString()) },
            )
            val list = project.slides.toMutableList().apply { add(idx + 1, copy) }
            _selectedSlideIndex.value = idx + 1
            _selectedSlideElementId.value = null
            project.copy(slides = list)
        }
    }

    fun deleteCurrentSlide() {
        val idx = _selectedSlideIndex.value
        mutateProject { project ->
            if (project.slides.size <= 1) return@mutateProject project
            val list = project.slides.toMutableList().apply { removeAt(idx) }
            _selectedSlideIndex.value = idx.coerceAtMost(list.lastIndex)
            _selectedSlideElementId.value = null
            project.copy(slides = list)
        }
    }

    fun updateSlide(index: Int, transform: (SlideData) -> SlideData) {
        mutateProject(recordUndo = false) { project ->
            val list = project.slides.mapIndexed { i, slide ->
                if (i == index) transform(slide) else slide
            }
            project.copy(slides = list)
        }
    }

    // --- HTML / Website Operations ---

    fun updateHtmlContent(html: String) {
        mutateProject(recordUndo = false) { it.copy(htmlContent = html) }
    }

    fun insertAssetIntoHtml(asset: ReusableAsset, yFraction: Double = 0.85) {
        val snippet = ReusableAssetCatalog.toHtmlSnippet(asset)
        val wrapped = "\n<div style=\"max-width:960px;margin:12px auto;padding:0 16px;\">\n$snippet\n</div>\n"
        mutateProject(recordUndo = true) { project ->
            val currentHtml = project.htmlContent
            val updated = when {
                yFraction < 0.33 -> {
                    val bodyStart = Regex("<body[^>]*>", RegexOption.IGNORE_CASE).find(currentHtml)
                    if (bodyStart != null) {
                        val pos = bodyStart.range.last + 1
                        currentHtml.substring(0, pos) + wrapped + currentHtml.substring(pos)
                    } else {
                        wrapped + currentHtml
                    }
                }
                yFraction < 0.68 -> {
                    val midTarget = listOf("</section>", "</header>", "<footer")
                        .mapNotNull { tag ->
                            val idx = currentHtml.indexOf(tag, ignoreCase = true)
                            if (idx != -1) {
                                if (tag.startsWith("</")) idx + tag.length else idx
                            } else null
                        }
                        .firstOrNull()
                    if (midTarget != null) {
                        currentHtml.substring(0, midTarget) + wrapped + currentHtml.substring(midTarget)
                    } else if (currentHtml.contains("</body>", ignoreCase = true)) {
                        val idx = currentHtml.lastIndexOf("</body>", ignoreCase = true)
                        currentHtml.substring(0, idx) + wrapped + currentHtml.substring(idx)
                    } else {
                        "$currentHtml\n$wrapped"
                    }
                }
                else -> {
                    val footerIdx = currentHtml.indexOf("<footer", ignoreCase = true)
                    if (footerIdx != -1) {
                        currentHtml.substring(0, footerIdx) + wrapped + currentHtml.substring(footerIdx)
                    } else if (currentHtml.contains("</body>", ignoreCase = true)) {
                        val idx = currentHtml.lastIndexOf("</body>", ignoreCase = true)
                        currentHtml.substring(0, idx) + wrapped + currentHtml.substring(idx)
                    } else {
                        "$currentHtml\n$wrapped"
                    }
                }
            }
            project.copy(htmlContent = updated)
        }
        _statusBanner.value = "تم إدراج (${asset.titleAr}) في صفحة HTML"
    }

    fun regenerateHtmlFromQuickFields(
        brand: String,
        headline: String,
        subheadline: String,
        ctaText: String,
        bgHex: String,
        accentHex: String,
    ) {
        val newHtml = DesignTemplates.buildSaaSHtmlTemplate(
            brand = brand,
            headline = headline,
            subheadline = subheadline,
            ctaText = ctaText,
            bgHex = bgHex,
            accentHex = accentHex,
        )
        mutateProject {
            it.copy(
                title = brand.ifBlank { it.title },
                backgroundColorHex = bgHex,
                accentColorHex = accentHex,
                htmlContent = newHtml,
            )
        }
    }

    fun saveProject(auto: Boolean = false) {
        val project = currentProject() ?: return
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveProject(project, currentUserId)
            _isSaving.value = false
            result.onSuccess {
                _hasUnsavedChanges.value = false
                if (auto) {
                    _syncStatus.value = "تم الحفظ التلقائي"
                } else {
                    _statusBanner.value = if (isGuest) "تم الحفظ محلياً (وضع ضيف)" else "تم الحفظ في السحابة"
                }
                _syncStatus.value = "محدث"
            }.onFailure { err ->
                val friendlyMsg = when {
                    err.message?.contains("network", ignoreCase = true) == true ->
                        "لا يوجد اتصال بالإنترنت. سيتم الحفظ محلياً ومزامنتك لاحقاً."
                    err.message?.contains("permission", ignoreCase = true) == true ->
                        "لا يمكنك الوصول لهذا المشروع. تأكد من تسجيل الدخول."
                    err.message?.contains("quota", ignoreCase = true) == true ->
                        "تم تجاوز حد التخزين المسموح. حاول حذف مشاريع قديمة."
                    else -> "تعذر الحفظ: ${err.localizedMessage ?: "سبب غير معروف"}"
                }
                _statusBanner.value = friendlyMsg
                _syncStatus.value = "خطأ في الحفظ"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoSaveJob?.cancel()
    }

    private companion object {
        const val TAG = "EditorVM"
    }
}
