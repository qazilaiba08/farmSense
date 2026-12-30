package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.FarmRulesConfig
import com.example.data.AiExplanationState
import com.example.data.AppLanguage
import com.example.data.FarmSettings
import com.example.data.GeminiExplainerService
import com.example.data.GeocodingPlace
import com.example.data.IrrigationType
import com.example.data.OpenMeteoRepository
import com.example.data.SampleData
import com.example.data.SampleScenario
import com.example.data.SettingsRepository
import com.example.data.WeeklyPlan
import com.example.domain.FarmRulesEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "FarmSenseVM"

enum class FarmTab {
    PLANNER,
    WEEKLY_PLAN,
    RULES,
}

data class FarmSenseUiState(
    val activeTab: FarmTab = FarmTab.PLANNER,
    val settings: FarmSettings = FarmSettings(),
    val isSearchingPlaces: Boolean = false,
    val placeResults: List<GeocodingPlace> = emptyList(),
    val searchError: String? = null,
    val hasSearched: Boolean = false,
    val isLoadingPlan: Boolean = false,
    val planError: String? = null,
    val weeklyPlan: WeeklyPlan? = null,
    val aiState: AiExplanationState = AiExplanationState.Idle,
    val showConfirmNotice: Boolean = false,
)

class FarmSenseViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application.applicationContext)
    private val weatherRepo = OpenMeteoRepository()
    private val geminiService = GeminiExplainerService()

    private val _uiState = MutableStateFlow(FarmSenseUiState())
    val uiState: StateFlow<FarmSenseUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = settingsRepo.settingsFlow.first()
            _uiState.update { it.copy(settings = saved) }
        }
    }

    fun selectTab(tab: FarmTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updatePlaceQuery(query: String) {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(placeQuery = query),
                searchError = null,
            )
        }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(settings = it.settings.copy(language = language)) }
        viewModelScope.launch {
            settingsRepo.saveLanguage(language)
        }
        val currentPlan = _uiState.value.weeklyPlan
        if (currentPlan != null && _uiState.value.aiState is AiExplanationState.Success) {
            generateAiExplanation(currentPlan, language)
        }
    }

    fun selectCrop(cropId: String) {
        val updated = _uiState.value.settings.copy(cropId = cropId)
        _uiState.update { it.copy(settings = updated) }
        persistSettings(updated)
    }

    fun selectSowingDate(dateIso: String) {
        val updated = _uiState.value.settings.copy(sowingDateIso = dateIso)
        _uiState.update { it.copy(settings = updated) }
        persistSettings(updated)
    }

    fun selectIrrigationType(type: IrrigationType) {
        val updated = _uiState.value.settings.copy(irrigationType = type)
        _uiState.update { it.copy(settings = updated) }
        persistSettings(updated)
    }

    fun searchPlaces() {
        val query = _uiState.value.settings.placeQuery.trim()
        val lang = _uiState.value.settings.language
        if (query.length < 2) {
            _uiState.update {
                it.copy(
                    searchError = if (lang == AppLanguage.URDU) {
                        "کم از کم 2 حروف لکھیں۔"
                    } else {
                        "Type at least 2 letters for a village or city name."
                    }
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSearchingPlaces = true, searchError = null, hasSearched = true)
            }
            try {
                val results = weatherRepo.searchPlaces(query)
                _uiState.update {
                    it.copy(
                        isSearchingPlaces = false,
                        placeResults = results,
                        searchError = if (results.isEmpty()) {
                            if (lang == AppLanguage.URDU) {
                                "کوئی جگہ نہیں ملی۔ کسی قریبی شہر کا نام آزمائیں۔"
                            } else {
                                "No matching place found. Try a nearby town or city name."
                            }
                        } else null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Geocoding search failed", e)
                _uiState.update {
                    it.copy(
                        isSearchingPlaces = false,
                        placeResults = emptyList(),
                        searchError = if (lang == AppLanguage.URDU) {
                            "جگہ تلاش نہ ہو سکی: انٹرنیٹ چیک کریں یا نیچے سے نمونہ ڈیٹا استعمال کریں۔"
                        } else {
                            "Could not reach Open-Meteo Geocoding. Check internet or try a sample scenario below."
                        }
                    )
                }
            }
        }
    }

    fun confirmPlace(place: GeocodingPlace) {
        val updated = _uiState.value.settings.copy(
            confirmedPlace = place,
            placeQuery = place.name,
        )
        _uiState.update {
            it.copy(
                settings = updated,
                placeResults = emptyList(),
                hasSearched = false,
                showConfirmNotice = true,
                searchError = null,
                planError = null,
            )
        }
        persistSettings(updated)
    }

    fun clearConfirmedPlace() {
        val updated = _uiState.value.settings.copy(confirmedPlace = null)
        _uiState.update { it.copy(settings = updated, showConfirmNotice = false) }
        persistSettings(updated)
    }

    fun buildLivePlan() {
        val state = _uiState.value
        val place = state.settings.confirmedPlace
        val lang = state.settings.language
        if (place == null) {
            _uiState.update {
                it.copy(
                    planError = if (lang == AppLanguage.URDU) {
                        "پہلے Open-Meteo فہرست سے اپنی جگہ تلاش کر کے تصدیق کریں۔"
                    } else {
                        "Please search and confirm your village or city first."
                    }
                )
            }
            return
        }

        val crop = FarmRulesConfig.findCrop(state.settings.cropId)
        persistSettings(state.settings)

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPlan = true, planError = null) }
            try {
                val forecast = weatherRepo.fetchSevenDayForecast(place)
                if (forecast.isEmpty()) {
                    throw IllegalStateException("No 7-day forecast returned for this location.")
                }
                val plan = FarmRulesEngine.buildWeeklyPlan(
                    place = place,
                    crop = crop,
                    sowingDateIso = state.settings.sowingDateIso,
                    irrigationType = state.settings.irrigationType,
                    weatherDays = forecast,
                    isSampleData = false,
                )
                _uiState.update {
                    it.copy(
                        isLoadingPlan = false,
                        weeklyPlan = plan,
                        activeTab = FarmTab.WEEKLY_PLAN,
                        planError = null,
                    )
                }
                generateAiExplanation(plan, state.settings.language)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Forecast fetch failed", e)
                _uiState.update {
                    it.copy(
                        isLoadingPlan = false,
                        planError = if (lang == AppLanguage.URDU) {
                            "موسم کی پیش گوئی حاصل نہ ہو سکی۔ انٹرنیٹ چیک کریں یا نمونہ ڈیٹا کھولیں۔"
                        } else {
                            "Could not fetch 7-day weather from Open-Meteo. Check internet or load a sample scenario."
                        }
                    )
                }
            }
        }
    }

    fun loadSampleScenario(scenario: SampleScenario) {
        val currentLang = _uiState.value.settings.language
        val updatedSettings = _uiState.value.settings.copy(
            placeQuery = scenario.place.name,
            confirmedPlace = scenario.place,
            cropId = scenario.cropId,
            sowingDateIso = scenario.sowingDateIso,
            irrigationType = scenario.irrigationType,
        )
        val crop = FarmRulesConfig.findCrop(scenario.cropId)
        val plan = FarmRulesEngine.buildWeeklyPlan(
            place = scenario.place,
            crop = crop,
            sowingDateIso = scenario.sowingDateIso,
            irrigationType = scenario.irrigationType,
            weatherDays = scenario.weatherDays,
            isSampleData = true,
            sampleScenarioName = if (currentLang == AppLanguage.URDU) scenario.titleUr else scenario.titleEn,
        )
        _uiState.update {
            it.copy(
                settings = updatedSettings,
                weeklyPlan = plan,
                placeResults = emptyList(),
                searchError = null,
                planError = null,
                isLoadingPlan = false,
                activeTab = FarmTab.WEEKLY_PLAN,
            )
        }
        persistSettings(updatedSettings)
        generateAiExplanation(plan, currentLang)
    }

    fun retryAiExplanation() {
        val plan = _uiState.value.weeklyPlan ?: return
        generateAiExplanation(plan, _uiState.value.settings.language)
    }

    private fun generateAiExplanation(plan: WeeklyPlan, language: AppLanguage) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(aiState = AiExplanationState.Loading) }
            try {
                val text = geminiService.explainPlanStream(
                    plan = plan,
                    language = language,
                    onChunk = { partial ->
                        _uiState.update { it.copy(aiState = AiExplanationState.Streaming(partial)) }
                    }
                )
                _uiState.update {
                    it.copy(
                        aiState = AiExplanationState.Success(
                            text = text,
                            modelUsed = geminiService.modelName()
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "AI summary unavailable; showing rule-based plan only.", e)
                val friendlyReason = if (language == AppLanguage.URDU) {
                    "AI خلاصہ ابھی دستیاب نہیں (${e.localizedMessage ?: "نیٹ ورک یا سروس کا مسئلہ"})۔ نیچے اصولوں پر مبنی مکمل منصوبہ بالکل درست اور تیار ہے۔"
                } else {
                    "AI summary is temporarily unavailable (${e.localizedMessage ?: "network or service error"}). Your complete rule-based plan below is ready to use."
                }
                _uiState.update { it.copy(aiState = AiExplanationState.FallbackOnly(friendlyReason)) }
            }
        }
    }

    fun resetSettings() {
        aiJob?.cancel()
        viewModelScope.launch {
            settingsRepo.clearAll()
            _uiState.value = FarmSenseUiState(
                activeTab = FarmTab.PLANNER,
                settings = FarmSettings(language = _uiState.value.settings.language),
            )
        }
    }

    fun availableSamples(): List<SampleScenario> = SampleData.scenarios

    private fun persistSettings(settings: FarmSettings) {
        viewModelScope.launch {
            settingsRepo.saveSettings(settings)
        }
    }
}
