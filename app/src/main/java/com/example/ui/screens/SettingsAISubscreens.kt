package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.AIModelInfo
import com.example.core.ai.AIPermissions
import com.example.core.ai.AIProviderType
import com.example.core.ai.ApiKeyVault
import com.example.core.ai.CapabilityState
import com.example.core.ai.CustomEndpointConfig
import com.example.core.ai.LearningProfile
import com.example.core.ai.ModelCapabilityRegistry
import com.example.core.ai.ModelLifecycle
import com.example.core.ai.ModelRole
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeWavyLoadingBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.components.SquareNumberTile
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ModelFilterPill { ALL, RECOMMENDED, VISION, FAST }

@OptIn(ExperimentalMaterial3Api::class)
fun LazyListScope.aiProvidersSubscreen(
    state: AppUiState,
    keyVault: ApiKeyVault?,
    onSelectProvider: (AIProviderType, String) -> Unit,
    onSaveCustomEndpoint: (CustomEndpointConfig) -> Unit,
    onTestConnection: suspend (AIProviderType, String, String, String) -> Result<String>,
    onFetchModels: suspend (AIProviderType, String, String) -> Result<List<AIModelInfo>>
) {
    item {
        val lang = state.prefs.language
        val scope = rememberCoroutineScope()
        var selectedProv by remember(state.prefs.activeProvider) { mutableStateOf(state.prefs.activeProvider) }
        var keyDraft by remember(selectedProv) { mutableStateOf("") }
        var modelDraft by remember(selectedProv, state.prefs.activeModelId, state.prefs.customEndpoint.modelId) {
            mutableStateOf(
                when {
                    selectedProv == AIProviderType.CUSTOM_OPENAI && state.prefs.customEndpoint.modelId.isNotBlank() -> state.prefs.customEndpoint.modelId
                    selectedProv == state.prefs.activeProvider -> state.prefs.activeModelId
                    else -> selectedProv.defaultModel
                }
            )
        }
        var customUrl by remember(state.prefs.customEndpoint.baseUrl) { mutableStateOf(state.prefs.customEndpoint.baseUrl) }
        var customName by remember(state.prefs.customEndpoint.displayName) { mutableStateOf(state.prefs.customEndpoint.displayName) }
        var customHeaderName by remember(state.prefs.customEndpoint.extraHeaderName) { mutableStateOf(state.prefs.customEndpoint.extraHeaderName) }
        var customHeaderValue by remember(state.prefs.customEndpoint.extraHeaderValue) { mutableStateOf(state.prefs.customEndpoint.extraHeaderValue) }
        var allowHttp by remember(state.prefs.customEndpoint.allowInsecureHttp) { mutableStateOf(state.prefs.customEndpoint.allowInsecureHttp) }
        var keyRevision by remember { mutableStateOf(0) }
        var statusMsg by remember { mutableStateOf<String?>(null) }
        var statusIsError by remember { mutableStateOf(false) }
        var testing by remember { mutableStateOf(false) }

        var modelSearch by remember(selectedProv) { mutableStateOf("") }
        var modelFilter by remember(selectedProv) { mutableStateOf(ModelFilterPill.ALL) }
        var inspectedModel by remember { mutableStateOf<AIModelInfo?>(null) }

        val cachedModels = remember(selectedProv, state.prefs.cachedModelsJson) {
            state.prefs.cachedModelsFor(selectedProv)
        }
        val cachedAtMs = remember(selectedProv, state.prefs.cachedModelsTsJson) {
            state.prefs.cachedRefreshAtFor(selectedProv)
        }
        var modelList by remember(selectedProv, cachedModels) {
            mutableStateOf(
                ModelCapabilityRegistry.mergeWithCatalog(
                    provider = selectedProv,
                    fetched = cachedModels,
                    preserveModelId = modelDraft
                )
            )
        }

        val masked = remember(selectedProv, keyRevision) { keyVault?.maskedKey(selectedProv) }
        val activeModelInfo = remember(selectedProv, modelDraft, modelList) {
            modelList.firstOrNull { it.id.equals(modelDraft.trim(), ignoreCase = true) }
                ?: ModelCapabilityRegistry.lookup(selectedProv, modelDraft)
        }
        val caps = activeModelInfo.capabilities

        val filteredModels = remember(modelList, modelSearch, modelFilter) {
            val q = modelSearch.trim().lowercase()
            modelList.filter { m ->
                val matchesQuery = q.isEmpty() ||
                    m.id.lowercase().contains(q) ||
                    m.displayName.lowercase().contains(q) ||
                    m.shortDescription.lowercase().contains(q)
                val matchesFilter = when (modelFilter) {
                    ModelFilterPill.ALL -> true
                    ModelFilterPill.RECOMMENDED -> m.lifecycle == ModelLifecycle.RECOMMENDED || m.role == ModelRole.DEFAULT
                    ModelFilterPill.VISION -> m.capabilities.vision == CapabilityState.SUPPORTED
                    ModelFilterPill.FAST -> m.role == ModelRole.FAST
                }
                matchesQuery && matchesFilter
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ForgeCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(20.dp))
                    Text(
                        tr(lang, "Keys encrypted with Android Keystore AES-256-GCM", "Chiavi cifrate con Android Keystore AES-256-GCM"),
                        style = MaterialTheme.typography.titleSmall,
                        color = SemanticSuccess
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(
                        lang,
                        "Keys never leave your device except directly to the provider you choose, and are excluded from backups and logs.",
                        "Le chiavi non vengono incluse nei backup né nei log e sono inviate solo al provider scelto."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Provider picker in single horizontal scrollable row
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                AIProviderType.entries.forEach { p ->
                    val hasKey = keyVault?.hasKey(p) == true
                    SelectablePill(
                        label = p.displayName + if (hasKey) " ✓" else "",
                        selected = selectedProv == p,
                        onClick = {
                            selectedProv = p
                            statusMsg = null
                        },
                        testTag = "ai_provider_${p.id}"
                    )
                }
            }

            ForgeCard {
                Text(selectedProv.displayName, style = MaterialTheme.typography.titleLarge)
                Text(selectedProv.description.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))

                // API key status + input
                if (masked != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SemanticSuccess.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SemanticSuccess.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(masked, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = {
                                keyVault?.removeKey(selectedProv)
                                keyRevision++
                                statusMsg = tr(lang, "Key removed from Keystore.", "Chiave rimossa.")
                                statusIsError = false
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = tr(lang, "Remove key", "Rimuovi"), tint = ClassColorB, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                OutlinedTextField(
                    value = keyDraft,
                    onValueChange = { keyDraft = it },
                    label = { Text(trFmt(lang, "API Key ({0})", "Chiave API ({0})", selectedProv.keyHint)) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ai_api_key_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedForgeButton(
                    label = if (masked != null) tr(lang, "Replace Encrypted Key", "Sostituisci Chiave") else tr(lang, "Save Key Securely", "Salva Chiave Cifrata"),
                    enabled = keyDraft.isNotBlank(),
                    onClick = {
                        keyVault?.saveKey(selectedProv, keyDraft.trim())
                        keyDraft = ""
                        keyRevision++
                        statusMsg = tr(lang, "API key encrypted and saved locally.", "Chiave API cifrata e salvata.")
                        statusIsError = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Custom OpenAI-compatible fields
                if (selectedProv == AIProviderType.CUSTOM_OPENAI) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(customName, { customName = it }, label = { Text(tr(lang, "Display Name", "Nome")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(customUrl, { customUrl = it }, label = { Text(tr(lang, "Base URL (e.g. https://.../v1)", "Base URL")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(customHeaderName, { customHeaderName = it }, label = { Text(tr(lang, "Header Name", "Header")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(customHeaderValue, { customHeaderValue = it }, label = { Text(tr(lang, "Header Value", "Valore")) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Checkbox(checked = allowHttp, onCheckedChange = { allowHttp = it })
                        Text(
                            tr(lang, "Allow insecure HTTP (local servers only — warning!)", "Consenti HTTP non sicuro (solo server locali!)"),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (allowHttp) ClassColorB else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (allowHttp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ClassColorB, modifier = Modifier.size(16.dp))
                            Text(
                                tr(lang, "Unencrypted HTTP exposes prompts and keys on untrusted networks.", "HTTP in chiaro espone prompt e chiavi."),
                                style = MaterialTheme.typography.labelSmall,
                                color = ClassColorB
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(tr(lang, "Selected Model", "Modello Selezionato"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))

                // Warning banner for deprecated/retired model — NEVER silently overwrites user's choice!
                if (activeModelInfo.isDeprecatedOrRetired) {
                    val replacementId = activeModelInfo.replacementModelId ?: selectedProv.defaultModel
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("deprecated_model_warning")
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Text(
                                    if (activeModelInfo.lifecycle == ModelLifecycle.RETIRED) {
                                        tr(lang, "Retired model selected", "Modello ritirato selezionato")
                                    } else {
                                        tr(lang, "Deprecated model selected", "Modello deprecato selezionato")
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Text(
                                activeModelInfo.deprecationNote ?: trFmt(
                                    lang,
                                    "'{0}' may be removed or return errors. Recommended replacement: {1}.",
                                    "'{0}' potrebbe essere rimosso o restituire errori. Sostituto consigliato: {1}.",
                                    activeModelInfo.id,
                                    replacementId
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedForgeButton(
                                label = trFmt(lang, "Switch to {0}", "Passa a {0}", replacementId),
                                icon = Icons.Default.SwapHoriz,
                                onClick = {
                                    modelDraft = replacementId
                                    statusMsg = trFmt(lang, "Switched draft model to {0}. Tap 'Set as Active Provider' to save.", "Modello aggiornato a {0}. Tocca 'Imposta come Provider Attivo' per salvare.", replacementId)
                                    statusIsError = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "switch_replacement_model_btn"
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = modelDraft,
                    onValueChange = { modelDraft = it },
                    label = { Text(tr(lang, "Model ID (manual or pick below)", "ID Modello")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ai_model_id_input")
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LifecycleBadge(activeModelInfo.lifecycle, lang)
                    CapabilityChip(tr(lang, "Vision", "Visione"), caps.vision)
                    CapabilityChip(tr(lang, "Stream", "Stream"), caps.streaming)
                    CapabilityChip(tr(lang, "JSON", "JSON"), caps.structuredOutput)
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        tr(lang, "Model Catalogue", "Catalogo Modelli"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        cachedAtMs?.let { ts ->
                            val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                            trFmt(lang, "Cached · {0}", "Cache · {0}", fmt.format(Date(ts)))
                        } ?: trFmt(lang, "Verified {0}", "Verificato {0}", ModelCapabilityRegistry.CATALOG_VERIFIED_DATE),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))

                OutlinedTextField(
                    value = modelSearch,
                    onValueChange = { modelSearch = it },
                    label = { Text(tr(lang, "Search models", "Cerca modelli")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (modelSearch.isNotEmpty()) {
                            IconButton(onClick = { modelSearch = "" }) {
                                Icon(Icons.Default.Close, contentDescription = tr(lang, "Clear search", "Pulisci"), modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ai_model_search_input")
                )
                Spacer(Modifier.height(6.dp))
                HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                    SelectablePill(tr(lang, "All", "Tutti"), modelFilter == ModelFilterPill.ALL, { modelFilter = ModelFilterPill.ALL })
                    SelectablePill(tr(lang, "Recommended", "Consigliati"), modelFilter == ModelFilterPill.RECOMMENDED, { modelFilter = ModelFilterPill.RECOMMENDED })
                    SelectablePill(tr(lang, "Vision", "Visione"), modelFilter == ModelFilterPill.VISION, { modelFilter = ModelFilterPill.VISION })
                    SelectablePill(tr(lang, "Fast", "Veloci"), modelFilter == ModelFilterPill.FAST, { modelFilter = ModelFilterPill.FAST })
                }
                Spacer(Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (filteredModels.isEmpty()) {
                        Text(
                            tr(lang, "No models match this filter. You can still enter any Model ID manually above.", "Nessun modello trovato. Puoi inserire un ID manualmente."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    } else {
                        filteredModels.take(18).forEach { m ->
                            ModelCatalogueRow(
                                model = m,
                                selected = modelDraft.equals(m.id, ignoreCase = true),
                                lang = lang,
                                onSelect = { modelDraft = m.id },
                                onInfo = { inspectedModel = m }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                if (testing) {
                    ForgeWavyLoadingBar(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (selectedProv.supportsModelListing) {
                        OutlinedForgeButton(
                            label = tr(lang, "Fetch Models", "Carica Modelli"),
                            icon = Icons.Default.Refresh,
                            enabled = !testing,
                            onClick = {
                                testing = true; statusMsg = null
                                scope.launch {
                                    val base = if (selectedProv == AIProviderType.CUSTOM_OPENAI) customUrl else selectedProv.defaultBaseUrl
                                    onFetchModels(selectedProv, base, keyDraft)
                                        .onSuccess {
                                            if (it.isNotEmpty()) {
                                                modelList = ModelCapabilityRegistry.mergeWithCatalog(selectedProv, it, preserveModelId = modelDraft)
                                            }
                                            statusMsg = trFmt(lang, "Loaded {0} models (saved for offline browsing).", "Caricati {0} modelli (salvati offline).", it.size)
                                            statusIsError = false
                                        }
                                        .onFailure {
                                            val fallbackLabel = if (cachedModels.isNotEmpty()) {
                                                tr(lang, "Kept cached models.", "Modelli in cache mantenuti.")
                                            } else {
                                                tr(lang, "Kept curated offline catalog.", "Catalogo offline mantenuto.")
                                            }
                                            statusMsg = "${it.message ?: tr(lang, "Refresh failed.", "Aggiornamento fallito.")} $fallbackLabel"
                                            statusIsError = true
                                        }
                                    testing = false
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedForgeButton(
                        label = tr(lang, "Test Connection", "Test Connessione"),
                        enabled = !testing,
                        onClick = {
                            testing = true; statusMsg = null
                            scope.launch {
                                val base = if (selectedProv == AIProviderType.CUSTOM_OPENAI) customUrl else selectedProv.defaultBaseUrl
                                onTestConnection(selectedProv, modelDraft, base, keyDraft)
                                    .onSuccess {
                                        statusMsg = it
                                        statusIsError = false
                                    }
                                    .onFailure {
                                        statusMsg = it.message
                                        statusIsError = true
                                    }
                                testing = false
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                PrimaryForgeButton(
                    label = tr(lang, "Set as Active Provider", "Imposta come Provider Attivo"),
                    icon = Icons.Default.CheckCircle,
                    onClick = {
                        if (selectedProv == AIProviderType.CUSTOM_OPENAI) {
                            onSaveCustomEndpoint(
                                CustomEndpointConfig(
                                    displayName = customName.ifBlank { "Custom Endpoint" },
                                    baseUrl = customUrl.trim(),
                                    modelId = modelDraft.trim(),
                                    extraHeaderName = customHeaderName.trim(),
                                    extraHeaderValue = customHeaderValue.trim(),
                                    allowInsecureHttp = allowHttp
                                )
                            )
                        }
                        onSelectProvider(selectedProv, modelDraft.trim().ifBlank { selectedProv.defaultModel })
                        statusMsg = trFmt(lang, "Active provider set to {0} ({1}).", "Provider attivo: {0} ({1}).", selectedProv.displayName, modelDraft.trim())
                        statusIsError = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_set_active_provider_btn"
                )
                statusMsg?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = if (statusIsError) ClassColorB else SemanticSuccess)
                }
            }
        }

        inspectedModel?.let { info ->
            ModelDetailBottomSheet(
                model = info,
                lang = lang,
                onSelect = {
                    modelDraft = info.id
                    inspectedModel = null
                },
                onDismiss = { inspectedModel = null }
            )
        }
    }
}

@Composable
private fun ModelCatalogueRow(
    model: AIModelInfo,
    selected: Boolean,
    lang: AppLanguage,
    onSelect: () -> Unit,
    onInfo: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val border = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .clickable(onClick = onSelect)
            .testTag("model_row_${model.id}"),
        shape = shape,
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = model.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    LifecycleBadge(model.lifecycle, lang)
                }
                Text(
                    text = model.id,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaParts = buildList {
                    roleLabel(model.role, lang)?.let { add(it) }
                    model.capabilities.contextWindowTokens?.let { add("${it / 1000}K ctx") }
                    if (model.inputPricePerM != null && model.outputPricePerM != null) {
                        add(String.format(Locale.US, "$%.2f/$%.2f per M", model.inputPricePerM, model.outputPricePerM))
                    }
                    if (model.capabilities.vision == CapabilityState.SUPPORTED) add(tr(lang, "Vision", "Visione"))
                }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onInfo,
                modifier = Modifier.testTag("model_info_${model.id}")
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = trFmt(lang, "Details for {0}", "Dettagli per {0}", model.displayName),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelDetailBottomSheet(
    model: AIModelInfo,
    lang: AppLanguage,
    onSelect: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(model.displayName, style = MaterialTheme.typography.titleLarge)
                    Text(model.id, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LifecycleBadge(model.lifecycle, lang)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (model.shortDescription.isNotBlank()) {
                Text(model.shortDescription, style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CapabilityChip(tr(lang, "Vision", "Visione"), model.capabilities.vision)
                CapabilityChip(tr(lang, "Stream", "Stream"), model.capabilities.streaming)
                CapabilityChip(tr(lang, "JSON", "JSON"), model.capabilities.structuredOutput)
            }
            val details = buildList {
                roleLabel(model.role, lang)?.let { add(tr(lang, "Best for", "Ideale per") to it) }
                model.capabilities.contextWindowTokens?.let { add(tr(lang, "Context window", "Finestra di contesto") to "${it / 1000}K tokens") }
                model.capabilities.maxOutputTokens?.let { add(tr(lang, "Max output", "Output massimo") to "${it / 1000}K tokens") }
                if (model.inputPricePerM != null && model.outputPricePerM != null) {
                    add(
                        tr(lang, "Reference pricing", "Prezzo indicativo") to String.format(
                            Locale.US,
                            "$%.2f in / $%.2f out per 1M tokens",
                            model.inputPricePerM,
                            model.outputPricePerM
                        )
                    )
                }
                model.lastVerifiedDate?.let { add(tr(lang, "Last verified", "Ultima verifica") to it) }
                model.docsUrl?.let { add(tr(lang, "Provider docs", "Documentazione") to it) }
            }
            if (details.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        details.forEach { (k, v) ->
                            Column {
                                Text(k, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(v, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            if (!model.deprecationNote.isNullOrBlank()) {
                Text(model.deprecationNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedForgeButton(tr(lang, "Close", "Chiudi"), onDismiss, Modifier.weight(0.9f))
                PrimaryForgeButton(tr(lang, "Use Model", "Usa Modello"), onSelect, Modifier.weight(1.3f), testTag = "sheet_use_model_btn")
            }
        }
    }
}

@Composable
private fun LifecycleBadge(lifecycle: ModelLifecycle, lang: AppLanguage) {
    val (label, color) = when (lifecycle) {
        ModelLifecycle.RECOMMENDED -> tr(lang, "Recommended", "Consigliato") to SemanticSuccess
        ModelLifecycle.ACTIVE -> tr(lang, "Active", "Attivo") to MaterialTheme.colorScheme.primary
        ModelLifecycle.PREVIEW -> tr(lang, "Preview", "Anteprima") to Color(0xFF7C4DFF)
        ModelLifecycle.LEGACY -> tr(lang, "Legacy", "Legacy") to SemanticWarning
        ModelLifecycle.DEPRECATED -> tr(lang, "Deprecated", "Deprecato") to MaterialTheme.colorScheme.error
        ModelLifecycle.RETIRED -> tr(lang, "Retired", "Ritirato") to MaterialTheme.colorScheme.error
        ModelLifecycle.UNKNOWN -> tr(lang, "Custom", "Custom") to MaterialTheme.colorScheme.outline
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

private fun roleLabel(role: ModelRole?, lang: AppLanguage): String? = when (role) {
    ModelRole.DEFAULT -> tr(lang, "Default", "Predefinito")
    ModelRole.FAST -> tr(lang, "Fast", "Veloce")
    ModelRole.CAPABLE -> tr(lang, "Flagship", "Avanzato")
    ModelRole.MULTIMODAL -> tr(lang, "Vision / Multimodal", "Visione")
    ModelRole.ALTERNATIVE, ModelRole.EXAMPLE, null -> null
}

fun LazyListScope.aiPrivacySubscreen(
    state: AppUiState,
    onUpdatePermissions: (AIPermissions) -> Unit,
    onClearConversations: () -> Unit
) {
    item {
        val lang = state.prefs.language
        val p = state.prefs.aiPermissions
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ForgeCard {
                Text(tr(lang, "AI Master Control", "Controllo Principale IA"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(lang, "When OFF, ML Forge makes zero network requests and stays 100% offline.", "Se disattivato, ML Forge non effettua alcuna chiamata di rete."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                AISwitchRow(tr(lang, "Enable optional AI features", "Attiva funzioni IA opzionali"), p.aiEnabled) {
                    onUpdatePermissions(p.copy(aiEnabled = it, privacyNoticeAccepted = p.privacyNoticeAccepted || it))
                }
            }
            ForgeCard {
                Text(tr(lang, "Context & Privacy Permissions", "Permessi Contesto e Privacy"), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr(lang, "Disabled items are strictly omitted from prompts sent to your provider.", "Le voci disattivate sono rigorosamente escluse dai prompt."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                AISwitchRow(tr(lang, "Allow AI to use my learning profile", "Usa profilo di apprendimento"), p.allowPersonalization) {
                    onUpdatePermissions(p.copy(allowPersonalization = it))
                }
                AISwitchRow(tr(lang, "Include active lesson context", "Includi lezione attiva"), p.includeLessonContext) {
                    onUpdatePermissions(p.copy(includeLessonContext = it))
                }
                AISwitchRow(tr(lang, "Include active lab parameters", "Includi parametri laboratorio"), p.includeExperimentContext) {
                    onUpdatePermissions(p.copy(includeExperimentContext = it))
                }
                AISwitchRow(tr(lang, "Include exercise attempts & hints", "Includi tentativi esercizi"), p.includeExerciseAttempts) {
                    onUpdatePermissions(p.copy(includeExerciseAttempts = it))
                }
                AISwitchRow(tr(lang, "Include lesson completion progress", "Includi avanzamento lezioni"), p.includeProgress) {
                    onUpdatePermissions(p.copy(includeProgress = it))
                }
                AISwitchRow(tr(lang, "Include recent chat history", "Includi cronologia recente"), p.includeHistory) {
                    onUpdatePermissions(p.copy(includeHistory = it))
                }
                AISwitchRow(tr(lang, "Store AI chats locally", "Salva chat IA localmente"), p.storeConversations) {
                    onUpdatePermissions(p.copy(storeConversations = it))
                }
            }
            ForgeCard {
                Text(tr(lang, "Response & Speech Tuning", "Risposta e Voce"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LabeledSlider(
                    label = tr(lang, "Creativity (temperature)", "Creatività (temperature)"),
                    value = p.temperature,
                    range = 0.0f..1.0f,
                    valueText = String.format("%.2f", p.temperature),
                    onValueChange = { onUpdatePermissions(p.copy(temperature = it)) }
                )
                LabeledSlider(
                    label = tr(lang, "Read-aloud speed", "Velocità lettura vocale"),
                    value = p.speechRate,
                    range = 0.7f..1.5f,
                    valueText = String.format("%.1fx", p.speechRate),
                    onValueChange = { onUpdatePermissions(p.copy(speechRate = it)) }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedForgeButton(
                    label = trFmt(lang, "Clear All Stored Chats ({0})", "Elimina Tutte le Chat ({0})", state.aiConversations.size),
                    onClick = onClearConversations,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

fun LazyListScope.learningProfileSubscreen(
    state: AppUiState,
    onSaveProfile: (LearningProfile) -> Unit,
    onClearMastery: () -> Unit
) {
    item {
        val lang = state.prefs.language
        var prof by remember(state.prefs.learningProfile) { mutableStateOf(state.prefs.learningProfile) }
        var saved by remember { mutableStateOf(false) }
        var expandMath by remember { mutableStateOf(true) }
        var expandProgramming by remember { mutableStateOf(false) }
        var expandGoals by remember { mutableStateOf(false) }
        var expandPrefs by remember { mutableStateOf(false) }
        val allowPers = state.prefs.aiPermissions.allowPersonalization

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ForgeCard(highlighted = allowPers) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr(lang, "Personal Learning Profile", "Profilo Personale"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (allowPers) {
                                tr(lang, "Used by AI Tutor & Studio when you enable AI.", "Usato dal Tutor IA e dallo Studio se l'IA è attiva.")
                            } else {
                                tr(lang, "Local only — AI personalization is currently OFF in Privacy.", "Solo locale — la personalizzazione IA è disattiva in Privacy.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (allowPers) SemanticSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = prof.displayName,
                    onValueChange = { prof = prof.copy(displayName = it); saved = false },
                    label = { Text(tr(lang, "Name (optional)", "Nome (opzionale)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )
            }

            ProfileAccordionCard(
                title = tr(lang, "Mathematics Background", "Basi di Matematica"),
                summary = "${prof.linearAlgebraLevel} · ${prof.calculusLevel}",
                expanded = expandMath,
                onToggle = { expandMath = !expandMath }
            ) {
                OutlinedTextField(
                    value = prof.mathBackground,
                    onValueChange = { prof = prof.copy(mathBackground = it); saved = false },
                    label = { Text(tr(lang, "Overall Math Background", "Esperienza Matematica")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                ProfileLevelSelector(
                    label = tr(lang, "Linear Algebra", "Algebra Lineare"),
                    current = prof.linearAlgebraLevel,
                    onSelect = { prof = prof.copy(linearAlgebraLevel = it); saved = false }
                )
                Spacer(Modifier.height(8.dp))
                ProfileLevelSelector(
                    label = tr(lang, "Calculus & Optimization", "Calcolo e Ottimizzazione"),
                    current = prof.calculusLevel,
                    onSelect = { prof = prof.copy(calculusLevel = it); saved = false }
                )
                Spacer(Modifier.height(8.dp))
                ProfileLevelSelector(
                    label = tr(lang, "Probability & Statistics", "Probabilità e Statistica"),
                    current = prof.statsLevel,
                    onSelect = { prof = prof.copy(statsLevel = it); saved = false }
                )
            }

            ProfileAccordionCard(
                title = tr(lang, "Programming & NumPy", "Programmazione e NumPy"),
                summary = prof.pythonLevel,
                expanded = expandProgramming,
                onToggle = { expandProgramming = !expandProgramming }
            ) {
                ProfileLevelSelector(
                    label = tr(lang, "Python & NumPy Level", "Livello Python e NumPy"),
                    current = prof.pythonLevel,
                    onSelect = { prof = prof.copy(pythonLevel = it); saved = false }
                )
            }

            ProfileAccordionCard(
                title = tr(lang, "Learning Objectives", "Obiettivi di Studio"),
                summary = prof.mlGoals.take(32).ifBlank { tr(lang, "Set your focus", "Imposta obiettivo") },
                expanded = expandGoals,
                onToggle = { expandGoals = !expandGoals }
            ) {
                OutlinedTextField(
                    value = prof.mlGoals,
                    onValueChange = { prof = prof.copy(mlGoals = it); saved = false },
                    label = { Text(tr(lang, "ML & AI Goals", "Obiettivi ML e IA")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = prof.struggleTopics,
                    onValueChange = { prof = prof.copy(struggleTopics = it); saved = false },
                    label = { Text(tr(lang, "Topics I find tricky", "Argomenti difficili")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = prof.strongestTopics,
                    onValueChange = { prof = prof.copy(strongestTopics = it); saved = false },
                    label = { Text(tr(lang, "Strongest topics", "Punti di forza")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            ProfileAccordionCard(
                title = tr(lang, "Explanation Preferences", "Preferenze di Spiegazione"),
                summary = prof.preferredStyle,
                expanded = expandPrefs,
                onToggle = { expandPrefs = !expandPrefs }
            ) {
                HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                    listOf("Intuition-first", "Visual & geometric", "Step-by-step math", "Code & NumPy first").forEach { style ->
                        SelectablePill(
                            label = style,
                            selected = prof.preferredStyle == style,
                            onClick = { prof = prof.copy(preferredStyle = style); saved = false }
                        )
                    }
                }
            }

            PrimaryForgeButton(
                label = if (saved) tr(lang, "Profile Saved ✓", "Profilo Salvato ✓") else tr(lang, "Save Learning Profile", "Salva Profilo"),
                onClick = { onSaveProfile(prof); saved = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "profile_save_btn"
            )

            if (state.conceptMastery.isNotEmpty()) {
                ForgeCard {
                    Text(tr(lang, "Local Mastery Snapshot", "Riepilogo Padronanza Locale"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    state.conceptMastery.take(8).forEach { m ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(m.label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(
                                    "${m.level} · ${(m.score * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (m.score >= 0.7f) SemanticSuccess else MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            ForgeProgressBar(
                                progress = m.score.coerceIn(0f, 1f),
                                heightDp = 6,
                                color = if (m.score >= 0.7f) SemanticSuccess else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedForgeButton(tr(lang, "Reset Mastery Estimates", "Azzera Padronanza"), onClick = onClearMastery, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ProfileAccordionCard(
    title: String,
    summary: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    ForgeCard(onClick = onToggle, contentPadding = PaddingValues(14.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(
                if (expanded) "−" else "+",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.padding(top = 12.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ProfileLevelSelector(
    label: String,
    current: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
            listOf("New", "Beginner", "Intermediate", "Comfortable", "Advanced").forEach { lvl ->
                SelectablePill(
                    label = lvl,
                    selected = current.equals(lvl, ignoreCase = true),
                    onClick = { onSelect(lvl) }
                )
            }
        }
    }
}

fun LazyListScope.exercisePrefsSubscreen(
    state: AppUiState,
    onSessionLength: (Int) -> Unit,
    onShowWorkedAuto: (Boolean) -> Unit,
    onNumericTolerance: (Float) -> Unit
) {
    item {
        val lang = state.prefs.language
        ForgeCard {
            Text(tr(lang, "Exercise Preferences", "Preferenze Esercizi"), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Text(tr(lang, "Default focused session length", "Lunghezza sessione mirata"), style = MaterialTheme.typography.labelLarge)
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 6.dp), spacing = 8) {
                listOf(3, 5, 8, 10, 15).forEach { n ->
                    SquareNumberTile(
                        label = "$n",
                        selected = state.prefs.defaultSessionLength == n,
                        onClick = { onSessionLength(n) },
                        testTag = "session_len_$n"
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            AISwitchRow(
                label = tr(lang, "Show worked solutions automatically", "Mostra soluzioni automaticamente"),
                checked = state.prefs.showWorkedSolutionsAuto,
                onCheckedChange = onShowWorkedAuto
            )
            Spacer(Modifier.height(8.dp))
            LabeledSlider(
                label = tr(lang, "Default numeric grading tolerance", "Tolleranza numerica"),
                value = state.prefs.defaultNumericTolerance,
                range = 0.005f..0.2f,
                valueText = "±${String.format("%.3f", state.prefs.defaultNumericTolerance)}",
                onValueChange = onNumericTolerance
            )
        }
    }
}

@Composable
private fun AISwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CapabilityChip(label: String, state: CapabilityState) {
    val color = when (state) {
        CapabilityState.SUPPORTED -> SemanticSuccess
        CapabilityState.UNSUPPORTED -> ClassColorB
        CapabilityState.UNKNOWN -> MaterialTheme.colorScheme.outline
    }
    val text = when (state) {
        CapabilityState.SUPPORTED -> "$label ✓"
        CapabilityState.UNSUPPORTED -> "$label ✗"
        CapabilityState.UNKNOWN -> "$label ?"
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
    }
}
