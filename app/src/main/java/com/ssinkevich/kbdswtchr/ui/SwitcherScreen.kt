package com.ssinkevich.kbdswtchr.ui

import android.content.Intent
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ssinkevich.kbdswtchr.R
import com.ssinkevich.kbdswtchr.layout.Direction
import com.ssinkevich.kbdswtchr.platform.Clipboard
import com.ssinkevich.kbdswtchr.ui.theme.KbdSwtchrTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val WideLayoutMinWidth = 600.dp
private val MaxContentWidth = 1040.dp
private const val COPIED_FEEDBACK_MILLIS = 2_000L

/** Stateful entry point: wires the screen to the ViewModel and to platform services. */
@Composable
fun SwitcherRoute(
    viewModel: SwitcherViewModel,
    onReplace: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = remember(context) { Clipboard(context) }
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var copied by rememberSaveable { mutableStateOf(false) }

    val clipLabel = stringResource(R.string.clip_label)
    val copiedMessage = stringResource(R.string.snackbar_copied)
    val clipboardEmptyMessage = stringResource(R.string.snackbar_clipboard_empty)
    val shareTitle = stringResource(R.string.share_chooser_title)

    LaunchedEffect(state.output) { copied = false }
    LaunchedEffect(copied) {
        if (copied) {
            delay(COPIED_FEEDBACK_MILLIS)
            copied = false
        }
    }

    SwitcherScreen(
        state = state,
        copied = copied,
        snackbarHostState = snackbarHostState,
        onInputChange = viewModel::onInputChange,
        onPaste = {
            val text = clipboard.readText()
            if (text.isNullOrEmpty()) {
                scope.launch { snackbarHostState.showSnackbar(clipboardEmptyMessage) }
            } else {
                viewModel.onInputChange(text)
            }
        },
        onClear = viewModel::onClear,
        onSwapDirection = viewModel::onSwapDirection,
        onAutoDetectChange = viewModel::onAutoDetectChange,
        onCopy = {
            clipboard.copy(clipLabel, state.output)
            copied = true
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            // Android 13+ shows its own copy confirmation; avoid a duplicate message there.
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
            }
        },
        onShare = {
            val send = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, state.output)
            context.startActivity(Intent.createChooser(send, shareTitle))
        },
        onReplace = { onReplace(state.output) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwitcherScreen(
    state: SwitcherUiState,
    copied: Boolean,
    snackbarHostState: SnackbarHostState,
    onInputChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onSwapDirection: () -> Unit,
    onAutoDetectChange: (Boolean) -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onReplace: () -> Unit,
) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val sourceName = languageDisplayName(state.sourceLanguageTag, locale)
    val targetName = languageDisplayName(state.targetLanguageTag, locale)

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val wide = maxWidth >= WideLayoutMinWidth
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = MaxContentWidth)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                DirectionBar(
                    state = state,
                    sourceName = sourceName,
                    targetName = targetName,
                    onSwapDirection = onSwapDirection,
                    onAutoDetectChange = onAutoDetectChange,
                )
                val input: @Composable (Modifier) -> Unit = { modifier ->
                    InputPane(
                        input = state.input,
                        sourceName = sourceName,
                        onInputChange = onInputChange,
                        onPaste = onPaste,
                        onClear = onClear,
                        modifier = modifier,
                    )
                }
                val output: @Composable (Modifier) -> Unit = { modifier ->
                    OutputPane(
                        output = state.output,
                        targetName = targetName,
                        copied = copied,
                        canReplace = state.canReplace,
                        onCopy = onCopy,
                        onShare = onShare,
                        onReplace = onReplace,
                        modifier = modifier,
                    )
                }
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        input(Modifier.weight(1f))
                        output(Modifier.weight(1f))
                    }
                } else {
                    input(Modifier.fillMaxWidth())
                    output(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun DirectionBar(
    state: SwitcherUiState,
    sourceName: String,
    targetName: String,
    onSwapDirection: () -> Unit,
    onAutoDetectChange: (Boolean) -> Unit,
) {
    val directionDescription = stringResource(R.string.direction_state, sourceName, targetName)
    val swapDescription = stringResource(R.string.action_swap_direction)
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LanguageLabel(state.sourceLanguageTag, sourceName, Modifier.weight(1f))
                FilledTonalIconButton(
                    onClick = onSwapDirection,
                    modifier = Modifier.semantics {
                        contentDescription = swapDescription
                        stateDescription = directionDescription
                    },
                ) {
                    Icon(painterResource(R.drawable.ic_swap_horiz), contentDescription = null)
                }
                LanguageLabel(state.targetLanguageTag, targetName, Modifier.weight(1f))
            }
            FilterChip(
                selected = state.autoDetect,
                onClick = { onAutoDetectChange(!state.autoDetect) },
                label = { Text(stringResource(R.string.auto_detect)) },
                leadingIcon = if (state.autoDetect) {
                    {
                        Icon(
                            painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun LanguageLabel(languageTag: String, name: String, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = languageTag to name,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier.clearAndSetSemantics { },
        label = "language",
    ) { (tag, displayName) ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = languageShortName(tag),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InputPane(
    input: String,
    sourceName: String,
    onInputChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.input_label, sourceName)) },
            placeholder = { Text(stringResource(R.string.input_placeholder)) },
            textStyle = MaterialTheme.typography.bodyLarge,
            minLines = 4,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Text,
            ),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onPaste) {
                Icon(
                    painterResource(R.drawable.ic_content_paste),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.action_paste))
            }
            TextButton(onClick = onClear, enabled = input.isNotEmpty()) {
                Icon(
                    painterResource(R.drawable.ic_clear),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.action_clear))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutputPane(
    output: String,
    targetName: String,
    copied: Boolean,
    canReplace: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onReplace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasOutput = output.isNotEmpty()
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.output_label, targetName),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { heading() },
            )
            if (hasOutput) {
                SelectionContainer {
                    Text(
                        text = output,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp),
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.output_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (canReplace) {
                    Button(onClick = onReplace, enabled = hasOutput) {
                        Icon(
                            painterResource(R.drawable.ic_find_replace),
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.action_replace))
                    }
                }
                val copyContent: @Composable () -> Unit = {
                    Icon(
                        painterResource(if (copied) R.drawable.ic_check else R.drawable.ic_content_copy),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(if (copied) R.string.action_copied else R.string.action_copy))
                }
                if (canReplace) {
                    FilledTonalButton(onClick = onCopy, enabled = hasOutput) { copyContent() }
                } else {
                    Button(onClick = onCopy, enabled = hasOutput) { copyContent() }
                }
                IconButton(onClick = onShare, enabled = hasOutput) {
                    Icon(
                        painterResource(R.drawable.ic_share),
                        contentDescription = stringResource(R.string.action_share),
                    )
                }
            }
        }
    }
}

@Preview(name = "Phone", showBackground = true)
@Preview(name = "Tablet", showBackground = true, widthDp = 900, heightDp = 600)
@Composable
private fun SwitcherScreenPreview() {
    KbdSwtchrTheme(dynamicColor = false) {
        SwitcherScreen(
            state = SwitcherUiState(
                input = "Ghbdtn? rfr ltkf",
                output = "Привет, как дела",
                direction = Direction.FirstToSecond,
                sourceLanguageTag = "en",
                targetLanguageTag = "ru",
            ),
            copied = false,
            snackbarHostState = remember { SnackbarHostState() },
            onInputChange = {},
            onPaste = {},
            onClear = {},
            onSwapDirection = {},
            onAutoDetectChange = {},
            onCopy = {},
            onShare = {},
            onReplace = {},
        )
    }
}
