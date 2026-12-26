package com.example.model

/**
 * Modelliert ein offizielles Werk des ORA Master-Registers (FKG V19/V20)
 * Entspricht den 13 Pflichtspalten der fkg_werke_master_register_ab3a148f.csv.
 */
data class FkgWerkEntry(
    val werkNr: Int,
    val titel: String,
    val version: String,
    val kategorie: String,
    val status: String,
    val datum: String,
    val spannerId: String,
    val doiLink: String,
    val cloudOrdnerLink: String,
    val pruefsumme: String,
    val dokumentationsTyp: String,
    val kernergebnis: String,
    val pruefNotiz: String
) {
    val hasPruefsumme: Boolean get() = spannerId.isNotBlank() && pruefsumme.isNotBlank()
    val isErrata: Boolean get() = status.contains("Order-633-Errata", ignoreCase = true) ||
            pruefNotiz.contains("Order-633-Errata", ignoreCase = true)

    fun toCitationText(): String {
        val citationDoi = if (doiLink.isNotBlank()) " | DOI: $doiLink" else ""
        val citationSpanner = if (spannerId.isNotBlank()) " | Spanner-ID: $spannerId" else ""
        val citationHash = if (pruefsumme.isNotBlank()) " | Prüfsumme: $pruefsumme" else ""
        return "Dennis Kurzer: \"$titel\" (FKG Werk $werkNr, Version $version, $datum)$citationDoi$citationSpanner$citationHash. ORA Master-Register."
    }
}
