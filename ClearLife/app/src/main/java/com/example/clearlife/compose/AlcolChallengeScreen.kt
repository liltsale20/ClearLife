package com.example.clearlife.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clearlife.ChallengeViewModel
import java.util.concurrent.TimeUnit

@Composable
fun AlcolChallengeScreen(viewModel: ChallengeViewModel) {

    val sfida = viewModel.alcolChallenge.observeAsState().value

    var spesaGiornaliera by remember { mutableStateOf("") }
    var litriGiornalieri by remember { mutableStateOf("") }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Sfida Alcol",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Giorni sobri")
                Text(
                    text = "$giorniSobri",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Soldi risparmiati")
                Text(
                    text = "€ %.2f".format(soldiRisparmiati),
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Bicchieri evitati")
                Text(
                    text = "$bicchieriEvitati",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = spesaGiornaliera,
            onValueChange = { spesaGiornaliera = it },
            label = { Text("Spesa giornaliera alcol (€)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = litriGiornalieri,
            onValueChange = { litriGiornalieri = it },
            label = { Text("Litri bevuti al giorno") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val spesa = spesaGiornaliera.toDoubleOrNull() ?: 0.0
                val litri = litriGiornalieri.toDoubleOrNull() ?: 0.0

                viewModel.aggiornaDatiAlcol(spesa, litri)
            }
        ) {
            Text("Salva dati")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                viewModel.azzeraGiorniAlcol()
            }
        ) {
            Text("Ho bevuto, azzera giorni")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}