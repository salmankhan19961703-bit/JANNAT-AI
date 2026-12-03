package com.salman.jannatai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var voiceResult: ((String) -> Unit)? = null
    private lateinit var tts: TextToSpeech
    private val voiceLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) voiceResult?.invoke(text)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts.language = Locale("hi", "IN")
        }
        setContent {
            JannatApp(
                onSpeak = { text -> tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jannat_reply") },
                onListen = { callback ->
                    voiceResult = callback
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "JANNAT से बोलकर बात करें")
                    }
                    try { voiceLauncher.launch(intent) } catch (_: Exception) { callback("इस फोन पर Voice Input उपलब्ध नहीं है।") }
                }
            )
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}

data class ChatMessage(val text: String, val fromUser: Boolean)
data class Integration(val name: String, val group: String, val method: String, val note: String)

private val integrations = listOf(
    Integration("OpenAI", "AI Models", "Secure server API", "Use an OpenAI API key on your backend."),
    Integration("Google Gemini", "AI Models", "Secure server API", "Use a Gemini API key on your backend."),
    Integration("Anthropic Claude", "AI Models", "Secure server API", "Requires Anthropic API access."),
    Integration("Mistral AI", "AI Models", "Secure server API", "Requires Mistral API access."),
    Integration("Groq", "AI Models", "Secure server API", "Requires Groq API access."),
    Integration("Instagram", "Social", "Official OAuth/API", "Only approved account features; no password collection."),
    Integration("Facebook", "Social", "Official Meta OAuth/API", "Meta permissions and app review may be required."),
    Integration("WhatsApp Business", "Social", "Official Cloud API", "Business messaging rules and verified setup apply."),
    Integration("Telegram", "Social", "Official Bot API", "Bot API supports bot-approved actions."),
    Integration("YouTube", "Social", "Google OAuth/API", "Approved channel and video scopes only."),
    Integration("X", "Social", "Official API/OAuth", "Features depend on API access tier."),
    Integration("LinkedIn", "Social", "Official OAuth/API", "Requires approved developer permissions.")
)

@Composable
fun JannatApp(onSpeak: (String) -> Unit, onListen: ((String) -> Unit) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("jannat_settings", 0) }
    var backendUrl by remember { mutableStateOf(prefs.getString("backend_url", "") ?: "") }
    var backendToken by remember { mutableStateOf(prefs.getString("backend_token", "") ?: "") }
    var provider by remember { mutableStateOf(prefs.getString("provider", "openai") ?: "openai") }
    var saveHistory by remember { mutableStateOf(prefs.getBoolean("save_history", true)) }
    var memoryNote by remember { mutableStateOf(prefs.getString("memory_note", "") ?: "") }
    val messages = remember {
        mutableStateListOf<ChatMessage>().apply {
            if (saveHistory) {
                val raw = prefs.getString("history", "[]") ?: "[]"
                try {
                    val arr = org.json.JSONArray(raw)
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(ChatMessage(o.optString("text"), o.optBoolean("user")))
                    }
                } catch (_: Exception) {}
            }
            if (isEmpty()) add(ChatMessage("नमस्ते! मैं JANNAT AI हूँ। मैं आपकी बात समझने, जानकारी देने और सुरक्षित तरीके से कामों में मदद करने के लिए तैयार हूँ।", false))
        }
    }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Integration?>(null) }
    val scope = rememberCoroutineScope()
    val gold = Color(0xFFE4BD72)
    val bg = Color(0xFF0B1020)

    fun persist() {
        if (saveHistory) {
            val arr = org.json.JSONArray()
            messages.takeLast(200).forEach { m ->
                arr.put(org.json.JSONObject().put("text", m.text).put("user", m.fromUser))
            }
            prefs.edit().putString("history", arr.toString()).apply()
        } else prefs.edit().remove("history").apply()
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = gold, background = bg, surface = Color(0xFF151D31))) {
        Column(Modifier.fillMaxSize().background(bg).padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("JANNAT AI", color = gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("Knowledge • Caring • Voice • Personal Assistant", color = Color.LightGray, fontSize = 11.sp)
                }
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = gold)
            }
            Spacer(Modifier.height(10.dp))
            TabRow(selectedTabIndex = tab, containerColor = bg, contentColor = gold) {
                listOf("Chat", "Connect", "Memory", "Settings").forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title, fontSize = 11.sp) })
                }
            }
            Spacer(Modifier.height(10.dp))
            when (tab) {
                0 -> {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        items(messages) { msg ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start) {
                                Surface(color = if (msg.fromUser) Color(0xFF35445F) else Color(0xFF1A2940), shape = RoundedCornerShape(16.dp), modifier = Modifier.widthIn(max = 310.dp)) {
                                    Text(msg.text, color = Color.White, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                        if (busy) item { Text("JANNAT जवाब तैयार कर रही है…", color = gold) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(Color(0xFF182238), RoundedCornerShape(24.dp)).padding(6.dp)) {
                        IconButton(onClick = { onListen { spoken -> input = (input + " " + spoken).trim() } }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = gold)
                        }
                        BasicTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f).padding(8.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
                            decorationBox = { inner -> if (input.isEmpty()) Text("अपना सवाल लिखें…", color = Color.Gray); inner() })
                        IconButton(enabled = input.isNotBlank() && !busy, onClick = {
                            val q = input.trim(); input = ""; messages.add(ChatMessage(q, true)); persist(); busy = true
                            scope.launch {
                                val answer = AiGateway.reply(q, provider, backendUrl, backendToken, memoryNote)
                                messages.add(ChatMessage(answer, false)); persist(); busy = false
                            }
                        }) { Icon(Icons.Default.Send, contentDescription = "Send", tint = gold) }
                    }
                    Text("Voice सुनने के लिए माइक, जवाब सुनने के लिए Settings में Voice Output दबाएँ।", color = Color.Gray, fontSize = 10.sp)
                }
                1 -> {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        item { Text("AI MODELS", color = gold, fontWeight = FontWeight.Bold) }
                        items(integrations.filter { it.group == "AI Models" }) { IntegrationRow(it) { selected = it } }
                        item { Spacer(Modifier.height(8.dp)); Text("SOCIAL PLATFORMS", color = gold, fontWeight = FontWeight.Bold) }
                        items(integrations.filter { it.group == "Social" }) { IntegrationRow(it) { selected = it } }
                        item { Text("ये Connect विकल्प official API/OAuth setup की जानकारी देते हैं। वास्तविक account linking के लिए provider approval और backend OAuth flow अभी बनाना होगा।", color = Color.LightGray, fontSize = 11.sp) }
                    }
                }
                2 -> {
                    Text("PERSONAL MEMORY", color = gold, fontWeight = FontWeight.Bold)
                    Text("यह नोट इसी फोन में सेव होगा और AI को हर सवाल के साथ भेजा जाएगा। संवेदनशील जानकारी न लिखें।", color = Color.LightGray, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = memoryNote, onValueChange = { memoryNote = it }, modifier = Modifier.fillMaxWidth().weight(1f), label = { Text("JANNAT को मेरे बारे में क्या याद रखना चाहिए?") })
                    Button(onClick = { prefs.edit().putString("memory_note", memoryNote).apply() }, modifier = Modifier.fillMaxWidth()) { Text("Save Memory") }
                    OutlinedButton(onClick = { memoryNote = ""; prefs.edit().remove("memory_note").apply() }, modifier = Modifier.fillMaxWidth()) { Text("Delete Memory") }
                }
                3 -> {
                    Text("AI & APP SETTINGS", color = gold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("AI Provider", color = Color.White)
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }) { Text(provider.uppercase() + "  ▾") }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("openai", "gemini", "claude", "mistral", "groq").forEach { p ->
                                DropdownMenuItem(text = { Text(p.uppercase()) }, onClick = { provider = p; prefs.edit().putString("provider", p).apply(); expanded = false })
                            }
                        }
                    }
                    OutlinedTextField(value = backendUrl, onValueChange = { backendUrl = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Secure Backend HTTPS URL") }, placeholder = { Text("https://your-domain/chat") })
                    OutlinedTextField(value = backendToken, onValueChange = { backendToken = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Private Backend Bearer Token") })
                    Button(onClick = { prefs.edit().putString("backend_url", backendUrl.trim()).putString("backend_token", backendToken.trim()).apply() }, modifier = Modifier.fillMaxWidth()) { Text("Save Backend Settings") }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = saveHistory, onCheckedChange = {
                            saveHistory = it; prefs.edit().putBoolean("save_history", it).apply()
                            if (!it) { prefs.edit().remove("history").apply() }
                        })
                        Text("इस फोन में Chat History सेव करें", color = Color.White, fontSize = 12.sp)
                    }
                    Button(onClick = { messages.lastOrNull { !it.fromUser }?.let { onSpeak(it.text) } }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("Last Answer सुनें")
                    }
                    Text("API keys यहाँ न डालें। उन्हें केवल सुरक्षित server environment में रखें।", color = Color(0xFFFFCC80), fontSize = 11.sp)
                }
            }
        }
        if (selected != null) {
            val item = selected!!
            AlertDialog(onDismissRequest = { selected = null }, title = { Text(item.name) },
                text = { Column { Text(item.method, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)); Text(item.note); Spacer(Modifier.height(8.dp)); Text("यह catalog entry है। वास्तविक OAuth/API connection अभी backend integration के बाद उपलब्ध होगा।", color = Color.Gray, fontSize = 12.sp) } },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("समझ गया") } })
        }
    }
}

@Composable
fun IntegrationRow(item: Integration, onClick: () -> Unit) {
    Surface(color = Color(0xFF182238), shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(item.method, color = Color.LightGray, fontSize = 10.sp)
            }
            Button(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("Connect", fontSize = 11.sp) }
        }
    }
}
