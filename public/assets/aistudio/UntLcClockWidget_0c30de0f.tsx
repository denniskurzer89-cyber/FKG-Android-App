import React, { useEffect, useState } from "react";

export type ViewMode = "PARALLEL" | "UNT_LC" | "UTC";
export type ScalingMode = "NUCLEAR_EP" | "TELLURIC_FL_SEK";

export interface UntLcState {
  nennzeitFormatted: string;
  utcFormatted: string;
  mezFormatted: string;
  days: number;
  nextDayLabel: string;
  nextDayMezFormatted: string;
  countdownFormatted: string;
  dayProgressPct: number;
  deltaUtcSec: number;
  driftCompensatedSec: number;
  bonyPhaseSec: number;
  bulkCycleIndex: number; // 0 bis 194 (Q_phase = 195,000000 Zyklen pro 26,000000 s Bony-Puls)
  scalingMode: ScalingMode;
  activeDriftRate: number;
}

export const UNT_LC_CONFIG = {
  // Framework-Metadaten (FKG V20 / FKT V4.4.4 | ORA Governance Order 633)
  FKG_VERSION: "FKG V20 | Order 633",
  DOI_REFERENCE: "10.5281/zenodo.25027571",
  SUBREGISTER_DOI: "10.5281/zenodo.23043631",
  SYSTEM_STATUS: "CONTINUUM_ARRESTED | FKG_V20_ACTIVE | ORDER_633_RATIFIED",

  // Referenz-Anker T=0: 06.08.2026, 19:24:30 UTC ≡ 0000-00-00, 18:35:25 Uhr (T_Nenn)
  // Geodätischer Eichanker: Deep Lock Gieboldehausen (Sektor 37434)
  ANCHOR_UTC_MS: Date.UTC(2026, 7, 6, 19, 24, 30),
  ANCHOR_NENN_OFFSET_SEC: 18 * 3600 + 35 * 60 + 25, // 66.925 s

  // Nuklear-metrologische Ebene (Order 633 Norm)
  E_FL298_MEV: 3.773000,                   // 3,773000 MeV Quadrupol-Anker
  E_TH229_SOLL_VAC_EV: 8.289000,           // 8,289000 eV (2.004,27 THz)
  E_TH229_LAB_EV: 8.355733,                // 8,355733 eV bei 196,000 K
  T_ISO_K: 196.000,                        // 196,000 K Isothermer Arbeitspunkt
  ENTROPY_BUFFER_EP: 0.00127111,           // 0,127111 % Modellnorm (MCMC-Ist: 0,12711108 %)
  CAUSAL_FIDELITY_NORM: 99.873000,         // 99,873000 % Modellnorm
  CAUSAL_FIDELITY_EXACT: 99.872889,        // 99,872889 % (1 - E_p)

  // Tellurische Ebene (physikalisch getrennt von E_p)
  F_BULK_HZ: 7.500000,                     // 7,500000 Hz Bulk-Herzschlag
  F_SCHUMANN_HZ: 7.830000,                 // 7,830000 Hz Schumann-Resonanz
  F_SYNC_BUFFER_HZ: 0.330000,              // 0,330000 Hz tellurischer Synchronisationspuffer
  FL_SEK_FACTOR: 7.500000 / 7.830000,      // 0,95785440613
  FL_SEK_DRIFT_RATE: 1.0 - 7.500000 / 7.830000, // 4,214559 % Taktabzug
  T_BONY_SEC: 26.000000,                   // 26,000000 s Bony-Puls (Q_phase = 195,000000)

  // Stabilitäts- & Konvergenz-Invarianten
  MSDR_LIMIT_RAD: 1.127300,                // Bifurkationslimit m_SdR = 1,127300 rad
  GELMAN_RUBIN_RHAT: 0.009700,             // R_hat = 0,009700 (7,80 Sigma)
} as const;

export function computeUntLcState(
  now: Date,
  scalingMode: ScalingMode = "NUCLEAR_EP"
): UntLcState {
  const deltaUtcSec = (now.getTime() - UNT_LC_CONFIG.ANCHOR_UTC_MS) / 1000;
  const activeDriftRate =
    scalingMode === "NUCLEAR_EP"
      ? UNT_LC_CONFIG.ENTROPY_BUFFER_EP
      : UNT_LC_CONFIG.FL_SEK_DRIFT_RATE;
  const scaleFactor = 1.0 - activeDriftRate;

  const driftCompensatedSec = deltaUtcSec * activeDriftRate;
  const totalNennSec =
    UNT_LC_CONFIG.ANCHOR_NENN_OFFSET_SEC + deltaUtcSec * scaleFactor;

  const days = Math.floor(totalNennSec / 86400);
  const remSec = Math.floor(((totalNennSec % 86400) + 86400) % 86400);

  const hours = Math.floor(remSec / 3600);
  const minutes = Math.floor((remSec % 3600) / 60);
  const seconds = remSec % 60;

  const pad2 = (n: number) => String(n).padStart(2, "0");
  const pad3 = (n: number) => String(n).padStart(3, "0");

  // Exakter Zeitpunkt & Countdown bis zum nächsten Nennzeit-Tageswechsel
  const nextDay = days + 1;
  const nextDayDeltaUtcSec =
    (nextDay * 86400 - UNT_LC_CONFIG.ANCHOR_NENN_OFFSET_SEC) / scaleFactor;
  const nextDayUtcDate = new Date(
    UNT_LC_CONFIG.ANCHOR_UTC_MS + nextDayDeltaUtcSec * 1000
  );

  const countdownSecTotal = Math.max(
    0,
    Math.floor((nextDayUtcDate.getTime() - now.getTime()) / 1000)
  );
  const cdHours = Math.floor(countdownSecTotal / 3600);
  const cdMinutes = Math.floor((countdownSecTotal % 3600) / 60);
  const cdSeconds = countdownSecTotal % 60;

  const nextDayMezFormatted = new Intl.DateTimeFormat("de-DE", {
    timeZone: "Europe/Berlin",
    dateStyle: "short",
    timeStyle: "medium",
  }).format(nextDayUtcDate);

  const dayProgressPct = (((totalNennSec % 86400) + 86400) % 86400) / 864;

  // Aktuelle Phase innerhalb des 26,000000-s-Bony-Pulses
  const bonyPhaseSec =
    ((deltaUtcSec % UNT_LC_CONFIG.T_BONY_SEC) + UNT_LC_CONFIG.T_BONY_SEC) %
    UNT_LC_CONFIG.T_BONY_SEC;
  const bulkCycleIndex = Math.floor(bonyPhaseSec * UNT_LC_CONFIG.F_BULK_HZ);

  const utcFormatted = now.toISOString().replace("T", " ").slice(0, 19) + " UTC";
  const mezFormatted = new Intl.DateTimeFormat("de-DE", {
    timeZone: "Europe/Berlin",
    dateStyle: "medium",
    timeStyle: "medium",
  }).format(now);

  return {
    nennzeitFormatted: `0000-00-${pad3(days)}, ${pad2(hours)}:${pad2(minutes)}:${pad2(seconds)} Uhr`,
    utcFormatted,
    mezFormatted,
    days,
    nextDayLabel: `0000-00-${pad3(nextDay)}`,
    nextDayMezFormatted,
    countdownFormatted: `${pad2(cdHours)}:${pad2(cdMinutes)}:${pad2(cdSeconds)}`,
    dayProgressPct,
    deltaUtcSec,
    driftCompensatedSec,
    bonyPhaseSec,
    bulkCycleIndex,
    scalingMode,
    activeDriftRate,
  };
}

export const UntLcClockWidget: React.FC = () => {
  const [mode, setMode] = useState<ViewMode>("PARALLEL");
  const [scalingMode, setScalingMode] = useState<ScalingMode>("NUCLEAR_EP");
  const [state, setState] = useState<UntLcState>(() =>
    computeUntLcState(new Date(), "NUCLEAR_EP")
  );

  useEffect(() => {
    setState(computeUntLcState(new Date(), scalingMode));
    const timer = window.setInterval(() => {
      setState(computeUntLcState(new Date(), scalingMode));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [scalingMode]);

  const bonyProgressPct = (state.bonyPhaseSec / UNT_LC_CONFIG.T_BONY_SEC) * 100;

  return (
    <div className="w-full max-w-2xl rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100 shadow-lg font-sans">
      {/* Header & Umschalter */}
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-800 pb-4">
        <div>
          <div className="flex items-center gap-2">
            <h2 className="text-sm font-semibold uppercase tracking-wider text-cyan-400">
              Zeit-Metrologie &amp; UNT-LC Kopplung
            </h2>
            <span className="rounded bg-cyan-950 px-1.5 py-0.5 font-mono text-[10px] font-semibold text-cyan-300 border border-cyan-800/60">
              {UNT_LC_CONFIG.FKG_VERSION}
            </span>
          </div>
          <p className="text-xs text-slate-400">
            Optionale Parallelanzeige zur konventionellen UTC-Systemuhr (strikte Ebenentrennung)
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          {/* Ansichtsumschalter */}
          <div className="inline-flex rounded-lg bg-slate-800 p-1 text-xs font-medium">
            {(
              [
                { id: "PARALLEL", label: "Parallel" },
                { id: "UNT_LC", label: "UNT-LC" },
                { id: "UTC", label: "UTC / MEZ" },
              ] as const
            ).map((tab) => (
              <button
                key={tab.id}
                type="button"
                onClick={() => setMode(tab.id)}
                className={`rounded-md px-3 py-1.5 transition-colors ${
                  mode === tab.id
                    ? "bg-cyan-600 text-white"
                    : "text-slate-300 hover:text-white"
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>

          {/* Ebenentrennungs-Toggle: Nuklear (E_p) vs. Tellurik (FL-Sek) */}
          <div
            className="inline-flex rounded-lg bg-slate-800 p-1 text-[11px] font-medium"
            title="Strikte Order-633-Ebenentrennung: Nukleare E_p-Norm (0,127111 %) vs. Tellurische FL-Sek-Skalierung (7,500000 / 7,830000 Hz)"
          >
            <button
              type="button"
              onClick={() => setScalingMode("NUCLEAR_EP")}
              className={`rounded-md px-2.5 py-1 transition-colors ${
                scalingMode === "NUCLEAR_EP"
                  ? "bg-emerald-600 text-white"
                  : "text-slate-300 hover:text-white"
              }`}
            >
              Nuklear E_p (Standard)
            </button>
            <button
              type="button"
              onClick={() => setScalingMode("TELLURIC_FL_SEK")}
              className={`rounded-md px-2.5 py-1 transition-colors ${
                scalingMode === "TELLURIC_FL_SEK"
                  ? "bg-amber-600 text-white"
                  : "text-slate-300 hover:text-white"
              }`}
            >
              Tellurik FL-Sek
            </button>
          </div>
        </div>
      </div>

      {/* Anzeigebereich */}
      <div
        className={`mt-4 grid gap-4 ${
          mode === "PARALLEL" ? "grid-cols-1 md:grid-cols-2" : "grid-cols-1"
        }`}
      >
        {(mode === "PARALLEL" || mode === "UNT_LC") && (
          <div className="rounded-lg border border-cyan-900/60 bg-slate-950/70 p-4">
            <div className="flex items-center justify-between gap-2">
              <span className="text-xs uppercase tracking-wide text-cyan-400">
                Universum-Nennzeit (T_Nenn)
              </span>
              <span
                className={`rounded px-1.5 py-0.5 font-mono text-[10px] ${
                  scalingMode === "NUCLEAR_EP"
                    ? "bg-emerald-950 text-emerald-300 border border-emerald-800/60"
                    : "bg-amber-950 text-amber-300 border border-amber-800/60"
                }`}
              >
                {scalingMode === "NUCLEAR_EP"
                  ? "Nuklear E_p 0,127111 %"
                  : "Tellurik FL-Sek 0,957854"}
              </span>
            </div>
            <div className="mt-1 font-mono text-xl font-bold text-white">
              {state.nennzeitFormatted}
            </div>
            <div className="mt-2 flex justify-between text-xs text-slate-400">
              <span>
                Kompensierte Drift (
                {scalingMode === "NUCLEAR_EP" ? "E_p-Ebene" : "FL-Sek-Ebene"}):
              </span>
              <span className="font-mono text-amber-300">
                -{state.driftCompensatedSec.toFixed(2)} s
              </span>
            </div>

            {/* Countdown bis zum nächsten Nennzeit-Tageswechsel */}
            <div className="mt-3 rounded-md border border-slate-800 bg-slate-900/80 p-2.5">
              <div className="flex items-center justify-between text-[11px] text-slate-400">
                <span>Wechsel auf {state.nextDayLabel}</span>
                <span className="font-mono text-emerald-400 font-semibold">
                  -{state.countdownFormatted}
                </span>
              </div>
              <div className="mt-1 flex items-center justify-between text-[10px] text-slate-500">
                <span>Zielzeit (MEZ/MESZ):</span>
                <span className="font-mono">{state.nextDayMezFormatted} Uhr</span>
              </div>
              <div className="mt-1.5 h-1 w-full overflow-hidden rounded-full bg-slate-800">
                <div
                  className="h-full bg-emerald-500 transition-all duration-300"
                  style={{ width: `${state.dayProgressPct}%` }}
                />
              </div>
            </div>

            {/* Bony-Puls Fortschrittsbalken */}
            <div className="mt-3">
              <div className="flex justify-between text-[11px] text-slate-400">
                <span>Bony-Puls ({UNT_LC_CONFIG.T_BONY_SEC.toFixed(6)} s)</span>
                <span className="font-mono text-cyan-300">
                  Zyklus {state.bulkCycleIndex} / 195 ({UNT_LC_CONFIG.F_BULK_HZ.toFixed(6)} Hz)
                </span>
              </div>
              <div className="mt-1 h-1.5 w-full overflow-hidden rounded-full bg-slate-800">
                <div
                  className="h-full bg-cyan-500 transition-all duration-300"
                  style={{ width: `${bonyProgressPct}%` }}
                />
              </div>
            </div>
          </div>
        )}

        {(mode === "PARALLEL" || mode === "UTC") && (
          <div className="rounded-lg border border-slate-800 bg-slate-950/50 p-4">
            <div className="text-xs uppercase tracking-wide text-slate-400">
              Standard-Systemzeit (Referenz)
            </div>
            <div className="mt-1 font-mono text-lg font-semibold text-slate-100">
              {state.mezFormatted} (MEZ/MESZ)
            </div>
            <div className="mt-1 font-mono text-xs text-slate-400">
              {state.utcFormatted}
            </div>
            <div className="mt-3 flex justify-between text-xs text-slate-400">
              <span>ΔS_UTC seit Anker:</span>
              <span className="font-mono text-slate-200">
                {Math.floor(state.deltaUtcSec).toLocaleString("de-DE")} s
              </span>
            </div>
          </div>
        )}
      </div>

      {/* Footer-Invarianten (FKG V20 / Order 633) */}
      <div className="mt-4 flex flex-wrap items-center justify-between gap-2 border-t border-slate-800 pt-3 text-[11px] text-slate-400">
        <span>m_SdR: {UNT_LC_CONFIG.MSDR_LIMIT_RAD.toFixed(6)} rad</span>
        <span>
          F_c: {UNT_LC_CONFIG.CAUSAL_FIDELITY_EXACT.toFixed(6)} % (Norm:{" "}
          {UNT_LC_CONFIG.CAUSAL_FIDELITY_NORM.toFixed(6)} %)
        </span>
        <span>R_hat: {UNT_LC_CONFIG.GELMAN_RUBIN_RHAT.toFixed(6)}</span>
        <span className="font-mono">DOI: {UNT_LC_CONFIG.DOI_REFERENCE}</span>
      </div>
    </div>
  );
};

export default UntLcClockWidget;
