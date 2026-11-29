package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.SlideData
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

@Entity(tableName = "local_projects")
data class LocalProjectEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val category: String,
    val aspectRatio: String,
    val backgroundColorHex: String,
    val accentColorHex: String,
    val htmlContent: String,
    @ColumnInfo(name = "project_json") val projectJson: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = false,
    val isDirty: Boolean = true,
) {
    companion object {
        fun fromProject(project: DesignProject, userId: String): LocalProjectEntity {
            val now = System.currentTimeMillis()
            return LocalProjectEntity(
                id = project.id,
                userId = userId,
                title = project.title,
                category = project.category,
                aspectRatio = project.aspectRatio,
                backgroundColorHex = project.backgroundColorHex,
                accentColorHex = project.accentColorHex,
                htmlContent = project.htmlContent,
                projectJson = projectToJson(project),
                createdAt = project.createdAt?.toDate()?.time ?: now,
                updatedAt = project.updatedAt?.toDate()?.time ?: now,
                isSynced = false,
                isDirty = true,
            )
        }

        fun toProject(entity: LocalProjectEntity): DesignProject =
            jsonToProject(entity.projectJson, entity)

        private fun projectToJson(project: DesignProject): String {
            val root = JSONObject()
                .put("id", project.id)
                .put("userId", project.userId)
                .put("title", project.title)
                .put("category", project.category)
                .put("aspectRatio", project.aspectRatio)
                .put("backgroundColorHex", project.backgroundColorHex)
                .put("accentColorHex", project.accentColorHex)
                .put("htmlContent", project.htmlContent)

            val slides = JSONArray()
            project.slides.forEach { slides.put(slideToJson(it)) }
            root.put("slides", slides)

            val elements = JSONArray()
            project.elements.forEach { elements.put(elementToJson(it)) }
            root.put("elements", elements)

            root.put("createdAt", project.createdAt?.toDate()?.time ?: JSONObject.NULL)
            root.put("updatedAt", project.updatedAt?.toDate()?.time ?: JSONObject.NULL)
            return root.toString()
        }

        private fun jsonToProject(json: String, entity: LocalProjectEntity): DesignProject {
            return try {
                val root = JSONObject(json)
                DesignProject(
                    id = root.optString("id", entity.id).ifBlank { entity.id },
                    userId = root.optString("userId", entity.userId).ifBlank { entity.userId },
                    title = root.optString("title", entity.title),
                    category = root.optString("category", entity.category),
                    aspectRatio = root.optString("aspectRatio", entity.aspectRatio),
                    backgroundColorHex = root.optString("backgroundColorHex", entity.backgroundColorHex),
                    accentColorHex = root.optString("accentColorHex", entity.accentColorHex),
                    htmlContent = root.optString("htmlContent", entity.htmlContent),
                    slides = parseSlides(root.optJSONArray("slides")),
                    elements = parseElements(root.optJSONArray("elements")),
                    createdAt = Timestamp(Date(entity.createdAt)),
                    updatedAt = Timestamp(Date(entity.updatedAt)),
                )
            } catch (_: Exception) {
                // Preserve the project's basic fields if a legacy/corrupt JSON payload is encountered.
                DesignProject(
                    id = entity.id,
                    userId = entity.userId,
                    title = entity.title,
                    category = entity.category,
                    aspectRatio = entity.aspectRatio,
                    backgroundColorHex = entity.backgroundColorHex,
                    accentColorHex = entity.accentColorHex,
                    htmlContent = entity.htmlContent,
                    createdAt = Timestamp(Date(entity.createdAt)),
                    updatedAt = Timestamp(Date(entity.updatedAt)),
                )
            }
        }

        private fun parseSlides(array: JSONArray?): List<SlideData> {
            if (array == null) return emptyList()
            return (0 until array.length()).mapNotNull { index ->
                val slide = array.optJSONObject(index) ?: return@mapNotNull null
                SlideData(
                    slideId = slide.optString("slideId"),
                    title = slide.optString("title"),
                    subtitle = slide.optString("subtitle"),
                    body = slide.optString("body"),
                    layout = slide.optString("layout", "COVER"),
                    bgHex = slide.optString("bgHex", "#131624"),
                    accentHex = slide.optString("accentHex", "#22D3EE"),
                    textColorHex = slide.optString("textColorHex", "#F8FAFC"),
                    elements = parseElements(slide.optJSONArray("elements")),
                )
            }
        }

        private fun parseElements(array: JSONArray?): List<CanvasElementData> {
            if (array == null) return emptyList()
            return (0 until array.length()).mapNotNull { index ->
                val element = array.optJSONObject(index) ?: return@mapNotNull null
                CanvasElementData(
                    id = element.optString("id"),
                    type = element.optString("type", "HEADING"),
                    text = element.optString("text"),
                    assetKey = element.optString("assetKey"),
                    xFraction = element.optDouble("xFraction", 0.08),
                    yFraction = element.optDouble("yFraction", 0.12),
                    widthFraction = element.optDouble("widthFraction", 0.84),
                    heightFraction = element.optDouble("heightFraction", 0.14),
                    fontSizeSp = element.optDouble("fontSizeSp", 26.0),
                    colorHex = element.optString("colorHex", "#FFFFFF"),
                    bgColorHex = element.optString("bgColorHex", "#00000000"),
                    cornerRadiusDp = element.optDouble("cornerRadiusDp", 14.0),
                    bold = element.optBoolean("bold", true),
                    alignment = element.optString("alignment", "CENTER"),
                    opacity = element.optDouble("opacity", 1.0),
                    rotationDeg = element.optDouble("rotationDeg", 0.0),
                )
            }
        }

        private fun slideToJson(slide: SlideData): JSONObject {
            val elements = JSONArray()
            slide.elements.forEach { elements.put(elementToJson(it)) }
            return JSONObject()
                .put("slideId", slide.slideId)
                .put("title", slide.title)
                .put("subtitle", slide.subtitle)
                .put("body", slide.body)
                .put("layout", slide.layout)
                .put("bgHex", slide.bgHex)
                .put("accentHex", slide.accentHex)
                .put("textColorHex", slide.textColorHex)
                .put("elements", elements)
        }

        private fun elementToJson(element: CanvasElementData): JSONObject =
            JSONObject()
                .put("id", element.id)
                .put("type", element.type)
                .put("text", element.text)
                .put("assetKey", element.assetKey)
                .put("xFraction", element.xFraction)
                .put("yFraction", element.yFraction)
                .put("widthFraction", element.widthFraction)
                .put("heightFraction", element.heightFraction)
                .put("fontSizeSp", element.fontSizeSp)
                .put("colorHex", element.colorHex)
                .put("bgColorHex", element.bgColorHex)
                .put("cornerRadiusDp", element.cornerRadiusDp)
                .put("bold", element.bold)
                .put("alignment", element.alignment)
                .put("opacity", element.opacity)
                .put("rotationDeg", element.rotationDeg)
    }
}
