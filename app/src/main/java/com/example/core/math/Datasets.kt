package com.example.core.math

import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import kotlin.random.Random

data class DatasetTable(
    val id: String,
    val nameEn: String,
    val nameIt: String,
    val descriptionEn: String,
    val descriptionIt: String,
    val attribution: String,
    val featureNames: List<String>,
    val targetName: String?,
    val rows: List<List<Double>>,
    val labels: List<String>,
    val descriptionArgs: List<String> = emptyList()
) {
    fun localizedName(lang: AppLanguage): String = tr(lang, nameEn, nameIt)
    fun localizedDescription(lang: AppLanguage): String =
        if (descriptionArgs.isEmpty()) tr(lang, descriptionEn, descriptionIt)
        else trFmt(lang, descriptionEn, descriptionIt, *descriptionArgs.toTypedArray())
    val rowCount: Int get() = rows.size
    val colCount: Int get() = featureNames.size

    fun column(index: Int): List<Double> = rows.map { it[index] }

    fun trainTestSplit(trainRatio: Double = 0.8, seed: Long = 42L): Pair<DatasetTable, DatasetTable> {
        if (rows.size < 2) {
            return copy(id = "${id}_train") to copy(id = "${id}_test", rows = emptyList(), labels = emptyList())
        }
        val rng = Random(seed)
        val indices = rows.indices.shuffled(rng)
        val cut = (rows.size * trainRatio.coerceIn(0.1, 0.9)).toInt().coerceIn(1, rows.size - 1)
        val trainIdx = indices.take(cut)
        val testIdx = indices.drop(cut)
        return copy(
            id = "${id}_train",
            rows = trainIdx.map { rows[it] },
            labels = trainIdx.map { labels.getOrElse(it) { "" } }
        ) to copy(
            id = "${id}_test",
            rows = testIdx.map { rows[it] },
            labels = testIdx.map { labels.getOrElse(it) { "" } }
        )
    }
}

sealed class CsvParseResult {
    data class Success(val table: DatasetTable) : CsvParseResult()
    data class Error(val messageEn: String, val messageIt: String, val args: List<String> = emptyList()) : CsvParseResult() {
        fun localizedMessage(lang: AppLanguage): String =
            if (args.isEmpty()) tr(lang, messageEn, messageIt)
            else trFmt(lang, messageEn, messageIt, *args.toTypedArray())
    }
}

/** Validates and parses local CSV files into numeric DatasetTable without silent acceptance. */
fun parseCsvDataset(rawText: String, fileName: String = "Imported CSV"): CsvParseResult {
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) {
        return CsvParseResult.Error("The CSV file is empty.", "Il file CSV è vuoto.")
    }
    if (lines.size < 2) {
        return CsvParseResult.Error(
            "CSV must contain a header row and at least one data row.",
            "Il file CSV deve contenere un'intestazione e almeno una riga di dati."
        )
    }
    val headers = lines.first().split(",").map { it.trim().removeSurrounding("\"") }
    if (headers.size < 2 || headers.any { it.isEmpty() }) {
        return CsvParseResult.Error(
            "Invalid header row: need at least 2 named columns separated by commas.",
            "Intestazione non valida: servono almeno 2 colonne con nome separate da virgole."
        )
    }
    val rawRows = mutableListOf<List<String>>()
    for (i in 1 until lines.size) {
        val parts = lines[i].split(",").map { it.trim().removeSurrounding("\"") }
        if (parts.size != headers.size) {
            return CsvParseResult.Error(
                "Row {0} has {1} columns, expected {2}.",
                "La riga {0} ha {1} colonne, ne erano attese {2}.",
                listOf("${i + 1}", "${parts.size}", "${headers.size}")
            )
        }
        rawRows.add(parts)
    }

    // Determine whether last column is non-numeric label column
    val lastColIsLabel = rawRows.any { it.last().toDoubleOrNull() == null }
    val numFeatureCols = if (lastColIsLabel) headers.size - 1 else headers.size
    if (numFeatureCols < 1) {
        return CsvParseResult.Error(
            "No numeric feature columns found.",
            "Nessuna colonna numerica trovata."
        )
    }

    val numericRows = mutableListOf<List<Double>>()
    val labels = mutableListOf<String>()
    for ((idx, r) in rawRows.withIndex()) {
        val vals = mutableListOf<Double>()
        for (c in 0 until numFeatureCols) {
            val v = r[c].toDoubleOrNull()
            if (v == null || !v.isFinite()) {
                return CsvParseResult.Error(
                    "Invalid number '{0}' at row {1}, column '{2}'.",
                    "Numero non valido '{0}' alla riga {1}, colonna '{2}'.",
                    listOf(r[c], "${idx + 2}", headers[c])
                )
            }
            vals.add(v)
        }
        numericRows.add(vals)
        labels.add(if (lastColIsLabel) r.last() else "row")
    }

    return CsvParseResult.Success(
        DatasetTable(
            id = "csv_${fileName.hashCode()}",
            nameEn = fileName,
            nameIt = fileName,
            descriptionEn = "Locally imported CSV dataset ({0} rows, {1} numeric features).",
            descriptionIt = "Dataset CSV importato localmente ({0} righe, {1} caratteristiche numeriche).",
            attribution = "User-imported local file",
            featureNames = headers.take(numFeatureCols),
            targetName = if (lastColIsLabel) headers.last() else null,
            rows = numericRows,
            labels = labels,
            descriptionArgs = listOf("${numericRows.size}", "$numFeatureCols")
        )
    )
}

object BuiltInDatasets {
    // Representative 30-sample balanced subset from R.A. Fisher's Iris dataset (Public Domain / CC0)
    val iris = DatasetTable(
        id = "iris",
        nameEn = "Iris Flowers (Sample)",
        nameIt = "Fiori di Iris (Campione)",
        descriptionEn = "Classic botanical dataset measuring sepal and petal dimensions of three iris species. Ideal for classification and clustering.",
        descriptionIt = "Classico dataset botanico con misure di sepali e petali di tre specie di iris. Ideale per classificazione e clustering.",
        attribution = "Fisher, R.A. (1936) — UCI Machine Learning Repository (CC0 / Public Domain)",
        featureNames = listOf("sepal_len", "sepal_wid", "petal_len", "petal_wid"),
        targetName = "species",
        rows = listOf(
            // Setosa (10)
            listOf(5.1, 3.5, 1.4, 0.2), listOf(4.9, 3.0, 1.4, 0.2), listOf(4.7, 3.2, 1.3, 0.2),
            listOf(4.6, 3.1, 1.5, 0.2), listOf(5.0, 3.6, 1.4, 0.2), listOf(5.4, 3.9, 1.7, 0.4),
            listOf(4.6, 3.4, 1.4, 0.3), listOf(5.0, 3.4, 1.5, 0.2), listOf(4.4, 2.9, 1.4, 0.2),
            listOf(4.9, 3.1, 1.5, 0.1),
            // Versicolor (10)
            listOf(7.0, 3.2, 4.7, 1.4), listOf(6.4, 3.2, 4.5, 1.5), listOf(6.9, 3.1, 4.9, 1.5),
            listOf(5.5, 2.3, 4.0, 1.3), listOf(6.5, 2.8, 4.6, 1.5), listOf(5.7, 2.8, 4.5, 1.3),
            listOf(6.3, 3.3, 4.7, 1.6), listOf(4.9, 2.4, 3.3, 1.0), listOf(6.6, 2.9, 4.6, 1.3),
            listOf(5.2, 2.7, 3.9, 1.4),
            // Virginica (10)
            listOf(6.3, 3.3, 6.0, 2.5), listOf(5.8, 2.7, 5.1, 1.9), listOf(7.1, 3.0, 5.9, 2.1),
            listOf(6.3, 2.9, 5.6, 1.8), listOf(6.5, 3.0, 5.8, 2.2), listOf(7.6, 3.0, 6.6, 2.1),
            listOf(4.9, 2.5, 4.5, 1.7), listOf(7.3, 2.9, 6.3, 1.8), listOf(6.7, 2.5, 5.8, 1.8),
            listOf(7.2, 3.6, 6.1, 2.5)
        ),
        labels = List(10) { "setosa" } + List(10) { "versicolor" } + List(10) { "virginica" }
    )

    // Synthetic educational housing dataset
    val housing = DatasetTable(
        id = "housing",
        nameEn = "Housing Prices (Synthetic)",
        nameIt = "Prezzi Case (Sintetico)",
        descriptionEn = "Educational dataset relating house area (m²), rooms, distance to center (km), and estimated price (k€). Great for linear regression and correlation.",
        descriptionIt = "Dataset didattico che collega superficie (m²), stanze, distanza dal centro (km) e prezzo stimato (k€). Ottimo per regressione lineare e correlazione.",
        attribution = "Created for ML Forge (CC0)",
        featureNames = listOf("area_m2", "rooms", "dist_km", "price_k"),
        targetName = "tier",
        rows = listOf(
            listOf(45.0, 1.0, 8.2, 110.0), listOf(52.0, 2.0, 6.5, 138.0), listOf(60.0, 2.0, 5.0, 165.0),
            listOf(68.0, 2.0, 4.2, 188.0), listOf(75.0, 3.0, 3.8, 212.0), listOf(82.0, 3.0, 4.5, 224.0),
            listOf(90.0, 3.0, 2.5, 260.0), listOf(96.0, 3.0, 3.0, 268.0), listOf(105.0, 4.0, 2.2, 305.0),
            listOf(115.0, 4.0, 1.8, 338.0), listOf(125.0, 4.0, 3.2, 342.0), listOf(135.0, 5.0, 1.5, 395.0),
            listOf(55.0, 2.0, 9.0, 125.0), listOf(72.0, 2.0, 7.1, 174.0), listOf(88.0, 3.0, 6.0, 218.0),
            listOf(110.0, 4.0, 5.2, 285.0), listOf(140.0, 5.0, 2.8, 386.0), listOf(155.0, 5.0, 1.1, 445.0)
        ),
        labels = listOf(
            "compact", "compact", "compact", "mid", "mid", "mid",
            "mid", "mid", "large", "large", "large", "large",
            "compact", "compact", "mid", "large", "large", "large"
        )
    )

    // Educational 3-cluster wine chemistry sample (inspired by classic UCI wine features, synthetic)
    val wine = DatasetTable(
        id = "wine",
        nameEn = "Wine Chemistry (Synthetic)",
        nameIt = "Chimica del Vino (Sintetico)",
        descriptionEn = "Educational sample of alcohol, malic acid, and color intensity across three cultivar styles. Demonstrates why feature scaling matters.",
        descriptionIt = "Campione didattico di alcol, acido malico e intensità di colore per tre stili di vino. Mostra perché scalare le caratteristiche è importante.",
        attribution = "Synthetic educational dataset inspired by classic wine chemical analysis (CC0)",
        featureNames = listOf("alcohol", "malic_acid", "color_int"),
        targetName = "style",
        rows = listOf(
            listOf(14.2, 1.7, 5.6), listOf(13.8, 1.6, 5.1), listOf(14.0, 2.0, 5.8), listOf(13.6, 1.8, 4.9),
            listOf(14.3, 1.9, 6.1), listOf(13.9, 1.5, 5.3),
            listOf(12.2, 1.1, 2.8), listOf(11.9, 1.3, 2.4), listOf(12.4, 0.9, 3.1), listOf(12.1, 1.5, 2.9),
            listOf(11.8, 1.2, 2.2), listOf(12.5, 1.0, 3.3),
            listOf(13.1, 3.8, 7.6), listOf(12.9, 4.1, 8.2), listOf(13.4, 3.5, 7.9), listOf(13.0, 3.9, 8.5),
            listOf(12.8, 4.3, 7.2), listOf(13.3, 3.6, 8.0)
        ),
        labels = List(6) { "bold" } + List(6) { "crisp" } + List(6) { "rich" }
    )

    // Study hours vs exam score (synthetic)
    val study = DatasetTable(
        id = "study",
        nameEn = "Study Habits (Synthetic)",
        nameIt = "Abitudini di Studio (Sintetico)",
        descriptionEn = "Compact dataset showing weekly study hours, sleep hours, and quiz score. Notice how both study and sleep relate to performance.",
        descriptionIt = "Dataset compatto con ore di studio settimanali, ore di sonno e punteggio al quiz. Nota come studio e sonno influenzano i risultati.",
        attribution = "Created for ML Forge (CC0)",
        featureNames = listOf("study_hrs", "sleep_hrs", "score"),
        targetName = "passed",
        rows = listOf(
            listOf(1.0, 5.5, 42.0), listOf(2.0, 6.0, 51.0), listOf(2.5, 5.0, 48.0),
            listOf(3.0, 7.0, 64.0), listOf(4.0, 6.5, 69.0), listOf(5.0, 7.5, 78.0),
            listOf(5.5, 8.0, 82.0), listOf(6.0, 7.0, 81.0), listOf(7.0, 8.0, 90.0),
            listOf(8.0, 7.5, 93.0), listOf(1.5, 8.0, 56.0), listOf(6.5, 5.0, 72.0)
        ),
        labels = listOf("no", "no", "no", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "no", "yes")
    )

    val all: List<DatasetTable> = listOf(iris, housing, wine, study)
}
