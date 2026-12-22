package com.example.ui.labs

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.AdvancedMLEngine
import com.example.core.math.ModernAIEngine
import com.example.core.math.RLEngine
import com.example.ui.AppUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.components.SquareNumberTile
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess

data class ForgeChallenge(
    val id: String,
    val titleEn: String,
    val titleIt: String,
    val goalEn: String,
    val goalIt: String,
    val hintEn: String,
    val hintIt: String
)

val allChallenges = listOf(
    ForgeChallenge("ch_overfit", "1. Fix Overfitted Model", "1. Correggi Overfitting", "Choose polynomial degree with lowest validation MSE.", "Scegli il grado polinomiale con il minor MSE di validazione.", "Degree 3–5 captures the sine wave without chasing noise.", "Il grado 3–5 segue l'onda senza inseguire il rumore."),
    ForgeChallenge("ch_lr", "2. Find Learning Rate", "2. Trova il Learning Rate", "Pick η so 10 steps on f(x)=x² reach |x| < 0.15 from x=2.0.", "Scegli η perché 10 passi su f(x)=x² arrivino a |x| < 0,15.", "Try η between 0.18 and 0.45.", "Prova η tra 0,18 e 0,45."),
    ForgeChallenge("ch_acc", "3. Misleading Accuracy", "3. Accuratezza Fuorviante", "Find the minimum TP needed on 100 samples (5 positives) to reach F1 ≥ 0.65 (FP=1).", "Trova il TP minimo su 100 campioni (5 positivi, FP=1) per avere F1 ≥ 0,65.", "With FP=1 and 5 actual positives, try TP ≥ 3.", "Con FP=1 e 5 positivi reali, prova TP ≥ 3."),
    ForgeChallenge("ch_clf", "4. Build a Threshold Classifier", "4. Costruisci Soglia Classificatore", "Tune decision threshold to maximize F1 on the demo scores.", "Regola la soglia per massimizzare F1 sui punteggi demo.", "Look around 0.45–0.55.", "Osserva intorno a 0,45–0,55."),
    ForgeChallenge("ch_attn", "5. Understand Attention", "5. Comprendi l'Attenzione", "Adjust temperature T so top token probability exceeds 75%.", "Regola la temperatura T perché il token migliore superi il 75%.", "Lower temperature sharpens softmax.", "Una temperatura bassa rende la softmax più netta."),
    ForgeChallenge("ch_data", "6. Improve a Dataset", "6. Migliora il Dataset", "Pick the imputation strategy least distorted by outlier 100.", "Scegli l'imputazione meno distorta dall'outlier 100.", "Median resists extreme values better than Mean.", "La mediana resiste agli outlier meglio della media."),
    ForgeChallenge("ch_rl", "7. Train RL Agent", "7. Allena l'Agente RL", "Train Q-Learning to reach the goal in ≤ 9 steps.", "Allena Q-Learning per raggiungere il goal in ≤ 9 passi.", "Use at least 150 episodes and α around 0.25–0.4.", "Usa almeno 150 episodi e α intorno a 0,25–0,4."),
    ForgeChallenge("ch_pca", "8. Reduce Dimensions with PCA", "8. Riduci Dimensioni con PCA", "Pick minimum Iris components keeping ≥ 95% variance (standardized).", "Scegli il minimo numero di componenti Iris per mantenere ≥ 95% varianza.", "PC1 + PC2 retain ~95.8% variance on Iris!", "PC1 + PC2 conservano ~95,8% della varianza su Iris!")
)

@Composable
fun ChallengesScreen(
    state: AppUiState,
    onRecordChallenge: (String, Boolean, Double) -> Unit,
    language: AppLanguage
) {
    var activeId by remember { mutableStateOf(allChallenges.first().id) }
    var showHint by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    // Interactive controls per challenge
    var polyDeg by remember { mutableIntStateOf(9) }
    var lr by remember { mutableFloatStateOf(0.95f) }
    var tpGuess by remember { mutableIntStateOf(1) }
    var threshold by remember { mutableFloatStateOf(0.15f) }
    var temp by remember { mutableFloatStateOf(1.8f) }
    var imputeChoice by remember { mutableStateOf(AdvancedMLEngine.ImputeStrategy.MEAN) }
    var rlEpisodes by remember { mutableIntStateOf(40) }
    var pcaK by remember { mutableIntStateOf(1) }

    val active = allChallenges.first { it.id == activeId }

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), spacing = 6) {
            allChallenges.forEachIndexed { idx, ch ->
                val done = ch.id in state.completedChallengeIds
                SquareNumberTile(
                    label = "#${idx + 1}",
                    selected = ch.id == activeId,
                    completed = done,
                    onClick = { activeId = ch.id; showHint = false; feedback = null },
                    testTag = "challenge_jump_${ch.id}"
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ForgeCard(highlighted = active.id in state.completedChallengeIds) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(tr(language, active.titleEn, active.titleIt), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        if (active.id in state.completedChallengeIds) {
                            Icon(Icons.Default.CheckCircle, contentDescription = tr(language, "Done", "Completata"), tint = SemanticSuccess)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(tr(language, active.goalEn, active.goalIt), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))

                    when (active.id) {
                        "ch_overfit" -> LabeledSlider(tr(language, "Degree", "Grado"), "$polyDeg", polyDeg.toFloat(), 1f..9f, { polyDeg = it.toInt() }, steps = 7)
                        "ch_lr" -> LabeledSlider(tr(language, "Learning rate η", "Tasso di apprendimento η"), "%.2f".format(lr), lr, 0.05f..1.05f, { lr = it })
                        "ch_acc" -> LabeledSlider(tr(language, "TP (of 5 positives)", "VP (su 5 positivi)"), "$tpGuess", tpGuess.toFloat(), 0f..5f, { tpGuess = it.toInt() }, steps = 4)
                        "ch_clf" -> LabeledSlider(tr(language, "Threshold", "Soglia"), "%.2f".format(threshold), threshold, 0.1f..0.9f, { threshold = it })
                        "ch_attn" -> LabeledSlider(tr(language, "Temperature T", "Temperatura T"), "%.2f".format(temp), temp, 0.2f..2.2f, { temp = it })
                        "ch_data" -> HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            AdvancedMLEngine.ImputeStrategy.entries.forEach { st ->
                                SelectablePill(st.name, imputeChoice == st, { imputeChoice = st })
                            }
                        }
                        "ch_rl" -> LabeledSlider(tr(language, "Episodes", "Episodi"), "$rlEpisodes", rlEpisodes.toFloat(), 20f..350f, { rlEpisodes = it.toInt() })
                        "ch_pca" -> LabeledSlider(tr(language, "Components k", "Componenti k"), "$pcaK", pcaK.toFloat(), 1f..4f, { pcaK = it.toInt() }, steps = 2)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedForgeButton(tr(language, "Hint", "Indizio"), { showHint = !showHint }, Modifier.weight(1f))
                        PrimaryForgeButton(tr(language, "Evaluate", "Valuta"), {
                            val (ok, msg, score) = evaluateChallenge(active.id, polyDeg, lr, tpGuess, threshold, temp, imputeChoice, rlEpisodes, pcaK, language)
                            feedback = ok to msg
                            onRecordChallenge(active.id, ok, score)
                        }, Modifier.weight(1f))
                    }
                    AnimatedVisibility(showHint) {
                        Text(tr(language, active.hintEn, active.hintIt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    }
                    feedback?.let { (ok, msg) ->
                        Spacer(Modifier.height(8.dp))
                        Text(msg, style = MaterialTheme.typography.titleSmall, color = if (ok) SemanticSuccess else ClassColorB)
                    }
                }
            }
            item {
                MetricChip(tr(language, "Challenges solved", "Sfide risolte"), "${state.completedChallengeIds.size} / ${allChallenges.size}")
            }
        }
    }
}

private fun evaluateChallenge(
    id: String,
    polyDeg: Int,
    lr: Float,
    tpGuess: Int,
    threshold: Float,
    temp: Float,
    imputeChoice: AdvancedMLEngine.ImputeStrategy,
    rlEpisodes: Int,
    pcaK: Int,
    lang: AppLanguage
): Triple<Boolean, String, Double> {
    return when (id) {
        "ch_overfit" -> {
            val res = AdvancedMLEngine.fitPolynomialComplexity(polyDeg)
            val ok = polyDeg in 3..5
            Triple(ok, if (ok) tr(lang, "Passed! Val MSE = %.3f", "Superato! Val MSE = %.3f").format(res.valMse) else tr(lang, "Try another degree (Val MSE = %.3f)", "Riprova un altro grado (Val MSE = %.3f)").format(res.valMse), 1.0 / (1.0 + res.valMse))
        }
        "ch_lr" -> {
            var x = 2.0
            repeat(10) { x -= lr * (2.0 * x) }
            val ok = kotlin.math.abs(x) < 0.15
            Triple(ok, if (ok) tr(lang, "Passed! Final |x| = %.3f", "Superato! |x| finale = %.3f").format(kotlin.math.abs(x)) else tr(lang, "Not converged yet (|x| = %.3f)", "Non ancora converso (|x| = %.3f)").format(kotlin.math.abs(x)), if (ok) 1.0 else 0.0)
        }
        "ch_acc" -> {
            val m = AdvancedMLEngine.confusionMetrics(tpGuess, 1, 94, 5 - tpGuess)
            val ok = m.f1 >= 0.65
            Triple(ok, "F1 = %.2f (Precision=%.2f, Recall=%.2f)".format(m.f1, m.precision, m.recall), m.f1)
        }
        "ch_clf" -> {
            val y = listOf(0, 0, 0, 0, 1, 1, 1, 1)
            val s = listOf(0.2, 0.35, 0.42, 0.49, 0.48, 0.65, 0.78, 0.9)
            var tp = 0; var fp = 0; var fn = 0; var tn = 0
            y.indices.forEach { i ->
                val p = if (s[i] >= threshold) 1 else 0
                when { y[i] == 1 && p == 1 -> tp++; y[i] == 0 && p == 1 -> fp++; y[i] == 0 && p == 0 -> tn++; else -> fn++ }
            }
            val m = AdvancedMLEngine.confusionMetrics(tp, fp, tn, fn)
            val ok = m.f1 >= 0.85
            Triple(ok, "F1 = %.2f".format(m.f1), m.f1)
        }
        "ch_attn" -> {
            val d = ModernAIEngine.decodeDistribution(ModernAIEngine.demoNextTokenCandidates.values.first(), temp.toDouble(), 6, 1.0)
            val top = d.maxOf { it.prob }
            val ok = top > 0.75
            Triple(ok, "Top token prob = %.1f%%".format(top * 100), top)
        }
        "ch_data" -> {
            val ok = imputeChoice == AdvancedMLEngine.ImputeStrategy.MEDIAN
            Triple(ok, if (ok) tr(lang, "Passed! Median resists outlier 100.", "Superato! La mediana resiste all'outlier 100.") else tr(lang, "Mean is pulled heavily by 100.", "La media è fortemente deviata da 100."), if (ok) 1.0 else 0.0)
        }
        "ch_rl" -> {
            val snap = RLEngine.trainQLearning(episodes = rlEpisodes, alpha = 0.3)
            val len = snap.optimalPathLength
            val ok = len != null && len <= 9
            Triple(ok, if (ok) trFmt(lang, "Passed! Goal reached in {0} steps.", "Superato! Goal raggiunto in {0} passi.", len) else tr(lang, "Need more training episodes.", "Servono più episodi di training."), if (ok) 1.0 else 0.0)
        }
        else -> {
            val iris = com.example.core.math.BuiltInDatasets.iris.rows
            val pca = AdvancedMLEngine.computePca(iris, pcaK, standardize = true)
            val retained = pca.cumulativeVarianceRatio.getOrNull(pcaK - 1) ?: 0.0
            val ok = pcaK == 2 && retained >= 0.95
            Triple(ok, "k=$pcaK → %.1f%% variance".format(retained * 100), retained)
        }
    }
}
