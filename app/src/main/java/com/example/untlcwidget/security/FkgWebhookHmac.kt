package com.example.untlcwidget.security

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs

data class FkgSignedHeaders(
    val timestamp: String,     // Header: X-FKG-Timestamp
    val signature256: String   // Header: X-FKG-Signature-256 ("sha256=<hex>")
)

object FkgWebhookHmac {
    private const val ALGORITHM = "HmacSHA256"
    private const val SIG_PREFIX = "sha256="

    /**
     * Erzeugt X-FKG-Timestamp und X-FKG-Signature-256 exakt über die
     * unveränderten UTF-8-Bytes des JSON-Strings (rawBody).
     */
    fun sign(
        rawBody: ByteArray,
        secret: ByteArray,
        timestampSec: Long = System.currentTimeMillis() / 1000L
    ): FkgSignedHeaders {
        require(secret.isNotEmpty()) { "Webhook-Geheimnis darf nicht leer sein." }
        val ts = timestampSec.toString()
        val digestHex = computeHmacHex(ts, rawBody, secret)
        return FkgSignedHeaders(
            timestamp = ts,
            signature256 = "$SIG_PREFIX$digestHex"
        )
    }

    /**
     * Prüft Replay-Fenster (Standard ±300 s) und verifiziert X-FKG-Signature-256
     * zeitkonstant über MessageDigest.isEqual.
     */
    fun verify(
        rawBody: ByteArray,
        signatureHeader: String?,
        timestampHeader: String?,
        secret: ByteArray,
        maxSkewSec: Long = 300L,
        nowEpochSec: Long = System.currentTimeMillis() / 1000L
    ): Boolean {
        if (secret.isEmpty()) return false
        val ts = timestampHeader?.trim()?.toLongOrNull() ?: return false
        if (abs(nowEpochSec - ts) > maxSkewSec) return false

        if (signatureHeader.isNullOrBlank() || !signatureHeader.startsWith(SIG_PREFIX)) {
            return false
        }
        val providedHex = signatureHeader.removePrefix(SIG_PREFIX).trim().lowercase()
        val expectedHex = computeHmacHex(ts.toString(), rawBody, secret)

        return MessageDigest.isEqual(
            expectedHex.toByteArray(StandardCharsets.US_ASCII),
            providedHex.toByteArray(StandardCharsets.US_ASCII)
        )
    }

    private fun computeHmacHex(timestamp: String, rawBody: ByteArray, secret: ByteArray): String {
        val prefixBytes = "$timestamp.".toByteArray(StandardCharsets.UTF_8)
        val mac = Mac.getInstance(ALGORITHM).apply {
            init(SecretKeySpec(secret, ALGORITHM))
            update(prefixBytes)
            update(rawBody)
        }
        return mac.doFinal().joinToString("") { "%02x".format(it) }
    }
}
