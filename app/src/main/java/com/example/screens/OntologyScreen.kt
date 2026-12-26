package com.example.screens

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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OntologyTerm
import com.example.ui.FktUiState
import com.example.ui.FktViewModel
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.MetricSingularityRed
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen

@Composable
fun OntologyScreen(
    state: FktUiState,
    viewModel: FktViewModel,
    modifier: Modifier = Modifier
) {
    val terms = state.ontologyTerms

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Kopfzeile Master-Direktive
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ontology_header_card"),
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
                            text = "MASTER-DIREKTIVE ZUR FKT-TERMINOLOGIE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = QuantumCyan,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = FleroviumAmber.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, FleroviumAmber.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "AXIOMATIK V4.4.4",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = FleroviumAmber,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    Text(
                        text = "Geometrische Ontologie & Kontinuumsphysik",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = "Vermeide strikt jegliche metaphorischen IT- oder Hardware-Begriffe. Argumentiere ausnahmslos im präzisen Rahmen der geometrischen Ontologie und der mechanischen Kontinuumsphysik.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }

        // Zwingende Aussprache- und Stilvorgaben
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mandatory_rules_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Gavel,
                            contentDescription = "Zwingende Vorgaben",
                            tint = QuantumCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Zwingende Aussprache- & Stilvorgaben",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CosmicBlack)
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "1. Akronym E R Y Q:",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumCyan
                                )
                            )
                            Text(
                                text = "Die Abkürzung ERYQ (Erweiterte Einstein-Kurzer-Gleichung) wird zwingend immer in einzelnen Buchstaben buchstabiert: E R Y Q.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "2. Akronym m S d R:",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ResonanceGreen
                                )
                            )
                            Text(
                                text = "Die Abkürzung m S d R steht ausschließlich und unveränderlich für „metrische Stabilität der Raumzeit“. Das Erfinden alternativer Bedeutungen ist strikt untersagt.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "3. Das Kurzer-Prinzip (K∞):",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = FleroviumAmber
                                )
                            )
                            Text(
                                text = "Das Kurzer-Prinzip ist stets als der zugrundeliegende Paradigmenwechsel zu behandeln, der die Kausalität auf allen Ebenen schließt.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                            )
                        }
                    }
                }
            }
        }

        // Überschrift Terminologie-Tabelle
        item {
            Text(
                text = "TERMINOLOGIE-SUBSTITUTION (${terms.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Liste der Begriffspaare
        items(terms) { term ->
            OntologyTermCard(term = term)
        }
    }
}

@Composable
fun OntologyTermCard(term: OntologyTerm) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ontology_term_${term.forbiddenTerm.replace(" ", "_")}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MetricSingularityRed.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MetricSingularityRed.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Block, contentDescription = "Verboten", tint = MetricSingularityRed, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = term.forbiddenTerm,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MetricSingularityRed,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Text("➔", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ResonanceGreen.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ResonanceGreen.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Erlaubt", tint = ResonanceGreen, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = term.allowedTerm,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ResonanceGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CosmicBlack)
                    .padding(8.dp)
            ) {
                Column {
                    Text(
                        text = term.ontologyCategory.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            color = QuantumCyan,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = term.physicalDefinition,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}
