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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.clearlife.features.challenges.ChallengePreviewActivity
import com.example.clearlife.features.challenges.ChallengeViewModel
import com.example.clearlife.features.challenges.components.ShieldStatusCard
import com.example.clearlife.features.home.HomeActivity
import com.example.clearlife.features.sos.SosSupportActivity
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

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
            giorniBuonaCondotta = sfida?.giorniBuonaCondotta ?: 0,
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
                        value = litriBevutiRicaduta,
                        onValueChange = {
                            if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                                litriBevutiRicaduta = it
                            }
                        },
                        label = {
                            Text("Litri bevuti")
                        },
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
                        value = litriGiornalieri,
                        onValueChange = {
                            if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                                litriGiornalieri = it
                            }
                        },
                        label = {
                            Text("Litri bevuti al giorno")
                        },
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
                text = "Alcol",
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
                    value = litriGiornalieri,
                    onValueChange = {
                        if (it.matches(Regex("^\\d*([.,]\\d*)?$"))) {
                            onLitriChange(it)
                        }
                    },
                    label = {
                        Text("Litri bevuti al giorno")
                    },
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
                        text = "💡 Questi dati serviranno per calcolare soldi risparmiati e bicchieri evitati.",
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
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
    giorniBuonaCondotta: Int,
    onHoBevutoClick: () -> Unit,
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
                text = "Alcol",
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
                    text = "\"Every day is a victory.\"",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                contentColor = MaterialTheme.colorScheme.error
            ),
            border = BorderStroke(1.dp, if (isSystemInDarkTheme()) Color.White else Color.Black)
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
