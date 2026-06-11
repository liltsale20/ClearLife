package com.example.clearlife.features.challenges.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke

@Composable
fun ShieldStatusCard(
    giorniBuonaCondotta: Int,
    modifier: Modifier = Modifier
) {
    val isShieldActive = giorniBuonaCondotta >= 3
    val progress = (giorniBuonaCondotta.coerceAtMost(3).toFloat() / 3f)
    val animatedProgress by animateFloatAsState(targetValue = progress)
    
    val isDark = isSystemInDarkTheme()
    val activeColor = if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
    val containerColor = if (isShieldActive) {
        if (isDark) Color(0xFF2D1401) else Color(0xFFFFF7E6)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            if (isShieldActive) activeColor else MaterialTheme.colorScheme.outline
        ),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isShieldActive) "🛡️" else "⏳",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isShieldActive) "Scudo di Salvataggio ATTIVO" else "Caricamento Scudo",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isShieldActive) activeColor else MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (isShieldActive) {
                    Text(
                        text = "La tua prossima ricaduta non azzererà lo streak, ma toglierà solo 24 ore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "$giorniBuonaCondotta di 3 giorni di buona condotta necessari.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = activeColor,
                        trackColor = activeColor.copy(alpha = 0.2f),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
        }
    }
}
