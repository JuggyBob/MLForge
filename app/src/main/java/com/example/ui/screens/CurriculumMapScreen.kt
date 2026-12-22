package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.core.data.CurriculumNode
import com.example.core.data.LabRoute
import com.example.core.data.MapNodeStatus
import com.example.core.data.PrerequisiteGraph
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurriculumMapScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val density = LocalDensity.current

    val weakLessonIds = remember(state.conceptMastery) {
        state.conceptMastery.filter { it.attemptsCount >= 2 && it.score < 0.6f }.map { it.topicId }.toSet()
    }

    val graph = remember(lang, state.completedLessonIds, weakLessonIds, state.generatedLessons) {
        PrerequisiteGraph.build(
            languageCode = lang.code,
            completedLessonIds = state.completedLessonIds,
            weakLessonIds = weakLessonIds,
            aiLessons = state.generatedLessons
        )
    }

    var statusFilter by remember { mutableStateOf<MapNodeStatus?>(null) }
    var search by remember { mutableStateOf("") }
    var selectedNode by remember { mutableStateOf<CurriculumNode?>(null) }
    var scale by remember { mutableFloatStateOf(0.85f) }
    var panX by remember { mutableFloatStateOf(24f) }
    var panY by remember { mutableFloatStateOf(24f) }

    val nodeWidthDp = 168.dp
    val nodeHeightDp = 64.dp
    val colSpacingDp = 216.dp
    val rowSpacingDp = 82.dp
    val stageHeaderHeightDp = 56.dp

    val nodeMap = remember(graph) { graph.nodes.associateBy { it.id } }
    val matchingIds = remember(graph, statusFilter, search) {
        val q = search.trim().lowercase()
        graph.nodes.filter { n ->
            (statusFilter == null || n.status == statusFilter) &&
                (q.isEmpty() || n.title.lowercase().contains(q) || n.moduleTitle.lowercase().contains(q))
        }.map { it.id }.toSet()
    }

    val completedCount = graph.nodes.count { it.status == MapNodeStatus.COMPLETED }
    val totalCount = graph.nodes.size.coerceAtLeast(1)

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "Curriculum Map", "Mappa del Percorso"),
            subtitle = trFmt(lang, "{0}/{1} completed · Pinch to zoom, drag to pan", "{0}/{1} completate · Zoom e trascina", completedCount, graph.nodes.size),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick,
            actions = {
                IconButton(onClick = { scale = 0.85f; panX = 24f; panY = 24f }) {
                    Icon(Icons.Default.CenterFocusStrong, contentDescription = tr(lang, "Reset view", "Ripristina vista"))
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ForgeProgressBar(progress = completedCount.toFloat() / totalCount.toFloat(), heightDp = 6, color = SemanticSuccess)
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(tr(lang, "Find a lesson or stage…", "Trova una lezione o fase…")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("map_search_input")
            )
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                SelectablePill(tr(lang, "All", "Tutte"), statusFilter == null, { statusFilter = null })
                SelectablePill(tr(lang, "Available", "Disponibili"), statusFilter == MapNodeStatus.AVAILABLE, { statusFilter = MapNodeStatus.AVAILABLE })
                SelectablePill(tr(lang, "Completed", "Completate"), statusFilter == MapNodeStatus.COMPLETED, { statusFilter = MapNodeStatus.COMPLETED })
                SelectablePill(tr(lang, "Locked", "Bloccate"), statusFilter == MapNodeStatus.LOCKED, { statusFilter = MapNodeStatus.LOCKED })
                SelectablePill(tr(lang, "Review", "Ripasso"), statusFilter == MapNodeStatus.NEEDS_REVIEW, { statusFilter = MapNodeStatus.NEEDS_REVIEW })
            }
        }

        // Interactive Pan/Zoom Graph Canvas
        val edgeColor = MaterialTheme.colorScheme.outlineVariant
        val completedEdgeColor = SemanticSuccess.copy(alpha = 0.65f)
        val nwPx = with(density) { nodeWidthDp.toPx() }
        val nhPx = with(density) { nodeHeightDp.toPx() }
        val colPx = with(density) { colSpacingDp.toPx() }
        val rowPx = with(density) { rowSpacingDp.toPx() }
        val headerTopPx = with(density) { stageHeaderHeightDp.toPx() }
        val headerPadPx = with(density) { 4.dp.roundToPx() }
        val maxTier = remember(graph) { graph.nodes.maxOfOrNull { it.tier } ?: 0 }
        val maxLane = remember(graph) { graph.nodes.maxOfOrNull { it.lane } ?: 0 }
        val canvasWidthDp = maxOf(3400f, colSpacingDp.value * (maxTier + 1) + nodeWidthDp.value + 48f).dp
        val canvasHeightDp = maxOf(1600f, stageHeaderHeightDp.value + rowSpacingDp.value * (maxLane + 1) + nodeHeightDp.value + 48f).dp

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(0.45f, 1.8f)
                        scale = newScale
                        panX += pan.x
                        panY += pan.y
                    }
                }
                .testTag("curriculum_map_canvas")
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = panX
                        translationY = panY
                    }
            ) {
                Canvas(modifier = Modifier.size(canvasWidthDp, canvasHeightDp)) {
                    for (edge in graph.edges) {
                        val a = nodeMap[edge.fromId] ?: continue
                        val b = nodeMap[edge.toId] ?: continue
                        val ax = a.tier * colPx + nwPx
                        val ay = headerTopPx + a.lane * rowPx + nhPx / 2f
                        val bx = b.tier * colPx
                        val by = headerTopPx + b.lane * rowPx + nhPx / 2f
                        val midX = (ax + bx) / 2f
                        val path = Path().apply {
                            moveTo(ax, ay)
                            cubicTo(midX, ay, midX, by, bx, by)
                        }
                        val col = if (a.status == MapNodeStatus.COMPLETED) completedEdgeColor else edgeColor
                        drawPath(path, color = col, style = Stroke(width = 3.2f))
                    }
                }

                // Stage column headers
                val stageHeaders = remember(graph) {
                    graph.nodes.groupBy { it.tier }.mapValues { it.value.first() }
                }
                stageHeaders.forEach { (tier, firstNode) ->
                    val x = (tier * colPx).roundToInt()
                    val headerTag = if (firstNode.isAiGenerated) "map_stage_header_ai" else "map_stage_header_${firstNode.stageNumber}"
                    Surface(
                        modifier = Modifier
                            .offset { IntOffset(x, headerPadPx) }
                            .width(nodeWidthDp)
                            .testTag(headerTag),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = if (firstNode.isAiGenerated) tr(lang, "AI Custom", "IA Locale")
                            else "${tr(lang, "Stage", "Fase")} ${firstNode.stageNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Node cards
                graph.nodes.forEach { node ->
                    val isMatched = node.id in matchingIds
                    val (accentColor, iconVec) = when (node.status) {
                        MapNodeStatus.COMPLETED -> SemanticSuccess to Icons.Default.CheckCircle
                        MapNodeStatus.AVAILABLE -> MaterialTheme.colorScheme.primary to Icons.Default.PlayArrow
                        MapNodeStatus.NEEDS_REVIEW -> ClassColorB to Icons.Default.Warning
                        MapNodeStatus.LOCKED -> MaterialTheme.colorScheme.outline to Icons.Default.Lock
                    }
                    val x = (node.tier * colPx).roundToInt()
                    val y = (headerTopPx + node.lane * rowPx).roundToInt()

                    Surface(
                        modifier = Modifier
                            .offset { IntOffset(x, y) }
                            .width(nodeWidthDp)
                            .height(nodeHeightDp)
                            .graphicsLayer { alpha = if (isMatched) 1f else 0.25f }
                            .clickable { selectedNode = node }
                            .testTag("map_node_${node.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (node.status == MapNodeStatus.COMPLETED) SemanticSuccess.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (node.status == MapNodeStatus.AVAILABLE) 1.6.dp else 1.dp,
                            color = accentColor.copy(alpha = 0.65f)
                        ),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(iconVec, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = node.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (node.isAiGenerated) {
                                    Text("AI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedNode?.let { node ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedNode = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .testTag("map_node_inspector"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${node.moduleTitle} · ${node.difficulty.label.get(lang)}" +
                                if (node.isAiGenerated) " · AI" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(node.title, style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = { selectedNode = null }) {
                        Icon(Icons.Default.Close, contentDescription = UiStrings.close(lang))
                    }
                }

                if (node.prerequisites.isNotEmpty()) {
                    Text(tr(lang, "Prerequisites", "Prerequisiti"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                        node.prerequisites.mapNotNull { nodeMap[it] }.forEach { pre ->
                            SelectablePill(
                                label = (if (pre.status == MapNodeStatus.COMPLETED) "✓ " else "") + pre.title,
                                selected = pre.status == MapNodeStatus.COMPLETED,
                                onClick = { selectedNode = pre }
                            )
                        }
                    }
                }

                if (node.unlocks.isNotEmpty()) {
                    Text(tr(lang, "Unlocks", "Sblocca"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                        node.unlocks.mapNotNull { nodeMap[it] }.take(5).forEach { nxt ->
                            SelectablePill(
                                label = nxt.title,
                                selected = false,
                                onClick = { selectedNode = nxt }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryForgeButton(
                        label = tr(lang, "Open Lesson", "Apri Lezione"),
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = {
                            val id = node.id
                            selectedNode = null
                            onOpenLesson(id)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (node.linkedLab != null) {
                        OutlinedForgeButton(
                            label = tr(lang, "Open Lab", "Apri Lab"),
                            icon = Icons.Default.Science,
                            onClick = {
                                val lab = node.linkedLab
                                selectedNode = null
                                onOpenLab(lab)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
