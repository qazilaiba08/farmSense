package com.example.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.AiExplanationState
import com.example.data.AppLanguage
import com.example.data.WeeklyPlan
import java.text.SimpleDateFormat
import java.util.Locale

object PlanFormatter {

    fun formatShortDate(dateIso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(dateIso) ?: return dateIso
            SimpleDateFormat("EEE, d MMM", Locale.US).format(date)
        } catch (_: Exception) {
            dateIso
        }
    }

    fun formatShortWeekday(dateIso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(dateIso) ?: return dateIso
            SimpleDateFormat("EEE", Locale.US).format(date)
        } catch (_: Exception) {
            dateIso.takeLast(2)
        }
    }

    fun buildWhatsAppText(
        plan: WeeklyPlan,
        language: AppLanguage,
        aiState: AiExplanationState,
    ): String = buildString {
        if (language == AppLanguage.URDU) {
            appendLine("🌾 *FarmSense — ہفتہ وار زرعی منصوبہ*")
            appendLine("📍 جگہ: ${plan.place.displayLabel()}")
            appendLine("🌱 فصل: ${plan.crop.nameUr} (${plan.growthStage.labelUr} · ${plan.daysAfterSowing} دن)")
            appendLine("💧 آبپاشی: ${plan.irrigationType.labelUr}")
            if (plan.isSampleData) {
                appendLine("🧪 نمونہ ڈیٹا (ٹیسٹ کے لیے)")
            }
            appendLine()
            val aiText = when (aiState) {
                is AiExplanationState.Success -> aiState.text
                is AiExplanationState.Streaming -> aiState.text
                else -> null
            }
            if (!aiText.isNullOrBlank()) {
                appendLine("✨ *آسان خلاصہ:*")
                appendLine(aiText)
                appendLine()
            }
            appendLine("📅 *دن بہ دن کام اور وجہ:*")
            plan.days.forEach { day ->
                val w = day.weather
                appendLine()
                appendLine("• *${formatShortDate(day.dateIso)}* (${fmt1(w.tempMinC)}–${fmt1(w.tempMaxC)}°C | بارش ${fmt1(w.precipitationMm)} mm | ہوا ${fmt1(w.windSpeedMaxKmh)} km/h)")
                day.actions.forEach { action ->
                    appendLine("  - ${action.titleUr}: ${action.reasonUr}")
                }
            }
            appendLine()
            appendLine("⚠️ *اہم نوٹ:* یہ صرف رہنمائی ہے، ضمانت نہیں۔ کسی بھی بیماری یا کیڑے کی صورت میں مقامی محکمہ زراعت کے افسر سے مشورہ کریں۔")
        } else {
            appendLine("🌾 *FarmSense — Weekly Action Plan*")
            appendLine("📍 Place: ${plan.place.displayLabel()}")
            appendLine("🌱 Crop: ${plan.crop.nameEn} (${plan.growthStage.labelEn}, ${plan.daysAfterSowing} days after sowing)")
            appendLine("💧 Irrigation: ${plan.irrigationType.labelEn}")
            if (plan.isSampleData) {
                appendLine("🧪 Sample test scenario data")
            }
            appendLine()
            val aiText = when (aiState) {
                is AiExplanationState.Success -> aiState.text
                is AiExplanationState.Streaming -> aiState.text
                else -> null
            }
            if (!aiText.isNullOrBlank()) {
                appendLine("✨ *Simple Summary:*")
                appendLine(aiText)
                appendLine()
            }
            appendLine("📅 *Day-by-Day Plan:*")
            plan.days.forEach { day ->
                val w = day.weather
                appendLine()
                appendLine("• *${formatShortDate(day.dateIso)}* (${fmt1(w.tempMinC)}–${fmt1(w.tempMaxC)}°C | Rain ${fmt1(w.precipitationMm)} mm | Wind ${fmt1(w.windSpeedMaxKmh)} km/h)")
                day.actions.forEach { action ->
                    appendLine("  - ${action.titleEn}: ${action.reasonEn}")
                }
            }
            appendLine()
            appendLine("⚠️ *Guidance Only:* This plan is guidance, not a guarantee. Always check your soil first. For pests or disease products, consult your local agriculture officer.")
        }
    }

    fun shareOnWhatsApp(context: Context, text: String) {
        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(whatsappIntent)
        } catch (_: ActivityNotFoundException) {
            val businessIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
                setPackage("com.whatsapp.w4b")
            }
            try {
                context.startActivity(businessIntent)
            } catch (_: ActivityNotFoundException) {
                val chooser = Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    },
                    "Share FarmSense Plan",
                )
                context.startActivity(chooser)
            }
        }
    }

    fun printWeeklyPlan(
        context: Context,
        plan: WeeklyPlan,
        language: AppLanguage,
        aiState: AiExplanationState,
    ) {
        val dir = if (language.isRtl) "rtl" else "ltr"
        val aiText = when (aiState) {
            is AiExplanationState.Success -> aiState.text
            is AiExplanationState.Streaming -> aiState.text
            else -> null
        }

        val rowsHtml = plan.days.joinToString("\n") { day ->
            val w = day.weather
            val actionsHtml = day.actions.joinToString("") { a ->
                val color = when (a.severity.name) {
                    "ALERT" -> "#B93822"
                    "CAUTION" -> "#B86B14"
                    "SAFE" -> "#1B5E3A"
                    else -> "#1E5C8A"
                }
                """<div style="margin:6px 0;padding:6px 8px;border-left:3px solid $color;background:#F8F6F0;">
                    <strong style="color:$color;">${escapeHtml(a.title(language))}</strong><br/>
                    <span style="font-size:12px;color:#333;">${escapeHtml(a.reason(language))}</span>
                </div>"""
            }
            """
            <div style="border:1px solid #DDD7CA;border-radius:8px;padding:12px;margin-bottom:10px;page-break-inside:avoid;">
              <div style="display:flex;justify-content:space-between;align-items:baseline;border-bottom:1px solid #EEE9DE;padding-bottom:6px;margin-bottom:6px;">
                <strong style="font-size:15px;color:#1B5E3A;">${escapeHtml(formatShortDate(day.dateIso))}</strong>
                <span style="font-size:12px;color:#555;">
                  ${fmt1(w.tempMinC)}–${fmt1(w.tempMaxC)}°C &nbsp;|&nbsp;
                  Rain ${fmt1(w.precipitationMm)} mm (${w.precipitationProbabilityPct}%) &nbsp;|&nbsp;
                  Wind ${fmt1(w.windSpeedMaxKmh)} km/h &nbsp;|&nbsp;
                  RH ${w.humidityMeanPct}% &nbsp;|&nbsp;
                  ET₀ ${fmt1(w.evapotranspirationMm)} mm
                </span>
              </div>
              $actionsHtml
            </div>
            """.trimIndent()
        }

        val summarySection = if (!aiText.isNullOrBlank()) {
            val heading = if (language == AppLanguage.URDU) "آسان خلاصہ" else "Plain-Language Summary"
            """
            <div style="background:#EEF6F0;border:1px solid #B7D9C2;border-radius:8px;padding:12px;margin:14px 0;">
              <strong style="color:#1B5E3A;">$heading</strong>
              <p style="white-space:pre-line;font-size:13px;margin:6px 0 0 0;">${escapeHtml(aiText)}</p>
            </div>
            """.trimIndent()
        } else {
            ""
        }

        val title = if (language == AppLanguage.URDU) "FarmSense ہفتہ وار زرعی منصوبہ" else "FarmSense Weekly Action Plan"
        val disclaimer = if (language == AppLanguage.URDU) {
            "اہم وضاحت: یہ مشورے صرف رہنمائی کے لیے ہیں، ضمانت نہیں۔ کسی بھی کیڑے یا بیماری کی دوا کے لیے مقامی محکمہ زراعت کے افسر سے رابطہ کریں۔"
        } else {
            "Important: This plan is guidance only, not a guarantee. Always check your soil and field first. FarmSense never recommends pesticide names or doses — consult your local agriculture officer."
        }

        val html = """
            <!DOCTYPE html>
            <html dir="$dir" lang="${language.code}">
            <head>
              <meta charset="utf-8" />
              <style>
                body { font-family: sans-serif; color: #1F241F; margin: 18px; line-height: 1.45; }
                h1 { color: #1B5E3A; margin: 0 0 4px 0; font-size: 22px; }
                .meta { font-size: 13px; color: #4A524A; margin-bottom: 12px; }
                .footer { margin-top: 16px; padding: 10px; background: #FFF5E5; border: 1px solid #E8CFA0; border-radius: 6px; font-size: 12px; color: #6B4411; }
              </style>
            </head>
            <body>
              <h1>$title</h1>
              <div class="meta">
                <strong>${escapeHtml(plan.place.displayLabel())}</strong> (${escapeHtml(plan.place.coordsLabel())})<br/>
                ${escapeHtml(plan.crop.displayName(language))} &bull; ${plan.daysAfterSowing} days after sowing (${escapeHtml(if (language == AppLanguage.URDU) plan.growthStage.labelUr else plan.growthStage.labelEn)}) &bull; ${escapeHtml(if (language == AppLanguage.URDU) plan.irrigationType.labelUr else plan.irrigationType.labelEn)}
              </div>
              $summarySection
              $rowsHtml
              <div class="footer">$disclaimer</div>
            </body>
            </html>
        """.trimIndent()

        // PrintManager requires a WebView loaded with HTML kept alive until the job starts.
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return
                val adapter = view?.createPrintDocumentAdapter("FarmSense_${plan.crop.id}_Plan")
                    ?: return
                printManager.print(
                    "FarmSense Weekly Plan",
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)

    private fun escapeHtml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
