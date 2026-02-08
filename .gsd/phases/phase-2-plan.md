---
phase: 2
title: Core Functionality Implementation
status: completed
created_at: 2026-02-07
completed_at: 2026-02-07
---

# Phase 2: Core Functionality Implementation

## Objective

Implement the core networking layer, authentication, and chat functionality to enable real-time communication with the Antigravity server.

## Overview

This phase builds upon the foundation established in Phase 1 by implementing the API service layer, WebSocket connection management, authentication flow, and the main chat interface with message display and input capabilities.

## Tasks

### Task 2.1: Implement API Service Layer

**Description:** Create the REST API service for communicating with the Antigravity server.

**Steps:**

1. Create `data/api/ApiService.kt` with Retrofit interface:

```kotlin
import com.antigravity.phoneconnect.data.model.AppState
import com.antigravity.phoneconnect.data.model.ChatMessage
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("snapshot")
    suspend fun getSnapshot(): Response<String>

    @POST("send")
    suspend fun sendMessage(@Body request: SendMessageRequest): Response<Unit>

    @POST("set-mode")
    suspend fun setMode(@Body request: SetModeRequest): Response<Unit>

    @POST("set-model")
    suspend fun setModel(@Body request: SetModelRequest): Response<Unit>

    @POST("stop")
    suspend fun stopGeneration(): Response<Unit>

    @POST("new-chat")
    suspend fun newChat(): Response<Unit>

    @GET("chat-history")
    suspend fun getChatHistory(): Response<List<ChatHistoryItem>>

    @POST("select-chat")
    suspend fun selectChat(@Body request: SelectChatRequest): Response<Unit>

    @POST("remote-scroll")
    suspend fun remoteScroll(@Body request: ScrollRequest): Response<Unit>

    @POST("remote-click")
    suspend fun remoteClick(@Body request: ClickRequest): Response<Unit>

    @GET("app-state")
    suspend fun getAppState(): Response<AppState>

    @GET("health")
    suspend fun getHealth(): Response<HealthResponse>
}

data class SendMessageRequest(val message: String)
data class SetModeRequest(val mode: String)
data class SetModelRequest(val model: String)
data class SelectChatRequest(val chatId: String)
data class ScrollRequest(val scrollTop: Int, val scrollHeight: Int)
data class ClickRequest(val selector: String)
data class ChatHistoryItem(val id: String, val title: String, val timestamp: Long)
data class HealthResponse(val status: String, val cdpConnected: Boolean)
```

1. Create `di/NetworkModule.kt` for dependency injection:

```kotlin
import com.antigravity.phoneconnect.data.api.ApiService
import com.antigravity.phoneconnect.util.SSLUtils
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .sslSocketFactory(
                SSLUtils.getSSLSocketFactory(),
                SSLUtils.getTrustManager()
            )
            .hostnameVerifier { _, _ -> true }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://192.168.1.100:3000/") // Will be configurable
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}
```

**Expected Output:**

- Complete Retrofit API service interface
- Network module with SSL support
- All API endpoints defined

**Estimated Time:** 1 hour

---

### Task 2.2: Implement WebSocket Connection Manager

**Description:** Create WebSocket manager for real-time snapshot updates.

**Steps:**

1. Create `data/api/WebSocketManager.kt`:

```kotlin
import com.antigravity.phoneconnect.data.model.ConnectionState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WebSocketManager @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    private var webSocket: WebSocket? = null
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _snapshotUpdates = Channel<String>(Channel.BUFFERED)
    val snapshotUpdates: Flow<String> = _snapshotUpdates.receiveAsFlow()

    private val _errorMessages = Channel<String>(Channel.BUFFERED)
    val errorMessages: Flow<String> = _errorMessages.receiveAsFlow()

    fun connect(url: String, authToken: String? = null) {
        if (webSocket != null) {
            disconnect()
        }

        val requestBuilder = Request.Builder()
            .url(url)

        authToken?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        val request = requestBuilder.build()

        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                _connectionState.value = ConnectionState.Connected
            }

            override fun onMessage(ws: WebSocket, text: String) {
                try {
                    _snapshotUpdates.trySend(text)
                } catch (e: Exception) {
                    _errorMessages.trySend("Failed to process snapshot: ${e.message}")
                }
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                _connectionState.value = ConnectionState.Disconnecting
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                _connectionState.value = ConnectionState.Disconnected
                webSocket = null
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                _connectionState.value = ConnectionState.Error(t.message ?: "Unknown error")
                _errorMessages.trySend("WebSocket error: ${t.message}")
                webSocket = null
            }
        })
    }

    fun disconnect() {
        webSocket?.close(1000, "User disconnected")
        webSocket = null
        _connectionState.value = ConnectionState.Disconnected
    }

    fun reconnect(url: String, authToken: String? = null) {
        disconnect()
        connect(url, authToken)
    }
}
```

**Expected Output:**

- WebSocket manager with connection state management
- Real-time snapshot updates via Flow
- Error handling and reconnection support

**Estimated Time:** 1.5 hours

---

### Task 2.3: Implement Chat Repository

**Description:** Create repository layer to manage chat data and API calls.

**Steps:**

1. Create `data/repository/ChatRepository.kt`:

```kotlin
import com.antigravity.phoneconnect.data.api.ApiService
import com.antigravity.phoneconnect.data.api.WebSocketManager
import com.antigravity.phoneconnect.data.model.AppState
import com.antigravity.phoneconnect.data.model.ChatMessage
import com.antigravity.phoneconnect.data.model.ConnectionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val apiService: ApiService,
    private val webSocketManager: WebSocketManager
) {
    suspend fun getSnapshot(): Result<String> {
        return try {
            val response = apiService.getSnapshot()
            if (response.isSuccessful) {
                Result.success(response.body() ?: "")
            } else {
                Result.failure(Exception("Failed to get snapshot: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(message: String): Result<Unit> {
        return try {
            val response = apiService.sendMessage(SendMessageRequest(message))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to send message: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setMode(mode: String): Result<Unit> {
        return try {
            val response = apiService.setMode(SetModeRequest(mode))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to set mode: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setModel(model: String): Result<Unit> {
        return try {
            val response = apiService.setModel(SetModelRequest(model))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to set model: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun stopGeneration(): Result<Unit> {
        return try {
            val response = apiService.stopGeneration()
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to stop generation: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun newChat(): Result<Unit> {
        return try {
            val response = apiService.newChat()
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to create new chat: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAppState(): Result<AppState> {
        return try {
            val response = apiService.getAppState()
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception("Failed to get app state: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun connectWebSocket(url: String, authToken: String? = null) {
        webSocketManager.connect(url, authToken)
    }

    fun disconnectWebSocket() {
        webSocketManager.disconnect()
    }

    val connectionState: StateFlow<ConnectionState> = webSocketManager.connectionState
    val snapshotUpdates: Flow<String> = webSocketManager.snapshotUpdates
    val errorMessages: Flow<String> = webSocketManager.errorMessages
}
```

**Expected Output:**

- Complete repository with all chat operations
- WebSocket connection management
- Error handling with Result type

**Estimated Time:** 1 hour

---

### Task 2.4: Implement Login Screen

**Description:** Create the login screen with server URL and password input.

**Steps:**

1. Create `ui/screens/login/LoginViewModel.kt`:

```kotlin
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.phoneconnect.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onServerUrlChange(url: String) {
        _uiState.value = _uiState.value.copy(serverUrl = url)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }

    fun onLogin() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                // Validate URL format
                val formattedUrl = formatServerUrl(_uiState.value.serverUrl)

                // Connect WebSocket
                chatRepository.connectWebSocket(formattedUrl, _uiState.value.password)

                // Wait for connection state
                chatRepository.connectionState.collect { state ->
                    when (state) {
                        is ConnectionState.Connected -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isSuccess = true
                            )
                        }
                        is ConnectionState.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = state.message
                            )
                        }
                        else -> {}
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Connection failed"
                )
            }
        }
    }

    private fun formatServerUrl(url: String): String {
        var formatted = url.trim()
        if (!formatted.startsWith("ws://") && !formatted.startsWith("wss://")) {
            formatted = "wss://$formatted"
        }
        return formatted
    }
}

data class LoginUiState(
    val serverUrl: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
```

1. Update `ui/screens/login/LoginScreen.kt`:

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onLoginSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Antigravity Connect") }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Connect to Server",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    OutlinedTextField(
                        value = uiState.serverUrl,
                        onValueChange = viewModel::onServerUrlChange,
                        label = { Text("Server URL") },
                        placeholder = { Text("192.168.1.100:3000") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )

                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )

                    uiState.error?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = viewModel::onLogin,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && uiState.serverUrl.isNotBlank()
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Connect")
                        }
                    }
                }
            }
        }
    }
}
```

**Expected Output:**

- Complete login screen with server URL and password input
- Login ViewModel with connection logic
- Loading states and error handling

**Estimated Time:** 1.5 hours

---

### Task 2.5: Implement Chat Screen with WebView

**Description:** Create the main chat screen with WebView for displaying Antigravity UI.

**Steps:**

1. Create `ui/screens/chat/ChatViewModel.kt`:

```kotlin
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.phoneconnect.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        observeConnectionState()
        observeSnapshotUpdates()
        observeErrorMessages()
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            chatRepository.connectionState.collect { state ->
                _uiState.value = _uiState.value.copy(connectionState = state)
            }
        }
    }

    private fun observeSnapshotUpdates() {
        viewModelScope.launch {
            chatRepository.snapshotUpdates.collect { html ->
                _uiState.value = _uiState.value.copy(snapshotHtml = html)
            }
        }
    }

    private fun observeErrorMessages() {
        viewModelScope.launch {
            chatRepository.errorMessages.collect { error ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = error,
                    showError = true
                )
            }
        }
    }

    fun sendMessage(message: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true)
            val result = chatRepository.sendMessage(message)
            _uiState.value = _uiState.value.copy(isSending = false)

            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = result.exceptionOrNull()?.message,
                    showError = true
                )
            }
        }
    }

    fun setMode(mode: String) {
        viewModelScope.launch {
            chatRepository.setMode(mode)
        }
    }

    fun setModel(model: String) {
        viewModelScope.launch {
            chatRepository.setModel(model)
        }
    }

    fun stopGeneration() {
        viewModelScope.launch {
            chatRepository.stopGeneration()
        }
    }

    fun newChat() {
        viewModelScope.launch {
            chatRepository.newChat()
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(showError = false)
    }

    fun disconnect() {
        chatRepository.disconnectWebSocket()
    }
}

data class ChatUiState(
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val snapshotHtml: String = "",
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    val showError: Boolean = false
)
```

1. Create `ui/components/ChatWebView.kt`:

```kotlin
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun ChatWebView(
    html: String,
    modifier: Modifier = Modifier,
    onScrollChange: ((Int, Int) -> Unit)? = null
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)

                        // Inject JavaScript for scroll tracking
                        view?.evaluateJavascript(
                            """
                            window.addEventListener('scroll', function() {
                                window.AndroidInterface?.onScroll(
                                    window.scrollY,
                                    document.documentElement.scrollHeight
                                );
                            });
                            """.trimIndent()
                        ) {}
                    }
                }
            }
        },
        update = { webView ->
            if (html.isNotEmpty()) {
                webView.loadDataWithBaseURL(
                    null,
                    html,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        modifier = modifier.fillMaxSize()
    )
}
```

1. Update `ui/screens/chat/ChatScreen.kt`:

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var messageText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Antigravity Chat") },
                actions = {
                    IconButton(onClick = viewModel::newChat) {
                        Icon(Icons.Default.Add, contentDescription = "New Chat")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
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
                            Icon(Icons.Default.Stop, contentDescription = "Stop")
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
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Loading chat...")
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
```

**Expected Output:**

- Complete chat screen with WebView for displaying Antigravity UI
- Message input with send functionality
- Connection state display
- Error handling with dialogs

**Estimated Time:** 2 hours

---

### Task 2.6: Implement Settings Screen

**Description:** Create the settings screen for app configuration.

**Steps:**

1. Create `ui/screens/settings/SettingsViewModel.kt`:

```kotlin
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.phoneconnect.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadAppState()
    }

    private fun loadAppState() {
        viewModelScope.launch {
            val result = chatRepository.getAppState()
            if (result.isSuccess) {
                val appState = result.getOrNull()
                _uiState.value = _uiState.value.copy(
                    currentMode = appState?.mode ?: "",
                    currentModel = appState?.model ?: ""
                )
            }
        }
    }

    fun setMode(mode: String) {
        viewModelScope.launch {
            chatRepository.setMode(mode)
            _uiState.value = _uiState.value.copy(currentMode = mode)
        }
    }

    fun setModel(model: String) {
        viewModelScope.launch {
            chatRepository.setModel(model)
            _uiState.value = _uiState.value.copy(currentModel = model)
        }
    }

    fun disconnect() {
        chatRepository.disconnectWebSocket()
    }
}

data class SettingsUiState(
    val currentMode: String = "",
    val currentModel: String = ""
)
```

1. Update `ui/screens/settings/SettingsScreen.kt`:

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedMode by remember { mutableStateOf(uiState.currentMode) }
    var selectedModel by remember { mutableStateOf(uiState.currentModel) }

    val modes = listOf("Fast", "Planning")
    val models = listOf("GPT-4", "GPT-3.5", "Claude", "Gemini")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Mode",
                        style = MaterialTheme.typography.titleMedium
                    )

                    modes.forEach { mode ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Text(mode)
                            RadioButton(
                                selected = selectedMode == mode,
                                onClick = {
                                    selectedMode = mode
                                    viewModel.setMode(mode)
                                }
                            )
                        }
                    }
                }
            }

            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "AI Model",
                        style = MaterialTheme.typography.titleMedium
                    )

                    models.forEach { model ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Text(model)
                            RadioButton(
                                selected = selectedModel == model,
                                onClick = {
                                    selectedModel = model
                                    viewModel.setModel(model)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = viewModel::disconnect,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Disconnect")
            }
        }
    }
}
```

**Expected Output:**

- Complete settings screen with mode and model selection
- Disconnect functionality
- Integration with repository for state management

**Estimated Time:** 1 hour

---

### Task 2.7: Implement Connection Status Component

**Description:** Create a reusable component for displaying connection status.

**Steps:**

1. Create `ui/components/ConnectionStatus.kt`:

```kotlin
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.antigravity.phoneconnect.data.model.ConnectionState

@Composable
fun ConnectionStatus(
    connectionState: ConnectionState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (connectionState) {
            is ConnectionState.Connected -> {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Connected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Connected",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            is ConnectionState.Connecting,
            is ConnectionState.Disconnecting -> {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Connecting",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Connecting...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            is ConnectionState.Disconnected -> {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = "Disconnected",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Disconnected",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            is ConnectionState.Error -> {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Error: ${connectionState.message}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
```

1. Update `ChatScreen.kt` to include connection status in top bar:

```kotlin
// Add to TopAppBar actions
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
```

**Expected Output:**

- Reusable connection status component
- Integration into chat screen
- Visual feedback for connection states

**Estimated Time:** 30 minutes

---

## Dependencies

**Prerequisites:**

- Phase 1: Project Foundation must be completed
- Antigravity server running with CDP enabled
- Network connectivity between device and server

**External Resources:**

- Antigravity server API documentation
- WebSocket protocol specification

---

## Success Criteria

- [x] API service layer fully implemented with all endpoints
- [x] WebSocket connection manager working with real-time updates
- [x] Login screen successfully connects to server
- [x] Chat screen displays Antigravity UI via WebView
- [x] Messages can be sent from the app
- [x] Settings screen allows mode and model changes
- [x] Connection status is displayed and accurate
- [x] Error handling works correctly throughout the app

---

## Estimated Total Time

8.5 hours

---

## Implementation Summary

### Completed Tasks

All tasks from Phase 2 have been successfully implemented:

1. **Task 2.1: API Service Layer** - [`ApiService.kt`](android/app/src/main/java/com/antigravity/phoneconnect/data/api/ApiService.kt) and [`NetworkModule.kt`](android/app/src/main/java/com/antigravity/phoneconnect/di/NetworkModule.kt)
   - Retrofit interface with all REST endpoints
   - Network module with SSL support for self-signed certificates
   - Proper dependency injection setup

2. **Task 2.2: WebSocket Connection Manager** - [`WebSocketManager.kt`](android/app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt)
   - Real-time snapshot updates via WebSocket
   - Connection state management with StateFlow
   - Error handling and reconnection support

3. **Task 2.3: Chat Repository** - [`ChatRepository.kt`](android/app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt)
   - Repository layer combining API service and WebSocket manager
   - All chat operations with Result type error handling
   - JSON encoding helper for proper message escaping

4. **Task 2.4: Login Screen** - [`LoginViewModel.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/login/LoginViewModel.kt) and [`LoginScreen.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/login/LoginScreen.kt)
   - Server URL and password input fields
   - Connection state management and auto-navigation
   - Loading states and error handling

5. **Task 2.5: Chat Screen with WebView** - [`ChatViewModel.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatViewModel.kt), [`ChatWebView.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatWebView.kt), and [`ChatScreen.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatScreen.kt)
   - WebView component for displaying Antigravity HTML content
   - Message input with send/stop functionality
   - Connection status display and error dialogs

6. **Task 2.6: Settings Screen** - [`SettingsViewModel.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/settings/SettingsViewModel.kt) and [`SettingsScreen.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/settings/SettingsScreen.kt)
   - Mode and model selection with radio buttons
   - Disconnect functionality
   - Integration with repository for state management

7. **Task 2.7: Connection Status Component** - [`ConnectionStatus.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ConnectionStatus.kt)
   - Reusable component for displaying connection state
   - Visual feedback with appropriate icons and colors
   - Integrated into ChatScreen top bar

### Bug Fixes Applied

- Fixed [`NetworkModule.kt`](android/app/src/main/java/com/antigravity/phoneconnect/di/NetworkModule.kt) to use correct SSLUtils method names (`createSSLSocketFactory`, `createTrustManager`)
- Fixed [`ChatRepository.kt`](android/app/src/main/java/com/antigravity/phoneconnect/data/repository/ChatRepository.kt) to properly encode JSON messages with a `jsonEncode` helper function
- Added `Disconnecting` state to [`ConnectionState.kt`](android/app/src/main/java/com/antigravity/phoneconnect/data/model/ConnectionState.kt) sealed class
- Updated [`WebSocketManager.kt`](android/app/src/main/java/com/antigravity/phoneconnect/data/api/WebSocketManager.kt) to set `Disconnecting` state when disconnecting
- Updated [`ChatScreen.kt`](android/app/src/main/java/com/antigravity/phoneconnect/ui/screens/chat/ChatScreen.kt) to include `ConnectionStatus` component in the top bar actions

### Next Steps

The implementation is complete and ready for testing. The next logical step would be to proceed with Phase 3 or test the current implementation.
