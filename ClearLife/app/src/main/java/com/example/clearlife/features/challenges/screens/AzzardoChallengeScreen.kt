package com.example.clearlife.features.challenges.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.clearlife.features.challenges.ChallengePreviewActivity
import com.example.clearlife.features.challenges.ChallengeViewModel
import com.example.clearlife.features.challenges.components.ShieldStatusCard
import com.example.clearlife.features.appblock.AccessibilityDisclosureDialog
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.features.sos.SosSupportActivity
import com.example.clearlife.utils.AccessibilityUtils
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

data class AzzardoAppItem(
    val nome: String,
    val packageName: String
)

@Composable
fun AzzardoChallengeScreen(viewModel: ChallengeViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sfida = viewModel.azzardoChallenge.observeAsState().value
    val primoAccesso = sfida?.primoAccesso ?: true

    var isAccessibilityEnabled by remember {
        mutableStateOf(AccessibilityUtils.isServiceEnabled(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isAccessibilityEnabled = AccessibilityUtils.isServiceEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val appDisponibili = listOf(
        AzzardoAppItem("Snai", "com.game360.snai"),
        AzzardoAppItem("Sisal", "com.mobenga.sisal"),
        AzzardoAppItem("Bet365", "com.bet365Wrapper.Bet365_Application"),
        AzzardoAppItem("Eurobet", "com.nexse.mobile.bos.eurobet"),
        AzzardoAppItem("PokerStars", "com.pyrsoftware.pokerstars.it"),
        AzzardoAppItem("Lottomatica", "it.ltmc.scommesse"),
        AzzardoAppItem("GoldBet", "com.nexse.mobile.bos.goldbet"),
        AzzardoAppItem("Bwin", "com.bwinlabs.betdroid_it")
    )

    var appSelezionate by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var bloccoAttivo by remember {
        mutableStateOf(false)
    }

    var showDisclosure by remember { mutableStateOf(false) }

    LaunchedEffect(sfida, isAccessibilityEnabled) {
        sfida?.let {
            appSelezionate = it.appBloccate
            val statoValidato = it.bloccoAttivo && isAccessibilityEnabled
            bloccoAttivo = statoValidato

            if (it.bloccoAttivo && !isAccessibilityEnabled) {
                viewModel.aggiornaAppBloccateAzzardo(it.appBloccate, false)
            }

            salvaBloccoAzzardoLocale(
                context = context,
                appBloccate = appSelezionate,
                bloccoAttivo = statoValidato
            )
        }
    }

    var spesaGiornaliera by remember { mutableStateOf("") }
    var mostraDialogHoGiocato by remember { mutableStateOf(false) }
    var mostraModificaAbitudini by remember { mutableStateOf(false) }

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

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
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
                        onValueChange = {
                            if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                                soldiSpesiRicaduta = it
                            }
                        },
                        label = { Text("Soldi spesi (€)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val soldiSpesi =
                            soldiSpesiRicaduta.replace(",", ".").toDoubleOrNull() ?: 0.0

                        val scudoAttivo = (sfida?.giorniBuonaCondotta ?: 0) >= 3

                        bloccoAttivo = scudoAttivo && isAccessibilityEnabled

                        salvaBloccoAzzardoLocale(
                            context = context,
                            appBloccate = appSelezionate,
                            bloccoAttivo = scudoAttivo && isAccessibilityEnabled
                        )

                        viewModel.disattivaSfidaAzzardoConRicaduta(
                            appBloccate = appSelezionate,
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
                        onValueChange = {
                            if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                                spesaGiornaliera = it
                            }
                        },
                        label = { Text("Spesa giornaliera (€)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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

    if (primoAccesso) {
        AzzardoSetupContent(
            spesaGiornaliera = spesaGiornaliera,
            onSpesaChange = { spesaGiornaliera = it },
            onIniziaSfida = {
                val spesa =
                    spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0

                viewModel.aggiornaDatiAzzardo(
                    spesaGiornaliera = spesa
                )
                viewModel.attivaSfidaAzzardo(appSelezionate)
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            val context = LocalContext.current

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        val intent = Intent(context, HomeActivity::class.java)
                        context.startActivity(intent)
                    },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Torna indietro",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Gioco d'Azzardo",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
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
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ShieldStatusCard(giorniBuonaCondotta = sfida?.giorniBuonaCondotta ?: 0)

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
                onClick = { mostraDialogHoGiocato = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(1.dp, if (isSystemInDarkTheme()) Color.White else Color.Black)
            ) {
                Text("Ho giocato")
            }

            Spacer(modifier = Modifier.height(14.dp))

            TextButton(onClick = {
                spesaGiornaliera = (sfida?.spesaGiornalieraAzzardo ?: 0.0).toString()
                mostraModificaAbitudini = true
            }) {
                Text("Modifica abitudini")
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAccessibilityEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                ),
                onClick = {
                    if (!isAccessibilityEnabled) {
                        showDisclosure = true
                    }
                }
            ) {
                if (isAccessibilityEnabled) {
                    Text("✓ Servizio Blocco Attivo")
                } else {
                    Text("Abilita servizio blocco app")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Blocco attivo",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "Quando lo attivi parte il blocco. Quando lo disattivi le app vengono sbloccate.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = bloccoAttivo,
                        onCheckedChange = { checked ->
                            if (checked) {
                                if (!isAccessibilityEnabled) {
                                    showDisclosure = true
                                } else {
                                    bloccoAttivo = true
                                    salvaBloccoAzzardoLocale(
                                        context = context,
                                        appBloccate = appSelezionate,
                                        bloccoAttivo = true
                                    )
                                    viewModel.aggiornaAppBloccateAzzardo(
                                        appBloccate = appSelezionate,
                                        bloccoAttivo = true
                                    )
                                }
                            } else {
                                mostraDialogHoGiocato = true
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            appDisponibili.forEach { app ->
                val checked = appSelezionate.contains(app.packageName)

                AzzardoAppRow(
                    app = app,
                    checked = checked,
                    onCheckedChange = { isChecked ->
                        if (isChecked && !isAccessibilityEnabled) {
                            showDisclosure = true
                        }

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

                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "App selezionate: ${appSelezionate.size}",
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            InformativaButton("Azzardo")

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AzzardoSetupContent(
    spesaGiornaliera: String,
    onSpesaChange: (String) -> Unit,
    onIniziaSfida: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        val context = LocalContext.current

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = {
                    val intent = Intent(context, HomeActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Torna indietro",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Gioco d'Azzardo",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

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
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = spesaGiornaliera,
                    onValueChange = {
                        if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                            onSpesaChange(it)
                        }
                    },
                    label = { Text("Spesa giornaliera (€)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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