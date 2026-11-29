package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.DesignProject
import com.google.firebase.Timestamp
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
            val json = projectToJson(project)
            return LocalProjectEntity(
                id = project.id,
                userId = userId,
                title = project.title,
                category = project.category,
                aspectRatio = project.aspectRatio,
                backgroundColorHex = project.backgroundColorHex,
                accentColorHex = project.accentColorHex,
                htmlContent = project.htmlContent,
                projectJson = json,
                createdAt = project.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                updatedAt = project.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                isSynced = false,
                isDirty = true,
            )
        }

        fun toProject(entity: LocalProjectEntity): DesignProject {
            return jsonToProject(entity.projectJson, entity)
        }

        private fun projectToJson(project: DesignProject): String {
            return """{
                "id": "${project.id}",
                "userId": "${project.userId}",
                "title": "${escapeJson(project.title)}",
                "category": "${project.category}",
                "aspectRatio": "${project.aspectRatio}",
                "backgroundColorHex": "${project.backgroundColorHex}",
                "accentColorHex": "${project.accentColorHex}",
                "htmlContent": "${escapeJson(project.htmlContent)}",
                "slides": [${project.slides.map { slideToJson(it) }.joinToString(",")}],
                "elements": [${project.elements.map { elementToJson(it) }.joinToString(",")}],
                "createdAt": ${project.createdAt?.toDate()?.time ?: 0},
                "updatedAt": ${project.updatedAt?.toDate()?.time ?: 0}
            }""".trimIndent()
        }

        private fun jsonToProject(json: String, entity: LocalProjectEntity): DesignProject {
            // Simple parsing fallback - in production use proper JSON library
            return DesignProject(
                id = entity.id,
                userId = entity.userId,
                title = entity.title,
                category = entity.category,
                aspectRatio = entity.aspectRatio,
                backgroundColorHex = entity.backgroundColorHex,
                accentColorHex = entity.accentColorHex,
                htmlContent = entity.htmlContent,
                slides = emptyList(),
                elements = emptyList(),
                createdAt = Timestamp(Date(entity.createdAt)),
                updatedAt = Timestamp(Date(entity.updatedAt)),
            )
        }

        private fun slideToJson(slide: com.example.data.model.SlideData): String {
            return """{"slideId":"${slide.slideId}","title":"${escapeJson(slide.title)}","subtitle":"${escapeJson(slide.subtitle)}","body":"${escapeJson(slide.body)}","layout":"${slide.layout}","bgHex":"${slide.bgHex}","accentHex":"${slide.accentHex}","textColorHex":"${slide.textColorHex}","elements":[]}"""
        }

        private fun elementToJson(el: com.example.data.model.CanvasElementData): String {
            return """{"id":"${el.id}","type":"${el.type}","text":"${escapeJson(el.text)}","assetKey":"${escapeJson(el.assetKey)}","xFraction":${el.xFraction},"yFraction":${el.yFraction},"widthFraction":${el.widthFraction},"heightFraction":${el.heightFraction},"fontSizeSp":${el.fontSizeSp},"colorHex":"${el.colorHex}","bgColorHex":"${el.bgColorHex}","cornerRadiusDp":${el.cornerRadiusDp},"bold":${el.bold},"alignment":"${el.alignment}","opacity":${el.opacity},"rotationDeg":${el.rotationDeg}}"""
        }

        private fun escapeJson(s: String): String {
            return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")
        }
    }
}
