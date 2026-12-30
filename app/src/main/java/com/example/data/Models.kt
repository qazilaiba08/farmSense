package com.example.data

enum class AppLanguage(val code: String, val labelEn: String, val labelNative: String, val isRtl: Boolean) {
    ENGLISH("en", "English", "English", false),
    URDU("ur", "Urdu", "اردو", true);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class IrrigationType(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val hintEn: String,
    val hintUr: String,
) {
    FLOOD_CANAL(
        id = "flood_canal",
        labelEn = "Canal / Flood",
        labelUr = "نہری / کھلا پانی",
        hintEn = "Traditional basin or canal turn irrigation",
        hintUr = "روایتی کھیت یا نہری باری سے آبپاشی",
    ),
    FURROW(
        id = "furrow",
        labelEn = "Furrow",
        labelUr = "کھیلیوں والا",
        hintEn = "Water runs between raised crop ridges",
        hintUr = "پودوں کے درمیان نالیوں میں پانی",
    ),
    DRIP(
        id = "drip",
        labelEn = "Drip",
        labelUr = "ڈرپ آبپاشی",
        hintEn = "Targeted root-zone watering, high efficiency",
        hintUr = "سیدھا جڑوں تک پانی، پانی کی بچت",
    ),
    SPRINKLER(
        id = "sprinkler",
        labelEn = "Sprinkler",
        labelUr = "سپرنکلر (فوارہ)",
        hintEn = "Overhead shower across field area",
        hintUr = "کھیت پر ہلکی فوار سے آبپاشی",
    ),
    RAINFED(
        id = "rainfed",
        labelEn = "Rainfed (Barani)",
        labelUr = "بارانی (بارش پر)",
        hintEn = "Depends mostly on rainfall and soil mulch",
        hintUr = "زیادہ تر بارش اور نمی بچانے پر انحصار",
    );

    companion object {
        fun fromId(id: String?): IrrigationType =
            entries.firstOrNull { it.id == id } ?: FLOOD_CANAL
    }
}

data class CropProfile(
    val id: String,
    val nameEn: String,
    val nameUr: String,
    val heatAlertC: Double,
    val frostAlertC: Double,
    val establishmentDays: Int,
    val vegetativeDays: Int,
    val floweringDays: Int,
    val maturityDays: Int,
    val waterFactorEarly: Double,
    val waterFactorMid: Double,
    val waterFactorLate: Double,
) {
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.URDU) nameUr else nameEn
}

data class GeocodingPlace(
    val id: Long,
    val name: String,
    val admin1: String? = null,
    val country: String? = null,
    val latitude: Double,
    val longitude: Double,
    val timezone: String? = null,
) {
    fun displayLabel(): String = buildString {
        append(name)
        if (!admin1.isNullOrBlank()) {
            append(", ")
            append(admin1)
        }
        if (!country.isNullOrBlank()) {
            append(", ")
            append(country)
        }
    }

    fun coordsLabel(): String =
        "%.3f°N, %.3f°E".format(latitude, longitude)
}

data class DailyWeather(
    val dateIso: String, // YYYY-MM-DD
    val tempMaxC: Double,
    val tempMinC: Double,
    val precipitationMm: Double,
    val precipitationProbabilityPct: Int,
    val windSpeedMaxKmh: Double,
    val humidityMeanPct: Int,
    val evapotranspirationMm: Double,
    val weatherCode: Int,
)

enum class GrowthStage(val labelEn: String, val labelUr: String) {
    PRE_SOWING("Before Sowing", "بوائی سے پہلے"),
    ESTABLISHMENT("Establishment", "ابتدائی نشوونما"),
    VEGETATIVE("Vegetative Growth", "پتوں اور تنے کی بڑھوتری"),
    FLOWERING("Flowering / Grain Fill", "پھول اور دانہ بننے کا مرحلہ"),
    MATURITY("Maturity / Harvest Soon", "پکنے کا مرحلہ"),
    POST_HARVEST("Late / Harvest Ready", "کٹائی کے قریب یا تیار"),
}

enum class ActionCategory {
    IRRIGATION,
    SPRAY,
    HEAT,
    FROST,
    SCOUT,
}

enum class ActionSeverity {
    INFO,
    SAFE,
    CAUTION,
    ALERT,
}

data class RuleAction(
    val category: ActionCategory,
    val severity: ActionSeverity,
    val titleEn: String,
    val titleUr: String,
    val reasonEn: String,
    val reasonUr: String,
) {
    fun title(language: AppLanguage): String =
        if (language == AppLanguage.URDU) titleUr else titleEn

    fun reason(language: AppLanguage): String =
        if (language == AppLanguage.URDU) reasonUr else reasonEn
}

data class DayActionPlan(
    val dateIso: String,
    val dayIndex: Int,
    val weather: DailyWeather,
    val waterDeficitMm: Double,
    val actions: List<RuleAction>,
    val spraySuitable: Boolean,
    val shouldIrrigate: Boolean,
)

data class WeeklyPlan(
    val place: GeocodingPlace,
    val crop: CropProfile,
    val sowingDateIso: String,
    val daysAfterSowing: Int,
    val growthStage: GrowthStage,
    val irrigationType: IrrigationType,
    val days: List<DayActionPlan>,
    val isSampleData: Boolean,
    val sampleScenarioName: String? = null,
    val generatedAtIso: String,
) {
    val heatAlertCount: Int
        get() = days.count { d -> d.actions.any { it.category == ActionCategory.HEAT && it.severity == ActionSeverity.ALERT } }

    val frostAlertCount: Int
        get() = days.count { d -> d.actions.any { it.category == ActionCategory.FROST && it.severity == ActionSeverity.ALERT } }

    val irrigationDaysCount: Int
        get() = days.count { it.shouldIrrigate }

    val spraySafeDaysCount: Int
        get() = days.count { it.spraySuitable }

    val totalRainMm: Double
        get() = days.sumOf { it.weather.precipitationMm }
}

data class FarmSettings(
    val placeQuery: String = "",
    val confirmedPlace: GeocodingPlace? = null,
    val cropId: String = "wheat",
    val sowingDateIso: String = "2026-11-15",
    val irrigationType: IrrigationType = IrrigationType.FLOOD_CANAL,
    val language: AppLanguage = AppLanguage.ENGLISH,
)

sealed interface AiExplanationState {
    data object Idle : AiExplanationState
    data object Loading : AiExplanationState
    data class Streaming(val text: String) : AiExplanationState
    data class Success(val text: String, val modelUsed: String) : AiExplanationState
    data class FallbackOnly(val reason: String) : AiExplanationState
}

data class SampleScenario(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val subtitleEn: String,
    val subtitleUr: String,
    val place: GeocodingPlace,
    val cropId: String,
    val sowingDateIso: String,
    val irrigationType: IrrigationType,
    val weatherDays: List<DailyWeather>,
)
