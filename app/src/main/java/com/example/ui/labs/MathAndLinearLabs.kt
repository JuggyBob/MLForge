package com.example.ui.labs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.ExploreFunction
import com.example.core.math.MathResult
import com.example.core.math.Matrix
import com.example.core.math.SystemSolutionType
import com.example.core.math.Vec2
import com.example.core.math.eigen2x2
import com.example.core.math.formatNum
import com.example.core.math.runGradientDescent1D
import com.example.core.math.solveLinearSystemWithSteps
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.FunctionPlotCanvas
import com.example.ui.components.GradientDescentCanvas
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MatrixTransformCanvas
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.components.VectorPlaneCanvas
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.ClassColorC
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

@Composable
fun FunctionsLab(
    language: AppLanguage,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var mode by remember { mutableIntStateOf(0) } // 0=line, 1=parabola, 2=log vs exp
    var m by remember { mutableFloatStateOf(1.5f) }
    var b by remember { mutableFloatStateOf(0.5f) }
    var a by remember { mutableFloatStateOf(0.5f) }
    var tangentX by remember { mutableFloatStateOf(1.0f) }

    LaunchedEffect(mode, m, b, a, tangentX) {
        val params = when (mode) {
            0 -> "mode=Line, m=${formatNum(m.toDouble())}, b=${formatNum(b.toDouble())}, tangentX=${formatNum(tangentX.toDouble())}"
            1 -> "mode=Parabola, a=${formatNum(a.toDouble())}, b=${formatNum(b.toDouble())}, tangentX=${formatNum(tangentX.toDouble())}, compareLineM=${formatNum(m.toDouble())}"
            else -> "mode=LogVsExp (ln(x) vs e^x)"
        }
        val out = when (mode) {
            0 -> "y(${formatNum(tangentX.toDouble())})=${formatNum((m * tangentX + b).toDouble())}, slope=${formatNum(m.toDouble())}"
            1 -> "f(${formatNum(tangentX.toDouble())})=${formatNum((a * tangentX * tangentX + b * tangentX - 1.0).toDouble())}, slope=${formatNum((2.0 * a * tangentX + b).toDouble())}"
            else -> "ln(1)=0, exp(0)=1"
        }
        onLiveState(params, out)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Line y=mx+b", "Retta y=mx+b"), mode == 0, { mode = 0 })
                SelectablePill(tr(language, "Parabola", "Parabola"), mode == 1, { mode = 1 })
                SelectablePill(tr(language, "Log & Exp", "Log & Exp"), mode == 2, { mode = 2 })
            }
        }
        item {
            when (mode) {
                0 -> FunctionPlotCanvas(
                    primaryFn = { x -> m * x + b },
                    tangentAtX = tangentX.toDouble(),
                    tangentSlope = m.toDouble()
                )
                1 -> FunctionPlotCanvas(
                    primaryFn = { x -> a * x * x + b * x - 1.0 },
                    secondaryFn = { x -> m * x + b },
                    tangentAtX = tangentX.toDouble(),
                    tangentSlope = 2.0 * a * tangentX + b
                )
                else -> FunctionPlotCanvas(
                    primaryFn = { x -> if (x > 0.05) ln(x) else Double.NaN },
                    secondaryFn = { x -> kotlin.math.exp(x).coerceAtMost(50.0) },
                    xRange = -3.0..4.0,
                    yRange = -4.0..5.0
                )
            }
        }
        item {
            ForgeCard {
                when (mode) {
                    0 -> {
                        FormulaBlock("y = ${formatNum(m.toDouble())}x ${if (b >= 0) "+" else "-"} ${formatNum(kotlin.math.abs(b.toDouble()))}")
                        Spacer(Modifier.height(10.dp))
                        LabeledSlider(tr(language, "Slope (m)", "Pendenza (m)"), formatNum(m.toDouble()), m, -3f..3f, { m = it })
                        LabeledSlider(tr(language, "Intercept (b)", "Intercetta (b)"), formatNum(b.toDouble()), b, -4f..4f, { b = it })
                    }
                    1 -> {
                        FormulaBlock("f(x) = ${formatNum(a.toDouble())}x² + ${formatNum(b.toDouble())}x - 1")
                        Spacer(Modifier.height(10.dp))
                        LabeledSlider("a", formatNum(a.toDouble()), a, -1.5f..1.5f, { a = it })
                        LabeledSlider("b", formatNum(b.toDouble()), b, -3f..3f, { b = it })
                        LabeledSlider(tr(language, "Tangent x", "Tangente x"), formatNum(tangentX.toDouble()), tangentX, -3f..3f, { tangentX = it })
                        LabeledSlider(tr(language, "Compare line m", "Retta confronto m"), formatNum(m.toDouble()), m, -3f..3f, { m = it })
                    }
                    else -> {
                        FormulaBlock("y = ln(x)   vs   y = eˣ")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr(language, "Solid curve is ln(x) (only x > 0). Dashed curve is eˣ. They are mirror images across y = x!", "La curva continua è ln(x) (solo x > 0). La tratteggiata è eˣ: sono speculari rispetto a y = x!"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedForgeButton(
                    label = UiStrings.reset(language),
                    icon = Icons.Default.Refresh,
                    onClick = { m = 1.5f; b = 0.5f; a = 0.5f; tangentX = 1.0f }
                )
            }
        }
    }
}

@Composable
fun VectorLab(
    language: AppLanguage,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var mode by remember { mutableStateOf("add") }
    var ux by remember { mutableFloatStateOf(2f) }
    var uy by remember { mutableFloatStateOf(2f) }
    var vx by remember { mutableFloatStateOf(-2f) }
    var vy by remember { mutableFloatStateOf(2f) }

    val u = Vec2(ux.toDouble(), uy.toDouble())
    val v = Vec2(vx.toDouble(), vy.toDouble())
    val dot = u.dot(v)
    val angle = u.angleDeg(v)
    val proj = u.projectOnto(v)

    LaunchedEffect(mode, ux, uy, vx, vy) {
        val angStr = (angle as? MathResult.Ok)?.let { "${formatNum(it.value, 1)}°" } ?: "undefined"
        onLiveState(
            "mode=$mode, u=(${formatNum(u.x, 1)}, ${formatNum(u.y, 1)}), v=(${formatNum(v.x, 1)}, ${formatNum(v.y, 1)})",
            "||u||=${formatNum(u.magnitude())}, ||v||=${formatNum(v.magnitude())}, u·v=${formatNum(dot)}, angle=$angStr"
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Add u+v", "Somma u+v"), mode == "add", { mode = "add" })
                SelectablePill(tr(language, "Sub u-v", "Sott. u-v"), mode == "sub", { mode = "sub" })
                SelectablePill(tr(language, "Dot & Angle", "Prodotto"), mode == "dot", { mode = "dot" })
                SelectablePill(tr(language, "Projection", "Proiezione"), mode == "proj", { mode = "proj" })
            }
        }
        item {
            VectorPlaneCanvas(
                u = u,
                v = v,
                mode = mode,
                projection = (proj as? MathResult.Ok)?.value
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("‖u‖", formatNum(u.magnitude()), Modifier.weight(1f))
                MetricChip("‖v‖", formatNum(v.magnitude()), Modifier.weight(1f))
                MetricChip("u · v", formatNum(dot), Modifier.weight(1f))
                MetricChip(
                    tr(language, "Angle", "Angolo"),
                    when (angle) {
                        is MathResult.Ok -> "${formatNum(angle.value, 0)}°"
                        is MathResult.Err -> "—"
                    },
                    Modifier.weight(1f)
                )
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Vector u (accent) & v (coral)", "Vettore u (accento) e v (corallo)"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                LabeledSlider("uₓ", formatNum(ux.toDouble(), 1), ux, -5f..5f, { ux = it })
                LabeledSlider("uᵧ", formatNum(uy.toDouble(), 1), uy, -5f..5f, { uy = it })
                LabeledSlider("vₓ", formatNum(vx.toDouble(), 1), vx, -5f..5f, { vx = it })
                LabeledSlider("vᵧ", formatNum(vy.toDouble(), 1), vy, -5f..5f, { vy = it })
                Spacer(Modifier.height(6.dp))
                val insight = when {
                    kotlin.math.abs(dot) < 0.15 && u.magnitude() > 0.1 && v.magnitude() > 0.1 ->
                        tr(language, "Perpendicular (orthogonal)! u · v ≈ 0", "Perpendicolari (ortogonali)! u · v ≈ 0")
                    dot > 0 -> tr(language, "Positive dot product → vectors generally point the same side (< 90°).", "Prodotto positivo → puntano circa dalla stessa parte (< 90°).")
                    dot < 0 -> tr(language, "Negative dot product → vectors oppose each other (> 90°).", "Prodotto negativo → direzioni opposte (> 90°).")
                    else -> tr(language, "One vector has zero length.", "Uno dei vettori ha lunghezza zero.")
                }
                Text(insight, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedForgeButton(
                        label = tr(language, "90° preset", "Preset 90°"),
                        onClick = { ux = 2f; uy = 2f; vx = -2f; vy = 2f },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedForgeButton(
                        label = UiStrings.reset(language),
                        onClick = { ux = 3f; uy = 1f; vx = 1f; vy = 3f },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun MatrixAndSystemsLab(
    language: AppLanguage,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var mode by remember { mutableIntStateOf(0) } // 0=multiply/inv, 1=gauss
    var a00 by remember { mutableFloatStateOf(2f) }
    var a01 by remember { mutableFloatStateOf(1f) }
    var a10 by remember { mutableFloatStateOf(1f) }
    var a11 by remember { mutableFloatStateOf(3f) }
    var b0 by remember { mutableFloatStateOf(5f) }
    var b1 by remember { mutableFloatStateOf(5f) }

    val matA = Matrix.from2x2(a00.toDouble(), a01.toDouble(), a10.toDouble(), a11.toDouble())
    val detA = matA.determinant()
    val invA = matA.inverse()
    val matB = Matrix.from2x2(1.0, 2.0, 0.0, 1.0)
    val prod = matA.multiply(matB)
    val systemSol = solveLinearSystemWithSteps(matA, listOf(b0.toDouble(), b1.toDouble()))

    LaunchedEffect(mode, a00, a01, a10, a11, b0, b1) {
        val detVal = (detA as? MathResult.Ok)?.value ?: 0.0
        val solStr = (systemSol as? MathResult.Ok)?.value?.let {
            if (it.solution != null) "x=${formatNum(it.solution[0])}, y=${formatNum(it.solution[1])}" else it.type.name
        } ?: "—"
        onLiveState(
            "mode=${if (mode == 0) "MatrixOps" else "Gauss"}, A=[[$a00,$a01],[$a10,$a11]], b=[$b0,$b1]",
            "det(A)=${formatNum(detVal)}, invertible=${invA is MathResult.Ok}, system=$solStr"
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Matrix Ops", "Operazioni"), mode == 0, { mode = 0 })
                SelectablePill(tr(language, "Gaussian Steps", "Passi Gauss"), mode == 1, { mode = 1 })
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Edit 2×2 Matrix A", "Modifica Matrice A (2×2)"), style = MaterialTheme.typography.titleSmall)
                LabeledSlider("a₁₁", formatNum(a00.toDouble(), 1), a00, -4f..4f, { a00 = it })
                LabeledSlider("a₁₂", formatNum(a01.toDouble(), 1), a01, -4f..4f, { a01 = it })
                LabeledSlider("a₂₁", formatNum(a10.toDouble(), 1), a10, -4f..4f, { a10 = it })
                LabeledSlider("a₂₂", formatNum(a11.toDouble(), 1), a11, -4f..4f, { a11 = it })
                if (mode == 1) {
                    LabeledSlider("b₁", formatNum(b0.toDouble(), 1), b0, -8f..8f, { b0 = it })
                    LabeledSlider("b₂", formatNum(b1.toDouble(), 1), b1, -8f..8f, { b1 = it })
                }
            }
        }
        if (mode == 0) {
            item {
                ForgeCard {
                    val detVal = (detA as? MathResult.Ok)?.value ?: 0.0
                    Text("det(A) = ${formatNum(detVal)}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text(tr(language, "A × [[1,2],[0,1]]:", "A × [[1,2],[0,1]]:"), style = MaterialTheme.typography.labelMedium)
                    if (prod is MathResult.Ok) {
                        val p = prod.value
                        FormulaBlock("[ ${formatNum(p[0,0])}   ${formatNum(p[0,1])} ]\n[ ${formatNum(p[1,0])}   ${formatNum(p[1,1])} ]")
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(tr(language, "Inverse A⁻¹:", "Inversa A⁻¹:"), style = MaterialTheme.typography.labelMedium)
                    when (invA) {
                        is MathResult.Ok -> {
                            val inv = invA.value
                            FormulaBlock("[ ${formatNum(inv[0,0])}   ${formatNum(inv[0,1])} ]\n[ ${formatNum(inv[1,0])}   ${formatNum(inv[1,1])} ]")
                        }
                        is MathResult.Err -> Text(
                            tr(language, "No inverse — matrix is singular (det = 0).", "Nessuna inversa — matrice singolare (det = 0)."),
                            color = ClassColorB,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            item {
                if (systemSol is MathResult.Ok) {
                    val res = systemSol.value
                    ForgeCard(highlighted = true) {
                        val status = when (res.type) {
                            SystemSolutionType.UNIQUE -> trFmt(
                                language,
                                "Unique solution: x = {0}, y = {1}",
                                "Soluzione unica: x = {0}, y = {1}",
                                formatNum(res.solution!![0]),
                                formatNum(res.solution[1])
                            )
                            SystemSolutionType.NO_SOLUTION -> tr(language, "No solution (inconsistent system)", "Nessuna soluzione (sistema impossibile)")
                            SystemSolutionType.INFINITE_SOLUTIONS -> tr(language, "Infinitely many solutions", "Infinite soluzioni")
                        }
                        Text(status, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(10.dp))
                        res.steps.forEachIndexed { idx, step ->
                            Text(
                                "${idx + 1}. ${step.description(language)}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            val m = step.augmentedMatrix
                            FormulaBlock(
                                m.joinToString("\n") { row ->
                                    "[ ${formatNum(row[0])}  ${formatNum(row[1])} | ${formatNum(row[2])} ]"
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransformAndEigenLab(
    language: AppLanguage,
    reducedMotion: Boolean,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var a by remember { mutableFloatStateOf(2f) }
    var b by remember { mutableFloatStateOf(0f) }
    var c by remember { mutableFloatStateOf(0f) }
    var d by remember { mutableFloatStateOf(1f) }
    var showTarget by remember { mutableStateOf(true) }

    val progress by animateFloatAsState(
        targetValue = if (showTarget) 1f else 0f,
        animationSpec = tween(if (reducedMotion) 0 else 650),
        label = "transform_progress"
    )
    val matrix = Matrix.from2x2(a.toDouble(), b.toDouble(), c.toDouble(), d.toDouble())
    val eig = eigen2x2(matrix)

    LaunchedEffect(a, b, c, d, showTarget) {
        val detVal = (matrix.determinant() as? MathResult.Ok)?.value ?: 0.0
        val eigStr = if (eig.hasRealEigenvalues) "${formatNum(eig.lambda1!!)}, ${formatNum(eig.lambda2!!)}" else "complex"
        onLiveState(
            "A=[[$a,$b],[$c,$d]], applied=$showTarget",
            "det(A)=${formatNum(detVal)}, eigenvalues=$eigStr"
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Stretch", "Scala"), a == 2f && b == 0f && c == 0f && d == 1f, { a = 2f; b = 0f; c = 0f; d = 1f; showTarget = true })
                SelectablePill(tr(language, "Shear", "Taglio"), b == 1f && a == 1f && c == 0f, { a = 1f; b = 1f; c = 0f; d = 1f; showTarget = true })
                SelectablePill(tr(language, "Rotate 45°", "Ruota 45°"), kotlin.math.abs(b + 0.71f) < 0.05f, {
                    val r = Math.toRadians(45.0)
                    a = cos(r).toFloat(); b = (-sin(r)).toFloat(); c = sin(r).toFloat(); d = cos(r).toFloat(); showTarget = true
                })
                SelectablePill(tr(language, "Reflect", "Rifletti"), a == -1f && d == 1f, { a = -1f; b = 0f; c = 0f; d = 1f; showTarget = true })
            }
        }
        item {
            MatrixTransformCanvas(
                matrix = matrix,
                progress = progress,
                eigenvectors = eig.vec1 to eig.vec2
            )
        }
        item {
            ForgeCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryForgeButton(
                        label = if (showTarget) tr(language, "Show Identity", "Mostra Identità") else tr(language, "Apply Matrix", "Applica Matrice"),
                        onClick = { showTarget = !showTarget },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                val detVal = (matrix.determinant() as? MathResult.Ok)?.value ?: 0.0
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("det(A) / Area", formatNum(detVal), Modifier.weight(1f))
                    MetricChip(
                        "λ₁, λ₂",
                        if (eig.hasRealEigenvalues) "${formatNum(eig.lambda1!!)}, ${formatNum(eig.lambda2!!)}" else tr(language, "Complex", "Complessi"),
                        Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (eig.hasRealEigenvalues)
                        tr(language, "Dashed amber lines mark eigenvector directions — arrows on them never rotate!", "Le linee ambra tratteggiate sono gli autovettori: non ruotano mai!")
                    else
                        tr(language, "No real eigenvectors (pure rotation turns every single vector off its line).", "Nessun autovettore reale (la rotazione sposta ogni vettore)."),
                    style = MaterialTheme.typography.bodySmall,
                    color = ClassColorC
                )
                Spacer(Modifier.height(6.dp))
                LabeledSlider("a", formatNum(a.toDouble()), a, -2.5f..2.5f, { a = it })
                LabeledSlider("b", formatNum(b.toDouble()), b, -2.5f..2.5f, { b = it })
                LabeledSlider("c", formatNum(c.toDouble()), c, -2.5f..2.5f, { c = it })
                LabeledSlider("d", formatNum(d.toDouble()), d, -2.5f..2.5f, { d = it })
            }
        }
    }
}

@Composable
fun GradientDescentLab(
    language: AppLanguage,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var fn by remember { mutableStateOf(ExploreFunction.STEEP_BOWL) }
    var startX by remember { mutableFloatStateOf(-2.8f) }
    var lr by remember { mutableFloatStateOf(0.18f) }
    var step by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }

    val trace = remember(fn, startX, lr) {
        runGradientDescent1D(fn, startX.toDouble(), lr.toDouble(), 24)
    }

    LaunchedEffect(playing, trace) {
        if (playing) {
            for (s in step until trace.size) {
                step = s
                delay(260L)
            }
            playing = false
        }
    }

    val current = trace.getOrElse(step) { trace.first() }

    LaunchedEffect(fn, startX, lr, step) {
        onLiveState(
            "fn=${fn.label} (${fn.formula}), startX=${formatNum(startX.toDouble(), 1)}, lr=${formatNum(lr.toDouble(), 2)}, step=$step/${trace.size - 1}",
            "x=${formatNum(current.x, 3)}, f(x)=${formatNum(current.fx, 3)}, slope=${formatNum(current.slope, 3)}"
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                ExploreFunction.entries.forEach { item ->
                    SelectablePill(item.label, fn == item, {
                        fn = item; step = 0; playing = false
                    })
                }
            }
        }
        item {
            GradientDescentCanvas(fn = fn, trace = trace, visibleStep = step)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "Step", "Passo"), "$step / ${trace.size - 1}", Modifier.weight(1f))
                MetricChip("x", formatNum(current.x, 2), Modifier.weight(1f))
                MetricChip("f(x)", formatNum(current.fx, 2), Modifier.weight(1f))
                MetricChip("f'(x)", formatNum(current.slope, 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                FormulaBlock("${fn.formula}   |   ${fn.derivativeFormula}")
                Spacer(Modifier.height(8.dp))
                LabeledSlider(tr(language, "Start x", "Partenza x"), formatNum(startX.toDouble(), 1), startX, -3f..3f, { startX = it; step = 0; playing = false })
                LabeledSlider(tr(language, "Learning rate (η)", "Learning rate (η)"), formatNum(lr.toDouble(), 2), lr, 0.02f..0.65f, { lr = it; step = 0; playing = false })
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryForgeButton(
                        label = if (playing) tr(language, "Running…", "In corso…") else tr(language, "Run GD", "Avvia GD"),
                        icon = Icons.Default.PlayArrow,
                        onClick = {
                            if (step >= trace.size - 1) step = 0
                            playing = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedForgeButton(
                        label = tr(language, "Step +1", "Passo +1"),
                        onClick = { playing = false; if (step < trace.size - 1) step++ },
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedForgeButton(
                        label = UiStrings.reset(language),
                        onClick = { playing = false; step = 0 },
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }
    }
}
