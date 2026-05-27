package com.example.clearlife.features.notifications

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clearlife.features.social.FriendsViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotificationsScreen(
    viewModel: FriendsViewModel,
    onBackClick: () -> Unit
) {
    val notifiche = viewModel.notifiche.observeAsState(emptyList()).value
    val richieste = viewModel.richiesteRicevute.observeAsState(emptyList()).value

    var sezioneSelezionata by remember {
        mutableStateOf("RICHIESTE")
    }

    LaunchedEffect(sezioneSelezionata) {
        if (sezioneSelezionata == "RICHIESTE") {
            viewModel.segnaNotificheTipoComeLette("friend_request")
        } else {
            viewModel.segnaNotificheTipoComeLette("goal")
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Torna indietro",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    Text(
                        text = "Notifiche",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SezioneButton(
                    testo = "Richieste",
                    selezionato = sezioneSelezionata == "RICHIESTE",
                    modifier = Modifier.weight(1f)
                ) {
                    sezioneSelezionata = "RICHIESTE"
                }

                SezioneButton(
                    testo = "Obiettivi",
                    selezionato = sezioneSelezionata == "OBIETTIVI",
                    modifier = Modifier.weight(1f)
                ) {
                    sezioneSelezionata = "OBIETTIVI"
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (sezioneSelezionata == "RICHIESTE") {
                Text(
                    text = "Richieste di amicizia",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (richieste.isEmpty()) {
                    EmptyNotificationCard("Non hai richieste di amicizia.")
                } else {
                    richieste.forEach { richiesta ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = richiesta.fromName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = richiesta.fromEmail,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            viewModel.accettaRichiesta(richiesta)
                                        }
                                    ) {
                                        Text("Accetta")
                                    }

                                    OutlinedButton(
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            viewModel.rifiutaRichiesta(richiesta.id)
                                        }
                                    ) {
                                        Text("Rifiuta")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else {
                Text(
                    text = "Obiettivi raggiunti",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                val obiettivi = notifiche.filter { it.type == "goal" }

                if (obiettivi.isEmpty()) {
                    EmptyNotificationCard("Non hai ancora notifiche sugli obiettivi.")
                } else {
                    obiettivi.forEach { notifica ->
                        val isDark = isSystemInDarkTheme()
                        val coloreSfida =
                            when {
                                notifica.message.contains("fumo", ignoreCase = true) ->
                                    if (isDark) Color(0xFF1E3A8A) else Color(0xFFDBEAFE)

                                notifica.message.contains("azzardo", ignoreCase = true) ->
                                    if (isDark) Color(0xFF14532D) else Color(0xFFD1FAE5)

                                notifica.message.contains("social", ignoreCase = true) ->
                                    if (isDark) Color(0xFF831843) else Color(0xFFFCE7F3)

                                notifica.message.contains("alcol", ignoreCase = true) ->
                                    if (isDark) Color(0xFF7C2D12) else Color(0xFFFFEDD5)

                                else -> MaterialTheme.colorScheme.surface
                            }

                        val data = notifica.createdAt?.toDate()

                        val dataFormattata =
                            data?.let {
                                SimpleDateFormat(
                                    "dd/MM/yyyy HH:mm",
                                    Locale.ITALIAN
                                ).format(it)
                            } ?: ""

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = coloreSfida),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = notifica.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = notifica.message,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (dataFormattata.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Raggiunto il: $dataFormattata",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SezioneButton(
    testo: String,
    selezionato: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier.height(42.dp),
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor =
                if (selezionato) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            contentColor =
                if (selezionato) MaterialTheme.colorScheme.onPrimary
                else if (isSystemInDarkTheme()) Color.White
                else MaterialTheme.colorScheme.primary
        ),
        border =
            if (selezionato) null else ButtonDefaults.outlinedButtonBorder
    ) {
        Text(testo)
    }
}

@Composable
private fun EmptyNotificationCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
