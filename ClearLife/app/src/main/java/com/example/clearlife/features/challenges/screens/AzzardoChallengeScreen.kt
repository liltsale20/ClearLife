package com.example.clearlife.features.challenges.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.clearlife.features.challenges.ChallengePreviewActivity
import com.example.clearlife.features.challenges.ChallengeViewModel
import com.example.clearlife.features.appblock.AccessibilityDisclosureDialog
import com.example.clearlife.features.sos.SosSupportActivity
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

data class AzzardoAppItem(
    val nome: String,
    val packageName: String
)

@Composable
fun AzzardoChallengeScreen(viewModel: ChallengeViewModel) {
    val context = LocalContext.current
    val sfida = viewModel.azzardoChallenge.observeAsState().value
    val primoAccesso = sfida?.primoAccesso ?: true

    var spesaGiornaliera by remember { mutableStateOf("") }
    var mostraDialogHoGiocato by remember { mutableStateOf(false) }
    var mostraModificaAbitudini by remember { mutableStateOf(false) }
    var mostraBloccoApp by remember { mutableStateOf(false) }

    var soldiSpesiRicaduta by remember { mutableStateOf("") }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val dataInizioMillis =
        sfida?.dataInizio?.toDate()?.time ?: System.currentTimeMillis()

    val differenzaMillis = nowMillis - dataInizioMillis

    val giorniPuliti =
        TimeUnit.MILLISECONDS.toDays(differenzaMillis).toInt()

    val orePulite =
        TimeUnit.MILLISECONDS.toHours(differenzaMillis).toInt() % 24

    val minutiPuliti =
        TimeUnit.MILLISECONDS.toMinutes(differenzaMillis).toInt() % 60

    val secondiPuliti =
        TimeUnit.MILLISECONDS.toSeconds(differenzaMillis).toInt() % 60

    val soldiRisparmiati =
        giorniPuliti * (sfida?.spesaGiornalieraAzzardo ?: 0.0)

    when {
        primoAccesso -> {
            AzzardoSetupContent(
                spesaGiornaliera = spesaGiornaliera,
                onSpesaChange = { spesaGiornaliera = it },
                onIniziaSfida = {
                    val spesa =
                        spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0

                    viewModel.aggiornaDatiAzzardo(
                        spesaGiornaliera = spesa
                    )
                }
            )
        }

        mostraBloccoApp -> {
            AzzardoBloccoAppContent(
                viewModel = viewModel,
                onBack = {
                    mostraBloccoApp = false
                }
            )
        }

        else -> {
            AzzardoProgressContent(
                giorniPuliti = giorniPuliti,
                orePulite = orePulite,
                minutiPuliti = minutiPuliti,
                secondiPuliti = secondiPuliti,
                soldiRisparmiati = soldiRisparmiati,
                onHoGiocatoClick = {
                    mostraDialogHoGiocato = true
                },
                onModificaAbitudiniClick = {
                    spesaGiornaliera =
                        (sfida?.spesaGiornalieraAzzardo ?: 0.0).toString()

                    mostraModificaAbitudini = true
                },
                onBloccaAppClick = {
                    mostraBloccoApp = true
                }
            )
        }
    }

    if (mostraDialogHoGiocato) {
        AlertDialog(
            onDismissRequest = { mostraDialogHoGiocato = false },
            title = { Text("Hai giocato?") },
            text = {
                Column {
                    Text(
                        "Il conteggio dei giorni senza gioco ripartirà da oggi. " +
                                "I progressi precedenti resteranno salvati nelle statistiche."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = soldiSpesiRicaduta,
                        onValueChange = { soldiSpesiRicaduta = it },
                        label = { Text("Soldi spesi (€)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val soldiSpesi =
                            soldiSpesiRicaduta.replace(",", ".").toDoubleOrNull() ?: 0.0

                        viewModel.registraRicadutaAzzardo(
                            giorniAttuali = giorniPuliti,
                            soldiAttuali = soldiRisparmiati,
                            soldiSpesiRicaduta = soldiSpesi
                        )

                        soldiSpesiRicaduta = ""
                        mostraDialogHoGiocato = false
                    }
                ) {
                    Text("Conferma")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostraDialogHoGiocato = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    if (mostraModificaAbitudini) {
        AlertDialog(
            onDismissRequest = { mostraModificaAbitudini = false },
            title = { Text("Modifica abitudini") },
            text = {
                Column {
                    Text("Questa modifica non azzera i tuoi giorni senza gioco.")

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = spesaGiornaliera,
                        onValueChange = { spesaGiornaliera = it },
                        label = { Text("Spesa giornaliera (€)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val spesa =
                            spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0

                        viewModel.aggiornaDatiAzzardo(
                            spesaGiornaliera = spesa
                        )

                        mostraModificaAbitudini = false
                    }
                ) {
                    Text("Salva")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostraModificaAbitudini = false }) {
                    Text("Chiudi")
                }
            }
        )
    }
}

@Composable
private fun AzzardoSetupContent(
    spesaGiornaliera: String,
    onSpesaChange: (String) -> Unit,
    onIniziaSfida: () -> Unit
) {
    var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "🎰",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Sfida Gioco d'Azzardo",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Imposta quanto spendevi mediamente al giorno.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = spesaGiornaliera,
                    onValueChange = onSpesaChange,
                    label = { Text("Spesa giornaliera (€)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Text(
                        text = "💡 Questo dato serviranno per calcolare i soldi risparmiati.",
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        InformativaButton("Azzardo")

        Spacer(modifier = Modifier.height(14.dp))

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
private fun AzzardoProgressContent(
    giorniPuliti: Int,
    orePulite: Int,
    minutiPuliti: Int,
    secondiPuliti: Int,
    soldiRisparmiati: Double,
    onHoGiocatoClick: () -> Unit,
    onModificaAbitudiniClick: () -> Unit,
    onBloccaAppClick: () -> Unit
) {
    val context = LocalContext.current

    var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Gioco d'Azzardo",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(34.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Stay Strong",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "\"Ogni giorno libero è una vittoria.\"",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = "%02d : %02d : %02d : %02d".format(
                        giorniPuliti,
                        orePulite,
                        minutiPuliti,
                        secondiPuliti
                    ),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "DAYS   HRS   MINS   SECS",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "€ %.2f risparmiati".format(soldiRisparmiati),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF16A34A)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        InformativaButton("Azzardo")

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = {
                val intent = Intent(context, SosSupportActivity::class.java)
                intent.putExtra("tipoSfida", "AZZARDO")
                context.startActivity(intent)
            }
        ) {
            Text("SOS SUPPORT")
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = onHoGiocatoClick,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFDC2626)
            )
        ) {
            Text("Ho giocato")
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = onBloccaAppClick
        ) {
            Text("Blocca app")
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onModificaAbitudiniClick) {
            Text("Modifica abitudini")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AzzardoBloccoAppContent(
    viewModel: ChallengeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sfida = viewModel.azzardoChallenge.observeAsState().value

    val appDisponibili = listOf(
        AzzardoAppItem("Snai", "it.snai.app"),
        AzzardoAppItem("Sisal", "it.sisal.sport"),
        AzzardoAppItem("Bet365", "com.bet365.sportsbook"),
        AzzardoAppItem("Eurobet", "com.nexse.mobile.bos.eurobet"),
        AzzardoAppItem("PokerStars", "com.pyrsoftware.pokerstars"),
        AzzardoAppItem("Lottomatica", "it.lottomatica.android"),
        AzzardoAppItem("GoldBet", "it.goldbet.app"),
        AzzardoAppItem("Bwin", "com.bwin.sports")
    )

    var appSelezionate by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var bloccoAttivo by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(sfida) {
        sfida?.let {
            appSelezionate = it.appBloccate
            bloccoAttivo = it.bloccoAttivo

            salvaBloccoAzzardoLocale(
                context = context,
                appBloccate = appSelezionate,
                bloccoAttivo = bloccoAttivo
            )
        }
    }

    var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(
            modifier = Modifier.align(Alignment.Start),
            onClick = onBack
        ) {
            Text("← Torna alla sfida")
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "🎰 Blocca app di gioco",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Scegli le app di scommesse e gioco d'azzardo che vuoi bloccare.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Blocco attivo",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Se attivo, le app selezionate verranno bloccate.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = bloccoAttivo,
                    onCheckedChange = { checked ->
                        bloccoAttivo = checked

                        salvaBloccoAzzardoLocale(
                            context = context,
                            appBloccate = appSelezionate,
                            bloccoAttivo = bloccoAttivo
                        )

                        viewModel.aggiornaAppBloccateAzzardo(
                            appBloccate = appSelezionate,
                            bloccoAttivo = bloccoAttivo
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        appDisponibili.forEach { app ->
            val checked = appSelezionate.contains(app.packageName)

            AzzardoAppRow(
                app = app,
                checked = checked,
                onCheckedChange = { isChecked ->
                    appSelezionate = if (isChecked) {
                        appSelezionate + app.packageName
                    } else {
                        appSelezionate - app.packageName
                    }

                    salvaBloccoAzzardoLocale(
                        context = context,
                        appBloccate = appSelezionate,
                        bloccoAttivo = bloccoAttivo
                    )

                    viewModel.aggiornaAppBloccateAzzardo(
                        appBloccate = appSelezionate,
                        bloccoAttivo = bloccoAttivo
                    )
                }
            )

            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(22.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            onClick = {
                showDisclosure = true
            }
        ) {
            Text("Abilita servizio blocco app")
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "App selezionate: ${appSelezionate.size}",
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun AzzardoAppRow(
    app: AzzardoAppItem,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val context = LocalContext.current

    val icon = remember(app.packageName) {
        try {
            context.packageManager
                .getApplicationIcon(app.packageName)
                .toBitmap()
                .asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = app.nome,
                    modifier = Modifier.size(38.dp)
                )
            } else {
                Text(
                    text = "🎰",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Spacer(Modifier.width(14.dp))

            var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.nome,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = app.packageName,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

private fun salvaBloccoAzzardoLocale(
    context: Context,
    appBloccate: List<String>,
    bloccoAttivo: Boolean
) {
    context.getSharedPreferences("azzardo_block", Context.MODE_PRIVATE)
        .edit()
        .putStringSet("appBloccate", appBloccate.toSet())
        .putBoolean("bloccoAttivo", bloccoAttivo)
        .apply()
}

@Composable
private fun InformativaButton(nomeSfida: String) {
    val context = LocalContext.current

    Button(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        onClick = {
            val intent = Intent(context, ChallengePreviewActivity::class.java)
            intent.putExtra("nomeSfida", nomeSfida)
            context.startActivity(intent)
        }
    ) {
        Text("Informativa")
    }
}
