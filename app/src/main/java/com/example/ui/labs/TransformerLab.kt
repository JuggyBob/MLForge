package com.example.ui.labs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransformerLab(language: AppLanguage) {
    var tab by remember { mutableIntStateOf(0) }
    var textInput by remember { mutableStateOf("the neural network learns attention") }
    var subwordMode by remember { mutableStateOf(true) }
    var causalMask by remember { mutableStateOf(true) }
    var selectedPrompt by remember { mutableStateOf(ModernAIEngine.demoNextTokenCandidates.keys.first()) }
    var temperature by remember { mutableDoubleStateOf(1.0) }
    var topK by remember { mutableIntStateOf(4) }
    var topP by remember { mutableDoubleStateOf(0.9) }
    var headIndex by remember { mutableIntStateOf(0) }

    val tokens = remember(textInput, subwordMode) { ModernAIEngine.tokenize(textInput, subwordMode) }
    val posEnc = remember { ModernAIEngine.positionalEncoding(16, 4) }
    val traceTokens = remember(textInput) {
        textInput.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.take(5).ifEmpty { listOf("the", "cat", "sat") }
    }
    val trace = remember(traceTokens, causalMask) {
        ModernAIEngine.runTinyTransformerForward(traceTokens, causalMask)
    }
    val decodeDist = remember(selectedPrompt, temperature, topK, topP) {
        ModernAIEngine.decodeDistribution(
            ModernAIEngine.demoNextTokenCandidates[selectedPrompt].orEmpty(),
            temperature,
            topK,
            topP
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            SelectablePill(tr(language, "Tokenizer", "Tokenizer"), tab == 0, { tab = 0 })
            SelectablePill(tr(language, "Positional", "Posizioni"), tab == 1, { tab = 1 })
            SelectablePill(tr(language, "Self-Attention", "Attenzione"), tab == 2, { tab = 2 })
            SelectablePill(tr(language, "Decoding", "Decodifica"), tab == 3, { tab = 3 })
            SelectablePill(tr(language, "Forward Pass", "Forward Pass"), tab == 4, { tab = 4 })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> {
                    item {
                        ForgeCard {
                            Text(tr(language, "Educational Tokenizer Playground", "Tokenizer Didattico"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                tr(
                                    language,
                                    "Uses a compact offline vocabulary (~50 tokens) to show word vs subword segmentation and special tokens.",
                                    "Usa un vocabolario offline ridotto (~50 token) per mostrare divisione in parole/sottoparole e token speciali."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                label = { Text(tr(language, "Input sentence", "Frase di input")) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(language, "Subword splitting", "Divisione subword"), style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = subwordMode, onCheckedChange = { subwordMode = it })
                            }
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                tokens.forEach { piece ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when {
                                            piece.isSpecial -> ClassColorB.copy(alpha = 0.2f)
                                            piece.isSubword -> ClassColorA.copy(alpha = 0.2f)
                                            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        },
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(piece.text, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelMedium)
                                            Text("id=${piece.id}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            MetricChip(tr(language, "Total tokens", "Totale token"), "${tokens.size}")
                        }
                    }
                }
                1 -> {
                    item {
                        FormulaBlock("PE_{(pos,2i)} = \\sin\\left(\\frac{pos}{10000^{2i/d}}\\right) \\quad PE_{(pos,2i+1)} = \\cos\\left(\\frac{pos}{10000^{2i/d}}\\right)")
                    }
                    item {
                        ForgeCard {
                            Text(tr(language, "Sinusoidal Positional Encoding Waves (d=4)", "Onde Positional Encoding (d=4)"), style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(10.dp))
                            val c0 = MaterialTheme.colorScheme.primary
                            val c1 = ClassColorA
                            val c2 = ClassColorB
                            Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                                val midY = size.height / 2f
                                drawLine(Color.Gray.copy(alpha = 0.4f), Offset(0f, midY), Offset(size.width, midY), 1.5f)
                                listOf(0 to c0, 1 to c1, 2 to c2).forEach { (dim, col) ->
                                    val path = Path()
                                    posEnc.forEachIndexed { p, vec ->
                                        val x = p.toFloat() / (posEnc.lastIndex.coerceAtLeast(1)) * size.width
                                        val y = midY - vec[dim].toFloat() * (size.height * 0.42f)
                                        if (p == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    }
                                    drawPath(path, col, style = Stroke(width = 3f))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                tr(language, "Each token position receives a unique wave signature added to its embedding.", "Ogni posizione riceve una firma d'onda unica sommata all'embedding."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                2 -> {
                    item {
                        FormulaBlock("\\Attention(Q, K, V) = \\softmax\\left(\\frac{QK^T}{\\sqrt{d_k}}\\right) V")
                    }
                    item {
                        ForgeCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(language, "Causal mask (decoder mode)", "Maschera causale (decoder)"), style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = causalMask, onCheckedChange = { causalMask = it })
                            }
                            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 6.dp)) {
                                SelectablePill("Head 1 (dims 0..1)", headIndex == 0, { headIndex = 0 })
                                SelectablePill("Head 2 (dims 2..3)", headIndex == 1, { headIndex = 1 })
                            }
                            val attn = if (headIndex == 0) trace.head1 else trace.head2
                            Spacer(Modifier.height(6.dp))
                            Text(
                                tr(language, "Attention weights (rows = Query, cols = Key)", "Pesi di attenzione (righe = Query, colonne = Key)"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Spacer(Modifier.width(56.dp))
                                trace.tokens.forEach { t ->
                                    Text(t.take(5), fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                                }
                            }
                            val primary = MaterialTheme.colorScheme.primary
                            attn.weights.forEachIndexed { r, row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(trace.tokens[r].take(6), fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(56.dp))
                                    row.forEach { w ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .background(primary.copy(alpha = (0.08f + w.toFloat() * 0.92f).coerceIn(0f, 1f)), RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "%.2f".format(w),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (w > 0.5) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        ForgeCard {
                            Text(tr(language, "Autoregressive Next-Token Decoding", "Simulatore Decodifica Next-Token"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                ModernAIEngine.demoNextTokenCandidates.keys.forEach { prompt ->
                                    SelectablePill(prompt, selectedPrompt == prompt, { selectedPrompt = prompt })
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LabeledSlider(tr(language, "Temperature (T)", "Temperatura (T)"), "%.2f".format(temperature), temperature.toFloat(), 0.2f..2.0f, { temperature = it.toDouble() })
                            LabeledSlider("Top-K", "$topK", topK.toFloat(), 1f..6f, { topK = it.toInt() }, steps = 4)
                            LabeledSlider("Top-P", "%.2f".format(topP), topP.toFloat(), 0.2f..1.0f, { topP = it.toDouble() })
                            Spacer(Modifier.height(8.dp))
                            val ent = ModernAIEngine.entropy(decodeDist.map { it.prob })
                            MetricChip(tr(language, "Shannon Entropy", "Entropia"), "%.2f nats".format(ent))
                            Spacer(Modifier.height(8.dp))
                            decodeDist.forEach { tp ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(tp.token, fontFamily = JetBrainsMonoFontFamily, modifier = Modifier.width(86.dp), color = if (tp.kept) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline)
                                    Box(Modifier.weight(1f).height(18.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth(tp.prob.toFloat().coerceIn(0f, 1f))
                                                .height(18.dp)
                                                .background(if (tp.kept) MaterialTheme.colorScheme.primary else Color.Gray, RoundedCornerShape(4.dp))
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text("%.1f%%".format(tp.prob * 100), fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(48.dp))
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        ForgeCard {
                            Text(tr(language, "Tiny Educational Transformer Forward Pass", "Mini Forward Pass Transformer Didattico"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr(
                                    language,
                                    "Deterministic toy 1-block, 2-head, d=4 trace: Embedding → +PE → Multi-Head Attention → Residual+LayerNorm → FFN → Logits.",
                                    "Traccia didattica deterministica 1 blocco, 2 teste, d=4: Embedding → +PE → Attenzione → Residuo+LayerNorm → FFN → Logit."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("1. Tokens: ${trace.tokens.joinToString(" | ")}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            Text("2. Post-Attn LayerNorm[0]: ${trace.postAttnResidualNorm.first().joinToString(", ") { "%.2f".format(it) }}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Text("3. Post-FFN LayerNorm[0]:  ${trace.postFfnResidualNorm.first().joinToString(", ") { "%.2f".format(it) }}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(10.dp))
                            Text(tr(language, "Predicted next-token probabilities", "Probabilità token successivo"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            trace.nextTokenProbs.forEach { p ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.token, fontFamily = JetBrainsMonoFontFamily)
                                    Text("%.1f%%".format(p.prob * 100), fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
