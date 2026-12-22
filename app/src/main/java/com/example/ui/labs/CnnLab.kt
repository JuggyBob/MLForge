package com.example.ui.labs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.KernelPreset
import com.example.core.math.ModernAIEngine
import com.example.core.math.PoolingMode
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MetricChip
import com.example.ui.components.SelectablePill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticError
import kotlin.math.abs

@Composable
fun CnnLab(language: AppLanguage) {
    var tab by remember { mutableIntStateOf(0) } // 0=Conv, 1=Pool, 2=Architecture
    var imageName by remember { mutableStateOf("Cross") }
    var grid by remember(imageName) {
        mutableStateOf(ModernAIEngine.sampleImages[imageName] ?: ModernAIEngine.sampleImages.values.first())
    }
    var preset by remember { mutableStateOf(KernelPreset.EDGE_H) }
    var stride by remember { mutableIntStateOf(1) }
    var padding by remember { mutableIntStateOf(0) }
    var selectedCell by remember { mutableStateOf(0 to 0) }
    var poolMode by remember { mutableStateOf(PoolingMode.MAX) }
    var inputSize by remember { mutableIntStateOf(32) }
    var conv1Filters by remember { mutableIntStateOf(8) }
    var conv2Filters by remember { mutableIntStateOf(16) }

    val convResult = remember(grid, preset, stride, padding) {
        ModernAIEngine.conv2d(grid, preset.kernel, stride, padding)
    }
    val safeSelR = selectedCell.first.coerceIn(0, (convResult.outH - 1).coerceAtLeast(0))
    val safeSelC = selectedCell.second.coerceIn(0, (convResult.outW - 1).coerceAtLeast(0))
    val trace = remember(convResult, preset, safeSelR, safeSelC, stride) {
        if (convResult.outH > 0 && convResult.outW > 0) {
            ModernAIEngine.traceConvCell(convResult.paddedInput, preset.kernel, safeSelR, safeSelC, stride)
        } else null
    }
    val pooled = remember(convResult, poolMode) {
        ModernAIEngine.pool2d(convResult.featureMap, poolSize = 2, stride = 2, mode = poolMode)
    }
    val shapes = remember(inputSize, conv1Filters, conv2Filters, stride, padding) {
        ModernAIEngine.traceCnnArchitecture(inputSize, inputSize, 3, conv1Filters, 3, stride, padding, 2, conv2Filters, 10)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            SelectablePill(tr(language, "Convolution", "Convoluzione"), tab == 0, { tab = 0 })
            SelectablePill(tr(language, "Pooling", "Pooling"), tab == 1, { tab = 1 })
            SelectablePill(tr(language, "CNN Shapes", "Dimensioni CNN"), tab == 2, { tab = 2 })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tab == 0) {
                item {
                    FormulaBlock("O = \\left\\lfloor \\frac{W - K + 2P}{S} \\right\\rfloor + 1")
                }
                item {
                    ForgeCard {
                        Text(tr(language, "Input 6×6 image (tap pixels to toggle)", "Immagine 6×6 (tocca i pixel)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            ModernAIEngine.sampleImages.keys.forEach { name ->
                                SelectablePill(name, imageName == name, { imageName = name })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        PixelMatrixGrid(
                            matrix = grid,
                            maxAbs = 1.0,
                            onCellTap = { r, c ->
                                grid = grid.mapIndexed { ri, row ->
                                    row.mapIndexed { ci, v -> if (ri == r && ci == c) (if (v > 0.5) 0.0 else 1.0) else v }
                                }
                            }
                        )
                    }
                }
                item {
                    ForgeCard {
                        Text(tr(language, "Kernel (3×3 filter)", "Kernel (filtro 3×3)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            KernelPreset.entries.forEach { kp ->
                                SelectablePill(tr(language, kp.labelEn, kp.labelIt), preset == kp, { preset = kp })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f)) {
                                LabeledSlider(tr(language, "Stride (S)", "Stride (S)"), "$stride", stride.toFloat(), 1f..2f, { stride = it.toInt() }, steps = 0)
                            }
                            Column(Modifier.weight(1f)) {
                                LabeledSlider(tr(language, "Padding (P)", "Padding (P)"), "$padding", padding.toFloat(), 0f..1f, { padding = it.toInt() }, steps = 0)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip(tr(language, "Padded", "Con pad"), "${convResult.paddedInput.size}×${convResult.paddedInput.firstOrNull()?.size ?: 0}")
                            MetricChip(tr(language, "Output", "Output"), "${convResult.outH}×${convResult.outW}")
                        }
                    }
                }
                item {
                    ForgeCard {
                        Text(tr(language, "Output feature map (tap a cell to inspect)", "Feature map (tocca una cella)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        val maxAbs = convResult.featureMap.flatten().maxOfOrNull { abs(it) }?.coerceAtLeast(0.5) ?: 1.0
                        PixelMatrixGrid(
                            matrix = convResult.featureMap,
                            maxAbs = maxAbs,
                            selected = safeSelR to safeSelC,
                            onCellTap = { r, c -> selectedCell = r to c }
                        )
                        trace?.let { t ->
                            Spacer(Modifier.height(10.dp))
                            Text(
                                trFmt(
                                    language,
                                    "Cell ({0}, {1}) multiply-accumulate sum = {2}",
                                    "Cella ({0}, {1}) somma prodotti = {2}",
                                    t.outRow,
                                    t.outCol,
                                    "%.2f".format(t.sum)
                                ),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                t.products.joinToString("\n") { row -> row.joinToString("  ") { "%5.2f".format(it) } },
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (tab == 1) {
                item {
                    ForgeCard {
                        Text(tr(language, "Pooling mode (2×2 window, stride 2)", "Modalità pooling (finestra 2×2, stride 2)"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            SelectablePill(tr(language, "Max Pooling", "Max Pooling"), poolMode == PoolingMode.MAX, { poolMode = PoolingMode.MAX })
                            SelectablePill(tr(language, "Average Pooling", "Average Pooling"), poolMode == PoolingMode.AVG, { poolMode = PoolingMode.AVG })
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(trFmt(language, "Source feature map ({0}×{1})", "Feature map sorgente ({0}×{1})", convResult.outH, convResult.outW), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(4.dp))
                        val maxAbs = convResult.featureMap.flatten().maxOfOrNull { abs(it) }?.coerceAtLeast(0.5) ?: 1.0
                        PixelMatrixGrid(convResult.featureMap, maxAbs, onCellTap = null)
                        Spacer(Modifier.height(12.dp))
                        Text(trFmt(language, "Pooled output ({0}×{1})", "Output dopo pooling ({0}×{1})", pooled.size, pooled.firstOrNull()?.size ?: 0), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        if (pooled.isNotEmpty()) {
                            PixelMatrixGrid(pooled, maxAbs, onCellTap = null)
                        } else {
                            Text(tr(language, "Increase padding or lower stride so feature map is at least 2×2.", "Aumenta il padding o riduci lo stride."), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                item {
                    ForgeCard {
                        Text(tr(language, "CNN Tensor Dimension Tracer", "Tracciatore Dimensioni Tensori CNN"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        LabeledSlider(tr(language, "Input size", "Dimensione input"), "${inputSize}×${inputSize}×3", inputSize.toFloat(), 16f..64f, { inputSize = (it / 8).toInt() * 8 })
                        LabeledSlider(tr(language, "Conv1 filters", "Filtri Conv1"), "$conv1Filters", conv1Filters.toFloat(), 4f..32f, { conv1Filters = it.toInt() })
                        LabeledSlider(tr(language, "Conv2 filters", "Filtri Conv2"), "$conv2Filters", conv2Filters.toFloat(), 8f..64f, { conv2Filters = it.toInt() })
                        Spacer(Modifier.height(10.dp))
                        shapes.forEach { layer ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(layer.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(
                                    "${layer.h}×${layer.w}×${layer.c}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "${layer.params} p",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val total = shapes.sumOf { it.params }
                        MetricChip(tr(language, "Total trainable params", "Parametri totali"), "$total")
                    }
                }
            }
        }
    }
}

@Composable
private fun PixelMatrixGrid(
    matrix: List<List<Double>>,
    maxAbs: Double,
    selected: Pair<Int, Int>? = null,
    onCellTap: ((Int, Int) -> Unit)?
) {
    val primary = MaterialTheme.colorScheme.primary
    val negColor = SemanticError
    val surface = MaterialTheme.colorScheme.surfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        matrix.forEachIndexed { r, row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                row.forEachIndexed { c, value ->
                    val norm = (value / maxAbs).toFloat().coerceIn(-1f, 1f)
                    val cellColor = when {
                        norm > 0f -> primary.copy(alpha = (0.14f + 0.86f * norm).coerceIn(0f, 1f))
                        norm < 0f -> negColor.copy(alpha = (0.14f + 0.86f * (-norm)).coerceIn(0f, 1f))
                        else -> surface.copy(alpha = 0.55f)
                    }
                    val isSel = selected == (r to c)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .then(if (onCellTap != null) Modifier.clickable { onCellTap(r, c) } else Modifier),
                        shape = RoundedCornerShape(6.dp),
                        color = cellColor,
                        border = BorderStroke(if (isSel) 2.5.dp else 0.5.dp, if (isSel) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "%.1f".format(value),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (abs(norm) > 0.55f) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
