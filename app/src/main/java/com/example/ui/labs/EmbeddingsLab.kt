package com.example.ui.labs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.AdvancedMLEngine
import com.example.core.math.ModernAIEngine
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MetricChip
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorA
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun EmbeddingsLab(language: AppLanguage) {
    val corpus = ModernAIEngine.bundledEmbeddings
    var search by remember { mutableStateOf("") }
    var wordA by remember { mutableStateOf("king") }
    var wordB by remember { mutableStateOf("queen") }
    var customVec by remember(wordA) {
        mutableStateOf(corpus.firstOrNull { it.word == wordA }?.vector ?: listOf(0.0, 0.0, 0.0, 0.0))
    }

    val filtered = remember(search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) corpus else corpus.filter { it.word.contains(q) || it.category.lowercase().contains(q) }
    }
    val vecB = remember(wordB) { corpus.firstOrNull { it.word == wordB }?.vector ?: listOf(0.0, 0.0, 0.0, 0.0) }
    val cosine = ModernAIEngine.cosineSimilarity(customVec, vecB)
    val euclid = ModernAIEngine.euclideanDistance(customVec, vecB)
    val neighbors = remember(customVec, wordA) {
        ModernAIEngine.nearestNeighbors(customVec, corpus, excludeWord = wordA, k = 5)
    }
    val pca2d = remember(corpus) {
        AdvancedMLEngine.computePca(corpus.map { it.vector }, numComponents = 2, standardize = false)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FormulaBlock("\\cos(\\theta) = \\frac{\\vec{a} \\cdot \\vec{b}}{\\|\\vec{a}\\|\\,\\|\\vec{b}\\|}")
        }
        item {
            ForgeCard {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text(tr(language, "Filter semantic terms", "Filtra termini semantici")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text(tr(language, "Word A (editable)", "Parola A (modificabile)"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                    filtered.forEach { e ->
                        SelectablePill(e.word, wordA == e.word, { wordA = e.word })
                    }
                }
                Text(tr(language, "Compare with Word B", "Confronta con Parola B"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                    filtered.forEach { e ->
                        SelectablePill(e.word, wordB == e.word, { wordB = e.word })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip(tr(language, "Cosine sim", "Similarità cos"), "%.3f".format(cosine))
                    MetricChip(tr(language, "Euclidean d", "Distanza d"), "%.3f".format(euclid))
                }
            }
        }
        item {
            ForgeCard {
                Text(trFmt(language, "Edit embedding dimensions for '{0}'", "Modifica embedding di '{0}'", wordA), style = MaterialTheme.typography.titleSmall)
                val dimNames = listOf(
                    tr(language, "Royalty / Abstract", "Astratto"),
                    tr(language, "Living / Organic", "Vivente"),
                    tr(language, "Math / Tech", "Math / Tech"),
                    tr(language, "Scale / Intensity", "Intensità")
                )
                customVec.indices.forEach { i ->
                    LabeledSlider(
                        label = dimNames[i],
                        valueText = "%.2f".format(customVec[i]),
                        value = customVec[i].toFloat(),
                        range = -1.0f..1.0f,
                        onValueChange = { nv ->
                            customVec = customVec.toMutableList().also { it[i] = nv.toDouble() }
                        }
                    )
                }
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Nearest semantic neighbors", "Vicini semantici più prossimi"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                neighbors.forEach { (item, sim) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.word} (${item.category})", style = MaterialTheme.typography.bodyMedium)
                        Text("%.3f".format(sim), fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item {
            ForgeCard {
                Text(
                    tr(language, "2D PCA Projection of 4D Embeddings", "Proiezione PCA 2D degli Embedding 4D"),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    trFmt(
                        language,
                        "Note: Visualizes a 2D PCA projection ({0}% variance retained).",
                        "Nota: proiezione PCA 2D ({0}% varianza conservata).",
                        "%.0f".format((pca2d.cumulativeVarianceRatio.getOrNull(1) ?: 0.0) * 100)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                val primary = MaterialTheme.colorScheme.primary
                val textColor = MaterialTheme.colorScheme.onSurface
                Canvas(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    val xs = pca2d.projected.map { it[0] }
                    val ys = pca2d.projected.map { it[1] }
                    val minX = xs.minOrNull() ?: -1.0; val maxX = xs.maxOrNull() ?: 1.0
                    val minY = ys.minOrNull() ?: -1.0; val maxY = ys.maxOrNull() ?: 1.0
                    val pad = 28.dp.toPx()
                    val paint = android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(
                            (textColor.alpha * 255).toInt(),
                            (textColor.red * 255).toInt(),
                            (textColor.green * 255).toInt(),
                            (textColor.blue * 255).toInt()
                        )
                        textSize = 26f
                        isAntiAlias = true
                    }
                    corpus.forEachIndexed { idx, emb ->
                        val px = pad + ((pca2d.projected[idx][0] - minX) / (maxX - minX).coerceAtLeast(1e-6)).toFloat() * (size.width - 2 * pad)
                        val py = size.height - pad - ((pca2d.projected[idx][1] - minY) / (maxY - minY).coerceAtLeast(1e-6)).toFloat() * (size.height - 2 * pad)
                        val col = when (emb.word) {
                            wordA -> primary
                            wordB -> ClassColorB
                            else -> ClassColorA
                        }
                        drawCircle(col, radius = if (emb.word == wordA || emb.word == wordB) 9.dp.toPx() else 6.dp.toPx(), center = Offset(px, py))
                        drawContext.canvas.nativeCanvas.drawText(emb.word, px + 10f, py - 8f, paint)
                    }
                }
            }
        }
    }
}
