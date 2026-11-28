package com.example.data.templates

import com.example.data.model.CanvasAspectRatio
import com.example.data.model.CanvasElementData
import com.example.data.model.DesignProject
import com.example.data.model.ElementType
import com.example.data.model.ProjectCategory
import com.example.data.model.SlideData
import com.example.data.model.SlideLayoutType
import java.util.UUID

data class DesignTemplate(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val styleLabelAr: String,
    val purposeLabelAr: String,
    val category: ProjectCategory,
    val accentHex: String,
    val bgHex: String,
    val buildProject: () -> DesignProject,
)

object DesignTemplates {

    fun allTemplates(): List<DesignTemplate> = listOf(
        // ==================== HTML / WEBSITES (4 styles & purposes) ====================
        DesignTemplate(
            id = "tpl_html_saas",
            nameAr = "موقع شركة تقنية حديث (SaaS)",
            descriptionAr = "صفحة هبوط متجاوبة مع مزايا وباقات أسعار وأزرار تفاعلية",
            styleLabelAr = "عصري داكن",
            purposeLabelAr = "تقنية وأعمال",
            category = ProjectCategory.HTML_WEB,
            accentHex = "#22D3EE",
            bgHex = "#0F172A",
            buildProject = {
                DesignProject(
                    title = "موقع شركة تقنية",
                    category = ProjectCategory.HTML_WEB.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#0F172A",
                    accentColorHex = "#22D3EE",
                    htmlContent = buildSaaSHtmlTemplate(
                        brand = "أفق كلاود",
                        headline = "ابنِ حضورك الرقمي بسرعة فائقة",
                        subheadline = "منصة متكاملة لإطلاق مواقع الويب والتطبيقات السحابية بأحدث التقنيات.",
                        ctaText = "ابدأ تجربتك المجانية",
                        bgHex = "#0F172A",
                        accentHex = "#22D3EE",
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_html_portfolio",
            nameAr = "معرض أعمال إبداعي (Portfolio)",
            descriptionAr = "موقع شخصي أنيق لاستعراض المشاريع والمهارات والتواصل",
            styleLabelAr = "بسيط أنيق",
            purposeLabelAr = "شخصي / إبداعي",
            category = ProjectCategory.HTML_WEB,
            accentHex = "#FF5A5F",
            bgHex = "#18181B",
            buildProject = {
                DesignProject(
                    title = "معرض أعمالي",
                    category = ProjectCategory.HTML_WEB.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#18181B",
                    accentColorHex = "#FF5A5F",
                    htmlContent = buildPortfolioHtmlTemplate(
                        name = "استوديو الإبداع",
                        role = "تصميم الهويات البصرية وتجربة المستخدم",
                        bio = "نصنع تجارب بصرية ومواقع إلكترونية تلهم جمهورك وتحقق أهدافك.",
                        bgHex = "#18181B",
                        accentHex = "#FF5A5F",
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_html_ecommerce",
            nameAr = "متجر إطلاق منتج فاخر (E-Commerce)",
            descriptionAr = "واجهة متجر لعرض منتج مميز مع المواصفات وتقييمات العملاء",
            styleLabelAr = "فاخر ذهبي",
            purposeLabelAr = "تجارة إلكترونية",
            category = ProjectCategory.HTML_WEB,
            accentHex = "#FBBF24",
            bgHex = "#12131A",
            buildProject = {
                DesignProject(
                    title = "متجر إطلاق المنتج",
                    category = ProjectCategory.HTML_WEB.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#12131A",
                    accentColorHex = "#FBBF24",
                    htmlContent = buildEcommerceHtmlTemplate("#12131A", "#FBBF24"),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_html_event",
            nameAr = "صفحة مؤتمر وفعالية (Event Hub)",
            descriptionAr = "موقع متكامل لجدول الجلسات والمتحدثين وحجز التذاكر",
            styleLabelAr = "تفاعلي حيوي",
            purposeLabelAr = "مؤتمرات وفعاليات",
            category = ProjectCategory.HTML_WEB,
            accentHex = "#10B981",
            bgHex = "#0B1D1B",
            buildProject = {
                DesignProject(
                    title = "قمة الابتكار 2026",
                    category = ProjectCategory.HTML_WEB.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#0B1D1B",
                    accentColorHex = "#10B981",
                    htmlContent = buildEventHtmlTemplate("#0B1D1B", "#10B981"),
                )
            },
        ),

        // ==================== PRESENTATIONS PPT / PPTX (4 styles & purposes) ====================
        DesignTemplate(
            id = "tpl_pptx_pitch",
            nameAr = "عرض خطة عمل واستثمار (Pitch Deck)",
            descriptionAr = "5 شرائح احترافية مع رسوم بيانية وأيقونات جاهزة للتصدير PPTX",
            styleLabelAr = "شركات احترافي",
            purposeLabelAr = "أعمال واستثمار",
            category = ProjectCategory.PRESENTATION,
            accentHex = "#22D3EE",
            bgHex = "#131624",
            buildProject = {
                DesignProject(
                    title = "عرض خطة المشروع",
                    category = ProjectCategory.PRESENTATION.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#131624",
                    accentColorHex = "#22D3EE",
                    slides = listOf(
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "استراتيجية النمو الرقمي 2026",
                            subtitle = "خطة العمل والتوسع في الأسواق الإقليمية",
                            body = "إعداد فريق التصميم والتطوير",
                            layout = SlideLayoutType.COVER.value,
                            bgHex = "#131624",
                            accentHex = "#22D3EE",
                            elements = listOf(
                                CanvasElementData(
                                    id = UUID.randomUUID().toString(),
                                    type = ElementType.ICON.value,
                                    assetKey = "rocket",
                                    xFraction = 0.06,
                                    yFraction = 0.14,
                                    widthFraction = 0.14,
                                    heightFraction = 0.20,
                                    colorHex = "#22D3EE",
                                ),
                            ),
                        ),
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "التحدي والفرصة السوقية",
                            subtitle = "لماذا الآن هو الوقت المثالي للانطلاق؟",
                            body = "• ارتفاع الطلب على الحلول الرقمية بنسبة 68%\n• حاجة الشركات لهوية بصرية موحدة\n• توسع التجارة الإلكترونية في المنطقة",
                            layout = SlideLayoutType.BULLETS.value,
                            bgHex = "#171C30",
                            accentHex = "#FF5A5F",
                            elements = listOf(
                                CanvasElementData(
                                    id = UUID.randomUUID().toString(),
                                    type = ElementType.CHART_BAR.value,
                                    text = "نمو الطلب السنوي",
                                    assetKey = "2023:35,2024:54,2025:76,2026:98",
                                    xFraction = 0.56,
                                    yFraction = 0.34,
                                    widthFraction = 0.38,
                                    heightFraction = 0.48,
                                    colorHex = "#FF5A5F",
                                    bgColorHex = "#1F2640",
                                ),
                            ),
                        ),
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "+240%",
                            subtitle = "معدل نمو العائد المتوقع",
                            body = "بفضل توحيد قنوات التصميم والتسويق الرقمي.",
                            layout = SlideLayoutType.STAT_HIGHLIGHT.value,
                            bgHex = "#0F2937",
                            accentHex = "#FBBF24",
                            elements = listOf(
                                CanvasElementData(
                                    id = UUID.randomUUID().toString(),
                                    type = ElementType.ICON.value,
                                    assetKey = "trophy",
                                    xFraction = 0.43,
                                    yFraction = 0.10,
                                    widthFraction = 0.14,
                                    heightFraction = 0.18,
                                    colorHex = "#FBBF24",
                                ),
                            ),
                        ),
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "توزيع الميزانية والخطوات القادمة",
                            subtitle = "خارطة الطريق للربع الأول",
                            body = "تطوير المنصة • الحملة التسويقية • شراكات استراتيجية",
                            layout = SlideLayoutType.TWO_COLUMN.value,
                            bgHex = "#131624",
                            accentHex = "#10B981",
                            elements = listOf(
                                CanvasElementData(
                                    id = UUID.randomUUID().toString(),
                                    type = ElementType.CHART_PIE.value,
                                    text = "توزيع الاستثمار",
                                    assetKey = "تطوير:45,تسويق:35,عمليات:20",
                                    xFraction = 0.54,
                                    yFraction = 0.32,
                                    widthFraction = 0.40,
                                    heightFraction = 0.52,
                                    colorHex = "#10B981",
                                    bgColorHex = "#1B2138",
                                ),
                            ),
                        ),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_pptx_analytics",
            nameAr = "تقرير الأداء والمؤشرات الربع سنوي",
            descriptionAr = "شرائح تحليلية بمخططات أعمدة وخطوط بيانية جاهزة للتعديل",
            styleLabelAr = "تحليلي دقيق",
            purposeLabelAr = "تقارير وبيانات",
            category = ProjectCategory.PRESENTATION,
            accentHex = "#10B981",
            bgHex = "#0E1726",
            buildProject = {
                DesignProject(
                    title = "تقرير الأداء الربع سنوي",
                    category = ProjectCategory.PRESENTATION.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#0E1726",
                    accentColorHex = "#10B981",
                    slides = listOf(
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "تقرير النتائج والمؤشرات KPI",
                            subtitle = "ملخص الأداء للربع الثالث 2026",
                            body = "تحليل الإيرادات واكتساب العملاء الجدد",
                            layout = SlideLayoutType.COVER.value,
                            bgHex = "#0E1726",
                            accentHex = "#10B981",
                        ),
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "تطور المبيعات الشهرية",
                            subtitle = "مقارنة الأداء خلال 4 أشهر",
                            body = "تحقيق أعلى نمو في شهر أبريل بنسبة 88%",
                            layout = SlideLayoutType.BULLETS.value,
                            bgHex = "#131F33",
                            accentHex = "#22D3EE",
                            elements = listOf(
                                CanvasElementData(
                                    id = UUID.randomUUID().toString(),
                                    type = ElementType.CHART_LINE.value,
                                    text = "منحنى المبيعات",
                                    assetKey = "يناير:30,فبراير:48,مارس:65,أبريل:92",
                                    xFraction = 0.48,
                                    yFraction = 0.30,
                                    widthFraction = 0.46,
                                    heightFraction = 0.56,
                                    colorHex = "#22D3EE",
                                    bgColorHex = "#0F172A",
                                ),
                            ),
                        ),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_pptx_launch",
            nameAr = "عرض إطلاق منتج إبداعي",
            descriptionAr = "شرائح ملهمة لاستعراض المنتج والقيمة المضافة",
            styleLabelAr = "جريء نابض",
            purposeLabelAr = "تسويق ومنتجات",
            category = ProjectCategory.PRESENTATION,
            accentHex = "#FBBF24",
            bgHex = "#1E1B2E",
            buildProject = {
                DesignProject(
                    title = "إطلاق المنتج الجديد",
                    category = ProjectCategory.PRESENTATION.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#1E1B2E",
                    accentColorHex = "#FBBF24",
                    slides = listOf(
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "الجيل الجديد من التصميم الذكي",
                            subtitle = "سرعة • دقة • إبداع بلا حدود",
                            body = "العرض الرسمي لإطلاق الإصدار الأول",
                            layout = SlideLayoutType.COVER.value,
                            bgHex = "#1E1B2E",
                            accentHex = "#FBBF24",
                        ),
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "«التصميم الرائع هو الجسر بين الفكرة والنجاح»",
                            subtitle = "فريق استوديو التصميم",
                            body = "نشكركم على المتابعة — تواصلوا معنا للبدء",
                            layout = SlideLayoutType.QUOTE.value,
                            bgHex = "#161426",
                            accentHex = "#FF5A5F",
                        ),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_pptx_edu",
            nameAr = "عرض ورشة عمل وتعليم",
            descriptionAr = "قالب واضح ومرتب للمحاضرات والدورات التدريبية",
            styleLabelAr = "تعليمي واضح",
            purposeLabelAr = "تعليم وتدريب",
            category = ProjectCategory.PRESENTATION,
            accentHex = "#A78BFA",
            bgHex = "#181B2C",
            buildProject = {
                DesignProject(
                    title = "ورشة مهارات المستقبل",
                    category = ProjectCategory.PRESENTATION.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#181B2C",
                    accentColorHex = "#A78BFA",
                    slides = listOf(
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "ورشة تصميم تجربة المستخدم",
                            subtitle = "من الفكرة الأولية إلى المنتج النهائي",
                            body = "المدرب: فريق الأكاديمية الرقمية",
                            layout = SlideLayoutType.COVER.value,
                            bgHex = "#181B2C",
                            accentHex = "#A78BFA",
                            elements = listOf(
                                CanvasElementData(
                                    id = UUID.randomUUID().toString(),
                                    type = ElementType.ICON.value,
                                    assetKey = "bulb",
                                    xFraction = 0.06,
                                    yFraction = 0.12,
                                    widthFraction = 0.14,
                                    heightFraction = 0.20,
                                    colorHex = "#FBBF24",
                                ),
                            ),
                        ),
                        SlideData(
                            slideId = UUID.randomUUID().toString(),
                            title = "أهداف الورشة التدريبية",
                            subtitle = "ما الذي ستتقنه بنهاية اليوم؟",
                            body = "• فهم احتياجات المستخدم وبناء الشخصيات\n• تصميم النماذج التفاعلية السريعة\n• اختبار قابلية الاستخدام وتحسين الواجهة",
                            layout = SlideLayoutType.BULLETS.value,
                            bgHex = "#1F233A",
                            accentHex = "#22D3EE",
                        ),
                    ),
                )
            },
        ),

        // ==================== POSTERS (4 styles & purposes) ====================
        DesignTemplate(
            id = "tpl_poster_event",
            nameAr = "بوستر مؤتمر تقني (Tech Neon)",
            descriptionAr = "تصميم بوستر عمودي 3:4 بأيقونات وأشكال هندسية مضيئة",
            styleLabelAr = "نيون تقني",
            purposeLabelAr = "مؤتمرات وفعاليات",
            category = ProjectCategory.POSTER,
            accentHex = "#22D3EE",
            bgHex = "#11162B",
            buildProject = {
                DesignProject(
                    title = "بوستر ملتقى الإبداع",
                    category = ProjectCategory.POSTER.firestoreValue,
                    aspectRatio = CanvasAspectRatio.PORTRAIT_3_4.firestoreValue,
                    backgroundColorHex = "#11162B",
                    accentColorHex = "#22D3EE",
                    elements = listOf(
                        CanvasElementData("e_art", ElementType.SHAPE_CIRCLE.value, "", xFraction = 0.56, yFraction = 0.04, widthFraction = 0.55, heightFraction = 0.41, bgColorHex = "#22D3EE", opacity = 0.22),
                        CanvasElementData("e_art2", ElementType.SHAPE_DIAMOND.value, "", xFraction = -0.10, yFraction = 0.55, widthFraction = 0.36, heightFraction = 0.28, bgColorHex = "#FF5A5F", opacity = 0.24),
                        CanvasElementData("e_ico", ElementType.ICON.value, "", assetKey = "rocket", xFraction = 0.40, yFraction = 0.07, widthFraction = 0.20, heightFraction = 0.13, colorHex = "#22D3EE"),
                        CanvasElementData("e_badge", ElementType.BADGE.value, "25 نوفمبر • الرياض", xFraction = 0.22, yFraction = 0.21, widthFraction = 0.56, heightFraction = 0.07, fontSizeSp = 15.0, colorHex = "#0B1120", bgColorHex = "#22D3EE", cornerRadiusDp = 24.0),
                        CanvasElementData("e_title", ElementType.HEADING.value, "ملتقى التصميم الرقمي", xFraction = 0.08, yFraction = 0.32, widthFraction = 0.84, heightFraction = 0.18, fontSizeSp = 33.0, colorHex = "#FFFFFF"),
                        CanvasElementData("e_sub", ElementType.SUBHEADING.value, "ورش عمل في تصميم الويب والهوية البصرية والعروض الاحترافية", xFraction = 0.10, yFraction = 0.52, widthFraction = 0.80, heightFraction = 0.15, fontSizeSp = 17.0, colorHex = "#CBD5E1", bold = false),
                        CanvasElementData("e_cta", ElementType.BUTTON.value, "احجز مقعدك مجاناً", xFraction = 0.18, yFraction = 0.78, widthFraction = 0.64, heightFraction = 0.10, fontSizeSp = 18.0, colorHex = "#FFFFFF", bgColorHex = "#FF5A5F", cornerRadiusDp = 18.0),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_poster_bauhaus",
            nameAr = "بوستر معرض فني (Bauhaus)",
            descriptionAr = "لوحة فنية حديثة بألوان دافئة ومجسمات هندسية",
            styleLabelAr = "باوهاوس فني",
            purposeLabelAr = "معارض وثقافة",
            category = ProjectCategory.POSTER,
            accentHex = "#FBBF24",
            bgHex = "#1E293B",
            buildProject = {
                DesignProject(
                    title = "معرض الفن الحديث",
                    category = ProjectCategory.POSTER.firestoreValue,
                    aspectRatio = CanvasAspectRatio.PORTRAIT_3_4.firestoreValue,
                    backgroundColorHex = "#1E293B",
                    accentColorHex = "#FBBF24",
                    elements = listOf(
                        CanvasElementData("bh_bg", ElementType.IMAGE_ART.value, "", assetKey = "bauhaus", xFraction = 0.06, yFraction = 0.05, widthFraction = 0.88, heightFraction = 0.44, cornerRadiusDp = 22.0, opacity = 0.94),
                        CanvasElementData("bh_badge", ElementType.BADGE.value, "الدعوة عامة", xFraction = 0.30, yFraction = 0.53, widthFraction = 0.40, heightFraction = 0.07, fontSizeSp = 14.0, colorHex = "#1E293B", bgColorHex = "#FBBF24", cornerRadiusDp = 20.0),
                        CanvasElementData("bh_title", ElementType.HEADING.value, "أسبوع الفنون البصرية", xFraction = 0.08, yFraction = 0.62, widthFraction = 0.84, heightFraction = 0.15, fontSizeSp = 30.0, colorHex = "#F8FAFC"),
                        CanvasElementData("bh_body", ElementType.BODY.value, "جاليري المدينة • يومياً من 5 مساءً إلى 10 ليلاً", xFraction = 0.10, yFraction = 0.82, widthFraction = 0.80, heightFraction = 0.10, fontSizeSp = 15.0, colorHex = "#94A3B8", bold = false),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_poster_course",
            nameAr = "بوستر دورة تدريبية وتأهيلية",
            descriptionAr = "تصميم تعليمي منظم لإعلان الدورات والأكاديميات",
            styleLabelAr = "أكاديمي منظم",
            purposeLabelAr = "تعليم ودورات",
            category = ProjectCategory.POSTER,
            accentHex = "#A78BFA",
            bgHex = "#17142B",
            buildProject = {
                DesignProject(
                    title = "بوستر دبلوم التصميم",
                    category = ProjectCategory.POSTER.firestoreValue,
                    aspectRatio = CanvasAspectRatio.PORTRAIT_3_4.firestoreValue,
                    backgroundColorHex = "#17142B",
                    accentColorHex = "#A78BFA",
                    elements = listOf(
                        CanvasElementData("cr_img", ElementType.IMAGE_ART.value, "", assetKey = "tech", xFraction = 0.06, yFraction = 0.05, widthFraction = 0.88, heightFraction = 0.28, cornerRadiusDp = 18.0, opacity = 0.85),
                        CanvasElementData("cr_badge", ElementType.BADGE.value, "شهادة معتمدة • عن بُعد", xFraction = 0.18, yFraction = 0.36, widthFraction = 0.64, heightFraction = 0.07, fontSizeSp = 14.0, colorHex = "#0F172A", bgColorHex = "#22D3EE", cornerRadiusDp = 24.0),
                        CanvasElementData("cr_h", ElementType.HEADING.value, "دبلوم الجرافيك والويب", xFraction = 0.08, yFraction = 0.46, widthFraction = 0.84, heightFraction = 0.15, fontSizeSp = 30.0, colorHex = "#FFFFFF"),
                        CanvasElementData("cr_b", ElementType.BODY.value, "40 ساعة تدريبية عملية • تطبيقات حقيقية • متابعة مباشرة", xFraction = 0.10, yFraction = 0.63, widthFraction = 0.80, heightFraction = 0.12, fontSizeSp = 16.0, colorHex = "#CBD5E1", bold = false),
                        CanvasElementData("cr_btn", ElementType.BUTTON.value, "سجل في الدفعة الجديدة", xFraction = 0.16, yFraction = 0.80, widthFraction = 0.68, heightFraction = 0.10, fontSizeSp = 17.0, colorHex = "#FFFFFF", bgColorHex = "#A78BFA", cornerRadiusDp = 18.0),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_poster_festival",
            nameAr = "بوستر مهرجان وفعالية ترفيهية",
            descriptionAr = "ألوان جريئة ونجوم زخرفية للفعاليات الشبابية والرياضية",
            styleLabelAr = "جريء احتفالي",
            purposeLabelAr = "ترفيه ومهرجانات",
            category = ProjectCategory.POSTER,
            accentHex = "#FF5A5F",
            bgHex = "#2D1226",
            buildProject = {
                DesignProject(
                    title = "مهرجان الصيف الكبير",
                    category = ProjectCategory.POSTER.firestoreValue,
                    aspectRatio = CanvasAspectRatio.PORTRAIT_3_4.firestoreValue,
                    backgroundColorHex = "#2D1226",
                    accentColorHex = "#FF5A5F",
                    elements = listOf(
                        CanvasElementData("fs_star1", ElementType.SHAPE_STAR.value, "", xFraction = 0.08, yFraction = 0.08, widthFraction = 0.22, heightFraction = 0.16, bgColorHex = "#FBBF24", opacity = 0.90),
                        CanvasElementData("fs_star2", ElementType.SHAPE_STAR.value, "", xFraction = 0.72, yFraction = 0.12, widthFraction = 0.18, heightFraction = 0.13, bgColorHex = "#22D3EE", opacity = 0.85),
                        CanvasElementData("fs_h", ElementType.HEADING.value, "ليالي الصيف", xFraction = 0.08, yFraction = 0.30, widthFraction = 0.84, heightFraction = 0.18, fontSizeSp = 38.0, colorHex = "#FBBF24"),
                        CanvasElementData("fs_sub", ElementType.SUBHEADING.value, "عروض حية • مسابقات • ألعاب ضوئية", xFraction = 0.10, yFraction = 0.50, widthFraction = 0.80, heightFraction = 0.14, fontSizeSp = 19.0, colorHex = "#FFFFFF"),
                        CanvasElementData("fs_btn", ElementType.BUTTON.value, "احصل على تذكرتك", xFraction = 0.18, yFraction = 0.76, widthFraction = 0.64, heightFraction = 0.10, fontSizeSp = 18.0, colorHex = "#FFFFFF", bgColorHex = "#FF5A5F", cornerRadiusDp = 24.0),
                    ),
                )
            },
        ),

        // ==================== ADS (4 styles & purposes) ====================
        DesignTemplate(
            id = "tpl_ad_square",
            nameAr = "إعلان تخفيضات سوشيال ميديا (1:1)",
            descriptionAr = "تصميم إعلان مربع عالي التباين لزيادة المبيعات",
            styleLabelAr = "تجاري جريء",
            purposeLabelAr = "عروض وتخفيضات",
            category = ProjectCategory.AD,
            accentHex = "#FF5A5F",
            bgHex = "#161124",
            buildProject = {
                DesignProject(
                    title = "إعلان عرض خاص",
                    category = ProjectCategory.AD.firestoreValue,
                    aspectRatio = CanvasAspectRatio.SQUARE_1_1.firestoreValue,
                    backgroundColorHex = "#161124",
                    accentColorHex = "#FF5A5F",
                    elements = listOf(
                        CanvasElementData("ad_shape", ElementType.SHAPE_RECT.value, "", xFraction = 0.06, yFraction = 0.06, widthFraction = 0.88, heightFraction = 0.88, bgColorHex = "#211938", cornerRadiusDp = 28.0, opacity = 0.88),
                        CanvasElementData("ad_badge", ElementType.BADGE.value, "عرض لفترة محدودة", xFraction = 0.24, yFraction = 0.13, widthFraction = 0.52, heightFraction = 0.09, fontSizeSp = 15.0, colorHex = "#161124", bgColorHex = "#FBBF24", cornerRadiusDp = 20.0),
                        CanvasElementData("ad_title", ElementType.HEADING.value, "خصم 50%", xFraction = 0.10, yFraction = 0.28, widthFraction = 0.80, heightFraction = 0.20, fontSizeSp = 44.0, colorHex = "#FF5A5F"),
                        CanvasElementData("ad_sub", ElementType.SUBHEADING.value, "على جميع باقات التصميم والبرمجة هذا الأسبوع", xFraction = 0.12, yFraction = 0.50, widthFraction = 0.76, heightFraction = 0.16, fontSizeSp = 19.0, colorHex = "#F8FAFC"),
                        CanvasElementData("ad_btn", ElementType.BUTTON.value, "اطلب العرض الآن", xFraction = 0.20, yFraction = 0.74, widthFraction = 0.60, heightFraction = 0.12, fontSizeSp = 18.0, colorHex = "#FFFFFF", bgColorHex = "#22D3EE", cornerRadiusDp = 22.0),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_ad_story",
            nameAr = "إعلان ستوري تفاعلي (9:16)",
            descriptionAr = "إعلان عمودي لقصص إنستغرام وسناب شات وتيك توك",
            styleLabelAr = "ستوري حيوي",
            purposeLabelAr = "سوشيال ستوري",
            category = ProjectCategory.AD,
            accentHex = "#10B981",
            bgHex = "#0B1D1B",
            buildProject = {
                DesignProject(
                    title = "إعلان ستوري تفاعلي",
                    category = ProjectCategory.AD.firestoreValue,
                    aspectRatio = CanvasAspectRatio.STORY_9_16.firestoreValue,
                    backgroundColorHex = "#0B1D1B",
                    accentColorHex = "#10B981",
                    elements = listOf(
                        CanvasElementData("st_circle", ElementType.SHAPE_CIRCLE.value, "", xFraction = 0.15, yFraction = 0.09, widthFraction = 0.70, heightFraction = 0.39, bgColorHex = "#10B981", opacity = 0.18),
                        CanvasElementData("st_badge", ElementType.BADGE.value, "وصل حديثاً", xFraction = 0.28, yFraction = 0.16, widthFraction = 0.44, heightFraction = 0.06, fontSizeSp = 15.0, colorHex = "#052E24", bgColorHex = "#10B981", cornerRadiusDp = 24.0),
                        CanvasElementData("st_head", ElementType.HEADING.value, "تشكيلة الصيف الذكية", xFraction = 0.08, yFraction = 0.28, widthFraction = 0.84, heightFraction = 0.16, fontSizeSp = 36.0, colorHex = "#FFFFFF"),
                        CanvasElementData("st_body", ElementType.BODY.value, "جودة استثنائية وتوصيل مجاني لجميع الطلبات خلال 24 ساعة.", xFraction = 0.12, yFraction = 0.50, widthFraction = 0.76, heightFraction = 0.14, fontSizeSp = 18.0, colorHex = "#A7F3D0", bold = false),
                        CanvasElementData("st_btn", ElementType.BUTTON.value, "تسوق الآن ↑", xFraction = 0.18, yFraction = 0.80, widthFraction = 0.64, heightFraction = 0.08, fontSizeSp = 19.0, colorHex = "#052E24", bgColorHex = "#FBBF24", cornerRadiusDp = 28.0),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_ad_luxury",
            nameAr = "إعلان منتج فاخر على منصة (1:1)",
            descriptionAr = "خلفية استوديو فاخرة لإعلانات العطور والساعات والأجهزة",
            styleLabelAr = "فاخر ذهبي",
            purposeLabelAr = "منتجات فاخرة",
            category = ProjectCategory.AD,
            accentHex = "#FBBF24",
            bgHex = "#121318",
            buildProject = {
                DesignProject(
                    title = "إعلان منتج فاخر",
                    category = ProjectCategory.AD.firestoreValue,
                    aspectRatio = CanvasAspectRatio.SQUARE_1_1.firestoreValue,
                    backgroundColorHex = "#121318",
                    accentColorHex = "#FBBF24",
                    elements = listOf(
                        CanvasElementData("lx_img", ElementType.IMAGE_ART.value, "", assetKey = "product", xFraction = 0.06, yFraction = 0.06, widthFraction = 0.88, heightFraction = 0.88, cornerRadiusDp = 24.0, opacity = 0.85),
                        CanvasElementData("lx_badge", ElementType.BADGE.value, "إصدار حصري", xFraction = 0.30, yFraction = 0.12, widthFraction = 0.40, heightFraction = 0.08, fontSizeSp = 14.0, colorHex = "#121318", bgColorHex = "#FBBF24", cornerRadiusDp = 20.0),
                        CanvasElementData("lx_head", ElementType.HEADING.value, "فخامة التفاصيل", xFraction = 0.10, yFraction = 0.24, widthFraction = 0.80, heightFraction = 0.16, fontSizeSp = 34.0, colorHex = "#FFFFFF"),
                        CanvasElementData("lx_btn", ElementType.BUTTON.value, "اكتشف المجموعة", xFraction = 0.24, yFraction = 0.78, widthFraction = 0.52, heightFraction = 0.10, fontSizeSp = 16.0, colorHex = "#121318", bgColorHex = "#FBBF24", cornerRadiusDp = 22.0),
                    ),
                )
            },
        ),
        DesignTemplate(
            id = "tpl_ad_banner",
            nameAr = "بانر إعلاني للمواقع (16:9)",
            descriptionAr = "بانر عريض لحملات الويب ويوتيوب مع مؤشر نمو",
            styleLabelAr = "رقمي حديث",
            purposeLabelAr = "إعلانات المواقع",
            category = ProjectCategory.AD,
            accentHex = "#22D3EE",
            bgHex = "#0F172A",
            buildProject = {
                DesignProject(
                    title = "بانر إعلاني عريض",
                    category = ProjectCategory.AD.firestoreValue,
                    aspectRatio = CanvasAspectRatio.WIDESCREEN_16_9.firestoreValue,
                    backgroundColorHex = "#0F172A",
                    accentColorHex = "#22D3EE",
                    elements = listOf(
                        CanvasElementData("bn_ico", ElementType.ICON.value, "", assetKey = "chart", xFraction = 0.08, yFraction = 0.20, widthFraction = 0.14, heightFraction = 0.24, colorHex = "#22D3EE"),
                        CanvasElementData("bn_head", ElementType.HEADING.value, "ضاعف مبيعات متجرك هذا الشهر", xFraction = 0.24, yFraction = 0.18, widthFraction = 0.68, heightFraction = 0.26, fontSizeSp = 28.0, colorHex = "#FFFFFF"),
                        CanvasElementData("bn_sub", ElementType.BODY.value, "أدوات تسويق وتحليلات ذكية متكاملة في لوحة واحدة", xFraction = 0.24, yFraction = 0.46, widthFraction = 0.68, heightFraction = 0.18, fontSizeSp = 16.0, colorHex = "#94A3B8", bold = false),
                        CanvasElementData("bn_btn", ElementType.BUTTON.value, "ابدأ مجاناً", xFraction = 0.36, yFraction = 0.70, widthFraction = 0.28, heightFraction = 0.16, fontSizeSp = 16.0, colorHex = "#0F172A", bgColorHex = "#22D3EE", cornerRadiusDp = 16.0),
                    ),
                )
            },
        ),
    )

    fun buildSaaSHtmlTemplate(
        brand: String,
        headline: String,
        subheadline: String,
        ctaText: String,
        bgHex: String,
        accentHex: String,
    ): String = """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$brand</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body { font-family: system-ui, -apple-system, sans-serif; background: $bgHex; color: #f8fafc; line-height: 1.7; }
    .container { max-width: 1080px; margin: 0 auto; padding: 24px; }
    nav { display: flex; justify-content: space-between; align-items: center; padding: 16px 0; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .logo { font-size: 22px; font-weight: 800; color: $accentHex; }
    .nav-btn { background: $accentHex; color: #0f172a; padding: 10px 20px; border-radius: 12px; text-decoration: none; font-weight: 700; font-size: 14px; }
    .hero { text-align: center; padding: 64px 16px; background: radial-gradient(circle at top, rgba(34,211,238,0.18), transparent 60%); border-radius: 24px; margin-top: 24px; }
    .badge { display: inline-block; padding: 6px 16px; border-radius: 99px; background: rgba(255,255,255,0.08); color: $accentHex; font-size: 13px; font-weight: 700; margin-bottom: 18px; }
    h1 { font-size: clamp(28px, 5vw, 48px); font-weight: 800; margin-bottom: 16px; }
    .sub { color: #94a3b8; max-width: 640px; margin: 0 auto 28px; font-size: 17px; }
    .cta { display: inline-block; background: $accentHex; color: #0f172a; padding: 14px 32px; border-radius: 14px; font-weight: 800; text-decoration: none; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(230px, 1fr)); gap: 18px; margin-top: 40px; }
    .card { background: rgba(255,255,255,0.04); border: 1px solid rgba(255,255,255,0.08); border-radius: 18px; padding: 22px; }
    .card h3 { color: $accentHex; margin-bottom: 8px; font-size: 18px; }
    .card p { color: #cbd5e1; font-size: 14px; }
    footer { text-align: center; padding: 36px 0 12px; color: #64748b; font-size: 13px; }
  </style>
</head>
<body>
  <div class="container">
    <nav><div class="logo">$brand</div><a class="nav-btn" href="#start">$ctaText</a></nav>
    <section class="hero">
      <div class="badge">منصة تصميم وتطوير متكاملة</div>
      <h1>$headline</h1>
      <p class="sub">$subheadline</p>
      <a id="start" class="cta" href="#features">$ctaText</a>
    </section>
    <section id="features" class="grid">
      <div class="card"><h3>سرعة فائقة</h3><p>أداء عالٍ وتحميل فوري للصفحات على جميع الأجهزة الذكية.</p></div>
      <div class="card"><h3>تصميم متجاوب</h3><p>توافق مثالي مع الجوال والتابلت والشاشات العريضة.</p></div>
      <div class="card"><h3>تصدير مباشر</h3><p>ملف HTML5 نظيف وجاهز للنشر الفوري على أي استضافة.</p></div>
    </section>
    <footer>© 2026 $brand — تم التصميم بواسطة استوديو التصميم</footer>
  </div>
</body>
</html>"""

    fun buildPortfolioHtmlTemplate(
        name: String,
        role: String,
        bio: String,
        bgHex: String,
        accentHex: String,
    ): String = """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$name</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body { font-family: system-ui, sans-serif; background: $bgHex; color: #fafafa; padding: 28px; }
    .wrap { max-width: 960px; margin: 0 auto; }
    .header { padding: 44px 28px; border-radius: 24px; background: linear-gradient(135deg, rgba(255,90,95,0.22), rgba(255,255,255,0.03)); border: 1px solid rgba(255,255,255,0.1); }
    .tag { color: $accentHex; font-weight: 700; font-size: 14px; margin-bottom: 10px; }
    h1 { font-size: 36px; margin-bottom: 12px; }
    p { color: #a1a1aa; font-size: 16px; line-height: 1.7; }
    .projects { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-top: 28px; }
    .work { background: #27272a; border-radius: 18px; padding: 20px; border-top: 3px solid $accentHex; }
    .work h3 { margin-bottom: 8px; font-size: 17px; }
  </style>
</head>
<body>
  <div class="wrap">
    <header class="header"><div class="tag">$role</div><h1>$name</h1><p>$bio</p></header>
    <section class="projects">
      <div class="work"><h3>مشروع الهوية البصرية</h3><p>بناء نظام ألوان وشعار متكامل لعلامة تجارية رائدة.</p></div>
      <div class="work"><h3>واجهة تطبيق ويب</h3><p>تصميم لوحة تحكم عصرية وتجربة مستخدم سلسة.</p></div>
      <div class="work"><h3>حملة إعلانية متكاملة</h3><p>بوسترات وإعلانات سوشيال ميديا عالية التحويل.</p></div>
    </section>
  </div>
</body>
</html>"""

    private fun buildEcommerceHtmlTemplate(bgHex: String, accentHex: String): String = """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>متجر النخبة</title>
  <style>
    body { margin:0; font-family:system-ui,sans-serif; background:$bgHex; color:#f8fafc; padding:24px; }
    .wrap { max-width:980px; margin:0 auto; }
    .hero { display:grid; grid-template-columns:repeat(auto-fit,minmax(280px,1fr)); gap:24px; align-items:center; background:#1c1e26; padding:32px; border-radius:24px; border:1px solid rgba(251,191,36,0.3); }
    .price { font-size:32px; font-weight:800; color:$accentHex; margin:12px 0; }
    .btn { display:inline-block; background:$accentHex; color:#12131a; padding:14px 28px; border-radius:14px; font-weight:800; text-decoration:none; }
    .specs { display:grid; grid-template-columns:repeat(auto-fit,minmax(200px,1fr)); gap:14px; margin-top:24px; }
    .spec { background:rgba(255,255,255,0.04); padding:18px; border-radius:16px; }
  </style>
</head>
<body>
  <div class="wrap">
    <section class="hero">
      <div>
        <span style="color:$accentHex;font-weight:700;">إصدار 2026 الحصري</span>
        <h1 style="font-size:34px;margin:8px 0;">سماعة ألترا الصوتية الذكية</h1>
        <p style="color:#94a3b8;">عزل ضوضاء نشط، بطارية تدوم 48 ساعة، وتصميم معدني فاخر.</p>
        <div class="price">699 ر.س</div>
        <a class="btn" href="#">أضف إلى السلة الآن</a>
      </div>
      <div style="height:220px;border-radius:18px;background:radial-gradient(circle,rgba(251,191,36,0.35),#12131a);display:flex;align-items:center;justify-content:center;border:1px solid rgba(251,191,36,0.25);">
        <strong style="color:$accentHex;font-size:20px;">صورة المنتج المميزة</strong>
      </div>
    </section>
    <section class="specs">
      <div class="spec"><h4>شحن سريع</h4><p>10 دقائق تمنحك 6 ساعات تشغيل.</p></div>
      <div class="spec"><h4>ضمان سنتين</h4><p>استبدال فوري وخدمة عملاء 24/7.</p></div>
      <div class="spec"><h4>توصيل مجاني</h4><p>شحن سريع لجميع المدن خلال 24 ساعة.</p></div>
    </section>
  </div>
</body>
</html>"""

    private fun buildEventHtmlTemplate(bgHex: String, accentHex: String): String = """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>قمة الابتكار 2026</title>
  <style>
    body { margin:0; font-family:system-ui,sans-serif; background:$bgHex; color:#ecfdf5; padding:24px; }
    .wrap { max-width:960px; margin:0 auto; }
    .banner { padding:48px 28px; border-radius:24px; background:linear-gradient(135deg,rgba(16,185,129,0.25),rgba(11,29,27,0.9)); border:1px solid rgba(16,185,129,0.4); text-align:center; }
    .agenda { margin-top:28px; display:grid; gap:12px; }
    .slot { background:rgba(255,255,255,0.05); padding:18px; border-radius:14px; border-right:4px solid $accentHex; }
  </style>
</head>
<body>
  <div class="wrap">
    <header class="banner">
      <div style="color:$accentHex;font-weight:700;margin-bottom:8px;">18 ديسمبر 2026 • مركز المؤتمرات</div>
      <h1 style="font-size:36px;margin:0 0 12px;">قمة التصميم والتقنية</h1>
      <p style="color:#a7f3d0;margin-bottom:22px;">يوم كامل من الكلمات الملهمة وورش العمل التطبيقية.</p>
      <a href="#" style="background:$accentHex;color:#052e24;padding:12px 28px;border-radius:12px;font-weight:800;text-decoration:none;">احجز تذكرتك الآن</a>
    </header>
    <section class="agenda">
      <div class="slot"><strong>10:00 ص</strong> — الجلسة الافتتاحية: مستقبل الويب والواجهات التفاعلية</div>
      <div class="slot"><strong>01:30 م</strong> — ورشة عملية: بناء العروض والهويات البصرية</div>
      <div class="slot"><strong>04:00 م</strong> — جلسة حوارية وتكريم المشاريع الفائزة</div>
    </section>
  </div>
</body>
</html>"""
}
