package com.example.ai

import android.content.Context
import com.google.firebase.ai.FirebaseAI
import com.google.firebase.ai.FirebaseAI.GenerationConfig.Builder
import com.google.firebase.ai.FirebaseAI.GenerationConfig.Companion.responseMimeType
import com.google.firebase.ai.FirebaseAI.GenerationConfig.Companion.temperature
import com.google.firebase.ai.FirebaseAI.GenerationConfig.Companion.topP
import com.google.firebase.ai.FirebaseAI.GenerationConfig.Companion.maxOutputTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AiDesignRequest(
    val prompt: String,
    val category: String,
    val aspectRatio: String,
    val colorScheme: String? = null,
)

data class AiDesignResult(
    val htmlContent: String,
    val cssContent: String,
    val description: String,
    val elements: List<AiElement>,
)

data class AiElement(
    val type: String,
    val text: String,
    val xFraction: Double,
    val yFraction: Double,
    val widthFraction: Double,
    val heightFraction: Double,
    val colorHex: String,
    val bgColorHex: String,
)

class AiDesignService(private val context: Context) {

    private val firebaseAI by lazy {
        FirebaseAI.getInstance()
    }

    private val generativeModel by lazy {
        firebaseAI.generativeModel {
            modelName = "gemini-2.0-flash-exp"
        }
    }

    suspend fun generateDesign(request: AiDesignRequest): AiDesignResult = withContext(Dispatchers.IO) {
        val prompt = buildDesignPrompt(request)
        val response = generativeModel.generateContent(prompt).await()
        val text = response.text ?: ""
        parseAiResponse(text, request)
    }

    private fun buildDesignPrompt(request: AiDesignRequest): String = """
        أنت مصمم مواقع وتطبيقات محترف باللغة العربية (RTL).
        صمّم تصميم "${request.category}" بنسب "${request.aspectRatio}" بناءً على الوصف التالي:
        "${request.prompt}"
        ${request.colorScheme?.let { "نظام الألوان: $it" } ?: ""}

        أعيد النتيجة بصيغة JSON فقط كما يلي:
        {
          "htmlContent": "<html>...</html>",
          "cssContent": "body { ... }",
          "description": "وصف موجز للتصميم",
          "elements": [
            {"type": "HEADING", "text": "عنوان", "xFraction": 0.1, "yFraction": 0.2, "widthFraction": 0.8, "heightFraction": 0.15, "colorHex": "#FFFFFF", "bgColorHex": "#00000000"}
          ]
        }

        تأكد أن جميع النصوص عربية والاتجاه RTL. لا تضيف أي شرح خارج JSON.
    """.trimIndent()

    private fun parseAiResponse(text: String, request: AiDesignRequest): AiDesignResult {
        // استخراج JSON من الاستجابة (قد تحتوي على markdown code blocks)
        val jsonText = extractJson(text)
        return try {
            val json = org.json.JSONObject(jsonText)
            val html = json.optString("htmlContent", "")
            val css = json.optString("cssContent", "")
            val desc = json.optString("description", "تصميم تم توليده بواسطة الذكاء الاصطناعي")
            val elementsJson = json.optJSONArray("elements")
            val elements = if (elementsJson != null) {
                (0 until elementsJson.length()).mapNotNull { i ->
                    val el = elementsJson.optJSONObject(i) ?: return@mapNotNull null
                    AiElement(
                        type = el.optString("type", "HEADING"),
                        text = el.optString("text", ""),
                        xFraction = el.optDouble("xFraction", 0.1),
                        yFraction = el.optDouble("yFraction", 0.2),
                        widthFraction = el.optDouble("widthFraction", 0.8),
                        heightFraction = el.optDouble("heightFraction", 0.15),
                        colorHex = el.optString("colorHex", "#FFFFFF"),
                        bgColorHex = el.optString("bgColorHex", "#00000000"),
                    )
                }
            } else emptyList()
            AiDesignResult(html, css, desc, elements)
        } catch (e: Exception) {
            AiDesignResult(
                htmlContent = buildFallbackHtml(request),
                cssContent = "",
                description = "تصميم افتراضي (فشل تحليل استجابة الذكاء الاصطناعي)",
                elements = emptyList(),
            )
        }
    }

    private fun extractJson(text: String): String {
        var cleaned = text.trim()
        // إزالة markdown code blocks
        cleaned = cleaned.replace(Regex("```json\\n?", RegexOption.IGNORE_CASE), "")
        cleaned = cleaned.replace(Regex("```\\n?", RegexOption.IGNORE_CASE), "")
        cleaned = cleaned.trim()
        // إيجاد أول { وآخر }
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        return if (start != -1 && end != -1 && end > start) {
            cleaned.substring(start, end + 1)
        } else cleaned
    }

    private fun buildFallbackHtml(request: AiDesignRequest): String = """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>${request.prompt}</title>
<style>
  body { margin: 0; font-family: 'Cairo', system-ui, sans-serif; background: #0F172A; color: #F8FAFC; padding: 24px; }
  .container { max-width: 960px; margin: 0 auto; text-align: center; padding: 48px 24px; }
  h1 { font-size: 36px; color: #22D3EE; margin-bottom: 16px; }
  p { color: #CBD5E1; font-size: 18px; line-height: 1.7; }
</style>
</head>
<body>
<div class="container">
  <h1>${request.prompt}</h1>
  <p>تصميم تم إنشاؤه بواسطة استوديو التصميم - الذكاء الاصطناعي</p>
</div>
</body>
</html>"""
}
