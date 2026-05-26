package com.example.clearlife.features.challenges.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.clearlife.R
import com.example.clearlife.data.model.AppNotification

@Composable
private fun appCardColor() =
    if (isSystemInDarkTheme()) Color(0xFF1E293B) else Color.White

@Composable
private fun appTextPrimary() =
    if (isSystemInDarkTheme()) Color(0xFFF8FAFC) else Color(0xFF111827)

@Composable
private fun appTextSecondary() =
    if (isSystemInDarkTheme()) Color(0xFFCBD5E1) else Color(0xFF6B7280)

@Composable
private fun appContainerColor() =
    if (isSystemInDarkTheme()) Color(0xFF172554) else Color(0xFFEAF6FF)

@Composable
private fun appButtonUnselected() =
    if (isSystemInDarkTheme()) Color(0xFF334155) else Color.White

@Composable
fun MedaglieObiettivi(
    notifiche: List<AppNotification>
) {
    val soglie = listOf(1, 3, 7, 14, 30, 60, 90, 180, 365)

    var sfidaSelezionata by remember {
        mutableStateOf("alcol")
    }

    val medaglieSfida = notifiche.filter {
        it.type == "goal" &&
                it.id.contains("goal_${sfidaSelezionata}_")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = appContainerColor()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            Text(
                text = "TUTTI I PREMI",
                style = MaterialTheme.typography.titleLarge,
                color = appTextPrimary()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SfidaButton(
                    "alcol",
                    "Alcol",
                    sfidaSelezionata,
                    Modifier.weight(1f)
                ) {
                    sfidaSelezionata = "alcol"
                }

                SfidaButton(
                    "fumo",
                    "Fumo",
                    sfidaSelezionata,
                    Modifier.weight(1f)
                ) {
                    sfidaSelezionata = "fumo"
                }

                SfidaButton(
                    "social",
                    "Social",
                    sfidaSelezionata,
                    Modifier.weight(1f)
                ) {
                    sfidaSelezionata = "social"
                }

                SfidaButton(
                    "azzardo",
                    "Azzardo",
                    sfidaSelezionata,
                    Modifier.weight(1f)
                ) {
                    sfidaSelezionata = "azzardo"
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (medaglieSfida.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Non ci sono medaglie per questa sfida",
                        color = appTextSecondary()
                    )
                }

            } else {

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(330.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(soglie) { soglia ->

                        val raggiunto = medaglieSfida.any { notifica ->
                            notifica.id == "goal_${sfidaSelezionata}_${soglia}"
                        }

                        MedagliaItem(
                            soglia = soglia,
                            raggiunto = raggiunto
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SfidaButton(
    sfida: String,
    testo: String,
    sfidaSelezionata: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val selezionata = sfida == sfidaSelezionata

    Button(
        modifier = modifier.height(38.dp),
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor =
                if (selezionata)
                    Color(0xFFD9F99D)
                else
                    appButtonUnselected(),

            contentColor =
                if (isSystemInDarkTheme())
                    Color.White
                else
                    Color(0xFF111827)
        ),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(
            text = testo,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun MedagliaItem(
    soglia: Int,
    raggiunto: Boolean
) {

    val immagine = when (soglia) {
        1 -> R.drawable.medal_1
        3 -> R.drawable.medal_3
        7 -> R.drawable.medal_7
        14 -> R.drawable.medal_14
        30 -> R.drawable.medal_30
        60 -> R.drawable.medal_60
        90 -> R.drawable.medal_90
        180 -> R.drawable.medal_180
        365 -> R.drawable.medal_365
        else -> R.drawable.medal_1
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = appCardColor(),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(id = immagine),
                contentDescription = "$soglia giorni",
                modifier = Modifier
                    .size(72.dp)
                    .alpha(
                        if (raggiunto) 1f else 0.25f
                    )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$soglia giorni",
                color =
                    if (raggiunto)
                        appTextPrimary()
                    else
                        if (isSystemInDarkTheme())
                            Color(0xFF64748B)
                        else
                            Color(0xFF9CA3AF),

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}