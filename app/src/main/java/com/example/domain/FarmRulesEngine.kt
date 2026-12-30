package com.example.domain

import com.example.config.FarmRulesConfig
import com.example.data.ActionCategory
import com.example.data.ActionSeverity
import com.example.data.CropProfile
import com.example.data.DailyWeather
import com.example.data.DayActionPlan
import com.example.data.GeocodingPlace
import com.example.data.GrowthStage
import com.example.data.IrrigationType
import com.example.data.RuleAction
import com.example.data.WeeklyPlan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Deterministic, plain-Kotlin agronomy rules engine.
 * Reads ALL thresholds from [FarmRulesConfig].
 *
 * Safety policy:
 * - Never names any pesticide, fungicide, herbicide, or chemical dose.
 * - Always refers farmers to a local agriculture officer for pest/disease products.
 */
object FarmRulesEngine {

    fun buildWeeklyPlan(
        place: GeocodingPlace,
        crop: CropProfile,
        sowingDateIso: String,
        irrigationType: IrrigationType,
        weatherDays: List<DailyWeather>,
        isSampleData: Boolean = false,
        sampleScenarioName: String? = null,
        referenceDateIso: String? = null,
    ): WeeklyPlan {
        val refIso = referenceDateIso
            ?: weatherDays.firstOrNull()?.dateIso
            ?: todayIso()
        val daysAfterSowing = computeDaysBetween(sowingDateIso, refIso)
        val stage = resolveGrowthStage(daysAfterSowing, crop)
        val cropKc = cropWaterFactor(stage, crop)
        val methodMultiplier = FarmRulesConfig.irrigationDeficitMultiplier(irrigationType)

        var rollingDeficit = 0.0
        val dayPlans = weatherDays.mapIndexed { index, weather ->
            val tomorrowRain = weatherDays.getOrNull(index + 1)?.precipitationMm ?: 0.0
            val effectiveRain = weather.precipitationMm * FarmRulesConfig.EFFECTIVE_RAIN_FACTOR
            val dailyNeed = weather.evapotranspirationMm * cropKc * methodMultiplier
            val dailyDeficit = max(0.0, dailyNeed - effectiveRain)
            rollingDeficit = max(0.0, rollingDeficit + dailyNeed - effectiveRain)

            val actions = mutableListOf<RuleAction>()

            // 1. Heat stress rule
            evaluateHeatRule(weather, crop)?.let(actions::add)

            // 2. Frost stress rule
            evaluateFrostRule(weather, crop)?.let(actions::add)

            // 3. Irrigation rule
            val (irrigationAction, shouldIrrigate) = evaluateIrrigationRule(
                weather = weather,
                tomorrowRainMm = tomorrowRain,
                dailyNeedMm = dailyNeed,
                dailyDeficitMm = dailyDeficit,
                rollingDeficitMm = rollingDeficit,
                irrigationType = irrigationType,
            )
            actions.add(irrigationAction)
            if (shouldIrrigate) {
                rollingDeficit = 0.0
            }

            // 4. Spraying window rule (generic safety conditions only — NO chemical names or doses)
            val (sprayAction, spraySuitable) = evaluateSprayRule(weather)
            actions.add(sprayAction)

            // 5. Humid leaf-stress scouting rule
            evaluateScoutRule(weather)?.let(actions::add)

            DayActionPlan(
                dateIso = weather.dateIso,
                dayIndex = index,
                weather = weather,
                waterDeficitMm = (dailyDeficit * 10.0).roundToInt() / 10.0,
                actions = actions,
                spraySuitable = spraySuitable,
                shouldIrrigate = shouldIrrigate,
            )
        }

        return WeeklyPlan(
            place = place,
            crop = crop,
            sowingDateIso = sowingDateIso,
            daysAfterSowing = daysAfterSowing,
            growthStage = stage,
            irrigationType = irrigationType,
            days = dayPlans,
            isSampleData = isSampleData,
            sampleScenarioName = sampleScenarioName,
            generatedAtIso = refIso,
        )
    }

    private fun evaluateHeatRule(weather: DailyWeather, crop: CropProfile): RuleAction? {
        val alertLimit = minOf(crop.heatAlertC, FarmRulesConfig.DEFAULT_HEAT_ALERT_C)
        val cautionLimit = minOf(crop.heatAlertC - 3.0, FarmRulesConfig.DEFAULT_HEAT_CAUTION_C)
        return when {
            weather.tempMaxC >= alertLimit -> RuleAction(
                category = ActionCategory.HEAT,
                severity = ActionSeverity.ALERT,
                titleEn = "Heat stress alert",
                titleUr = "شدید گرمی کا الرٹ",
                reasonEn = "Forecast high is ${fmt1(weather.tempMaxC)}°C (above ${fmt1(alertLimit)}°C for ${crop.nameEn}). Work in early morning, keep soil moisture steady, and avoid midday stress.",
                reasonUr = "متوقع زیادہ سے زیادہ درجہ حرارت ${fmt1(weather.tempMaxC)}°C ہے (${crop.nameUr} کی حد ${fmt1(alertLimit)}°C سے زیادہ)۔ صبح سویرے کام کریں اور دوپہر کو کھیت پر دباؤ سے بچیں۔",
            )

            weather.tempMaxC >= cautionLimit -> RuleAction(
                category = ActionCategory.HEAT,
                severity = ActionSeverity.CAUTION,
                titleEn = "Warm day caution",
                titleUr = "گرم دن کی احتیاط",
                reasonEn = "Forecast high reaches ${fmt1(weather.tempMaxC)}°C (caution at ${fmt1(cautionLimit)}°C). Check young leaves for wilting in the afternoon.",
                reasonUr = "زیادہ سے زیادہ درجہ حرارت ${fmt1(weather.tempMaxC)}°C تک جا سکتا ہے (احتیاطی حد ${fmt1(cautionLimit)}°C)۔ دوپہر کے وقت پودوں کے مرجھانے کا جائزہ لیں۔",
            )

            else -> null
        }
    }

    private fun evaluateFrostRule(weather: DailyWeather, crop: CropProfile): RuleAction? {
        val alertLimit = crop.frostAlertC
        val cautionLimit = maxOf(crop.frostAlertC + 3.0, FarmRulesConfig.DEFAULT_FROST_CAUTION_C)
        return when {
            weather.tempMinC <= alertLimit -> RuleAction(
                category = ActionCategory.FROST,
                severity = ActionSeverity.ALERT,
                titleEn = "Frost alert overnight",
                titleUr = "رات کو کورے کا خطرہ",
                reasonEn = "Night low drops to ${fmt1(weather.tempMinC)}°C (at/below ${fmt1(alertLimit)}°C for ${crop.nameEn}). Light evening irrigation or covering sensitive seedlings may reduce cold damage.",
                reasonUr = "رات کا درجہ حرارت ${fmt1(weather.tempMinC)}°C تک گر سکتا ہے (${crop.nameUr} کی حد ${fmt1(alertLimit)}°C)۔ شام کو ہلکی آبپاشی یا نازک پودوں کو ڈھانپنا سردی کے نقصان کو کم کر سکتا ہے۔",
            )

            weather.tempMinC <= cautionLimit -> RuleAction(
                category = ActionCategory.FROST,
                severity = ActionSeverity.CAUTION,
                titleEn = "Cold night watch",
                titleUr = "ٹھنڈی رات پر نظر رکھیں",
                reasonEn = "Night low is ${fmt1(weather.tempMinC)}°C. Watch low-lying field corners for early-morning chill.",
                reasonUr = "رات کا کم سے کم درجہ حرارت ${fmt1(weather.tempMinC)}°C ہے۔ کھیت کے نچلے حصوں میں صبح کی ٹھنڈک پر نظر رکھیں۔",
            )

            else -> null
        }
    }

    private fun evaluateIrrigationRule(
        weather: DailyWeather,
        tomorrowRainMm: Double,
        dailyNeedMm: Double,
        dailyDeficitMm: Double,
        rollingDeficitMm: Double,
        irrigationType: IrrigationType,
    ): Pair<RuleAction, Boolean> {
        val twoDayRain = weather.precipitationMm + tomorrowRainMm
        val rainTodaySkip = weather.precipitationMm >= FarmRulesConfig.RAIN_SKIP_TODAY_MM
        val rainTwoDaySkip = twoDayRain >= FarmRulesConfig.RAIN_SKIP_TWO_DAY_MM
        val rainProbSkip = weather.precipitationProbabilityPct >= FarmRulesConfig.RAIN_PROBABILITY_SKIP_PCT &&
            weather.precipitationMm >= FarmRulesConfig.RAIN_PROBABILITY_MIN_MM

        if (rainTodaySkip || rainTwoDaySkip || rainProbSkip) {
            val reasonEn = when {
                rainTodaySkip -> "Forecast rain today is ${fmt1(weather.precipitationMm)} mm (above ${fmt1(FarmRulesConfig.RAIN_SKIP_TODAY_MM)} mm). Save water and check soil drainage."
                rainTwoDaySkip -> "Combined today + tomorrow rain is ${fmt1(twoDayRain)} mm (above ${fmt1(FarmRulesConfig.RAIN_SKIP_TWO_DAY_MM)} mm). Delay watering and re-check soil."
                else -> "${weather.precipitationProbabilityPct}% rain chance with ${fmt1(weather.precipitationMm)} mm expected. Hold irrigation to avoid waterlogging."
            }
            val reasonUr = when {
                rainTodaySkip -> "آج ${fmt1(weather.precipitationMm)} ملی میٹر بارش متوقع ہے (حد ${fmt1(FarmRulesConfig.RAIN_SKIP_TODAY_MM)} ملی میٹر سے زیادہ)۔ پانی بچائیں اور نکاسی آب چیک کریں۔"
                rainTwoDaySkip -> "آج اور کل ملا کر ${fmt1(twoDayRain)} ملی میٹر بارش متوقع ہے (حد ${fmt1(FarmRulesConfig.RAIN_SKIP_TWO_DAY_MM)} ملی میٹر)۔ آبپاشی مؤخر کریں۔"
                else -> "بارش کا امکان ${weather.precipitationProbabilityPct}% (${fmt1(weather.precipitationMm)} ملی میٹر) ہے۔ کھیت میں پانی کھڑا ہونے سے بچنے کے لیے آبپاشی روکیں۔"
            }
            return RuleAction(
                category = ActionCategory.IRRIGATION,
                severity = ActionSeverity.INFO,
                titleEn = "Skip irrigation today",
                titleUr = "آج آبپاشی نہ کریں",
                reasonEn = reasonEn,
                reasonUr = reasonUr,
            ) to false
        }

        if (irrigationType == IrrigationType.RAINFED) {
            val retainAdvice = dailyDeficitMm >= FarmRulesConfig.WATER_DEFICIT_IRRIGATE_MM
            return if (retainAdvice) {
                RuleAction(
                    category = ActionCategory.IRRIGATION,
                    severity = ActionSeverity.CAUTION,
                    titleEn = "Conserve soil moisture",
                    titleUr = "زمین کی نمی بچائیں",
                    reasonEn = "Evaporation demand is ${fmt1(weather.evapotranspirationMm)} mm (crop need ${fmt1(dailyNeedMm)} mm) with only ${fmt1(weather.precipitationMm)} mm rain. Keep mulch cover and control weeds.",
                    reasonUr = "بخارات کا اخراج ${fmt1(weather.evapotranspirationMm)} ملی میٹر (فصل کی ضرورت ${fmt1(dailyNeedMm)} ملی میٹر) ہے اور بارش صرف ${fmt1(weather.precipitationMm)} ملی میٹر ہے۔ ملچنگ رکھیں اور جڑی بوٹیاں نکالیں۔",
                ) to false
            } else {
                RuleAction(
                    category = ActionCategory.IRRIGATION,
                    severity = ActionSeverity.SAFE,
                    titleEn = "Moisture looks balanced",
                    titleUr = "نمی متوازن لگتی ہے",
                    reasonEn = "Today's ET₀ is ${fmt1(weather.evapotranspirationMm)} mm and deficit is low (${fmt1(dailyDeficitMm)} mm). Continue checking topsoil depth.",
                    reasonUr = "آج کی بخاراتی ضرورت ${fmt1(weather.evapotranspirationMm)} ملی میٹر ہے اور کمی صرف ${fmt1(dailyDeficitMm)} ملی میٹر ہے۔ مٹی کی اوپری تہہ چیک کرتے رہیں۔",
                ) to false
            }
        }

        val needsWater = dailyDeficitMm >= FarmRulesConfig.WATER_DEFICIT_IRRIGATE_MM ||
            rollingDeficitMm >= FarmRulesConfig.THREE_DAY_DEFICIT_IRRIGATE_MM

        return if (needsWater) {
            val triggerReasonEn = if (dailyDeficitMm >= FarmRulesConfig.WATER_DEFICIT_IRRIGATE_MM) {
                "Daily water deficit is ${fmt1(dailyDeficitMm)} mm (ET₀ ${fmt1(weather.evapotranspirationMm)} mm, rain ${fmt1(weather.precipitationMm)} mm). Check root-zone moisture and irrigate early morning or evening."
            } else {
                "Cumulative water deficit reached ${fmt1(rollingDeficitMm)} mm (threshold ${fmt1(FarmRulesConfig.THREE_DAY_DEFICIT_IRRIGATE_MM)} mm). Plan a ${irrigationType.labelEn.lowercase()} irrigation cycle in cool hours."
            }
            val triggerReasonUr = if (dailyDeficitMm >= FarmRulesConfig.WATER_DEFICIT_IRRIGATE_MM) {
                "روزانہ پانی کی کمی ${fmt1(dailyDeficitMm)} ملی میٹر ہے (ET₀ ${fmt1(weather.evapotranspirationMm)} ملی میٹر، بارش ${fmt1(weather.precipitationMm)} ملی میٹر)۔ جڑوں کی نمی چیک کر کے صبح یا شام کو آبپاشی کریں۔"
            } else {
                "مجموعی پانی کی کمی ${fmt1(rollingDeficitMm)} ملی میٹر تک پہنچ گئی ہے (حد ${fmt1(FarmRulesConfig.THREE_DAY_DEFICIT_IRRIGATE_MM)} ملی میٹر)۔ ٹھنڈے وقت میں آبپاشی کا منصوبہ بنائیں۔"
            }
            RuleAction(
                category = ActionCategory.IRRIGATION,
                severity = ActionSeverity.ALERT,
                titleEn = "Irrigate (check soil first)",
                titleUr = "آبپاشی کریں (پہلے مٹی چیک کریں)",
                reasonEn = triggerReasonEn,
                reasonUr = triggerReasonUr,
            ) to true
        } else {
            RuleAction(
                category = ActionCategory.IRRIGATION,
                severity = ActionSeverity.SAFE,
                titleEn = "No irrigation needed",
                titleUr = "آبپاشی کی ضرورت نہیں",
                reasonEn = "Water deficit is ${fmt1(dailyDeficitMm)} mm (ET₀ ${fmt1(weather.evapotranspirationMm)} mm, rain ${fmt1(weather.precipitationMm)} mm). Keep checking soil moisture at finger depth.",
                reasonUr = "پانی کی کمی ${fmt1(dailyDeficitMm)} ملی میٹر ہے (ET₀ ${fmt1(weather.evapotranspirationMm)} ملی میٹر، بارش ${fmt1(weather.precipitationMm)} ملی میٹر)۔ انگلی کی گہرائی پر مٹی کی نمی دیکھتے رہیں۔",
            ) to false
        }
    }

    private fun evaluateSprayRule(weather: DailyWeather): Pair<RuleAction, Boolean> {
        val blockersEn = mutableListOf<String>()
        val blockersUr = mutableListOf<String>()

        if (weather.windSpeedMaxKmh > FarmRulesConfig.SPRAY_MAX_WIND_KMH) {
            blockersEn += "wind ${fmt1(weather.windSpeedMaxKmh)} km/h (limit ${fmt1(FarmRulesConfig.SPRAY_MAX_WIND_KMH)})"
            blockersUr += "ہوا ${fmt1(weather.windSpeedMaxKmh)} کلومیٹر/گھنٹہ (حد ${fmt1(FarmRulesConfig.SPRAY_MAX_WIND_KMH)})"
        }
        if (weather.precipitationMm >= FarmRulesConfig.SPRAY_MAX_RAIN_TODAY_MM) {
            blockersEn += "rain ${fmt1(weather.precipitationMm)} mm (limit ${fmt1(FarmRulesConfig.SPRAY_MAX_RAIN_TODAY_MM)})"
            blockersUr += "بارش ${fmt1(weather.precipitationMm)} ملی میٹر (حد ${fmt1(FarmRulesConfig.SPRAY_MAX_RAIN_TODAY_MM)})"
        } else if (weather.precipitationProbabilityPct >= FarmRulesConfig.SPRAY_MAX_RAIN_PROB_PCT) {
            blockersEn += "${weather.precipitationProbabilityPct}% rain chance (limit ${FarmRulesConfig.SPRAY_MAX_RAIN_PROB_PCT}%)"
            blockersUr += "بارش کا امکان ${weather.precipitationProbabilityPct}% (حد ${FarmRulesConfig.SPRAY_MAX_RAIN_PROB_PCT}%)"
        }
        if (weather.tempMaxC >= FarmRulesConfig.SPRAY_MAX_TEMP_C) {
            blockersEn += "high heat ${fmt1(weather.tempMaxC)}°C (limit ${fmt1(FarmRulesConfig.SPRAY_MAX_TEMP_C)}°C)"
            blockersUr += "زیادہ گرمی ${fmt1(weather.tempMaxC)}°C (حد ${fmt1(FarmRulesConfig.SPRAY_MAX_TEMP_C)}°C)"
        }
        if (weather.humidityMeanPct > FarmRulesConfig.SPRAY_MAX_HUMIDITY_PCT) {
            blockersEn += "high humidity ${weather.humidityMeanPct}%"
            blockersUr += "زیادہ نمی ${weather.humidityMeanPct}%"
        } else if (weather.humidityMeanPct < FarmRulesConfig.SPRAY_MIN_HUMIDITY_PCT) {
            blockersEn += "very dry air ${weather.humidityMeanPct}%"
            blockersUr += "انتہائی خشک ہوا ${weather.humidityMeanPct}%"
        }

        return if (blockersEn.isNotEmpty()) {
            RuleAction(
                category = ActionCategory.SPRAY,
                severity = ActionSeverity.CAUTION,
                titleEn = "Hold spraying",
                titleUr = "سپرے روک دیں",
                reasonEn = "Avoid spraying due to ${blockersEn.joinToString(", ")}. If you notice pests or disease, consult your local agriculture officer.",
                reasonUr = "${blockersUr.joinToString("، ")} کی وجہ سے سپرے سے گریز کریں۔ اگر کیڑے یا بیماری نظر آئے تو مقامی محکمہ زراعت کے افسر سے مشورہ کریں۔",
            ) to false
        } else {
            RuleAction(
                category = ActionCategory.SPRAY,
                severity = ActionSeverity.SAFE,
                titleEn = "Spray weather OK (if advised)",
                titleUr = "سپرے کا موسم مناسب (مشورے پر)",
                reasonEn = "Calm wind (${fmt1(weather.windSpeedMaxKmh)} km/h), low rain (${fmt1(weather.precipitationMm)} mm), ${weather.humidityMeanPct}% humidity. Only spray if advised by a local agriculture officer.",
                reasonUr = "ہوا مناسب (${fmt1(weather.windSpeedMaxKmh)} کلومیٹر/گھنٹہ)، کم بارش (${fmt1(weather.precipitationMm)} ملی میٹر) اور نمی ${weather.humidityMeanPct}%۔ سپرے صرف مقامی زرعی افسر کے مشورے پر کریں۔",
            ) to true
        }
    }

    private fun evaluateScoutRule(weather: DailyWeather): RuleAction? {
        val humidAndWarm = weather.humidityMeanPct >= FarmRulesConfig.DISEASE_SCOUT_HUMIDITY_PCT &&
            weather.tempMaxC >= FarmRulesConfig.DISEASE_SCOUT_MIN_TEMP_C &&
            weather.tempMaxC <= FarmRulesConfig.DISEASE_SCOUT_MAX_TEMP_C
        return if (humidAndWarm) {
            RuleAction(
                category = ActionCategory.SCOUT,
                severity = ActionSeverity.INFO,
                titleEn = "Scout leaves for spots",
                titleUr = "پتوں کا معائنہ کریں",
                reasonEn = "Warm, humid air (${weather.humidityMeanPct}%, ${fmt1(weather.tempMaxC)}°C) favors leaf stress. Walk the field and ask a local agriculture officer before applying any product.",
                reasonUr = "گرم اور مرطوب موسم (${weather.humidityMeanPct}% نمی، ${fmt1(weather.tempMaxC)}°C) میں پتوں کی بیماری بڑھ سکتی ہے۔ کھیت کا معائنہ کریں اور کسی بھی دوا سے پہلے مقامی زرعی افسر سے رابطہ کریں۔",
            )
        } else {
            null
        }
    }

    fun resolveGrowthStage(daysAfterSowing: Int, crop: CropProfile): GrowthStage = when {
        daysAfterSowing < 0 -> GrowthStage.PRE_SOWING
        daysAfterSowing <= crop.establishmentDays -> GrowthStage.ESTABLISHMENT
        daysAfterSowing <= crop.vegetativeDays -> GrowthStage.VEGETATIVE
        daysAfterSowing <= crop.floweringDays -> GrowthStage.FLOWERING
        daysAfterSowing <= crop.maturityDays -> GrowthStage.MATURITY
        else -> GrowthStage.POST_HARVEST
    }

    private fun cropWaterFactor(stage: GrowthStage, crop: CropProfile): Double = when (stage) {
        GrowthStage.PRE_SOWING -> 0.40
        GrowthStage.ESTABLISHMENT -> crop.waterFactorEarly
        GrowthStage.VEGETATIVE -> (crop.waterFactorEarly + crop.waterFactorMid) / 2.0
        GrowthStage.FLOWERING -> crop.waterFactorMid
        GrowthStage.MATURITY -> crop.waterFactorLate
        GrowthStage.POST_HARVEST -> 0.45
    }

    fun computeDaysBetween(startIso: String, endIso: String): Int {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val start = fmt.parse(startIso) ?: return 0
            val end = fmt.parse(endIso) ?: return 0
            val diffMs = end.time - start.time
            TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
        } catch (_: Exception) {
            0
        }
    }

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun fmt1(value: Double): String =
        String.format(Locale.US, "%.1f", value)
}
