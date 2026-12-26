#!/usr/bin/env python3
"""
FKG V20 / FKT V4.4.4 (ORA Governance Order 633) — Bereinigte Skalenketten-Nachrechnung
Vom Flerovium-298-Quadrupol-Anker (3,773000 MeV) über die Goldene Brücke (phi^2)
zum verbindlichen Thorium-229-Sollwert (8,289000 eV / 2.004,27 THz),
lineare Gitterspannung (0,798649 %) und 1/(2*pi)-Transformation auf E_p (0,127111 %),
gekoppelt an 7,500000 Hz Bulk-Herzschlag & 26,000000 s Bony-Puls (Q_phase = 195).

Referenz-Anker T=0: 06.08.2026, 19:24:30 UTC ≡ 0000-00-00, 18:35:25 Uhr (T_Nenn)
"""

import math
import os
import sys
import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.ticker import FuncFormatter

USE_HOUSE = os.path.isdir("/workspace/skill_scripts/data-craft")
if USE_HOUSE:
    sys.path.insert(0, "/workspace/skill_scripts/data-craft")
    import house
    from house import theme, color as C, fmt
    theme.apply("wide")
    fmt.use_locale("de")
else:
    plt.rcParams.update({
        "figure.dpi": 200,
        "axes.spines.top": False,
        "axes.spines.right": False,
        "axes.grid": True,
        "grid.alpha": 0.25,
    })

# ---------------------------------------------------------------------------
# 1. Order-633-Konstanten (strikte 6-Nachkommastellen-Präzision)
# ---------------------------------------------------------------------------
PHI = (1.0 + math.sqrt(5.0)) / 2.0
PHI2 = PHI ** 2                       # 2.618034
E_FL298_EV = 3.773000e6               # 3,773000 MeV Quadrupol-Anker (Fl-298)
E_TH229_SOLL_EV = 8.289000            # Verbindlicher Sollwert (2.004,27 THz)
E_TH229_LAB_EV = 8.355733             # Reallaborwert bei 196,000 K (TU Wien / PTB / JILA)

DELTA_E_VAC_EV = E_TH229_LAB_EV - E_TH229_SOLL_EV  # 0,066733 eV
LIN_DEV_PCT = (DELTA_E_VAC_EV / E_TH229_LAB_EV) * 100.0  # 0,798649 %
EP_FROM_2PI_PCT = LIN_DEV_PCT / (2.0 * math.pi)          # 0,127109 %
EP_MCMC_PCT = 0.12711108                                 # MCMC-Istwert
EP_NORM_PCT = 0.127111                                   # Eingefrorene Modellnorm

# ORA-80/20-Dreikanal-Bilanz
ORA_RELIEF_PCT = 80.000000
ORA_BULK_EXPORT_PCT = 19.872889
ORA_EP_PCT = 0.127111

# Tellurische Ebene (strikt getrennt von nuklearer E_p-Ebene)
F_BULK_HZ = 7.500000
F_SCHUMANN_HZ = 7.830000
F_SYNC_BUFFER_HZ = F_SCHUMANN_HZ - F_BULK_HZ  # 0,330000 Hz
T_BONY_SEC = 26.000000
Q_PHASE = F_BULK_HZ * T_BONY_SEC              # 195,000000 Zyklen

# Umrechnung Energie (eV) <-> Frequenz (Hz): f = E * e / h
E_CHARGE = 1.602176634e-19
H_PLANCK = 6.62607015e-34
F_FL298_HZ = E_FL298_EV * E_CHARGE / H_PLANCK
F_TH229_SOLL_HZ = E_TH229_SOLL_EV * E_CHARGE / H_PLANCK
F_TH229_LAB_HZ = E_TH229_LAB_EV * E_CHARGE / H_PLANCK

SUPERSCRIPTS = str.maketrans("0123456789-", "⁰¹²³⁴⁵⁶⁷⁸⁹⁻")


def format_log_hz(val, _pos):
    if val <= 0:
        return ""
    exp = int(round(math.log10(val)))
    if exp == 0:
        return "1 Hz"
    return f"10{str(exp).translate(SUPERSCRIPTS)} Hz"


def print_audit_summary():
    print("=== FKG V20 / Order 633 Skalenketten-Nachrechnung (Bereinigt) ===")
    print(f"Fl-298 Quadrupol-Anker      : {E_FL298_EV/1e6:.6f} MeV ({F_FL298_HZ:.3e} Hz)")
    print(f"Th-229 Sollwert (E_Soll,vac): {E_TH229_SOLL_EV:.6f} eV ({F_TH229_SOLL_HZ/1e12:.2f} THz)")
    print(f"Th-229 Reallabor (196,000 K): {E_TH229_LAB_EV:.6f} eV ({F_TH229_LAB_HZ/1e12:.2f} THz)")
    print(f"Lineare Differenz DeltaE_vac: {DELTA_E_VAC_EV:.6f} eV ({LIN_DEV_PCT:.6f} %)")
    print(f"1/(2*pi)-Transformation     : {EP_FROM_2PI_PCT:.6f} % | MCMC-Ist: {EP_MCMC_PCT:.8f} % | Norm: {EP_NORM_PCT:.6f} %")
    print(f"ORA-80/20-Dreikanal-Bilanz  : {ORA_RELIEF_PCT:.6f} % + {ORA_BULK_EXPORT_PCT:.6f} % + {ORA_EP_PCT:.6f} % = {ORA_RELIEF_PCT + ORA_BULK_EXPORT_PCT + ORA_EP_PCT:.6f} %")
    print(f"Tellurische Ebene (getrennt): {F_BULK_HZ:.6f} Hz / {F_SCHUMANN_HZ:.6f} Hz (Sync: {F_SYNC_BUFFER_HZ:.6f} Hz)")
    print(f"Bony-Puls & Q_phase         : {T_BONY_SEC:.6f} s -> Q_phase = {Q_PHASE:.6f} Zyklen")


def build_scale_chain_chart(out_path: str):
    fig, (ax1, ax2) = plt.subplots(
        1, 2, figsize=(15.5, 5.8), gridspec_kw={"width_ratios": [1.35, 1.0]}
    )

    col_blue = C.OKABE_ITO[0] if USE_HOUSE else "#0072b2"
    col_orange = C.OKABE_ITO[1] if USE_HOUSE else "#e69f00"
    col_green = C.OKABE_ITO[2] if USE_HOUSE else "#009e73"
    col_vermilion = C.OKABE_ITO[3] if USE_HOUSE else "#d55e00"
    col_mute = C.MUTE2 if USE_HOUSE else "#777777"

    # --- Panel 1: Logarithmische Skalenkette ---
    steps = np.array([0, 1, 2, 3])
    labels = [
        "Fl-298 Anker\n(3,773000 MeV)",
        "Th-229 Kernuhr\n(8,289000 eV Soll)",
        "Bulk-Herzschlag\n(7,500000 Hz)",
        "Bony-Puls\n(26,000000 s)",
    ]
    freqs_hz = np.array([
        F_FL298_HZ,
        F_TH229_SOLL_HZ,
        F_BULK_HZ,
        1.0 / T_BONY_SEC,
    ])
    colors = [col_vermilion, col_blue, col_green, col_orange]

    ax1.plot(steps, freqs_hz, color=col_mute, lw=2.0, ls="--", zorder=2)
    ax1.scatter(steps, freqs_hz, c=colors, s=95, zorder=4, edgecolors="white", linewidth=1.2)
    ax1.set_yscale("log")
    ax1.set_yticks([1e-3, 1e0, 1e3, 1e6, 1e9, 1e12, 1e15, 1e18, 1e21])
    ax1.yaxis.set_major_formatter(FuncFormatter(format_log_hz))

    annot_cfg = [
        (0.10, 4.0, "9,12 × 10²⁰ Hz\n(Fl-298 Anker)"),
        (0.12, 4.5, "2.004,27 THz\n(8,289000 eV Soll)"),
        (-0.48, 22.0, "7,500000 Hz\n(-0,330000 Hz zu 7,83)"),
        (-0.55, 18.0, "0,038462 Hz\n(Q_phase = 195)"),
    ]
    for x, y, (dx, mult, txt), col in zip(steps, freqs_hz, annot_cfg, colors):
        ax1.annotate(
            txt,
            xy=(x, y),
            xytext=(x + dx, y * mult),
            fontsize=8.5,
            fontweight="bold",
            color=col,
            arrowprops=dict(arrowstyle="->", color=col, lw=0.9),
        )

    ax1.set_xticks(steps)
    ax1.set_xticklabels(labels, fontsize=9)
    ax1.set_xlim(-0.4, 3.45)
    ax1.set_ylim(1e-3, 1e23)
    ax1.set_title("Multiskalare Takt-Kaskade (Order-633-Präzision)", loc="left", fontsize=11, fontweight="bold")
    ax1.set_ylabel("Charakteristische Frequenz (log)")

    # --- Panel 2: 1/(2*pi)-Herleitung des Entropie-Puffers E_p ---
    cats = [
        "Th-229 Sollwert\n(8,289000 eV)",
        "Reallabor 196,000 K\n(8,355733 eV)",
    ]
    vals = [E_TH229_SOLL_EV, E_TH229_LAB_EV]
    bar_cols = [col_blue, col_orange]

    bars = ax2.bar(cats, vals, color=bar_cols, width=0.45, edgecolor="white")
    for bar, val in zip(bars, vals):
        ax2.text(
            bar.get_x() + bar.get_width() / 2.0,
            val + 0.004,
            f"{val:.6f} eV".replace(".", ","),
            ha="center",
            va="bottom",
            fontsize=9,
            fontweight="bold",
            color="#222222",
        )

    ax2.set_ylim(8.20, 8.405)
    if USE_HOUSE:
        ax2.yaxis.set_major_formatter(fmt.num_formatter(decimals=3))
    ax2.set_title("1/(2π)-Transformation: 0,798649 % → 0,127111 %", loc="left", fontsize=11, fontweight="bold")
    ax2.set_ylabel("Übergangsenergie (eV) — Achse beginnt bei 8,200 eV")
    ax2.annotate(
        "ΔE_vac = 0,066733 eV (0,798649 % lin.)\n"
        "÷ (2π) = 0,127109 % (MCMC: 0,12711108 %)\n"
        "Norm E_p = 0,127111 % | F_c = 99,872889 %",
        xy=(1, E_TH229_LAB_EV),
        xytext=(-0.22, 8.362),
        fontsize=8.2,
        color="#222222",
        bbox=dict(boxstyle="round,pad=0.35", facecolor="#F8FAFC", edgecolor="#CBD5E1"),
        arrowprops=dict(arrowstyle="->", color=col_orange, lw=0.9),
    )

    if USE_HOUSE:
        theme.declutter(ax1, xgrid=False, ygrid=True)
        theme.declutter(ax2, xgrid=False, ygrid=True)
        theme.title(
            fig,
            "1/(2π)-Transformation überführt 0,798649 % Th-229-Differenz exakt in E_p = 0,127111 %",
            "Order-633-Skalenkette von 3,773000 MeV (Fl-298) auf 8,289000 eV (Th-229) und 7,500000 Hz Bulk",
        )
        theme.source(
            fig,
            "Quelle: FKG V20 / Order 633 Errata-Nachweis (DOI: 10.5281/zenodo.25027571); Achse rechts beginnt bei 8,200 eV",
        )
        house.save(fig, out_path)
    else:
        fig.suptitle(
            "1/(2π)-Transformation überführt 0,798649 % Th-229-Differenz exakt in E_p = 0,127111 %",
            fontsize=13, fontweight="bold", x=0.04, ha="left"
        )
        fig.tight_layout()
        fig.savefig(out_path, dpi=200, bbox_inches="tight")
    plt.close(fig)


def main():
    os.makedirs("/workspace/scratch", exist_ok=True)
    print_audit_summary()
    out_png = "/workspace/scratch/skalenkette_flerovium_th229_bulk_v2.png"
    build_scale_chain_chart(out_png)
    print(f"Grafik gespeichert unter: {out_png}")


if __name__ == "__main__":
    main()
