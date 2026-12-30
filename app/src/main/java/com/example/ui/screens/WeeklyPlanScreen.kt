package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.CleanHands
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.SampleScenario
import com.example.ui.components.AiExplanationCard
import com.example.ui.components.DayPlanCard
import com.example.ui.components.GuidanceDisclaimerBanner
import com.example.ui.components.WeatherTrendChart
import com.example.ui.theme.ClayContainer
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.FrostBlue
import com.example.ui.theme.FrostContainer
import com.example.ui.theme.OnClayContainer
import com.example.ui.theme.OnSageContainer
import com.example.ui.theme.OnWheatContainer
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaAlert
import com.example.ui.theme.WheatContainer
import com.example.ui.util.PlanFormatter
import com.example.ui.viewmodel.FarmSenseUiState
import kotlin.math.roundToInt

@Composable
fun WeeklyPlanScreen(
    uiState: FarmSenseUiState,
    defaultSample: SampleScenario,
    onRetryAi: () -> Unit,
    onGoToPlanner: () -> Unit,
    onLoadSample: (SampleScenario) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lang = uiState.settings.language
    val plan = uiState.weeklyPlan

    if (plan == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(72.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Agriculture,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(18.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = if (lang == AppLanguage.URDU) {
                    "ابھی کوئی ہفتہ وار منصوبہ تیار نہیں"
                } else {
                    "No weekly plan yet"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (lang == AppLanguage.URDU) {
                    "پہلے سیٹ اپ میں جا کر اپنی جگہ اور فصل منتخب کریں، یا فوری نمونہ ڈیٹا کھولیں۔"
                } else {
                    "Search your village or city in Setup, or load a sample scenario to see how FarmSense plans a week."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onGoToPlanner,
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_go_planner_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(if (lang == AppLanguage.URDU) "سیٹ اپ کھولیں" else "Go to Setup")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { onLoadSample(defaultSample) },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_load_sample_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Science,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.URDU) "نمونہ منصوبہ دیکھیں" else "Preview Sample Plan")
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header summary card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = plan.place.displayLabel(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${plan.crop.displayName(lang)} · ${if (lang == AppLanguage.URDU) plan.growthStage.labelUr else plan.growthStage.labelEn} (${plan.daysAfterSowing} ${if (lang == AppLanguage.URDU) "دن" else "DAS"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${if (lang == AppLanguage.URDU) plan.irrigationType.labelUr else plan.irrigationType.labelEn} · ${plan.place.coordsLabel()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (plan.isSampleData) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = WheatContainer,
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.URDU) "نمونہ ڈیٹا" else "Sample",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnWheatContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // KPI Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.WaterDrop,
                            value = "${plan.irrigationDaysCount}",
                            label = if (lang == AppLanguage.URDU) "آبپاشی دن" else "Water days",
                            bg = FrostContainer,
                            tint = FrostBlue,
                        )
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.CleanHands,
                            value = "${plan.spraySafeDaysCount}",
                            label = if (lang == AppLanguage.URDU) "سپرے ممکن" else "Spray OK",
                            bg = SageContainer,
                            tint = FieldGreen,
                        )
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.WarningAmber,
                            value = "${plan.heatAlertCount + plan.frostAlertCount}",
                            label = if (lang == AppLanguage.URDU) "موسمی الرٹ" else "Alerts",
                            bg = if (plan.heatAlertCount + plan.frostAlertCount > 0) ClayContainer else MaterialTheme.colorScheme.surfaceVariant,
                            tint = if (plan.heatAlertCount + plan.frostAlertCount > 0) TerracottaAlert else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Grain,
                            value = "${plan.totalRainMm.roundToInt()}mm",
                            label = if (lang == AppLanguage.URDU) "کل بارش" else "7d rain",
                            bg = MaterialTheme.colorScheme.surfaceVariant,
                            tint = FrostBlue,
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Share on WhatsApp + Print View buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                val text = PlanFormatter.buildWhatsAppText(plan, lang, uiState.aiState)
                                PlanFormatter.shareOnWhatsApp(context, text)
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("share_whatsapp_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1F7A4D),
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (lang == AppLanguage.URDU) "واٹس ایپ شیئر" else "WhatsApp",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                PlanFormatter.printWeeklyPlan(context, plan, lang, uiState.aiState)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("print_plan_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Print,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (lang == AppLanguage.URDU) "پرنٹ" else "Print",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        // Alert highlight strip if heat or frost alerts exist
        if (plan.heatAlertCount > 0 || plan.frostAlertCount > 0) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ClayContainer,
                    border = BorderStroke(1.dp, TerracottaAlert.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = "Weather alert",
                            tint = TerracottaAlert,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = buildAlertSummary(plan.heatAlertCount, plan.frostAlertCount, lang),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OnClayContainer,
                        )
                    }
                }
            }
        }

        // Gemini explanation card (fallback-safe)
        item {
            AiExplanationCard(
                aiState = uiState.aiState,
                language = lang,
                onRetry = onRetryAi,
            )
        }

        // 7-day trend chart
        item {
            WeatherTrendChart(days = plan.days, language = lang)
        }

        // Section heading
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (lang == AppLanguage.URDU) "دن بہ دن کام اور وجہ" else "Day-by-day action plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (lang == AppLanguage.URDU) "تفصیل کے لیے ٹچ کریں" else "Tap day for reasons",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Day cards
        items(items = plan.days, key = { it.dateIso }) { day ->
            DayPlanCard(
                day = day,
                language = lang,
                initiallyExpanded = day.dayIndex == 0,
            )
        }

        // Persistent disclaimer footer
        item {
            Spacer(Modifier.height(2.dp))
            GuidanceDisclaimerBanner(language = lang)
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun KpiTile(
    icon: ImageVector,
    value: String,
    label: String,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnSageContainer.copy(alpha = 0.78f),
                maxLines = 1,
            )
        }
    }
}

private fun buildAlertSummary(heat: Int, frost: Int, lang: AppLanguage): String {
    return if (lang == AppLanguage.URDU) {
        val parts = mutableListOf<String>()
        if (heat > 0) parts += "$heat دن شدید گرمی کا الرٹ"
        if (frost > 0) parts += "$frost دن کورے کا خطرہ"
        "توجہ: اس ہفتے ${parts.joinToString(" اور ")} ہے۔"
    } else {
        val parts = mutableListOf<String>()
        if (heat > 0) parts += "$heat heat alert day(s)"
        if (frost > 0) parts += "$frost frost alert night(s)"
        "Watch out: ${parts.joinToString(" and ")} in this 7-day forecast."
    }
}
