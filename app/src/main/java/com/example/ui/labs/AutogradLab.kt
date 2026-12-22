package com.example.ui.labs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.autograd.AutogradEngine
import com.example.core.autograd.AutogradOp
import com.example.core.autograd.AutogradPresetId
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.components.ForgeCard
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorA
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun AutogradLab(
    language: AppLanguage,
    onReport: (String) -> Unit
) {
    var preset by remember { mutableStateOf(AutogradPresetId.ARITHMETIC) }
    var chainDepth by remember { mutableIntStateOf(4) }
    var chainActivation by remember { mutableStateOf(AutogradOp.SIGMOID) }

    val spec = remember(preset, chainDepth, chainActivation) {
        AutogradEngine.buildSpec(preset, chainDepth, chainActivation)
    }

    val paramValues = remember(spec) {
        mutableStateMapOf<String, Double>().apply {
            spec.params.forEach { put(it.nodeId, it.defaultValue) }
        }
    }

    var forwardStep by remember(spec) { mutableIntStateOf(spec.nodes.size) }
    var backwardStep by remember(spec) { mutableIntStateOf(spec.nodes.size) }
    var isPlaying by remember(spec) { mutableStateOf(false) }
    var selectedNodeId by remember(spec) { mutableStateOf(spec.nodes.lastOrNull()?.id) }

    // Auto-play progression respecting state
    LaunchedEffect(isPlaying, forwardStep, backwardStep, spec) {
        if (!isPlaying) return@LaunchedEffect
        delay(650L)
        if (forwardStep < spec.nodes.size) {
            forwardStep++
        } else if (backwardStep < spec.nodes.size) {
            backwardStep++
        } else {
            isPlaying = false
        }
    }

    val snapshot = remember(spec, paramValues.toMap(), forwardStep, backwardStep) {
        AutogradEngine.evaluate(spec, paramValues.toMap(), forwardStep, backwardStep)
    }

    LaunchedEffect(snapshot.phaseLabel, preset, paramValues.toMap()) {
        val outVal = snapshot.nodesById[spec.targetOutputId]?.value ?: 0.0
        onReport(
            "Preset: ${preset.titleEn}. Phase: ${snapshot.phaseLabel}. " +
                "Output=${AutogradEngine.fmt(outVal)}. Selected=${selectedNodeId}."
        )
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val backwardColor = ClassColorB
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val measurer = rememberTextMeasurer()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                AutogradPresetId.entries.forEach { p ->
                    SelectablePill(
                        label = tr(language, p.titleEn, p.titleIt),
                        selected = preset == p,
                        onClick = { preset = p },
                        testTag = "autograd_preset_${p.name}"
                    )
                }
            }
        }

        if (preset == AutogradPresetId.VANISHING_CHAIN) {
            item {
                ForgeCard {
                    Text(
                        tr(language, "Vanishing Gradient Controls", "Controlli Vanishing Gradient"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(6.dp))
                    HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                        listOf(AutogradOp.SIGMOID, AutogradOp.TANH, AutogradOp.RELU).forEach { act ->
                            SelectablePill(
                                label = act.symbol,
                                selected = chainActivation == act,
                                onClick = { chainActivation = act }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trFmt(language, "Chain Depth: {0} layers", "Profondità: {0} strati", chainDepth), style = MaterialTheme.typography.labelMedium)
                        Text(
                            trFmt(language, "w₁ grad: {0}", "grad w₁: {0}", AutogradEngine.fmt(snapshot.nodesById["w1"]?.grad ?: 0.0)),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (abs(snapshot.nodesById["w1"]?.grad ?: 0.0) < 0.01) ClassColorB else SemanticSuccess
                        )
                    }
                    Slider(
                        value = chainDepth.toFloat(),
                        onValueChange = { chainDepth = it.toInt().coerceIn(2, 6) },
                        valueRange = 2f..6f,
                        steps = 3
                    )
                }
            }
        }

        item {
            ForgeCard {
                Text(
                    tr(language, spec.descriptionEn, spec.descriptionIt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val localizedPhaseLabel = when {
                        snapshot.forwardStep == 0 -> tr(language, "Ready · Press Step Forward", "Pronto · Premi Passo Avanti")
                        snapshot.forwardStep < snapshot.forwardOrder.size -> trFmt(language, "Forward Pass ({0} / {1})", "Passo Avanti ({0} / {1})", snapshot.forwardStep, snapshot.forwardOrder.size)
                        snapshot.backwardStep == 0 -> tr(language, "Forward Complete · Step Backward for Gradients", "Avanti Completo · Fai Passo Indietro per i Gradienti")
                        snapshot.backwardStep < snapshot.backwardOrder.size -> trFmt(language, "Backward Pass ({0} / {1})", "Passo Indietro ({0} / {1})", snapshot.backwardStep, snapshot.backwardOrder.size)
                        else -> tr(language, "Full Forward + Backward Pass Complete", "Avanti + Indietro Completi")
                    }
                    Text(
                        localizedPhaseLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetricChip(
                            label = tr(language, "Fwd", "Avanti"),
                            value = "${snapshot.forwardStep}/${snapshot.totalNodes}"
                        )
                        MetricChip(
                            label = tr(language, "Bwd", "Indietro"),
                            value = "${snapshot.backwardStep}/${snapshot.totalNodes}"
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                // Interactive DAG Canvas
                var canvasSize by remember { mutableStateOf(Size.Zero) }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = surfaceVariantColor.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(spec, canvasSize) {
                                detectTapGestures { tap ->
                                    if (canvasSize.width <= 0f || canvasSize.height <= 0f) return@detectTapGestures
                                    val padX = 36f
                                    val padY = 30f
                                    val w = (canvasSize.width - 2 * padX).coerceAtLeast(1f)
                                    val h = (canvasSize.height - 2 * padY).coerceAtLeast(1f)
                                    val nearest = spec.nodes.minByOrNull { node ->
                                        val cx = padX + node.xNorm * w
                                        val cy = padY + node.yNorm * h
                                        hypot(tap.x - cx, tap.y - cy)
                                    }
                                    if (nearest != null) {
                                        val cx = padX + nearest.xNorm * w
                                        val cy = padY + nearest.yNorm * h
                                        if (hypot(tap.x - cx, tap.y - cy) <= 78f) {
                                            selectedNodeId = nearest.id
                                        }
                                    }
                                }
                            }
                    ) {
                        canvasSize = size
                        val padX = 36.dp.toPx()
                        val padY = 28.dp.toPx()
                        val usableW = (size.width - 2 * padX).coerceAtLeast(1f)
                        val usableH = (size.height - 2 * padY).coerceAtLeast(1f)

                        fun nodeCenter(id: String): Offset {
                            val d = spec.nodes.first { it.id == id }
                            return Offset(padX + d.xNorm * usableW, padY + d.yNorm * usableH)
                        }

                        // Draw edges (forward flow line + backward gradient dot/arrow)
                        spec.nodes.forEach { consumer ->
                            val end = nodeCenter(consumer.id)
                            val consumerRuntime = snapshot.nodesById[consumer.id]
                            consumer.inputs.forEach { srcId ->
                                val start = nodeCenter(srcId)
                                val activeFwd = consumerRuntime?.forwardComputed == true
                                val activeBwd = consumerRuntime?.backwardComputed == true

                                val edgeColor = when {
                                    activeBwd -> backwardColor.copy(alpha = 0.85f)
                                    activeFwd -> primaryColor.copy(alpha = 0.75f)
                                    else -> outlineColor.copy(alpha = 0.45f)
                                }
                                drawLine(
                                    color = edgeColor,
                                    start = start,
                                    end = end,
                                    strokeWidth = if (activeBwd || activeFwd) 2.5.dp.toPx() else 1.4.dp.toPx()
                                )
                                // Small arrowhead near consumer or source depending on phase
                                val angle = if (activeBwd) {
                                    atan2(start.y - end.y, start.x - end.x)
                                } else {
                                    atan2(end.y - start.y, end.x - start.x)
                                }
                                val tip = if (activeBwd) {
                                    Offset(
                                        (start.x + end.x) * 0.5f + cos(angle) * 10f,
                                        (start.y + end.y) * 0.5f + sin(angle) * 10f
                                    )
                                } else {
                                    Offset(
                                        (start.x + end.x) * 0.5f + cos(angle) * 10f,
                                        (start.y + end.y) * 0.5f + sin(angle) * 10f
                                    )
                                }
                                val arrowLen = 7.dp.toPx()
                                val path = Path().apply {
                                    moveTo(tip.x, tip.y)
                                    lineTo(tip.x - arrowLen * cos(angle - 0.5f), tip.y - arrowLen * sin(angle - 0.5f))
                                    lineTo(tip.x - arrowLen * cos(angle + 0.5f), tip.y - arrowLen * sin(angle + 0.5f))
                                    close()
                                }
                                drawPath(path, edgeColor)
                            }
                        }

                        // Draw nodes
                        val boxW = if (spec.nodes.size > 9) 56.dp.toPx() else 66.dp.toPx()
                        val boxH = if (spec.nodes.size > 9) 34.dp.toPx() else 38.dp.toPx()

                        spec.nodes.forEach { def ->
                            val rt = snapshot.nodesById[def.id] ?: return@forEach
                            val center = nodeCenter(def.id)
                            val topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f)
                            val isSelected = selectedNodeId == def.id
                            val isActiveStep = snapshot.activeNodeId == def.id

                            val borderCol = when {
                                isSelected -> SemanticWarning
                                isActiveStep && rt.backwardComputed -> backwardColor
                                rt.backwardComputed -> backwardColor.copy(alpha = 0.7f)
                                rt.forwardComputed -> primaryColor
                                else -> outlineColor
                            }
                            val fillCol = when {
                                def.op == AutogradOp.RELU && rt.forwardComputed && rt.value <= 0.0 ->
                                    Color(0xFFEF4444).copy(alpha = 0.14f)
                                isSelected -> primaryColor.copy(alpha = 0.14f)
                                else -> surfaceColor
                            }

                            drawRoundRect(
                                color = fillCol,
                                topLeft = topLeft,
                                size = Size(boxW, boxH),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            )
                            drawRoundRect(
                                color = borderCol,
                                topLeft = topLeft,
                                size = Size(boxW, boxH),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                style = Stroke(width = if (isSelected || isActiveStep) 2.2.dp.toPx() else 1.2.dp.toPx())
                            )

                            val valText = if (rt.forwardComputed) AutogradEngine.fmt(rt.value) else "?"
                            val gradText = if (rt.backwardComputed) "∂${AutogradEngine.fmt(rt.grad)}" else ""
                            drawNodeLabels(
                                measurer = measurer,
                                topLeft = topLeft,
                                boxW = boxW,
                                boxH = boxH,
                                title = def.label,
                                valueLine = valText,
                                gradLine = gradText,
                                onSurface = onSurfaceColor,
                                fwdColor = primaryColor,
                                bwdColor = backwardColor
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                // Execution Stepper Bar (48.dp touch targets!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isPlaying = false; forwardStep = 0; backwardStep = 0 },
                        modifier = Modifier.testTag("autograd_reset")
                    ) {
                        Icon(Icons.Default.Refresh, tr(language, "Reset", "Reset"))
                    }
                    IconButton(
                        onClick = {
                            isPlaying = false
                            if (backwardStep > 0) {
                                backwardStep--
                            } else if (forwardStep > 0) {
                                forwardStep--
                            }
                        },
                        modifier = Modifier.testTag("autograd_step_back_undo")
                    ) {
                        Icon(Icons.Default.FastRewind, tr(language, "Undo Step", "Indietro"))
                    }
                    Surface(
                        onClick = {
                            if (snapshot.isBackwardDone) {
                                forwardStep = 0; backwardStep = 0; isPlaying = true
                            } else {
                                isPlaying = !isPlaying
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = primaryColor,
                        modifier = Modifier.testTag("autograd_play_pause")
                    ) {
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = tr(language, "Play / Pause", "Play / Pausa"),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    OutlinedForgeButton(
                        label = tr(language, "+Fwd", "+Avanti"),
                        onClick = {
                            isPlaying = false
                            if (forwardStep < spec.nodes.size) forwardStep++
                        },
                        enabled = forwardStep < spec.nodes.size,
                        testTag = "autograd_step_fwd"
                    )
                    OutlinedForgeButton(
                        label = tr(language, "+Bwd", "+Grad"),
                        onClick = {
                            isPlaying = false
                            forwardStep = spec.nodes.size
                            if (backwardStep < spec.nodes.size) backwardStep++
                        },
                        enabled = backwardStep < spec.nodes.size,
                        testTag = "autograd_step_bwd"
                    )
                }
            }
        }

        // Inspector Card for tapped node
        val inspected = selectedNodeId?.let { snapshot.nodesById[it] }
        if (inspected != null) {
            item {
                val numericCheck = if (inspected.def.op == AutogradOp.PARAM || inspected.def.op == AutogradOp.INPUT) {
                    AutogradEngine.finiteDifferenceGrad(spec, paramValues.toMap(), inspected.def.id)
                } else null
                ForgeCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${tr(language, "Node Inspector", "Ispettore Nodo")}: ${inspected.def.label}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                inspected.def.op.symbol,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricChip(
                            label = tr(language, "Forward", "Forward"),
                            value = if (inspected.forwardComputed) AutogradEngine.fmt(inspected.value) else "?",
                            modifier = Modifier.weight(1f)
                        )
                        MetricChip(
                            label = tr(language, "Grad ∂L/∂node", "Grad ∂L/∂nodo"),
                            value = if (inspected.backwardComputed) AutogradEngine.fmt(inspected.grad) else "?",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    val localizedChainNote = when {
                        !inspected.backwardComputed -> trFmt(
                            language,
                            "Value = {0}. Step backward to compute ∂Out/∂{1}.",
                            "Valore = {0}. Fai un passo indietro per calcolare ∂Out/∂{1}.",
                            AutogradEngine.fmt(inspected.value),
                            inspected.def.label
                        )
                        inspected.def.op == AutogradOp.INPUT || inspected.def.op == AutogradOp.PARAM -> trFmt(
                            language,
                            "Accumulated upstream gradient ∂Out/∂{0} = {1} (sum of incoming paths).",
                            "Gradiente accumulato a monte ∂Out/∂{0} = {1} (somma dei rami in ingresso).",
                            inspected.def.label,
                            AutogradEngine.fmt(inspected.grad)
                        )
                        else -> {
                            val pieces = inspected.edgeDerivsToInputs.joinToString(" | ") {
                                "${it.fromLabel}: ${it.ruleText} → ${AutogradEngine.fmt(it.outgoingContrib)}"
                            }
                            trFmt(
                                language,
                                "Node value = {0}, incoming ∂ = {1}. Propagates: {2}",
                                "Valore nodo = {0}, ∂ in ingresso = {1}. Propaga: {2}",
                                AutogradEngine.fmt(inspected.value),
                                AutogradEngine.fmt(inspected.grad),
                                pieces
                            )
                        }
                    }
                    Text(localizedChainNote, style = MaterialTheme.typography.bodySmall)
                    if (numericCheck != null && inspected.backwardComputed) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            trFmt(
                                language,
                                "Finite-diff numerical check: {0} (diff {1})",
                                "Verifica numerica differenze finite: {0} (diff {1})",
                                AutogradEngine.fmt(numericCheck),
                                AutogradEngine.fmt(abs(numericCheck - inspected.grad))
                            ),
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = SemanticSuccess
                        )
                    }
                }
            }
        }

        // Tunable parameter sliders
        item {
            ForgeCard {
                Text(
                    tr(language, "Tune Inputs & Weights Live", "Regola Input e Pesi dal Vivo"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(6.dp))
                spec.params.forEach { p ->
                    val current = (paramValues[p.nodeId] ?: p.defaultValue).toFloat()
                    var sliderVal by remember(p.nodeId, preset) { mutableFloatStateOf(current) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(p.label, style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMonoFontFamily)
                        Text(
                            AutogradEngine.fmt(sliderVal.toDouble()),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = primaryColor
                        )
                    }
                    Slider(
                        value = sliderVal,
                        onValueChange = {
                            sliderVal = it
                            paramValues[p.nodeId] = it.toDouble()
                        },
                        valueRange = p.minValue.toFloat()..p.maxValue.toFloat()
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNodeLabels(
    measurer: TextMeasurer,
    topLeft: Offset,
    boxW: Float,
    boxH: Float,
    title: String,
    valueLine: String,
    gradLine: String,
    onSurface: Color,
    fwdColor: Color,
    bwdColor: Color
) {
    val labelRes = measurer.measure(
        title.take(10),
        style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = onSurface)
    )
    drawText(
        labelRes,
        topLeft = Offset(topLeft.x + (boxW - labelRes.size.width) / 2f, topLeft.y + 3.dp.toPx())
    )
    val valRes = measurer.measure(
        valueLine,
        style = TextStyle(fontSize = 9.sp, fontFamily = JetBrainsMonoFontFamily, color = fwdColor)
    )
    val bottomY = topLeft.y + boxH - valRes.size.height - 3.dp.toPx()
    if (gradLine.isBlank()) {
        drawText(valRes, topLeft = Offset(topLeft.x + (boxW - valRes.size.width) / 2f, bottomY))
    } else {
        val gradRes = measurer.measure(
            gradLine,
            style = TextStyle(fontSize = 8.5.sp, fontFamily = JetBrainsMonoFontFamily, color = bwdColor)
        )
        drawText(valRes, topLeft = Offset(topLeft.x + 4.dp.toPx(), bottomY))
        drawText(gradRes, topLeft = Offset(topLeft.x + boxW - gradRes.size.width - 4.dp.toPx(), bottomY))
    }
}
