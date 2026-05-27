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
import com.example.clearlife.features.sos.SosSupportActivity
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay

data class SocialAppItem(
    val nome: String,
    val packageName: String
)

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
private fun appPackageColor() =
    if (isSystemInDarkTheme()) Color(0xFF94A3B8)
    else Color(0xFF9CA3AF)

@Composable
fun SocialChallengeScreen(viewModel: ChallengeViewModel) {

    val context = LocalContext.current
    val sfida = viewModel.socialChallenge.observeAsState().value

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

    var bloccoAttivo by remember {
        mutableStateOf(false)
    }

    var mostraDialogDisattiva by remember {
        mutableStateOf(false)
    }

    var nowMillis by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    LaunchedEffect(sfida) {
        sfida?.let {
            appSelezionate = it.appBloccate
            bloccoAttivo = it.bloccoAttivo

            salvaBloccoLocale(
                context = context,
                appBloccate = appSelezionate,
                bloccoAttivo = bloccoAttivo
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

    if (mostraDialogDisattiva) {
        AlertDialog(
            onDismissRequest = {
                mostraDialogDisattiva = false
            },
            title = {
                Text("Hai ceduto?")
            },
            text = {
                Text(
                    "Se confermi, il blocco verrà disattivato, verrà registrata una ricaduta " +
                            "e il conteggio ripartirà da zero."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostraDialogDisattiva = false
                        bloccoAttivo = false

                        salvaBloccoLocale(
                            context = context,
                            appBloccate = appSelezionate,
                            bloccoAttivo = false
                        )

                        viewModel.disattivaSfidaSocialConRicaduta(
                            appBloccate = appSelezionate,
                            giorniAttuali = giorniPuliti
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundColor())
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Social Media",
            style = MaterialTheme.typography.headlineMedium,
            color = appTextPrimary()
        )

        Spacer(modifier = Modifier.height(34.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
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
                    text = "Stay Focused",
                    style = MaterialTheme.typography.headlineSmall,
                    color = appTextPrimary()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "\"Take back your attention.\"",
                    color = appTextSecondary(),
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
                    color = Color(0xFF2563EB)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "DAYS   HRS   MINS   SECS",
                    color = appTextSecondary(),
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
                            Color(0xFF16A34A)
                        else
                            Color(0xFFDC2626)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        InformativaButton("Social Media")

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = appCardColor()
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
                        color = appTextPrimary()
                    )

                    Text(
                        text = "Quando lo attivi parte il conteggio. Quando lo disattivi registri una ricaduta.",
                        color = appTextSecondary()
                    )
                }

                Switch(
                    checked = bloccoAttivo,
                    onCheckedChange = { checked ->

                        if (checked) {

                            bloccoAttivo = true

                            salvaBloccoLocale(
                                context = context,
                                appBloccate = appSelezionate,
                                bloccoAttivo = true
                            )

                            viewModel.attivaSfidaSocial(
                                appBloccate = appSelezionate
                            )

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
                        appBloccate = appSelezionate
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(22.dp))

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

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        ) {
            Text("Abilita servizio blocco app")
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
                contentColor = Color(0xFFDC2626)
            )
        ) {
            Text("Ho ceduto")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "App selezionate: ${appSelezionate.size}",
            color = Color(0xFF6D55B3)
        )

        Spacer(modifier = Modifier.height(24.dp))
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
            containerColor = appCardColor()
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
                    color = appTextPrimary()
                )

                Text(
                    text = app.packageName,
                    color = appPackageColor(),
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