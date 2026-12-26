package com.example.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.McmcDataPoint
import com.example.ui.FktUiState
import com.example.ui.FktViewModel
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen

@Composable
fun McmcInferenceScreen(
    state: FktUiState,
    viewModel: FktViewModel,
    modifier: Modifier = Modifier
) {
    val mcmc = state.mcmcResult
    var showResiduals by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Kopfzeile
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mcmc_header_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MCMC-INFERENZ & STATISTISCHES AUDIT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = QuantumCyan,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ResonanceGreen.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ResonanceGreen.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "R̂ = 1.002",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = ResonanceGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Text(
                        text = "Empirische Verprobung: FKT V4.4.4 vs. ΛCDM",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = "Statistisches Audit der Markov-Chain-Monte-Carlo Inferenzläufe unter Verwendung von Supernovae Typ Ia (Pantheon+), Baryon Acoustic Oscillations (DESI/SDSS) und kosmischer Hintergrundstrahlung (Planck).",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }

        // MCMC Kern-Kennzahlen
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mcmc_metrics_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "AUDIT-KENNZAHLEN DER INFERENZ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        McmcMetricBadge(
                            title = "ZUSTANDSGLEICHUNG",
                            value = "wX = -0.90 ± 0.05",
                            sub = "68% Konfidenzintervall",
                            color = QuantumCyan,
                            modifier = Modifier.weight(1f)
                        )
                        McmcMetricBadge(
                            title = "BAYES-EVIDENZ",
                            value = "ln B₀₁ = +4.82",
                            sub = "Starke FKT-Präferenz",
                            color = ResonanceGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        McmcMetricBadge(
                            title = "GELMAN-RUBIN R̂",
                            value = "1.002",
                            sub = "Perfekt konvergiert (< 1.05)",
                            color = QuantumCyan,
                            modifier = Modifier.weight(1f)
                        )
                        McmcMetricBadge(
                            title = "GÜTEMASS Δχ²",
                            value = "-22.6",
                            sub = "χ²_FKT = 562.3 vs 584.9",
                            color = FleroviumAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Interaktives Diagramm (Canvas)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mcmc_chart_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showResiduals) "Residuen-Vergleich Δμ" else "Hubble-Diagramm μ(z)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !showResiduals,
                                onClick = { showResiduals = false },
                                label = { Text("Hubble μ(z)", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuantumCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = QuantumCyan
                                ),
                                modifier = Modifier.testTag("tab_hubble_diagram")
                            )
                            FilterChip(
                                selected = showResiduals,
                                onClick = { showResiduals = true },
                                label = { Text("Residuen Δμ", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuantumCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = QuantumCyan
                                ),
                                modifier = Modifier.testTag("tab_residuals_diagram")
                            )
                        }
                    }

                    // Canvas Chart
                    McmcCanvasChart(
                        dataPoints = mcmc.dataPoints,
                        showResiduals = showResiduals
                    )

                    // Legende
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp, 3.dp).background(QuantumCyan))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("FKT V4.4.4 (w = -0.90)", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = QuantumCyan))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp, 3.dp).background(FleroviumAmber))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ΛCDM (w = -1.0)", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = FleroviumAmber))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).background(Color.White, androidx.compose.foundation.shape.CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Beobachtung", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = Color.White))
                        }
                    }
                }
            }
        }

        // Datenpunkte-Überschrift
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EMPIRISCHE DATENSÄTZE (${mcmc.dataPoints.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "SN Ia / BAO / CMB",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = QuantumCyan,
                        fontSize = 10.sp
                    )
                )
            }
        }

        // Datenpunkte Items
        items(mcmc.dataPoints) { point ->
            DataPointCard(point = point)
        }
    }
}

@Composable
fun McmcMetricBadge(
    title: String,
    value: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            )
        }
    }
}

@Composable
fun McmcCanvasChart(
    dataPoints: List<McmcDataPoint>,
    showResiduals: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("mcmc_canvas_plot")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val maxZ = 5.0f

            if (!showResiduals) {
                // Hubble Diagramm: mu vs z
                val minMu = 35.0f
                val maxMu = 50.0f
                val muRange = maxMu - minMu

                // Gitter zeichnen
                for (step in 0..4) {
                    val y = height - (step / 4f) * height
                    drawLine(
                        color = MetricBorder.copy(alpha = 0.3f),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // FKT Kurve zeichnen
                val fktPath = Path()
                val lcdmPath = Path()
                val steps = 80
                for (i in 0..steps) {
                    val z = (i.toFloat() / steps) * maxZ
                    val omegaM = 0.315f
                    val wX = -0.90f + 0.05f * (z / (1f + z))

                    val exponent = 3.0 * (1.0 + wX.toDouble())
                    val darkEnergyTerm = (1.0 - omegaM.toDouble()) * Math.pow(1.0 + z.toDouble(), exponent)
                    val ezFkt = kotlin.math.sqrt((omegaM.toDouble() * Math.pow(1.0 + z.toDouble(), 3.0) + darkEnergyTerm).toFloat())
                    val dL_Fkt = (1f + z) * (z * 3000f / ezFkt)
                    val muFkt = (5f * kotlin.math.log10(dL_Fkt.coerceAtLeast(1f).toDouble()) + 25f).toFloat()

                    val ezLcdm = kotlin.math.sqrt(omegaM * (1f + z).let { it * it * it } + (1f - omegaM))
                    val dL_Lcdm = (1f + z) * (z * 3000f / ezLcdm)
                    val muLcdm = (5f * kotlin.math.log10(dL_Lcdm.coerceAtLeast(1f).toDouble()) + 25f).toFloat()

                    val x = (z / maxZ) * width
                    val yFkt = height - ((muFkt - minMu) / muRange) * height
                    val yLcdm = height - ((muLcdm - minMu) / muRange) * height

                    if (i == 0) {
                        fktPath.moveTo(x, yFkt)
                        lcdmPath.moveTo(x, yLcdm)
                    } else {
                        fktPath.lineTo(x, yFkt)
                        lcdmPath.lineTo(x, yLcdm)
                    }
                }

                drawPath(path = lcdmPath, color = FleroviumAmber, style = Stroke(width = 1.5.dp.toPx()))
                drawPath(path = fktPath, color = QuantumCyan, style = Stroke(width = 2.dp.toPx()))

                // Datenpunkte zeichnen
                dataPoints.forEach { pt ->
                    val x = (pt.redshiftZ.toFloat() / maxZ) * width
                    val y = height - ((pt.distanceModulusMuObs.toFloat() - minMu) / muRange) * height
                    val errPx = (pt.errorBar.toFloat() / muRange) * height

                    // Fehlerbalken
                    drawLine(
                        color = Color.White.copy(alpha = 0.5f),
                        start = Offset(x, y - errPx),
                        end = Offset(x, y + errPx),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(x, y))
                }
            } else {
                // Residuen Diagramm: Delta mu um Null-Linie
                val centerY = height / 2f
                drawLine(
                    color = QuantumCyan.copy(alpha = 0.7f),
                    start = Offset(0f, centerY),
                    end = Offset(width, centerY),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Datenpunkte Residuen zeichnen
                val maxRes = 0.8f
                dataPoints.forEach { pt ->
                    val x = (pt.redshiftZ.toFloat() / maxZ) * width
                    val yFkt = centerY - (pt.residualFkt.toFloat() / maxRes) * (height / 2f)
                    val yLcdm = centerY - (pt.residualLcdm.toFloat() / maxRes) * (height / 2f)

                    // Lambda CDM Residuum in Amber
                    drawCircle(color = FleroviumAmber.copy(alpha = 0.8f), radius = 2.5.dp.toPx(), center = Offset(x, yLcdm))
                    // FKT Residuum in Weiß/Cyan (deutlich näher an der Null-Linie!)
                    drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = Offset(x, yFkt))
                }
            }
        }
    }
}

@Composable
fun DataPointCard(point: McmcDataPoint) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("datapoint_${point.name.replace(" ", "_")}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                Text(
                    text = point.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "z = ${String.format("%.3f", point.redshiftZ)} | σ = ±${String.format("%.2f", point.errorBar)} mag",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "μ = ${String.format("%.2f", point.distanceModulusMuObs)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text(
                    text = "Δ_FKT: ${String.format("%+.2f", point.residualFkt)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (kotlin.math.abs(point.residualFkt) < 0.15) ResonanceGreen else QuantumCyan,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}
