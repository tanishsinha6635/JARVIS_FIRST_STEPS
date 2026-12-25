package com.jarvis.firststeps

import android.Manifest
import android.content.Intent
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.app.PendingIntent
import android.content.Context
import android.content.BroadcastReceiver
import android.content.res.Configuration
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.SystemClock
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.net.Uri
import android.util.Log
import android.provider.OpenableColumns
import android.speech.tts.TextToSpeech
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.os.Bundle as AndroidBundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import com.jarvis.firststeps.assistant.AssistantCommandEngine
import com.jarvis.firststeps.service.AssistantForegroundService
import com.jarvis.firststeps.settings.AdaptiveProactivityPreferences
import com.jarvis.firststeps.settings.AdaptiveProactivityPreferencesStore
import com.jarvis.firststeps.settings.MoodHandling
import com.jarvis.firststeps.settings.ProactivityLevel
import java.util.Locale
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import android.widget.Toast

private val Navy = Color(0xFF071722)
private val SurfaceCard = Color(0xFF102633)
private val SurfaceAlt = Color(0xFF142F3D)
private val Cyan = Color(0xFF57DDEC)
private val TextMain = Color(0xFFE8F3F5)
private val TextMuted = Color(0xFF9BB2BC)
private val StrokeSoft = Color(0xFF294653)

private enum class Page(val label: String) {
    HOME("Home"), ASSISTANT("Assistant"), TIMETABLE("Schedule"),
    TASKS("Tasks"), FOCUS("Focus"), GYM("Gym"), STUDY("Study"), SETTINGS("Settings")
}

private data class ExerciseOption(val name: String, val category: String, val equipment: String)

private val exerciseCatalog = listOf(
    ExerciseOption("Bench Press", "Chest", "Barbell"),
    ExerciseOption("Incline Bench Press", "Chest", "Barbell"),
    ExerciseOption("Chest Press", "Chest", "Machine"),
    ExerciseOption("Pec Deck Fly", "Chest", "Machine"),
    ExerciseOption("Cable Fly", "Chest", "Cable"),
    ExerciseOption("Push-up", "Chest", "Bodyweight"),
    ExerciseOption("Lat Pulldown", "Back", "Machine"),
    ExerciseOption("Seated Cable Row", "Back", "Cable"),
    ExerciseOption("Chest-Supported Row", "Back", "Machine"),
    ExerciseOption("One-Arm Dumbbell Row", "Back", "Dumbbell"),
    ExerciseOption("Assisted Pull-up", "Back", "Machine"),
    ExerciseOption("Deadlift", "Back", "Barbell"),
    ExerciseOption("Overhead Press", "Shoulders", "Barbell"),
    ExerciseOption("Dumbbell Shoulder Press", "Shoulders", "Dumbbell"),
    ExerciseOption("Lateral Raise", "Shoulders", "Dumbbell"),
    ExerciseOption("Cable Lateral Raise", "Shoulders", "Cable"),
    ExerciseOption("Reverse Pec Deck", "Shoulders", "Machine"),
    ExerciseOption("Face Pull", "Shoulders", "Cable"),
    ExerciseOption("Barbell Curl", "Biceps", "Barbell"),
    ExerciseOption("Dumbbell Curl", "Biceps", "Dumbbell"),
    ExerciseOption("Hammer Curl", "Biceps", "Dumbbell"),
    ExerciseOption("Preacher Curl", "Biceps", "Machine"),
    ExerciseOption("Cable Curl", "Biceps", "Cable"),
    ExerciseOption("Triceps Pushdown", "Triceps", "Cable"),
    ExerciseOption("Overhead Triceps Extension", "Triceps", "Cable"),
    ExerciseOption("Skull Crusher", "Triceps", "EZ Bar"),
    ExerciseOption("Triceps Dip", "Triceps", "Bodyweight"),
    ExerciseOption("Squat", "Legs", "Barbell"),
    ExerciseOption("Leg Press", "Legs", "Machine"),
    ExerciseOption("Leg Extension", "Legs", "Machine"),
    ExerciseOption("Seated Leg Curl", "Legs", "Machine"),
    ExerciseOption("Lying Leg Curl", "Legs", "Machine"),
    ExerciseOption("Romanian Deadlift", "Legs", "Barbell"),
    ExerciseOption("Walking Lunge", "Legs", "Dumbbell"),
    ExerciseOption("Calf Raise", "Legs", "Machine"),
    ExerciseOption("Hip Thrust", "Legs", "Barbell"),
    ExerciseOption("Glute Kickback", "Legs", "Cable"),
    ExerciseOption("Plank", "Core", "Bodyweight"),
    ExerciseOption("Cable Crunch", "Core", "Cable"),
    ExerciseOption("Hanging Knee Raise", "Core", "Bodyweight"),
    ExerciseOption("Ab Crunch", "Core", "Machine"),
    ExerciseOption("Back Extension", "Core", "Bench"),
    ExerciseOption("Treadmill Walk/Run", "Cardio", "Treadmill"),
    ExerciseOption("Stationary Bike", "Cardio", "Bike"),
    ExerciseOption("Elliptical", "Cardio", "Elliptical"),
    ExerciseOption("Rowing Machine", "Cardio", "Machine"),
    ExerciseOption("Pull-up", "Calisthenics", "Pull-up Bar"),
    ExerciseOption("Chin-up", "Calisthenics", "Pull-up Bar"),
    ExerciseOption("Negative Pull-up", "Calisthenics", "Pull-up Bar"),
    ExerciseOption("Australian Row", "Calisthenics", "Low Bar"),
    ExerciseOption("Diamond Push-up", "Calisthenics", "Bodyweight"),
    ExerciseOption("Incline Push-up", "Calisthenics", "Bench"),
    ExerciseOption("Decline Push-up", "Calisthenics", "Bodyweight"),
    ExerciseOption("Pike Push-up", "Calisthenics", "Bodyweight"),
    ExerciseOption("Bench Dip", "Calisthenics", "Bench"),
    ExerciseOption("Bodyweight Squat", "Calisthenics", "Bodyweight"),
    ExerciseOption("Bulgarian Split Squat", "Calisthenics", "Bench"),
    ExerciseOption("Step-up", "Calisthenics", "Bench"),
    ExerciseOption("Glute Bridge", "Calisthenics", "Bodyweight"),
    ExerciseOption("Single-leg Glute Bridge", "Calisthenics", "Bodyweight"),
    ExerciseOption("Calf Raise (Bodyweight)", "Calisthenics", "Bodyweight"),
    ExerciseOption("Hollow Body Hold", "Calisthenics", "Bodyweight"),
    ExerciseOption("Dead Bug", "Calisthenics", "Bodyweight"),
    ExerciseOption("Bird Dog", "Calisthenics", "Bodyweight"),
    ExerciseOption("Side Plank", "Calisthenics", "Bodyweight"),
    ExerciseOption("Mountain Climber", "Calisthenics", "Bodyweight"),
    ExerciseOption("Burpee", "Calisthenics", "Bodyweight"),
    ExerciseOption("Jumping Jack", "Calisthenics", "Bodyweight"),
    ExerciseOption("L-sit Progression", "Calisthenics", "Parallettes"),
    ExerciseOption("Tuck Planche Lean", "Calisthenics", "Parallettes"),
    ExerciseOption("Wall Handstand Hold", "Calisthenics", "Wall"),
    ExerciseOption("Handstand Pike Hold", "Calisthenics", "Bench"),
    ExerciseOption("Hanging Knee Raise", "Calisthenics", "Pull-up Bar")
)

class MainActivity : ComponentActivity() {
    private var pendingServiceStart = false
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (pendingServiceStart &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        ) startAssistantService()
        pendingServiceStart = false
    }
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale.UK
        }
        val prefs = getSharedPreferences("jarvis_settings", MODE_PRIVATE)
        val adaptiveStore = AdaptiveProactivityPreferencesStore(this)

        setContent {
            var page by remember { mutableStateOf(Page.HOME) }
            var assistantOn by remember { mutableStateOf(prefs.getBoolean("assistant_on", false)) }
            var backgroundListening by remember { mutableStateOf(prefs.getBoolean("background_listening", false)) }
            var voiceResponse by remember { mutableStateOf(prefs.getBoolean("voice_response", true)) }
            var command by remember { mutableStateOf("") }
            var aiBackendUrl by remember { mutableStateOf(prefs.getString("ai_backend_url", "") ?: "") }
            val assistantScope = rememberCoroutineScope()
            var reply by remember { mutableStateOf("Good to see you. Your personal system is ready.") }
            var serviceInfo by remember { mutableStateOf("Wake phrase detection is not integrated yet.") }
            var adaptive by remember { mutableStateOf(adaptiveStore.load()) }
            val chatAttachments = remember { mutableStateListOf<String>() }
            val filePicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenMultipleDocuments()
            ) { uris ->
                uris.forEach { uri ->
                    runCatching {
                        contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    val displayName = runCatching {
                        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) cursor.getString(0) else null
                        }
                    }.getOrNull() ?: uri.lastPathSegment ?: "Attached file"
                    val item = "$displayName|$uri"
                    if (chatAttachments.none { it.substringAfter("|") == uri.toString() }) chatAttachments.add(item)
                }
            }

            val timetable = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("timetable_items", emptySet()) ?: emptySet()) } }
            val tasks = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("task_items", emptySet()) ?: emptySet()) } }
            val workouts = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("workout_items", emptySet()) ?: emptySet()) } }
            val studyItems = remember { mutableStateListOf<String>().apply {
                val saved = prefs.getString("study_items_v2", null)
                if (saved != null) runCatching { val arr = org.json.JSONArray(saved); for (i in 0 until arr.length()) add(arr.getString(i)) }
                else addAll(prefs.getStringSet("study_items", emptySet()) ?: emptySet())
            } }

            MaterialTheme(colorScheme = darkColorScheme(
                primary = Cyan, secondary = Color(0xFF53B9C9),
                background = Navy, surface = SurfaceCard, onSurface = TextMain
            )) {
                Column(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0xFF0B202C), Navy))
                    )
                ) {
                    TopHeader(assistantOn)
                    Box(Modifier.weight(1f).imePadding()) {
                    when (page) {
                        Page.HOME -> HomePage(
                            assistantOn, backgroundListening, voiceResponse, serviceInfo,
                            onAssistantToggle = { on ->
                                assistantOn = on
                                prefs.edit().putBoolean("assistant_on", on).apply()
                                if (on) {
                                    val speechReady = SpeechRecognizer.isRecognitionAvailable(this@MainActivity)
                                    serviceInfo = "Offline command engine ready · ${tasks.size} task(s) · ${timetable.size} timetable entr(y/ies) · ${studyItems.size} study record(s) · ${workouts.size} workout record(s) · Speech recognition ${if (speechReady) "available" else "unavailable"} · Online AI not connected."
                                    if (voiceResponse) tts?.speak("JARVIS is active. Offline services are ready. Online conversation is not connected yet.", TextToSpeech.QUEUE_FLUSH, null, "jarvis_startup")
                                    if (backgroundListening) serviceInfo += " Background listening is separately enabled."
                                    else serviceInfo += " Microphone is idle until you press Speak."
                                }
                                if (!on) {
                                    stopService(Intent(this@MainActivity, AssistantForegroundService::class.java))
                                    serviceInfo = "Assistant is switched off."
                                }
                            },
                            onBackgroundChange = {
                                backgroundListening = it
                                prefs.edit().putBoolean("background_listening", it).apply()
                                if (assistantOn && it) requestServiceStart()
                                else if (!it) stopService(Intent(this@MainActivity, AssistantForegroundService::class.java))
                                serviceInfo = if (it) "Preference saved. Wake phrase detection is still pending."
                                else "Background service stopped."
                            },
                            onVoiceChange = {
                                voiceResponse = it
                                prefs.edit().putBoolean("voice_response", it).apply()
                            },
                            onOpen = { page = it },
                            onStatus = { serviceInfo = it }
                        )
                        Page.ASSISTANT -> AssistantPage(
                            command, { command = it }, reply,
                            backendUrl = aiBackendUrl,
                            onBackendUrlChange = { aiBackendUrl = it; prefs.edit().putString("ai_backend_url", it.trim()).apply() },
                            attachments = chatAttachments,
                            onPickFiles = { filePicker.launch(arrayOf("*/*")) },
                            onRemoveAttachment = { item -> chatAttachments.remove(item) },
                            onExecute = {
                                val submitted = command.trim()
                                val result = AssistantCommandEngine.respond(submitted)
                                if (submitted.isNotBlank()) {
                                    val localAnswer = com.jarvis.firststeps.assistant.OfflineDataAssistant.answer(submitted, tasks.toList(), timetable.toList(), studyItems.toList(), workouts.toList())
                                    val isNavigation = result.action != AssistantCommandEngine.Action.NONE
                                    if (localAnswer != null || isNavigation) {
                                        reply = localAnswer ?: result.text
                                        if (voiceResponse) tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
                                    } else if (aiBackendUrl.isBlank()) {
                                        reply = "I can answer supported offline questions and commands. To enable online conversation, add your secure JARVIS backend URL below."
                                    } else {
                                        reply = "Connecting to JARVIS online intelligence…"
                                        assistantScope.launch {
                                            val remote = com.jarvis.firststeps.assistant.RemoteAssistantClient.ask(aiBackendUrl, submitted)
                                            reply = remote.fold(
                                                onSuccess = { it },
                                                onFailure = { "Online AI is unavailable: ${it.message ?: "connection failed"}. Your offline assistant is still available." }
                                            )
                                            if (voiceResponse) tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
                                        }
                                    }
                                }
                                when (result.action) {
                                    AssistantCommandEngine.Action.OPEN_TIMETABLE -> page = Page.TIMETABLE
                                    AssistantCommandEngine.Action.OPEN_GYM -> page = Page.GYM
                                    AssistantCommandEngine.Action.OPEN_FOCUS -> page = Page.FOCUS
                                    AssistantCommandEngine.Action.OPEN_TASKS -> page = Page.TASKS
                                    AssistantCommandEngine.Action.OPEN_STUDY -> page = Page.STUDY
                                    else -> Unit
                                }
                                command = ""
                            }
                        )
                        Page.TIMETABLE -> SmartSchedulePage(
                            entries = timetable,
                            onAdd = { value -> timetable.add(value); prefs.edit().putStringSet("timetable_items", timetable.toSet()).apply() },
                            onDelete = { value -> timetable.remove(value); prefs.edit().putStringSet("timetable_items", timetable.toSet()).apply() }
                        )
                        Page.TASKS -> TaskManagerPage(
                            entries = tasks,
                            onAdd = { title, dueAt, repeat ->
                                val id = System.currentTimeMillis()
                                val record = TaskRecord(id, title, dueAt, false, repeat)
                                tasks.add(record.encode())
                                prefs.edit().putStringSet("task_items", tasks.toSet()).apply()
                                if (dueAt > 0L) {
                                    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                        permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                                    }
                                    scheduleTaskReminder(this@MainActivity, record)
                                }
                            },
                            onToggle = { raw ->
                                val old = TaskRecord.decode(raw)
                                val updated = old.copy(done = !old.done)
                                val index = tasks.indexOf(raw)
                                if (index >= 0) tasks[index] = updated.encode()
                                prefs.edit().putStringSet("task_items", tasks.toSet()).apply()
                                if (updated.done) cancelTaskReminder(this@MainActivity, updated.id)
                                else if (updated.dueAt > System.currentTimeMillis()) scheduleTaskReminder(this@MainActivity, updated)
                            },
                            onDelete = { raw ->
                                val record = TaskRecord.decode(raw)
                                tasks.remove(raw)
                                prefs.edit().putStringSet("task_items", tasks.toSet()).apply()
                                cancelTaskReminder(this@MainActivity, record.id)
                            }
                        )
                        Page.FOCUS -> FocusModePage(
                            onStatus = { serviceInfo = it }
                        )
                        Page.GYM -> GymLibraryPage(
                            entries = workouts,
                            onAdd = { value ->
                                workouts.add(value)
                                prefs.edit().putStringSet("workout_items", workouts.toSet()).apply()
                            },
                            onDelete = { value ->
                                workouts.remove(value)
                                prefs.edit().putStringSet("workout_items", workouts.toSet()).apply()
                            }
                        )
                        Page.STUDY -> StudyTrackerPage(
                            entries = studyItems,
                            onAdd = { value -> studyItems.add(value); prefs.edit().putString("study_items_v2", org.json.JSONArray(studyItems.toList()).toString()).apply() },
                            onDelete = { value -> studyItems.remove(value); prefs.edit().putString("study_items_v2", org.json.JSONArray(studyItems.toList()).toString()).apply() }
                        )
                        Page.SETTINGS -> SettingsPage(
                            preferences = adaptive,
                            onPreferencesChange = {
                                adaptive = it
                                adaptiveStore.save(it)
                            },
                            backgroundListening = backgroundListening,
                            voiceResponse = voiceResponse
                        )
                    }
                    }
                    NavigationBar(
                        containerColor = Color(0xFF081923),
                        contentColor = Cyan,
                        tonalElevation = 0.dp
                    ) {
                        val nav = listOf(
                            Page.HOME to Icons.Default.Home,
                            Page.ASSISTANT to Icons.Default.Mic,
                            Page.TIMETABLE to Icons.Default.CalendarMonth,
                            Page.TASKS to Icons.Default.TaskAlt,
                            Page.FOCUS to Icons.Default.SelfImprovement,
                            Page.GYM to Icons.Default.FitnessCenter,
                            Page.STUDY to Icons.Default.CheckCircle,
                            Page.SETTINGS to Icons.Default.Settings
                        )
                        nav.forEach { (target, icon) ->
                            NavigationBarItem(
                                selected = page == target,
                                onClick = { page = target },
                                icon = { Icon(icon, contentDescription = target.label) },
                                label = { Text(target.label, fontSize = 9.sp, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Cyan,
                                    selectedTextColor = Cyan,
                                    indicatorColor = Color(0xFF183B48),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun requestServiceStart() {
        val missing = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            missing += Manifest.permission.RECORD_AUDIO
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) missing += Manifest.permission.POST_NOTIFICATIONS
        if (missing.isNotEmpty()) {
            pendingServiceStart = true
            permissionLauncher.launch(missing.toTypedArray())
        } else startAssistantService()
    }

    private fun startAssistantService() {
        val intent = Intent(this, AssistantForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ContextCompat.startForegroundService(this, intent)
        else startService(intent)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

@Composable
private fun TopHeader(online: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Image(painterResource(id = R.drawable.jarvis_logo), contentDescription = "JARVIS logo", modifier = Modifier.size(42.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("J.A.R.V.I.S.", color = Cyan, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                Text("FIRST STEPS  /  PERSONAL SYSTEM", color = TextMuted, fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
        Surface(
            color = if (online) Color(0xFF123B42) else Color(0xFF23343D),
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (online) Color(0xFF28717B) else StrokeSoft)
        ) {
            Row(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).background(if (online) Cyan else TextMuted, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(if (online) "ACTIVE" else "STANDBY", color = if (online) Cyan else TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HomePage(
    assistantOn: Boolean,
    backgroundListening: Boolean,
    voiceResponse: Boolean,
    serviceInfo: String,
    onAssistantToggle: (Boolean) -> Unit,
    onBackgroundChange: (Boolean) -> Unit,
    onVoiceChange: (Boolean) -> Unit,
    onOpen: (Page) -> Unit,
    onStatus: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 17.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF28515F))
            ) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(if (assistantOn) "JARVIS ACTIVE · OFFLINE CORE READY" else "SYSTEM STANDBY", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(if (assistantOn) "Ready when you are." else "Your assistant is paused.", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Text("Offline assistant ready · Online AI not connected", color = TextMuted, fontSize = 12.sp)
                        Button(
                            onClick = { onAssistantToggle(!assistantOn) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (assistantOn) Color(0xFF713B47) else Color(0xFF087F98)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(if (assistantOn) "TURN OFF" else "TURN ON", fontWeight = FontWeight.Bold)
                        }
                    }
                    OrbMark(assistantOn)
                }
            }
        }
        item {
            SectionTitle("QUICK ACCESS", "YOUR MODULES")
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                QuickTile("Timetable", Icons.Default.CalendarMonth, Modifier.weight(1f)) { onOpen(Page.TIMETABLE) }
                QuickTile("Tasks", Icons.Default.TaskAlt, Modifier.weight(1f)) { onOpen(Page.TASKS) }
                QuickTile("Gym", Icons.Default.FitnessCenter, Modifier.weight(1f)) { onOpen(Page.GYM) }
            }
        }
        item {
            SectionTitle("ASSISTANT SETTINGS", "CONTROLS")
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(19.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
                Column(Modifier.padding(horizontal = 15.dp)) {
                    CompactSwitch("Background listening", "Wake-word engine pending", backgroundListening, assistantOn, onBackgroundChange)
                    HorizontalDivider(color = StrokeSoft)
                    CompactSwitch("Spoken responses", "Read replies aloud", voiceResponse, true, onVoiceChange)
                }
            }
            Text(serviceInfo, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(19.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("DEVELOPMENT STATUS", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Offline commands and saved-data queries are available. Online conversational AI and wake-word detection are not connected yet.", color = TextMuted, fontSize = 12.sp)
                    TextButton(onClick = { onOpen(Page.SETTINGS) }) { Text("OPEN SETTINGS", color = Cyan) }
                }
            }
        }
    }
}

@Composable
private fun OrbMark(active: Boolean) {
    Box(
        Modifier.size(104.dp).background(Color(0xFF0B2633), CircleShape).border(1.dp, Cyan.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(76.dp).border(1.dp, Cyan.copy(alpha = 0.32f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Mic, null, tint = if (active) Cyan else TextMuted, modifier = Modifier.size(37.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, tag: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Text(tag, color = TextMuted, fontSize = 9.sp)
    }
    Spacer(Modifier.height(7.dp))
}

@Composable
private fun QuickTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(88.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(17.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = Cyan, modifier = Modifier.size(23.dp))
            Spacer(Modifier.height(7.dp))
            Text(label, color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun CompactSwitch(title: String, subtitle: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = TextMuted, fontSize = 10.sp)
        }
        Switch(checked, onChange, enabled = enabled)
    }
}

@Composable
private fun AssistantPage(
    command: String,
    onCommand: (String) -> Unit,
    reply: String,
    backendUrl: String,
    onBackendUrlChange: (String) -> Unit,
    attachments: List<String>,
    onPickFiles: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onExecute: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var listening by remember { mutableStateOf(false) }
    var speechError by remember { mutableStateOf("") }
    var audioLevel by remember { mutableFloatStateOf(0f) }
    val animatedAudioLevel by animateFloatAsState(targetValue = audioLevel, animationSpec = tween(90), label = "mic-level")
    val speechPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startOneShotRecognition(context, { onCommand(it); listening = false; speechError = "" }, { speechError = it; listening = false }, { level -> audioLevel = level })
        else speechError = "Microphone permission was not granted."
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        SectionTitle("JARVIS CONSOLE", "LOCAL COMMANDS")
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("RESPONSE", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(reply, color = TextMain, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onPickFiles, border = androidx.compose.foundation.BorderStroke(1.dp, Cyan)) {
                        Icon(Icons.Default.AttachFile, null, tint = Cyan)
                        Spacer(Modifier.width(6.dp))
                        Text("ATTACH FILES", color = Cyan, fontSize = 11.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("PDF, images, documents and other files", color = TextMuted, fontSize = 9.sp)
                }
                attachments.forEach { attachment ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(attachment.substringBefore("|"), color = TextMain, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onRemoveAttachment(attachment) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove attachment", tint = Color(0xFFFF9CA7))
                        }
                    }
                }
                OutlinedTextField(
                    value = command, onValueChange = onCommand,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Try: open my timetable") },
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Cyan, unfocusedBorderColor = StrokeSoft,
                        focusedTextColor = TextMain, unfocusedTextColor = TextMain,
                        cursorColor = Cyan
                    )
                )
                MicActivityOrb(listening, animatedAudioLevel)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { speechError = ""; audioLevel = 0f; speechPermission.launch(Manifest.permission.RECORD_AUDIO); listening = true }) {
                        Icon(Icons.Default.Mic, contentDescription = "Speak command", tint = Cyan)
                        Spacer(Modifier.width(5.dp)); Text(if (listening) "LISTENING…" else "SPEAK", color = Cyan)
                    }
                    Button(onClick = onExecute, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) {
                    Icon(Icons.Default.Send, null, tint = Navy)
                    Spacer(Modifier.width(6.dp))
                    Text("EXECUTE", color = Navy, fontWeight = FontWeight.Bold)
                    }
                }
                if (speechError.isNotBlank()) Text(speechError, color = Color(0xFFFF9CA7), fontSize = 10.sp)
                Text(if (listening) "MICROPHONE ACTIVE · live input level" else "MICROPHONE IDLE", color = TextMuted, fontSize = 9.sp)
                Text("ONLINE AI BACKEND", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = backendUrl,
                    onValueChange = onBackendUrlChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Secure backend URL") },
                    placeholder = { Text("https://your-server.example.com") },
                    supportingText = { Text("Use your own HTTPS backend. Never paste an API key here.", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = StrokeSoft, focusedTextColor = TextMain, unfocusedTextColor = TextMain)
                )
                Text(if (backendUrl.startsWith("https://")) "Backend address saved · connection checked when you send a message" else "Online AI not configured · offline commands remain available", color = TextMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun MicActivityOrb(listening: Boolean, level: Float) {
    val pulse = if (listening) 1f + level * 0.55f else 1f
    Box(Modifier.fillMaxWidth().height(132.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(112.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }
            .background(Cyan.copy(alpha = if (listening) 0.08f + level * 0.12f else 0.035f), CircleShape)
            .border(1.dp, Cyan.copy(alpha = if (listening) 0.25f + level * 0.45f else 0.18f), CircleShape))
        Box(Modifier.size(78.dp).background(Cyan.copy(alpha = if (listening) 0.10f + level * 0.18f else 0.04f), CircleShape)
            .border(1.dp, Cyan.copy(alpha = 0.65f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Mic, contentDescription = "Microphone activity", tint = if (listening) Cyan else TextMuted, modifier = Modifier.size(30.dp))
        }
        Text(if (listening) "LISTENING" else "READY", color = if (listening) Cyan else TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp))
    }
}

private fun formatTranscript(raw: String): String {
    val clean = raw.trim().replace(Regex("\\s+"), " ")
    if (clean.isBlank()) return clean
    val capitalized = clean.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    if (capitalized.lastOrNull()?.let { it in listOf('.', '?', '!') } == true) return capitalized
    val questionStarts = listOf("who ", "what ", "when ", "where ", "why ", "how ", "can ", "could ", "would ", "is ", "are ", "do ", "does ", "did ", "will ")
    return capitalized + if (questionStarts.any { clean.lowercase(Locale.ROOT).startsWith(it) }) "?" else "."
}

private fun startOneShotRecognition(context: Context, onResult: (String) -> Unit, onError: (String) -> Unit, onLevel: (Float) -> Unit) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) { onError("Speech recognition is unavailable on this device."); return }
    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: AndroidBundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) { onLevel(((rmsdB + 2f) / 14f).coerceIn(0f, 1f)) }
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onError(error: Int) { onError("Couldn't recognise speech (error $error). Try again or type the command."); recognizer.destroy() }
        override fun onResults(results: AndroidBundle?) {
            val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
            if (spoken.isBlank()) onError("No speech was recognised. Please try again.") else onResult(formatTranscript(spoken))
            recognizer.destroy()
        }
        override fun onPartialResults(partialResults: AndroidBundle?) = Unit
        override fun onEvent(eventType: Int, params: AndroidBundle?) = Unit
    })
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
    }
    recognizer.startListening(intent)
}

@Composable
private fun SimpleListPage(
    title: String,
    subtitle: String,
    hint: String,
    entries: List<String>,
    onAdd: (String) -> Unit,
    onDelete: (String) -> Unit,
    emptyText: String
) {
    var input by remember(title) { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(horizontal = 17.dp)) {
        SectionTitle(title.uppercase(), "LOCAL STORAGE")
        Text(subtitle, color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = input, onValueChange = { input = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(hint, fontSize = 12.sp) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = StrokeSoft, focusedTextColor = TextMain, unfocusedTextColor = TextMain, cursorColor = Cyan)
                )
                Button(
                    onClick = { val v = input.trim(); if (v.isNotEmpty()) { onAdd(v); input = "" } },
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan)
                ) {
                    Icon(Icons.Default.Add, null, tint = Navy)
                    Spacer(Modifier.width(5.dp))
                    Text("ADD ENTRY", color = Navy, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        if (entries.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(16.dp)) {
                Text(emptyText, color = TextMuted, modifier = Modifier.fillMaxWidth().padding(18.dp))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                items(entries.toList()) { entry ->
                    Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
                        Row(Modifier.fillMaxWidth().padding(start = 13.dp, end = 5.dp, top = 7.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(entry, color = TextMain, modifier = Modifier.weight(1f), fontSize = 13.sp)
                            TextButton(onClick = { onDelete(entry) }) { Text("REMOVE", color = Color(0xFFFF9CA7), fontSize = 10.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = SurfaceAlt), shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun GymLibraryPage(entries: List<String>, onAdd: (String) -> Unit, onDelete: (String) -> Unit) {
    var category by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<ExerciseOption?>(null) }
    var showMatches by remember { mutableStateOf(false) }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("8") }
    var load by remember { mutableStateOf("") }
    var workoutDate by remember { mutableStateOf(java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(java.util.Date())) }
    val categories = listOf("All", "Chest", "Back", "Shoulders", "Biceps", "Triceps", "Legs", "Core", "Cardio", "Calisthenics")
    val filtered = exerciseCatalog.filter { (category == "All" || it.category == category) && (search.isBlank() || it.name.contains(search, true) || it.equipment.contains(search, true) || it.category.contains(search, true)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
        SectionTitle("GYM & CALISTHENICS", "${exerciseCatalog.size} EXERCISES")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            MetricTile("LOGGED ENTRIES", entries.size.toString(), Modifier.weight(1f))
            MetricTile("WORKOUT DAYS", entries.map { it.substringBefore(" | ") }.distinct().size.toString(), Modifier.weight(1f))
        }
        Text("Search, open an exercise guide, then add it to a dated workout.", color = TextMuted, fontSize = 11.sp)
        Spacer(Modifier.height(7.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it; showMatches = it.isNotBlank() },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search exercises, equipment or type", fontSize = 12.sp) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = StrokeSoft, focusedTextColor = TextMain, unfocusedTextColor = TextMain, cursorColor = Cyan),
            trailingIcon = { Text(if (showMatches) "⌃" else "⌄", color = Cyan, modifier = Modifier.padding(end = 12.dp)) }
        )
        if (showMatches && search.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.heightIn(max = 190.dp)) {
                    filtered.take(7).forEach { exercise ->
                        TextButton(onClick = { selected = exercise; search = exercise.name; showMatches = false }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(exercise.name, color = TextMain, fontSize = 12.sp)
                                Text("${exercise.category} · ${exercise.equipment}", color = TextMuted, fontSize = 9.sp)
                            }
                        }
                    }
                    if (filtered.isEmpty()) Text("No matching exercise", color = TextMuted, modifier = Modifier.padding(12.dp), fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) { items(categories) { item -> FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item, fontSize = 9.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF164653), selectedLabelColor = Cyan)) } }
        if (selected != null) {
            val ex = selected!!
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceAlt), shape = RoundedCornerShape(17.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Cyan), modifier = Modifier.fillMaxWidth().padding(top = 7.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(ex.name, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 15.sp); Text("${ex.category} · ${ex.equipment}", color = TextMuted, fontSize = 10.sp) }
                        TextButton(onClick = { selected = null; search = "" }) { Text("CLOSE", color = Cyan) }
                    }
                    // This labelled form panel is an honest visual guide placeholder, not a claimed real demonstration image.
                    Box(Modifier.fillMaxWidth().height(92.dp).background(Color(0xFF0A202B), RoundedCornerShape(12.dp)).border(1.dp, StrokeSoft, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.FitnessCenter, null, tint = Cyan, modifier = Modifier.size(30.dp)); Text("FORM VISUAL", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text("Exercise illustration slot", color = TextMuted, fontSize = 9.sp) }
                    }
                    Text("HOW TO DO IT", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(formGuide(ex), color = TextMain, fontSize = 11.sp)
                    Text("LEARN IT EASILY", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Start with the easiest controlled variation, practise the movement without added load, use a comfortable range, and increase difficulty gradually only when the movement feels stable. Stop if you feel pain; ask a qualified coach to check your technique.", color = TextMuted, fontSize = 10.sp)
                    OutlinedTextField(value = workoutDate, onValueChange = { workoutDate = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Workout date (YYYY-MM-DD)") }, singleLine = true)
                    OutlinedTextField(sets, { sets = it.filter(Char::isDigit).take(2) }, modifier = Modifier.fillMaxWidth(), label = { Text("Sets") }, singleLine = true)
                    if (ex.equipment.equals("Dumbbell", true)) {
                        Text("LEFT HAND", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(load, { load = it.filter { c -> c.isDigit() || c == '.' }.take(6) }, modifier = Modifier.weight(1f), label = { Text("Weight kg") }, singleLine = true)
                            OutlinedTextField(reps, { reps = it.filter(Char::isDigit).take(3) }, modifier = Modifier.weight(1f), label = { Text("Reps") }, singleLine = true)
                        }
                        Text("RIGHT HAND", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        var rightLoad by remember(ex.name) { mutableStateOf("") }
                        var rightReps by remember(ex.name) { mutableStateOf("8") }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(rightLoad, { rightLoad = it.filter { c -> c.isDigit() || c == '.' }.take(6) }, modifier = Modifier.weight(1f), label = { Text("Weight kg") }, singleLine = true)
                            OutlinedTextField(rightReps, { rightReps = it.filter(Char::isDigit).take(3) }, modifier = Modifier.weight(1f), label = { Text("Reps") }, singleLine = true)
                        }
                        Button(onClick = { onAdd("$workoutDate | ${ex.name} | $sets sets | Left: ${load.ifBlank { "0" }} kg × ${reps} reps | Right: ${rightLoad.ifBlank { "0" }} kg × ${rightReps} reps"); load = "" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) { Text("ADD TO DAY", color = Navy, fontWeight = FontWeight.Bold) }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(reps, { reps = it.filter(Char::isDigit).take(3) }, modifier = Modifier.weight(1f), label = { Text("Reps") }, singleLine = true)
                            OutlinedTextField(load, { load = it.filter { c -> c.isDigit() || c == '.' }.take(6) }, modifier = Modifier.weight(1f), label = { Text("Weight / load kg") }, singleLine = true)
                        }
                        Button(onClick = { onAdd("$workoutDate | ${ex.name} | $sets sets × $reps reps" + if (load.isBlank()) "" else " | $load kg"); load = "" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) { Text("ADD TO DAY", color = Navy, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        } else {
            Text("Choose an exercise from search or browse by category. Select one to see its guide.", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 10.dp))
        }
        Text("DAY-WISE WORKOUT HISTORY", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 9.dp, bottom = 5.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(bottom = 12.dp)) {
            val grouped = entries.groupBy { it.substringBefore(" | ", "Unscheduled") }.toSortedMap(compareByDescending { it })
            grouped.forEach { (date, records) ->
                Text(date, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
                records.forEach { entry -> Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(11.dp)) { Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 3.dp), verticalAlignment = Alignment.CenterVertically) { Text(entry.substringAfter(" | ", entry), color = TextMain, fontSize = 10.sp, modifier = Modifier.weight(1f)); IconButton(onClick = { onDelete(entry) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF9CA7)) } } } }
            }
            if (entries.isEmpty()) Text("No workout days logged yet.", color = TextMuted, fontSize = 11.sp)
        }
    }
}

private fun formGuide(ex: ExerciseOption): String = when (ex.name) {
    "Push-up", "Diamond Push-up", "Incline Push-up", "Decline Push-up" -> "Keep your body in a steady line. Place hands in a comfortable position, brace your middle, lower with control, and press the floor away. Use a wall or incline for an easier version."
    "Pull-up", "Chin-up", "Negative Pull-up", "Assisted Pull-up" -> "Hold the bar securely, keep shoulders controlled, and avoid swinging. Pull smoothly; for a beginner, use assistance or practise a controlled lowering phase with a safe step."
    "Squat", "Bodyweight Squat" -> "Stand with feet comfortably apart. Sit hips down and back while knees track in the direction of toes. Keep the movement controlled and use a chair target or supported squat to learn."
    "Plank", "Side Plank", "Hollow Body Hold" -> "Brace gently and keep a stable, comfortable body position while breathing normally. Begin with a shorter hold or knees-supported version."
    "Deadlift", "Romanian Deadlift" -> "Learn the hip-hinge pattern first with no load or a light practice object. Keep the object close, move from the hips, and maintain a neutral, comfortable spine. Get coaching before heavy loading."
    else -> "Set up the machine or equipment carefully. Use a comfortable range of motion, move smoothly without jerking, and keep the target joints aligned. Start with light resistance and ask a qualified coach to demonstrate the exact setup for this equipment."
}

@Composable
private fun StudyTrackerPage(entries: List<String>, onAdd: (String) -> Unit, onDelete: (String) -> Unit) {
    var date by remember { mutableStateOf(java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(java.util.Date())) }
    var subject by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("30") }
    var notes by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf(false) }
    val subjects = listOf("Mathematics", "Physics", "Chemistry", "Python", "Java", "C++", "AI / ML", "English", "Other")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 15.dp)) {
        SectionTitle("STUDY TRACKER", "DAILY LEARNING")
        val totalStudyMinutes = entries.sumOf { raw -> Regex("(\\d+) min").find(raw)?.groupValues?.get(1)?.toIntOrNull() ?: 0 }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            MetricTile("SESSIONS", entries.size.toString(), Modifier.weight(1f))
            MetricTile("TOTAL STUDY", "${totalStudyMinutes / 60}h ${totalStudyMinutes % 60}m", Modifier.weight(1f))
        }
        Text("Plan and record learning by date, subject and topic.", color = TextMuted, fontSize = 11.sp)
        Spacer(Modifier.height(9.dp))
        OutlinedTextField(value = date, onValueChange = { date = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Study date (YYYY-MM-DD)") }, singleLine = true)
        OutlinedTextField(value = subject, onValueChange = { subject = it; suggestions = it.isNotBlank() }, modifier = Modifier.fillMaxWidth(), label = { Text("Subject") }, placeholder = { Text("Type a subject") }, singleLine = true)
        if (suggestions && subject.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.heightIn(max = 150.dp)) {
                    subjects.filter { it.contains(subject, true) }.forEach { match ->
                        TextButton(onClick = { subject = match; suggestions = false }, modifier = Modifier.fillMaxWidth()) { Text(match, color = TextMain) }
                    }
                }
            }
        }
        OutlinedTextField(value = topic, onValueChange = { topic = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Topic / chapter") }, singleLine = true)
        OutlinedTextField(value = duration, onValueChange = { duration = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Study duration (minutes)") }, singleLine = true)
        OutlinedTextField(value = notes, onValueChange = { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Notes / what you learned (optional)") }, maxLines = 2)
        Button(onClick = { if (subject.isNotBlank() && topic.isNotBlank()) { onAdd("$date | $subject | $topic | ${duration} min" + if (notes.isBlank()) "" else " | $notes"); topic = ""; notes = "" } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) { Text("SAVE STUDY SESSION", color = Navy, fontWeight = FontWeight.Bold) }
        Text("DAY-WISE STUDY HISTORY", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 5.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            entries.groupBy { it.substringBefore(" | ", "Unscheduled") }.toSortedMap(compareByDescending { it }).forEach { (day, records) ->
                Text(day, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                records.forEach { entry -> Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(10.dp)) { Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 3.dp), verticalAlignment = Alignment.CenterVertically) { Text(entry.substringAfter(" | ", entry), color = TextMain, fontSize = 10.sp, modifier = Modifier.weight(1f)); IconButton(onClick = { onDelete(entry) }) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF9CA7)) } } } }
            }
            if (entries.isEmpty()) Text("No study sessions recorded yet.", color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SmartSchedulePage(entries: List<String>, onAdd: (String) -> Unit, onDelete: (String) -> Unit) {
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    var title by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("Monday") }
    var date by remember { mutableStateOf("") }
    var start by remember { mutableStateOf("09:00 AM") }
    var end by remember { mutableStateOf("10:00 AM") }
    var room by remember { mutableStateOf("") }
    var weekly by remember { mutableStateOf(true) }
    var focus by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 15.dp)) {
        SectionTitle("SMART TIMETABLE", "WEEKLY + DATE-SPECIFIC")
        Text("Create recurring classes or one-day schedule changes. Focus Mode can be marked per entry.", color = TextMuted, fontSize = 11.sp)
        Spacer(Modifier.height(9.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft), shape = RoundedCornerShape(17.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Class / activity name") }, singleLine = true)
                Text("DAY OF WEEK", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    items(days) { d -> FilterChip(selected = day == d, onClick = { day = d }, label = { Text(d.take(3), fontSize = 9.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF164653), selectedLabelColor = Cyan)) }
                }
                OutlinedTextField(start, { start = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Start time (e.g. 09:00 AM)") }, singleLine = true)
                OutlinedTextField(end, { end = it }, modifier = Modifier.fillMaxWidth(), label = { Text("End time (e.g. 10:00 AM)") }, singleLine = true)
                OutlinedTextField(date, { date = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Specific date (YYYY-MM-DD, optional)") }, placeholder = { Text("Leave blank for weekly schedule") }, singleLine = true)
                OutlinedTextField(room, { room = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Location / notes (optional)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(weekly && date.isBlank(), { weekly = it }, enabled = date.isBlank())
                    Text("Repeat every week", color = TextMain, fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(focus, { focus = it })
                    Text("Include this class in Focus Mode schedule", color = TextMain, fontSize = 11.sp)
                }
                Button(onClick = {
                    if (title.isNotBlank() && start.isNotBlank() && end.isNotBlank() && (date.isBlank() || date.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))) {
                        val kind = if (date.isBlank()) "WEEKLY" else "DATE"
                        onAdd("$kind | $day | ${date.ifBlank { "Every week" }} | $start-$end | $title" + (if (room.isBlank()) "" else " | $room") + (if (focus) " | Focus Mode" else ""))
                        title = ""; room = ""; date = ""
                    }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) { Text("SAVE SCHEDULE ENTRY", color = Navy, fontWeight = FontWeight.Bold) }
                Text("Use a specific date to create a one-day change or extra class. Weekly entries remain your normal timetable.", color = TextMuted, fontSize = 9.sp)
            }
        }
        Text("SCHEDULE ENTRIES", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 5.dp))
        Column(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            entries.sorted().forEach { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.replace(" | ", "  ·  "), color = TextMain, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(entry) }) { Icon(Icons.Default.Delete, "Remove schedule entry", tint = Color(0xFFFF9CA7)) }
                    }
                }
            }
            if (entries.isEmpty()) Text("No schedule entries yet.", color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FocusModePage(onStatus: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("jarvis_focus", Context.MODE_PRIVATE) }
    val profiles = listOf("Study", "Deep Work", "Reading", "Custom")
    var profile by remember { mutableStateOf(prefs.getString("profile", "Study") ?: "Study") }
    var active by remember { mutableStateOf(prefs.getBoolean("active", false)) }
    var breakUntil by remember { mutableLongStateOf(prefs.getLong("break_until", 0L)) }
    var blocked by remember { mutableStateOf(prefs.getStringSet("blocked_$profile", emptySet())?.toSet() ?: emptySet()) }
    var appChoices by remember { mutableStateOf<List<Pair<String,String>>>(emptyList()) }
    var showApps by remember { mutableStateOf(false) }
    var appSearch by remember { mutableStateOf("") }
    var scheduleEnabled by remember { mutableStateOf(prefs.getBoolean("schedule_enabled", false)) }
    var duration by remember { mutableStateOf("60") }
    var remaining by remember { mutableLongStateOf(0L) }
    LaunchedEffect(profile) {
        blocked = prefs.getStringSet("blocked_$profile", emptySet())?.toSet() ?: emptySet()
    }
    LaunchedEffect(active, breakUntil) {
        while (true) {
            val now = System.currentTimeMillis()
            val sessionEnd = prefs.getLong("session_end", 0L)
            if (active && sessionEnd > 0L && now >= sessionEnd) {
                active = false
                prefs.edit().putBoolean("active", false).putLong("session_end", 0L).apply()
                FocusBlockerService.refresh(context)
                onStatus("Your timed Focus session is complete.")
            }
            if (breakUntil > 0 && now >= breakUntil) {
                breakUntil = 0L
                prefs.edit().putLong("break_until", 0L).putBoolean("active", true).apply()
                active = true
                onStatus("Your temporary break ended. Focus Mode resumed.")
            }
            remaining = if (breakUntil > now) breakUntil-now else 0L
            kotlinx.coroutines.delay(1000)
        }
    }
    fun saveState() {
        prefs.edit().putBoolean("active", active).putString("profile", profile)
            .putStringSet("blocked_$profile", blocked).putBoolean("schedule_enabled", scheduleEnabled).apply()
        FocusBlockerService.refresh(context)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 15.dp)) {
        SectionTitle("FOCUS MODE", "STRICT · PROFILE BASED")
        Text("Block selected apps during focused sessions. Android requires you to enable JARVIS's Accessibility service; you can turn it off anytime in system settings.", color = TextMuted, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft), shape = RoundedCornerShape(17.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("FOCUS PROFILE", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    profiles.forEach { item -> FilterChip(selected = profile == item, onClick = { profile = item; prefs.edit().putString("profile", item).apply() }, label = { Text(item, fontSize = 10.sp) }) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (active) "Focus is active" else "Focus is off", color = if (active) Cyan else TextMain, fontWeight = FontWeight.Bold)
                        Text(if (breakUntil > System.currentTimeMillis()) "Temporary break · ${((breakUntil-System.currentTimeMillis())/60000)+1} min left" else "${blocked.size} apps selected for blocking", color = TextMuted, fontSize = 10.sp)
                    }
                    Switch(checked = active, onCheckedChange = { requested ->
                        if (requested) {
                            active = true; breakUntil = 0L; prefs.edit().putLong("break_until",0L).putLong("session_end",0L).apply(); saveState(); onStatus("$profile Focus Mode activated.")
                        } else if (active) {
                            android.app.AlertDialog.Builder(context)
                                .setTitle("Protected Focus exit")
                                .setMessage("Normal exit requires a deliberate confirmation. Your Focus restrictions will be removed only after the next confirmation.")
                                .setNegativeButton("Keep focusing", null)
                                .setPositiveButton("Continue") { _, _ ->
                                    android.app.AlertDialog.Builder(context)
                                        .setTitle("Confirm deactivation")
                                        .setMessage("Are you sure you want to end this Focus session?")
                                        .setNegativeButton("Cancel", null)
                                        .setPositiveButton("End Focus") { _, _ -> active=false; breakUntil=0L; prefs.edit().putBoolean("active",false).putLong("break_until",0L).putLong("session_end",0L).apply(); saveState(); onStatus("Focus Mode ended after confirmation.") }
                                        .show()
                                }.show()
                        }
                    })
                }
                OutlinedButton(onClick = {
                    val intent = Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                }, modifier = Modifier.fillMaxWidth()) { Text("ENABLE APP-BLOCKING PERMISSION") }
                OutlinedButton(onClick = {
                    val pm = context.packageManager
                    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    @Suppress("DEPRECATION")
                    val resolved = pm.queryIntentActivities(launcher, 0)
                    appChoices = resolved.mapNotNull { ri ->
                        val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                        if (pkg == context.packageName) return@mapNotNull null
                        (ri.loadLabel(pm).toString() to pkg)
                    }.distinctBy { it.second }.sortedBy { it.first.lowercase() }
                    showApps = true
                }, modifier = Modifier.fillMaxWidth()) { Text("CHOOSE APPS TO BLOCK (${blocked.size})") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = scheduleEnabled, onCheckedChange = { scheduleEnabled = it; saveState() })
                    Text("Enable timetable-based Focus Mode (schedule automation setup)", color = TextMain, fontSize = 10.sp)
                }
                Text("Fixed session duration (minutes)", color = TextMuted, fontSize = 10.sp)
                OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit).take(3) }, singleLine = true, modifier = Modifier.fillMaxWidth(), label = { Text("e.g. 45") })
                Button(onClick = {
                    val mins = duration.toLongOrNull()
                    if (mins == null || mins !in 1..240) Toast.makeText(context,"Choose 1–240 minutes",Toast.LENGTH_SHORT).show()
                    else {
                        active = true; breakUntil = 0L
                        prefs.edit().putLong("session_end",System.currentTimeMillis()+mins*60000).putLong("break_until",0L).apply()
                        saveState(); onStatus("$profile Focus Mode started for $mins minutes.")
                        Toast.makeText(context,"Focus session started",Toast.LENGTH_SHORT).show()
                    }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) { Text("START TIMED FOCUS", color = Navy, fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = {
                    if (!active) return@OutlinedButton
                    val confirm = android.app.AlertDialog.Builder(context)
                        .setTitle("Emergency exit")
                        .setMessage("End Focus Mode now? This will be recorded.")
                        .setNegativeButton("Cancel",null)
                        .setPositiveButton("End focus") { _,_ -> active=false; breakUntil=0L; prefs.edit().putLong("break_until",0L).putBoolean("active",false).putInt("overrides",prefs.getInt("overrides",0)+1).apply(); saveState(); onStatus("Focus Mode ended using emergency exit.") }
                        .create()
                    confirm.show()
                }, modifier = Modifier.fillMaxWidth()) { Text("EMERGENCY EXIT · CONFIRM") }
                OutlinedButton(onClick = {
                    if (active) {
                        android.app.AlertDialog.Builder(context).setTitle("Take a temporary break")
                            .setItems(arrayOf("5 minutes","10 minutes","15 minutes")) { _,which ->
                                val mins = listOf(5,10,15)[which]
                                active=false; breakUntil=System.currentTimeMillis()+mins*60000
                                prefs.edit().putLong("break_until",breakUntil).putBoolean("active",false).apply()
                                FocusBlockerService.refresh(context); onStatus("Temporary break started. Focus resumes in $mins minutes.")
                            }.setNegativeButton("Cancel",null).show()
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = active) { Text("TEMPORARY BREAK · AUTO-RESUME") }
                if (remaining > 0L) Text("Resuming in ${remaining/60000}m ${(remaining/1000)%60}s", color = Cyan, fontSize = 11.sp)
                Text("Blocked apps are redirected to the Home screen while Focus is active. Phone/emergency calling remains available. Some system/OEM screens cannot be blocked.", color = TextMuted, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("SESSION SUMMARY", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Emergency exits recorded: ${prefs.getInt("overrides",0)}", color = TextMuted, fontSize = 11.sp)
        if (showApps) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { showApps = false }, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
                Surface(Modifier.fillMaxSize().padding(8.dp), color = Navy, shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text("BLOCKED APPLICATIONS", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold); Text("${blocked.size} selected · $profile profile", color = TextMuted, fontSize = 11.sp) }
                            TextButton(onClick = { showApps = false }) { Text("DONE", color = Cyan) }
                        }
                        OutlinedTextField(value = appSearch, onValueChange = { appSearch = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Search applications") })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { blocked = appChoices.map { it.second }.toSet(); prefs.edit().putStringSet("blocked_$profile", blocked).apply(); FocusBlockerService.refresh(context) }) { Text("SELECT ALL") }
                            TextButton(onClick = { blocked = emptySet(); prefs.edit().putStringSet("blocked_$profile", blocked).apply(); FocusBlockerService.refresh(context) }) { Text("CLEAR ALL") }
                        }
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            items(appChoices.filter { it.first.contains(appSearch, true) || it.second.contains(appSearch, true) }) { (label,pkg) ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = pkg in blocked, onCheckedChange = { checked -> blocked = if (checked) blocked + pkg else blocked - pkg; prefs.edit().putStringSet("blocked_$profile", blocked).apply(); FocusBlockerService.refresh(context) })
                                    Text(label, color = TextMain, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                }
                                HorizontalDivider(color = StrokeSoft)
                            }
                        }
                        Button(onClick = { showApps = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) { Text("SAVE APP SELECTION", color = Navy) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(
    preferences: AdaptiveProactivityPreferences,
    onPreferencesChange: (AdaptiveProactivityPreferences) -> Unit,
    backgroundListening: Boolean,
    voiceResponse: Boolean
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 17.dp)) {
        SectionTitle("PERSONALISATION", "ADAPTIVE BEHAVIOUR")
        Text("Choose how proactive JARVIS may be. These settings are adjustable.", color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(19.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Adaptive proactivity", color = TextMain, fontWeight = FontWeight.SemiBold)
                        Text("Time and activity adaptation foundation", color = TextMuted, fontSize = 10.sp)
                    }
                    Switch(preferences.adaptiveEnabled, {
                        onPreferencesChange(preferences.copy(adaptiveEnabled = it))
                    })
                }
                HorizontalDivider(color = StrokeSoft)
                Text("MAXIMUM PROACTIVITY", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                ProactivityLevel.values().forEach { level ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = preferences.maximumProactivity == level,
                            onClick = { onPreferencesChange(preferences.copy(maximumProactivity = level)) },
                            colors = RadioButtonDefaults.colors(selectedColor = Cyan)
                        )
                        Text(level.name.lowercase().replaceFirstChar { it.uppercase() }, color = TextMain, fontSize = 13.sp)
                    }
                }
                HorizontalDivider(color = StrokeSoft)
                Text("MOOD HANDLING", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                MoodHandling.values().forEach { mode ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = preferences.moodHandling == mode,
                            onClick = { onPreferencesChange(preferences.copy(moodHandling = mode)) },
                            colors = RadioButtonDefaults.colors(selectedColor = Cyan)
                        )
                        Text(
                            when (mode) {
                                MoodHandling.ASK_WHEN_UNCERTAIN -> "Ask me when uncertain"
                                MoodHandling.EXPLICIT_SELECTION_ONLY -> "Only moods I select"
                                MoodHandling.SUGGEST_AND_CONFIRM -> "Suggest, then confirm"
                            },
                            color = TextMain, fontSize = 12.sp
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(17.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("OTHER PREFERENCES", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Background listening: ${if (backgroundListening) "Preference ON" else "OFF"}", color = TextMain, fontSize = 12.sp)
                Text("Spoken responses: ${if (voiceResponse) "ON" else "OFF"}", color = TextMain, fontSize = 12.sp)
                Text("Mood interpretation and adaptive suggestions are not active yet; this screen currently saves your preferences.", color = TextMuted, fontSize = 10.sp)
            }
        }
    }
}

private data class TaskRecord(val id: Long, val title: String, val dueAt: Long, val done: Boolean, val repeat: String = "Never") {
    fun encode(): String = "$id|$dueAt|$done|${Uri.encode(title)}|${Uri.encode(repeat)}"
    companion object {
        fun decode(raw: String): TaskRecord {
            val parts = raw.split("|")
            return try {
                if (parts.size >= 4) TaskRecord(parts[0].toLong(), Uri.decode(parts[3]), parts[1].toLong(), parts[2].toBoolean(), if (parts.size >= 5) Uri.decode(parts[4]) else "Never")
                else TaskRecord(raw.hashCode().toLong(), raw, 0L, false)
            } catch (_: Exception) { TaskRecord(raw.hashCode().toLong(), raw, 0L, false) }
        }
    }
}

@Composable
private fun TaskManagerPage(
    entries: List<String>,
    onAdd: (String, Long, String) -> Unit,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var title by remember { mutableStateOf("") }
    var reminderAt by remember { mutableLongStateOf(0L) }
    var repeat by remember { mutableStateOf("Never") }
    val dateFormat = remember { SimpleDateFormat("EEE, dd MMM · h:mm a", Locale.getDefault()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 16.dp)) {
        SectionTitle("TASKS & REMINDERS", "LOCAL TASKS")
        Text("Plan your work, set optional reminders and track completion.", color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, placeholder = { Text("What do you need to do?") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = StrokeSoft, focusedTextColor = TextMain, unfocusedTextColor = TextMain, cursorColor = Cyan)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = {
                        val cal = Calendar.getInstance()
                        DatePickerDialog(context, { _, y, m, d ->
                            cal.set(Calendar.YEAR, y); cal.set(Calendar.MONTH, m); cal.set(Calendar.DAY_OF_MONTH, d)
                            TimePickerDialog(context, { _, h, min ->
                                cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, min); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                                val selected = cal.timeInMillis
                                if (selected <= System.currentTimeMillis()) {
                                    reminderAt = 0L
                                    Toast.makeText(context, "This time has already passed. Please choose a future time.", Toast.LENGTH_LONG).show()
                                } else reminderAt = selected
                            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
                        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Notifications, null); Spacer(Modifier.width(5.dp)); Text(if (reminderAt > 0L) dateFormat.format(Date(reminderAt)) else "Set reminder", maxLines = 1, fontSize = 11.sp)
                    }
                    if (reminderAt > 0L) TextButton(onClick = { reminderAt = 0L }) { Text("Clear", color = TextMuted) }
                }
                Text("REPEAT TASK", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Never", "Daily", "Weekly", "Monthly").forEach { option ->
                        FilterChip(selected = repeat == option, onClick = { repeat = option }, label = { Text(option, fontSize = 10.sp) })
                    }
                }
                Button(onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        if (reminderAt > 0L && reminderAt <= System.currentTimeMillis()) Toast.makeText(context, "This time has already passed. Please choose a future time.", Toast.LENGTH_LONG).show()
                        else { onAdd(clean, reminderAt, repeat); title = ""; reminderAt = 0L; repeat = "Never" }
                    }
                }, modifier = Modifier.align(Alignment.End), colors = ButtonDefaults.buttonColors(containerColor = Cyan)) {
                    Icon(Icons.Default.Add, null, tint = Navy); Spacer(Modifier.width(5.dp)); Text("ADD TASK", color = Navy, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val decoded = entries.map { it to TaskRecord.decode(it) }.sortedWith(compareBy({ it.second.done }, { if (it.second.dueAt == 0L) Long.MAX_VALUE else it.second.dueAt }))
        val pending = decoded.count { !it.second.done }
        Text("$pending remaining · ${decoded.size - pending} completed", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        if (decoded.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(16.dp)) {
                Text("No tasks yet. Add your first task above.", color = TextMuted, modifier = Modifier.fillMaxWidth().padding(18.dp))
            }
        } else Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
            decoded.forEach { (raw, task) ->
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceCard), shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, StrokeSoft)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = task.done, onCheckedChange = { onToggle(raw) }, colors = CheckboxDefaults.colors(checkedColor = Cyan, uncheckedColor = TextMuted))
                        Column(Modifier.weight(1f)) {
                            Text(task.title, color = if (task.done) TextMuted else TextMain, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text((if (task.dueAt > 0L) "Reminder · ${dateFormat.format(Date(task.dueAt))}" else "No reminder set") + if (task.repeat != "Never") " · ${task.repeat}" else "", color = TextMuted, fontSize = 10.sp)
                        }
                        TextButton(onClick = { onDelete(raw) }) { Icon(Icons.Default.Delete, "Delete task", tint = Color(0xFFFF9CA7)) }
                    }
                }
            }
        }
    }
}

private fun scheduleTaskReminder(context: Context, task: TaskRecord) {
    if (task.dueAt <= System.currentTimeMillis() || task.done) return
    val intent = Intent(context, TaskReminderReceiver::class.java).putExtra("task_title", task.title).putExtra("task_id", task.id).putExtra("task_repeat", task.repeat)
    val pending = PendingIntent.getBroadcast(context, task.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    if (Build.VERSION.SDK_INT >= 31 && alarm.canScheduleExactAlarms()) alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, task.dueAt, pending)
    else alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, task.dueAt, pending)
}

private fun cancelTaskReminder(context: Context, id: Long) {
    val intent = Intent(context, TaskReminderReceiver::class.java)
    val pending = PendingIntent.getBroadcast(context, id.hashCode(), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
    if (pending != null) {
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        pending.cancel()
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "jarvis_task_reminders"
        if (Build.VERSION.SDK_INT >= 26 && manager.getNotificationChannel(channelId) == null) {
            manager.createNotificationChannel(NotificationChannel(channelId, "Task reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Reminders for tasks you create in JARVIS FIRST STEPS"
            })
        }
        val title = intent.getStringExtra("task_title") ?: "Your task is due"
        val notification = androidx.core.app.NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_jarvis_notification)
            .setContentTitle("JARVIS reminder")
            .setContentText(title)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching { manager.notify((intent.getLongExtra("task_id", System.currentTimeMillis())).hashCode(), notification) }
        val repeat = intent.getStringExtra("task_repeat") ?: "Never"
        if (repeat != "Never") {
            val next = Calendar.getInstance().apply {
                timeInMillis = System.currentTimeMillis()
                when (repeat) { "Daily" -> add(Calendar.DAY_OF_YEAR, 1); "Weekly" -> add(Calendar.WEEK_OF_YEAR, 1); "Monthly" -> add(Calendar.MONTH, 1) }
            }.timeInMillis
            val nextIntent = Intent(context, TaskReminderReceiver::class.java).putExtra("task_title", title).putExtra("task_id", intent.getLongExtra("task_id", System.currentTimeMillis())).putExtra("task_repeat", repeat)
            val nextPending = PendingIntent.getBroadcast(context, intent.getLongExtra("task_id", 0L).hashCode(), nextIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (Build.VERSION.SDK_INT >= 31 && alarm.canScheduleExactAlarms()) alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, nextPending)
            else alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, nextPending)
        }
    }
}


class TaskReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != "android.intent.action.MY_PACKAGE_REPLACED") return
        val prefs = context.getSharedPreferences("jarvis_settings", Context.MODE_PRIVATE)
        val rawTasks = prefs.getStringSet("task_items", emptySet()) ?: emptySet()
        rawTasks.forEach { raw ->
            val task = TaskRecord.decode(raw)
            if (!task.done && task.dueAt > System.currentTimeMillis()) scheduleTaskReminder(context, task)
        }
    }
}
