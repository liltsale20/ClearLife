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
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay

data class SocialAppItem(
    val nome: String,
    val packageName: String
)

@Composable
fun SocialChallengeScreen(viewModel: ChallengeViewModel) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sfida = viewModel.socialChallenge.observeAsState().value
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

    var showDisclosure by remember { mutableStateOf(false) }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(onDismiss = { showDisclosure = false })
    }

    val appDisponibili = listOf(
        SocialAppItem("WhatsApp", "com.whatsapp"),
        SocialAppItem("Instagram", "com.instagram.android"),
        SocialAppItem("TikTok", "com.zhiliaoapp.musically"),
        SocialAppItem("Telegram", "org.telegram.messenger"),
        SocialAppItem("X", "com.twitter.android"),
        SocialAppItem("Snapchat", "com.snapchat.android"),
        SocialAppItem("Facebook", "com.facebook.katana"),
        SocialAppItem("YouTube", "com.google.android.youtube")
    )

    var appSelezionate by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var oreGiornaliere by remember { mutableStateOf("") }

    var bloccoAttivo by remember {
        mutableStateOf(false)
    }

    var mostraDialogDisattiva by remember { mutableStateOf(false) }
    var oreSpeseRicaduta by remember { mutableStateOf("") }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    // Sincronizza lo stato locale con i dati della sfida e valida rispetto all'accessibilità
    LaunchedEffect(sfida, isAccessibilityEnabled) {
        sfida?.let {
            appSelezionate = it.appBloccate
            val statoValidato = it.bloccoAttivo && isAccessibilityEnabled
            bloccoAttivo = statoValidato

            if (it.bloccoAttivo && !isAccessibilityEnabled) {
                viewModel.aggiornaAppBloccateSocial(it.appBloccate, false)
            }

            salvaBloccoLocale(
                context = context,
                appBloccate = appSelezionate,
                bloccoAttivo = statoValidato
            )
        }
    }

    val dataInizioMillis =
        sfida?.dataInizio?.toDate()?.time ?: System.currentTimeMillis()

    val differenzaMillis =
        nowMillis - dataInizioMillis

    val giorniPuliti =
        TimeUnit.MILLISECONDS.toDays(differenzaMillis).toInt()

    val orePulite =
        TimeUnit.MILLISECONDS.toHours(differenzaMillis).toInt() % 24

    val minutiPuliti =
        TimeUnit.MILLISECONDS.toMinutes(differenzaMillis).toInt() % 60

    val secondiPuliti =
        TimeUnit.MILLISECONDS.toSeconds(differenzaMillis).toInt() % 60

    val oreRisparmiate =
        giorniPuliti * (sfida?.oreGiornaliereSocial ?: 0.0)

    if (sfida != null && mostraDialogDisattiva) {
        AlertDialog(
            onDismissRequest = {
                mostraDialogDisattiva = false
            },
            title = {
                Text("Hai ceduto?")
            },
            text = {
                Column {
                    Text(
                        "Se confermi, il blocco verrà disattivato, verrà registrata una ricaduta " +
                                "e il conteggio ripartirà da zero."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = oreSpeseRicaduta,
                        onValueChange = {
                            if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                                oreSpeseRicaduta = it
                            }
                        },
                        label = { Text("Ore spese oggi sui social") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val oreSpese =
                            oreSpeseRicaduta.replace(",", ".").toDoubleOrNull() ?: 0.0

                        mostraDialogDisattiva = false

                        val scudoAttivo = (sfida?.giorniBuonaCondotta ?: 0) >= 3

                        bloccoAttivo = scudoAttivo && isAccessibilityEnabled

                        salvaBloccoLocale(
                            context = context,
                            appBloccate = appSelezionate,
                            bloccoAttivo = scudoAttivo && isAccessibilityEnabled
                        )

                        viewModel.disattivaSfidaSocialConRicaduta(
                            appBloccate = appSelezionate,
                            giorniAttuali = giorniPuliti,
                            oreAttuali = oreRisparmiate,
                            oreSpeseRicaduta = oreSpese
                        )
                        oreSpeseRicaduta = ""
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Conferma")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostraDialogDisattiva = false
                    }
                ) {
                    Text("Annulla")
                }
            }
        )
    }

    if (primoAccesso) {
        SocialSetupContent(
            oreGiornaliere = oreGiornaliere,
            onOreChange = { oreGiornaliere = it },
            onIniziaSfida = {
                val ore = oreGiornaliere.replace(",", ".").toDoubleOrNull() ?: 0.0
                viewModel.attivaSfidaSocial(
                    appBloccate = appSelezionate,
                    oreGiornaliere = ore
                )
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
                    text = "Social Media",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

        Spacer(modifier = Modifier.height(34.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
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
                    text = "Stay Focused",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "\"Take back your attention.\"",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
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

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text =
                        if (bloccoAttivo)
                            "Blocco attivo"
                        else
                            "Blocco non attivo",

                    color =
                        if (bloccoAttivo)
                            MaterialTheme.colorScheme.tertiary
                        else
                            MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))


        ShieldStatusCard(giorniBuonaCondotta = sfida.giorniBuonaCondotta)

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = {
                val intent = Intent(
                    context,
                    SosSupportActivity::class.java
                )

                intent.putExtra("tipoSfida", "SOCIAL")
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
            onClick = {
                mostraDialogDisattiva = true
            },
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            border = BorderStroke(1.dp, if (isSystemInDarkTheme()) Color.White else Color.Black)
        ) {
            Text("Ho ceduto")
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
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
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
                        text = "Quando lo attivi parte il conteggio. Quando lo disattivi registri una ricaduta.",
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
                                salvaBloccoLocale(
                                    context = context,
                                    appBloccate = appSelezionate,
                                    bloccoAttivo = true
                                )
                                // Qui andrebbe recuperato il valore oreGiornaliere se disponibile,
                                // o usata una funzione di sola attivazione se non è il primo accesso.
                                // Per semplicità usiamo il valore attuale della sfida se esiste.
                                viewModel.attivaSfidaSocial(
                                    appBloccate = appSelezionate,
                                    oreGiornaliere = sfida.oreGiornaliereSocial
                                )
                            }
                        } else {
                            mostraDialogDisattiva = true
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        appDisponibili.forEach { app ->

            val checked =
                appSelezionate.contains(app.packageName)

            SocialAppRow(
                app = app,
                checked = checked,
                onCheckedChange = { isChecked ->
                    if (isChecked && !isAccessibilityEnabled) {
                        showDisclosure = true
                    }

                    appSelezionate =
                        if (isChecked) {
                            appSelezionate + app.packageName
                        } else {
                            appSelezionate - app.packageName
                        }

                    salvaBloccoLocale(
                        context = context,
                        appBloccate = appSelezionate,
                        bloccoAttivo = bloccoAttivo
                    )

                    viewModel.aggiornaAppBloccateSocial(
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

        InformativaButton("Social Media")

            Spacer(modifier = Modifier.height(24.dp))

    }
}
}

@Composable
private fun SocialSetupContent(
    oreGiornaliere: String,
    onOreChange: (String) -> Unit,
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
                text = "Social Media",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Imposta quante ore spendevi mediamente al giorno sui social.",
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
                    value = oreGiornaliere,
                    onValueChange = {
                        if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                            onOreChange(it)
                        }
                    },
                    label = { Text("Ore giornaliere") },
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
                        text = "💡 Questo dato servirà per calcolare il tempo recuperato.",
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        InformativaButton("Social Media")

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
private fun SocialAppRow(
    app: SocialAppItem,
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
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
                    text = "📱",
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

private fun salvaBloccoLocale(
    context: Context,
    appBloccate: List<String>,
    bloccoAttivo: Boolean
) {

    context.getSharedPreferences(
        "social_block",
        Context.MODE_PRIVATE
    )
        .edit()
        .putStringSet(
            "appBloccate",
            appBloccate.toSet()
        )
        .putBoolean(
            "bloccoAttivo",
            bloccoAttivo
        )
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
