package com.example.clearlife.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.clearlife.ChallengeViewModel
import java.util.concurrent.TimeUnit

@Composable
fun AlcolChallengeScreen(viewModel: ChallengeViewModel) {

    val sfida = viewModel.alcolChallenge.observeAsState().value

    val primoAccesso = sfida?.primoAccesso ?: true

    var spesaGiornaliera by remember { mutableStateOf("") }
    var litriGiornalieri by remember { mutableStateOf("") }

    var mostraDialogHoBevuto by remember { mutableStateOf(false) }
    var mostraModificaAbitudini by remember { mutableStateOf(false) }

    val soldiTotali = sfida?.soldiRisparmiatiTotali ?: 0.0
    val bicchieriTotali = sfida?.bicchieriEvitatiTotali ?: 0
    val ricaduteTotali = sfida?.ricaduteTotali ?: 0

    val dataInizioMillis =
        sfida?.dataInizio?.toDate()?.time ?: System.currentTimeMillis()

    val giorniSobri = TimeUnit.MILLISECONDS.toDays(
        System.currentTimeMillis() - dataInizioMillis
    ).toInt()

    val soldiRisparmiati =
        giorniSobri * (sfida?.spesaGiornalieraAlcol ?: 0.0)

    val bicchieriAlGiorno =
        (sfida?.litriGiornalieriAlcol ?: 0.0) / 0.125

    val bicchieriEvitati =
        (giorniSobri * bicchieriAlGiorno).toInt()

    LaunchedEffect(giorniSobri, soldiRisparmiati, bicchieriEvitati, primoAccesso) {
        if (!primoAccesso && sfida != null) {
            viewModel.aggiornaStatisticheCalcolateAlcol(
                giorniSobri = giorniSobri,
                soldiRisparmiati = soldiRisparmiati,
                bicchieriEvitati = bicchieriEvitati
            )
        }
    }

    if (primoAccesso) {
        AlcolSetupContent(
            spesaGiornaliera = spesaGiornaliera,
            //onSpesaChange è semplicemente la funzione che dice: quando cambia il testo della spesa, aggiorna la variabile.
            onSpesaChange = { spesaGiornaliera = it },
            litriGiornalieri = litriGiornalieri,
            //stessa cosa onLitriChange
            onLitriChange = { litriGiornalieri = it },
            onIniziaSfida = {
                val spesa = spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0
                val litri = litriGiornalieri.replace(",", ".").toDoubleOrNull() ?: 0.0

                viewModel.aggiornaDatiAlcol(spesa, litri)
            }
        )
    } else {
        AlcolProgressContent(
            giorniSobri = giorniSobri,
            soldiRisparmiati = soldiRisparmiati,
            bicchieriEvitati = bicchieriEvitati,
            soldiRisparmiatiTotali = soldiTotali,
            bicchieriEvitatiTotali = bicchieriTotali,
            ricaduteTotali = ricaduteTotali,
            onHoBevutoClick = {
                mostraDialogHoBevuto = true
            },
            onModificaAbitudiniClick = {
                spesaGiornaliera =
                    (sfida?.spesaGiornalieraAlcol ?: 0.0).toString()

                litriGiornalieri =
                    (sfida?.litriGiornalieriAlcol ?: 0.0).toString()

                mostraModificaAbitudini = true
            }
        )
    }

    if (mostraDialogHoBevuto) {
        AlertDialog(
            onDismissRequest = {
                mostraDialogHoBevuto = false
            },
            title = {
                Text("Hai bevuto?")
            },
            text = {
                Text(
                    "Il conteggio dei giorni sobri ripartirà da oggi. " +
                            "I progressi precedenti resteranno salvati nelle statistiche."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.registraRicadutaAlcol(
                            soldiAttuali = soldiRisparmiati,
                            bicchieriAttuali = bicchieriEvitati
                        )
                        mostraDialogHoBevuto = false
                    }
                ) {
                    Text("Conferma")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostraDialogHoBevuto = false
                    }
                ) {
                    Text("Annulla")
                }
            }
        )
    }

    if (mostraModificaAbitudini) {
        AlertDialog(
            onDismissRequest = {
                mostraModificaAbitudini = false
            },
            title = {
                Text("Modifica abitudini")
            },
            text = {
                Column {
                    Text("Questa modifica non azzera i tuoi giorni sobri.")

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = spesaGiornaliera,
                        onValueChange = { spesaGiornaliera = it },
                        label = { Text("Spesa giornaliera (€)") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = litriGiornalieri,
                        onValueChange = { litriGiornalieri = it },
                        label = { Text("Litri bevuti al giorno") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val spesa = spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val litri = litriGiornalieri.replace(",", ".").toDoubleOrNull() ?: 0.0

                        viewModel.aggiornaDatiAlcol(spesa, litri)
                        mostraModificaAbitudini = false
                    }
                ) {
                    Text("Salva")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostraModificaAbitudini = false
                    }
                ) {
                    Text("Chiudi")
                }
            }
        )
    }
}

@Composable
private fun AlcolSetupContent(
    spesaGiornaliera: String,
    onSpesaChange: (String) -> Unit,
    litriGiornalieri: String,
    onLitriChange: (String) -> Unit,
    onIniziaSfida: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "🍃",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Sfida Alcol",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF111827)
        )

        Text(
            text = "Imposta le tue abitudini per iniziare il tuo percorso.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF6B7280)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = spesaGiornaliera,
                    onValueChange = onSpesaChange,
                    label = { Text("Spesa giornaliera (€)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = litriGiornalieri,
                    onValueChange = onLitriChange,
                    label = { Text("Litri bevuti al giorno") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF7EF))
                ) {
                    Text(
                        text = "💡 Questi dati serviranno per calcolare soldi risparmiati e bicchieri evitati.",
                        modifier = Modifier.padding(14.dp),
                        color = Color(0xFF166534)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            onClick = onIniziaSfida
        ) {
            Text("Inizia sfida")
        }
    }
}

@Composable
private fun AlcolProgressContent(
    giorniSobri: Int,
    soldiRisparmiati: Double,
    bicchieriEvitati: Int,

    // Totali storici salvati su Firebase.
    // Questi NON si azzerano quando l’utente preme "Ho bevuto".
    soldiRisparmiatiTotali: Double,
    bicchieriEvitatiTotali: Int,
    ricaduteTotali: Int,

    onHoBevutoClick: () -> Unit,
    onModificaAbitudiniClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sfida Alcol",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF1F2937)
        )

        Text(
            text = "Continua così, ogni giorno conta! 💚",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF166534)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // CARD PRINCIPALE: streak attuale, cioè i giorni sobri correnti.
        // Questa riparte da 0 quando l’utente preme "Ho bevuto".
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🔥", style = MaterialTheme.typography.headlineLarge)

                Text(
                    text = giorniSobri.toString(),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color(0xFF166534)
                )

                Text(
                    text = "Giorni sobri",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF111827)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // STATISTICHE DELLA STREAK ATTUALE.
        // Dipendono dai giorni sobri correnti, quindi si azzerano dopo una ricaduta.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SmallStatCard(
                modifier = Modifier.weight(1f),
                icon = "💰",
                value = "€ %.2f".format(soldiRisparmiati),
                label = "Risparmiati ora"
            )

            SmallStatCard(
                modifier = Modifier.weight(1f),
                icon = "🥤",
                value = bicchieriEvitati.toString(),
                label = "Evitati ora"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SEZIONE TOTALI STORICI.
        // Questi valori vengono salvati quando l’utente conferma una ricaduta.
        Text(
            text = "Totali storici",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF1F2937),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SmallStatCard(
                modifier = Modifier.weight(1f),
                icon = "🏦",
                value = "€ %.2f".format(soldiRisparmiatiTotali),
                label = "Totale salvato"
            )

            SmallStatCard(
                modifier = Modifier.weight(1f),
                icon = "📊",
                value = bicchieriEvitatiTotali.toString(),
                label = "Bicchieri totali"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SmallStatCard(
            modifier = Modifier.fillMaxWidth(),
            icon = "⚠️",
            value = ricaduteTotali.toString(),
            label = "Ricadute registrate"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Bottone ricaduta: non modifica direttamente la UI.
        // Apre il dialog di conferma, poi il ViewModel aggiorna Firebase.
        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(15.dp),
            onClick = onHoBevutoClick,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFDC2626)
            )
        ) {
            Text("Ho bevuto")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Modifica solo le abitudini di riferimento.
        // Non deve azzerare i giorni sobri.
        TextButton(
            onClick = onModificaAbitudiniClick
        ) {
            Text("✎ Modifica abitudini")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SmallStatCard(
    modifier: Modifier = Modifier,
    icon: String,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF166534)
            )

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6B7280)
            )
        }
    }
}