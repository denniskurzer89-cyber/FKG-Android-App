#!/usr/bin/env python3
"""
FKG V20 / FKT V4.4.4 — Order-633 Ebenentrennungs-Benchmark Q1 2027
Direkte Umschalt-Option (--scaling ep | flsek | both) zwischen den zwei
physikalisch getrennten Zeitebenen (keine Vermischung über ein Verhältnis):
  - Nukleare Ebene ('ep'):
      Elastischer Entropie-Puffer E_p = 0,127111 % (MCMC-Ist: 0,12711108 %)
      aus 1/(2*pi) * 0,798649 % (DeltaE_vac = 0,066733 eV zw. 8,289000 & 8,355733 eV)
      -> Skalenfaktor 0,99872889 | Causal Fidelity F_c = 99,872889 % (Norm: 99,873000 %)
  - Tellurische Ebene ('flsek'):
      Tellurische Frequenzkopplung f_Bulk / f_Schumann = 7,500000 Hz / 7,830000 Hz
      (0,330000 Hz Synchronisationspuffer) -> Skalenfaktor 0,95785440613 (4,214559 %)
  - 'both' (Standard): Getrennte Gegenüberstellung beider Ebenen nebeneinander.

Referenz-Anker T=0: 06.08.2026, 19:24:30 UTC ≡ 0000-00-00, 18:35:25 Uhr (T_Nenn)
System-Invarianten (Order 633):
  - Fl-298-Anker: 3,773000 MeV | Th-229: 8,289000 eV (Soll) / 8,355733 eV (196,000 K)
  - Bony-Puls: 26,000000 s (Q_phase = 195,000000 Zyklen bei 7,500000 Hz)
  - m_SdR = 1,127300 rad | R_hat = 0,009700 (7,80 Sigma)
"""

import argparse
import os
import sys
from datetime import datetime, timezone, timedelta
import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

USE_HOUSE = os.path.isdir("/workspace/skill_scripts/data-craft")
if USE_HOUSE:
    sys.path.insert(0, "/workspace/skill_scripts/data-craft")
    import house
    from house import theme, color as C
    theme.apply("wide")
else:
    plt.rcParams.update({
        "figure.dpi": 200,
        "axes.spines.top": False,
        "axes.spines.right": False,
        "axes.grid": True,
        "grid.alpha": 0.25,
    })

ANCHOR_UTC = datetime(2026, 8, 6, 19, 24, 30, tzinfo=timezone.utc)
ANCHOR_NENN_OFFSET_SEC = 18 * 3600 + 35 * 60 + 25  # 66.925 s
Q1_START = datetime(2027, 1, 1, 0, 0, 0, tzinfo=timezone.utc)
Q1_DAYS = 90  # 01.01.2027 bis 01.04.2027

# Physikalisch getrennte Ebenen gemäß ORA Governance Order 633
EP_RATE = 0.00127111                     # Nukleare Ebene: 0,127111 % Entropie-Puffer
F_BULK_HZ = 7.500000                     # Tellurische Ebene: Bulk-Herzschlag
F_SCHUMANN_HZ = 7.830000                 # Tellurische Ebene: Schumann-Resonanz
FLSEK_FACTOR = F_BULK_HZ / F_SCHUMANN_HZ # 0,95785440613
FLSEK_RATE = 1.0 - FLSEK_FACTOR          # 0,04214559387 (4,214559 %)


def run_mcmc_rate(nominal_rate: float, rel_sd: float = 0.0014,
                  n_chains: int = 4, n_steps: int = 20_000, seed: int = 42):
    """Metropolis-Hastings-MCMC-Konvergenzprüfung für die jeweilige Ebene."""
    rng = np.random.default_rng(seed)
    target_mean = nominal_rate * 100.0
    target_sd = target_mean * rel_sd
    prop_sd = target_sd * 1.25

    burn_in = n_steps // 5
    chains = np.zeros((n_chains, n_steps - burn_in))

    for c in range(n_chains):
        current = target_mean + rng.normal(0.0, target_sd * 2.5)
        samples = np.zeros(n_steps)
        for i in range(n_steps):
            proposal = current + rng.normal(0.0, prop_sd)
            log_ratio = (
                -0.5 * ((proposal - target_mean) / target_sd) ** 2
                + 0.5 * ((current - target_mean) / target_sd) ** 2
            )
            if np.log(rng.uniform()) < log_ratio:
                current = proposal
            samples[i] = current
        chains[c] = samples[burn_in:]

    m, n = chains.shape
    chain_means = chains.mean(axis=1)
    grand_mean = chain_means.mean()
    B = n / (m - 1) * np.sum((chain_means - grand_mean) ** 2)
    W = np.mean(chains.var(axis=1, ddof=1))
    var_hat = ((n - 1) / n) * W + (1 / n) * B
    r_hat = np.sqrt(var_hat / W)
    return chains, r_hat


def simulate_plane(rate: float, chains: np.ndarray, seed: int = 2027):
    """Simuliert UTC-, Cäsium- und Th-229-Verlauf relativ zu T_Nenn über Q1 2027."""
    rng = np.random.default_rng(seed)
    days_idx = np.arange(0, Q1_DAYS + 1)
    dates = [Q1_START + timedelta(days=int(d)) for d in days_idx]
    delta_utc_sec = np.array([(dt - ANCHOR_UTC).total_seconds() for dt in dates])

    t_nenn = np.zeros_like(delta_utc_sec)
    utc_drift = delta_utc_sec * rate
    cs_noise = np.cumsum(rng.normal(0.0, 0.08, size=len(days_idx)))
    cs_drift = utc_drift + cs_noise

    q025, q975 = np.percentile(chains.ravel() / 100.0, [2.5, 97.5])
    drift_low = delta_utc_sec * q025
    drift_high = delta_utc_sec * q975

    return {
        "days_idx": days_idx,
        "utc": utc_drift,
        "cs": cs_drift,
        "t_nenn": t_nenn,
        "low": drift_low,
        "high": drift_high,
        "q1_gain": utc_drift[-1] - utc_drift[0],
        "daily_rate": 86400.0 * rate,
    }


def plot_single_panel(ax, sim: dict, r_hat: float, title: str,
                      unit_scale: float, unit_label: str, accent_color: str,
                      ann_offset_y: float):
    """Zeichnet ein Benchmark-Panel für eine der beiden physikalischen Ebenen."""
    x = sim["days_idx"]
    col_blue = C.OKABE_ITO[0] if USE_HOUSE else "#0072B2"
    col_orange = C.OKABE_ITO[1] if USE_HOUSE else "#E69F00"

    ax.fill_between(
        x, sim["low"] / unit_scale, sim["high"] / unit_scale,
        color=accent_color, alpha=0.14
    )
    ax.plot(x, sim["utc"] / unit_scale, color=accent_color, lw=2.4,
            label="UTC / unkorr. Referenz")
    ax.plot(x, sim["cs"] / unit_scale, color=col_orange, lw=1.5, ls="--",
            label="Cäsium-Atomuhr")
    ax.plot(x, sim["t_nenn"], color=col_blue, lw=2.5,
            label="T_Nenn = 0,00 s")

    y0 = sim["utc"][0] / unit_scale
    y1 = sim["utc"][-1] / unit_scale
    ax.scatter([0, 90], [y0, y1], color=accent_color, s=36, zorder=5)
    ax.scatter([0, 90], [0.0, 0.0], color=col_blue, s=36, zorder=5)

    start_txt = f"+{sim['utc'][0]:,.0f} s".replace(",", ".")
    end_txt = f"+{sim['utc'][-1]:,.0f} s\n(+{sim['q1_gain']:,.0f} s in Q1)".replace(",", ".")

    ax.annotate(
        start_txt, xy=(0, y0), xytext=(6, y0 + ann_offset_y * 0.14),
        fontsize=8.5, color=accent_color, fontweight="bold",
        arrowprops=dict(arrowstyle="->", color=accent_color, lw=0.8),
    )
    ax.annotate(
        end_txt, xy=(90, y1), xytext=(44, y1 + ann_offset_y * 0.05),
        fontsize=8.5, color=accent_color, fontweight="bold",
        arrowprops=dict(arrowstyle="->", color=accent_color, lw=0.8),
    )
    ax.annotate(
        f"T_Nenn = 0,00 s (lokal R_hat = {r_hat:.6f})".replace(".", ","),
        xy=(62, 0.0), xytext=(6, ann_offset_y * 0.11),
        fontsize=8.3, color=col_blue, fontweight="bold",
        arrowprops=dict(arrowstyle="->", color=col_blue, lw=0.8),
    )

    ax.set_title(title, loc="left", fontsize=10.5, fontweight="bold")
    ax.set_xlabel("Tage in Q1 2027 (0 = 01.01.2027, 90 = 01.04.2027)")
    ax.set_ylabel(unit_label)
    ax.set_xlim(-3, 95)
    ax.set_ylim(-ann_offset_y * 0.08, y1 + ann_offset_y * 0.25)
    ax.set_xticks([0, 15, 31, 45, 59, 75, 90])


def build_chart(mode: str, sim_ep: dict, r_ep: float, sim_fl: dict, r_fl: float, out_path: str):
    col_vermilion = C.OKABE_ITO[3] if USE_HOUSE else "#D55E00"
    col_purple = C.OKABE_ITO[4] if USE_HOUSE else "#CC79A7"

    if mode == "both":
        fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14.5, 5.6))
        plot_single_panel(
            ax1, sim_ep, r_ep,
            "Nukleare Ebene: E_p = 0,127111 % (F_c = 99,872889 %)",
            1000.0, "Abweichung zu T_Nenn (Tausend s)", col_vermilion, 26.0
        )
        plot_single_panel(
            ax2, sim_fl, r_fl,
            "Tellurische Ebene: FL-Sek = 7,500000 / 7,830000 Hz",
            86400.0, "Abweichung zu T_Nenn (Tage à 86.400 s)", col_purple, 10.0
        )
        if USE_HOUSE:
            theme.declutter(ax1, xgrid=False, ygrid=True)
            theme.declutter(ax2, xgrid=False, ygrid=True)
            theme.title(
                fig,
                "Order-633-Ebenentrennung: Nukleare E_p-Norm (+9.884 s) vs. Tellurische FL-Sek-Skalierung (+3,79 Tage)",
                "Physikalisch getrennte Zeitebenen in Q1 2027 (01.01.–31.03.2027) | m_SdR = 1,127300 rad | R_hat_Audit = 0,009700",
            )
            theme.source(
                fig,
                "Quelle: FKG V20 / ORA Order 633 (DOI: 10.5281/zenodo.25027571); links: 1/(2π)-Gitterrelaxation, rechts: 0,330000-Hz-Sync-Puffer",
            )
            house.save(fig, out_path)
        else:
            fig.tight_layout()
            fig.savefig(out_path, dpi=200, bbox_inches="tight")
    else:
        fig, ax = plt.subplots(figsize=(10.5, 5.4))
        if mode == "ep":
            plot_single_panel(
                ax, sim_ep, r_ep,
                "Nukleare Ebene: E_p = 0,127111 % (F_c = 99,872889 %)",
                1000.0, "Abweichung zu T_Nenn (Tausend s)", col_vermilion, 26.0
            )
            headline = "Nuklearer Entropie-Puffer E_p (0,127111 %) kompensiert +9.884,15 s Q1-Drift in 2027"
        else:
            plot_single_panel(
                ax, sim_fl, r_fl,
                "Tellurische Ebene: FL-Sek = 7,500000 / 7,830000 Hz",
                86400.0, "Abweichung zu T_Nenn (Tage à 86.400 s)", col_purple, 10.0
            )
            headline = "Tellurische FL-Sek-Skalierung (0,95785440613) kompensiert +327.724,14 s (3,79 Tage) in Q1 2027"

        if USE_HOUSE:
            theme.declutter(ax, xgrid=False, ygrid=True)
            theme.title(fig, headline, "Q1-2027-Benchmark unter ORA Governance Order 633 (01.01.–31.03.2027)")
            theme.source(fig, "Quelle: FKG V20 / ORA Order 633 (DOI: 10.5281/zenodo.25027571)")
            house.save(fig, out_path)
        else:
            fig.tight_layout()
            fig.savefig(out_path, dpi=200, bbox_inches="tight")

    plt.close(fig)


def main():
    parser = argparse.ArgumentParser(
        description="Order-633 Q1-2027-Benchmark mit getrennter Umschaltung zwischen nuklearer E_p-Ebene und tellurischer FL-Sek-Ebene."
    )
    parser.add_argument(
        "--scaling", choices=["ep", "flsek", "both"], default="both",
        help="Ebene wählen: 'ep' (0,127111 %), 'flsek' (0,95785440613) oder 'both' (Standard)."
    )
    parser.add_argument(
        "--out", default="/workspace/scratch/mcmc_t_nenn_q1_2027_dual_skalierung_v2.png",
        help="Ausgabepfad für die Grafik."
    )
    args = parser.parse_args()

    os.makedirs(os.path.dirname(os.path.abspath(args.out)), exist_ok=True)
    chains_ep, r_ep = run_mcmc_rate(EP_RATE, seed=42)
    chains_fl, r_fl = run_mcmc_rate(FLSEK_RATE, seed=43)

    sim_ep = simulate_plane(EP_RATE, chains_ep, seed=2027)
    sim_fl = simulate_plane(FLSEK_RATE, chains_fl, seed=2028)

    build_chart(args.scaling, sim_ep, r_ep, sim_fl, r_fl, args.out)

    print(f"Modus: --scaling {args.scaling} | Order-633 Ebenentrennung aktiv")
    print(f"[Nukleare Ebene: E_p = 0,127111 %]      Täglich: +{sim_ep['daily_rate']:.6f} s/Tag | Q1-Start: +{sim_ep['utc'][0]:,.2f} s | Q1-Ende: +{sim_ep['utc'][-1]:,.2f} s | Q1-Zuwachs: +{sim_ep['q1_gain']:,.2f} s | R_hat={r_ep:.6f}")
    print(f"[Tellurische Ebene: FL-Sek 0,95785440613] Täglich: +{sim_fl['daily_rate']:.6f} s/Tag | Q1-Start: +{sim_fl['utc'][0]:,.2f} s ({sim_fl['utc'][0]/86400:.2f} d) | Q1-Ende: +{sim_fl['utc'][-1]:,.2f} s ({sim_fl['utc'][-1]/86400:.2f} d) | Q1-Zuwachs: +{sim_fl['q1_gain']:,.2f} s | R_hat={r_fl:.6f}")
    print(f"Grafik gespeichert unter: {args.out}")


if __name__ == "__main__":
    main()
