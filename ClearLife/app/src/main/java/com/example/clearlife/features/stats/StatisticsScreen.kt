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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clearlife.data.model.AlcolDailyStat
import com.example.clearlife.data.model.AzzardoDailyStat
import com.example.clearlife.data.model.ChallengeStats
import com.example.clearlife.data.model.FumoDailyStat
import com.example.clearlife.data.model.SocialDailyStat
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.max

private val ColorSano = Color(0xFF22C55E)
private val ColorRicaduta = Color(0xFFEF4444)
private val ColorProtetto = Color(0xFFF59E0B)

@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel) {
    LaunchedEffect(Unit) {
        viewModel.ascoltaStatisticheSfide()
        viewModel.ascoltaStoricoAlcol()
        viewModel.ascoltaStoricoFumo()
        viewModel.ascoltaStoricoAzzardo()
        viewModel.ascoltaStoricoSocial()
    }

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
                Text("Andamento Alcol", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                LineChart(title = "Saldo soldi nel tempo", unit = "€",
                    values = storicoAlcol.map { it.data.takeLast(5) to it.saldoSoldiNetto.toFloat() })
                Spacer(modifier = Modifier.height(14.dp))
                LineChart(title = "Saldo bicchieri nel tempo", unit = "bicch.",
                    values = storicoAlcol.map { it.data.takeLast(5) to it.saldoBicchieriNetto.toFloat() })
                Spacer(modifier = Modifier.height(14.dp))
                LineChart(title = "Ricadute nel tempo",
                    values = storicoAlcol.map { it.data.takeLast(5) to if (it.ricaduta) 1f else 0f })
            }
        }
        "FUMO" -> {
            if (storicoFumo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Andamento Fumo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                LineChart(title = "Saldo soldi nel tempo", unit = "€",
                    values = storicoFumo.map { it.data.takeLast(5) to it.saldoSoldiNetto.toFloat() })
                Spacer(modifier = Modifier.height(14.dp))
                LineChart(title = "Saldo sigarette nel tempo", unit = "sig.",
                    values = storicoFumo.map { it.data.takeLast(5) to it.saldoSigaretteNetto.toFloat() })
                Spacer(modifier = Modifier.height(14.dp))
                LineChart(title = "Ricadute nel tempo",
                    values = storicoFumo.map { it.data.takeLast(5) to if (it.ricaduta) 1f else 0f })
            }
        }
        "AZZARDO" -> {
            if (storicoAzzardo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Andamento Azzardo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                LineChart(title = "Saldo soldi nel tempo", unit = "€",
                    values = storicoAzzardo.map { it.data.takeLast(5) to it.saldoSoldiNetto.toFloat() })
                Spacer(modifier = Modifier.height(14.dp))
                LineChart(title = "Ricadute nel tempo",
                    values = storicoAzzardo.map { it.data.takeLast(5) to if (it.ricaduta) 1f else 0f })
            }
        }
        "SOCIAL" -> {
            if (storicoSocial.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Andamento Social", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                LineChart(title = "Saldo ore nel tempo", unit = "h",
                    values = storicoSocial.map { it.data.takeLast(5) to it.saldoOreNetto.toFloat() })
                Spacer(modifier = Modifier.height(14.dp))
                LineChart(title = "Ricadute nel tempo",
                    values = storicoSocial.map { it.data.takeLast(5) to if (it.ricaduta) 1f else 0f })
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

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "M", "G", "V", "S", "D").forEach { giorno ->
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

            // FIX: uso "repeat" con indice esplicito per evitare la variabile "row" non usata
            repeat(rows) { rowIndex ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (col in 0..6) {
                        val slotIndex = rowIndex * 7 + col
                        val dayNumber = slotIndex - blanks + 1

                        if (slotIndex in blanks until totalSlots) {
                            val dataTargetStr = LocalDate.of(currentMonth.year, currentMonth.monthValue, dayNumber).toString()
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
                                    color = if (haDati) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (haDati) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f))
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
                listOf(ColorSano to "Giorno Sano", ColorRicaduta to "Ricaduta", ColorProtetto to "Protetto")
                    .forEachIndexed { i, (color, label) ->
                        if (i > 0) Spacer(modifier = Modifier.width(20.dp))
                        Box(modifier = Modifier.size(12.dp).background(color, CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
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
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, color = color, fontWeight = fontWeight)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LINE CHART — layout identico alle screenshot:
//   colonna sinistra  = label Y (Max / Mid / Min) larghe 40 dp
//   colonna destra    = Canvas + label X allineate esattamente sotto i punti
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun LineChart(
    title: String,
    values: List<Pair<String, Float>>,
    unit: String? = null
) {
    if (values.isEmpty()) return

    val isRelapseChart = title.lowercase().contains("ricadute")

    val rawMax = values.maxOfOrNull { it.second } ?: 1f
    val rawMin = values.minOfOrNull { it.second } ?: 0f

    val maxValue = if (isRelapseChart) 1f else rawMax
    val minValue = if (isRelapseChart) 0f else rawMin
    val midValue = (maxValue + minValue) / 2f

    val delta = if (maxValue == minValue) 1f else maxValue - minValue

    // Padding verticale: i punti non toccano mai i bordi del Canvas
    val vPad = 12f

    val lineColor = Color(0xFF3B82F6)
    val dotFillColor = Color(0xFF10B981)
    val cardColor = MaterialTheme.colorScheme.surface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor =
        if (isSystemInDarkTheme()) Color(0xFF334155).copy(alpha = 0.3f)
        else Color(0xFFE2E8F0).copy(alpha = 0.7f)

    // Indici delle label X da mostrare (evita sovrapposizioni)
    val labelStep = if (values.size <= 6) 1 else max(1, values.size / 5)
    val visibleLabelIndices = values.indices.filter { i ->
        i % labelStep == 0 || i == values.lastIndex
    }

    // Formatta un valore Y
    fun formatY(v: Float): String {
        val abs = kotlin.math.abs(v)
        val s = when {
            abs >= 1000f -> "${"%.1f".format(v / 1000f)}k"
            abs >= 10f   -> "%.0f".format(v)
            else         -> "%.1f".format(v)
        }
        val clean = if (v == v.toLong().toFloat()) v.toLong().toString() else s
        return if (unit != null) "$clean$unit" else clean
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(start = 8.dp, top = 18.dp, end = 18.dp, bottom = 18.dp)) {

            Text(
                text = title,
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Asse Y (40 dp) + area grafico
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // ── Colonna label Y ──────────────────────────────────────────
                // Tutte le label usano Alignment.TopStart + offset calcolato con
                // la stessa formula yOfPx del Canvas (convertita in dp), così
                // ogni label è centrata esattamente sulla propria riga di griglia.
                val density = androidx.compose.ui.platform.LocalDensity.current
                val chartHeightDp = 150.dp
                val vPadDp = with(density) { vPad.toDp() }
                val labelHalfHeightDp = 14.dp // metà altezza testo 10sp ≈ 12dp

                fun yOfDp(v: Float): androidx.compose.ui.unit.Dp {
                    val normalized = if (maxValue == minValue) 0.5f
                    else (v - minValue) / delta
                    return chartHeightDp - vPadDp - (chartHeightDp - vPadDp * 2) * normalized
                }

                Box(modifier = Modifier.width(40.dp).height(chartHeightDp)) {
                    Text(
                        text = formatY(maxValue),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(y = yOfDp(maxValue) - labelHalfHeightDp),
                        fontSize = 10.sp,
                        color = textSecondary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    if (!isRelapseChart) {
                        Text(
                            text = formatY(midValue),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(y = yOfDp(midValue) - labelHalfHeightDp),
                            fontSize = 10.sp,
                            color = textSecondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = formatY(minValue),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(y = yOfDp(minValue) - labelHalfHeightDp),
                        fontSize = 10.sp,
                        color = textSecondary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // ── Colonna grafico + label X ────────────────────────────────
                Column(modifier = Modifier.weight(1f)) {
                    var chartWidthPx by remember { mutableStateOf(0) }
                    // density è già dichiarato nello scope esterno del Row

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .onGloballyPositioned { coords ->
                                chartWidthPx = coords.size.width
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val canvasWidthPx = size.width
                            val chartH = size.height

                            fun xOfPx(i: Int): Float =
                                if (values.size == 1) canvasWidthPx / 2f
                                else i * canvasWidthPx / (values.size - 1)

                            fun yOfPx(v: Float): Float {
                                val normalized = if (maxValue == minValue) 0.5f
                                else (v - minValue) / delta
                                return chartH - vPad - normalized * (chartH - vPad * 2f)
                            }

                            // Griglia
                            val gridLines = if (isRelapseChart)
                                listOf(maxValue, minValue)
                            else
                                listOf(maxValue, midValue, minValue)

                            gridLines.forEach { gv ->
                                val gy = yOfPx(gv)
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, gy),
                                    end = Offset(size.width, gy),
                                    strokeWidth = 2f
                                )
                            }

                            val points = values.mapIndexed { i, (_, v) ->
                                Offset(xOfPx(i), yOfPx(v))
                            }

                            val baselineY = yOfPx(minValue)

                            // Area sfumata
                            if (points.size > 1) {
                                val pathGrad = Path().apply {
                                    moveTo(points.first().x, baselineY)
                                    points.forEach { lineTo(it.x, it.y) }
                                    lineTo(points.last().x, baselineY)
                                    close()
                                }
                                drawPath(
                                    path = pathGrad,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            lineColor.copy(alpha = 0.30f),
                                            lineColor.copy(alpha = 0.0f)
                                        )
                                    )
                                )
                            }

                            // Linea principale
                            if (points.size > 1) {
                                val pathLine = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                                }
                                drawPath(
                                    path = pathLine,
                                    color = lineColor,
                                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                                )
                            } else if (points.size == 1) {
                                drawCircle(color = lineColor, radius = 7f, center = points.first())
                            }

                            // Pallini
                            points.forEach { p ->
                                drawCircle(color = Color.White, radius = 7f, center = p)
                                drawCircle(color = dotFillColor, radius = 4.5f, center = p)
                            }
                        }

                        visibleLabelIndices.forEach { i ->
                            val xFraction = if (values.size == 1) 0.5f
                            else i.toFloat() / (values.size - 1)
                            val labelWidthDp = 50.dp
                            val chartWidthDp = with(density) { chartWidthPx.toDp() }
                            val offsetX = chartWidthDp * xFraction - labelWidthDp / 2
                            Text(
                                text = values[i].first,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = offsetX, y = 20.dp)
                                    .width(labelWidthDp),
                                textAlign = TextAlign.Center,
                                fontSize = 10.sp,
                                color = textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun EmptyStatsCard(message: String) {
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

private fun nomeSfida(tipo: String) = when (tipo) {
    "ALCOL" -> "Sfida Alcol"
    "FUMO" -> "Sfida Fumo"
    "SOCIAL" -> "Sfida Social"
    "AZZARDO" -> "Sfida Azzardo"
    else -> tipo
}

private fun iconaSfida(tipo: String) = when (tipo) {
    "ALCOL" -> "🍷"
    "FUMO" -> "🚭"
    "SOCIAL" -> "📱"
    "AZZARDO" -> "🎲"
    else -> "📊"
}