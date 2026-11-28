package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ProjectCategory(
    val firestoreValue: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeText: String,
) {
    HTML_WEB(
        firestoreValue = "HTML_WEB",
        titleAr = "موقع / HTML",
        subtitleAr = "تصميم صفحات ويب تفاعلية وتصدير HTML",
        badgeText = "HTML5",
    ),
    PRESENTATION(
        firestoreValue = "PRESENTATION",
        titleAr = "عرض PPT / PPTX",
        subtitleAr = "شرائح احترافية وتصدير PowerPoint",
        badgeText = "PPTX",
    ),
    POSTER(
        firestoreValue = "POSTER",
        titleAr = "بوستر",
        subtitleAr = "ملصقات إبداعية للطباعة والسوشيال",
        badgeText = "POSTER",
    ),
    AD(
        firestoreValue = "AD",
        titleAr = "إعلان تجاري",
        subtitleAr = "تصاميم إعلانية جذابة للحملات",
        badgeText = "AD",
    );

    companion object {
        fun fromString(value: String): ProjectCategory =
            entries.firstOrNull { it.firestoreValue == value } ?: POSTER
    }
}

enum class CanvasAspectRatio(
    val firestoreValue: String,
    val labelAr: String,
    val ratioFloat: Float,
    val exportWidthPx: Int,
    val exportHeightPx: Int,
) {
    PORTRAIT_3_4("PORTRAIT_3_4", "بوستر 3:4", 3f / 4f, 1200, 1600),
    SQUARE_1_1("SQUARE_1_1", "مربع 1:1", 1f, 1200, 1200),
    STORY_9_16("STORY_9_16", "ستوري 9:16", 9f / 16f, 1080, 1920),
    WIDESCREEN_16_9("WIDESCREEN_16_9", "عريض 16:9", 16f / 9f, 1920, 1080);

    companion object {
        fun fromString(value: String): CanvasAspectRatio =
            entries.firstOrNull { it.firestoreValue == value } ?: PORTRAIT_3_4
    }
}

enum class ElementType(val value: String, val labelAr: String) {
    HEADING("HEADING", "عنوان رئيسي"),
    SUBHEADING("SUBHEADING", "عنوان فرعي"),
    BODY("BODY", "نص تفصيلي"),
    BADGE("BADGE", "شارة مميزة"),
    BUTTON("BUTTON", "زر إجراء"),
    ICON("ICON", "أيقونة"),
    IMAGE_ART("IMAGE_ART", "صورة / خلفية"),
    SHAPE_CIRCLE("SHAPE_CIRCLE", "دائرة"),
    SHAPE_RECT("SHAPE_RECT", "مربع / إطار"),
    SHAPE_TRIANGLE("SHAPE_TRIANGLE", "مثلث"),
    SHAPE_DIAMOND("SHAPE_DIAMOND", "معين"),
    SHAPE_STAR("SHAPE_STAR", "نجمة"),
    SHAPE_PILL("SHAPE_PILL", "شريط كبسولة"),
    CHART_BAR("CHART_BAR", "رسم أعمدة"),
    CHART_PIE("CHART_PIE", "رسم دائري"),
    CHART_LINE("CHART_LINE", "رسم خطي");

    companion object {
        fun fromString(value: String): ElementType =
            entries.firstOrNull { it.value == value } ?: HEADING
    }
}

enum class SlideLayoutType(val value: String, val labelAr: String) {
    COVER("COVER", "غلاف رئيسي"),
    BULLETS("BULLETS", "نقاط وعناصر"),
    TWO_COLUMN("TWO_COLUMN", "عمودان متقابلان"),
    STAT_HIGHLIGHT("STAT_HIGHLIGHT", "إحصائية بارزة"),
    QUOTE("QUOTE", "اقتباس مميز");

    companion object {
        fun fromString(value: String): SlideLayoutType =
            entries.firstOrNull { it.value == value } ?: COVER
    }
}

@IgnoreExtraProperties
data class CanvasElementData(
    val id: String = "",
    val type: String = ElementType.HEADING.value,
    val text: String = "",
    val assetKey: String = "",
    val xFraction: Double = 0.08,
    val yFraction: Double = 0.12,
    val widthFraction: Double = 0.84,
    val heightFraction: Double = 0.14,
    val fontSizeSp: Double = 26.0,
    val colorHex: String = "#FFFFFF",
    val bgColorHex: String = "#00000000",
    val cornerRadiusDp: Double = 14.0,
    val bold: Boolean = true,
    val alignment: String = "CENTER",
    val opacity: Double = 1.0,
    val rotationDeg: Double = 0.0,
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "type" to type,
        "text" to text,
        "assetKey" to assetKey,
        "xFraction" to xFraction,
        "yFraction" to yFraction,
        "widthFraction" to widthFraction,
        "heightFraction" to heightFraction,
        "fontSizeSp" to fontSizeSp,
        "colorHex" to colorHex,
        "bgColorHex" to bgColorHex,
        "cornerRadiusDp" to cornerRadiusDp,
        "bold" to bold,
        "alignment" to alignment,
        "opacity" to opacity,
        "rotationDeg" to rotationDeg,
    )
}

@IgnoreExtraProperties
data class SlideData(
    val slideId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val body: String = "",
    val layout: String = SlideLayoutType.COVER.value,
    val bgHex: String = "#131624",
    val accentHex: String = "#22D3EE",
    val textColorHex: String = "#F8FAFC",
    val elements: List<CanvasElementData> = emptyList(),
) {
    fun toMap(): Map<String, Any> = mapOf(
        "slideId" to slideId,
        "title" to title,
        "subtitle" to subtitle,
        "body" to body,
        "layout" to layout,
        "bgHex" to bgHex,
        "accentHex" to accentHex,
        "textColorHex" to textColorHex,
        "elements" to elements.take(30).map { it.toMap() },
    )
}

@IgnoreExtraProperties
data class DesignProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = ProjectCategory.POSTER.firestoreValue,
    val aspectRatio: String = CanvasAspectRatio.PORTRAIT_3_4.firestoreValue,
    val backgroundColorHex: String = "#131624",
    val accentColorHex: String = "#22D3EE",
    val htmlContent: String = "",
    val slides: List<SlideData> = emptyList(),
    val elements: List<CanvasElementData> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: ProjectCategory
        get() = ProjectCategory.fromString(category)

    val aspectRatioEnum: CanvasAspectRatio
        get() = CanvasAspectRatio.fromString(aspectRatio)
}
