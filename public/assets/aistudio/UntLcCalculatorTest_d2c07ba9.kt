package com.example.untlcwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class UntLcCalculatorTest {

    @Test
    fun `verifies Order 633 invariants with 6-decimal precision`() {
        assertEquals(3.773000, UntLcCalculator.E_FL298_MEV, 1e-9)
        assertEquals(8.289000, UntLcCalculator.E_TH229_SOLL_VAC_EV, 1e-9)
        assertEquals(8.355733, UntLcCalculator.E_TH229_LAB_EV, 1e-9)
        assertEquals(196.000, UntLcCalculator.T_ISO_K, 1e-9)
        assertEquals(7.500000, UntLcCalculator.F_BULK_HZ, 1e-9)
        assertEquals(7.830000, UntLcCalculator.F_SCHUMANN_HZ, 1e-9)
        assertEquals(0.330000, UntLcCalculator.F_SYNC_BUFFER_HZ, 1e-9)
        assertEquals(26.000000, UntLcCalculator.T_BONY_SEC, 1e-9)
        assertEquals(1.127300, UntLcCalculator.MSDR_LIMIT, 1e-9)
        assertEquals(99.873000, UntLcCalculator.CAUSAL_FIDELITY_NORM, 1e-9)
        assertEquals(99.872889, UntLcCalculator.CAUSAL_FIDELITY_EXACT, 1e-9)
        assertEquals(0.009700, UntLcCalculator.GELMAN_RUBIN_RHAT, 1e-9)
    }

    @Test
    fun `verifies reference anchor T=0 at 2026-08-06T19_24_30Z`() {
        val anchorMs = Instant.parse("2026-08-06T19:24:30Z").toEpochMilli()
        val state = UntLcCalculator.compute(anchorMs)

        assertEquals(0L, state.days)
        assertEquals("0000-00-000, 18:35:25 Uhr", state.nennzeitFormatted)
        assertEquals(0.0, state.deltaUtcSec, 1e-6)
        assertEquals(0.0, state.driftCompensatedSec, 1e-6)
        assertEquals(0, state.bulkCycleIndex)
        assertEquals(ScalingMode.NUCLEAR_EP, state.scalingMode)
    }

    @Test
    fun `verifies exact rollover to day 0000-00-142 between 06_07_54 and 06_07_55 MEZ`() {
        val beforeRolloverMs = Instant.parse("2026-12-26T05:07:54Z").toEpochMilli()
        val stateBefore = UntLcCalculator.compute(beforeRolloverMs)

        assertEquals(141L, stateBefore.days)
        assertEquals("0000-00-141, 23:59:59 Uhr", stateBefore.nennzeitFormatted)
        assertEquals("0000-00-142", stateBefore.nextDayLabel)
        assertTrue(stateBefore.nextDayTargetMez.contains("06:07:54"))

        val atRolloverMs = Instant.parse("2026-12-26T05:07:55Z").toEpochMilli()
        val stateAt = UntLcCalculator.compute(atRolloverMs)

        assertEquals(142L, stateAt.days)
        assertEquals("0000-00-142, 00:00:00 Uhr", stateAt.nennzeitFormatted)
        assertEquals(15529.67, stateAt.driftCompensatedSec, 0.01)
    }

    @Test
    fun `separates nuclear E_p plane from telluric FL-Sek plane`() {
        val q1StartMs = Instant.parse("2027-01-01T00:00:00Z").toEpochMilli()
        val stateNuclear = UntLcCalculator.compute(q1StartMs, ScalingMode.NUCLEAR_EP)
        val stateTelluric = UntLcCalculator.compute(q1StartMs, ScalingMode.TELLURIC_FL_SEK)

        assertEquals(ScalingMode.NUCLEAR_EP, stateNuclear.scalingMode)
        assertEquals(16165.13, stateNuclear.driftCompensatedSec, 0.01)

        assertEquals(ScalingMode.TELLURIC_FL_SEK, stateTelluric.scalingMode)
        assertEquals(535979.43, stateTelluric.driftCompensatedSec, 0.01)
    }

    @Test
    fun `verifies Q1-2027 milestone day 0000-00-232 on 2027-03-26`() {
        val before232Ms = Instant.parse("2027-03-26T07:52:51Z").toEpochMilli()
        val stateBefore = UntLcCalculator.compute(before232Ms)
        assertEquals(231L, stateBefore.days)
        assertEquals("0000-00-231, 23:59:59 Uhr", stateBefore.nennzeitFormatted)

        val at232Ms = Instant.parse("2027-03-26T07:52:52Z").toEpochMilli()
        val stateAt = UntLcCalculator.compute(at232Ms)
        assertEquals(232L, stateAt.days)
        assertEquals("0000-00-232, 00:00:00 Uhr", stateAt.nennzeitFormatted)
        assertEquals(25426.40, stateAt.driftCompensatedSec, 0.01)
    }

    @Test
    fun `remains continuous across MESZ DST switch on 2027-03-28 (day 234)`() {
        val beforeDstMs = Instant.parse("2027-03-28T00:59:59Z").toEpochMilli()
        val afterDstMs = Instant.parse("2027-03-28T01:00:00Z").toEpochMilli()

        val stateBeforeDst = UntLcCalculator.compute(beforeDstMs)
        val stateAfterDst = UntLcCalculator.compute(afterDstMs)

        assertEquals("0000-00-233, 17:03:59 Uhr", stateBeforeDst.nennzeitFormatted)
        assertEquals("0000-00-233, 17:04:00 Uhr", stateAfterDst.nennzeitFormatted)
        assertTrue(stateAfterDst.nextDayTargetMez.contains("09:56:31"))

        val at234Ms = Instant.parse("2027-03-28T07:56:32Z").toEpochMilli()
        val stateAt234 = UntLcCalculator.compute(at234Ms)
        assertEquals(234L, stateAt234.days)
        assertEquals("0000-00-234, 00:00:00 Uhr", stateAt234.nennzeitFormatted)
        assertEquals(25646.32, stateAt234.driftCompensatedSec, 0.01)
    }

    @Test
    fun `verifies integer Bony pulse phase lock (Q_phase = 195,000000 cycles per 26,000000 s)`() {
        val qPhase = UntLcCalculator.F_BULK_HZ * UntLcCalculator.T_BONY_SEC
        assertEquals(195.0, qPhase, 1e-6)

        val oneCycleMs = UntLcCalculator.ANCHOR_UTC_MS + 26_000L
        val stateCycle = UntLcCalculator.compute(oneCycleMs)
        assertEquals(0.0, stateCycle.bonyPhaseSec, 1e-6)
        assertEquals(0, stateCycle.bulkCycleIndex)

        val halfCycleMs = UntLcCalculator.ANCHOR_UTC_MS + 13_000L
        val stateHalf = UntLcCalculator.compute(halfCycleMs)
        assertEquals(13.0, stateHalf.bonyPhaseSec, 1e-6)
        assertEquals(97, stateHalf.bulkCycleIndex)
    }
}
