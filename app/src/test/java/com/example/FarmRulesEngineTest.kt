package com.example

import com.example.config.FarmRulesConfig
import com.example.data.ActionCategory
import com.example.data.ActionSeverity
import com.example.data.AppLanguage
import com.example.data.DailyWeather
import com.example.data.GrowthStage
import com.example.data.IrrigationType
import com.example.data.SampleData
import com.example.domain.FarmRulesEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmRulesEngineTest {

    @Test
    fun multanHeatSampleTriggersHeatAlertAndIrrigationAndBlocksWindySpray() {
        val scenario = SampleData.scenarios.first { it.id == "multan_wheat_heat" }
        val crop = FarmRulesConfig.findCrop(scenario.cropId)

        val plan = FarmRulesEngine.buildWeeklyPlan(
            place = scenario.place,
            crop = crop,
            sowingDateIso = scenario.sowingDateIso,
            irrigationType = scenario.irrigationType,
            weatherDays = scenario.weatherDays,
            isSampleData = true,
            referenceDateIso = "2026-12-30",
        )

        assertEquals(7, plan.days.size)
        assertTrue("Expected at least one heat alert", plan.heatAlertCount >= 1)
        assertTrue("Expected irrigation advice on dry hot days", plan.irrigationDaysCount >= 1)

        // Day 2 has 18.5 km/h wind (> 15 km/h limit) and 38.4°C temp (> 34°C limit)
        val day2 = plan.days[1]
        assertFalse("High wind and heat must hold spraying", day2.spraySuitable)
        assertTrue(
            day2.actions.any {
                it.category == ActionCategory.SPRAY && it.titleEn == "Hold spraying"
            }
        )

        // Day 5 has 8.5 mm rain (> 6.0 mm skip threshold)
        val day5 = plan.days[4]
        assertFalse("Heavy rain must skip irrigation", day5.shouldIrrigate)
        assertTrue(
            day5.actions.any {
                it.category == ActionCategory.IRRIGATION && it.titleEn == "Skip irrigation today"
            }
        )
    }

    @Test
    fun swatFrostSampleTriggersFrostAlert() {
        val scenario = SampleData.scenarios.first { it.id == "swat_potato_frost" }
        val crop = FarmRulesConfig.findCrop(scenario.cropId)

        val plan = FarmRulesEngine.buildWeeklyPlan(
            place = scenario.place,
            crop = crop,
            sowingDateIso = scenario.sowingDateIso,
            irrigationType = scenario.irrigationType,
            weatherDays = scenario.weatherDays,
            isSampleData = true,
            referenceDateIso = "2026-12-30",
        )

        assertTrue("Expected frost alerts for potato below 2°C", plan.frostAlertCount >= 2)
        val frostyDay = plan.days[1]
        assertTrue(
            frostyDay.actions.any {
                it.category == ActionCategory.FROST && it.severity == ActionSeverity.ALERT
            }
        )
    }

    @Test
    fun calmMildDayAllowsSprayOnlyAsGuidance() {
        val place = SampleData.scenarios.first().place
        val crop = FarmRulesConfig.findCrop("wheat")
        val calmDay = DailyWeather(
            dateIso = "2026-12-30",
            tempMaxC = 24.0,
            tempMinC = 12.0,
            precipitationMm = 0.0,
            precipitationProbabilityPct = 10,
            windSpeedMaxKmh = 7.0,
            humidityMeanPct = 55,
            evapotranspirationMm = 2.8,
            weatherCode = 0,
        )

        val plan = FarmRulesEngine.buildWeeklyPlan(
            place = place,
            crop = crop,
            sowingDateIso = "2026-11-20",
            irrigationType = IrrigationType.DRIP,
            weatherDays = listOf(calmDay),
            referenceDateIso = "2026-12-30",
        )

        val day = plan.days.first()
        assertTrue(day.spraySuitable)
        val sprayAction = day.actions.first { it.category == ActionCategory.SPRAY }
        assertTrue(sprayAction.reason(AppLanguage.ENGLISH).contains("local agriculture officer"))
        assertTrue(sprayAction.reason(AppLanguage.URDU).contains("مقامی زرعی افسر"))
    }

    @Test
    fun growthStageMatchesDaysAfterSowing() {
        val wheat = FarmRulesConfig.findCrop("wheat")
        assertEquals(GrowthStage.PRE_SOWING, FarmRulesEngine.resolveGrowthStage(-2, wheat))
        assertEquals(GrowthStage.ESTABLISHMENT, FarmRulesEngine.resolveGrowthStage(10, wheat))
        assertEquals(GrowthStage.VEGETATIVE, FarmRulesEngine.resolveGrowthStage(40, wheat))
        assertEquals(GrowthStage.FLOWERING, FarmRulesEngine.resolveGrowthStage(85, wheat))
        assertEquals(GrowthStage.MATURITY, FarmRulesEngine.resolveGrowthStage(125, wheat))
        assertEquals(GrowthStage.POST_HARVEST, FarmRulesEngine.resolveGrowthStage(160, wheat))
    }

    @Test
    fun noPesticideNamesOrDosesInAnyScenarioOutput() {
        val bannedTerms = listOf(
            "glyphosate", "imidacloprid", "chlorpyrifos", "paraquat",
            "lambda-cyhalothrin", "mancozeb", "ml/acre", "g/acre", "liters per acre",
        )
        SampleData.scenarios.forEach { scenario ->
            val plan = FarmRulesEngine.buildWeeklyPlan(
                place = scenario.place,
                crop = FarmRulesConfig.findCrop(scenario.cropId),
                sowingDateIso = scenario.sowingDateIso,
                irrigationType = scenario.irrigationType,
                weatherDays = scenario.weatherDays,
                isSampleData = true,
                referenceDateIso = "2026-12-30",
            )
            plan.days.flatMap { it.actions }.forEach { action ->
                val text = "${action.titleEn} ${action.reasonEn}".lowercase()
                bannedTerms.forEach { banned ->
                    assertFalse("Unexpected term '$banned' in output: $text", text.contains(banned))
                }
            }
        }
    }
}
