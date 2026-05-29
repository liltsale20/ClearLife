package com.example.clearlife.features.tutorial

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import com.example.clearlife.R

private data class TutorialPage(
    val title: String,
    val subtitle: String
)

@Composable
fun TutorialScreen(
    onFinish: () -> Unit
) {
    val pages = listOf(
        TutorialPage("Home", "Scegli una sfida e premi Continua Sfida."),
        TutorialPage("Sfida -", "Controlla timer, SOS, risparmio e ricadute."),
        TutorialPage("Social Media", "Blocca le app e proteggi i tuoi giorni."),
        TutorialPage("Gioco d'Azzardo", "Gestisci il blocco delle app di gioco."),
        TutorialPage("SOS Support", "Usa il supporto quando senti un impulso."),
        TutorialPage("Statistiche", "Leggi progressi, richieste, amici e grafici."),
        TutorialPage("Richieste", "Gestisci richieste ricevute e amici."),
        TutorialPage("Classifiche", "Confronta i progressi con gli amici."),
        TutorialPage("Profilo", "Gestisci account, impostazioni e medaglie."),
        TutorialPage("Notifiche", "Campanella: richieste e obiettivi raggiunti.")
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onSurface,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shadowElevation = 4.dp,
                    modifier = Modifier.statusBarsPadding()
                ) {
                    TutorialTopBar(onBellClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(9) }
                    })
                }
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    TutorialBottomBar(selectedPage = pagerState.currentPage)
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background,
                                if (isSystemInDarkTheme()) Color(0xFF1E1E2C) else Color(0xFFE8F1EF)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Progress Indicator
                    TutorialProgressBar(
                        progress = (pagerState.currentPage + 1).toFloat() / pages.size,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.Top
                    ) { pageIndex ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + expandVertically()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = pages[pageIndex].title,
                                        style = TextStyle(
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shadow = Shadow(
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                                offset = Offset(2f, 2f),
                                                blurRadius = 4f
                                            )
                                        ),
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = pages[pageIndex].subtitle,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )

                                    Spacer(Modifier.height(24.dp))
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 24.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                when (pageIndex) {
                                    0 -> TutorialHomePage()
                                    1 -> TutorialChallengePage()
                                    2 -> TutorialSocialMediaPage()
                                    3 -> TutorialGamblingPage()
                                    4 -> TutorialSosPage()
                                    5 -> TutorialStatsPage()
                                    6 -> TutorialFriendRequestsPage()
                                    7 -> TutorialFriendRankingPage()
                                    8 -> TutorialProfilePage()
                                    9 -> TutorialNotificationsPage()
                                }
                            }
                        }
                    }

                    // Navigation at bottom
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.8f))
                                )
                            )
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        PageDots(currentPage = pagerState.currentPage, totalPages = pages.size)

                        Spacer(Modifier.height(12.dp))

                        TutorialNavigationButtons(
                            currentPage = pagerState.currentPage,
                            lastPage = pages.lastIndex,
                            onBack = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            onNext = {
                                if (pagerState.currentPage == pages.lastIndex) {
                                    onFinish()
                                } else {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialTopBar(onBellClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        HeaderButton("?")

        Text(
            text = "Tutorial ClearLife",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        HeaderButton("🔔", onClick = onBellClick)
    }
}

@Composable
private fun HeaderButton(text: String, onClick: () -> Unit = {}) {
    Surface(
        modifier = Modifier.size(width = 42.dp, height = 34.dp),
        color = MaterialTheme.colorScheme.outline,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(9.dp),
        shadowElevation = 2.dp,
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = text, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun TutorialHint(step: String, title: String, text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.5f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = step,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun TutorialHomePage() {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TutorialHint(
            step = "PASSO 1",
            title = "Scegli o continua una sfida",
            text = "Nella Home tocchi una card, entri nella sfida e continui il percorso. Tutti i valori del tutorial restano generici."
        )
        Spacer(Modifier.height(14.dp))

        AppCard {
            Text("Bentornato!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("Continua il tuo percorso e scegli una sfida.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("NEVER GIVE UP", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniStat(value = "-", label = "Giorni", modifier = Modifier.weight(1f))
            MiniStat(value = "-", label = "Sfide", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))
        Text("⬇ Tocca una sfida per continuare", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TutorialHint(
            step = "PASSO 2",
            title = "Controlla la sfida attiva",
            text = "Qui vedi dati generici della sfida: giorni, ore, minuti, secondi, risparmio e pulsante SOS."
        )

        Spacer(Modifier.height(16.dp))
        Text("Sfida -", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))

        AppCard {
            Text("Stay Strong", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("\"Ogni giorno è una vittoria.\"", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            CleanTimerText("- : - : - : -")
            Text("GIORNI   ORE   MIN   SEC", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("€ - risparmiati", color = Color(0xFF00A63E), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(14.dp))
        Text("⬇ Premi SOS quando senti un impulso", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            onClick = {},
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) { Text("SOS SUPPORT", fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            onClick = {},
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.tertiaryContainer
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Text(
                "Ho ceduto",
                color = MaterialTheme.colorScheme.tertiaryContainer
            )
        }
        Spacer(Modifier.height(8.dp))
        Text("Usa questo pulsante solo per registrare una ricaduta.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun TutorialSocialMediaPage() {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TutorialHint(
            step = "PASSO 3",
            title = "Blocca le app",
            text = "Premi Blocca app, seleziona le app e mantieni il blocco attivo per proteggere i progressi."
        )
        Spacer(Modifier.height(16.dp))
        Text("Social Media", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))

        AppCard {
            Text("Stay Focused", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("\"Riprendi il controllo della tua attenzione.\"", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            CleanTimerText("- : - : - : -")
            Text("GIORNI   ORE   MIN   SEC", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("Blocco attivo", color = Color(0xFF008C3A), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(14.dp))
        AppBlockStatusCard()
        Spacer(Modifier.height(14.dp))
        Button(modifier = Modifier.fillMaxWidth().height(48.dp), onClick = {}, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("Blocca app", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        BlockableAppCard(icon = "📱", name = "WhatsApp", packageName = "com.whatsapp")
        Spacer(Modifier.height(10.dp))
        BlockableAppCard(icon = "📱", name = "Instagram", packageName = "com.instagram.android")
    }
}

@Composable
private fun TutorialGamblingPage() {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TutorialHint(
            step = "PASSO 4",
            title = "Gestisci le app di gioco",
            text = "Attiva il blocco per limitare l’accesso alle app di scommesse o casinò."
        )
        Spacer(Modifier.height(16.dp))
        Text("Gioco d'Azzardo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))

        AppCard {
            Text("Stay Strong", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("\"Ogni giorno libero è una vittoria.\"", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            CleanTimerText("- : - : - : -")
            Text("GIORNI   ORE   MIN   SEC", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("€ - risparmiati", color = Color(0xFF00A63E), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(14.dp))
        AppBlockStatusCard()
        Spacer(Modifier.height(14.dp))
        Button(modifier = Modifier.fillMaxWidth().height(48.dp), onClick = {}, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("Blocca app", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        BlockableAppCard(icon = "🎲", name = "App scommesse", packageName = "app.selezionata")
        Spacer(Modifier.height(10.dp))
        BlockableAppCard(icon = "🎰", name = "App casinò", packageName = "app.selezionata")
    }
}

@Composable
private fun TutorialSosPage() {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TutorialHint(
            step = "PASSO 5",
            title = "SOS valido per tutte le sfide",
            text = "Usa SOS Support quando senti un impulso: respiri, aspetti e poi torni alla sfida."
        )
        Spacer(Modifier.height(20.dp))
        Text("SOS Support", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("Non devi cedere adesso.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))

        AppCard {
            Text("-", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
            Text("secondi", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Text("Respira. Aspetta. L’impulso passerà.", color = Color(0xFF166534), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(14.dp))
        Text("Quando il timer finisce, torna alla sfida e continua il percorso.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        OutlinedButton(modifier = Modifier.fillMaxWidth().height(48.dp), onClick = {}, shape = RoundedCornerShape(12.dp)) {
            Text("Torna alla sfida", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun TutorialStatsPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        TutorialHint(
            step = "PASSO 6",
            title = "Leggi i tuoi progressi",
            text = "Qui controlli giorni, soldi risparmiati, quantità evitata, ricadute e andamento nel tempo."
        )
        Spacer(Modifier.height(14.dp))

        AppCard {
            Text("Sfida -", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            InfoRow("Giorni", "-")
            InfoRow("Soldi risparmiati", "€ -")
            InfoRow("Quantità evitata", "-")
            InfoRow("Ricadute", "-")
        }

        Spacer(Modifier.height(14.dp))
        AppCard {
            Text("Andamento soldi nel tempo", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Start)
            Spacer(Modifier.height(8.dp))
            TutorialLineChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                values = listOf(4f, 9f, 7f, 15f, 12f, 20f, 18f)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Il grafico mostra l’andamento dei progressi nel tempo.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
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
            text = "Qui vedi una richiesta ricevuta da Utente 1 e sotto la lista amici con Utente 2."
        )
        Spacer(Modifier.height(14.dp))
        FriendTabs(selectedRequests = true)
        Spacer(Modifier.height(14.dp))

        SectionTitle("Aggiungi amico")
        Spacer(Modifier.height(8.dp))
        AppCard {
            OutlinedTextField(value = "", onValueChange = {}, placeholder = { Text("Email utente") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(12.dp))
            Button(modifier = Modifier.fillMaxWidth().height(46.dp), onClick = {}, shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("Cerca", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionTitle("Richieste ricevute")
        Spacer(Modifier.height(8.dp))
        UserRequestCard(name = "Utente 1", email = "utente1@example.com")

        Spacer(Modifier.height(18.dp))
        SectionTitle("I tuoi amici")
        Spacer(Modifier.height(8.dp))
        FriendCard(name = "Utente 2", email = "utente2@example.com")
    }
}

@Composable
private fun TutorialFriendRankingPage() {
    Column(modifier = Modifier.fillMaxWidth()) {
        TutorialHint(
            step = "PASSO 8",
            title = "Classifiche amici",
            text = "Scegli una sfida e confronta i giorni generici con i tuoi amici."
        )
        Spacer(Modifier.height(14.dp))
        FriendTabs(selectedRequests = false)
        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChallengeChip("Alcol", true, Modifier.weight(1f))
            ChallengeChip("Fumo", false, Modifier.weight(1f))
            ChallengeChip("Social", false, Modifier.weight(1f))
            ChallengeChip("Azzardo", false, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SFIDA -", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Start)
                Text("Classifica basata sui giorni di astinenza", modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start)
                Spacer(Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.Bottom) {
                    RankingColumn(name = "Utente 1", days = "- giorni", position = "2", height = 88.dp)
                    RankingColumn(name = "Tu", days = "- giorni", position = "1", height = 116.dp)
                    RankingColumn(name = "Utente 2", days = "- giorni", position = "3", height = 78.dp)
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
            text = "Nel profilo puoi controllare i tuoi dati, vedere le medaglie e modificare le impostazioni."
        )

        Spacer(Modifier.height(18.dp))

        Surface(
            modifier = Modifier.size(84.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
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

        val mutedColor = Color(0xFF94A3B8)
        Text(
            text = "utente@example.com",
            color = mutedColor,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Città",
            color = mutedColor,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Medaglie",
            modifier = Modifier.fillMaxWidth(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start
        )

        Spacer(Modifier.height(10.dp))

        SmallWhiteCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MedalPreview("🏅", "7 giorni", Modifier.weight(1f))
                MedalPreview("🏆", "30 giorni", Modifier.weight(1f))
                MedalPreview("💎", "60 giorni", Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Impostazioni",
            modifier = Modifier.fillMaxWidth(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start
        )

        Spacer(Modifier.height(10.dp))

        SettingsCard("👤", "Impostazioni Account", "Email, password e dati personali")
        SettingsCard("↪", "Disconnetti", "", true)
        SettingsCard("!", "Elimina account", "", true)
    }
}

@Composable
private fun TutorialNotificationsPage() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth()) {
        TutorialHint(
            step = "CAMPANELLA",
            title = "Notifiche",
            text = "Quando tocchi la campanella in alto arrivi qui: puoi cambiare tra Richieste e Obiettivi."
        )
        Spacer(Modifier.height(14.dp))

        Text("Notifiche", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                modifier = Modifier.weight(1f).height(44.dp),
                onClick = { selectedTab = 0 },
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (selectedTab == 0) Color.White else MaterialTheme.colorScheme.primary
                )
            ) { Text("Richieste") }

            Button(
                modifier = Modifier.weight(1f).height(44.dp),
                onClick = { selectedTab = 1 },
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (selectedTab == 1) Color.White else MaterialTheme.colorScheme.primary
                )
            ) { Text("Obiettivi") }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (selectedTab == 0) {
            SectionTitle("Richieste di amicizia")
            Spacer(Modifier.height(8.dp))
            UserRequestCard(name = "Utente 1", email = "utente1@example.com")
            Spacer(Modifier.height(10.dp))
            UserRequestCard(name = "Utente 2", email = "utente2@example.com")
        } else {
            SectionTitle("Obiettivi raggiunti")
            Spacer(Modifier.height(8.dp))
            ObjectiveNotificationCard("Obiettivo raggiunto!", "Hai raggiunto - giorni nella sfida - 💪", "Raggiunto il: -")
            ObjectiveNotificationCard("Nuova medaglia!", "Hai sbloccato una medaglia generica 🏅", "Raggiunto il: -")
            ObjectiveNotificationCard("Progresso aggiornato!", "Hai completato un nuovo traguardo", "Raggiunto il: -")
        }
    }
}

@Composable
private fun TutorialLineChart(
    modifier: Modifier = Modifier,
    values: List<Float>
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val axisColor = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas

        val leftPadding = 28f
        val rightPadding = 12f
        val topPadding = 12f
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
                strokeWidth = 1.4f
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

        points.zipWithNext().forEach { (startPoint, endPoint) ->
            drawLine(
                color = lineColor,
                start = startPoint,
                end = endPoint,
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }

        points.forEach { point ->
            drawCircle(color = Color.White, radius = 6.5f, center = point)
            drawCircle(color = lineColor, radius = 4.5f, center = point)
        }
    }
}

@Composable
private fun ProgressGridChart() {
    val columns = 7
    val rows = 5
    val activeCells = listOf(1, 2, 3, 7, 8, 9, 10, 14, 15, 16, 17, 18, 21, 22, 23, 24, 25, 28, 29, 30)

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        for (row in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (column in 0 until columns) {
                    val index = row * columns + column
                    val active = index in activeCells
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom").forEach {
                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun UserRequestCard(name: String, email: String) {
    SmallWhiteCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) { Text("👤") }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                val mutedColor = Color(0xFF94A3B8)
                Text(email, color = mutedColor, style = MaterialTheme.typography.bodySmall)
                Text("Vuole essere tuo amico", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = {}, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), contentPadding = PaddingValues(horizontal = 12.dp)) {
                Text("✓")
            }
            Spacer(Modifier.width(6.dp))
            OutlinedButton(onClick = {}, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
                Text("×", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun FriendCard(name: String, email: String) {
    SmallWhiteCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = Color(0xFFE0F2FE)) {
                Box(contentAlignment = Alignment.Center) { Text("🙂") }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                val mutedColor = Color(0xFF94A3B8)
                Text(email, color = mutedColor, style = MaterialTheme.typography.bodySmall)
            }
            Text("Amico", color = Color(0xFF008C3A), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ObjectiveNotificationCard(title: String, subtitle: String, date: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEDD5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(2.dp))
            Text(date, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun MedalPreview(icon: String, label: String, modifier: Modifier = Modifier) {
    val softBlue = if (isSystemInDarkTheme()) Color(0xFF1E3A8A) else Color(0xFFEFF6FF)
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(modifier = Modifier.size(62.dp), shape = RoundedCornerShape(18.dp), color = softBlue, shadowElevation = 2.dp) {
            Box(contentAlignment = Alignment.Center) { Text(icon, style = MaterialTheme.typography.headlineMedium) }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CleanTimerText(value: String) {
    Text(text = value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
}

@Composable
private fun AppBlockStatusCard() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Blocco attivo", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(text = "Quando lo attivi parte il conteggio. Quando lo disattivi registri una ricaduta.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = true, onCheckedChange = {}, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary))
        }
    }
}

@Composable
private fun BlockableAppCard(icon: String, name: String, packageName: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                val mutedColor = Color(0xFF94A3B8)
                Text(packageName, color = mutedColor, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = false, onCheckedChange = {}, colors = SwitchDefaults.colors(uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant))
        }
    }
}

@Composable
private fun FriendTabs(selectedRequests: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            modifier = Modifier.weight(1f).height(44.dp),
            onClick = {},
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (selectedRequests) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, contentColor = if (selectedRequests) Color.White else if (isSystemInDarkTheme()) Color.White else MaterialTheme.colorScheme.primary)
        ) { Text("Richieste") }
        Button(
            modifier = Modifier.weight(1f).height(44.dp),
            onClick = {},
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (!selectedRequests) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, contentColor = if (!selectedRequests) Color.White else if (isSystemInDarkTheme()) Color.White else MaterialTheme.colorScheme.primary)
        ) { Text("Classifiche") }
    }
}

@Composable
private fun ChallengeChip(text: String, selected: Boolean, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(42.dp), color = if (selected) Color(0xFF7DD3FC) else MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp), shadowElevation = 1.dp) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = text, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun RankingColumn(name: String, days: String, position: String, height: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Text(days, color = Color.Red, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        Box(
            modifier = Modifier.width(78.dp).height(height).background(
                color = when (position) {
                    "1" -> Color(0xFFFFC928)
                    "2" -> MaterialTheme.colorScheme.outlineVariant
                    else -> Color(0xFFFF8A34)
                },
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(position, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun AppCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface), elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, content = content)
    }
}

@Composable
private fun SmallWhiteCard(content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), content = content)
    }
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(88.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.outline),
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
                value,
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
private fun ChallengeCard() {
    ChallengeCardBase(
        iconRes = R.drawable.ic_smoking_rooms,
        panelColor = Color(0xFF2196F3),
        title = "Fumo",
        subtitle = "Respira aria pulita"
    )
}

@Composable
private fun AlcoholCard() {
    ChallengeCardBase(
        iconRes = R.drawable.ic_local_bar,
        panelColor = Color(0xFFFF9800),
        title = "Alcol",
        subtitle = "Resta lucido ogni giorno"
    )
}

@Composable
private fun SocialMediaCard() {
    ChallengeCardBase(
        iconRes = R.drawable.ic_phone_android,
        panelColor = Color(0xFF9C27B0),
        title = "Social Media",
        subtitle = "Riconnettiti con la realtà"
    )
}

@Composable
private fun GamblingCard() {
    ChallengeCardBase(
        iconRes = R.drawable.ic_casino,
        panelColor = Color(0xFF4CAF50),
        title = "Gioco d'Azzardo",
        subtitle = "Smetti di scommettere"
    )
}

@Composable
private fun ChallengeCardBase(
    iconRes: Int,
    panelColor: Color,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(125.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(105.dp)
                    .fillMaxHeight()
                    .background(panelColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start
                )

                Spacer(Modifier.height(4.dp))

                val mutedColor = Color(0xFF94A3B8)
                Text(
                    text = subtitle,
                    color = mutedColor,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Start
                )

                Spacer(Modifier.weight(1f))

                Button(
                    modifier = Modifier.align(Alignment.End),
                    onClick = {},
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        "Continua Sfida",
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Start)
}

@Composable
private fun SettingsCard(icon: String, title: String, subtitle: String, danger: Boolean = false) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(42.dp), color = if (danger) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(icon, color = if (danger) Color.Red else MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center) }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = if (danger) Color.Red else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    val mutedColor = Color(0xFF94A3B8)
                    Text(subtitle, color = mutedColor, style = MaterialTheme.typography.bodySmall)
                }
            }
            Text("›", color = MaterialTheme.colorScheme.outline)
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
        R.drawable.ic_home to "Home",
        R.drawable.ic_statistiche to "Statistiche",
        R.drawable.ic_amici to "Amici",
        R.drawable.ic_profilo to "Profilo"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val active = index == selectedIndex
            val scale by animateFloatAsState(
                targetValue = if (active) 1.2f else 1f,
                label = "scale"
            )

            Surface(
                color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.animateContentSize()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = item.first),
                        contentDescription = item.second,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                    )

                    if (active) {
                        Text(
                            text = item.second,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageDots(currentPage: Int, totalPages: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        repeat(totalPages) { index ->
            Box(modifier = Modifier.padding(horizontal = 4.dp).size(if (index == currentPage) 10.dp else 8.dp).background(color = if (index == currentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape = CircleShape))
        }
    }
}

@Composable
private fun TutorialNavigationButtons(currentPage: Int, lastPage: Int, onBack: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (currentPage > 0) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Text(
                    "Indietro",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = onNext,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = if (currentPage == lastPage) "Inizia Ora ✨" else "Continua",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun TutorialProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary)
                    )
                )
        )
    }
}
