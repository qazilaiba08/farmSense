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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleanHands
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.config.FarmRulesConfig
import com.example.data.AppLanguage
import com.example.ui.components.GuidanceDisclaimerBanner

@Composable
fun ThresholdsScreen(
    language: AppLanguage,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (language == AppLanguage.URDU) "اصول اور حفاظتی حدیں" else "Rules & Safety Limits",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (language == AppLanguage.URDU) {
                        "تمام اصول ایک قابل ترمیم فائل FarmRulesConfig.kt میں رکھے گئے ہیں۔"
                    } else {
                        "All thresholds live in one editable config file: config/FarmRulesConfig.kt"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            ThresholdCard(
                icon = Icons.Outlined.WaterDrop,
                title = if (language == AppLanguage.URDU) "آبپاشی کے اصول" else "Irrigation rules",
                rows = listOf(
                    (if (language == AppLanguage.URDU) "آج کی بارش پر روکیں" else "Skip if rain today ≥") to "${FarmRulesConfig.RAIN_SKIP_TODAY_MM} mm",
                    (if (language == AppLanguage.URDU) "2 دن کی بارش پر روکیں" else "Skip if 2-day rain ≥") to "${FarmRulesConfig.RAIN_SKIP_TWO_DAY_MM} mm",
                    (if (language == AppLanguage.URDU) "بارش کا امکان حد" else "Rain chance pause") to "${FarmRulesConfig.RAIN_PROBABILITY_SKIP_PCT}% + ${FarmRulesConfig.RAIN_PROBABILITY_MIN_MM} mm",
                    (if (language == AppLanguage.URDU) "روزانہ پانی کی کمی" else "Daily water deficit") to "${FarmRulesConfig.WATER_DEFICIT_IRRIGATE_MM} mm",
                    (if (language == AppLanguage.URDU) "3 دن کی مجموعی کمی" else "3-day rolling deficit") to "${FarmRulesConfig.THREE_DAY_DEFICIT_IRRIGATE_MM} mm",
                ),
            )
        }

        item {
            ThresholdCard(
                icon = Icons.Outlined.CleanHands,
                title = if (language == AppLanguage.URDU) "سپرے کے موسمی اصول" else "Spray weather window",
                rows = listOf(
                    (if (language == AppLanguage.URDU) "زیادہ سے زیادہ ہوا" else "Max wind speed") to "${FarmRulesConfig.SPRAY_MAX_WIND_KMH} km/h",
                    (if (language == AppLanguage.URDU) "بارش حد" else "Max rain same day") to "${FarmRulesConfig.SPRAY_MAX_RAIN_TODAY_MM} mm",
                    (if (language == AppLanguage.URDU) "بارش کا امکان حد" else "Max rain probability") to "${FarmRulesConfig.SPRAY_MAX_RAIN_PROB_PCT}%",
                    (if (language == AppLanguage.URDU) "گرمی کی حد" else "Max temperature") to "${FarmRulesConfig.SPRAY_MAX_TEMP_C}°C",
                    (if (language == AppLanguage.URDU) "نمی کا محفوظ دائرہ" else "Humidity range") to "${FarmRulesConfig.SPRAY_MIN_HUMIDITY_PCT}–${FarmRulesConfig.SPRAY_MAX_HUMIDITY_PCT}%",
                ),
            )
        }

        item {
            ThresholdCard(
                icon = Icons.Outlined.Thermostat,
                title = if (language == AppLanguage.URDU) "گرمی اور کورے کے الرٹ (فصل کے مطابق)" else "Crop heat & frost alerts",
                rows = FarmRulesConfig.CROP_PROFILES.map { crop ->
                    crop.displayName(language) to "Heat ≥ ${crop.heatAlertC}°C · Frost ≤ ${crop.frostAlertC}°C"
                },
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (language == AppLanguage.URDU) "FarmSense کے حفاظتی اصول" else "FarmSense safety guardrails",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    BulletText(
                        if (language == AppLanguage.URDU) "• کوئی کیڑے مار دوا کا نام یا مقدار نہیں دی جاتی؛ ہمیشہ مقامی زرعی افسر سے رجوع کریں۔"
                        else "• Never suggests pesticide names, brands, or doses — always refers to a local agriculture officer."
                    )
                    BulletText(
                        if (language == AppLanguage.URDU) "• AI نئے موسمی اعداد نہیں بناتا اور اصولوں کے فیصلے تبدیل نہیں کرتا۔"
                        else "• Gemini never invents weather values or changes any rule output."
                    )
                    BulletText(
                        if (language == AppLanguage.URDU) "• اگر AI دستیاب نہ ہو تب بھی اصولوں پر مبنی مکمل منصوبہ نظر آتا ہے۔"
                        else "• If the AI explanation fails, the full rule-based plan remains visible."
                    )
                    BulletText(
                        if (language == AppLanguage.URDU) "• کوئی لاگ ان یا ڈیٹا بیس نہیں؛ سیٹنگز صرف آپ کے فون میں محفوظ رہتی ہیں۔"
                        else "• No paid service, login, or cloud database — settings stay saved on this device."
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onResetSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_settings_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(if (language == AppLanguage.URDU) "محفوظ شدہ سیٹنگز صاف کریں" else "Clear saved settings on device")
            }
        }

        item {
            GuidanceDisclaimerBanner(language = language)
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ThresholdCard(
    icon: ImageVector,
    title: String,
    rows: List<Pair<String, String>>,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))
            rows.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun BulletText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
    )
}
