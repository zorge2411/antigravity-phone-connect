package com.antigravity.phoneconnect.ui.screens.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Chat screen for displaying Antigravity conversation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onNavigateToSettings: () -> Unit,
    initialMessage: String? = null,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var messageText by remember { mutableStateOf(initialMessage ?: "") }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Chat History",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                Divider()
                uiState.chatHistory.forEach { chat ->
                    NavigationDrawerItem(
                        label = { Text(chat.title.ifEmpty { "Untitled Chat" }) },
                        selected = uiState.currentChatId == chat.id,
                        onClick = {
                            viewModel.selectChat(chat.id)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        title = { Text("Antigravity Chat") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            ConnectionStatus(
                                connectionState = uiState.connectionState,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            IconButton(onClick = viewModel::newChat) {
                                Icon(Icons.Default.Add, contentDescription = "New Chat")
                            }
                            IconButton(onClick = onNavigateToSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        }
                    )
                    AiControlBar(
                        currentMode = uiState.currentMode,
                        currentModel = uiState.currentModel,
                        onModeChange = viewModel::setMode,
                        onModelChange = viewModel::setModel
                    )
                }
            },
            bottomBar = {
                Column {
                    if (uiState.isSending) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Type a message...") },
                            maxLines = 4
                        )

                        if (uiState.isSending) {
                            IconButton(onClick = viewModel::stopGeneration) {
                                Icon(Icons.Default.Close, contentDescription = "Stop")
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (messageText.isNotBlank()) {
                                        viewModel.sendMessage(messageText)
                                        messageText = ""
                                    }
                                },
                                enabled = messageText.isNotBlank()
                            ) {
                                Text("Send")
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (uiState.snapshotHtml.isNotEmpty()) {
                    ChatWebView(
                        html = uiState.snapshotHtml,
                        modifier = Modifier.fillMaxSize(),
                        onScrollChange = viewModel::onScrollUpdate,
                        autoScrollToBottom = uiState.autoScrollToBottom,
                        onAutoScrollComplete = viewModel::onAutoScrollComplete
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Connecting to Antigravity...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // AI Activity Indicator (Thinking)
                if (uiState.isSending) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                        tonalElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "AI is working...",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showError) {
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text("Error") },
            text = { Text(uiState.errorMessage ?: "An unknown error occurred") },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) {
                    Text("OK")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiControlBar(
    currentMode: String,
    currentModel: String,
    onModeChange: (String) -> Unit,
    onModelChange: (String) -> Unit
) {
    val modes = listOf("Fast", "Planning")
    val models = listOf("gpt-4o", "claude-3-5-sonnet", "gemini-1.5-pro", "o1-preview")
    
    var showModelMenu by remember { mutableStateOf(false) }

    Surface(
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mode Selector
            modes.forEach { mode ->
                FilterChip(
                    selected = currentMode == mode,
                    onClick = { onModeChange(mode) },
                    label = { Text(mode) }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Model Selector
            Box {
                FilterChip(
                    selected = true,
                    onClick = { showModelMenu = true },
                    label = { Text(currentModel.ifEmpty { "Select Model" }) },
                    trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) }
                )
                
                DropdownMenu(
                    expanded = showModelMenu,
                    onDismissRequest = { showModelMenu = false }
                ) {
                    models.forEach { model ->
                        DropdownMenuItem(
                            text = { Text(model) },
                            onClick = {
                                onModelChange(model)
                                showModelMenu = false
                            },
                            leadingIcon = if (currentModel == model) {
                                { Icon(Icons.Default.Done, contentDescription = null) }
                            } else null
                        )
                    }
                }
            }
        }
    }
}
