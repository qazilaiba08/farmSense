package com.example.data

/**
 * Built-in sample test scenarios so farmers, reviewers, and testers can
 * explore FarmSense rule outputs immediately (including offline or without network).
 */
object SampleData {
    val scenarios: List<SampleScenario> = listOf(
        SampleScenario(
            id = "multan_wheat_heat",
            titleEn = "Multan · Wheat Heat & Dry Spell",
            titleUr = "ملتان · گندم میں گرمی اور خشکی",
            subtitleEn = "Tests irrigation deficit, heat alert & windy spray hold",
            subtitleUr = "آبپاشی، گرمی الرٹ اور تیز ہوا میں سپرے روکنے کا نمونہ",
            place = GeocodingPlace(
                id = 1169825,
                name = "Multan",
                admin1 = "Punjab",
                country = "Pakistan",
                latitude = 30.1968,
                longitude = 71.4782,
                timezone = "Asia/Karachi",
            ),
            cropId = "wheat",
            sowingDateIso = "2026-11-10",
            irrigationType = IrrigationType.FLOOD_CANAL,
            weatherDays = listOf(
                DailyWeather("2026-12-30", 36.2, 19.5, 0.0, 5, 11.0, 38, 5.6, 0),
                DailyWeather("2026-12-31", 38.4, 21.0, 0.0, 10, 18.5, 34, 6.2, 1),
                DailyWeather("2027-01-01", 39.1, 22.2, 0.0, 15, 22.0, 31, 6.5, 1),
                DailyWeather("2027-01-02", 34.8, 20.1, 1.2, 25, 12.0, 46, 5.1, 2),
                DailyWeather("2027-01-03", 31.5, 18.4, 8.5, 75, 16.0, 72, 3.8, 61),
                DailyWeather("2027-01-04", 29.0, 16.8, 4.0, 50, 9.5, 68, 3.4, 51),
                DailyWeather("2027-01-05", 30.4, 17.2, 0.0, 10, 8.0, 54, 4.1, 0),
            ),
        ),
        SampleScenario(
            id = "swat_potato_frost",
            titleEn = "Swat · Potato Frost Risk",
            titleUr = "سوات · آلو میں کورے کا خطرہ",
            subtitleEn = "Tests frost alert, cold nights & calm spray window",
            subtitleUr = "کورے کے الرٹ اور پُرسکون ہوا میں سپرے کا نمونہ",
            place = GeocodingPlace(
                id = 1170395,
                name = "Mingora (Swat)",
                admin1 = "Khyber Pakhtunkhwa",
                country = "Pakistan",
                latitude = 34.7717,
                longitude = 72.3602,
                timezone = "Asia/Karachi",
            ),
            cropId = "potato",
            sowingDateIso = "2026-10-25",
            irrigationType = IrrigationType.FURROW,
            weatherDays = listOf(
                DailyWeather("2026-12-30", 14.5, 1.2, 0.0, 10, 7.0, 58, 2.3, 0),
                DailyWeather("2026-12-31", 12.8, -0.5, 0.0, 15, 6.2, 62, 2.0, 1),
                DailyWeather("2027-01-01", 13.6, 0.8, 0.0, 10, 9.0, 56, 2.4, 0),
                DailyWeather("2027-01-02", 15.2, 3.4, 2.5, 55, 12.5, 74, 2.1, 51),
                DailyWeather("2027-01-03", 13.0, 2.8, 11.0, 85, 14.0, 84, 1.6, 63),
                DailyWeather("2027-01-04", 14.1, 2.2, 0.5, 20, 8.5, 65, 2.2, 2),
                DailyWeather("2027-01-05", 16.0, 4.1, 0.0, 5, 6.5, 54, 2.8, 0),
            ),
        ),
        SampleScenario(
            id = "faisalabad_cotton_humid",
            titleEn = "Faisalabad · Humid Rain Week",
            titleUr = "فیصل آباد · نمی اور بارش کا ہفتہ",
            subtitleEn = "Tests rain irrigation skip, humidity scout & wash-off hold",
            subtitleUr = "بارش پر آبپاشی روکنے اور پتے کی نگرانی کا نمونہ",
            place = GeocodingPlace(
                id = 1179400,
                name = "Faisalabad",
                admin1 = "Punjab",
                country = "Pakistan",
                latitude = 31.4180,
                longitude = 73.0791,
                timezone = "Asia/Karachi",
            ),
            cropId = "cotton",
            sowingDateIso = "2026-09-20",
            irrigationType = IrrigationType.DRIP,
            weatherDays = listOf(
                DailyWeather("2026-12-30", 29.5, 20.4, 12.4, 85, 13.5, 86, 3.2, 63),
                DailyWeather("2026-12-31", 28.1, 19.8, 7.2, 70, 10.2, 88, 2.9, 61),
                DailyWeather("2027-01-01", 30.2, 21.0, 0.8, 30, 8.8, 82, 3.6, 2),
                DailyWeather("2027-01-02", 31.8, 21.5, 0.0, 15, 7.4, 62, 4.4, 1),
                DailyWeather("2027-01-03", 32.5, 22.1, 0.0, 10, 9.1, 58, 4.8, 0),
                DailyWeather("2027-01-04", 33.2, 22.8, 0.0, 10, 16.8, 52, 5.2, 0),
                DailyWeather("2027-01-05", 31.9, 21.9, 3.5, 60, 11.4, 76, 4.0, 51),
            ),
        ),
    )
}
