package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.config.FarmRulesConfig
import com.example.data.AppLanguage
import com.example.data.GeocodingPlace
import com.example.data.IrrigationType
import com.example.data.SampleScenario
import com.example.ui.components.GuidanceDisclaimerBanner
import com.example.ui.components.HeroBannerCard
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.OnSageContainer
import com.example.ui.theme.SageContainer
import com.example.ui.viewmodel.FarmSenseUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlannerScreen(
    uiState: FarmSenseUiState,
    samples: List<SampleScenario>,
    onLanguageChange: (AppLanguage) -> Unit,
    onPlaceQueryChange: (String) -> Unit,
    onSearchPlaces: () -> Unit,
    onConfirmPlace: (GeocodingPlace) -> Unit,
    onClearPlace: () -> Unit,
    onCropSelect: (String) -> Unit,
    onSowingDateSelect: (String) -> Unit,
    onIrrigationSelect: (IrrigationType) -> Unit,
    onBuildLivePlan: () -> Unit,
    onLoadSample: (SampleScenario) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = uiState.settings.language
    val keyboard = LocalSoftwareKeyboardController.current
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val initialMillis = remember(uiState.settings.sowingDateIso) {
            parseIsoToUtcMillis(uiState.settings.sowingDateIso)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onSowingDateSelect(formatUtcMillisToIso(millis))
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("confirm_sowing_date_button"),
                ) {
                    Text(if (lang == AppLanguage.URDU) "منتخب کریں" else "Set Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(if (lang == AppLanguage.URDU) "منسوخ" else "Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HeroBannerCard(
                language = lang,
                onLanguageChange = onLanguageChange,
                subtitle = if (lang == AppLanguage.URDU) {
                    "مقامی موسم، واضح اصول اور آسان اردو مشورے"
                } else {
                    "Open-Meteo 7-day forecast, transparent rules & simple guidance"
                },
            )
        }

        // Step 1: Location & Confirmation
        item {
            SectionCard(
                stepLabel = if (lang == AppLanguage.URDU) "مرحلہ 1" else "STEP 1",
                title = if (lang == AppLanguage.URDU) "گاؤں یا شہر تلاش کر کے تصدیق کریں" else "Find & confirm your village or city",
                icon = Icons.Outlined.LocationOn,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = uiState.settings.placeQuery,
                        onValueChange = onPlaceQueryChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("place_query_input"),
                        placeholder = {
                            Text(
                                if (lang == AppLanguage.URDU) "مثلاً ملتان، لاہور، سوات" else "e.g. Multan, Faisalabad, Swat"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            keyboard?.hide()
                            onSearchPlaces()
                        }),
                    )
                    Button(
                        onClick = {
                            keyboard?.hide()
                            onSearchPlaces()
                        },
                        enabled = !uiState.isSearchingPlaces,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("search_place_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (uiState.isSearchingPlaces) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search place",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                uiState.searchError?.let { error ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (uiState.placeResults.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (lang == AppLanguage.URDU) {
                            "صحیح جگہ منتخب کر کے تصدیق کریں:"
                        } else {
                            "Tap a place below to confirm coordinates:"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        uiState.placeResults.forEachIndexed { idx, place ->
                            Surface(
                                onClick = { onConfirmPlace(place) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("place_result_$idx"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = place.displayLabel(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = place.coordsLabel(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = if (lang == AppLanguage.URDU) "تصدیق" else "Confirm",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                uiState.settings.confirmedPlace?.let { confirmed ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirmed_place_chip"),
                        shape = RoundedCornerShape(14.dp),
                        color = SageContainer,
                        border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.3f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Confirmed",
                                tint = FieldGreen,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = confirmed.displayLabel(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSageContainer,
                                )
                                Text(
                                    text = "${confirmed.coordsLabel()} · ${if (lang == AppLanguage.URDU) "تصدیق شدہ" else "Confirmed"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSageContainer.copy(alpha = 0.8f),
                                )
                            }
                            IconButton(
                                onClick = onClearPlace,
                                modifier = Modifier.testTag("clear_place_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear confirmed place",
                                    tint = OnSageContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Crop selection
        item {
            SectionCard(
                stepLabel = if (lang == AppLanguage.URDU) "مرحلہ 2" else "STEP 2",
                title = if (lang == AppLanguage.URDU) "اپنی فصل منتخب کریں" else "Select your crop",
                icon = Icons.Outlined.Grass,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FarmRulesConfig.CROP_PROFILES.forEach { crop ->
                        val selected = uiState.settings.cropId == crop.id
                        FilterChip(
                            selected = selected,
                            onClick = { onCropSelect(crop.id) },
                            label = { Text(crop.displayName(lang)) },
                            modifier = Modifier.testTag("crop_chip_${crop.id}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
            }
        }

        // Step 3: Sowing Date & Irrigation
        item {
            SectionCard(
                stepLabel = if (lang == AppLanguage.URDU) "مرحلہ 3" else "STEP 3",
                title = if (lang == AppLanguage.URDU) "بوائی کی تاریخ اور آبپاشی کا طریقہ" else "Sowing date & irrigation method",
                icon = Icons.Outlined.CalendarToday,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .testTag("sowing_date_selector"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = if (lang == AppLanguage.URDU) "بوائی کی تاریخ" else "Sowing date",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = uiState.settings.sowingDateIso,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Choose sowing date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WaterDrop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (lang == AppLanguage.URDU) "آبپاشی کا طریقہ" else "Irrigation type",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    IrrigationType.entries.forEach { method ->
                        val selected = uiState.settings.irrigationType == method
                        Surface(
                            onClick = { onIrrigationSelect(method) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("irrigation_option_${method.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLanguage.URDU) method.labelUr else method.labelEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.URDU) method.hintUr else method.hintEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Primary CTA
        item {
            uiState.planError?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Button(
                onClick = onBuildLivePlan,
                enabled = !uiState.isLoadingPlan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("build_weekly_plan_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                if (uiState.isLoadingPlan) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        if (lang == AppLanguage.URDU) "پیش گوئی حاصل کی جا رہی ہے…" else "Fetching 7-day forecast…"
                    )
                } else {
                    Text(
                        text = if (lang == AppLanguage.URDU) "ہفتہ وار زرعی منصوبہ بنائیں" else "Get 7-Day Action Plan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Sample test scenarios
        item {
            SectionCard(
                stepLabel = if (lang == AppLanguage.URDU) "نمونہ ٹیسٹ" else "SAMPLE DATA",
                title = if (lang == AppLanguage.URDU) "فوری آزمائیں (انٹرنیٹ کے بغیر بھی)" else "Try sample weather scenarios",
                icon = Icons.Outlined.Science,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    samples.forEach { sample ->
                        Surface(
                            onClick = { onLoadSample(sample) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sample_scenario_${sample.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLanguage.URDU) sample.titleUr else sample.titleEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.URDU) sample.subtitleUr else sample.subtitleEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Load sample",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            GuidanceDisclaimerBanner(language = lang)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SectionCard(
    stepLabel: String,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stepLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

private fun parseIsoToUtcMillis(iso: String): Long {
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        fmt.parse(iso)?.time ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
}

private fun formatUtcMillisToIso(millis: Long): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return fmt.format(Date(millis))
}
