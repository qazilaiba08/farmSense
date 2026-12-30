package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.farmSenseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "farmsense_settings"
)

/**
 * Saves farmer preferences locally on the device using DataStore Preferences.
 * No login, account, or cloud database is required.
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val PLACE_QUERY = stringPreferencesKey("place_query")
        val PLACE_ID = longPreferencesKey("place_id")
        val PLACE_NAME = stringPreferencesKey("place_name")
        val PLACE_ADMIN1 = stringPreferencesKey("place_admin1")
        val PLACE_COUNTRY = stringPreferencesKey("place_country")
        val PLACE_LAT = doublePreferencesKey("place_lat")
        val PLACE_LON = doublePreferencesKey("place_lon")
        val PLACE_TZ = stringPreferencesKey("place_tz")
        val CROP_ID = stringPreferencesKey("crop_id")
        val SOWING_DATE = stringPreferencesKey("sowing_date")
        val IRRIGATION_TYPE = stringPreferencesKey("irrigation_type")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val settingsFlow: Flow<FarmSettings> = context.farmSenseDataStore.data.map { prefs ->
        val placeId = prefs[Keys.PLACE_ID]
        val placeName = prefs[Keys.PLACE_NAME]
        val placeLat = prefs[Keys.PLACE_LAT]
        val placeLon = prefs[Keys.PLACE_LON]
        val confirmedPlace = if (placeId != null && !placeName.isNullOrBlank() && placeLat != null && placeLon != null) {
            GeocodingPlace(
                id = placeId,
                name = placeName,
                admin1 = prefs[Keys.PLACE_ADMIN1],
                country = prefs[Keys.PLACE_COUNTRY],
                latitude = placeLat,
                longitude = placeLon,
                timezone = prefs[Keys.PLACE_TZ],
            )
        } else {
            null
        }
        FarmSettings(
            placeQuery = prefs[Keys.PLACE_QUERY] ?: "",
            confirmedPlace = confirmedPlace,
            cropId = prefs[Keys.CROP_ID] ?: "wheat",
            sowingDateIso = prefs[Keys.SOWING_DATE] ?: "2026-11-15",
            irrigationType = IrrigationType.fromId(prefs[Keys.IRRIGATION_TYPE]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
        )
    }

    suspend fun saveSettings(settings: FarmSettings) {
        context.farmSenseDataStore.edit { prefs ->
            prefs[Keys.PLACE_QUERY] = settings.placeQuery
            val place = settings.confirmedPlace
            if (place != null) {
                prefs[Keys.PLACE_ID] = place.id
                prefs[Keys.PLACE_NAME] = place.name
                place.admin1?.let { prefs[Keys.PLACE_ADMIN1] = it } ?: prefs.remove(Keys.PLACE_ADMIN1)
                place.country?.let { prefs[Keys.PLACE_COUNTRY] = it } ?: prefs.remove(Keys.PLACE_COUNTRY)
                prefs[Keys.PLACE_LAT] = place.latitude
                prefs[Keys.PLACE_LON] = place.longitude
                place.timezone?.let { prefs[Keys.PLACE_TZ] = it } ?: prefs.remove(Keys.PLACE_TZ)
            } else {
                prefs.remove(Keys.PLACE_ID)
                prefs.remove(Keys.PLACE_NAME)
                prefs.remove(Keys.PLACE_ADMIN1)
                prefs.remove(Keys.PLACE_COUNTRY)
                prefs.remove(Keys.PLACE_LAT)
                prefs.remove(Keys.PLACE_LON)
                prefs.remove(Keys.PLACE_TZ)
            }
            prefs[Keys.CROP_ID] = settings.cropId
            prefs[Keys.SOWING_DATE] = settings.sowingDateIso
            prefs[Keys.IRRIGATION_TYPE] = settings.irrigationType.id
            prefs[Keys.LANGUAGE] = settings.language.code
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.farmSenseDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun clearAll() {
        context.farmSenseDataStore.edit { it.clear() }
    }
}
