package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.ConversationHelpers
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.persistence.AIConversationEntity
import com.example.ui.components.LocalReducedMotion
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ConvVisualStyle(
    val icon: ImageVector,
    val tint: Color
)

@Composable
private fun conversationStyle(contextType: String): ConvVisualStyle {
    val cs = MaterialTheme.colorScheme
    return when {
        contextType.contains("SUMMARY", ignoreCase = true) -> ConvVisualStyle(Icons.Rounded.Summarize, SemanticSuccess)
        contextType.contains("Lesson", ignoreCase = true) -> ConvVisualStyle(Icons.Rounded.MenuBook, cs.primary)
        contextType.contains("Lab", ignoreCase = true) -> ConvVisualStyle(Icons.Rounded.Science, cs.tertiary)
        contextType.contains("Exercise", ignoreCase = true) -> ConvVisualStyle(Icons.Rounded.Quiz, cs.secondary)
        contextType.contains("Glossary", ignoreCase = true) -> ConvVisualStyle(Icons.Rounded.Translate, cs.primary)
        contextType.contains("Mastery", ignoreCase = true) -> ConvVisualStyle(Icons.Rounded.Psychology, cs.tertiary)
        else -> ConvVisualStyle(Icons.Rounded.AutoAwesome, cs.primary)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ConversationsBottomSheet(
    conversations: List<AIConversationEntity>,
    messageCounts: Map<String, Int>,
    activeConversationId: String,
    summarizingConversationId: String?,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onNewConversation: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onRenameConversation: (String, String) -> Unit,
    onSummarizeConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val reducedMotion = LocalReducedMotion.current
    val nowMs = remember(conversations) { System.currentTimeMillis() }

    var searchQuery by remember { mutableStateOf("") }
    var actionTarget by remember { mutableStateOf<AIConversationEntity?>(null) }
    var renameTarget by remember { mutableStateOf<AIConversationEntity?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<AIConversationEntity?>(null) }
    var listRevealed by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            delay(50)
            listRevealed = true
        }
    }

    val filtered = remember(conversations, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) conversations
        else conversations.filter {
            it.title.lowercase().contains(q) || it.contextLabel.lowercase().contains(q)
        }
    }

    fun dismissSmoothly(after: () -> Unit = {}) {
        scope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
            after()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 620.dp)
                .testTag("ai_conversations_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 10.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "Conversations", "Conversazioni"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (conversations.isEmpty()) {
                            tr(lang, "Your study chats appear here", "Le tue chat di studio appaiono qui")
                        } else {
                            trFmt(lang, "{0} saved · Named automatically", "{0} salvate · Nominate in automatico", conversations.size)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        dismissSmoothly { onNewConversation() }
                    },
                    shape = RoundedCornerShape(99.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_conv_new_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = tr(lang, "New", "Nuova"),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                IconButton(
                    onClick = { dismissSmoothly() },
                    modifier = Modifier.testTag("ai_conv_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = UiStrings.close(lang),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Search bar when there are several conversations
            AnimatedVisibility(
                visible = conversations.size >= 4,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = tr(lang, "Search chats…", "Cerca conversazioni…"),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = tr(lang, "Clear search", "Pulisci ricerca"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 10.dp)
                        .testTag("ai_conv_search_input")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            if (conversations.isEmpty()) {
                // Friendly empty state
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = tr(lang, "No saved conversations yet", "Nessuna conversazione salvata"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = tr(
                            lang,
                            "Ask a question and the tutor will automatically name and save your chat here.",
                            "Fai una domanda e il tutor darà automaticamente un titolo e salverà la chat qui."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    FilledTonalButton(
                        onClick = { dismissSmoothly { onNewConversation() } },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "Start a chat", "Inizia una chat"))
                    }
                }
            } else {
                // Subtle long-press discovery tip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = tr(lang, "Hold any chat to rename, summarize, or delete", "Tieni premuta una chat per rinominare, riassumere o eliminare"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr(lang, "No chats match your search", "Nessuna chat corrisponde alla ricerca"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = filtered,
                            key = { _, c -> c.conversationId }
                        ) { index, conv ->
                            val isActive = conv.conversationId == activeConversationId
                            val isSummarizing = conv.conversationId == summarizingConversationId
                            val msgCount = messageCounts[conv.conversationId] ?: 0
                            val style = conversationStyle(conv.contextType)
                            val relativeTime = remember(conv.updatedAt, nowMs, lang) {
                                ConversationHelpers.formatRelativeTime(conv.updatedAt, nowMs, lang)
                            }
                            val staggerMs = if (reducedMotion) 0 else (index.coerceAtMost(8) * 35)

                            AnimatedVisibility(
                                visible = listRevealed,
                                enter = fadeIn(tween(220, delayMillis = staggerMs)) +
                                    slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        initialOffsetY = { if (reducedMotion) 0 else (it * 0.35f).toInt() }
                                    ),
                                modifier = Modifier.animateItem()
                            ) {
                                ConversationCard(
                                    conv = conv,
                                    style = style,
                                    isActive = isActive,
                                    isSummarizing = isSummarizing,
                                    messageCount = msgCount,
                                    relativeTime = relativeTime,
                                    lang = lang,
                                    reducedMotion = reducedMotion,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        dismissSmoothly { onSelectConversation(conv.conversationId) }
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        actionTarget = conv
                                    },
                                    onMoreClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        actionTarget = conv
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Long-press / overflow Actions Bottom Sheet
    val selectedForAction = actionTarget
    if (selectedForAction != null) {
        ConversationActionsSheet(
            conv = selectedForAction,
            style = conversationStyle(selectedForAction.contextType),
            isActive = selectedForAction.conversationId == activeConversationId,
            messageCount = messageCounts[selectedForAction.conversationId] ?: 0,
            relativeTime = ConversationHelpers.formatRelativeTime(selectedForAction.updatedAt, nowMs, lang),
            lang = lang,
            onDismiss = { actionTarget = null },
            onOpen = {
                actionTarget = null
                dismissSmoothly { onSelectConversation(selectedForAction.conversationId) }
            },
            onRename = {
                actionTarget = null
                renameDraft = selectedForAction.title
                renameTarget = selectedForAction
            },
            onSummarize = {
                actionTarget = null
                dismissSmoothly { onSummarizeConversation(selectedForAction.conversationId) }
            },
            onDelete = {
                actionTarget = null
                deleteTarget = selectedForAction
            }
        )
    }

    // Rename Dialog
    val toRename = renameTarget
    if (toRename != null) {
        val canSave = renameDraft.trim().isNotEmpty()
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DriveFileRenameOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            title = { Text(tr(lang, "Rename conversation", "Rinomina conversazione")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = renameDraft,
                        onValueChange = { if (it.length <= 64) renameDraft = it },
                        singleLine = true,
                        label = { Text(tr(lang, "Chat title", "Titolo chat")) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (canSave) {
                                onRenameConversation(toRename.conversationId, renameDraft.trim())
                                renameTarget = null
                            }
                        }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_conv_rename_input")
                    )
                    Text(
                        text = "${renameDraft.length} / 64",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            },
            confirmButton = {
                FilledTonalButton(
                    onClick = {
                        onRenameConversation(toRename.conversationId, renameDraft.trim())
                        renameTarget = null
                    },
                    enabled = canSave,
                    modifier = Modifier.testTag("ai_conv_rename_save_btn")
                ) {
                    Text(tr(lang, "Save", "Salva"))
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text(tr(lang, "Cancel", "Annulla"))
                }
            }
        )
    }

    // Delete Confirmation Dialog
    val toDelete = deleteTarget
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ClassColorB.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = ClassColorB
                    )
                }
            },
            title = { Text(tr(lang, "Delete chat?", "Eliminare la chat?")) },
            text = {
                Text(
                    text = trFmt(
                        lang,
                        "\"{0}\" and all its saved messages will be permanently removed from this device.",
                        "\"{0}\" e tutti i messaggi salvati saranno rimossi definitivamente da questo dispositivo.",
                        toDelete.title
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteConversation(toDelete.conversationId)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ClassColorB),
                    modifier = Modifier.testTag("ai_conv_delete_confirm_btn")
                ) {
                    Text(tr(lang, "Delete", "Elimina"), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(tr(lang, "Cancel", "Annulla"))
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConversationCard(
    conv: AIConversationEntity,
    style: ConvVisualStyle,
    isActive: Boolean,
    isSummarizing: Boolean,
    messageCount: Int,
    relativeTime: String,
    lang: AppLanguage,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.972f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "conv_card_scale"
    )

    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("ai_conv_item_${conv.conversationId}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) cs.primaryContainer.copy(alpha = 0.28f) else cs.surfaceVariant.copy(alpha = 0.34f),
        border = BorderStroke(
            width = if (isActive) 1.4.dp else 1.dp,
            color = if (isActive) cs.primary.copy(alpha = 0.55f) else cs.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(style.tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                if (isSummarizing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = style.tint
                    )
                } else {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.tint,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = conv.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = cs.primary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = tr(lang, "Active", "Attiva"),
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (conv.contextLabel.isNotBlank()) {
                        Text(
                            text = conv.contextLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = style.tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    if (messageCount > 0) {
                        Text(
                            text = trFmt(lang, "{0} msgs", "{0} msg", messageCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Text(
                        text = relativeTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onMoreClick,
                modifier = Modifier.testTag("ai_conv_more_${conv.conversationId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = tr(lang, "Conversation options", "Opzioni conversazione"),
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConversationActionsSheet(
    conv: AIConversationEntity,
    style: ConvVisualStyle,
    isActive: Boolean,
    messageCount: Int,
    relativeTime: String,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onSummarize: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val cs = MaterialTheme.colorScheme

    fun hideThen(action: () -> Unit) {
        scope.launch {
            runCatching { sheetState.hide() }
            action()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = cs.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = cs.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag("ai_conv_actions_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Selected conversation header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(style.tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(style.icon, contentDescription = null, tint = style.tint, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = conv.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (messageCount > 0) {
                                append(trFmt(lang, "{0} msgs", "{0} msg", messageCount))
                                append(" · ")
                            }
                            append(relativeTime)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.6f))

            ActionSheetRow(
                icon = Icons.Rounded.ChatBubbleOutline,
                tint = cs.onSurface,
                title = if (isActive) tr(lang, "Continue chat", "Continua chat") else tr(lang, "Open conversation", "Apri conversazione"),
                subtitle = tr(lang, "Resume where you left off", "Riprendi da dove avevi lasciato"),
                testTag = "ai_conv_action_open",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    hideThen(onOpen)
                }
            )

            ActionSheetRow(
                icon = Icons.Rounded.DriveFileRenameOutline,
                tint = cs.primary,
                title = tr(lang, "Rename", "Rinomina"),
                subtitle = tr(lang, "Give this chat a custom title", "Assegna un titolo personalizzato"),
                testTag = "ai_conv_action_rename",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    hideThen(onRename)
                }
            )

            ActionSheetRow(
                icon = Icons.Rounded.AutoAwesome,
                tint = SemanticSuccess,
                title = tr(lang, "Summarize into new chat", "Riassumi in una nuova chat"),
                subtitle = tr(lang, "Create a fresh chat with key takeaways", "Crea una nuova chat con i punti chiave"),
                testTag = "ai_conv_action_summarize",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    hideThen(onSummarize)
                }
            )

            ActionSheetRow(
                icon = Icons.Rounded.DeleteOutline,
                tint = ClassColorB,
                title = tr(lang, "Delete chat", "Elimina chat"),
                subtitle = tr(lang, "Remove all messages from this device", "Rimuovi tutti i messaggi dal dispositivo"),
                destructive = true,
                testTag = "ai_conv_action_delete",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    hideThen(onDelete)
                }
            )
        }
    }
}

@Composable
private fun ActionSheetRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    testTag: String,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "action_row_scale"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = if (destructive) ClassColorB.copy(alpha = 0.08f) else cs.surfaceVariant.copy(alpha = 0.36f),
        border = BorderStroke(
            1.dp,
            if (destructive) ClassColorB.copy(alpha = 0.25f) else cs.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (destructive) ClassColorB else cs.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
