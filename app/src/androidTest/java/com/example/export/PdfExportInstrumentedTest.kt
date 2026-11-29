package com.example.export

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class PdfExportInstrumentedTest {

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun posterPdf_containsValidPdfDocumentHeader() {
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

        assertTrue("PDF must contain a valid header", bytes.size > 500)
        assertTrue(
            "PDF header must start with %PDF-",
            String(bytes.copyOfRange(0, 5), Charsets.US_ASCII).startsWith("%PDF-")
        )
    }

    @Test
    fun presentationPdf_containsValidPdfDocumentHeader() {
        val project = DesignProject(
            title = "عرض PDF",
            category = ProjectCategory.PRESENTATION.firestoreValue,
            slides = listOf(
                SlideData(slideId = "one", title = "الشريحة الأولى", body = "محتوى أول"),
                SlideData(slideId = "two", title = "الشريحة الثانية", body = "محتوى ثان"),
            ),
        )

        val bytes = DesignExportEngine.buildPdfDocumentBytes(context, project)

        assertTrue("PDF must contain a valid header", bytes.size > 500)
        assertTrue(
            "PDF header must start with %PDF-",
            String(bytes.copyOfRange(0, 5), Charsets.US_ASCII).startsWith("%PDF-")
        )
    }
}
