package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.ui.theme.HarvestAmber
import com.example.ui.theme.OnWheatContainer
import com.example.ui.theme.WheatContainer

@Composable
fun GuidanceDisclaimerBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = WheatContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, HarvestAmber.copy(alpha = 0.30f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = HarvestAmber,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (language == AppLanguage.URDU) {
                        "صرف رہنمائی — ضمانت نہیں"
                    } else {
                        "Guidance only — not a guarantee"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnWheatContainer,
                )
                Text(
                    text = if (language == AppLanguage.URDU) {
                        "کوئی بھی فیصلہ کرنے سے پہلے اپنی مٹی اور فصل چیک کریں۔ FarmSense کسی دوا کا نام یا مقدار نہیں بتاتا؛ بیماری یا کیڑوں کے لیے مقامی زرعی افسر سے مشورہ کریں۔"
                    } else {
                        "Always check your soil and crop before acting. FarmSense never gives pesticide names or doses — consult your local agriculture officer for pest or disease products."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OnWheatContainer.copy(alpha = 0.9f),
                )
            }
        }
    }
}
