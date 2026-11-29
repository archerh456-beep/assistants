package com.example.export

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PdfExportTest {

    @Test
    fun posterPdf_containsValidPdfDocumentHeader() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val project = DesignProject(
            title = "بوستر PDF",
            category = ProjectCategory.POSTER.firestoreValue,
            elements = listOf(
                CanvasElementData(
                    id = "heading",
                    type = "HEADING",
                    text = "اختبار تصدير PDF",
                    xFraction = 0.1,
                    yFraction = 0.2,
                )
            ),
        )

        val bytes = DesignExportEngine.buildPdfDocumentBytes(context, project)

        assertTrue(bytes.size > 500)
        assertTrue(String(bytes.copyOfRange(0, 5), Charsets.US_ASCII).startsWith("%PDF-"))
    }

    @Test
    fun presentationPdf_containsValidPdfDocumentHeader() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val project = DesignProject(
            title = "عرض PDF",
            category = ProjectCategory.PRESENTATION.firestoreValue,
            slides = listOf(
                SlideData(slideId = "one", title = "الشريحة الأولى", body = "محتوى أول"),
                SlideData(slideId = "two", title = "الشريحة الثانية", body = "محتوى ثان"),
            ),
        )

        val bytes = DesignExportEngine.buildPdfDocumentBytes(context, project)

        assertTrue(bytes.size > 500)
        assertTrue(String(bytes.copyOfRange(0, 5), Charsets.US_ASCII).startsWith("%PDF-"))
    }
}
