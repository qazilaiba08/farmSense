package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.DayActionPlan
import com.example.ui.theme.FrostBlue
import com.example.ui.theme.TerracottaAlert
import com.example.ui.util.PlanFormatter
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Compact 7-day temperature range line & rain bar visual drawn with Compose Canvas.
 */
@Composable
fun WeatherTrendChart(
    days: List<DayActionPlan>,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    if (days.isEmpty()) return

    val maxTempLineColor = TerracottaAlert
    val minTempLineColor = FrostBlue
    val rainBarColor = Color(0xFF4A9BD1).copy(alpha = 0.45f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShowChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (language == AppLanguage.URDU) {
                            "7 دن کا درجہ حرارت اور بارش"
                        } else {
                            "7-day temp & rain outlook"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendLabel(color = maxTempLineColor, label = if (language == AppLanguage.URDU) "زیادہ" else "High")
                    LegendLabel(color = minTempLineColor, label = if (language == AppLanguage.URDU) "کم" else "Low")
                    LegendLabel(color = Color(0xFF4A9BD1), label = if (language == AppLanguage.URDU) "بارش" else "Rain")
                }
            }

            Spacer(Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                val count = days.size
                val topPad = 14.dp.toPx()
                val bottomPad = 10.dp.toPx()
                val chartH = size.height - topPad - bottomPad
                val slotW = size.width / count

                val globalMin = days.minOf { it.weather.tempMinC } - 2.0
                val globalMax = days.maxOf { it.weather.tempMaxC } + 2.0
                val tempSpan = max(1.0, globalMax - globalMin)
                val maxRain = max(10.0, days.maxOf { it.weather.precipitationMm })

                // Subtle horizontal reference lines
                for (i in 0..2) {
                    val y = topPad + (chartH * i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                // Rain bars at bottom
                days.forEachIndexed { idx, day ->
                    val rain = day.weather.precipitationMm
                    if (rain > 0.0) {
                        val barH = ((rain / maxRain) * (chartH * 0.55f)).toFloat().coerceAtLeast(4.dp.toPx())
                        val barW = slotW * 0.44f
                        val cx = idx * slotW + slotW / 2f
                        drawRoundRect(
                            color = rainBarColor,
                            topLeft = Offset(cx - barW / 2f, topPad + chartH - barH),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                }

                fun tempToY(temp: Double): Float {
                    val norm = (temp - globalMin) / tempSpan
                    return (topPad + chartH - norm * chartH).toFloat()
                }

                val highPath = Path()
                val lowPath = Path()
                days.forEachIndexed { idx, day ->
                    val cx = idx * slotW + slotW / 2f
                    val yMax = tempToY(day.weather.tempMaxC)
                    val yMin = tempToY(day.weather.tempMinC)
                    if (idx == 0) {
                        highPath.moveTo(cx, yMax)
                        lowPath.moveTo(cx, yMin)
                    } else {
                        highPath.lineTo(cx, yMax)
                        lowPath.lineTo(cx, yMin)
                    }
                }

                drawPath(
                    path = highPath,
                    color = maxTempLineColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = lowPath,
                    color = minTempLineColor,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                )

                days.forEachIndexed { idx, day ->
                    val cx = idx * slotW + slotW / 2f
                    drawCircle(
                        color = maxTempLineColor,
                        radius = 3.8.dp.toPx(),
                        center = Offset(cx, tempToY(day.weather.tempMaxC)),
                    )
                    drawCircle(
                        color = minTempLineColor,
                        radius = 3.3.dp.toPx(),
                        center = Offset(cx, tempToY(day.weather.tempMinC)),
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                days.forEach { day ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = PlanFormatter.formatShortWeekday(day.dateIso),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${day.weather.tempMaxC.roundToInt()}°/${day.weather.tempMinC.roundToInt()}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (day.weather.precipitationMm >= 0.5) {
                            Text(
                                text = "${day.weather.precipitationMm.roundToInt()}mm",
                                style = MaterialTheme.typography.labelSmall,
                                color = FrostBlue,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendLabel(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = color)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
