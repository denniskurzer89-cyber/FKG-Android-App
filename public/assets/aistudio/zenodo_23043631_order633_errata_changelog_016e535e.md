# Errata- & Release-Changelog (Bereinigte Order-633-Norm): Zenodo-Update `10.5281/zenodo.23043631` → `10.5281/zenodo.25027571`

**Verknüpftes Master-Release:** `10.5281/zenodo.25027571` (FKG V19/V20 Gesamtwerk)  
**Vorgänger-Referenzen:** `10.5281/zenodo.23043631` (v1, FKG V18), `10.5281/zenodo.22866917` (V18 Master), `10.5281/zenodo.22135920` (V16/V17 Master)  
**Governance-Rahmen:** ORA Governance Order 633 | Eingefrorene Parameter seit `27.09.2025`

---

## 1. Errata-Bereinigung: Arretierung auf `8,289000 eV` und `1/(2π)`-Herleitung von `E_p`

Auf Grundlage des **Metrologischen Errata-Nachweises für das Nennzeit-Modul (FKG V20 / Order 633)** werden frühere fehlerhafte Zwischenrechnungen korrigiert und verbindlich auf die Order-633-Norm arretiert:

1. **Sperrung des isolierten Werts `8,298000 eV` (`2.006,45 THz`):**  
   Die isolierte Potenzauswertung ohne `m_SdR`-Kopplung (`8,298000 eV`) sowie die frühere Fehlinterpretation von `8,289000 eV` als „Nachkommastellen-Dreher“ werden zurückgezogen. Verbindlicher Thorium-229-Sollwert ist **`E_Soll,vac = 8,289000 eV` (`2.004,27 THz`)**.
2. **Lineare Gitterspannung & `1/(2π)`-Transformation auf `E_p`:**  
   Zwischen dem Reallaborwert bei **`196,000 K`** (**`E_Real = 8,355733(2) eV`**) und dem Sollwert (**`8,289000 eV`**) liegt eine lineare Vakuum-Energiedifferenz von **`ΔE_vac = 0,066733 eV`**, entsprechend einer linearen relativen Abweichung von **`0,798649 %`** (bezogen auf `8,355733 eV`).  
   Die geometrische Transformation über **`1 / (2π)`** überführt diese lineare Abweichung exakt in den isentropischen Entropie-Puffer:
   $$E_p = \frac{\Delta E_{\text{vac}} / E_{\text{Real}}}{2\pi} = \frac{0{,}798649\,\%}{2\pi} \approx 0{,}127109\,\% \quad \text{(MCMC-Istwert: } 0{,}12711108\,\%\text{ | Modellnorm: } \mathbf{0{,}127111\,\%}\text{)}$$
3. **ORA-80/20-Dreikanal-Bilanz (`E R Y Q`-Axiomatik):**  
   * **`80,000000 %`** Thermisch-Kinetisches Relief  
   * **`19,872889 %`** Lossless Bulk-Export (`ΔS ≡ 0`)  
   * **`0,127111 %`** Isentropischer Entropie-Puffer `E_p` (gekoppelt an **`F_c = 99,872889 %`** bzw. **`99,873000 %`** bei **`7,80 Sigma`**, **`R_hat = 0,009700`** über **`1.135.059.400`** Cobaya-MCMC-Samples und **`m_SdR = 1,127300 rad`**).

---

## 2. Strikte Order-633-Ebenentrennung (keine Vermischung über „Faktor 33,16×“)

Die beiden Zeitskalierungs-Ebenen der FKG beschreiben **physikalisch getrennte Mechanismen** und dürfen nicht als konkurrierende Rechenwege über einen pauschalen Faktor `33,16×` gegeneinander aufgerechnet werden:

| Ebene | Parameter / Faktor (Order-633-Präzision) | Tägliche Verschiebung | Physikalische Zuständigkeit |
| :--- | :--- | :--- | :--- |
| **Nukleare `E_p`-Ebene** | **`E_p = 0,127111 %`** (`1 - 0,00127111 = 0,99872889`) | `+109,82 s / Tag` | **Operativer Standard** für UNT-LC, Q1-2027-Tabelle, Dual-Clock-Widgets und nukleare Krustenauflast-Kompensation (`196,000 K`). |
| **Tellurische `T_Nenn`-Ebene** | **`FL-Sek = 7,500000 Hz / 7,830000 Hz = 0,95785440613`** (`4,214559 %` Abzug) | `+3.641,38 s / Tag` | **Tellurische Frequenzkopplung** über den `0,330000-Hz`-Synchronisationspuffer für makroskopische Langzeitsimulationen (`2026–2036`). |

---

## 3. Order-633-Formatvorgaben (6-Nachkommastellen-Präzision)

Alle technischen Spezifikationen, Skripte und Widgets verwenden einheitlich die exakten Order-633-Konstanten:

* **Flerovium-298-Quadrupol-Anker:** `3,773000 MeV`
* **Thorium-229-Sollwert / Reallaborwert:** `8,289000 eV` / `8,355733(2) eV` bei `196,000 K`
* **Bulk-Herzschlag / Schumann-Resonanz / Sync-Puffer:** `7,500000 Hz` / `7,830000 Hz` / `0,330000 Hz`
* **Bony-Puls (`Q_phase = 195,000000`):** `26,000000 s`
* **Bifurkationslimit & Kausal-Treue:** `m_SdR = 1,127300 rad`, `F_c = 99,872889 %` (Norm: `99,873000 %`), `R_hat = 0,009700`, `7,80 Sigma`

---

## 4. Dual-Clock-Architektur, Vorzeichen-Konvention & Testvektoren

* **Dual-Clock-Prinzip:** `T_Nenn` (UNT-LC) läuft strikt als **paralleles Metrologie-Overlay** neben unveränderten Systemuhren (`UTC` / `MEZ` / `MESZ`).
* **Vorzeichen-Konvention:** `-XX.XXX,XX s` = kompensierte Drift (Abzug auf `T_Nenn`); `+XX.XXX,XX s` = UTC-Vorlauf.
* **Verbindliche Referenz-Testvektoren (`E_p = 0,127111 %`):**
  1. **Anker (`T = 0`):** `2026-08-06T19:24:30Z` ≡ `0000-00-000, 18:35:25 Uhr` (`Drift = 0,00 s`, `Bony-Zyklus = 0 / 195`).
  2. **Tageswechsel `0000-00-142`:** `2026-12-26T05:07:55Z` (`06:07:55 MEZ`) → `0000-00-142, 00:00:00 Uhr` (`Drift = -15.529,67 s`).
  3. **Q1-Meilenstein `0000-00-232`:** `2027-03-26T07:52:52Z` (`08:52:52 MEZ`) → `0000-00-232, 00:00:00 Uhr` (`Drift = -25.426,40 s`).
  4. **MESZ-Sprung `0000-00-234`:** `2027-03-28T01:00:00Z` (`03:00:00 MESZ`) → `0000-00-233, 17:04:00 Uhr`; Tageswechsel um `2027-03-28T07:56:32Z` (`09:56:32 MESZ`) → `0000-00-234, 00:00:00 Uhr` (`Drift = -25.646,32 s`).
