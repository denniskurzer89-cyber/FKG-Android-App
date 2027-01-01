package com.example.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kfem.BonyPulseSeismicClient
import com.example.kfem.KfemFieldSnapshot
import com.example.kfem.KfemLocalFallback
import com.example.kfem.SeismicGateStatus
import com.example.ui.theme.BulkPlenumDark
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.MetricSingularityRed
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen
import kotlin.math.abs

private const val MAX_LAT_DEG = 85.0

private fun projectToCanvas(lonDeg: Double, latDeg: Double, width: Float, height: Float): Offset {
    val clampedLon = lonDeg.coerceIn(-180.0, 180.0)
    val clampedLat = latDeg.coerceIn(-MAX_LAT_DEG, MAX_LAT_DEG)
    val x = ((clampedLon + 180.0) / 360.0 * width).toFloat()
    val y = ((MAX_LAT_DEG - clampedLat) / (2.0 * MAX_LAT_DEG) * height).toFloat()
    return Offset(x, y)
}

private fun strainColor(absRawRad: Double, limitRad: Double): Color {
    val safeLimit = if (limitRad > 0.0) limitRad else BonyPulseSeismicClient.M_SDR_LIMIT_RAD
    val ratio = (absRawRad / safeLimit).coerceIn(0.0, 1.8)
    return when {
        ratio <= 0.0005 -> Color(0xFF101930)
        ratio <= 0.25 -> lerpColor(Color(0xFF1D1B4B), Color(0xFF1F6A8A), (ratio / 0.25).toFloat())
        ratio <= 0.65 -> lerpColor(Color(0xFF1F6A8A), Color(0xFF00C98D), ((ratio - 0.25) / 0.40).toFloat())
        ratio <= 1.0 -> lerpColor(Color(0xFF00C98D), Color(0xFFF0C040), ((ratio - 0.65) / 0.35).toFloat())
        else -> lerpColor(Color(0xFFF0C040), Color(0xFFFF4D4D), ((ratio - 1.0) / 0.80).coerceIn(0.0, 1.0).toFloat())
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * t,
        green = start.green + (end.green - start.green) * t,
        blue = start.blue + (end.blue - start.blue) * t,
        alpha = start.alpha + (end.alpha - start.alpha) * t
    )
}

@Composable
fun KfemWorldMap(
    snapshot: KfemFieldSnapshot,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val refNode = remember { BonyPulseSeismicClient.referenceNode }
    val greatCircleArcs = remember {
        BonyPulseSeismicClient.continentalNodes
            .filter { it.id != refNode.id }
            .map { node ->
                node.id to KfemLocalFallback.greatCircleSegments(
                    lat1 = refNode.lat,
                    lon1 = refNode.lon,
                    lat2 = node.lat,
                    lon2 = node.lon,
                    steps = 40
                )
            }
    }

    val gateDescription = when (snapshot.overallGate) {
        SeismicGateStatus.LOCKED -> "LOCKED"
        SeismicGateStatus.BIFURCATION_WARN -> "BIFURCATION_WARN"
        SeismicGateStatus.OFFLINE_FALLBACK -> "OFFLINE_FALLBACK"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CosmicBlack)
                .border(1.dp, MetricBorder, RoundedCornerShape(12.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.9f)
                    .semantics {
                        contentDescription =
                            "S-Quadrat K-FEM Weltkarte, Status $gateDescription, ungeklemmtes Rohfeld mit fünf Kontinentalknoten"
                    }
                    .testTag("kfem_world_map_canvas")
            ) {
                val w = size.width
                val h = size.height

                // Hintergrund
                drawRect(color = Color(0xFF070C18))

                // Weiches ungeklemmtes Rohfeld u (rawStrainRad) als radiale Kontinuums-Projektion
                val cellRadius = (w / 10.5f).coerceAtLeast(18f)
                snapshot.mesh.forEach { mNode ->
                    val center = projectToCanvas(mNode.lon, mNode.lat, w, h)
                    val absStrain = abs(mNode.rawStrainRad)
                    val color = strainColor(absStrain, snapshot.mSdrLimitRad)
                    val alpha = if (absStrain > snapshot.mSdrLimitRad) 0.52f else if (absStrain > 0.0) 0.42f else 0.14f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
                            center = center,
                            radius = cellRadius
                        ),
                        radius = cellRadius,
                        center = center
                    )
                }

                // Gradnetz (Breiten- und Längengrade)
                val gridColor = Color(0xFF2B3E63).copy(alpha = 0.55f)
                for (lon in -120..120 step 60) {
                    val x = projectToCanvas(lon.toDouble(), 0.0, w, h).x
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1f
                    )
                }
                for (lat in -60..60 step 30) {
                    val y = projectToCanvas(0.0, lat.toDouble(), w, h).y
                    drawLine(
                        color = if (lat == 0) QuantumCyan.copy(alpha = 0.35f) else gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = if (lat == 0) 1.5f else 1f
                    )
                }

                // Gestrichelte Großkreis-Bögen ab G.EDA (am Antimeridian getrennt)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                greatCircleArcs.forEach { (_, segments) ->
                    segments.forEach { seg ->
                        if (seg.size >= 2) {
                            val path = Path()
                            seg.forEachIndexed { idx, (lon, lat) ->
                                val pt = projectToCanvas(lon, lat, w, h)
                                if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                            }
                            drawPath(
                                path = path,
                                color = Color.White.copy(alpha = 0.65f),
                                style = Stroke(width = 1.6f, pathEffect = dashEffect)
                            )
                        }
                    }
                }

                // Peak-Marker (nur wenn aktive Knoten vorliegen)
                if (snapshot.activeNodesCount > 0) {
                    val pk = projectToCanvas(snapshot.peakLon, snapshot.peakLat, w, h)
                    val peakColor = if (abs(snapshot.peakStrainRad) > snapshot.mSdrLimitRad) {
                        MetricSingularityRed
                    } else {
                        FleroviumAmber
                    }
                    val cross = 7.dp.toPx()
                    drawLine(
                        color = peakColor,
                        start = Offset(pk.x - cross, pk.y - cross),
                        end = Offset(pk.x + cross, pk.y + cross),
                        strokeWidth = 2.4f
                    )
                    drawLine(
                        color = peakColor,
                        start = Offset(pk.x + cross, pk.y - cross),
                        end = Offset(pk.x - cross, pk.y + cross),
                        strokeWidth = 2.4f
                    )
                }

                // Kontinentalknoten-Marker & kompakte Labels
                val labelStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                val nodesToDraw = if (snapshot.nodes.isNotEmpty()) {
                    snapshot.nodes.map { nd ->
                        Triple(nd.id, nd.nslc.substringBeforeLast('.').substringBeforeLast('.'), nd.lat to nd.lon) to nd.gate
                    }
                } else {
                    BonyPulseSeismicClient.continentalNodes.map { pf ->
                        Triple(pf.id, "${pf.network}.${pf.station}", pf.lat to pf.lon) to SeismicGateStatus.OFFLINE_FALLBACK
                    }
                }

                nodesToDraw.forEach { (meta, gate) ->
                    val (id, shortLabel, coords) = meta
                    val pt = projectToCanvas(coords.second, coords.first, w, h)
                    val isAnchor = id == BonyPulseSeismicClient.REFERENCE_NODE_ID
                    val markerColor = when {
                        isAnchor -> FleroviumAmber
                        gate == SeismicGateStatus.LOCKED -> ResonanceGreen
                        gate == SeismicGateStatus.BIFURCATION_WARN -> MetricSingularityRed
                        else -> QuantumCyan
                    }
                    val outerRadius = if (isAnchor) 7.5.dp.toPx() else 5.5.dp.toPx()
                    drawCircle(
                        color = markerColor.copy(alpha = 0.25f),
                        radius = outerRadius + 4.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = CosmicBlack,
                        radius = outerRadius,
                        center = pt
                    )
                    drawCircle(
                        color = markerColor,
                        radius = outerRadius - 1.8.dp.toPx(),
                        center = pt
                    )

                    val measured = textMeasurer.measure(shortLabel, labelStyle)
                    val offsetX = if (pt.x > w * 0.72f) {
                        pt.x - measured.size.width - 8.dp.toPx()
                    } else {
                        pt.x + 8.dp.toPx()
                    }
                    val offsetY = when (id) {
                        "orfeus_eida_ws" -> (pt.y - measured.size.height - 6.dp.toPx()).coerceAtLeast(4f)
                        "epos_france_g_eda" -> (pt.y + 8.dp.toPx()).coerceAtMost(h - measured.size.height - 4f)
                        else -> (pt.y - measured.size.height / 2f).coerceIn(4f, h - measured.size.height - 4f)
                    }
                    drawRect(
                        color = CosmicBlack.copy(alpha = 0.78f),
                        topLeft = Offset(offsetX - 3f, offsetY - 1f),
                        size = androidx.compose.ui.geometry.Size(
                            measured.size.width + 6f,
                            measured.size.height + 2f
                        )
                    )
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(offsetX, offsetY)
                    )
                }
            }
        }

        // Farbskala gegen m S d R = 1,127300 rad
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF1D1B4B),
                                Color(0xFF1F6A8A),
                                Color(0xFF00C98D),
                                Color(0xFFF0C040),
                                Color(0xFFFF4D4D)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "0,0000 rad",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text = "Gate m S d R: ${String.format("%.6f", snapshot.mSdrLimitRad)} rad",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = FleroviumAmber,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "4D-Bulk (> Limit)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = MetricSingularityRed
                    )
                )
            }
        }

        // Legende & UNCLAMPED_RAW_FIELD Hinweis
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendDot(color = FleroviumAmber, label = "Anker G.EDA")
                LegendDot(color = ResonanceGreen, label = "LOCKED")
                LegendDot(color = MetricSingularityRed, label = "Warnung")
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = BulkPlenumDark,
                border = BorderStroke(1.dp, MetricBorder)
            ) {
                Text(
                    text = snapshot.liveDisplayRule,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.5.sp,
                        color = QuantumCyan
                    )
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
