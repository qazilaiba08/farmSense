package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiExplanationState
import com.example.data.AppLanguage

@Composable
fun AiExplanationCard(
    aiState: AiExplanationState,
    language: AppLanguage,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFallback = aiState is AiExplanationState.FallbackOnly
    val containerColor = if (isFallback) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    }
    val borderColor = if (isFallback) {
        MaterialTheme.colorScheme.outline
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_explanation_card"),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isFallback) Icons.Outlined.CloudOff else Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = if (isFallback) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = if (language == AppLanguage.URDU) {
                                "آسان الفاظ میں خلاصہ"
                            } else {
                                "Plain-language summary"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (aiState is AiExplanationState.Success) {
                                if (language == AppLanguage.URDU) {
                                    "Gemini Flash-Lite سے تشریح · اصول تبدیل نہیں ہوئے"
                                } else {
                                    "Explained by ${aiState.modelUsed} · rule results unchanged"
                                }
                            } else if (isFallback) {
                                if (language == AppLanguage.URDU) {
                                    "صرف اصولوں پر مبنی منصوبہ فعال ہے"
                                } else {
                                    "Rule-based fallback mode active"
                                }
                            } else {
                                if (language == AppLanguage.URDU) {
                                    "صرف فراہم کردہ موسمی اعداد کی وضاحت"
                                } else {
                                    "Uses only verified rule outputs & weather data"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (aiState is AiExplanationState.FallbackOnly || aiState is AiExplanationState.Success) {
                    TextButton(
                        onClick = onRetry,
                        modifier = Modifier.testTag("ai_retry_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh summary",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(
                            text = if (language == AppLanguage.URDU) "دوبارہ" else "Retry",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = aiState,
                label = "ai_summary_state",
            ) { state ->
                when (state) {
                    AiExplanationState.Idle -> {
                        Text(
                            text = if (language == AppLanguage.URDU) {
                                "منصوبہ تیار ہونے پر آسان خلاصہ یہاں دکھایا جائے گا۔"
                            } else {
                                "Build or load a plan to see a plain-language explanation."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    AiExplanationState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = if (language == AppLanguage.URDU) {
                                    "آسان خلاصہ لکھا جا رہا ہے… نیچے پورا منصوبہ تیار ہے"
                                } else {
                                    "Writing a simple summary… your rule-based plan is ready below."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    is AiExplanationState.Streaming -> {
                        Text(
                            text = state.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    is AiExplanationState.Success -> {
                        Text(
                            text = state.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    is AiExplanationState.FallbackOnly -> {
                        Text(
                            text = state.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
