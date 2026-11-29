package com.example.data.local

import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalProjectEntityRoundTripTest {

    @Test
    fun localSerialization_preservesProjectElementsAndSlideContents() {
        val project = DesignProject(
            id = "project-123",
            userId = "user-456",
            title = "عرض \"التصميم\"\nنسخة ثانية",
            category = ProjectCategory.PRESENTATION.firestoreValue,
            slides = listOf(
                SlideData(
                    slideId = "slide-1",
                    title = "العنوان",
                    subtitle = "العنوان الفرعي",
                    body = "النص\nالتفصيلي",
                    elements = listOf(
                        CanvasElementData(
                            id = "slide-element",
                            type = "CHART_BAR",
                            text = "المبيعات",
                            assetKey = "يناير:30,فبراير:60",
                            xFraction = 0.2,
                        )
                    ),
                )
            ),
            elements = listOf(
                CanvasElementData(
                    id = "canvas-element",
                    type = "HEADING",
                    text = "عنوان البوستر",
                    assetKey = "cover",
                    xFraction = 0.14,
                    bold = false,
                )
            ),
        )

        val stored = LocalProjectEntity.fromProject(project, project.userId)
        val restored = LocalProjectEntity.toProject(stored)

        assertEquals(project.id, restored.id)
        assertEquals(project.userId, restored.userId)
        assertEquals(project.title, restored.title)
        assertEquals(1, restored.slides.size)
        assertEquals("النص\nالتفصيلي", restored.slides.single().body)
        assertEquals("slide-element", restored.slides.single().elements.single().id)
        assertEquals("يناير:30,فبراير:60", restored.slides.single().elements.single().assetKey)
        assertEquals(1, restored.elements.size)
        assertEquals("canvas-element", restored.elements.single().id)
        assertEquals("عنوان البوستر", restored.elements.single().text)
        assertTrue(stored.createdAt > 0L)
        assertTrue(stored.updatedAt > 0L)
    }
}
