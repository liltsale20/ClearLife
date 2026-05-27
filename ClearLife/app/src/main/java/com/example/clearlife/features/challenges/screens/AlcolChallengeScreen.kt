package com.example.clearlife.features.challenges.screens

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.clearlife.features.challenges.ChallengePreviewActivity
import com.example.clearlife.features.challenges.ChallengeViewModel
import com.example.clearlife.features.sos.SosSupportActivity
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

@Composable
private fun appBackgroundColor() =
    if (isSystemInDarkTheme()) Color(0xFF0F172A) else Color(0xFFF4F8F6)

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
fun AlcolChallengeScreen(viewModel: ChallengeViewModel) {

    val sfida = viewModel.alcolChallenge.observeAsState().value
    val primoAccesso = sfida?.primoAccesso ?: true

    var spesaGiornaliera by remember { mutableStateOf("") }
    var litriGiornalieri by remember { mutableStateOf("") }

    var mostraDialogHoBevuto by remember { mutableStateOf(false) }
    var mostraModificaAbitudini by remember { mutableStateOf(false) }

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    var soldiSpesiRicaduta by remember { mutableStateOf("") }
    var litriBevutiRicaduta by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val dataInizioMillis =
        sfida?.dataInizio?.toDate()?.time ?: System.currentTimeMillis()

    val differenzaMillis = nowMillis - dataInizioMillis

    val giorniSobri =
        TimeUnit.MILLISECONDS.toDays(differenzaMillis).toInt()

    val oreSobrie =
        TimeUnit.MILLISECONDS.toHours(differenzaMillis).toInt() % 24

    val minutiSobri =
        TimeUnit.MILLISECONDS.toMinutes(differenzaMillis).toInt() % 60

    val secondiSobri =
        TimeUnit.MILLISECONDS.toSeconds(differenzaMillis).toInt() % 60

    val soldiRisparmiati =
        giorniSobri * (sfida?.spesaGiornalieraAlcol ?: 0.0)

    val bicchieriAlGiorno =
        (sfida?.litriGiornalieriAlcol ?: 0.0) / 0.125

    val bicchieriEvitati =
        (giorniSobri * bicchieriAlGiorno).toInt()

    // RIMOSSI I LaunchedEffect DI AGGIORNAMENTO: 
    // Ora il calcolo e il salvataggio avvengono automaticamente nel Repository 
    // non appena l'utente apre l'app (Home o Statistiche).

    if (primoAccesso) {
        AlcolSetupContent(
            spesaGiornaliera = spesaGiornaliera,
            onSpesaChange = { spesaGiornaliera = it },
            litriGiornalieri = litriGiornalieri,
            onLitriChange = { litriGiornalieri = it },
            onIniziaSfida = {
                val spesa =
                    spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0

                val litri =
                    litriGiornalieri.replace(",", ".").toDoubleOrNull() ?: 0.0


                viewModel.aggiornaDatiAlcol(spesa, litri)
            }
        )
    } else {
        AlcolProgressContent(
            giorniSobri = giorniSobri,
            oreSobrie = oreSobrie,
            minutiSobri = minutiSobri,
            secondiSobri = secondiSobri,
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
                Column {
                    Text(
                        "Il conteggio dei giorni sobri ripartirà da oggi. " +
                                "I progressi precedenti resteranno salvati nelle statistiche."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = soldiSpesiRicaduta,
                        onValueChange = {
                            soldiSpesiRicaduta = it
                        },
                        label = {
                            Text("Soldi spesi (€)")
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = litriBevutiRicaduta,
                        onValueChange = {
                            litriBevutiRicaduta = it
                        },
                        label = {
                            Text("Litri bevuti")
                        },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val soldiSpesi =
                            soldiSpesiRicaduta.replace(",", ".").toDoubleOrNull() ?: 0.0

                        val litriBevuti =
                            litriBevutiRicaduta.replace(",", ".").toDoubleOrNull() ?: 0.0

                        viewModel.registraRicadutaAlcol(
                            giorniAttuali = giorniSobri,
                            soldiAttuali = soldiRisparmiati,
                            bicchieriAttuali = bicchieriEvitati,
                            soldiSpesiRicaduta = soldiSpesi,
                            litriBevutiRicaduta = litriBevuti
                        )

                        soldiSpesiRicaduta = ""
                        litriBevutiRicaduta = ""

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
                        onValueChange = {
                            spesaGiornaliera = it
                        },
                        label = {
                            Text("Spesa giornaliera (€)")
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = litriGiornalieri,
                        onValueChange = {
                            litriGiornalieri = it
                        },
                        label = {
                            Text("Litri bevuti al giorno")
                        },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val spesa =
                            spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0

                        val litri =
                            litriGiornalieri.replace(",", ".").toDoubleOrNull() ?: 0.0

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
            .background(appBackgroundColor())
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
            color = appTextPrimary()
        )

        Text(
            text = "Imposta le tue abitudini per iniziare il tuo percorso.",
            style = MaterialTheme.typography.bodyMedium,
            color = appTextSecondary()
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = appCardColor()),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = spesaGiornaliera,
                    onValueChange = onSpesaChange,
                    label = {
                        Text("Spesa giornaliera (€)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = litriGiornalieri,
                    onValueChange = onLitriChange,
                    label = {
                        Text("Litri bevuti al giorno")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFEAF7EF)
                    )
                ) {
                    Text(
                        text = "💡 Questi dati serviranno per calcolare soldi risparmiati e bicchieri evitati.",
                        modifier = Modifier.padding(14.dp),
                        color = Color(0xFF166534)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        InformativaButton("Alcol")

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
private fun AlcolProgressContent(
    giorniSobri: Int,
    oreSobrie: Int,
    minutiSobri: Int,
    secondiSobri: Int,
    onHoBevutoClick: () -> Unit,
    onModificaAbitudiniClick: () -> Unit
) {
    val context = LocalContext.current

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
            text = "Alcol",
            style = MaterialTheme.typography.headlineMedium,
            color = appTextPrimary()
        )

        Spacer(modifier = Modifier.height(34.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = appCardColor()),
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
                    color = appTextPrimary()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "\"Every day is a victory.\"",
                    color = appTextSecondary(),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = "%02d : %02d : %02d : %02d".format(
                        giorniSobri,
                        oreSobrie,
                        minutiSobri,
                        secondiSobri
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
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        InformativaButton("Alcol")

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = {
                val intent = Intent(context, SosSupportActivity::class.java)
                intent.putExtra("tipoSfida", "ALCOL")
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
            onClick = onHoBevutoClick,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFDC2626)
            )
        ) {
            Text("Ho bevuto")
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onModificaAbitudiniClick
        ) {
            Text("Modifica abitudini")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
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