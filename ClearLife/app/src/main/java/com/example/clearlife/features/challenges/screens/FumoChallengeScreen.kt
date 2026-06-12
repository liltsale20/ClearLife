package com.example.clearlife.features.challenges.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.clearlife.features.challenges.ChallengePreviewActivity
import com.example.clearlife.features.challenges.ChallengeViewModel
import com.example.clearlife.features.challenges.components.ShieldStatusCard
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.features.sos.SosSupportActivity
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

@Composable
fun FumoChallengeScreen(viewModel: ChallengeViewModel) {

    val sfida = viewModel.fumoChallenge.observeAsState().value
    val primoAccesso = sfida?.primoAccesso ?: true

    var spesaGiornaliera by remember { mutableStateOf("") }
    var sigaretteGiornaliere by remember { mutableStateOf("") }

    var mostraDialogHoFumato by remember { mutableStateOf(false) }
    var mostraModificaAbitudini by remember { mutableStateOf(false) }

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    var soldiSpesiRicaduta by remember { mutableStateOf("") }
    var sigaretteFumateRicaduta by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }
    val dataInizioMillis = sfida?.dataInizio?.toDate()?.time ?: System.currentTimeMillis()
    val differenzaMillis = nowMillis - dataInizioMillis
    val giorniPuliti = TimeUnit.MILLISECONDS.toDays(differenzaMillis).toInt()
    val orePulite = TimeUnit.MILLISECONDS.toHours(differenzaMillis).toInt() % 24
    val minutiPuliti = TimeUnit.MILLISECONDS.toMinutes(differenzaMillis).toInt() % 60
    val secondiPuliti = TimeUnit.MILLISECONDS.toSeconds(differenzaMillis).toInt() % 60
    val soldiRisparmiati = giorniPuliti * (sfida?.spesaGiornalieraFumo ?: 0.0)
    val sigaretteEvitate = giorniPuliti * (sfida?.sigaretteGiornaliereFumo ?: 0)

    if (primoAccesso) {
        FumoSetupContent(
            spesaGiornaliera = spesaGiornaliera,
            onSpesaChange = { spesaGiornaliera = it },
            sigaretteGiornaliere = sigaretteGiornaliere,
            onSigaretteChange = { sigaretteGiornaliere = it },
            onIniziaSfida = {
                val spesa =
                    spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0

                val sigarette =
                    sigaretteGiornaliere.toIntOrNull() ?: 0

                viewModel.aggiornaDatiFumo(
                    spesaGiornaliera = spesa,
                    sigaretteGiornaliere = sigarette
                )
            }
        )
    } else {
        FumoProgressContent(
            giorniPuliti = giorniPuliti,
            orePulite = orePulite,
            minutiPuliti = minutiPuliti,
            secondiPuliti = secondiPuliti,
            giorniBuonaCondotta = sfida?.giorniBuonaCondotta ?: 0,
            onHoFumatoClick = {
                mostraDialogHoFumato = true
            },
            onModificaAbitudiniClick = {
                spesaGiornaliera =
                    (sfida?.spesaGiornalieraFumo ?: 0.0).toString()

                sigaretteGiornaliere =
                    (sfida?.sigaretteGiornaliereFumo ?: 0).toString()

                mostraModificaAbitudini = true
            }
        )
    }

    if (mostraDialogHoFumato) {
        AlertDialog(
            onDismissRequest = {
                mostraDialogHoFumato = false
            },
            title = {
                Text("Hai fumato?")
            },
            text = {
                Column {
                    Text(
                        "Il conteggio dei giorni senza fumo ripartirà da oggi. " +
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
                        label = {
                            Text("Soldi spesi (€)")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = sigaretteFumateRicaduta,
                        onValueChange = {
                            if (it.all { char -> char.isDigit() }) {
                                sigaretteFumateRicaduta = it
                            }
                        },
                        label = {
                            Text("Sigarette fumate")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val soldiSpesi =
                            soldiSpesiRicaduta.replace(",", ".").toDoubleOrNull() ?: 0.0

                        val sigaretteFumate =
                            sigaretteFumateRicaduta.toIntOrNull() ?: 0

                        viewModel.registraRicadutaFumo(
                            giorniAttuali = giorniPuliti,
                            soldiAttuali = soldiRisparmiati,
                            sigaretteAttuali = sigaretteEvitate,
                            soldiSpesiRicaduta = soldiSpesi,
                            sigaretteFumateRicaduta = sigaretteFumate
                        )

                        soldiSpesiRicaduta = ""
                        sigaretteFumateRicaduta = ""

                        mostraDialogHoFumato = false
                    }
                ) {
                    Text("Conferma")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostraDialogHoFumato = false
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
                    Text("Questa modifica non azzera i tuoi giorni senza fumo.")

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = spesaGiornaliera,
                        onValueChange = {
                            if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                                spesaGiornaliera = it
                            }
                        },
                        label = {
                            Text("Spesa giornaliera (€)")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = sigaretteGiornaliere,
                        onValueChange = {
                            if (it.all { char -> char.isDigit() }) {
                                sigaretteGiornaliere = it
                            }
                        },
                        label = {
                            Text("Sigarette fumate al giorno")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val spesa =
                            spesaGiornaliera.replace(",", ".").toDoubleOrNull() ?: 0.0

                        val sigarette =
                            sigaretteGiornaliere.toIntOrNull() ?: 0

                        viewModel.aggiornaDatiFumo(
                            spesaGiornaliera = spesa,
                            sigaretteGiornaliere = sigarette
                        )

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
private fun FumoSetupContent(
    spesaGiornaliera: String,
    onSpesaChange: (String) -> Unit,
    sigaretteGiornaliere: String,
    onSigaretteChange: (String) -> Unit,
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
                text = "Fumo",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Imposta le tue abitudini per iniziare il tuo percorso.",
            style = MaterialTheme.typography.bodyMedium,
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
                    label = {
                        Text("Spesa giornaliera (€)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = sigaretteGiornaliere,
                    onValueChange = {
                        if (it.all { char -> char.isDigit() }) {
                            onSigaretteChange(it)
                        }
                    },
                    label = {
                        Text("Sigarette fumate al giorno")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        text = "💡 Questi dati serviranno per calcolare soldi risparmiati e sigarette evitate.",
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        InformativaButton("Fumo")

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
private fun FumoProgressContent(
    giorniPuliti: Int,
    orePulite: Int,
    minutiPuliti: Int,
    secondiPuliti: Int,
    giorniBuonaCondotta: Int,
    onHoFumatoClick: () -> Unit,
    onModificaAbitudiniClick: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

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
                text = "Fumo",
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
                    text = "\"Respira aria pulita.\"",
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
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        ShieldStatusCard(giorniBuonaCondotta = giorniBuonaCondotta)

        Spacer(modifier = Modifier.height(14.dp))

        InformativaButton("Fumo")

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            onClick = {
                val intent = Intent(context, SosSupportActivity::class.java)
                intent.putExtra("tipoSfida", "FUMO")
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
            onClick = onHoFumatoClick,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            border = BorderStroke(1.dp, if (isSystemInDarkTheme()) Color.White else Color.Black)
        ) {
            Text("Ho fumato")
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
