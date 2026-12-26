package com.example.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.FktPhysicsEngine
import com.example.ui.theme.BulkPhaseViolet
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen
import kotlin.math.sin

@Composable
fun FktHeroHeader(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_header_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(QuantumCyan.copy(alpha = 0.6f), MetricBorder, FleroviumAmber.copy(alpha = 0.4f))
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.fkt_bulk_banner),
                contentDescription = "Visualisierung des 4D Bulk-Plenums und der 3D-Bran",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Gradient Overlay for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                CosmicBlack.copy(alpha = 0.65f),
                                CosmicBlack.copy(alpha = 0.95f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = QuantumCyan.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = "FKG V20",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = QuantumCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ResonanceGreen.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ResonanceGreen.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = "REALLABOR MASTER-AUDIT",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ResonanceGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Fraktale Kausale Geometrie",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = "E R Y Q Axiomatik & Kurzer-Prinzip (K∞)",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

/**
 * Live Canvas für die mechanische 7.50 Hz Phasenverriegelungs-Wellenform
 */
@Composable
fun PhaseLockWaveCanvas(
    animationTick: Double,
    modifier: Modifier = Modifier,
    frequency: Double = 7.50,
    isPhaseLocked: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("phase_lock_wave_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            // Zeichne Null-Linie und Gitter
            drawLine(
                color = MetricBorder.copy(alpha = 0.5f),
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = MetricBorder.copy(alpha = 0.25f),
                start = Offset(0f, centerY - height * 0.35f),
                end = Offset(width, centerY - height * 0.35f),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = MetricBorder.copy(alpha = 0.25f),
                start = Offset(0f, centerY + height * 0.35f),
                end = Offset(width, centerY + height * 0.35f),
                strokeWidth = 1.dp.toPx()
            )

            // Zeichne Wellenform
            val path = Path()
            val pointsCount = 180
            val waveColor = if (isPhaseLocked) QuantumCyan else FleroviumAmber

            for (i in 0..pointsCount) {
                val x = (i.toFloat() / pointsCount) * width
                // Wellenausbreitung berechnen
                val t = animationTick + (i.toDouble() / pointsCount) * 0.25
                val waveAmplitude = FktPhysicsEngine.getPhaseLockWave(t) * (height * 0.36f)
                val y = centerY - waveAmplitude.toFloat()

                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            drawPath(
                path = path,
                color = waveColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Leuchtender Resonanz-Transduktor Punkt am rechten Rand
            val rightT = animationTick + 0.25
            val rightY = centerY - (FktPhysicsEngine.getPhaseLockWave(rightT) * (height * 0.36f)).toFloat()
            drawCircle(
                color = ResonanceGreen,
                radius = 5.dp.toPx(),
                center = Offset(width - 4.dp.toPx(), rightY)
            )
            drawCircle(
                color = ResonanceGreen.copy(alpha = 0.35f),
                radius = 11.dp.toPx(),
                center = Offset(width - 4.dp.toPx(), rightY)
            )
        }

        // Overlay Text Info
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .background(CosmicBlack.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(ResonanceGreen, CircleShape)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${String.format("%.2f", frequency)} Hz Phasenverriegelung",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = QuantumCyan,
                    fontSize = 10.sp
                )
            )
        }
    }
}

/**
 * Breit-Wigner Flerovium-Resonanzkurve um 3,773 MeV
 */
@Composable
fun FleroviumResonanceCanvas(
    currentMev: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(16.dp))
            .padding(10.dp)
            .testTag("flerovium_resonance_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val path = Path()

            val minEnergy = 3.650
            val maxEnergy = 3.900
            val energyRange = maxEnergy - minEnergy

            val pointsCount = 120
            for (i in 0..pointsCount) {
                val normX = i.toFloat() / pointsCount
                val e = minEnergy + normX * energyRange
                val intensity = FktPhysicsEngine.calculateResonanceIntensity(e)
                val x = normX * width
                val y = height - (intensity.toFloat() * (height - 12.dp.toPx()))

                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            drawPath(
                path = path,
                color = FleroviumAmber,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Zeichne aktuellen Energie-Marker
            val currentNormX = ((currentMev - minEnergy) / energyRange).toFloat().coerceIn(0f, 1f)
            val currentIntensity = FktPhysicsEngine.calculateResonanceIntensity(currentMev).toFloat()
            val markerX = currentNormX * width
            val markerY = height - (currentIntensity * (height - 12.dp.toPx()))

            drawLine(
                color = QuantumCyan.copy(alpha = 0.5f),
                start = Offset(markerX, height),
                end = Offset(markerX, markerY),
                strokeWidth = 1.dp.toPx()
            )

            drawCircle(
                color = QuantumCyan,
                radius = 4.dp.toPx(),
                center = Offset(markerX, markerY)
            )
        }

        Text(
            text = "Resonanzpeak: 3,773 MeV (114 Fl)",
            modifier = Modifier.align(Alignment.TopStart),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = FleroviumAmber,
                fontSize = 10.sp
            )
        )
    }
}

/**
 * Thorium-229 Kernisomer-Resonanzkurve um 8,289000 eV (Order-633 Sollwert)
 */
@Composable
fun ThoriumResonanceCanvas(
    currentEv: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(16.dp))
            .padding(10.dp)
            .testTag("thorium_resonance_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val path = Path()

            val minEnergy = 8.100
            val maxEnergy = 8.600
            val energyRange = maxEnergy - minEnergy

            val pointsCount = 120
            for (i in 0..pointsCount) {
                val normX = i.toFloat() / pointsCount
                val e = minEnergy + normX * energyRange
                val intensity = FktPhysicsEngine.calculateThoriumResonanceIntensity(e)
                val x = normX * width
                val y = height - (intensity.toFloat() * (height - 12.dp.toPx()))

                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            drawPath(
                path = path,
                color = ResonanceGreen,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            val currentNormX = ((currentEv - minEnergy) / energyRange).toFloat().coerceIn(0f, 1f)
            val currentIntensity = FktPhysicsEngine.calculateThoriumResonanceIntensity(currentEv).toFloat()
            val markerX = currentNormX * width
            val markerY = height - (currentIntensity * (height - 12.dp.toPx()))

            drawLine(
                color = QuantumCyan.copy(alpha = 0.5f),
                start = Offset(markerX, height),
                end = Offset(markerX, markerY),
                strokeWidth = 1.dp.toPx()
            )

            drawCircle(
                color = QuantumCyan,
                radius = 4.dp.toPx(),
                center = Offset(markerX, markerY)
            )
        }

        Text(
            text = "Kernuhr-Soll: 8,289000 eV (²²⁹Th • 196 K → 8,355733 eV)",
            modifier = Modifier.align(Alignment.TopStart),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = ResonanceGreen,
                fontSize = 10.sp
            )
        )
    }
}

/**
 * Hurst-Biegewellen-Canvas (fraktaler Exponent H = 0.72)
 */
@Composable
fun HurstBendingWaveCanvas(
    hurstExponent: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(115.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicBlack)
            .border(1.dp, MetricBorder, RoundedCornerShape(16.dp))
            .padding(10.dp)
            .testTag("hurst_wave_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            drawLine(
                color = MetricBorder.copy(alpha = 0.4f),
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 1.dp.toPx()
            )

            val path = Path()
            val pointsCount = 150
            for (i in 0..pointsCount) {
                val normX = i.toDouble() / pointsCount
                val wave = FktPhysicsEngine.getHurstWaveProfile(normX)
                val x = (normX * width).toFloat()
                val y = centerY - (wave * (height * 0.38f)).toFloat()

                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            drawPath(
                path = path,
                color = QuantumCyan,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hurst H = ${String.format("%.2f", hurstExponent)} (Deterministische Biegewelle)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = QuantumCyan,
                    fontSize = 10.sp
                )
            )
        }
    }
}

