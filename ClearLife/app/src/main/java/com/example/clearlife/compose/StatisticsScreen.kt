package com.example.clearlife.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clearlife.StatisticsViewModel
import com.example.clearlife.data.challengers.AlcolDailyStat
import com.example.clearlife.data.challengers.AzzardoDailyStat
import com.example.clearlife.data.challengers.ChallengeStats
import com.example.clearlife.data.challengers.FumoDailyStat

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
private fun appButtonUnselected() =
    if (isSystemInDarkTheme()) Color(0xFF334155) else Color.White

@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel) {

    val statistiche = viewModel.statisticheSfide
        .observeAsState(emptyList())
        .value

    val storicoAlcol = viewModel.storicoAlcol
        .observeAsState(emptyList())
        .value

    val storicoFumo = viewModel.storicoFumo
        .observeAsState(emptyList())
        .value

    val storicoAzzardo = viewModel.storicoAzzardo
        .observeAsState(emptyList())
        .value

    var sfidaSelezionata by remember {
        mutableStateOf("ALCOL")
    }

    val statisticheSfidaSelezionata =
        statistiche.filter { it.tipoSfida == sfidaSelezionata }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundColor())
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            text = "Statistiche",
            style = MaterialTheme.typography.headlineMedium,
            color = appTextPrimary()
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SfidaStatButton("ALCOL", "Alcol", sfidaSelezionata, Modifier.weight(1f)) {
                sfidaSelezionata = "ALCOL"
            }

            SfidaStatButton("FUMO", "Fumo", sfidaSelezionata, Modifier.weight(1f)) {
                sfidaSelezionata = "FUMO"
            }

            SfidaStatButton("SOCIAL", "Social", sfidaSelezionata, Modifier.weight(1f)) {
                sfidaSelezionata = "SOCIAL"
            }

            SfidaStatButton("AZZARDO", "Azzardo", sfidaSelezionata, Modifier.weight(1f)) {
                sfidaSelezionata = "AZZARDO"
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (statistiche.isEmpty()) {
            Text(
                text = "Non ci sono ancora statistiche disponibili.",
                color = appTextSecondary()
            )
        } else if (statisticheSfidaSelezionata.isEmpty()) {
            EmptyStatsCard("Non ci sono ancora statistiche per questa sfida.")
        } else {
            statisticheSfidaSelezionata.forEach { sfida ->
                StatisticaSfidaCard(
                    sfida = sfida,
                    storicoAlcol = storicoAlcol,
                    storicoFumo = storicoFumo,
                    storicoAzzardo = storicoAzzardo
                )

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun SfidaStatButton(
    sfida: String,
    testo: String,
    sfidaSelezionata: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val selezionata = sfida == sfidaSelezionata

    Button(
        modifier = modifier.height(38.dp),
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selezionata) Color(0xFFD9F99D) else appButtonUnselected(),
            contentColor = if (isSystemInDarkTheme() && !selezionata) Color.White else Color(0xFF111827)
        ),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(
            text = testo,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun StatisticaSfidaCard(
    sfida: ChallengeStats,
    storicoAlcol: List<AlcolDailyStat>,
    storicoFumo: List<FumoDailyStat>,
    storicoAzzardo: List<AzzardoDailyStat>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = appCardColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "${iconaSfida(sfida.tipoSfida)} ${nomeSfida(sfida.tipoSfida)}",
                style = MaterialTheme.typography.titleLarge,
                color = appTextPrimary()
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatRow("Giorni", sfida.giorni.toString())

            when (sfida.tipoSfida) {
                "ALCOL" -> {
                    StatRow("Soldi risparmiati ora", "€ %.2f".format(sfida.soldiRisparmiati))
                    StatRow("Bicchieri evitati ora", sfida.bicchieriEvitati.toString())
                    StatRow("Soldi storici", "€ %.2f".format(sfida.soldiRisparmiatiTotali))
                    StatRow("Bicchieri storici", sfida.bicchieriEvitatiTotali.toString())
                    StatRow("Ricadute", sfida.ricaduteTotali.toString())
                }

                "FUMO" -> {
                    StatRow("Soldi risparmiati ora", "€ %.2f".format(sfida.soldiRisparmiati))
                    StatRow("Sigarette evitate ora", sfida.sigaretteEvitate.toString())
                    StatRow("Soldi storici", "€ %.2f".format(sfida.soldiRisparmiatiTotali))
                    StatRow("Sigarette storiche", sfida.sigaretteEvitateTotali.toString())
                    StatRow("Ricadute", sfida.ricaduteTotali.toString())
                }

                "SOCIAL" -> {
                    StatRow("App bloccate", sfida.appBloccate.size.toString())
                    StatRow("Blocco attivo", if (sfida.bloccoAttivo) "Sì" else "No")
                    StatRow("Tentativi bloccati", sfida.tentativiBloccati.toString())
                }

                "AZZARDO" -> {
                    StatRow("Soldi risparmiati ora", "€ %.2f".format(sfida.soldiRisparmiati))
                    StatRow("Soldi storici", "€ %.2f".format(sfida.soldiRisparmiatiTotali))
                    StatRow("Ricadute", sfida.ricaduteTotali.toString())
                    StatRow("App bloccate", sfida.appBloccate.size.toString())
                    StatRow("Blocco attivo", if (sfida.bloccoAttivo) "Sì" else "No")
                    StatRow("Tentativi bloccati", sfida.tentativiBloccati.toString())
                }
            }
        }
    }

    if (sfida.tipoSfida == "ALCOL" && storicoAlcol.isNotEmpty()) {
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Andamento Alcol",
            style = MaterialTheme.typography.titleLarge,
            color = appTextPrimary()
        )

        Spacer(modifier = Modifier.height(12.dp))

        LineChart(
            title = "Saldo soldi nel tempo",
            values = storicoAlcol.map {
                it.data.takeLast(5) to it.saldoSoldiNetto.toFloat()
            },
            minLabel = "0",
            maxLabel = "€"
        )

        Spacer(modifier = Modifier.height(14.dp))

        LineChart(
            title = "Saldo bicchieri nel tempo",
            values = storicoAlcol.map {
                it.data.takeLast(5) to it.saldoBicchieriNetto.toFloat()
            },
            minLabel = "0",
            maxLabel = "bicchieri"
        )

        Spacer(modifier = Modifier.height(14.dp))

        LineChart(
            title = "Ricadute nel tempo",
            values = storicoAlcol.map {
                it.data.takeLast(5) to if (it.ricaduta) 1f else 0f
            },
            minLabel = "0 = no",
            maxLabel = "1 = sì"
        )
    }

    if (sfida.tipoSfida == "FUMO" && storicoFumo.isNotEmpty()) {
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Andamento Fumo",
            style = MaterialTheme.typography.titleLarge,
            color = appTextPrimary()
        )

        Spacer(modifier = Modifier.height(12.dp))

        LineChart(
            title = "Saldo soldi nel tempo",
            values = storicoFumo.map {
                it.data.takeLast(5) to it.saldoSoldiNetto.toFloat()
            },
            minLabel = "0",
            maxLabel = "€"
        )

        Spacer(modifier = Modifier.height(14.dp))

        LineChart(
            title = "Saldo sigarette nel tempo",
            values = storicoFumo.map {
                it.data.takeLast(5) to it.saldoSigaretteNetto.toFloat()
            },
            minLabel = "0",
            maxLabel = "sigarette"
        )

        Spacer(modifier = Modifier.height(14.dp))

        LineChart(
            title = "Ricadute nel tempo",
            values = storicoFumo.map {
                it.data.takeLast(5) to if (it.ricaduta) 1f else 0f
            },
            minLabel = "0 = no",
            maxLabel = "1 = sì"
        )
    }

    if (sfida.tipoSfida == "AZZARDO" && storicoAzzardo.isNotEmpty()) {
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Andamento Azzardo",
            style = MaterialTheme.typography.titleLarge,
            color = appTextPrimary()
        )

        Spacer(modifier = Modifier.height(12.dp))

        LineChart(
            title = "Saldo soldi nel tempo",
            values = storicoAzzardo.map {
                it.data.takeLast(5) to it.saldoSoldiNetto.toFloat()
            },
            minLabel = "0",
            maxLabel = "€"
        )

        Spacer(modifier = Modifier.height(14.dp))

        LineChart(
            title = "Ricadute nel tempo",
            values = storicoAzzardo.map {
                it.data.takeLast(5) to if (it.ricaduta) 1f else 0f
            },
            minLabel = "0 = no",
            maxLabel = "1 = sì"
        )
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = appTextSecondary()
        )

        Text(
            text = value,
            color = appTextPrimary()
        )
    }
}

@Composable
private fun LineChart(
    title: String,
    values: List<Pair<String, Float>>,
    minLabel: String = "0",
    maxLabel: String = ""
) {
    val labelStep = if (values.size <= 6) 1 else values.size / 5

    val visibleLabels = values.filterIndexed { index, _ ->
        index % labelStep == 0 || index == values.lastIndex
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = appCardColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = appTextPrimary()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                if (values.isEmpty()) return@Canvas

                val maxValue = values.maxOfOrNull { it.second } ?: 1f
                val safeMax = if (maxValue == 0f) 1f else maxValue

                val stepX =
                    if (values.size == 1) size.width else size.width / (values.size - 1)

                val points = values.mapIndexed { index, item ->
                    val x = if (values.size == 1) size.width / 2 else index * stepX
                    val normalized = item.second / safeMax
                    val y = size.height - (normalized * size.height)

                    Offset(x, y)
                }

                for (i in 0 until points.size - 1) {
                    drawLine(
                        color = Color(0xFF2563EB),
                        start = points[i],
                        end = points[i + 1],
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }

                points.forEach { point ->
                    drawCircle(
                        color = Color(0xFF22C55E),
                        radius = 6f,
                        center = point
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(minLabel, color = appTextSecondary())
                Text(maxLabel, color = appTextSecondary())
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                visibleLabels.forEach { item ->
                    Text(
                        text = item.first,
                        color = appTextSecondary(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStatsCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = appCardColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = appTextSecondary()
        )
    }
}

private fun nomeSfida(tipo: String): String {
    return when (tipo) {
        "ALCOL" -> "Sfida Alcol"
        "FUMO" -> "Sfida Fumo"
        "SOCIAL" -> "Sfida Social"
        "AZZARDO" -> "Sfida Azzardo"
        else -> tipo
    }
}

private fun iconaSfida(tipo: String): String {
    return when (tipo) {
        "ALCOL" -> "🍷"
        "FUMO" -> "🚭"
        "SOCIAL" -> "📱"
        "AZZARDO" -> "🎲"
        else -> "📊"
    }
}