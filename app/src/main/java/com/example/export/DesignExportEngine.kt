package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.CancellationSignal
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.Html
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import com.example.data.templates.ReusableAssetCatalog
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ExportFormat(
    val extension: String,
    val mimeType: String,
    val labelAr: String,
) {
    HTML("html", "text/html", "ملف ويب HTML"),
    PPTX("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation", "عرض PowerPoint (.pptx)"),
    PDF("pdf", "application/pdf", "ملف PDF"),
    PNG("png", "image/png", "صورة عالية الدقة PNG"),
    JPG("jpg", "image/jpeg", "صورة خفيفة JPEG"),
}

object DesignExportEngine {

    private val chartColorsInt = listOf(
        0xFF22D3EE.toInt(),
        0xFFFF5A5F.toInt(),
        0xFFFBBF24.toInt(),
        0xFF10B981.toInt(),
        0xFFA78BFA.toInt(),
    )

    fun safeFileName(project: DesignProject, format: ExportFormat): String {
        val cleaned = project.title
            .trim()
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .ifBlank { "design_project" }
        return "${cleaned}.${format.extension}"
    }

    fun generateExportBytes(context: Context, project: DesignProject, format: ExportFormat): ByteArray {
        return when (format) {
            ExportFormat.HTML -> buildHtmlDocument(project).toByteArray(Charsets.UTF_8)
            ExportFormat.PPTX -> buildPptxArchiveBytes(project)
            ExportFormat.PDF -> buildPdfDocumentBytes(context, project)
            ExportFormat.PNG -> renderPosterBitmapBytes(context, project, Bitmap.CompressFormat.PNG, 100)
            ExportFormat.JPG -> renderPosterBitmapBytes(context, project, Bitmap.CompressFormat.JPEG, 92)
        }
    }

    fun exportToCacheAndShare(
        context: Context,
        project: DesignProject,
        format: ExportFormat,
    ): Intent {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, safeFileName(project, format))
        val bytes = generateExportBytes(context, project, format)
        FileOutputStream(file).use { it.write(bytes) }

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, project.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildHtmlDocument(project: DesignProject): String {
        if (project.categoryEnum == ProjectCategory.HTML_WEB && project.htmlContent.isNotBlank()) {
            return project.htmlContent
        }
        if (project.categoryEnum == ProjectCategory.PRESENTATION) {
            val slidesHtml = project.slides.joinToString("\n") { slide ->
                val widgets = slide.elements.joinToString("\n") { el -> elementToHtmlDiv(el) }
                """
                <section class="slide" style="position:relative;min-height:360px;background:${escapeHtml(slide.bgHex)};color:${escapeHtml(slide.textColorHex)};border-top:6px solid ${escapeHtml(slide.accentHex)};overflow:hidden;">
                  <div class="chip" style="background:${escapeHtml(slide.accentHex)};color:#0f172a;">${escapeHtml(slide.layout)}</div>
                  <h2>${escapeHtml(slide.title)}</h2>
                  <h4>${escapeHtml(slide.subtitle)}</h4>
                  <p>${escapeHtml(slide.body).replace("\n", "<br/>")}</p>
                  $widgets
                </section>
                """.trimIndent()
            }
            return """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>${escapeHtml(project.title)}</title>
<style>
  body { margin:0; padding:24px; background:#0d101d; font-family:system-ui,sans-serif; color:#f8fafc; }
  .slide { max-width:960px; margin:0 auto 24px; padding:48px 36px; border-radius:20px; box-shadow:0 18px 40px rgba(0,0,0,0.35); }
  .chip { display:inline-block; padding:4px 12px; border-radius:99px; font-size:12px; font-weight:700; margin-bottom:16px; }
  h2 { font-size:32px; margin:0 0 12px; }
  h4 { font-size:18px; opacity:0.85; margin:0 0 18px; font-weight:500; }
  p { font-size:16px; line-height:1.8; opacity:0.92; }
</style>
</head>
<body>
$slidesHtml
</body>
</html>"""
        }

        val ratio = project.aspectRatioEnum
        val elementsHtml = project.elements.joinToString("\n") { el -> elementToHtmlDiv(el) }
        return """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>${escapeHtml(project.title)}</title>
<style>
  body { margin:0; min-height:100vh; display:flex; align-items:center; justify-content:center; background:#090b14; font-family:system-ui,sans-serif; padding:16px; }
  .canvas { position:relative; width:min(92vw, 540px); aspect-ratio:${ratio.exportWidthPx}/${ratio.exportHeightPx}; background:${escapeHtml(project.backgroundColorHex)}; border-radius:20px; overflow:hidden; box-shadow:0 24px 60px rgba(0,0,0,0.5); }
</style>
</head>
<body>
  <div class="canvas">
    $elementsHtml
  </div>
</body>
</html>"""
    }

    private fun elementToHtmlDiv(el: CanvasElementData): String {
        val bg = if (el.bgColorHex == "#00000000") "transparent" else el.bgColorHex
        val radius = "${el.cornerRadiusDp.roundToInt()}px"
        val fw = if (el.bold) "700" else "400"
        val ta = when (el.alignment) {
            "START" -> "right"
            "END" -> "left"
            else -> "center"
        }
        val content = when (ElementType.fromString(el.type)) {
            ElementType.CHART_BAR, ElementType.CHART_PIE, ElementType.CHART_LINE -> {
                val pts = ReusableAssetCatalog.parseChartData(el.assetKey)
                val maxV = pts.maxOf { it.value }.coerceAtLeast(1f)
                val bars = pts.joinToString("") { pt ->
                    val pct = ((pt.value / maxV) * 100).roundToInt()
                    """<div style="flex:1;display:flex;flex-direction:column;align-items:center;gap:4px;"><div style="width:100%;height:70px;display:flex;align-items:flex-end;"><div style="width:100%;height:$pct%;background:${escapeHtml(el.colorHex)};border-radius:4px 4px 0 0;"></div></div><span style="font-size:10px;color:#cbd5e1;">${escapeHtml(pt.label)}</span></div>"""
                }
                """<div style="width:100%;height:100%;display:flex;flex-direction:column;justify-content:space-between;padding:8px;"><strong style="font-size:12px;">${escapeHtml(el.text)}</strong><div style="display:flex;gap:6px;align-items:flex-end;">$bars</div></div>"""
            }
            ElementType.ICON -> {
                val label = escapeHtml(el.text.ifBlank { el.assetKey })
                """<svg width="65%" height="65%" viewBox="0 0 24 24" fill="${escapeHtml(el.colorHex)}" aria-label="$label"><title>$label</title><circle cx="12" cy="12" r="10"/></svg>"""
            }
            else -> escapeHtml(el.text)
        }
        val shapeExtra = if (el.type == ElementType.SHAPE_CIRCLE.value || el.type == ElementType.SHAPE_PILL.value) {
            "border-radius:9999px;"
        } else {
            "border-radius:$radius;"
        }
        return """<div style="position:absolute;left:${el.xFraction * 100}%;top:${el.yFraction * 100}%;width:${el.widthFraction * 100}%;height:${el.heightFraction * 100}%;background:$bg;color:${escapeHtml(el.colorHex)};opacity:${el.opacity};font-size:${el.fontSizeSp}px;font-weight:$fw;text-align:$ta;display:flex;align-items:center;justify-content:center;padding:8px;box-sizing:border-box;$shapeExtra">$content</div>"""
    }

    /**
     * Generates a valid Office Open XML (.pptx) presentation archive natively using ZipOutputStream,
     * including slide shapes, icons, and chart bars from slide.elements.
     */
    fun buildPptxArchiveBytes(project: DesignProject): ByteArray {
        val slides = project.slides.ifEmpty {
            listOf(
                SlideData(
                    slideId = "s1",
                    title = project.title.ifBlank { "عرض تقديمي" },
                    subtitle = "تم إنشاؤه بواسطة استوديو التصميم",
                    body = project.elements.joinToString("\n") { it.text }.ifBlank { "شريحة رئيسية" },
                    bgHex = project.backgroundColorHex,
                    accentHex = project.accentColorHex,
                    elements = project.elements,
                )
            )
        }

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            val slideOverrides = slides.indices.joinToString("\n") { idx ->
                val num = idx + 1
                """  <Override PartName="/ppt/slides/slide$num.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>"""
            }

            writeZipEntry(
                zip,
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-officedocument.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>
  <Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"/>
  <Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"/>
  <Override PartName="/ppt/theme/theme1.xml" ContentType="application/vnd.openxmlformats-officedocument.theme+xml"/>
$slideOverrides
</Types>"""
            )

            writeZipEntry(
                zip,
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
</Relationships>"""
            )

            val sldIdLst = slides.indices.joinToString("\n") { idx ->
                val num = idx + 1
                val sldId = 256 + idx
                """    <p:sldId id="$sldId" r:id="rId${num + 1}"/>"""
            }
            writeZipEntry(
                zip,
                "ppt/presentation.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:sldMasterIdLst><p:sldMasterId id="2147483648" r:id="rId1"/></p:sldMasterIdLst>
  <p:sldIdLst>
$sldIdLst
  </p:sldIdLst>
  <p:sldSz cx="12192000" cy="6858000" type="screen16x9"/>
  <p:notesSz cx="6858000" cy="9144000"/>
</p:presentation>"""
            )

            val presRels = slides.indices.joinToString("\n") { idx ->
                val num = idx + 1
                """  <Relationship Id="rId${num + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide$num.xml"/>"""
            }
            writeZipEntry(
                zip,
                "ppt/_rels/presentation.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>
$presRels
</Relationships>"""
            )

            writeZipEntry(
                zip,
                "ppt/slideMasters/slideMaster1.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr></p:spTree></p:cSld>
  <p:clrMap bg1="lt1" tx1="dk1" bg2="lt2" tx2="dk2" accent1="accent1" accent2="accent2" accent3="accent3" accent4="accent4" accent5="accent5" accent6="accent6" hlink="hlink" folHlink="folHlink"/>
  <p:sldLayoutIdLst><p:sldLayoutId id="2147483649" r:id="rId1"/></p:sldLayoutIdLst>
</p:sldMaster>"""
            )
            writeZipEntry(
                zip,
                "ppt/slideMasters/_rels/slideMaster1.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/>
</Relationships>"""
            )
            writeZipEntry(
                zip,
                "ppt/slideLayouts/slideLayout1.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" type="blank" preserve="1">
  <p:cSld name="Blank"><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr></p:spTree></p:cSld>
</p:sldLayout>"""
            )
            writeZipEntry(
                zip,
                "ppt/slideLayouts/_rels/slideLayout1.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="../slideMasters/slideMaster1.xml"/>
</Relationships>"""
            )
            writeZipEntry(
                zip,
                "ppt/theme/theme1.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="Studio Theme">
  <a:themeElements>
    <a:clrScheme name="Studio">
      <a:dk1><a:srgbClr val="0D101D"/></a:dk1><a:lt1><a:srgbClr val="F8FAFC"/></a:lt1>
      <a:dk2><a:srgbClr val="1E293B"/></a:dk2><a:lt2><a:srgbClr val="E2E8F0"/></a:lt2>
      <a:accent1><a:srgbClr val="22D3EE"/></a:accent1><a:accent2><a:srgbClr val="FF5A5F"/></a:accent2>
      <a:accent3><a:srgbClr val="FBBF24"/></a:accent3><a:accent4><a:srgbClr val="10B981"/></a:accent4>
      <a:accent5><a:srgbClr val="A78BFA"/></a:accent5><a:accent6><a:srgbClr val="38BDF8"/></a:accent6>
      <a:hlink><a:srgbClr val="22D3EE"/></a:hlink><a:folHlink><a:srgbClr val="0891B2"/></a:folHlink>
    </a:clrScheme>
    <a:fontScheme name="StudioFont">
      <a:majorFont><a:latin typeface="Calibri"/><a:ea typeface=""/><a:cs typeface="Arial"/></a:majorFont>
      <a:minorFont><a:latin typeface="Calibri"/><a:ea typeface=""/><a:cs typeface="Arial"/></a:minorFont>
    </a:fontScheme>
    <a:fmtScheme name="StudioFmt">
      <a:fillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill><a:solidFill><a:schemeClr val="phClr"/></a:solidFill><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:fillStyleLst>
      <a:lnStyleLst><a:ln w="9525"><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:ln><a:ln w="9525"><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:ln><a:ln w="9525"><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:ln></a:lnStyleLst>
      <a:effectStyleLst><a:effectStyle><a:effectLst/></a:effectStyle><a:effectStyle><a:effectLst/></a:effectStyle><a:effectStyle><a:effectLst/></a:effectStyle></a:effectStyleLst>
      <a:bgFillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill><a:solidFill><a:schemeClr val="phClr"/></a:solidFill><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:bgFillStyleLst>
    </a:fmtScheme>
  </a:themeElements>
</a:theme>"""
            )

            slides.forEachIndexed { index, slide ->
                val num = index + 1
                val bg = cleanHex6(slide.bgHex, "131624")
                val accent = cleanHex6(slide.accentHex, "22D3EE")
                val textHex = cleanHex6(slide.textColorHex, "F8FAFC")

                val bodyParagraphs = slide.body.split("\n").joinToString("\n") { line ->
                    """<a:p><a:pPr algn="r" rtl="1"/><a:r><a:rPr lang="ar-SA" sz="2000" dirty="0"><a:solidFill><a:srgbClr val="$textHex"/></a:solidFill></a:rPr><a:t>${escapeXml(line)}</a:t></a:r></a:p>"""
                }

                var shapeIdCounter = 10
                val extraElementsXml = slide.elements.joinToString("\n") { el ->
                    val x = (el.xFraction.coerceIn(0.0, 0.95) * 12192000).roundToInt()
                    val y = (el.yFraction.coerceIn(0.0, 0.95) * 6858000).roundToInt()
                    val cx = (el.widthFraction.coerceIn(0.05, 1.0) * 12192000).roundToInt()
                    val cy = (el.heightFraction.coerceIn(0.05, 1.0) * 6858000).roundToInt()
                    val fillHex = cleanHex6(
                        if (el.bgColorHex == "#00000000" || el.bgColorHex.isBlank()) el.colorHex else el.bgColorHex,
                        accent
                    )
                    val textColor = cleanHex6(el.colorHex, "FFFFFF")
                    val prst = when (ElementType.fromString(el.type)) {
                        ElementType.SHAPE_CIRCLE -> "ellipse"
                        ElementType.SHAPE_TRIANGLE -> "triangle"
                        ElementType.SHAPE_DIAMOND -> "diamond"
                        ElementType.SHAPE_STAR -> "star5"
                        ElementType.SHAPE_PILL, ElementType.BADGE, ElementType.BUTTON -> "roundRect"
                        else -> "rect"
                    }
                    val label = when (ElementType.fromString(el.type)) {
                        ElementType.CHART_BAR, ElementType.CHART_PIE, ElementType.CHART_LINE ->
                            "${el.text}: ${el.assetKey}"
                        ElementType.ICON -> el.text.ifBlank { el.assetKey }
                        else -> el.text
                    }
                    shapeIdCounter++
                    """
                    <p:sp>
                      <p:nvSpPr><p:cNvPr id="$shapeIdCounter" name="Element$shapeIdCounter"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
                      <p:spPr>
                        <a:xfrm><a:off x="$x" y="$y"/><a:ext cx="$cx" cy="$cy"/></a:xfrm>
                        <a:prstGeom prst="$prst"><a:avLst/></a:prstGeom>
                        <a:solidFill><a:srgbClr val="$fillHex"/></a:solidFill>
                      </p:spPr>
                      <p:txBody>
                        <a:bodyPr wrap="square" rtlCol="0"/>
                        <a:lstStyle/>
                        <a:p><a:pPr algn="ctr" rtl="1"/><a:r><a:rPr lang="ar-SA" sz="1600" dirty="0"><a:solidFill><a:srgbClr val="$textColor"/></a:solidFill></a:rPr><a:t>${escapeXml(label)}</a:t></a:r></a:p>
                      </p:txBody>
                    </p:sp>
                    """.trimIndent()
                }

                val slideXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld>
    <p:bg><p:bgPr><a:solidFill><a:srgbClr val="$bg"/></a:solidFill><a:effectLst/></p:bgPr></p:bg>
    <p:spTree>
      <p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>
      <p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr>
      <p:sp>
        <p:nvSpPr><p:cNvPr id="2" name="AccentBar"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
        <p:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="12192000" cy="140000"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val="$accent"/></a:solidFill></p:spPr>
      </p:sp>
      <p:sp>
        <p:nvSpPr><p:cNvPr id="3" name="TitleBox"/><p:cNvSpPr txBox="1"/><p:nvPr/></p:nvSpPr>
        <p:spPr><a:xfrm><a:off x="762000" y="720000"/><a:ext cx="10668000" cy="1400000"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom><a:noFill/></p:spPr>
        <p:txBody><a:bodyPr wrap="square" rtlCol="0"/><a:lstStyle/><a:p><a:pPr algn="r" rtl="1"/><a:r><a:rPr lang="ar-SA" sz="3800" b="1" dirty="0"><a:solidFill><a:srgbClr val="$accent"/></a:solidFill></a:rPr><a:t>${escapeXml(slide.title)}</a:t></a:r></a:p></p:txBody>
      </p:sp>
      <p:sp>
        <p:nvSpPr><p:cNvPr id="4" name="SubtitleBox"/><p:cNvSpPr txBox="1"/><p:nvPr/></p:nvSpPr>
        <p:spPr><a:xfrm><a:off x="762000" y="2180000"/><a:ext cx="10668000" cy="900000"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom><a:noFill/></p:spPr>
        <p:txBody><a:bodyPr wrap="square" rtlCol="0"/><a:lstStyle/><a:p><a:pPr algn="r" rtl="1"/><a:r><a:rPr lang="ar-SA" sz="2200" b="1" dirty="0"><a:solidFill><a:srgbClr val="$textHex"/></a:solidFill></a:rPr><a:t>${escapeXml(slide.subtitle)}</a:t></a:r></a:p></p:txBody>
      </p:sp>
      <p:sp>
        <p:nvSpPr><p:cNvPr id="5" name="BodyBox"/><p:cNvSpPr txBox="1"/><p:nvPr/></p:nvSpPr>
        <p:spPr><a:xfrm><a:off x="762000" y="3300000"/><a:ext cx="10668000" cy="2900000"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom><a:noFill/></p:spPr>
        <p:txBody><a:bodyPr wrap="square" rtlCol="0"/><a:lstStyle/>$bodyParagraphs</p:txBody>
      </p:sp>
$extraElementsXml
    </p:spTree>
  </p:cSld>
</p:sld>"""
                writeZipEntry(zip, "ppt/slides/slide$num.xml", slideXml)
                writeZipEntry(
                    zip,
                    "ppt/slides/_rels/slide$num.xml.rels",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
</Relationships>"""
                )
            }
        }
        return baos.toByteArray()
    }

    /**
     * يولّد مستند PDF من المشروع باستخدام Android PdfDocument API.
     * يدعم الاتجاه RTL والخطوط العربية المضمّنة.
     */
    fun buildPdfDocumentBytes(context: Context, project: DesignProject): ByteArray {
        val pageWidth = project.aspectRatioEnum.exportWidthPx
        val pageHeight = project.aspectRatioEnum.exportHeightPx
        val document = PdfDocument()
        val output = ByteArrayOutputStream()
        val backgroundColor = parseColorSafe(project.backgroundColorHex, Color.parseColor("#131624"))
        val arabicTypeface = ResourcesCompat.getFont(context, R.font.almarai_regular) ?: Typeface.DEFAULT

        try {
            if (project.categoryEnum == ProjectCategory.PRESENTATION && project.slides.isNotEmpty()) {
                // Every slide is rendered on its own page using page-relative coordinates.
                project.slides.forEachIndexed { index, slide ->
                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                    val page = document.startPage(pageInfo)
                    drawSlideOnCanvas(context, page.canvas, pageWidth, pageHeight, slide, arabicTypeface)
                    document.finishPage(page)
                }
            } else {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = backgroundColor }
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), backgroundPaint)

                if (project.categoryEnum == ProjectCategory.HTML_WEB && project.htmlContent.isNotBlank()) {
                    drawHtmlTextOnPdf(canvas, pageWidth, pageHeight, project.htmlContent, arabicTypeface)
                } else {
                    project.elements.forEach { element ->
                        drawElementOnCanvasForPdf(
                            context, canvas, pageWidth, pageHeight, element, arabicTypeface
                        )
                    }
                }
                document.finishPage(page)
            }

            document.writeTo(output)
            return output.toByteArray()
        } finally {
            document.close()
        }
    }

    private fun drawSlideOnCanvas(
        context: Context,
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        slide: SlideData,
        baseTypeface: Typeface,
    ) {
        val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColorSafe(slide.bgHex, Color.parseColor("#131624"))
        }
        canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), backgroundPaint)

        val margin = canvasWidth * 0.06f
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColorSafe(slide.accentHex, Color.parseColor("#22D3EE"))
        }
        canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight * 0.13f, accentPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColorSafe(slide.textColorHex, Color.parseColor("#F8FAFC"))
            textSize = canvasHeight * 0.055f
            typeface = Typeface.create(baseTypeface, Typeface.BOLD)
        }
        drawPdfTextBlock(
            canvas, slide.title, margin, canvasHeight * 0.19f,
            canvasWidth - margin * 2f, titlePaint, Layout.Alignment.ALIGN_OPPOSITE
        )

        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColorSafe(slide.accentHex, Color.parseColor("#22D3EE"))
            textSize = canvasHeight * 0.034f
            typeface = Typeface.create(baseTypeface, Typeface.NORMAL)
        }
        drawPdfTextBlock(
            canvas, slide.subtitle, margin, canvasHeight * 0.30f,
            canvasWidth - margin * 2f, subtitlePaint, Layout.Alignment.ALIGN_OPPOSITE
        )

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColorSafe(slide.textColorHex, Color.parseColor("#F8FAFC"))
            textSize = canvasHeight * 0.025f
            typeface = Typeface.create(baseTypeface, Typeface.NORMAL)
        }
        drawPdfTextBlock(
            canvas, slide.body, margin, canvasHeight * 0.41f,
            canvasWidth - margin * 2f, bodyPaint, Layout.Alignment.ALIGN_OPPOSITE
        )

        slide.elements.forEach { element ->
            drawElementOnCanvasForPdf(context, canvas, canvasWidth, canvasHeight, element, baseTypeface)
        }
    }

    private fun drawPdfTextBlock(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        width: Float,
        paint: TextPaint,
        alignment: Layout.Alignment,
    ) {
        if (text.isBlank()) return
        val textLayout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.roundToInt().coerceAtLeast(1))
            .setAlignment(alignment)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(left, top)
        textLayout.draw(canvas)
        canvas.restore()
    }

    private fun drawHtmlTextOnPdf(
        canvas: Canvas,
        pageWidth: Int,
        pageHeight: Int,
        html: String,
        baseTypeface: Typeface,
    ) {
        val plainText = Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT)
            .toString()
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
            .ifBlank { "لا يحتوي مستند HTML على نص قابل للتصدير." }
        val margin = (pageWidth * 0.07f).roundToInt()
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = (pageHeight * 0.022f).coerceAtLeast(18f)
            typeface = Typeface.create(baseTypeface, Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder
            .obtain(plainText, 0, plainText.length, textPaint, (pageWidth - margin * 2).coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .build()

        // Keep the HTML text within the PDF page; the HTML source remains available
        // through the dedicated HTML export for the original visual layout.
        val contentTop = (pageHeight * 0.08f).roundToInt()
        val contentHeight = (pageHeight * 0.84f).roundToInt()
        canvas.save()
        canvas.clipRect(
            margin.toFloat(), contentTop.toFloat(),
            (pageWidth - margin).toFloat(), (contentTop + contentHeight).toFloat()
        )
        canvas.translate(margin.toFloat(), contentTop.toFloat())
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawElementOnCanvasForPdf(
        context: Context,
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        el: CanvasElementData,
        baseTypeface: Typeface,
    ) {
        val left = (el.xFraction * canvasWidth).toFloat()
        val top = (el.yFraction * canvasHeight).toFloat()
        val boxW = (el.widthFraction * canvasWidth).toFloat().coerceAtLeast(40f)
        val boxH = (el.heightFraction * canvasHeight).toFloat().coerceAtLeast(30f)
        val rect = RectF(left, top, left + boxW, top + boxH)
        val alphaInt = (el.opacity.coerceIn(0.0, 1.0) * 255).roundToInt()
        val scaleFactor = canvasWidth / 360f

        canvas.save()
        if (el.rotationDeg != 0.0) {
            canvas.rotate(el.rotationDeg.toFloat(), rect.centerX(), rect.centerY())
        }

        when (ElementType.fromString(el.type)) {
            ElementType.SHAPE_CIRCLE -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#22D3EE"))
                    alpha = alphaInt
                }
                canvas.drawOval(rect, p)
            }
            ElementType.SHAPE_PILL -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#FF5A5F"))
                    alpha = alphaInt
                }
                val r = minOf(boxW, boxH) / 2f
                canvas.drawRoundRect(rect, r, r, p)
            }
            ElementType.SHAPE_TRIANGLE -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#FBBF24"))
                    alpha = alphaInt
                }
                val path = Path().apply {
                    moveTo(rect.centerX(), rect.top)
                    lineTo(rect.right, rect.bottom)
                    lineTo(rect.left, rect.bottom)
                    close()
                }
                canvas.drawPath(path, p)
            }
            ElementType.SHAPE_DIAMOND -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#A78BFA"))
                    alpha = alphaInt
                }
                val path = Path().apply {
                    moveTo(rect.centerX(), rect.top)
                    lineTo(rect.right, rect.centerY())
                    lineTo(rect.centerX(), rect.bottom)
                    lineTo(rect.left, rect.centerY())
                    close()
                }
                canvas.drawPath(path, p)
            }
            ElementType.SHAPE_STAR -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#FBBF24"))
                    alpha = alphaInt
                }
                val cx = rect.centerX()
                val cy = rect.centerY()
                val outerR = minOf(boxW, boxH) / 2f
                val innerR = outerR * 0.42f
                val path = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val rad = Math.toRadians((i * 36.0) - 90.0)
                    val px = (cx + r * cos(rad)).toFloat()
                    val py = (cy + r * sin(rad)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                canvas.drawPath(path, p)
            }
            ElementType.ICON -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.colorHex, Color.parseColor("#22D3EE"))
                    alpha = alphaInt
                    style = Paint.Style.STROKE
                    strokeWidth = 6f * scaleFactor
                }
                val r = minOf(boxW, boxH) * 0.36f
                canvas.drawCircle(rect.centerX(), rect.centerY(), r, p)
            }
            ElementType.IMAGE_ART -> {
                val resId = ReusableAssetCatalog.drawableResForKey(el.assetKey)
                val artBitmap = BitmapFactory.decodeResource(context.resources, resId)
                if (artBitmap != null) {
                    val clipPath = Path().apply {
                        val r = (el.cornerRadiusDp * scaleFactor).toFloat()
                        addRoundRect(rect, r, r, Path.Direction.CW)
                    }
                    canvas.clipPath(clipPath)
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = alphaInt }
                    canvas.drawBitmap(artBitmap, null, rect, p)
                    artBitmap.recycle()
                }
            }
            ElementType.CHART_BAR -> {
                drawChartCardBackground(canvas, rect, el, scaleFactor, alphaInt)
                val pts = ReusableAssetCatalog.parseChartData(el.assetKey)
                val maxV = pts.maxOf { it.value }.coerceAtLeast(1f)
                val pad = 16f * scaleFactor
                val titleOffset = if (el.text.isNotBlank()) 24f * scaleFactor else 0f
                val chartRect = RectF(rect.left + pad, rect.top + pad + titleOffset, rect.right - pad, rect.bottom - pad)
                val slotW = chartRect.width() / pts.size.coerceAtLeast(1)
                pts.forEachIndexed { idx, pt ->
                    val barH = (pt.value / maxV) * chartRect.height()
                    val barLeft = chartRect.left + idx * slotW + slotW * 0.18f
                    val barRight = chartRect.left + (idx + 1) * slotW - slotW * 0.18f
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = chartColorsInt[idx % chartColorsInt.size]
                        alpha = alphaInt
                    }
                    canvas.drawRoundRect(
                        RectF(barLeft, chartRect.bottom - barH, barRight, chartRect.bottom),
                        6f * scaleFactor, 6f * scaleFactor, p
                    )
                }
                drawChartTitle(canvas, rect, el, baseTypeface, scaleFactor)
            }
            ElementType.CHART_PIE -> {
                drawChartCardBackground(canvas, rect, el, scaleFactor, alphaInt)
                val pts = ReusableAssetCatalog.parseChartData(el.assetKey)
                val total = pts.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
                val pad = 18f * scaleFactor
                val d = minOf(rect.width(), rect.height()) - pad * 2.5f
                val pieRect = RectF(rect.centerX() - d / 2f, rect.centerY() - d / 2f + 8f * scaleFactor, rect.centerX() + d / 2f, rect.centerY() + d / 2f + 8f * scaleFactor)
                var angle = -90f
                pts.forEachIndexed { idx, pt ->
                    val sweep = (pt.value / total) * 360f
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = chartColorsInt[idx % chartColorsInt.size]
                        alpha = alphaInt
                    }
                    canvas.drawArc(pieRect, angle, sweep, true, p)
                    angle += sweep
                }
                drawChartTitle(canvas, rect, el, baseTypeface, scaleFactor)
            }
            ElementType.CHART_LINE -> {
                drawChartCardBackground(canvas, rect, el, scaleFactor, alphaInt)
                val pts = ReusableAssetCatalog.parseChartData(el.assetKey)
                val maxV = pts.maxOf { it.value }.coerceAtLeast(1f)
                val pad = 18f * scaleFactor
                val chartRect = RectF(rect.left + pad, rect.top + pad + 20f * scaleFactor, rect.right - pad, rect.bottom - pad)
                if (pts.size >= 2) {
                    val step = chartRect.width() / (pts.size - 1)
                    val path = Path()
                    pts.forEachIndexed { i, pt ->
                        val px = chartRect.left + i * step
                        val py = chartRect.bottom - (pt.value / maxV) * chartRect.height()
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = parseColorSafe(el.colorHex, Color.parseColor("#10B981"))
                        style = Paint.Style.STROKE
                        strokeWidth = 4f * scaleFactor
                        strokeCap = Paint.Cap.ROUND
                    }
                    canvas.drawPath(path, stroke)
                }
                drawChartTitle(canvas, rect, el, baseTypeface, scaleFactor)
            }
            else -> {
                val bgColor = parseColorSafe(el.bgColorHex, Color.TRANSPARENT)
                if (bgColor != Color.TRANSPARENT) {
                    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = bgColor
                        alpha = alphaInt
                    }
                    val radiusPx = (el.cornerRadiusDp * scaleFactor).toFloat()
                    canvas.drawRoundRect(rect, radiusPx, radiusPx, bgPaint)
                }

                if (el.text.isNotBlank()) {
                    val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = parseColorSafe(el.colorHex, Color.WHITE)
                        alpha = alphaInt
                        textSize = (el.fontSizeSp * scaleFactor).toFloat()
                        typeface = Typeface.create(baseTypeface, if (el.bold) Typeface.BOLD else Typeface.NORMAL)
                    }
                    val align = when (el.alignment) {
                        "START" -> Layout.Alignment.ALIGN_NORMAL
                        "END" -> Layout.Alignment.ALIGN_OPPOSITE
                        else -> Layout.Alignment.ALIGN_CENTER
                    }
                    val pad = (12f * scaleFactor).roundToInt()
                    val textWidth = (boxW - pad * 2).roundToInt().coerceAtLeast(20)
                    val layout = StaticLayout.Builder
                        .obtain(el.text, 0, el.text.length, textPaint, textWidth)
                        .setAlignment(align)
                        .setIncludePad(false)
                        .build()

                    val dy = top + ((boxH - layout.height) / 2f).coerceAtLeast(pad.toFloat())
                    canvas.translate(left + pad, dy)
                    layout.draw(canvas)
                }
            }
        }
        canvas.restore()
    }

    fun renderPosterBitmapBytes(
        context: Context,
        project: DesignProject,
        compressFormat: Bitmap.CompressFormat,
        quality: Int,
    ): ByteArray {
        val ratio = project.aspectRatioEnum
        val width = ratio.exportWidthPx
        val height = ratio.exportHeightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColorSafe(project.backgroundColorHex, Color.parseColor("#131624"))
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val accentColor = parseColorSafe(project.accentColorHex, Color.parseColor("#22D3EE"))
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                Color.argb(38, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

        val customTypeface = ResourcesCompat.getFont(context, R.font.almarai_regular) ?: Typeface.DEFAULT

        project.elements.forEach { el ->
            drawElementOnCanvas(context, canvas, width, height, el, customTypeface)
        }

        val out = ByteArrayOutputStream()
        bitmap.compress(compressFormat, quality, out)
        bitmap.recycle()
        return out.toByteArray()
    }

    private fun drawElementOnCanvas(
        context: Context,
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        el: CanvasElementData,
        baseTypeface: Typeface,
    ) {
        val left = (el.xFraction * canvasWidth).toFloat()
        val top = (el.yFraction * canvasHeight).toFloat()
        val boxW = (el.widthFraction * canvasWidth).toFloat().coerceAtLeast(40f)
        val boxH = (el.heightFraction * canvasHeight).toFloat().coerceAtLeast(30f)
        val rect = RectF(left, top, left + boxW, top + boxH)
        val alphaInt = (el.opacity.coerceIn(0.0, 1.0) * 255).roundToInt()
        val scaleFactor = canvasWidth / 360f

        canvas.save()
        if (el.rotationDeg != 0.0) {
            canvas.rotate(el.rotationDeg.toFloat(), rect.centerX(), rect.centerY())
        }

        when (ElementType.fromString(el.type)) {
            ElementType.SHAPE_CIRCLE -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#22D3EE"))
                    alpha = alphaInt
                }
                canvas.drawOval(rect, p)
            }
            ElementType.SHAPE_PILL -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#FF5A5F"))
                    alpha = alphaInt
                }
                val r = minOf(boxW, boxH) / 2f
                canvas.drawRoundRect(rect, r, r, p)
            }
            ElementType.SHAPE_TRIANGLE -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#FBBF24"))
                    alpha = alphaInt
                }
                val path = Path().apply {
                    moveTo(rect.centerX(), rect.top)
                    lineTo(rect.right, rect.bottom)
                    lineTo(rect.left, rect.bottom)
                    close()
                }
                canvas.drawPath(path, p)
            }
            ElementType.SHAPE_DIAMOND -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#A78BFA"))
                    alpha = alphaInt
                }
                val path = Path().apply {
                    moveTo(rect.centerX(), rect.top)
                    lineTo(rect.right, rect.centerY())
                    lineTo(rect.centerX(), rect.bottom)
                    lineTo(rect.left, rect.centerY())
                    close()
                }
                canvas.drawPath(path, p)
            }
            ElementType.SHAPE_STAR -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.bgColorHex, Color.parseColor("#FBBF24"))
                    alpha = alphaInt
                }
                val cx = rect.centerX()
                val cy = rect.centerY()
                val outerR = minOf(boxW, boxH) / 2f
                val innerR = outerR * 0.42f
                val path = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val rad = Math.toRadians((i * 36.0) - 90.0)
                    val px = (cx + r * cos(rad)).toFloat()
                    val py = (cy + r * sin(rad)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                canvas.drawPath(path, p)
            }
            ElementType.ICON -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.colorHex, Color.parseColor("#22D3EE"))
                    alpha = alphaInt
                    style = Paint.Style.STROKE
                    strokeWidth = 6f * scaleFactor
                }
                val r = minOf(boxW, boxH) * 0.36f
                canvas.drawCircle(rect.centerX(), rect.centerY(), r, p)
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseColorSafe(el.colorHex, Color.parseColor("#22D3EE"))
                    alpha = (alphaInt * 0.35f).roundToInt()
                }
                canvas.drawCircle(rect.centerX(), rect.centerY(), r * 0.7f, fill)
            }
            ElementType.IMAGE_ART -> {
                val resId = ReusableAssetCatalog.drawableResForKey(el.assetKey)
                val artBitmap = BitmapFactory.decodeResource(context.resources, resId)
                if (artBitmap != null) {
                    val clipPath = Path().apply {
                        val r = (el.cornerRadiusDp * scaleFactor).toFloat()
                        addRoundRect(rect, r, r, Path.Direction.CW)
                    }
                    canvas.clipPath(clipPath)
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = alphaInt }
                    canvas.drawBitmap(artBitmap, null, rect, p)
                    artBitmap.recycle()
                }
            }
            ElementType.CHART_BAR -> {
                drawChartCardBackground(canvas, rect, el, scaleFactor, alphaInt)
                val pts = ReusableAssetCatalog.parseChartData(el.assetKey)
                val maxV = pts.maxOf { it.value }.coerceAtLeast(1f)
                val pad = 16f * scaleFactor
                val titleOffset = if (el.text.isNotBlank()) 24f * scaleFactor else 0f
                val chartRect = RectF(rect.left + pad, rect.top + pad + titleOffset, rect.right - pad, rect.bottom - pad)
                val slotW = chartRect.width() / pts.size.coerceAtLeast(1)
                pts.forEachIndexed { idx, pt ->
                    val barH = (pt.value / maxV) * chartRect.height()
                    val barLeft = chartRect.left + idx * slotW + slotW * 0.18f
                    val barRight = chartRect.left + (idx + 1) * slotW - slotW * 0.18f
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = chartColorsInt[idx % chartColorsInt.size]
                        alpha = alphaInt
                    }
                    canvas.drawRoundRect(
                        RectF(barLeft, chartRect.bottom - barH, barRight, chartRect.bottom),
                        6f * scaleFactor, 6f * scaleFactor, p
                    )
                }
                drawChartTitle(canvas, rect, el, baseTypeface, scaleFactor)
            }
            ElementType.CHART_PIE -> {
                drawChartCardBackground(canvas, rect, el, scaleFactor, alphaInt)
                val pts = ReusableAssetCatalog.parseChartData(el.assetKey)
                val total = pts.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
                val pad = 18f * scaleFactor
                val d = minOf(rect.width(), rect.height()) - pad * 2.5f
                val pieRect = RectF(rect.centerX() - d / 2f, rect.centerY() - d / 2f + 8f * scaleFactor, rect.centerX() + d / 2f, rect.centerY() + d / 2f + 8f * scaleFactor)
                var angle = -90f
                pts.forEachIndexed { idx, pt ->
                    val sweep = (pt.value / total) * 360f
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = chartColorsInt[idx % chartColorsInt.size]
                        alpha = alphaInt
                    }
                    canvas.drawArc(pieRect, angle, sweep, true, p)
                    angle += sweep
                }
                drawChartTitle(canvas, rect, el, baseTypeface, scaleFactor)
            }
            ElementType.CHART_LINE -> {
                drawChartCardBackground(canvas, rect, el, scaleFactor, alphaInt)
                val pts = ReusableAssetCatalog.parseChartData(el.assetKey)
                val maxV = pts.maxOf { it.value }.coerceAtLeast(1f)
                val pad = 18f * scaleFactor
                val chartRect = RectF(rect.left + pad, rect.top + pad + 20f * scaleFactor, rect.right - pad, rect.bottom - pad)
                if (pts.size >= 2) {
                    val step = chartRect.width() / (pts.size - 1)
                    val path = Path()
                    pts.forEachIndexed { i, pt ->
                        val px = chartRect.left + i * step
                        val py = chartRect.bottom - (pt.value / maxV) * chartRect.height()
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = parseColorSafe(el.colorHex, Color.parseColor("#10B981"))
                        style = Paint.Style.STROKE
                        strokeWidth = 4f * scaleFactor
                        strokeCap = Paint.Cap.ROUND
                    }
                    canvas.drawPath(path, stroke)
                }
                drawChartTitle(canvas, rect, el, baseTypeface, scaleFactor)
            }
            else -> {
                val bgColor = parseColorSafe(el.bgColorHex, Color.TRANSPARENT)
                if (bgColor != Color.TRANSPARENT) {
                    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = bgColor
                        alpha = alphaInt
                    }
                    val radiusPx = (el.cornerRadiusDp * scaleFactor).toFloat()
                    canvas.drawRoundRect(rect, radiusPx, radiusPx, bgPaint)
                }

                if (el.text.isNotBlank()) {
                    val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = parseColorSafe(el.colorHex, Color.WHITE)
                        alpha = alphaInt
                        textSize = (el.fontSizeSp * scaleFactor).toFloat()
                        typeface = Typeface.create(baseTypeface, if (el.bold) Typeface.BOLD else Typeface.NORMAL)
                    }
                    val align = when (el.alignment) {
                        "START" -> Layout.Alignment.ALIGN_NORMAL
                        "END" -> Layout.Alignment.ALIGN_OPPOSITE
                        else -> Layout.Alignment.ALIGN_CENTER
                    }
                    val pad = (12f * scaleFactor).roundToInt()
                    val textWidth = (boxW - pad * 2).roundToInt().coerceAtLeast(20)
                    val layout = StaticLayout.Builder
                        .obtain(el.text, 0, el.text.length, textPaint, textWidth)
                        .setAlignment(align)
                        .setIncludePad(false)
                        .build()

                    val dy = top + ((boxH - layout.height) / 2f).coerceAtLeast(pad.toFloat())
                    canvas.translate(left + pad, dy)
                    layout.draw(canvas)
                }
            }
        }
        canvas.restore()
    }

    private fun drawChartCardBackground(canvas: Canvas, rect: RectF, el: CanvasElementData, scaleFactor: Float, alphaInt: Int) {
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColorSafe(el.bgColorHex, Color.parseColor("#181E34"))
            alpha = alphaInt
        }
        val r = (el.cornerRadiusDp * scaleFactor).toFloat()
        canvas.drawRoundRect(rect, r, r, bg)
    }

    private fun drawChartTitle(canvas: Canvas, rect: RectF, el: CanvasElementData, baseTypeface: Typeface, scaleFactor: Float) {
        if (el.text.isBlank()) return
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f * scaleFactor
            typeface = Typeface.create(baseTypeface, Typeface.BOLD)
        }
        canvas.drawText(el.text, rect.left + 14f * scaleFactor, rect.top + 22f * scaleFactor, tp)
    }

    private fun writeZipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun cleanHex6(hex: String, fallback: String): String {
        val cleaned = hex.removePrefix("#").trim()
        return when {
            cleaned.length == 6 -> cleaned.uppercase()
            cleaned.length == 8 -> cleaned.substring(2, 8).uppercase()
            else -> fallback
        }
    }

    private fun parseColorSafe(hex: String, fallback: Int): Int {
        return try {
            if (hex.isBlank()) fallback else Color.parseColor(hex)
        } catch (_: Exception) {
            fallback
        }
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private fun escapeHtml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
