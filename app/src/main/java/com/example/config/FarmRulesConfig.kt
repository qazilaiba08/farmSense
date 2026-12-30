package com.example.config

import com.example.data.CropProfile
import com.example.data.IrrigationType

/**
 * Single editable configuration file for ALL FarmSense agronomy rule thresholds.
 *
 * Edit values here to calibrate irrigation, spraying, heat, and frost alerts
 * for your region or local extension service guidance.
 *
 * Units:
 * - Temperature: degrees Celsius (°C)
 * - Rainfall / Evapotranspiration (ET₀): millimeters per day (mm/day)
 * - Wind speed: kilometers per hour (km/h)
 * - Relative humidity: percentage (%)
 */
object FarmRulesConfig {

    // -------------------------------------------------------------------------
    // 1. Irrigation Thresholds
    // -------------------------------------------------------------------------
    /** Skip irrigation on a day if today's forecast rain meets or exceeds this amount (mm). */
    const val RAIN_SKIP_TODAY_MM: Double = 6.0

    /** Skip irrigation if combined today + tomorrow rain meets or exceeds this amount (mm). */
    const val RAIN_SKIP_TWO_DAY_MM: Double = 10.0

    /** High rain probability (%) combined with measurable rain also pauses irrigation. */
    const val RAIN_PROBABILITY_SKIP_PCT: Int = 70

    /** Measurable rain (mm) used alongside [RAIN_PROBABILITY_SKIP_PCT]. */
    const val RAIN_PROBABILITY_MIN_MM: Double = 3.0

    /** Water deficit (ET₀ × cropFactor − effectiveRain) threshold in mm/day triggering irrigation advice. */
    const val WATER_DEFICIT_IRRIGATE_MM: Double = 3.8

    /** Cumulative 3-day deficit threshold (mm) that triggers an irrigation cycle for flood/furrow methods. */
    const val THREE_DAY_DEFICIT_IRRIGATE_MM: Double = 11.0

    /** Fraction of forecast rain assumed usable by crop roots (accounts for runoff/evaporation). */
    const val EFFECTIVE_RAIN_FACTOR: Double = 0.75

    // -------------------------------------------------------------------------
    // 2. Spraying Safety Window Thresholds (NO pesticide names or doses!)
    // -------------------------------------------------------------------------
    /** Maximum safe wind speed (km/h) for spraying to avoid drift. */
    const val SPRAY_MAX_WIND_KMH: Double = 15.0

    /** Rainfall (mm) on the same day makes spraying ineffective due to wash-off. */
    const val SPRAY_MAX_RAIN_TODAY_MM: Double = 2.0

    /** Rain probability (%) above which farmers should hold spraying. */
    const val SPRAY_MAX_RAIN_PROB_PCT: Int = 45

    /** High daytime temperature (°C) causes leaf burn and spray evaporation. */
    const val SPRAY_MAX_TEMP_C: Double = 34.0

    /** Very high humidity (%) slows droplet drying and raises fungal risk after spraying. */
    const val SPRAY_MAX_HUMIDITY_PCT: Int = 85

    /** Very low humidity (%) accelerates spray drift and evaporation. */
    const val SPRAY_MIN_HUMIDITY_PCT: Int = 25

    // -------------------------------------------------------------------------
    // 3. Weather Stress Alerts (Heat & Frost)
    // -------------------------------------------------------------------------
    /** Default extreme heat alert threshold (°C). Individual crops can tighten this. */
    const val DEFAULT_HEAT_ALERT_C: Double = 38.0

    /** Moderate heat caution threshold (°C). */
    const val DEFAULT_HEAT_CAUTION_C: Double = 34.0

    /** Default frost danger threshold (°C minimum overnight temperature). */
    const val DEFAULT_FROST_ALERT_C: Double = 2.0

    /** Near-frost chill caution threshold (°C minimum overnight temperature). */
    const val DEFAULT_FROST_CAUTION_C: Double = 5.0

    /** High humidity (%) paired with warm weather triggers general scouting for leaf stress. */
    const val DISEASE_SCOUT_HUMIDITY_PCT: Int = 80
    const val DISEASE_SCOUT_MIN_TEMP_C: Double = 18.0
    const val DISEASE_SCOUT_MAX_TEMP_C: Double = 32.0

    // -------------------------------------------------------------------------
    // 4. Irrigation Efficiency Multipliers
    // Lower efficiency needs a slightly larger water buffer than drip irrigation.
    // -------------------------------------------------------------------------
    fun irrigationDeficitMultiplier(type: IrrigationType): Double = when (type) {
        IrrigationType.DRIP -> 0.85
        IrrigationType.SPRINKLER -> 0.95
        IrrigationType.FURROW -> 1.10
        IrrigationType.FLOOD_CANAL -> 1.20
        IrrigationType.RAINFED -> 1.35 // Advisory focuses on moisture conservation
    }

    // -------------------------------------------------------------------------
    // 5. Supported Crop Profiles
    // Growth-stage day thresholds are measured as Days After Sowing (DAS).
    // -------------------------------------------------------------------------
    val CROP_PROFILES: List<CropProfile> = listOf(
        CropProfile(
            id = "wheat",
            nameEn = "Wheat",
            nameUr = "گندم",
            heatAlertC = 34.0,
            frostAlertC = 1.0,
            establishmentDays = 25,
            vegetativeDays = 65,
            floweringDays = 105,
            maturityDays = 145,
            waterFactorEarly = 0.75,
            waterFactorMid = 1.15,
            waterFactorLate = 0.65,
        ),
        CropProfile(
            id = "rice",
            nameEn = "Rice",
            nameUr = "دھان (چاول)",
            heatAlertC = 37.0,
            frostAlertC = 8.0,
            establishmentDays = 25,
            vegetativeDays = 60,
            floweringDays = 95,
            maturityDays = 130,
            waterFactorEarly = 1.10,
            waterFactorMid = 1.25,
            waterFactorLate = 0.85,
        ),
        CropProfile(
            id = "cotton",
            nameEn = "Cotton",
            nameUr = "کپاس",
            heatAlertC = 40.0,
            frostAlertC = 6.0,
            establishmentDays = 30,
            vegetativeDays = 75,
            floweringDays = 125,
            maturityDays = 175,
            waterFactorEarly = 0.70,
            waterFactorMid = 1.15,
            waterFactorLate = 0.75,
        ),
        CropProfile(
            id = "maize",
            nameEn = "Maize (Corn)",
            nameUr = "مکئی",
            heatAlertC = 36.0,
            frostAlertC = 3.0,
            establishmentDays = 20,
            vegetativeDays = 50,
            floweringDays = 80,
            maturityDays = 115,
            waterFactorEarly = 0.75,
            waterFactorMid = 1.20,
            waterFactorLate = 0.70,
        ),
        CropProfile(
            id = "sugarcane",
            nameEn = "Sugarcane",
            nameUr = "گنا",
            heatAlertC = 40.0,
            frostAlertC = 3.0,
            establishmentDays = 40,
            vegetativeDays = 150,
            floweringDays = 260,
            maturityDays = 340,
            waterFactorEarly = 0.80,
            waterFactorMid = 1.25,
            waterFactorLate = 0.85,
        ),
        CropProfile(
            id = "tomato",
            nameEn = "Tomato",
            nameUr = "ٹماٹر",
            heatAlertC = 33.0,
            frostAlertC = 3.0,
            establishmentDays = 25,
            vegetativeDays = 55,
            floweringDays = 85,
            maturityDays = 120,
            waterFactorEarly = 0.80,
            waterFactorMid = 1.15,
            waterFactorLate = 0.85,
        ),
        CropProfile(
            id = "potato",
            nameEn = "Potato",
            nameUr = "آلو",
            heatAlertC = 30.0,
            frostAlertC = 2.0,
            establishmentDays = 25,
            vegetativeDays = 50,
            floweringDays = 80,
            maturityDays = 110,
            waterFactorEarly = 0.75,
            waterFactorMid = 1.15,
            waterFactorLate = 0.80,
        ),
        CropProfile(
            id = "chickpea",
            nameEn = "Chickpea (Gram)",
            nameUr = "چنا",
            heatAlertC = 34.0,
            frostAlertC = 1.0,
            establishmentDays = 25,
            vegetativeDays = 60,
            floweringDays = 95,
            maturityDays = 135,
            waterFactorEarly = 0.65,
            waterFactorMid = 1.00,
            waterFactorLate = 0.55,
        ),
        CropProfile(
            id = "mustard",
            nameEn = "Mustard",
            nameUr = "سرسوں",
            heatAlertC = 32.0,
            frostAlertC = 0.0,
            establishmentDays = 20,
            vegetativeDays = 55,
            floweringDays = 90,
            maturityDays = 125,
            waterFactorEarly = 0.65,
            waterFactorMid = 1.05,
            waterFactorLate = 0.60,
        ),
        CropProfile(
            id = "sunflower",
            nameEn = "Sunflower",
            nameUr = "سورج مکھی",
            heatAlertC = 37.0,
            frostAlertC = 2.0,
            establishmentDays = 25,
            vegetativeDays = 55,
            floweringDays = 85,
            maturityDays = 115,
            waterFactorEarly = 0.70,
            waterFactorMid = 1.10,
            waterFactorLate = 0.65,
        ),
    )

    fun findCrop(id: String): CropProfile =
        CROP_PROFILES.firstOrNull { it.id == id } ?: CROP_PROFILES.first()
}
