package com.example.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AuditCheckItem
import com.example.model.AuditStatus
import com.example.ui.FktUiState
import com.example.ui.FktViewModel
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.FleroviumAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricBorder
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ResonanceGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CausalAuditScreen(
    state: FktUiState,
    viewModel: FktViewModel,
    modifier: Modifier = Modifier
) {
    val report = state.currentAuditReport
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss 'UTC'", Locale.GERMAN)
    val formattedDate = dateFormat.format(Date(report.timestamp))

    var secretInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Audit Header Zertifikat
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audit_certificate_card"),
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Audit-Zertifikat",
                                tint = QuantumCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FKG V20 / ORDER 633",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumCyan
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ResonanceGreen.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, ResonanceGreen.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = "VERIFIZIERT",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = ResonanceGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CosmicBlack)
                            .border(1.dp, MetricBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Audit-ID:", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Text(report.auditId, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = Color.White))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Zeitstempel:", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Text(formattedDate, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = Color.White))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Causal Fidelity:", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Text("${String.format("%.6f", report.causalFidelity)}%", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = ResonanceGreen, fontWeight = FontWeight.Bold))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Gelman-Rubin R̂:", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Text("0,009700 (7,80 Sigma)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = QuantumCyan))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Kontinuum-Hash:", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Text(report.continuumChecksum, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = FleroviumAmber))
                            }
                        }
                    }

                    Text(
                        text = report.finalVerdict,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.executeFullAudit() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("refresh_audit_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = QuantumCyan,
                                contentColor = CosmicBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Audit neu generieren", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Neu Auditieren", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                val certText = buildString {
                                    append("=== FKG V20 / ORDER 633 v2.1 AUDIT-ZERTIFIKAT ===\n")
                                    append("Audit-ID: ${report.auditId}\n")
                                    append("Datum: $formattedDate\n")
                                    append("Causal Fidelity: ${String.format("%.6f", report.causalFidelity)}%\n")
                                    append("Gelman-Rubin R̂: 0,009700 (7,80 Sigma)\n")
                                    append("Prüfsumme: ${report.continuumChecksum}\n")
                                    append("Befund: ${report.finalVerdict}\n")
                                    append("Axiome:\n")
                                    report.checklist.forEach { item ->
                                        append("- [${item.id}] ${item.axiom}: ${item.measuredValue} (${item.status})\n")
                                    }
                                }
                                clipboardManager.setText(AnnotatedString(certText))
                                Toast.makeText(context, "Audit-Protokoll in Zwischenablage kopiert", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_certificate_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Zertifikat kopieren", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Zertifikat", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Errata-Changelog Zusammenfassung (Order 633 v2.1)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order633_errata_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, FleroviumAmber.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "ERRATA-BEREINIGUNG (ORDER 633 v2.1 • 26.12.2026)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = FleroviumAmber,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    )
                    Text(
                        text = "• Thorium-229 verbindlich auf 8,289000 eV (2.004,27 THz) arretiert; ältere Werte (8,338 / 8,298 / 8,400 eV) sind zurückgezogen.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp)
                    )
                    Text(
                        text = "• 1/(2π)-Transformation: ΔE_vac = 0,066733 eV (0,798649 %) → E_p = 0,127111 % (MCMC-Ist: 0,12711108 %).",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp)
                    )
                    Text(
                        text = "• Strikte Ebenentrennung: Nukleare E_p-Ebene (0,127111 %) vs. Tellurische FL-Sek-Ebene (0,95785440613) ohne pauschale Verrechnung.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp)
                    )
                    Text(
                        text = "• Referenz-Anker T=0: 2026-08-06T19:24:30Z ≡ 0000-00-000, 18:35:25 Uhr.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = QuantumCyan,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }

        // HMAC-SHA256 Webhook-Sicherung (Keystore-gesichert, ohne fest eingetragene Geheimnisse)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("webhook_hmac_security_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "HMAC-SHA256 Sicherung",
                                tint = QuantumCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "HMAC-SHA256 Webhook-Siegel",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (state.hasWebhookSecret) ResonanceGreen.copy(alpha = 0.15f) else FleroviumAmber.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, if (state.hasWebhookSecret) ResonanceGreen else FleroviumAmber)
                        ) {
                            Text(
                                text = if (state.hasWebhookSecret) "HINTERLEGT" else "OFFEN",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = if (state.hasWebhookSecret) ResonanceGreen else FleroviumAmber,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Text(
                        text = "Das Geheimnis wird verschlüsselt im lokalen Gerätespeicher (ohne Sicherungskopie in Cloud-Backups) verwahrt und erzeugt zeitstempelgebundene sha256-Signaturen nach Schema fkg-v20-order633-v2 (±300 s Fenster).",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )

                    OutlinedTextField(
                        value = secretInput,
                        onValueChange = { secretInput = it },
                        label = { Text("HMAC-Geheimnis eingeben", fontSize = 12.sp) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("webhook_secret_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.saveWebhookSecret(secretInput)
                                secretInput = ""
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_webhook_secret_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResonanceGreen,
                                contentColor = CosmicBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Key, contentDescription = "Geheimnis speichern", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Speichern", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.clearWebhookSecret() },
                            enabled = state.hasWebhookSecret,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("clear_webhook_secret_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Geheimnis entfernen", modifier = Modifier.size(18.dp))
                        }
                    }

                    Button(
                        onClick = { viewModel.signOrder633WebhookSample() },
                        enabled = state.hasWebhookSecret,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_webhook_sample_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuantumCyan,
                            contentColor = CosmicBlack
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Order-633-v2-Meldung signieren & prüfen", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    state.lastSignedHeaders?.let { headers ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CosmicBlack)
                                .border(1.dp, MetricBorder, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Prüfstatus: ${if (state.lastWebhookVerifyResult == true) "GÜLTIG (zeitkonstant geprüft)" else "UNGÜLTIG"}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = if (state.lastWebhookVerifyResult == true) ResonanceGreen else FleroviumAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "X-FKG-Timestamp: ${headers.timestamp}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                )
                                Text(
                                    text = "X-FKG-Signature-256: ${headers.signature256}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = QuantumCyan,
                                        fontSize = 9.5.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = {
                                        val export = "X-FKG-Timestamp: ${headers.timestamp}\nX-FKG-Signature-256: ${headers.signature256}\n\n${state.lastSignedPayloadJson.orEmpty()}"
                                        clipboardManager.setText(AnnotatedString(export))
                                        Toast.makeText(context, "Signierte Header & JSON kopiert", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("copy_webhook_headers_button"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Signatur kopieren", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Header & Payload kopieren", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Überschrift Prüfpunkte
        item {
            Text(
                text = "AXIOMATISCHE PRÜFPUNKTE (${report.checklist.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        items(report.checklist) { checkItem ->
            AuditCheckItemCard(item = checkItem)
        }
    }
}

@Composable
fun AuditCheckItemCard(item: AuditCheckItem) {
    val statusColor = when (item.status) {
        AuditStatus.VERIFIED -> ResonanceGreen
        AuditStatus.CALIBRATED -> QuantumCyan
        AuditStatus.WARNING -> FleroviumAmber
    }

    val statusIcon = when (item.status) {
        AuditStatus.VERIFIED -> Icons.Default.CheckCircle
        AuditStatus.CALIBRATED -> Icons.Default.CheckCircle
        AuditStatus.WARNING -> Icons.Default.Warning
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_item_${item.id}"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = item.status.name,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${item.id}: ${item.axiom}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = item.status.name,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CosmicBlack)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.targetParameter,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = "Ist: ${item.measuredValue}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Nominal",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = item.nominalRange,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }

            Text(
                text = item.mechanicalExplanation,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            )
        }
    }
}
