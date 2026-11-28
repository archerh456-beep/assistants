package com.example.data.templates

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.data.model.CanvasElementData
import com.example.data.model.ElementType
import java.util.UUID

enum class AssetCategory(val titleAr: String) {
    ICONS("أيقونات"),
    IMAGES("صور وخلفيات"),
    SHAPES("أشكال ونصوص"),
    CHARTS("رسوم بيانية"),
}

data class ReusableAsset(
    val id: String,
    val titleAr: String,
    val category: AssetCategory,
    val elementType: ElementType,
    val assetKey: String,
    val defaultText: String = "",
    val defaultColorHex: String = "#22D3EE",
    val defaultBgHex: String = "#00000000",
    val defaultWidthFraction: Double = 0.28,
    val defaultHeightFraction: Double = 0.20,
    val previewIcon: ImageVector? = null,
    @param:DrawableRes val previewDrawableRes: Int? = null,
)

data class ChartDataPoint(
    val label: String,
    val value: Float,
)

object ReusableAssetCatalog {

    val icons: List<ReusableAsset> = listOf(
        iconAsset("rocket", "صاروخ إطلاق", Icons.Rounded.RocketLaunch, "#22D3EE"),
        iconAsset("star", "نجمة تميز", Icons.Rounded.Star, "#FBBF24"),
        iconAsset("bolt", "طاقة وسرعة", Icons.Rounded.Bolt, "#FBBF24"),
        iconAsset("trophy", "إنجاز وجائزة", Icons.Rounded.EmojiEvents, "#FBBF24"),
        iconAsset("sparkles", "إبداع ولمعان", Icons.Rounded.AutoAwesome, "#A78BFA"),
        iconAsset("megaphone", "إعلان وترويج", Icons.Rounded.Campaign, "#FF5A5F"),
        iconAsset("bag", "تسوق ومتجر", Icons.Rounded.ShoppingBag, "#10B981"),
        iconAsset("chart", "نمو ومبيعات", Icons.AutoMirrored.Rounded.TrendingUp, "#10B981"),
        iconAsset("check", "اعتماد وتأكيد", Icons.Rounded.CheckCircle, "#10B981"),
        iconAsset("heart", "تفضيل وولاء", Icons.Rounded.Favorite, "#FF5A5F"),
        iconAsset("code", "برمجة وويب", Icons.Rounded.Code, "#22D3EE"),
        iconAsset("bulb", "فكرة ذكية", Icons.Rounded.Lightbulb, "#FBBF24"),
        iconAsset("calendar", "موعد وفعالية", Icons.Rounded.CalendarMonth, "#38BDF8"),
        iconAsset("location", "موقع وعنوان", Icons.Rounded.LocationOn, "#FF5A5F"),
        iconAsset("shield", "أمان وثقة", Icons.Rounded.Shield, "#22D3EE"),
        iconAsset("globe", "عالمي وشبكة", Icons.Rounded.Public, "#38BDF8"),
    )

    val images: List<ReusableAsset> = listOf(
        ReusableAsset(
            id = "img_bauhaus",
            titleAr = "فن باوهاوس هندسي",
            category = AssetCategory.IMAGES,
            elementType = ElementType.IMAGE_ART,
            assetKey = "bauhaus",
            defaultWidthFraction = 0.60,
            defaultHeightFraction = 0.34,
            previewDrawableRes = R.drawable.img_poster_art_1794642341656,
        ),
        ReusableAsset(
            id = "img_tech",
            titleAr = "أمواج تقنية مضيئة",
            category = AssetCategory.IMAGES,
            elementType = ElementType.IMAGE_ART,
            assetKey = "tech",
            defaultWidthFraction = 0.60,
            defaultHeightFraction = 0.34,
            previewDrawableRes = R.drawable.img_tech_abstract_1794643124560,
        ),
        ReusableAsset(
            id = "img_product",
            titleAr = "منصة عرض منتجات",
            category = AssetCategory.IMAGES,
            elementType = ElementType.IMAGE_ART,
            assetKey = "product",
            defaultWidthFraction = 0.56,
            defaultHeightFraction = 0.36,
            previewDrawableRes = R.drawable.img_product_studio_1794643124951,
        ),
        ReusableAsset(
            id = "img_studio",
            titleAr = "واجهة استوديو عصرية",
            category = AssetCategory.IMAGES,
            elementType = ElementType.IMAGE_ART,
            assetKey = "studio",
            defaultWidthFraction = 0.64,
            defaultHeightFraction = 0.32,
            previewDrawableRes = R.drawable.img_studio_hero_1794642341288,
        ),
    )

    val shapes: List<ReusableAsset> = listOf(
        ReusableAsset(
            id = "shp_circle",
            titleAr = "دائرة",
            category = AssetCategory.SHAPES,
            elementType = ElementType.SHAPE_CIRCLE,
            assetKey = "circle",
            defaultBgHex = "#22D3EE",
            defaultWidthFraction = 0.28,
            defaultHeightFraction = 0.22,
        ),
        ReusableAsset(
            id = "shp_rect",
            titleAr = "بطاقة مستطيلة",
            category = AssetCategory.SHAPES,
            elementType = ElementType.SHAPE_RECT,
            assetKey = "rect",
            defaultBgHex = "#1E293B",
            defaultWidthFraction = 0.54,
            defaultHeightFraction = 0.24,
        ),
        ReusableAsset(
            id = "shp_pill",
            titleAr = "شريط كبسولة",
            category = AssetCategory.SHAPES,
            elementType = ElementType.SHAPE_PILL,
            assetKey = "pill",
            defaultBgHex = "#FF5A5F",
            defaultWidthFraction = 0.46,
            defaultHeightFraction = 0.08,
        ),
        ReusableAsset(
            id = "shp_triangle",
            titleAr = "مثلث هندسي",
            category = AssetCategory.SHAPES,
            elementType = ElementType.SHAPE_TRIANGLE,
            assetKey = "triangle",
            defaultBgHex = "#FBBF24",
            defaultWidthFraction = 0.26,
            defaultHeightFraction = 0.22,
        ),
        ReusableAsset(
            id = "shp_diamond",
            titleAr = "معين زخرفي",
            category = AssetCategory.SHAPES,
            elementType = ElementType.SHAPE_DIAMOND,
            assetKey = "diamond",
            defaultBgHex = "#A78BFA",
            defaultWidthFraction = 0.26,
            defaultHeightFraction = 0.22,
        ),
        ReusableAsset(
            id = "shp_star",
            titleAr = "نجمة خماسية",
            category = AssetCategory.SHAPES,
            elementType = ElementType.SHAPE_STAR,
            assetKey = "star",
            defaultBgHex = "#FBBF24",
            defaultWidthFraction = 0.26,
            defaultHeightFraction = 0.22,
        ),
        ReusableAsset(
            id = "txt_heading",
            titleAr = "عنوان بارز",
            category = AssetCategory.SHAPES,
            elementType = ElementType.HEADING,
            assetKey = "heading",
            defaultText = "عنوان إبداعي جديد",
            defaultColorHex = "#FFFFFF",
            defaultWidthFraction = 0.72,
            defaultHeightFraction = 0.14,
        ),
        ReusableAsset(
            id = "txt_badge",
            titleAr = "شارة عرض",
            category = AssetCategory.SHAPES,
            elementType = ElementType.BADGE,
            assetKey = "badge",
            defaultText = "عرض خاص 2026",
            defaultColorHex = "#0F172A",
            defaultBgHex = "#FBBF24",
            defaultWidthFraction = 0.44,
            defaultHeightFraction = 0.08,
        ),
        ReusableAsset(
            id = "txt_btn",
            titleAr = "زر إجراء CTA",
            category = AssetCategory.SHAPES,
            elementType = ElementType.BUTTON,
            assetKey = "button",
            defaultText = "اكتشف المزيد",
            defaultColorHex = "#FFFFFF",
            defaultBgHex = "#FF5A5F",
            defaultWidthFraction = 0.50,
            defaultHeightFraction = 0.10,
        ),
    )

    val charts: List<ReusableAsset> = listOf(
        ReusableAsset(
            id = "cht_bar",
            titleAr = "مخطط أعمدة النمو",
            category = AssetCategory.CHARTS,
            elementType = ElementType.CHART_BAR,
            assetKey = "ر1:38,ر2:62,ر3:80,ر4:96",
            defaultText = "نمو المبيعات الربع سنوي",
            defaultColorHex = "#22D3EE",
            defaultBgHex = "#181E34",
            defaultWidthFraction = 0.72,
            defaultHeightFraction = 0.30,
        ),
        ReusableAsset(
            id = "cht_pie",
            titleAr = "مخطط دائري للحصص",
            category = AssetCategory.CHARTS,
            elementType = ElementType.CHART_PIE,
            assetKey = "تصميم:42,تسويق:33,برمجة:25",
            defaultText = "توزيع الميزانية",
            defaultColorHex = "#FF5A5F",
            defaultBgHex = "#181E34",
            defaultWidthFraction = 0.66,
            defaultHeightFraction = 0.30,
        ),
        ReusableAsset(
            id = "cht_line",
            titleAr = "مخطط خطي للأداء",
            category = AssetCategory.CHARTS,
            elementType = ElementType.CHART_LINE,
            assetKey = "يناير:25,فبراير:45,مارس:58,أبريل:88",
            defaultText = "مؤشر تفاعل العملاء",
            defaultColorHex = "#10B981",
            defaultBgHex = "#181E34",
            defaultWidthFraction = 0.72,
            defaultHeightFraction = 0.28,
        ),
    )

    fun assetsFor(category: AssetCategory): List<ReusableAsset> = when (category) {
        AssetCategory.ICONS -> icons
        AssetCategory.IMAGES -> images
        AssetCategory.SHAPES -> shapes
        AssetCategory.CHARTS -> charts
    }

    fun iconVectorForKey(key: String): ImageVector =
        icons.firstOrNull { it.assetKey == key }?.previewIcon ?: Icons.Rounded.Star

    @DrawableRes
    fun drawableResForKey(key: String): Int = when (key) {
        "tech" -> R.drawable.img_tech_abstract_1794643124560
        "product" -> R.drawable.img_product_studio_1794643124951
        "studio" -> R.drawable.img_studio_hero_1794642341288
        else -> R.drawable.img_poster_art_1794642341656
    }

    fun parseChartData(raw: String): List<ChartDataPoint> {
        val parsed = raw.split(",")
            .mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size >= 2) {
                    val label = parts[0].trim()
                    val num = parts[1].trim().toFloatOrNull()
                    if (label.isNotEmpty() && num != null) {
                        ChartDataPoint(label, num.coerceAtLeast(1f))
                    } else null
                } else null
            }
        return parsed.ifEmpty {
            listOf(
                ChartDataPoint("A", 40f),
                ChartDataPoint("B", 70f),
                ChartDataPoint("C", 92f),
            )
        }
    }

    fun toCanvasElement(
        asset: ReusableAsset,
        xFraction: Double = 0.16,
        yFraction: Double = 0.26,
        isWidescreen: Boolean = false,
    ): CanvasElementData {
        val w = if (isWidescreen) (asset.defaultWidthFraction * 0.68).coerceAtLeast(0.14) else asset.defaultWidthFraction
        val h = if (isWidescreen) (asset.defaultHeightFraction * 1.15).coerceAtMost(0.60) else asset.defaultHeightFraction
        val clampedX = (xFraction - w / 2.0).coerceIn(0.02, (1.0 - w).coerceAtLeast(0.02))
        val clampedY = (yFraction - h / 2.0).coerceIn(0.02, (1.0 - h).coerceAtLeast(0.02))
        val opacity = when (asset.elementType) {
            ElementType.SHAPE_CIRCLE, ElementType.SHAPE_TRIANGLE, ElementType.SHAPE_DIAMOND -> 0.85
            ElementType.SHAPE_RECT -> 0.90
            else -> 1.0
        }
        return CanvasElementData(
            id = UUID.randomUUID().toString(),
            type = asset.elementType.value,
            text = asset.defaultText,
            assetKey = asset.assetKey,
            xFraction = clampedX,
            yFraction = clampedY,
            widthFraction = w,
            heightFraction = h,
            fontSizeSp = when (asset.elementType) {
                ElementType.HEADING -> 28.0
                ElementType.BADGE -> 14.0
                ElementType.BUTTON -> 17.0
                ElementType.CHART_BAR, ElementType.CHART_PIE, ElementType.CHART_LINE -> 13.0
                else -> 18.0
            },
            colorHex = asset.defaultColorHex,
            bgColorHex = asset.defaultBgHex,
            cornerRadiusDp = if (asset.elementType == ElementType.SHAPE_PILL) 40.0 else 16.0,
            bold = true,
            alignment = "CENTER",
            opacity = opacity,
        )
    }

    fun toHtmlSnippet(asset: ReusableAsset): String {
        val chartPalette = listOf("#22d3ee", "#ff5a5f", "#fbbf24", "#10b981", "#a78bfa")
        return when (asset.elementType) {
            ElementType.ICON -> """
                <div style="display:inline-flex;align-items:center;gap:10px;padding:12px 20px;margin:10px;border-radius:14px;background:rgba(255,255,255,0.06);border:1px solid ${asset.defaultColorHex};color:#f8fafc;">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="${asset.defaultColorHex}"><polygon points="12,2 15,9 22,9 16.5,14 18.5,21 12,17 5.5,21 7.5,14 2,9 9,9"/></svg>
                  <strong>${asset.titleAr}</strong>
                </div>
            """.trimIndent()
            ElementType.IMAGE_ART -> """
                <div style="margin:18px 0;border-radius:18px;overflow:hidden;border:1px solid rgba(255,255,255,0.12);background:linear-gradient(135deg,#1e293b,#0f172a);padding:24px;text-align:center;">
                  <div style="font-size:13px;color:#22d3ee;margin-bottom:8px;font-weight:700;">مورد بصري: ${asset.titleAr}</div>
                  <div style="height:120px;border-radius:12px;background:radial-gradient(circle at 30% 40%,rgba(34,211,238,0.45),rgba(255,90,95,0.35),rgba(16,185,129,0.22));"></div>
                </div>
            """.trimIndent()
            ElementType.CHART_BAR -> {
                val points = parseChartData(asset.assetKey)
                val maxV = points.maxOf { it.value }.coerceAtLeast(1f)
                val barsHtml = points.mapIndexed { idx, pt ->
                    val pct = ((pt.value / maxV) * 100).toInt().coerceIn(8, 100)
                    val col = if (idx == points.lastIndex) asset.defaultColorHex else chartPalette[idx % chartPalette.size]
                    """<div style="flex:1;display:flex;flex-direction:column;align-items:center;gap:6px;"><div style="width:100%;height:110px;display:flex;align-items:flex-end;"><div style="width:100%;height:$pct%;background:$col;border-radius:8px 8px 0 0;"></div></div><span style="font-size:12px;color:#cbd5e1;">${pt.label} (${pt.value.toInt()})</span></div>"""
                }.joinToString("\n")
                """
                <div style="margin:18px 0;padding:20px;border-radius:18px;background:rgba(255,255,255,0.05);border:1px solid rgba(255,255,255,0.12);">
                  <h3 style="margin:0 0 14px;color:${asset.defaultColorHex};font-size:18px;">${asset.defaultText}</h3>
                  <div style="display:flex;gap:12px;align-items:flex-end;">$barsHtml</div>
                </div>
                """.trimIndent()
            }
            ElementType.CHART_PIE -> {
                val points = parseChartData(asset.assetKey)
                val total = points.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
                var acc = 0f
                val stops = points.mapIndexed { idx, pt ->
                    val start = (acc / total * 100f).toInt()
                    acc += pt.value
                    val end = (acc / total * 100f).toInt()
                    val col = chartPalette[idx % chartPalette.size]
                    "$col $start% $end%"
                }.joinToString(", ")
                val legend = points.mapIndexed { idx, pt ->
                    val col = chartPalette[idx % chartPalette.size]
                    """<div style="display:flex;align-items:center;gap:8px;font-size:13px;color:#e2e8f0;"><span style="width:10px;height:10px;border-radius:50%;background:$col;display:inline-block;"></span><span>${pt.label}: ${pt.value.toInt()}%</span></div>"""
                }.joinToString("")
                """
                <div style="margin:18px 0;padding:20px;border-radius:18px;background:rgba(255,255,255,0.05);border:1px solid rgba(255,255,255,0.12);">
                  <h3 style="margin:0 0 14px;color:${asset.defaultColorHex};font-size:18px;">${asset.defaultText}</h3>
                  <div style="display:flex;align-items:center;justify-content:center;gap:24px;flex-wrap:wrap;">
                    <div style="width:116px;height:116px;border-radius:50%;background:conic-gradient($stops);display:flex;align-items:center;justify-content:center;"><div style="width:52px;height:52px;border-radius:50%;background:#14182b;"></div></div>
                    <div style="display:flex;flex-direction:column;gap:8px;">$legend</div>
                  </div>
                </div>
                """.trimIndent()
            }
            ElementType.CHART_LINE -> {
                val points = parseChartData(asset.assetKey)
                val maxV = points.maxOf { it.value }.coerceAtLeast(1f)
                val stepX = if (points.size > 1) 240f / (points.size - 1) else 120f
                val coords = points.mapIndexed { i, pt ->
                    val x = (20f + i * stepX).toInt()
                    val y = (95f - (pt.value / maxV) * 75f).toInt()
                    x to y
                }
                val polyPoints = coords.joinToString(" ") { "${it.first},${it.second}" }
                val dots = coords.joinToString("") { """<circle cx="${it.first}" cy="${it.second}" r="4.5" fill="#ffffff" stroke="${asset.defaultColorHex}" stroke-width="2.5"/>""" }
                val labels = points.joinToString("") { """<span>${it.label}</span>""" }
                """
                <div style="margin:18px 0;padding:20px;border-radius:18px;background:rgba(255,255,255,0.05);border:1px solid rgba(255,255,255,0.12);">
                  <h3 style="margin:0 0 12px;color:${asset.defaultColorHex};font-size:18px;">${asset.defaultText}</h3>
                  <svg viewBox="0 0 280 110" style="width:100%;max-height:120px;"><polyline fill="none" stroke="${asset.defaultColorHex}" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" points="$polyPoints"/>$dots</svg>
                  <div style="display:flex;justify-content:space-between;font-size:12px;color:#cbd5e1;margin-top:6px;">$labels</div>
                </div>
                """.trimIndent()
            }
            ElementType.SHAPE_CIRCLE -> """<div style="display:inline-flex;align-items:center;justify-content:center;width:88px;height:88px;margin:10px;border-radius:50%;background:${asset.defaultBgHex};color:#0f172a;font-weight:700;font-size:12px;">${asset.titleAr}</div>"""
            ElementType.SHAPE_PILL -> """<div style="display:inline-block;margin:10px;padding:10px 28px;border-radius:999px;background:${asset.defaultBgHex};color:#ffffff;font-weight:700;font-size:13px;">${asset.titleAr}</div>"""
            ElementType.SHAPE_TRIANGLE -> """<div style="display:inline-block;margin:10px;text-align:center;"><svg width="72" height="64" viewBox="0 0 72 64"><polygon points="36,4 68,60 4,60" fill="${asset.defaultBgHex}"/></svg></div>"""
            ElementType.SHAPE_DIAMOND -> """<div style="display:inline-block;margin:10px;text-align:center;"><svg width="68" height="68" viewBox="0 0 68 68"><polygon points="34,4 64,34 34,64 4,34" fill="${asset.defaultBgHex}"/></svg></div>"""
            ElementType.SHAPE_STAR -> """<div style="display:inline-block;margin:10px;text-align:center;"><svg width="68" height="68" viewBox="0 0 24 24"><polygon points="12,2 15,9 22,9 16.5,14 18.5,21 12,17 5.5,21 7.5,14 2,9 9,9" fill="${asset.defaultBgHex}"/></svg></div>"""
            ElementType.BUTTON -> """<div style="margin:14px 0;"><a href="#" style="display:inline-block;padding:12px 28px;border-radius:14px;background:${asset.defaultBgHex};color:${asset.defaultColorHex};font-weight:700;text-decoration:none;">${asset.defaultText}</a></div>"""
            ElementType.BADGE -> """<span style="display:inline-block;margin:8px;padding:6px 16px;border-radius:99px;background:${asset.defaultBgHex};color:${asset.defaultColorHex};font-weight:700;font-size:13px;">${asset.defaultText}</span>"""
            ElementType.HEADING -> """<h2 style="margin:14px 0;color:#f8fafc;font-size:28px;">${asset.defaultText}</h2>"""
            else -> """
                <div style="margin:12px 0;padding:18px;border-radius:16px;background:${asset.defaultBgHex};opacity:0.9;color:#ffffff;text-align:center;">
                  ${asset.titleAr}
                </div>
            """.trimIndent()
        }
    }

    private fun iconAsset(
        key: String,
        titleAr: String,
        icon: ImageVector,
        colorHex: String,
    ) = ReusableAsset(
        id = "ico_$key",
        titleAr = titleAr,
        category = AssetCategory.ICONS,
        elementType = ElementType.ICON,
        assetKey = key,
        defaultText = titleAr,
        defaultColorHex = colorHex,
        defaultWidthFraction = 0.18,
        defaultHeightFraction = 0.14,
        previewIcon = icon,
    )
}
