package com.lxobsidian.research

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val Obsidian = Color(0xFF10131B)
private val SurfaceDark = Color(0xFF1D2330)
private val Accent = Color(0xFF76B900)
private val Muted = Color(0xFFA6ADBB)
private val client = OkHttpClient.Builder()
    .connectTimeout(25, TimeUnit.SECONDS)
    .readTimeout(0, TimeUnit.MILLISECONDS)
    .build()

data class ChatMessage(val role: String, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ObsidianResearchApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObsidianResearchApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("obsidian_research", android.content.Context.MODE_PRIVATE) }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "") ?: "") }
    var token by remember { mutableStateOf(prefs.getString("token", "") ?: "") }
    var model by remember { mutableStateOf(prefs.getString("model", "meta/llama-3.1-8b-instruct") ?: "meta/llama-3.1-8b-instruct") }
    var draft by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var activeCall by remember { mutableStateOf<okhttp3.Call?>(null) }
    var userStopped by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    MaterialTheme(colorScheme = darkColorScheme(
        background = Obsidian, surface = SurfaceDark, primary = Accent,
        onBackground = Color.White, onSurface = Color.White, secondary = Muted
    )) {
        Scaffold(
            containerColor = Obsidian,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Obsidian Research", fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
                            Text("Powered by LX Obsidian Labs", color = Muted, fontSize = 11.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { messages.clear(); draft = ""; error = null }) {
                            Icon(Icons.Default.Add, contentDescription = "New chat", tint = Muted)
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Muted)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Obsidian)
                )
            },
            bottomBar = {
                Column(Modifier.fillMaxWidth().background(Obsidian).padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(SurfaceDark, RoundedCornerShape(24.dp)).padding(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 12.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Accent),
                            decorationBox = { inner ->
                                Box {
                                    if (draft.isEmpty()) Text("Ask a research question...", color = Muted, fontSize = 15.sp)
                                    inner()
                                }
                            }
                        )
                        IconButton(
                            onClick = {
                                if (busy) {
                                    userStopped = true
                                    activeCall?.cancel()
                                    busy = false
                                    return@IconButton
                                }
                                val prompt = draft.trim()
                                if (prompt.isEmpty()) return@IconButton
                                draft = ""
                                messages.add(ChatMessage("user", prompt))
                                messages.add(ChatMessage("assistant", ""))
                                error = null
                                userStopped = false
                                busy = true
                                scope.launch {
                                    try {
                                        streamReply(
                                            endpoint, token, model, messages.dropLast(1),
                                            onCallCreated = { call -> withContext(Dispatchers.Main) { activeCall = call } },
                                            onDelta = { part ->
                                                withContext(Dispatchers.Main) {
                                                    val last = messages.lastIndex
                                                    if (last >= 0 && messages[last].role == "assistant") {
                                                        messages[last] = messages[last].copy(text = messages[last].text + part)
                                                    }
                                                }
                                            }
                                        )
                                    } catch (t: Throwable) {
                                        if (!userStopped) error = t.message ?: "The request failed. Check your connection and settings."
                                    } finally {
                                        busy = false
                                        activeCall = null
                                        if (userStopped && messages.lastOrNull()?.let { it.role == "assistant" && it.text.isBlank() } == true) {
                                            messages[messages.lastIndex] = messages.last().copy(text = "Response stopped.")
                                        }
                                    }
                                }
                            }
                        ) {
                            Icon(if (busy) Icons.Default.Stop else Icons.Default.Send,
                                contentDescription = if (busy) "Stop" else "Send",
                                tint = Accent)
                        }
                    }
                    Text("AI responses can contain errors. Verify important claims against original sources.",
                        color = Muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 7.dp))
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (messages.isEmpty()) {
                    Spacer(Modifier.height(64.dp))
                    Text("Research with clarity.", color = Color.White, fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 22.dp))
                    Text("Ask questions, develop ideas, and turn complex information into clear documentation.",
                        color = Muted, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                    Row(Modifier.padding(horizontal = 22.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionChip(onClick = { draft = "Explain a complex topic step by step." }, label = { Text("Explain a topic") })
                        SuggestionChip(onClick = { draft = "Help me structure a research report." }, label = { Text("Draft a report") })
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(messages) { message ->
                        val user = message.role == "user"
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
                            Column(
                                Modifier.widthIn(max = 330.dp)
                                    .background(if (user) Color(0xFF263345) else SurfaceDark, RoundedCornerShape(18.dp))
                                    .padding(horizontal = 15.dp, vertical = 12.dp)
                            ) {
                                Text(if (user) "You" else "Obsidian", color = if (user) Accent else Muted,
                                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(5.dp))
                                Text(message.text.ifEmpty { if (busy) "Thinking…" else "" }, color = Color.White, fontSize = 14.sp, lineHeight = 21.sp)
                            }
                        }
                    }
                }
                LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
                    if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
                }
                error?.let {
                    Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp))
                }
            }
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = { Text("Connection settings") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Connect to your Cloudflare Worker. Your NVIDIA key belongs on the server, never in this app.",
                            color = Muted, fontSize = 12.sp)
                        OutlinedTextField(endpoint, { endpoint = it }, label = { Text("Worker URL") }, singleLine = true)
                        OutlinedTextField(token, { token = it }, label = { Text("App access token") }, singleLine = true)
                        OutlinedTextField(model, { model = it }, label = { Text("NVIDIA model ID") }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putString("endpoint", endpoint.trim().trimEnd('/'))
                            .putString("token", token.trim()).putString("model", model.trim()).apply()
                        showSettings = false
                    }) { Text("Save", color = Accent) }
                },
                dismissButton = { TextButton(onClick = { showSettings = false }) { Text("Cancel") } },
                containerColor = SurfaceDark
            )
        }
    }
}

private suspend fun streamReply(
    endpoint: String,
    token: String,
    model: String,
    history: List<ChatMessage>,
    onCallCreated: suspend (okhttp3.Call) -> Unit,
    onDelta: suspend (String) -> Unit
) = withContext(Dispatchers.IO) {
    require(endpoint.startsWith("https://")) { "Set a valid HTTPS Worker URL in Settings." }
    require(token.isNotBlank()) { "Enter your app access token in Settings." }
    val body = JSONObject().apply {
        put("model", model)
        put("stream", true)
        put("messages", JSONArray().apply {
            history.forEach { put(JSONObject().put("role", it.role).put("content", it.text)) }
        })
        put("temperature", 0.3)
    }.toString().toRequestBody("application/json".toMediaType())
    val request = Request.Builder().url("$endpoint/v1/chat/completions")
        .header("Authorization", "Bearer $token")
        .header("Accept", "text/event-stream")
        .post(body).build()
    val call = client.newCall(request)
    onCallCreated(call)
    call.execute().use { response ->
        if (!response.isSuccessful) {
            val detail = response.body?.string().orEmpty().take(500)
            error("Server returned HTTP ${response.code}: ${detail.ifBlank { response.message }}")
        }
        val source = response.body?.source() ?: error("The server returned an empty response.")
        while (!source.exhausted()) {
            val line = source.readUtf8Line() ?: break
            if (!line.startsWith("data:")) continue
            val payload = line.removePrefix("data:").trim()
            if (payload == "[DONE]") break
            val json = runCatching { JSONObject(payload) }.getOrNull() ?: continue
            val delta = json.optJSONArray("choices")?.optJSONObject(0)
                ?.optJSONObject("delta")?.optString("content").orEmpty()
            if (delta.isNotEmpty() && delta != "null") onDelta(delta)
            json.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }?.let { error(it) }
        }
    }
}
