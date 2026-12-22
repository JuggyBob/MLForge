package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.data.LabRoute
import com.example.core.data.Lesson
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.DataPoint2D
import com.example.core.math.ExploreFunction
import com.example.core.math.Matrix
import com.example.core.math.Vec2
import com.example.core.math.formatNum
import com.example.core.math.normalPdf
import com.example.core.math.runGradientDescent1D
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sin

private enum class VisualDiagramKind {
    LINEAR_FUNCTION,
    QUADRATIC_TANGENT,
    EXPONENTIAL_LOG,
    SIGMOID_ACT,
    VECTOR_PAIR,
    MATRIX_TRANSFORM,
    GRADIENT_DESCENT,
    NORMAL_CURVE,
    HISTOGRAM_SPREAD,
    REGRESSION_LINE,
    NEURAL_NET,
    DECISION_TREE,
    NONE
}

private fun classifyVisual(lesson: Lesson): VisualDiagramKind {
    val id = lesson.id.lowercase()
    return when {
        id.contains("sigmoid") || id.contains("activation") || id.contains("logistic") || id.contains("softmax") || id.contains("exp_log_deriv") -> VisualDiagramKind.SIGMOID_ACT
        id.contains("log") || id.contains("exp") || id.contains("entropy") || id.contains("info_theory") || id.contains("mle") || id.contains("powers") -> VisualDiagramKind.EXPONENTIAL_LOG
        id.contains("parabol") || id.contains("quad") || id.contains("poly") || id.contains("higher_deriv") || id.contains("critical") || id.contains("convex") -> VisualDiagramKind.QUADRATIC_TANGENT
        id.contains("gradient") || id.contains("deriv") || id.contains("optim") || id.contains("adam") || id.contains("momentum") || id.contains("sgd") || id.contains("lr_") || id.contains("cond") -> VisualDiagramKind.GRADIENT_DESCENT
        id.contains("vector") || id.contains("dot") || id.contains("norm") || id.contains("cosine") || id.contains("proj") || id.contains("span") || id.contains("indep") || id.contains("gram") || id.contains("coord") -> VisualDiagramKind.VECTOR_PAIR
        id.contains("matrix") || id.contains("eigen") || id.contains("svd") || id.contains("pca") || id.contains("det") || id.contains("transform") || id.contains("system") || id.contains("gauss") || id.contains("rank") || id.contains("ortho") || id.contains("trig") || id.contains("low_rank") -> VisualDiagramKind.MATRIX_TRANSFORM
        id.contains("normal") || id.contains("prob") || id.contains("bayes") || id.contains("dist") || id.contains("var") || id.contains("random") || id.contains("bernoulli") || id.contains("clt") || id.contains("conf") || id.contains("hypothesis") || id.contains("combin") -> VisualDiagramKind.NORMAL_CURVE
        id.contains("hist") || id.contains("mean") || id.contains("stat") || id.contains("outlier") || id.contains("roc") || id.contains("scaling") || id.contains("cross_val") -> VisualDiagramKind.HISTOGRAM_SPREAD
        id.contains("tree") || id.contains("forest") || id.contains("gini") || id.contains("gbdt") || id.contains("xgb") || id.contains("ensemble") -> VisualDiagramKind.DECISION_TREE
        id.contains("regress") || id.contains("corr") || id.contains("fit") || id.contains("bias") || id.contains("ols") || id.contains("svm") || id.contains("kernel") -> VisualDiagramKind.REGRESSION_LINE
        id.contains("neural") || id.contains("perceptron") || id.contains("backprop") || id.contains("cnn") || id.contains("attention") || id.contains("mlp") || id.contains("vanishing") || id.contains("batchnorm") || id.contains("residual") || id.contains("rnn") || id.contains("multihead") || id.contains("pretrain") || id.contains("rag") -> VisualDiagramKind.NEURAL_NET
        lesson.linkedLab == LabRoute.FUNCTIONS || id.contains("slope") || id.contains("line") || id.contains("equat") || id.contains("func") || id.contains("ineq") || id.contains("ratio") || id.contains("var") || id.contains("order") || id.contains("composite") -> VisualDiagramKind.LINEAR_FUNCTION
        lesson.linkedLab == LabRoute.VECTORS -> VisualDiagramKind.VECTOR_PAIR
        lesson.linkedLab == LabRoute.MATRICES || lesson.linkedLab == LabRoute.TRANSFORMS -> VisualDiagramKind.MATRIX_TRANSFORM
        lesson.linkedLab == LabRoute.CALCULUS -> VisualDiagramKind.GRADIENT_DESCENT
        lesson.linkedLab == LabRoute.STATS -> VisualDiagramKind.NORMAL_CURVE
        lesson.linkedLab == LabRoute.ML_REGRESSION -> VisualDiagramKind.REGRESSION_LINE
        lesson.linkedLab == LabRoute.NEURAL_NET || lesson.linkedLab == LabRoute.CNN || lesson.linkedLab == LabRoute.TRANSFORMERS -> VisualDiagramKind.NEURAL_NET
        else -> VisualDiagramKind.NONE
    }
}

@Composable
fun LessonVisualPreview(
    lesson: Lesson,
    language: AppLanguage,
    onOpenLab: ((LabRoute) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val kind = remember(lesson.id) { classifyVisual(lesson) }
    if (kind == VisualDiagramKind.NONE) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        tr(language, "Visual Intuition Preview", "Anteprima Visiva Intuitiva"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (lesson.linkedLab != null && onOpenLab != null) {
                    Text(
                        lesson.linkedLab.title.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (kind) {
                VisualDiagramKind.LINEAR_FUNCTION -> {
                    var slope by remember(lesson.id) { mutableFloatStateOf(1.2f) }
                    FunctionPlotCanvas(
                        primaryFn = { x -> slope * x + 0.5 },
                        tangentAtX = 1.0,
                        tangentSlope = slope.toDouble(),
                        height = 164.dp
                    )
                    LabeledSlider(
                        label = tr(language, "Try changing slope m", "Prova a cambiare pendenza m"),
                        valueText = formatNum(slope.toDouble(), 1),
                        value = slope,
                        range = -2.5f..2.5f,
                        onValueChange = { slope = it }
                    )
                }
                VisualDiagramKind.QUADRATIC_TANGENT -> {
                    var tx by remember(lesson.id) { mutableFloatStateOf(1.0f) }
                    FunctionPlotCanvas(
                        primaryFn = { x -> 0.5 * x * x - 1.5 },
                        tangentAtX = tx.toDouble(),
                        tangentSlope = tx.toDouble(),
                        height = 164.dp
                    )
                    LabeledSlider(
                        label = tr(language, "Move tangent point x", "Sposta punto tangente x"),
                        valueText = formatNum(tx.toDouble(), 1),
                        value = tx,
                        range = -3.0f..3.0f,
                        onValueChange = { tx = it }
                    )
                }
                VisualDiagramKind.EXPONENTIAL_LOG -> {
                    FunctionPlotCanvas(
                        primaryFn = { x -> if (x > 0.05) ln(x) else Double.NaN },
                        secondaryFn = { x -> exp(x).coerceAtMost(40.0) },
                        xRange = -2.5..3.5,
                        yRange = -3.0..4.5,
                        height = 164.dp
                    )
                    Text(
                        tr(language, "Solid: ln(x) · Dashed: eˣ — inverse growth & compression.", "Continua: ln(x) · Tratteggiata: eˣ — crescita e compressione inverse."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                VisualDiagramKind.SIGMOID_ACT -> {
                    var gain by remember(lesson.id) { mutableFloatStateOf(1.0f) }
                    FunctionPlotCanvas(
                        primaryFn = { x -> 1.0 / (1.0 + exp(-gain * x)) },
                        secondaryFn = { x -> maxOf(0.0, x * 0.25) },
                        xRange = -5.0..5.0,
                        yRange = -0.2..1.3,
                        height = 164.dp
                    )
                    LabeledSlider(
                        label = tr(language, "Steepness", "Ripidezza"),
                        valueText = formatNum(gain.toDouble(), 1),
                        value = gain,
                        range = 0.4f..3.0f,
                        onValueChange = { gain = it }
                    )
                }
                VisualDiagramKind.VECTOR_PAIR -> {
                    var angleDeg by remember(lesson.id) { mutableFloatStateOf(45f) }
                    val rad = Math.toRadians(angleDeg.toDouble())
                    val u = Vec2(3.0, 1.0)
                    val v = Vec2(3.0 * cos(rad), 3.0 * sin(rad))
                    VectorPlaneCanvas(u = u, v = v, mode = "dot", height = 168.dp)
                    LabeledSlider(
                        label = trFmt(language, "Rotate vector v · u·v = {0}", "Ruota vettore v · u·v = {0}", formatNum(u.dot(v), 1)),
                        valueText = "${angleDeg.toInt()}°",
                        value = angleDeg,
                        range = 0f..180f,
                        onValueChange = { angleDeg = it }
                    )
                }
                VisualDiagramKind.MATRIX_TRANSFORM -> {
                    var scale by remember(lesson.id) { mutableFloatStateOf(1.5f) }
                    MatrixTransformCanvas(
                        matrix = Matrix.from2x2(scale.toDouble(), 0.5, 0.0, 1.2),
                        progress = 1f,
                        height = 168.dp
                    )
                    LabeledSlider(
                        label = tr(language, "Horizontal stretch a₁₁", "Scala orizzontale a₁₁"),
                        valueText = formatNum(scale.toDouble(), 1),
                        value = scale,
                        range = 0.4f..2.4f,
                        onValueChange = { scale = it }
                    )
                }
                VisualDiagramKind.GRADIENT_DESCENT -> {
                    var stepIdx by remember(lesson.id) { mutableFloatStateOf(4f) }
                    val trace = remember(lesson.id) {
                        runGradientDescent1D(ExploreFunction.STEEP_BOWL, -2.6, 0.18, 16)
                    }
                    GradientDescentCanvas(
                        fn = ExploreFunction.STEEP_BOWL,
                        trace = trace,
                        visibleStep = stepIdx.toInt(),
                        height = 164.dp
                    )
                    LabeledSlider(
                        label = tr(language, "Optimization step", "Passo di ottimizzazione"),
                        valueText = "${stepIdx.toInt()} / ${trace.size - 1}",
                        value = stepIdx,
                        range = 0f..(trace.size - 1).toFloat(),
                        onValueChange = { stepIdx = it }
                    )
                }
                VisualDiagramKind.NORMAL_CURVE -> {
                    var sigma by remember(lesson.id) { mutableFloatStateOf(1.0f) }
                    FunctionPlotCanvas(
                        primaryFn = { x -> normalPdf(x, 0.0, sigma.toDouble()) },
                        xRange = -4.0..4.0,
                        yRange = 0.0..0.75,
                        height = 164.dp
                    )
                    LabeledSlider(
                        label = tr(language, "Spread σ (standard deviation)", "Dispersione σ (deviazione std)"),
                        valueText = formatNum(sigma.toDouble(), 2),
                        value = sigma,
                        range = 0.6f..2.0f,
                        onValueChange = { sigma = it }
                    )
                }
                VisualDiagramKind.HISTOGRAM_SPREAD -> {
                    HistogramCanvas(
                        values = listOf(12.0, 14.0, 14.5, 15.0, 16.0, 17.0, 18.0, 19.0, 21.0, 29.0),
                        bins = 6,
                        height = 144.dp
                    )
                }
                VisualDiagramKind.REGRESSION_LINE -> {
                    var slope by remember(lesson.id) { mutableFloatStateOf(0.85f) }
                    val pts = remember {
                        listOf(
                            DataPoint2D(-1.5, -1.2), DataPoint2D(-0.8, -0.4),
                            DataPoint2D(0.1, 0.2), DataPoint2D(0.9, 0.9), DataPoint2D(1.5, 1.4)
                        )
                    }
                    ScatterPlotCanvas(
                        points = pts,
                        lineWB = slope.toDouble() to 0.1,
                        height = 164.dp
                    )
                    LabeledSlider(
                        label = tr(language, "Adjust line weight w", "Regola peso retta w"),
                        valueText = formatNum(slope.toDouble(), 2),
                        value = slope,
                        range = -0.5f..1.6f,
                        onValueChange = { slope = it }
                    )
                }
                VisualDiagramKind.NEURAL_NET -> {
                    NeuralNetCanvas(
                        wIH = arrayOf(doubleArrayOf(1.8, -1.2), doubleArrayOf(-1.4, 2.0), doubleArrayOf(0.9, 1.1)),
                        wHO = doubleArrayOf(1.6, 1.4, -0.8),
                        hiddenActivations = listOf(0.82, 0.45, -0.30),
                        outputActivation = 0.87,
                        height = 152.dp
                    )
                }
                VisualDiagramKind.DECISION_TREE -> {
                    DecisionTreeCanvas(
                        featureName = "x",
                        threshold = 0.25,
                        leftCounts = mapOf(0 to 5, 1 to 1),
                        rightCounts = mapOf(0 to 0, 1 to 4),
                        height = 148.dp
                    )
                }
                VisualDiagramKind.NONE -> Unit
            }

            if (lesson.linkedLab != null && onOpenLab != null) {
                Spacer(Modifier.height(2.dp))
                OutlinedForgeButton(
                    label = tr(language, "Open full interactive lab", "Apri laboratorio completo"),
                    icon = Icons.Default.Science,
                    onClick = { onOpenLab(lesson.linkedLab) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
