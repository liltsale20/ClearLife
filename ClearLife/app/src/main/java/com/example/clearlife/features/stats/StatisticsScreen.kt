package com.example.clearlife.features.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.clearlife.data.model.AlcolDailyStat
import com.example.clearlife.data.model.AzzardoDailyStat
import com.example.clearlife.data.model.ChallengeStats
import com.example.clearlife.data.model.FumoDailyStat
import com.example.clearlife.data.model.SocialDailyStat
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

private val ColorSano = Color(0xFF22C55E)
private val ColorRicaduta = Color(0xFFEF4444)
private val ColorProtetto = Color(0xFFF59E0B)

@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel) {

    val statistiche = viewModel.statisticheSfide.observeAsState(emptyList()).value
    val storicoAlcol = viewModel.storicoAlcol.observeAsState(emptyList()).value
    val storicoFumo = viewModel.storicoFumo.observeAsState(emptyList()).value
    val storicoAzzardo = viewModel.storicoAzzardo.observeAsState(emptyList()).value
    val storicoSocial = viewModel.storicoSocial.observeAsState(emptyList()).value

    var sfidaSelezionata by remember { mutableStateOf("ALCOL") }

    val statisticheSfidaSelezionata =
        statistiche.filter { it.tipoSfida == sfidaSelezionata }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Text(
            text = "Statistiche",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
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
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (statisticheSfidaSelezionata.isEmpty()) {
            EmptyStatsCard("Non ci sono ancora statistiche per questa sfida.")
        } else {
            statisticheSfidaSelezionata.forEach { sfida ->
                StatisticaSfidaCard(
                    sfida = sfida,
                    storicoAlcol = storicoAlcol,
                    storicoFumo = storicoFumo,
                    storicoAzzardo = storicoAzzardo,
                    storicoSocial = storicoSocial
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
            containerColor = if (selezionata) Color(0xFFD9F99D) else MaterialTheme.colorScheme.outline,
            contentColor = if (selezionata) Color(0xFF111827) else MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(
            text = testo,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selezionata) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun StatisticaSfidaCard(
    sfida: ChallengeStats,
    storicoAlcol: List<AlcolDailyStat>,
    storicoFumo: List<FumoDailyStat>,
    storicoAzzardo: List<AzzardoDailyStat>,
    storicoSocial: List<SocialDailyStat>
) {
    val mappaDateStato = remember(sfida.tipoSfida, storicoAlcol, storicoFumo, storicoAzzardo, storicoSocial) {
        when (sfida.tipoSfida) {
            "ALCOL" -> storicoAlcol.associate { it.data to (it.ricaduta to it.scudoUsato) }
            "FUMO" -> storicoFumo.associate { it.data to (it.ricaduta to it.scudoUsato) }
            "AZZARDO" -> storicoAzzardo.associate { it.data to (it.ricaduta to it.scudoUsato) }
            "SOCIAL" -> storicoSocial.associate { it.data to (it.ricaduta to it.scudoUsato) }
            else -> emptyMap()
        }
    }

    CalendarView(mappaDateStato = mappaDateStato)
    Spacer(modifier = Modifier.height(12.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "${iconaSfida(sfida.tipoSfida)} ${nomeSfida(sfida.tipoSfida)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (sfida.tipoSfida) {
                "ALCOL" -> {
                    StatRow("Giorni", sfida.giorni.toString())
                    StatRow("Soldi risparmiati ora", "€ %.2f".format(sfida.soldiRisparmiati))
                    StatRow("Bicchieri evitati ora", sfida.bicchieriEvitati.toString())
                    Spacer(Modifier.height(8.dp))
                    StatRow("Soldi storici (Lordi)", "€ %.2f".format(sfida.soldiRisparmiatiTotali))
                    StatRow("Bicchieri storici (Lordi)", sfida.bicchieriEvitatiTotali.toString())
                    StatRow("Soldi persi in ricadute", "€ %.2f".format(sfida.soldiPersiRicaduteTotali), color = ColorRicaduta)
                    StatRow("Bicchieri in ricadute", sfida.bicchieriPersiRicaduteTotali.toString(), color = ColorRicaduta)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    StatRow("Saldo Netto Soldi", "€ %.2f".format(sfida.soldiRisparmiatiTotali - sfida.soldiPersiRicaduteTotali), fontWeight = FontWeight.Bold)
                    StatRow("Ricadute", sfida.ricaduteTotali.toString())
                    StatRow("Scudi usati", sfida.ricaduteProtette.toString())
                }

                "FUMO" -> {
                    StatRow("Giorni", sfida.giorni.toString())
                    StatRow("Soldi risparmiati ora", "€ %.2f".format(sfida.soldiRisparmiati))
                    StatRow("Sigarette evitate ora", sfida.sigaretteEvitate.toString())
                    Spacer(Modifier.height(8.dp))
                    StatRow("Soldi storici (Lordi)", "€ %.2f".format(sfida.soldiRisparmiatiTotali))
                    StatRow("Sigarette storiche (Lorde)", sfida.sigaretteEvitateTotali.toString())
                    StatRow("Soldi persi in ricadute", "€ %.2f".format(sfida.soldiPersiRicaduteTotali), color = ColorRicaduta)
                    StatRow("Sigarette in ricadute", sfida.sigarettePerseRicaduteTotali.toString(), color = ColorRicaduta)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    StatRow("Saldo Netto Soldi", "€ %.2f".format(sfida.soldiRisparmiatiTotali - sfida.soldiPersiRicaduteTotali), fontWeight = FontWeight.Bold)
                    StatRow("Ricadute", sfida.ricaduteTotali.toString())
                    StatRow("Scudi usati", sfida.ricaduteProtette.toString())
                }

                "SOCIAL" -> {
                    StatRow("Giorni", sfida.giorni.toString())
                    StatRow("Ore risparmiate ora", "%.1f h".format(sfida.oreRisparmiate))
                    Spacer(Modifier.height(8.dp))
                    StatRow("Ore storiche (Lorde)", "%.1f h".format(sfida.oreRisparmiateTotali))
                    StatRow("Ore perse in ricadute", "%.1f h".format(sfida.orePerseRicaduteTotali), color = ColorRicaduta)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    StatRow("Saldo Netto Ore", "%.1f h".format(sfida.oreRisparmiateTotali - sfida.orePerseRicaduteTotali), fontWeight = FontWeight.Bold)
                    StatRow("Ricadute", sfida.ricaduteTotali.toString())
                    StatRow("Scudi usati", sfida.ricaduteProtette.toString())
                    StatRow("App bloccate", sfida.appBloccate.size.toString())
                    StatRow("Blocco attivo", if (sfida.bloccoAttivo) "Sì" else "No")
                    StatRow("Tentativi bloccati", sfida.tentativiBloccati.toString())
                }

                "AZZARDO" -> {
                    StatRow("Giorni", sfida.giorni.toString())
                    StatRow("Soldi risparmiati ora", "€ %.2f".format(sfida.soldiRisparmiati))
                    Spacer(Modifier.height(8.dp))
                    StatRow("Soldi storici (Lordi)", "€ %.2f".format(sfida.soldiRisparmiatiTotali))
                    StatRow("Soldi persi in ricadute", "€ %.2f".format(sfida.soldiPersiRicaduteTotali), color = ColorRicaduta)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    StatRow("Saldo Netto Soldi", "€ %.2f".format(sfida.soldiRisparmiatiTotali - sfida.soldiPersiRicaduteTotali), fontWeight = FontWeight.Bold)
                    StatRow("Ricadute", sfida.ricaduteTotali.toString())
                    StatRow("Scudi usati", sfida.ricaduteProtette.toString())
                    StatRow("App bloccate", sfida.appBloccate.size.toString())
                    StatRow("Blocco attivo", if (sfida.bloccoAttivo) "Sì" else "No")
                    StatRow("Tentativi bloccati", sfida.tentativiBloccati.toString())
                }
            }
        }
    }

    when (sfida.tipoSfida) {
        "ALCOL" -> {
            if (storicoAlcol.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Andamento Alcol",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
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
                    minLabel = "0",
                    maxLabel = "ricadute"
                )
            }
        }

        "FUMO" -> {
            if (storicoFumo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Andamento Fumo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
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
                    minLabel = "0",
                    maxLabel = "ricadute"
                )
            }
        }

        "AZZARDO" -> {
            if (storicoAzzardo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Andamento Azzardo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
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
                    minLabel = "0",
                    maxLabel = "ricadute"
                )
            }
        }

        "SOCIAL" -> {
            if (storicoSocial.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Andamento Social",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                LineChart(
                    title = "Saldo ore nel tempo",
                    values = storicoSocial.map {
                        it.data.takeLast(5) to it.saldoOreNetto.toFloat()
                    },
                    minLabel = "0",
                    maxLabel = "h"
                )

                Spacer(modifier = Modifier.height(14.dp))

                LineChart(
                    title = "Ricadute nel tempo",
                    values = storicoSocial.map {
                        it.data.takeLast(5) to if (it.ricaduta) 1f else 0f
                    },
                    minLabel = "0",
                    maxLabel = "ricadute"
                )
            }
        }
    }
}

@Composable
private fun CalendarView(mappaDateStato: Map<String, Pair<Boolean, Boolean>>) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfWeek = currentMonth.atDay(1).dayOfWeek.value
    val blanks = firstDayOfWeek - 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                    Text("<", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = currentMonth.month
                        .getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
                        .replaceFirstChar { it.uppercase() } + " ${currentMonth.year}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                    Text(">", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val giorniSettimana = listOf("L", "M", "M", "G", "V", "S", "D")

            Row(modifier = Modifier.fillMaxWidth()) {
                giorniSettimana.forEach { giorno ->
                    Text(
                        text = giorno,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val totalSlots = blanks + daysInMonth
            val rows = (totalSlots + 6) / 7

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (col in 0..6) {
                        val slotIndex = row * 7 + col
                        val dayNumber = slotIndex - blanks + 1

                        if (slotIndex in blanks until totalSlots) {
                            val dataTargetObj = LocalDate.of(
                                currentMonth.year,
                                currentMonth.monthValue,
                                dayNumber
                            )

                            val dataTargetStr = dataTargetObj.toString()
                            val haDati = mappaDateStato.containsKey(dataTargetStr)
                            val info = mappaDateStato[dataTargetStr]
                            val haRicaduta = info?.first ?: false
                            val scudoUsato = info?.second ?: false

                            val backgroundColor = when {
                                !haDati -> Color.Transparent
                                scudoUsato -> ColorProtetto.copy(alpha = 0.85f)
                                haRicaduta -> ColorRicaduta.copy(alpha = 0.85f)
                                else -> ColorSano.copy(alpha = 0.85f)
                            }

                            val textColor = if (haDati) Color.White else MaterialTheme.colorScheme.onSurface

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(4.dp)
                                    .background(backgroundColor, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    color = textColor,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (haDati) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(ColorSano, CircleShape)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "Giorno Sano",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(20.dp))

                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(ColorRicaduta, CircleShape)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "Ricaduta",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(20.dp))

                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(ColorProtetto, CircleShape)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "Protetto",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            color = color,
            fontWeight = fontWeight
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

    val lineColor = Color(0xFF3B82F6)
    val cardColor = MaterialTheme.colorScheme.surface
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor =
        if (isSystemInDarkTheme()) Color(0xFF334155).copy(alpha = 0.3f)
        else Color(0xFFE2E8F0).copy(alpha = 0.7f)

    val gradientColors = listOf(
        lineColor.copy(alpha = 0.25f),
        lineColor.copy(alpha = 0.0f)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = textPrimary
            )

            Spacer(modifier = Modifier.height(18.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                if (values.isEmpty()) return@Canvas

                val maxValue = values.maxOfOrNull { it.second } ?: 1f
                val minValue = values.minOfOrNull { it.second } ?: 0f
                val delta = if (maxValue == minValue) 1f else maxValue - minValue

                val stepX =
                    if (values.size == 1) size.width else size.width / (values.size - 1)

                val lineeGriglia = 3
                for (i in 0 until lineeGriglia) {
                    val yGriglia = size.height * i / (lineeGriglia - 1)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, yGriglia),
                        end = Offset(size.width, yGriglia),
                        strokeWidth = 2f
                    )
                }

                val points = values.mapIndexed { index, item ->
                    val x = if (values.size == 1) size.width / 2 else index * stepX
                    val normalized = (item.second - minValue) / delta
                    val y = size.height - (normalized * (size.height - 24f) + 12f)
                    Offset(x, y)
                }

                if (points.size > 1) {
                    val pathGradiente = Path().apply {
                        moveTo(points.first().x, size.height)
                        for (i in 0 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                        lineTo(points.last().x, size.height)
                        close()
                    }

                    drawPath(
                        path = pathGradiente,
                        brush = Brush.verticalGradient(gradientColors)
                    )
                }

                if (points.size > 1) {
                    val pathLinea = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }

                    drawPath(
                        path = pathLinea,
                        color = lineColor,
                        style = Stroke(
                            width = 4f,
                            cap = StrokeCap.Round
                        )
                    )
                } else if (points.size == 1) {
                    drawCircle(
                        color = lineColor,
                        radius = 7f,
                        center = points.first()
                    )
                }

                points.forEach { point ->
                    drawCircle(
                        color = cardColor,
                        radius = 8f,
                        center = point
                    )

                    drawCircle(
                        color = Color(0xFF10B981),
                        radius = 4.5f,
                        center = point
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$minLabel (Min)",
                    color = textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "${values.maxOfOrNull { it.second }?.let { "%.1f".format(it) } ?: ""} $maxLabel",
                    color = textPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                visibleLabels.forEach { item ->
                    Text(
                        text = item.first,
                        color = textSecondary,
                        style = MaterialTheme.typography.labelSmall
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
