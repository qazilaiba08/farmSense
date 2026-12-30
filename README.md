# FarmSense

**FarmSense** is a mobile-friendly Android app (Kotlin + Jetpack Compose) that helps small farmers plan their week using live 7-day weather forecasts, transparent editable rules, and plain-language AI explanations in **English** or **Urdu**.

> **Guidance only, not a guarantee.** FarmSense never names pesticides or doses. For any pest, disease, or chemical product decision, always consult a local agriculture officer.

## How the 4-Step Agent Works

1. **Geocoding & Confirmation** (`OpenMeteoRepository.searchPlaces`)
   Uses the free [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api) (no API key) and lets the farmer confirm the exact village/city and coordinates.
2. **7-Day Weather Forecast** (`OpenMeteoRepository.fetchSevenDayForecast`)
   Fetches daily high/low temperature, rainfall, rain probability, max wind speed, mean relative humidity, and FAO evapotranspiration (`et0_fao_evapotranspiration`) from Open-Meteo (no API key).
3. **Deterministic Rules Engine** (`FarmRulesEngine.kt`)
   Pure Kotlin code computes crop age (days after sowing), growth stage, irrigation need/skip advice, safe spraying weather windows, heat alerts, frost alerts, and humid leaf-stress scouting cues.
   **All thresholds live in one editable file:**
   `app/src/main/java/com/example/config/FarmRulesConfig.kt`
4. **Gemini Flash-Lite Explanation** (`GeminiExplainerService.kt`)
   Calls **Gemini 3.5 Flash-Lite** through **Firebase AI Logic** (protected by Firebase App Check — no API key stored in the APK) to explain the rule results in simple English or Urdu.
   - Gemini is strictly instructed **not** to invent weather values or alter rule results.
   - Gemini never names pesticides or doses.
   - If the AI call fails or times out, the app gracefully keeps displaying the complete **rule-based plan**.

## Key Features

- **Bilingual English & Urdu (RTL)** with bundled local fonts (`Outfit`, `Plus Jakarta Sans`, `Noto Naskh Arabic`).
- **Share on WhatsApp** button with automatic fallback to the standard Android share sheet.
- **Print View** generating a clean printable report via Android `PrintManager` (supports RTL Urdu).
- **Local-only settings** saved on-device with Jetpack `DataStore` — no login, no account, no cloud database.
- **Built-in sample test scenarios** (`SampleData.kt`) for instant testing offline or without network:
  - *Multan · Wheat Heat & Dry Spell*
  - *Swat · Potato Frost Risk*
  - *Faisalabad · Humid Rain Week*

## Setup Steps

1. Open the project in Android Studio (or run in AI Studio Build).
2. Firebase AI Logic is already wired via `app/google-services.json`, `app/src/main/res/values/firebase_applet_config.xml`, and `configureAppCheck(this, intent)` in `MainActivity.onCreate()`.
   - No `GEMINI_API_KEY` or Open-Meteo API key is required.
3. To customize agronomy thresholds or crop profiles, edit:
   `app/src/main/java/com/example/config/FarmRulesConfig.kt`
4. Run unit tests for the rules engine:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
![Uploading farmSense.png…]()

## Limitations & Important Notes

- **Forecast accuracy:** Open-Meteo forecasts are model-based estimates at regional grid resolution and cannot replace checking local rain, soil moisture, or microclimates in your own field.
- **Soil & local conditions:** The rules do not measure soil texture, salinity, water-table depth, or exact canal turn schedules. Always check root-zone soil before irrigating.
- **No chemical advice:** FarmSense intentionally omits pesticide, fungicide, herbicide, and fertilizer product recommendations or doses. Contact your local agriculture extension officer.
- **Offline behavior:** Live geocoding, live forecasts, and Gemini AI explanations require an internet connection. Sample scenarios and unit tests work fully offline, and the rule-based plan works even when the AI summary is unavailable.
- **No server backend needed:** This Android app uses Open-Meteo directly (public, keyless) and Firebase AI Logic (serverless with App Check attestation) rather than a custom Node/TypeScript backend.
