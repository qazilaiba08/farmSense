package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.CleanHands
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActionCategory
import com.example.data.ActionSeverity
import com.example.data.AppLanguage
import com.example.data.DayActionPlan
import com.example.data.RuleAction
import com.example.ui.theme.ClayContainer
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.FrostBlue
import com.example.ui.theme.FrostContainer
import com.example.ui.theme.HarvestAmber
import com.example.ui.theme.OnClayContainer
import com.example.ui.theme.OnFrostContainer
import com.example.ui.theme.OnSageContainer
import com.example.ui.theme.OnWheatContainer
import com.example.ui.theme.SageContainer
import com.example.ui.theme.TerracottaAlert
import com.example.ui.theme.WheatContainer
import com.example.ui.util.PlanFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayPlanCard(
    day: DayActionPlan,
    language: AppLanguage,
    initiallyExpanded: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable(day.dateIso) { mutableStateOf(initiallyExpanded) }
    val w = day.weather
    val hasAlert = day.actions.any { it.severity == ActionSeverity.ALERT }
    val borderColor = if (hasAlert) {
        TerracottaAlert.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        onClick = { expanded = !expanded },
        modifier = modifier
            .fillMaxWidth()
            .testTag("day_plan_card_${day.dayIndex}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (hasAlert) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (hasAlert) 2.dp else 0.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = PlanFormatter.formatShortDate(day.dateIso),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (day.dayIndex == 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = if (language == AppLanguage.URDU) "آج" else "Today",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${fmt1(w.tempMinC)}–${fmt1(w.tempMaxC)}°C  ·  ${if (language == AppLanguage.URDU) "بارش" else "Rain"} ${fmt1(w.precipitationMm)} mm (${w.precipitationProbabilityPct}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse day details" else "Expand day details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.height(10.dp))

            // Compact action badge chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                day.actions.forEach { action ->
                    ActionBadgeChip(action = action, language = language)
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(10.dp))

                    // Weather metrics strip
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        MetricMini(Icons.Outlined.Thermostat, "${fmt1(w.tempMaxC)}° / ${fmt1(w.tempMinC)}°C")
                        MetricMini(Icons.Outlined.Grain, "${fmt1(w.precipitationMm)} mm")
                        MetricMini(Icons.Outlined.Air, "${fmt1(w.windSpeedMaxKmh)} km/h")
                        MetricMini(Icons.Outlined.Opacity, "${w.humidityMeanPct}%")
                        MetricMini(Icons.Outlined.WbSunny, "ET₀ ${fmt1(w.evapotranspirationMm)} mm")
                    }

                    Spacer(Modifier.height(12.dp))

                    // Detailed action rows with reason for each action
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        day.actions.forEach { action ->
                            ActionReasonRow(action = action, language = language)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionBadgeChip(action: RuleAction, language: AppLanguage) {
    val style = resolveActionVisual(action)
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = style.bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.accent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = action.title(language),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = style.text,
            )
        }
    }
}

@Composable
private fun ActionReasonRow(action: RuleAction, language: AppLanguage) {
    val style = resolveActionVisual(action)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(style.bg.copy(alpha = 0.6f))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(style.accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.accent,
                modifier = Modifier.size(16.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = action.title(language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = style.text,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = action.reason(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
            )
        }
    }
}

@Composable
private fun MetricMini(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class ActionVisual(
    val icon: ImageVector,
    val accent: Color,
    val bg: Color,
    val text: Color,
)

private fun resolveActionVisual(action: RuleAction): ActionVisual {
    val icon = when (action.category) {
        ActionCategory.IRRIGATION -> Icons.Outlined.WaterDrop
        ActionCategory.SPRAY -> Icons.Outlined.CleanHands
        ActionCategory.HEAT -> Icons.Outlined.WbSunny
        ActionCategory.FROST -> Icons.Outlined.AcUnit
        ActionCategory.SCOUT -> Icons.Outlined.Search
    }
    return when {
        action.category == ActionCategory.FROST -> ActionVisual(icon, FrostBlue, FrostContainer, OnFrostContainer)
        action.severity == ActionSeverity.ALERT -> ActionVisual(icon, TerracottaAlert, ClayContainer, OnClayContainer)
        action.severity == ActionSeverity.CAUTION -> ActionVisual(icon, HarvestAmber, WheatContainer, OnWheatContainer)
        action.severity == ActionSeverity.SAFE -> ActionVisual(icon, FieldGreen, SageContainer, OnSageContainer)
        else -> ActionVisual(icon, FrostBlue, FrostContainer, OnFrostContainer)
    }
}

private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)
