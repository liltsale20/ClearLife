package com.example.clearlife.compose.Tutorial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private data class TutorialPage(
    val title: String,
    val subtitle: String
)

@Composable
fun TutorialScreen(
    onFinish: () -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }

    val pages = listOf(
        TutorialPage("Home", "Impara dove iniziare o continuare una sfida."),
        TutorialPage("Sfida", "Scopri come controllare il tuo percorso."),
        TutorialPage("Social Media", "Blocca le app e proteggi i tuoi giorni."),
        TutorialPage("Gioco d'Azzardo", "Gestisci il blocco delle app di gioco."),
        TutorialPage("SOS Support", "Usa il supporto quando senti un impulso."),
        TutorialPage("Statistiche", "Leggi i tuoi progressi nel tempo."),
        TutorialPage("Richieste", "Cerca utenti e gestisci le richieste."),
        TutorialPage("Classifiche", "Scegli una sfida e confrontati con gli amici."),
        TutorialPage("Profilo", "Gestisci account e impostazioni.")
    )

    Scaffold(
        containerColor = Color(0xFFF4F8F6),
        topBar = { TutorialTopBar() },
        bottomBar = { TutorialBottomBar(selectedPage = currentPage) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            Text(
                text = "${currentPage + 1} / ${pages.size}",
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF6D55B3),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = pages[currentPage].title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color(0xFF111827)
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = pages[currentPage].subtitle,
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                when (currentPage) {
                    0 -> TutorialHomePage()
                    1 -> TutorialChallengePage()
                    2 -> TutorialSocialMediaPage()
                    3 -> TutorialGamblingPage()
                    4 -> TutorialSosPage()
                    5 -> TutorialStatsPage()
                    6 -> TutorialFriendRequestsPage()
                    7 -> TutorialFriendRankingPage()
                    8 -> TutorialProfilePage()
                }
            }

            PageDots(currentPage = currentPage, totalPages = pages.size)

            TutorialNavigationButtons(
                currentPage = currentPage,
                lastPage = pages.lastIndex,
                onBack = { currentPage-- },
                onNext = {
                    if (currentPage == pages.lastIndex) onFinish()
                    else currentPage++
                }
            )
        }
    }
}

@Composable
private fun TutorialTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .background(Color(0xFFF4F8F6))
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        HeaderButton("?")

        Text(
            text = "Tutorial ClearLife",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF202124),
            textAlign = TextAlign.Center
        )

        HeaderButton("🔔")
    }
}

@Composable
private fun HeaderButton(text: String) {
    Surface(
        modifier = Modifier.size(width = 42.dp, height = 34.dp),
        color = Color(0xFFEFF3FF),
        shape = RoundedCornerShape(9.dp),
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TutorialHint(
    step: String,
    title: String,
    text: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE9FE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = step,
                color = Color(0xFF6D55B3),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = text,
                color = Color(0xFF4B5563),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TutorialHomePage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TutorialHint(
            step = "PASSO 1",
            title = "Scegli o continua una sfida",
            text = "Nella Home trovi tutte le sfide disponibili. Tocca una card per entrare nella sfida e continuare il percorso."
        )

        Spacer(Modifier.height(14.dp))

        AppCard {
            Text(
                text = "Bentornato!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Continua il tuo percorso e scegli una sfida.",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "NEVER GIVE UP",
                color = Color(0xFF2563EB),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiniStat(value = "-", label = "Giorni", modifier = Modifier.weight(1f))
            MiniStat(value = "-", label = "Sfide", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "⬇ Tocca una sfida per continuare",
            color = Color(0xFF6D55B3),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        ChallengeCard()

        Spacer(Modifier.height(12.dp))

        AlcoholCard()

        Spacer(Modifier.height(12.dp))

        SocialMediaCard()

        Spacer(Modifier.height(12.dp))

        GamblingCard()
    }
}

@Composable
private fun TutorialChallengePage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TutorialHint(
            step = "PASSO 2",
            title = "Controlla la sfida attiva",
            text = "Qui vedi il timer della sfida: giorni, ore, minuti e secondi. Se la sfida prevede un risparmio, verrà mostrato anche il totale risparmiato."
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Alcol",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        AppCard {
            Text(
                text = "Stay Strong",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "\"Ogni giorno è una vittoria.\"",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            CleanTimerText("12 : 08 : 30 : 00")

            Text(
                text = "GIORNI   ORE   MIN   SEC",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "€ - risparmiati",
                color = Color(0xFF00A63E),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "⬇ Premi SOS quando senti un impulso",
            color = Color(0xFF6D55B3),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            onClick = {},
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D55B3))
        ) {
            Text("SOS SUPPORT", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            onClick = {},
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Ho bevuto", color = Color.Red)
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Usa questo pulsante solo per registrare una ricaduta.",
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TutorialSocialMediaPage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TutorialHint(
            step = "PASSO 3",
            title = "Blocca le app",
            text = "Nella sfida Social Media premi “Blocca app”, poi seleziona le app da bloccare. Quando il blocco è attivo, il timer continua. Se disattivi il blocco, registri una ricaduta e perdi i giorni accumulati."
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Social Media",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        AppCard {
            Text(
                text = "Stay Focused",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "\"Riprendi il controllo della tua attenzione.\"",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            CleanTimerText("30 : 14 : 25 : 10")

            Text(
                text = "GIORNI   ORE   MIN   SEC",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Blocco attivo",
                color = Color(0xFF008C3A),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(14.dp))

        AppBlockStatusCard()

        Spacer(Modifier.height(14.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            onClick = {},
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D55B3))
        ) {
            Text("Blocca app", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(14.dp))

        BlockableAppCard(
            icon = "📱",
            name = "WhatsApp",
            packageName = "com.whatsapp"
        )

        Spacer(Modifier.height(10.dp))

        BlockableAppCard(
            icon = "📱",
            name = "Instagram",
            packageName = "com.instagram.android"
        )
    }
}

@Composable
private fun TutorialGamblingPage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TutorialHint(
            step = "PASSO 4",
            title = "Gestisci le app di gioco",
            text = "Nella sfida Gioco d'Azzardo puoi attivare il blocco app per limitare l’accesso alle app di scommesse o casinò. Il timer mostra da quanto tempo stai resistendo."
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Gioco d'Azzardo",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        AppCard {
            Text(
                text = "Stay Strong",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "\"Ogni giorno libero è una vittoria.\"",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            CleanTimerText("45 : 06 : 15 : 20")

            Text(
                text = "GIORNI   ORE   MIN   SEC",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "€ - risparmiati",
                color = Color(0xFF00A63E),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(14.dp))

        AppBlockStatusCard()

        Spacer(Modifier.height(14.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            onClick = {},
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D55B3))
        ) {
            Text("Blocca app", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(14.dp))

        BlockableAppCard(
            icon = "🎲",
            name = "App scommesse",
            packageName = "app.selezionata"
        )

        Spacer(Modifier.height(10.dp))

        BlockableAppCard(
            icon = "🎰",
            name = "App casinò",
            packageName = "app.selezionata"
        )
    }
}

@Composable
private fun TutorialSosPage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TutorialHint(
            step = "PASSO 5",
            title = "SOS valido per tutte le sfide",
            text = "Il pulsante SOS Support serve per tutte le sfide: Alcol, Fumo, Social Media e Gioco d'Azzardo. Usalo quando senti un impulso."
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "SOS Support",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Non devi cedere adesso.",
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(22.dp))

        AppCard {
            Text(
                text = "58",
                style = MaterialTheme.typography.displayLarge,
                color = Color(0xFF2563EB),
                textAlign = TextAlign.Center
            )

            Text(
                text = "secondi",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Respira. Aspetta. L’impulso passerà.",
                color = Color(0xFF166534),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Quando il timer finisce, torna alla sfida e continua il percorso.",
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            onClick = {},
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Torna alla sfida", color = Color(0xFF6D55B3))
        }
    }
}

@Composable
private fun TutorialStatsPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        TutorialHint(
            step = "PASSO 6",
            title = "Leggi i tuoi progressi",
            text = "Qui controlli giorni di astinenza, soldi risparmiati, quantità evitate, ricadute e andamento nel tempo."
        )

        Spacer(Modifier.height(14.dp))

        AppCard {
            Text(
                text = "🍷 Sfida Alcol",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            InfoRow("Giorni", "-")
            InfoRow("Soldi risparmiati", "€ -")
            InfoRow("Quantità evitata", "-")
            InfoRow("Ricadute", "-")
        }

        Spacer(Modifier.height(14.dp))

        AppCard {
            Text(
                text = "Andamento soldi nel tempo",
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start
            )

            Spacer(Modifier.height(8.dp))

            RealTutorialLineChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                values = listOf(4f, 8f, 13f, 18f, 24f, 30f, 37f)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Il grafico mostra l’andamento dei progressi nel tempo.",
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TutorialFriendRequestsPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        TutorialHint(
            step = "PASSO 7",
            title = "Richieste amici",
            text = "Nel menu Richieste puoi cercare un utente tramite email, inviare una richiesta di amicizia, vedere le richieste ricevute e controllare la lista dei tuoi amici."
        )

        Spacer(Modifier.height(14.dp))

        FriendTabs(selectedRequests = true)

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Aggiungi amico",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )

        Spacer(Modifier.height(8.dp))

        AppCard {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Email utente") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                onClick = {},
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D55B3))
            ) {
                Text("Cerca", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Richieste ricevute",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )

        Spacer(Modifier.height(8.dp))

        SmallWhiteCard {
            Text(
                text = "Nessuna richiesta ricevuta.",
                color = Color(0xFF6B7280),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "I tuoi amici",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )

        Spacer(Modifier.height(8.dp))

        SmallWhiteCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Utente 1",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )

                    Text(
                        text = "utente1@example.com",
                        color = Color(0xFF94A3B8),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Amico",
                    color = Color(0xFF008C3A),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun TutorialFriendRankingPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        TutorialHint(
            step = "PASSO 8",
            title = "Classifiche amici",
            text = "Nel menu Classifiche puoi scegliere una sfida tra Alcol, Fumo, Social Media e Azzardo. Dopo aver scelto la sfida, vedi la classifica basata sui giorni di astinenza."
        )

        Spacer(Modifier.height(14.dp))

        FriendTabs(selectedRequests = false)

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChallengeChip("Alcol", true, Modifier.weight(1f))
            ChallengeChip("Fumo", false, Modifier.weight(1f))
            ChallengeChip("Social", false, Modifier.weight(1f))
            ChallengeChip("Azzardo", false, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ALCOL",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827),
                    textAlign = TextAlign.Start
                )

                Text(
                    text = "Classifica basata sui giorni di astinenza",
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF6B7280),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Start
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    RankingColumn(
                        name = "Utente 1",
                        days = "12 giorni",
                        position = "2",
                        height = 88.dp
                    )

                    RankingColumn(
                        name = "Tu",
                        days = "30 giorni",
                        position = "1",
                        height = 116.dp
                    )

                    RankingColumn(
                        name = "Utente 2",
                        days = "8 giorni",
                        position = "3",
                        height = 78.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorialProfilePage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TutorialHint(
            step = "PASSO 9",
            title = "Gestisci il tuo profilo",
            text = "Nel profilo puoi controllare i tuoi dati, modificare le impostazioni o uscire dall’account."
        )

        Spacer(Modifier.height(18.dp))

        Surface(
            modifier = Modifier.size(84.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("👤", style = MaterialTheme.typography.displayMedium)
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Utente",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "utente@example.com",
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )

        Text(
            text = "Città",
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Impostazioni",
            modifier = Modifier.fillMaxWidth(),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Start
        )

        Spacer(Modifier.height(10.dp))

        SettingsCard("👤", "Impostazioni Account", "Email, password e dati personali")
        SettingsCard("↪", "Disconnetti", "", true)
        SettingsCard("!", "Elimina account", "", true)
    }
}

@Composable
private fun CleanTimerText(value: String) {
    Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = Color(0xFF2563EB),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun AppBlockStatusCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Blocco attivo",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = "Quando lo attivi parte il conteggio. Quando lo disattivi registri una ricaduta.",
                    color = Color(0xFF6B7280),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Switch(
                checked = true,
                onCheckedChange = {},
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF6D55B3)
                )
            )
        }
    }
}

@Composable
private fun BlockableAppCard(
    icon: String,
    name: String,
    packageName: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Text(
                    text = packageName,
                    color = Color(0xFF94A3B8),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Switch(
                checked = false,
                onCheckedChange = {},
                colors = SwitchDefaults.colors(
                    uncheckedThumbColor = Color(0xFF6B7280),
                    uncheckedTrackColor = Color(0xFFE5E7EB)
                )
            )
        }
    }
}

@Composable
private fun FriendTabs(selectedRequests: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            onClick = {},
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedRequests) Color(0xFF6D55B3) else Color.White,
                contentColor = if (selectedRequests) Color.White else Color(0xFF6D55B3)
            )
        ) {
            Text("Richieste")
        }

        Button(
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            onClick = {},
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!selectedRequests) Color(0xFF6D55B3) else Color.White,
                contentColor = if (!selectedRequests) Color.White else Color(0xFF6D55B3)
            )
        ) {
            Text("Classifiche")
        }
    }
}

@Composable
private fun ChallengeChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(42.dp),
        color = if (selected) Color(0xFF7DD3FC) else Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = Color(0xFF111827),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RankingColumn(
    name: String,
    days: String,
    position: String,
    height: Dp
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = name,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF111827),
            textAlign = TextAlign.Center
        )

        Text(
            text = days,
            color = Color.Red,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .width(78.dp)
                .height(height)
                .background(
                    color = when (position) {
                        "1" -> Color(0xFFFFC928)
                        "2" -> Color(0xFFE5E7EB)
                        else -> Color(0xFFFF8A34)
                    },
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = position,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
        }
    }
}

@Composable
private fun RealTutorialLineChart(
    modifier: Modifier = Modifier,
    values: List<Float>
) {
    val lineColor = Color(0xFF2563EB)
    val gridColor = Color(0xFFE5E7EB)
    val axisColor = Color(0xFFCBD5E1)
    val pointColor = Color(0xFF2563EB)

    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas

        val leftPadding = 26f
        val rightPadding = 14f
        val topPadding = 18f
        val bottomPadding = 26f

        val chartWidth = size.width - leftPadding - rightPadding
        val chartHeight = size.height - topPadding - bottomPadding

        val maxValue = values.maxOrNull() ?: 1f
        val minValue = values.minOrNull() ?: 0f
        val range = (maxValue - minValue).takeIf { it != 0f } ?: 1f

        repeat(4) { index ->
            val y = topPadding + chartHeight * index / 3f
            drawLine(
                color = gridColor,
                start = Offset(leftPadding, y),
                end = Offset(size.width - rightPadding, y),
                strokeWidth = 1.5f
            )
        }

        drawLine(
            color = axisColor,
            start = Offset(leftPadding, topPadding),
            end = Offset(leftPadding, topPadding + chartHeight),
            strokeWidth = 2f
        )

        drawLine(
            color = axisColor,
            start = Offset(leftPadding, topPadding + chartHeight),
            end = Offset(size.width - rightPadding, topPadding + chartHeight),
            strokeWidth = 2f
        )

        val points = values.mapIndexed { index, value ->
            val x = leftPadding + chartWidth * index / values.lastIndex
            val normalized = (value - minValue) / range
            val y = topPadding + chartHeight - normalized * chartHeight
            Offset(x, y)
        }

        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { point ->
                lineTo(point.x, point.y)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )

        points.forEach { point ->
            drawCircle(
                color = Color.White,
                radius = 6.5f,
                center = point
            )

            drawCircle(
                color = pointColor,
                radius = 4.5f,
                center = point
            )
        }
    }
}

@Composable
private fun AppCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

@Composable
private fun SmallWhiteCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            content = content
        )
    }
}

@Composable
private fun MiniStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(88.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                color = Color(0xFF2563EB),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = label,
                color = Color(0xFF111827),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ChallengeCard() {
    ChallengeCardBase(
        emoji = "🚬",
        bgColor = Color(0xFF78909C),
        iconColor = Color(0xFF607D8B),
        title = "Fumo",
        subtitle = "Respira aria pulita"
    )
}

@Composable
private fun AlcoholCard() {
    ChallengeCardBase(
        emoji = "🍺",
        bgColor = Color(0xFFFFD54F),
        iconColor = Color(0xFFFFB300),
        title = "Alcol",
        subtitle = "Resta lucido ogni giorno"
    )
}

@Composable
private fun SocialMediaCard() {
    ChallengeCardBase(
        emoji = "📱",
        bgColor = Color(0xFFF8BBD0),
        iconColor = Color(0xFFF48FB1),
        title = "Social Media",
        subtitle = "Riconnettiti con la realtà"
    )
}

@Composable
private fun GamblingCard() {
    ChallengeCardBase(
        emoji = "🎲",
        bgColor = Color(0xFF7A9475),
        iconColor = Color(0xFF5F7F5A),
        title = "Gioco d'Azzardo",
        subtitle = "Smetti di scommettere"
    )
}

@Composable
private fun ChallengeCardBase(
    emoji: String,
    bgColor: Color,
    iconColor: Color,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(
                        bgColor,
                        RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(78.dp),
                    color = iconColor,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = emoji,
                            style = MaterialTheme.typography.displaySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = subtitle,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 18.dp),
                onClick = {},
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                Text(
                    text = "Continua Sfida",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color(0xFF6B7280))
        Text(value, color = Color(0xFF111827), fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SettingsCard(
    icon: String,
    title: String,
    subtitle: String,
    danger: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                color = if (danger) Color(0xFFFFE4E6) else Color(0xFFEFF6FF),
                shape = RoundedCornerShape(8.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = icon,
                        color = if (danger) Color.Red else Color(0xFF2563EB),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (danger) Color.Red else Color(0xFF111827),
                    fontWeight = FontWeight.Bold
                )

                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = Color(0xFF94A3B8),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text("›", color = Color(0xFFCBD5E1))
        }
    }
}

@Composable
private fun TutorialBottomBar(selectedPage: Int) {
    val selectedIndex = when (selectedPage) {
        0 -> 0
        5 -> 1
        6, 7 -> 2
        8 -> 3
        else -> 0
    }

    val items = listOf(
        "🏠" to "Home",
        "📊" to "Statistiche",
        "👥" to "Amici",
        "👤" to "Profilo"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .background(Color.White),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val active = index == selectedIndex

            Surface(
                color = if (active) Color(0xFFEDE9FE) else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(item.first)

                    Text(
                        text = item.second,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) Color(0xFF6D55B3) else Color(0xFF111827),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun PageDots(
    currentPage: Int,
    totalPages: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalPages) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(if (index == currentPage) 10.dp else 8.dp)
                    .background(
                        color = if (index == currentPage) Color(0xFF6D55B3) else Color(0xFFE5E7EB),
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
private fun TutorialNavigationButtons(
    currentPage: Int,
    lastPage: Int,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp, top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedButton(
            enabled = currentPage > 0,
            onClick = onBack,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.width(112.dp)
        ) {
            Text("Indietro")
        }

        Button(
            onClick = onNext,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.width(112.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6D55B3)
            )
        ) {
            Text(if (currentPage == lastPage) "Fine" else "Avanti")
        }
    }
}