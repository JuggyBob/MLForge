package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.GlossaryTerm
import com.example.core.data.LabRoute
import com.example.core.data.allGlossaryTermsExpanded
import com.example.core.data.glossaryRichDetails
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.SelectablePill
import kotlinx.coroutines.launch

private enum class GlossaryFilterMode { ALL, FAVORITES, RECENT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossaryScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMarkViewed: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var filterMode by remember { mutableStateOf(GlossaryFilterMode.ALL) }
    var activeTerm by remember { mutableStateOf<GlossaryTerm?>(null) }

    val favoriteIds = state.favoriteGlossaryIds
    val recentIds = state.recentGlossaryIds

    val categories = remember(lang) {
        allGlossaryTermsExpanded.map { it.category.get(lang) }.distinct().sorted()
    }

    val filtered = remember(query, selectedCategory, filterMode, favoriteIds, recentIds, lang) {
        val q = query.trim().lowercase()
        val base = when (filterMode) {
            GlossaryFilterMode.ALL -> allGlossaryTermsExpanded
            GlossaryFilterMode.FAVORITES -> allGlossaryTermsExpanded.filter { it.id in favoriteIds }
            GlossaryFilterMode.RECENT -> recentIds.mapNotNull { rid -> allGlossaryTermsExpanded.firstOrNull { it.id == rid } }
        }
        base.filter { t ->
            (selectedCategory == null || t.category.get(lang) == selectedCategory) &&
                (q.isEmpty() || t.term.get(lang).lowercase().contains(q) || t.shortDef.get(lang).lowercase().contains(q))
        }.let { list ->
            if (filterMode == GlossaryFilterMode.RECENT) list else list.sortedBy { it.term.get(lang).lowercase() }
        }
    }

    val letters = remember(filtered, lang) {
        filtered.mapNotNull { it.term.get(lang).firstOrNull()?.uppercaseChar() }.distinct().sorted()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = UiStrings.tabGlossary(lang),
            subtitle = trFmt(lang, "{0} searchable ML & math terms", "{0} termini di ML e matematica", allGlossaryTermsExpanded.size),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(tr(lang, "Search glossary terms…", "Cerca nel glossario…")) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = tr(lang, "Clear", "Cancella"))
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("glossary_search_input")
        )

        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            SelectablePill(tr(lang, "All", "Tutti"), filterMode == GlossaryFilterMode.ALL && selectedCategory == null, { filterMode = GlossaryFilterMode.ALL; selectedCategory = null })
            SelectablePill(trFmt(lang, "Favorites ({0})", "Preferiti ({0})", favoriteIds.size), filterMode == GlossaryFilterMode.FAVORITES, { filterMode = GlossaryFilterMode.FAVORITES })
            SelectablePill(tr(lang, "Recent", "Recenti"), filterMode == GlossaryFilterMode.RECENT, { filterMode = GlossaryFilterMode.RECENT })
            categories.forEach { cat ->
                SelectablePill(
                    label = cat,
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat; filterMode = GlossaryFilterMode.ALL }
                )
            }
        }

        if (filterMode != GlossaryFilterMode.RECENT && letters.size > 3) {
            HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp), spacing = 4) {
                letters.forEach { ch ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val idx = filtered.indexOfFirst { it.term.get(lang).startsWith(ch, ignoreCase = true) }
                                if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                            }
                    ) {
                        Text(
                            text = ch.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.SearchOff,
                title = UiStrings.noResults(lang),
                subtitle = UiStrings.tryDifferentSearch(lang),
                actionLabel = UiStrings.reset(lang),
                onAction = { query = ""; selectedCategory = null; filterMode = GlossaryFilterMode.ALL }
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                itemsIndexed(filtered, key = { _, t -> t.id }) { idx, term ->
                    val isFav = term.id in favoriteIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clickable {
                                onMarkViewed(term.id)
                                activeTerm = term
                            }
                            .padding(vertical = 10.dp)
                            .testTag("glossary_item_${term.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(term.term.get(lang), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    term.category.get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                term.shortDef.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(term.id) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = tr(lang, "Toggle favorite", "Preferito"),
                                tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (idx < filtered.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    }
                }
            }
        }
    }

    activeTerm?.let { term ->
        val detail = glossaryRichDetails[term.id]
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeTerm = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 30.dp)
                    .testTag("glossary_detail_sheet"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(term.category.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(term.term.get(lang), style = MaterialTheme.typography.headlineSmall)
                    }
                    IconButton(onClick = { onToggleFavorite(term.id) }) {
                        Icon(
                            if (term.id in favoriteIds) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = tr(lang, "Favorite", "Preferito"),
                            tint = if (term.id in favoriteIds) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { activeTerm = null }) {
                        Icon(Icons.Default.Close, contentDescription = UiStrings.close(lang))
                    }
                }

                Text(term.shortDef.get(lang), style = MaterialTheme.typography.bodyLarge)

                term.formula?.let { f ->
                    FormulaBlock(formula = f)
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr(lang, "Simple Example", "Esempio Semplice"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(term.simpleExample.get(lang), style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (detail != null) {
                    if (detail.formalDef.isNotBlank()) {
                        DetailSection(tr(lang, "Formal Definition", "Definizione Formale"), tr(lang, detail.formalDef))
                    }
                    if (detail.symbols.isNotBlank()) {
                        DetailSection(tr(lang, "Symbols", "Simboli"), detail.symbols)
                    }
                    if (detail.commonMisconception.isNotBlank()) {
                        DetailSection(tr(lang, "Common Misconception", "Errore Comune"), tr(lang, detail.commonMisconception))
                    }
                    if (detail.whyItMatters.isNotBlank()) {
                        DetailSection(tr(lang, "Why It Matters", "Perché Conta"), tr(lang, detail.whyItMatters))
                    }
                    if (detail.mlConnection.isNotBlank()) {
                        DetailSection(tr(lang, "ML Connection", "Connessione ML"), tr(lang, detail.mlConnection))
                    }
                    if (detail.relatedTermIds.isNotEmpty()) {
                        Text(tr(lang, "Related Terms", "Termini Correlati"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                            detail.relatedTermIds.mapNotNull { rid -> allGlossaryTermsExpanded.firstOrNull { it.id == rid } }.forEach { rel ->
                                SelectablePill(
                                    label = rel.term.get(lang),
                                    selected = false,
                                    onClick = {
                                        onMarkViewed(rel.id)
                                        activeTerm = rel
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (detail?.relatedLab != null) {
                        OutlinedForgeButton(
                            label = tr(lang, "Open Lab", "Apri Lab"),
                            icon = Icons.Default.Science,
                            onClick = {
                                activeTerm = null
                                onOpenLab(detail.relatedLab)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedForgeButton(
                        label = tr(lang, "Ask AI Tutor", "Chiedi al Tutor"),
                        icon = Icons.Default.AutoAwesome,
                        onClick = {
                            val t = term
                            activeTerm = null
                            onAskTutor(
                                ActiveScreenContext.GlossaryContext(
                                    term = t.term.get(lang),
                                    definition = t.shortDef.get(lang),
                                    formula = t.formula
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodySmall)
        }
    }
}
