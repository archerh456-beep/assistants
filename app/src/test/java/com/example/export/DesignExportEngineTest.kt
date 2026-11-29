package com.example.export

import com.example.data.model.CanvasAspectRatio
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import com.example.data.templates.DesignTemplates
import com.example.data.templates.ReusableAssetCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

class DesignExportEngineTest {

    @Test
    fun buildPptxArchiveBytes_containsValidOpenXmlStructureAndSlideElements() {
        val project = DesignProject(
            title = "عرض تجربة",
            category = ProjectCategory.PRESENTATION.firestoreValue,
            aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
            slides = listOf(
                SlideData(
                    slideId = "s1",
                    title = "الشريحة الأولى",
                    subtitle = "مقدمة",
                    body = "تفاصيل العرض",
                    bgHex = "#131624",
                    accentHex = "#22D3EE",
                    elements = listOf(
                        CanvasElementData(
                            id = "star1",
                            type = ElementType.SHAPE_STAR.value,
                            text = "نجمة",
                        ),
                        CanvasElementData(
                            id = "chart1",
                            type = ElementType.CHART_BAR.value,
                            text = "معدل النمو",
                            assetKey = "ر1:40,ر2:90",
                        ),
                    ),
                ),
                SlideData(
                    slideId = "s2",
                    title = "الشريحة الثانية",
                    subtitle = "النتائج",
                    body = "نمو 100%",
                    bgHex = "#0F172A",
                    accentHex = "#FF5A5F",
                ),
            ),
        )

        val bytes = DesignExportEngine.buildPptxArchiveBytes(project)
        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = String(zis.readBytes(), Charsets.UTF_8)
                entry = zis.nextEntry
            }
        }

        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries.containsKey("_rels/.rels"))
        assertTrue(entries.containsKey("ppt/presentation.xml"))
        assertTrue(entries.containsKey("ppt/slides/slide1.xml"))
        assertTrue(entries.containsKey("ppt/slides/slide2.xml"))
        val slide1Xml = entries.getValue("ppt/slides/slide1.xml")
        assertTrue(slide1Xml.contains("prst=\"star5\""))
        assertTrue(slide1Xml.contains("معدل النمو"))
    }

    @Test
    fun buildPptxArchiveBytes_containsSlideTitleInOpenXml() {
        val project = DesignProject(
            title = "عرض كلاسيكي",
            category = ProjectCategory.PRESENTATION.firestoreValue,
            slides = listOf(
                SlideData(slideId = "s1", title = "عنوان", subtitle = "فرعي", body = "محتوى")
            ),
        )
        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(DesignExportEngine.buildPptxArchiveBytes(project))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = String(zis.readBytes(), Charsets.UTF_8)
                entry = zis.nextEntry
            }
        }
        assertTrue(entries.containsKey("ppt/slides/slide1.xml"))
        assertTrue(entries.getValue("ppt/slides/slide1.xml").contains("عنوان"))
    }

    @Test
    fun buildHtmlDocument_posterAndPresentationContainReusableElements() {
        val poster = DesignProject(
            title = "بوستر اختبار",
            category = ProjectCategory.POSTER.firestoreValue,
            elements = listOf(
                CanvasElementData(id = "1", type = ElementType.HEADING.value, text = "إعلان مميز"),
                CanvasElementData(id = "2", type = ElementType.CHART_BAR.value, text = "نمو المبيعات", assetKey = "ر1:40,ر2:85"),
            ),
        )
        val posterHtml = DesignExportEngine.buildHtmlDocument(poster)
        assertTrue(posterHtml.contains("<!DOCTYPE html>"))
        assertTrue(posterHtml.contains("إعلان مميز"))
        assertTrue(posterHtml.contains("نمو المبيعات"))

        val deck = DesignProject(
            title = "عرض HTML",
            category = ProjectCategory.PRESENTATION.firestoreValue,
            slides = listOf(
                SlideData(
                    slideId = "s1",
                    title = "شريحة 1",
                    elements = listOf(
                        CanvasElementData(id = "e1", type = ElementType.ICON.value, text = "صاروخ", assetKey = "rocket")
                    ),
                )
            ),
        )
        val deckHtml = DesignExportEngine.buildHtmlDocument(deck)
        assertTrue(deckHtml.contains("صاروخ"))
    }

    @Test
    fun templatesAndAssetCatalog_coverAllCategoriesAndAssetTypes() {
        val templates = DesignTemplates.allTemplates()
        assertEquals(16, templates.size)
        ProjectCategory.entries.forEach { cat ->
            assertTrue(templates.count { it.category == cat } >= 4)
        }
        assertTrue(ReusableAssetCatalog.icons.isNotEmpty())
        assertEquals(4, ReusableAssetCatalog.images.size)
        assertTrue(ReusableAssetCatalog.shapes.isNotEmpty())
        assertEquals(3, ReusableAssetCatalog.charts.size)
        val barSnippet = ReusableAssetCatalog.toHtmlSnippet(ReusableAssetCatalog.charts[0])
        val pieSnippet = ReusableAssetCatalog.toHtmlSnippet(ReusableAssetCatalog.charts[1])
        val lineSnippet = ReusableAssetCatalog.toHtmlSnippet(ReusableAssetCatalog.charts[2])
        assertTrue(barSnippet.contains("نمو المبيعات"))
        assertTrue(pieSnippet.contains("conic-gradient"))
        assertTrue(lineSnippet.contains("<polyline"))
    }
}
