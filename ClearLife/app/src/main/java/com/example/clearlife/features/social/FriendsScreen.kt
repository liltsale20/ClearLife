package com.example.clearlife.features.social

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.clearlife.data.model.Friend
import com.example.clearlife.data.model.FriendRequest
import com.example.clearlife.data.model.LeaderboardUser

@Composable
fun FriendsScreen(viewModel: FriendsViewModel) {

    val richieste = viewModel.richiesteRicevute.observeAsState(emptyList()).value
    val utenteTrovato = viewModel.utenteTrovato.observeAsState().value
    val amici = viewModel.amici.observeAsState(emptyList()).value
    val classifiche = viewModel.classifiche.observeAsState(emptyMap()).value

    var emailRicerca by remember { mutableStateOf("") }
    var sezioneSelezionata by remember { mutableStateOf("RICHIESTE") }
    var sfidaSelezionata by remember { mutableStateOf("alcol") }

    val utentiClassifica = classifiche[sfidaSelezionata].orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            text = "Amici",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = { sezioneSelezionata = "RICHIESTE" },
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (sezioneSelezionata == "RICHIESTE")
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surface,

                    contentColor =
                        if (sezioneSelezionata == "RICHIESTE")
                            Color.White
                        else
                            MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Richieste")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = { sezioneSelezionata = "CLASSIFICHE" },
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (sezioneSelezionata == "CLASSIFICHE")
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surface,

                    contentColor =
                        if (sezioneSelezionata == "CLASSIFICHE")
                            Color.White
                        else
                            MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Classifiche")
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (sezioneSelezionata == "RICHIESTE") {
            RequestsSection(
                emailRicerca = emailRicerca,
                onEmailChange = { emailRicerca = it },
                utenteTrovato = utenteTrovato,
                richieste = richieste,
                amici = amici,
                onSearch = {
                    viewModel.cercaUtentePerEmail(emailRicerca.trim())
                },
                onSendRequest = { uid, nome, email ->
                    viewModel.inviaRichiestaAmicizia(
                        toUid = uid,
                        toName = nome,
                        toEmail = email
                    )
                },
                onAccept = { richiesta ->
                    viewModel.accettaRichiesta(richiesta)
                },
                onReject = { requestId ->
                    viewModel.rifiutaRichiesta(requestId)
                },
                onRemoveFriend = { friendId ->
                    viewModel.rimuoviAmico(friendId)
                }
            )
        } else {
            LeaderboardSection(
                sfidaSelezionata = sfidaSelezionata,
                onSfidaChange = { nuovaSfida ->
                    sfidaSelezionata = nuovaSfida
                },
                utenti = utentiClassifica
            )
        }
    }
}

@Composable
private fun RequestsSection(
    emailRicerca: String,
    onEmailChange: (String) -> Unit,
    utenteTrovato: Triple<String, String, String>?,
    richieste: List<FriendRequest>,
    amici: List<Friend>,
    onSearch: () -> Unit,
    onSendRequest: (String, String, String) -> Unit,
    onAccept: (FriendRequest) -> Unit,
    onReject: (String) -> Unit,
    onRemoveFriend: (String) -> Unit
) {
    var showDialogElimina by remember { mutableStateOf<Friend?>(null) }

    if (showDialogElimina != null) {
        AlertDialog(
            onDismissRequest = { showDialogElimina = null },
            title = { Text("Elimina amico") },
            text = { Text("Sei sicuro di voler eliminare ${showDialogElimina?.name} dai tuoi amici?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialogElimina?.let { onRemoveFriend(it.uid) }
                        showDialogElimina = null
                    }
                ) {
                    Text("Elimina", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialogElimina = null }) {
                    Text("Annulla")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Aggiungi amico",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = emailRicerca,
                onValueChange = onEmailChange,
                label = {
                    Text(
                        text = "Email utente",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onSearch
            ) {
                Text("Cerca")
            }

            if (utenteTrovato != null) {
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Utente trovato:",
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = utenteTrovato.second,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = utenteTrovato.third,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onSendRequest(
                            utenteTrovato.first,
                            utenteTrovato.second,
                            utenteTrovato.third
                        )
                    }
                ) {
                    Text("Invia richiesta")
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(22.dp))

    Text(
        text = "Richieste ricevute",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(12.dp))

    if (richieste.isEmpty()) {
        EmptyCard("Nessuna richiesta ricevuta.")
    } else {
        richieste.forEach { richiesta ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outline),
                            contentAlignment = Alignment.Center
                        ) {
                            if (richiesta.fromFotoProfilo.isNotBlank()) {
                                AsyncImage(
                                    model = richiesta.fromFotoProfilo,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = richiesta.fromName.firstOrNull()?.uppercase() ?: "-",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = richiesta.fromName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = richiesta.fromEmail,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = { onAccept(richiesta) }
                        ) {
                            Text("Accetta")
                        }

                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { onReject(richiesta.id) }
                        ) {
                            Text("Rifiuta")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    Spacer(modifier = Modifier.height(22.dp))

    Text(
        text = "I tuoi amici",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(12.dp))

    if (amici.isEmpty()) {
        EmptyCard("Non hai ancora amici.")
    } else {
        amici.forEach { amico ->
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
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline),
                        contentAlignment = Alignment.Center
                    ) {
                        if (amico.fotoProfilo.isNotBlank()) {
                            AsyncImage(
                                model = amico.fotoProfilo,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = amico.name.firstOrNull()?.uppercase() ?: "-",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = amico.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = amico.email,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    var showMenu by remember { mutableStateOf(false) }

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Opzioni",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Elimina amico") },
                                onClick = {
                                    showMenu = false
                                    showDialogElimina = amico
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LeaderboardSection(
    sfidaSelezionata: String,
    onSfidaChange: (String) -> Unit,
    utenti: List<LeaderboardUser>
) {
    val sfide = listOf(
        "alcol" to "Alcol",
        "fumo" to "Fumo",
        "social" to "Social",
        "azzardo" to "Azzardo"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sfide.forEach { sfida ->
            val selected = sfida.first == sfidaSelezionata

            Button(
                modifier = Modifier.weight(1f),
                onClick = { onSfidaChange(sfida.first) },
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (selected)
                            Color(0xFF7DD3FC)
                        else
                            MaterialTheme.colorScheme.surface,

                    contentColor =
                        if (selected)
                            Color(0xFF111827)
                        else
                            MaterialTheme.colorScheme.onSurface
                ),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Text(
                    text = sfida.second,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(22.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = sfidaSelezionata.uppercase(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Classifica basata sui giorni di astinenza",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (utenti.isEmpty()) {
                EmptyCard("Nessun partecipante per questa sfida.")
            } else {
                PodiumCard(utenti = utenti)
            }
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    utenti.drop(3).forEachIndexed { index, utente ->
        RankingRow(
            position = index + 4,
            user = utente
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun PodiumCard(
    utenti: List<LeaderboardUser>
) {
    val primo = utenti.getOrNull(0)
    val secondo = utenti.getOrNull(1)
    val terzo = utenti.getOrNull(2)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        PodiumPlace(
            user = secondo,
            position = 2,
            height = 80,
            modifier = Modifier.weight(1f),
            podiumColor = Color(0xFFE5E7EB)
        )

        PodiumPlace(
            user = primo,
            position = 1,
            height = 165,
            modifier = Modifier.weight(1f),
            podiumColor = Color(0xFFFACC15)
        )

        PodiumPlace(
            user = terzo,
            position = 3,
            height = 40,
            modifier = Modifier.weight(1f),
            podiumColor = Color(0xFFFB923C)
        )
    }
}

@Composable
private fun PodiumPlace(
    user: LeaderboardUser?,
    position: Int,
    height: Int,
    modifier: Modifier = Modifier,
    podiumColor: Color
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = when (position) {
                1 -> "👑"
                2 -> "🥈"
                3 -> "🥉"
                else -> ""
            },
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.outline)
                .border(
                    width = 2.dp,
                    color = if (user?.isMe == true) Color(0xFF16A34A) else Color(0xFFD1D5DB),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (user?.fotoProfilo?.isNotBlank() == true) {
                AsyncImage(
                    model = user.fotoProfilo,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = user?.name?.firstOrNull()?.uppercase() ?: "-",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (user?.isMe == true) "Tu" else user?.name ?: "-",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )

        Text(
            text = if (user != null) "${user.days} giorni" else "",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9F1239)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.dp)
                .background(
                    color = podiumColor,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = position.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
        }
    }
}

@Composable
private fun RankingRow(
    position: Int,
    user: LeaderboardUser
) {
    val rowColor =
        if (user.isMe) {
            if (isSystemInDarkTheme()) Color(0xFF14532D) else Color(0xFFE8F5E9)
        } else {
            MaterialTheme.colorScheme.surface
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = rowColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = position.toString(),
                modifier = Modifier.width(32.dp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline),
                contentAlignment = Alignment.Center
            ) {
                if (user.fotoProfilo.isNotBlank()) {
                    AsyncImage(
                        model = user.fotoProfilo,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = user.name.firstOrNull()?.uppercase() ?: "-",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = if (user.isMe) "Tu" else user.name,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${user.days} giorni",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9F1239)
            )
        }
    }
}

@Composable
private fun EmptyCard(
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
