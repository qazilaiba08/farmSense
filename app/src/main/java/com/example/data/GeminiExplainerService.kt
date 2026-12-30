package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.util.Locale

private const val TAG = "GeminiExplainer"
private const val MODEL_NAME = "gemini-3.5-flash-lite"
private const val REQUEST_TIMEOUT_MS = 30_000L

/**
 * Calls Gemini Flash-Lite through Firebase AI Logic (no client API key needed).
 *
 * Strictly constrained to explain the deterministic rule engine's output:
 * - Never invents weather numbers.
 * - Never changes rule results.
 * - Never suggests pesticide names or doses.
 * - Labels advice as guidance, not a guarantee.
 */
class GeminiExplainerService {

    private val model: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.25f
                maxOutputTokens = 700
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    """
                    You are FarmSense, a careful helper for small farmers.
                    Your ONLY job is to explain the provided 7-day rule-based farm plan in very simple, warm, practical words.
                    STRICT RULES:
                    1. Use ONLY the weather numbers and rule results provided in the prompt. NEVER invent, round differently, estimate, or add new weather values.
                    2. NEVER change or contradict any rule decision (for example, if a day says Hold spraying or Skip irrigation, repeat that exact decision).
                    3. NEVER name any pesticide, insecticide, fungicide, herbicide, chemical brand, active ingredient, or dose. Whenever pests, disease, or spraying come up, tell the farmer to consult a local agriculture officer.
                    4. Clearly state that this advice is guidance only, not a guarantee, and farmers should always check their soil and field first.
                    5. Write 4 to 6 short, easy-to-scan lines/bullets covering: main week priority, irrigation plan, spray windows, any heat/frost alerts, and a reminder to ask a local agriculture officer if needed.
                    6. Reply ONLY in the requested language (English or clear natural Urdu script).
                    """.trimIndent()
                )
            },
        )
    }

    suspend fun explainPlanStream(
        plan: WeeklyPlan,
        language: AppLanguage,
        onChunk: (String) -> Unit,
    ): String {
        val prompt = buildStructuredPrompt(plan, language)
        val buffer = StringBuilder()

        try {
            withTimeout(REQUEST_TIMEOUT_MS) {
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onChunk(buffer.toString())
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini explanation timed out after ${REQUEST_TIMEOUT_MS}ms", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini explanation failed", e)
            throw e
        }

        val result = buffer.toString().trim()
        if (result.isEmpty()) {
            throw IllegalStateException("AI returned an empty summary.")
        }
        return result
    }

    fun modelName(): String = MODEL_NAME

    private fun buildStructuredPrompt(plan: WeeklyPlan, language: AppLanguage): String {
        val langInstruction = if (language == AppLanguage.URDU) {
            "Write your entire explanation in simple, clear Urdu (اردو رسم الخط)."
        } else {
            "Write your entire explanation in simple, clear English."
        }

        return buildString {
            appendLine(langInstruction)
            appendLine("Location: ${plan.place.displayLabel()}")
            appendLine("Crop: ${plan.crop.nameEn} (${plan.crop.nameUr})")
            appendLine("Days after sowing: ${plan.daysAfterSowing} | Stage: ${plan.growthStage.labelEn}")
            appendLine("Irrigation method: ${plan.irrigationType.labelEn}")
            appendLine("Data source: ${if (plan.isSampleData) "Sample test scenario" else "Open-Meteo 7-day forecast"}")
            appendLine()
            appendLine("Rule-based 7-day plan (DO NOT alter any number or decision):")
            plan.days.forEach { day ->
                val w = day.weather
                append(
                    "- ${day.dateIso}: Max ${fmt1(w.tempMaxC)}°C, Min ${fmt1(w.tempMinC)}°C, " +
                        "Rain ${fmt1(w.precipitationMm)} mm (${w.precipitationProbabilityPct}%), " +
                        "Humidity ${w.humidityMeanPct}%, Wind ${fmt1(w.windSpeedMaxKmh)} km/h, " +
                        "ET0 ${fmt1(w.evapotranspirationMm)} mm | Actions: "
                )
                appendLine(day.actions.joinToString("; ") { "${it.titleEn} (${it.reasonEn})" })
            }
            appendLine()
            appendLine("Summarize what the farmer should focus on this week in plain words. Remember: guidance only, no pesticide names or doses, refer to a local agriculture officer.")
        }
    }

    private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)
}
