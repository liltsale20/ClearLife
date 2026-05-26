package com.example.clearlife.features.sos

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
private fun appBackgroundColor() =
    if (isSystemInDarkTheme()) Color(0xFF0F172A)
    else Color(0xFFF4F8F6)

@Composable
private fun appCardColor() =
    if (isSystemInDarkTheme()) Color(0xFF1E293B)
    else Color.White

@Composable
private fun appTextPrimary() =
    if (isSystemInDarkTheme()) Color(0xFFF8FAFC)
    else Color(0xFF111827)

@Composable
private fun appTextSecondary() =
    if (isSystemInDarkTheme()) Color(0xFFCBD5E1)
    else Color(0xFF6B7280)

@Composable
private fun appGreenText() =
    if (isSystemInDarkTheme()) Color(0xFF86EFAC)
    else Color(0xFF166534)

@Composable
private fun appMotivationText() =
    if (isSystemInDarkTheme()) Color(0xFFE2E8F0)
    else Color(0xFF374151)

@Composable
private fun appBlueText() =
    if (isSystemInDarkTheme()) Color(0xFF60A5FA)
    else Color(0xFF2563EB)

@Composable
fun SosSupportScreen(
    tipoSfida: String,
    onBackClick: () -> Unit
) {
    var secondi by remember { mutableStateOf(60) }
    var mostraDialogEmozione by remember { mutableStateOf(false) }
    var emozioneScelta by remember { mutableStateOf<String?>(null) }

    val nomeSfida = when (tipoSfida) {
        "FUMO" -> "Fumo"
        "AZZARDO" -> "Gioco d’azzardo"
        "SOCIAL" -> "Social media"
        else -> "Alcol"
    }

    val messaggioPrincipale = when (tipoSfida) {
        "FUMO" -> "Non devi fumare adesso."
        "AZZARDO" -> "Non devi giocare adesso."
        "SOCIAL" -> "Non devi aprire i social adesso."
        else -> "Non devi bere adesso."
    }

    val testoTimer = when (tipoSfida) {
        "FUMO" -> "Respira. Aspetta. La voglia di fumare passerà."
        "AZZARDO" -> "Aspetta. Non puntare adesso. L’impulso passerà."
        "SOCIAL" -> "Aspetta. Non aprire l’app adesso. L’impulso passerà."
        else -> "Respira. Aspetta. L’impulso passerà."
    }

    LaunchedEffect(Unit) {
        while (secondi > 0) {
            delay(1000)
            secondi--
        }

        mostraDialogEmozione = true
    }

    val titoloMotivazionale = when (emozioneScelta) {
        "STRESS" -> "Lo stress non decide per te"
        "ANSIA" -> "L’ansia passerà"
        "SOLITUDINE" -> "Non sei solo"
        "NOIA" -> "La noia non è una ricaduta"
        else -> "Respira"
    }

    val testoMotivazionale = when (tipoSfida) {
        "FUMO" -> when (emozioneScelta) {
            "STRESS" -> "Fumare ti darebbe solo un sollievo momentaneo. Se resisti adesso, il tuo corpo ti ringrazierà."
            "ANSIA" -> "La voglia di fumare cresce e poi scende. Aspetta, respira, resta fermo."
            "SOLITUDINE" -> "Non sei solo in questo percorso. Ogni sigaretta evitata è una scelta a favore di te stesso."
            "NOIA" -> "La noia passerà. Cambia attività per qualche minuto e lascia scendere l’impulso."
            else -> "Aspetta 60 secondi. Non devi fumare adesso."
        }

        "AZZARDO" -> when (emozioneScelta) {
            "STRESS" -> "Giocare ora non risolve lo stress. Ti protegge di più fermarti e aspettare."
            "ANSIA" -> "L’impulso di puntare passerà. Non devi agire adesso."
            "SOLITUDINE" -> "Questo momento non decide il tuo valore. Puoi chiedere aiuto senza giocare."
            "NOIA" -> "La noia non merita i tuoi soldi. Fai passare qualche minuto."
            else -> "Aspetta 60 secondi. Non devi giocare adesso."
        }

        "SOCIAL" -> when (emozioneScelta) {
            "STRESS" -> "Aprire i social ora potrebbe aumentare lo stress. Fermati e respira."
            "ANSIA" -> "Non devi controllare tutto subito. Lascia passare l’impulso."
            "SOLITUDINE" -> "I social non sono l’unico modo per sentirti meno solo. Prenditi un momento reale."
            "NOIA" -> "La noia può diventare spazio per qualcosa di meglio."
            else -> "Aspetta 60 secondi. Non devi aprire i social adesso."
        }

        else -> when (emozioneScelta) {
            "STRESS" -> "Bere ti darebbe solo un sollievo momentaneo. Se resisti adesso, domani ti sveglierai più forte."
            "ANSIA" -> "L’ansia sale, raggiunge un picco e poi scende. Non devi obbedire all’impulso."
            "SOLITUDINE" -> "Questo momento difficile non definisce il tuo percorso. Hai già scelto di migliorarti."
            "NOIA" -> "La noia è solo uno spazio vuoto. Puoi riempirlo con qualcosa che ti fa bene."
            else -> "Aspetta 60 secondi. Non devi decidere adesso."
        }
    }

    val benefici = when (tipoSfida) {
        "FUMO" -> listOf(
            "Stai proteggendo i tuoi polmoni.",
            "Hai evitato una sigaretta.",
            "L’impulso perde forza se aspetti."
        )

        "AZZARDO" -> listOf(
            "Stai proteggendo i tuoi soldi.",
            "Non stai alimentando l’impulso.",
            "Ogni minuto senza giocare conta."
        )

        "SOCIAL" -> listOf(
            "Stai riprendendo controllo sul tuo tempo.",
            "Non stai cedendo all’automatismo.",
            "Puoi scegliere cosa fare davvero."
        )

        else -> listOf(
            "Il tuo corpo recupera energia.",
            "La tua mente resta più lucida.",
            "Non trasformi l’impulso in senso di colpa."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundColor())
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "SOS Support",
            style = MaterialTheme.typography.headlineMedium,
            color = appTextPrimary()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = nomeSfida,
            style = MaterialTheme.typography.titleMedium,
            color = appBlueText()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = messaggioPrincipale,
            style = MaterialTheme.typography.bodyMedium,
            color = appTextSecondary()
        )

        Spacer(modifier = Modifier.height(50.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = appCardColor()
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (secondi > 0) secondi.toString() else "0",
                    style = MaterialTheme.typography.displayLarge,
                    color = appBlueText()
                )

                Text(
                    text = "secondi",
                    color = appTextSecondary()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = testoTimer,
                    color = appGreenText(),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (emozioneScelta != null) {
            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = appCardColor()
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = titoloMotivazionale,
                        style = MaterialTheme.typography.titleLarge,
                        color = appTextPrimary()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = testoMotivazionale,
                        style = MaterialTheme.typography.bodyMedium,
                        color = appMotivationText()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    benefici.forEach { beneficio ->
                        Text(
                            text = "✓ $beneficio",
                            style = MaterialTheme.typography.bodyMedium,
                            color = appGreenText()
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = onBackClick,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Torna alla sfida",
                color = Color.White
            )
        }
    }

    if (mostraDialogEmozione) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text("Cosa stai provando?")
            },
            text = {
                Column {
                    listOf(
                        "STRESS" to "Stress",
                        "ANSIA" to "Ansia",
                        "SOLITUDINE" to "Solitudine",
                        "NOIA" to "Noia"
                    ).forEach { emozione ->
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                emozioneScelta = emozione.first
                                mostraDialogEmozione = false
                            }
                        ) {
                            Text(emozione.second)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            },
            confirmButton = {}
        )
    }
}