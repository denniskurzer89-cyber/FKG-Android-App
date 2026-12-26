package com.example.untlcwidget.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets

class FkgWebhookHmacTest {

    private val secret = "fkg-v20-order633-secret-key".toByteArray(StandardCharsets.UTF_8)
    private val refTimestampSec = 1798272695L // 2026-12-26T08:11:35Z

    private val refPayloadJson =
        """{"schema_version":"fkg-v20-order633-v1","event_type":"FAIL","audit_result":{"overall_status":"FAIL","sha256_seal":"68df698572cdb9b7c331367a6592f398974fb4b04a70d07f2e3996d494a8e7e5"}}"""
    private val refPayloadBytes = refPayloadJson.toByteArray(StandardCharsets.UTF_8)

    // Exakte Referenzsignatur aus Python: hmac.new(secret, b"1798272695." + raw_body, sha256)
    private val pythonReferenceSignature =
        "sha256=bef4288c8929aa0947150c5ba0ca05ba555e5f786809c7b7753a84e163ad19e4"

    @Test
    fun `sign erzeugt bitgenau die Python-Referenzsignatur`() {
        val headers = FkgWebhookHmac.sign(
            rawBody = refPayloadBytes,
            secret = secret,
            timestampSec = refTimestampSec
        )

        assertEquals(refTimestampSec.toString(), headers.timestamp)
        assertEquals(pythonReferenceSignature, headers.signature256)
    }

    @Test
    fun `verify akzeptiert gueltige Signatur innerhalb des 300s-Zeitfensters`() {
        val isValidAtExactTime = FkgWebhookHmac.verify(
            rawBody = refPayloadBytes,
            signatureHeader = pythonReferenceSignature,
            timestampHeader = refTimestampSec.toString(),
            secret = secret,
            nowEpochSec = refTimestampSec
        )
        assertTrue(isValidAtExactTime)

        // Exakt an der 300-s-Grenze weiterhin gültig (auch bei Großbuchstaben im Hex-Digest)
        val isValidAtBoundary = FkgWebhookHmac.verify(
            rawBody = refPayloadBytes,
            signatureHeader = pythonReferenceSignature.uppercase().replace("SHA256=", "sha256="),
            timestampHeader = refTimestampSec.toString(),
            secret = secret,
            nowEpochSec = refTimestampSec + 300L
        )
        assertTrue(isValidAtBoundary)
    }

    @Test
    fun `verify lehnt abgelaufene oder zu weit zukuenftige Zeitstempel ueber 300s ab`() {
        // 301 s in der Vergangenheit -> Replay-Schutz greift
        val expiredPast = FkgWebhookHmac.verify(
            rawBody = refPayloadBytes,
            signatureHeader = pythonReferenceSignature,
            timestampHeader = refTimestampSec.toString(),
            secret = secret,
            nowEpochSec = refTimestampSec + 301L
        )
        assertFalse(expiredPast)

        // 301 s in der Zukunft -> ebenfalls abgelehnt
        val expiredFuture = FkgWebhookHmac.verify(
            rawBody = refPayloadBytes,
            signatureHeader = pythonReferenceSignature,
            timestampHeader = refTimestampSec.toString(),
            secret = secret,
            nowEpochSec = refTimestampSec - 301L
        )
        assertFalse(expiredFuture)
    }

    @Test
    fun `verify lehnt manipulierte Payloads und falsche Secrets ab`() {
        // Manipulation: "FAIL" -> "PASS" im JSON-Body
        val tamperedBytes = refPayloadJson
            .replace("\"overall_status\":\"FAIL\"", "\"overall_status\":\"PASS\"")
            .toByteArray(StandardCharsets.UTF_8)

        assertFalse(
            FkgWebhookHmac.verify(
                rawBody = tamperedBytes,
                signatureHeader = pythonReferenceSignature,
                timestampHeader = refTimestampSec.toString(),
                secret = secret,
                nowEpochSec = refTimestampSec
            )
        )

        // Manipulation: Zusätzliches Leerzeichen im JSON ändert die Rohtext-Bytes
        val whitespaceTampered = "$refPayloadJson ".toByteArray(StandardCharsets.UTF_8)
        assertFalse(
            FkgWebhookHmac.verify(
                rawBody = whitespaceTampered,
                signatureHeader = pythonReferenceSignature,
                timestampHeader = refTimestampSec.toString(),
                secret = secret,
                nowEpochSec = refTimestampSec
            )
        )

        // Falsches Secret
        val wrongSecret = "wrong-secret".toByteArray(StandardCharsets.UTF_8)
        assertFalse(
            FkgWebhookHmac.verify(
                rawBody = refPayloadBytes,
                signatureHeader = pythonReferenceSignature,
                timestampHeader = refTimestampSec.toString(),
                secret = wrongSecret,
                nowEpochSec = refTimestampSec
            )
        )
    }

    @Test
    fun `verify lehnt fehlerhafte Header-Formate ab`() {
        assertFalse(
            FkgWebhookHmac.verify(
                rawBody = refPayloadBytes,
                signatureHeader = pythonReferenceSignature.removePrefix("sha256="), // fehlendes Präfix
                timestampHeader = refTimestampSec.toString(),
                secret = secret,
                nowEpochSec = refTimestampSec
            )
        )
        assertFalse(
            FkgWebhookHmac.verify(
                rawBody = refPayloadBytes,
                signatureHeader = pythonReferenceSignature,
                timestampHeader = "kein-unix-timestamp",
                secret = secret,
                nowEpochSec = refTimestampSec
            )
        )
    }
}
