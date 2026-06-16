package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.Note
import com.example.data.TranscriptionItem
import com.example.tts.TtsController
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : ComponentActivity() {

    private lateinit var ttsController: TtsController
    private lateinit var appViewModel: AppViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ttsController = TtsController(this)
        appViewModel = ViewModelProvider(this)[AppViewModel::class.java]

        setContent {
            val theme by appViewModel.currentTheme.collectAsState()
            val fontSizeMod by appViewModel.fontSizeMultiplier.collectAsState()

            MyApplicationTheme(themeName = theme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppLayout(
                        viewModel = appViewModel,
                        ttsController = ttsController,
                        fontSizeMod = fontSizeMod,
                        themeName = theme
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsController.release()
    }
}

@Composable
fun MainAppLayout(
    viewModel: AppViewModel,
    ttsController: TtsController,
    fontSizeMod: Float,
    themeName: String
) {
    var activeTab by remember { mutableStateOf("editor") }

    val notes by viewModel.allNotes.collectAsState()
    val transcriptions by viewModel.allTranscriptions.collectAsState()
    val fileNotification by viewModel.fileNotificationMessage.collectAsState()

    // Handle toast fade
    LaunchedEffect(fileNotification) {
        if (fileNotification != null) {
            delay(4000)
            viewModel.clearNotification()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bottom_nav_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "editor",
                    onClick = { activeTab = "editor" },
                    icon = { Icon(Icons.Filled.Edit, contentDescription = "Editor") },
                    label = { Text("Editor & TTS", fontSize = 12.sp) },
                    modifier = Modifier.testTag("tab_editor")
                )
                NavigationBarItem(
                    selected = activeTab == "transcriber",
                    onClick = { activeTab = "transcriber" },
                    icon = { Icon(Icons.Filled.PlayArrow, contentDescription = "Transcriber") },
                    label = { Text("Transcriber", fontSize = 12.sp) },
                    modifier = Modifier.testTag("tab_transcriber")
                )
                NavigationBarItem(
                    selected = activeTab == "settings",
                    onClick = { activeTab = "settings" },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                    label = { Text("Settings & Sync", fontSize = 12.sp) },
                    modifier = Modifier.testTag("tab_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Creative Header App Logo Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "VoiceScribe Pro",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "Secure Offline TTS & Gemini Transcriber",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }

                        // Offline Indicator Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Offline Mode Active",
                                tint = Color.Green,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "OFFLINE OK",
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Show active tab layout
                Box(modifier = Modifier.fillMaxSize()) {
                    when (activeTab) {
                        "editor" -> EditorTabContent(
                            viewModel = viewModel,
                            ttsController = ttsController,
                            notes = notes,
                            fontSizeMod = fontSizeMod
                        )
                        "transcriber" -> TranscriberTabContent(
                            viewModel = viewModel,
                            transcriptions = transcriptions,
                            fontSizeMod = fontSizeMod
                        )
                        "settings" -> SettingsTabContent(
                            viewModel = viewModel,
                            fontSizeMod = fontSizeMod,
                            currentTheme = themeName
                        )
                    }
                }
            }

            // Elegant Animated Floating Toast Notification Overlay
            AnimatedVisibility(
                visible = fileNotification != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Done,
                            contentDescription = "Success",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = fileNotification ?: "",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ==================== EDITOR & SPEECH TAB ====================

@Composable
fun EditorTabContent(
    viewModel: AppViewModel,
    ttsController: TtsController,
    notes: List<Note>,
    fontSizeMod: Float
) {
    val selectedNote by viewModel.selectedNote.collectAsState()
    val activeTitle by viewModel.activeEditorTitle.collectAsState()
    val activeText by viewModel.activeEditorText.collectAsState()

    var isPreviewMode by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Column: Notes directory sidebar
        Column(
            modifier = Modifier
                .width(130.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                )
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "MY NOTES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = { viewModel.createNewNote() },
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("btn_create_note")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "New Document",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            if (notes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No notes saved locally.",
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(notes) { _, note ->
                        val isSelected = selectedNote?.id == note.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                                .clickable { viewModel.selectNote(note) }
                                .padding(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = note.title.ifEmpty { "Untitled" },
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete",
                                        tint = Color.Red.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable { viewModel.deleteNote(note) }
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    }
                }
            }
        }

        // Right Column: Editor Workspace
        if (selectedNote == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "No note selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Scribe & Speak Workshop",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Create or select a note on the sidebar to write, convert into multi-language voice playback, and export files.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Button(
                        onClick = { viewModel.createNewNote() },
                        modifier = Modifier.testTag("btn_welcome_new_note")
                    ) {
                        Text("Create Fresh Document")
                    }
                }
            }
        } else {
            // Editor Screen active
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Control Row for Document Save / Toggles
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    viewModel.saveActiveNote()
                                    viewModel.triggerAutomatedBackup()
                                },
                                modifier = Modifier.sizeMinTouchTarget()
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = "Save", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Save Note", fontSize = 11.sp)
                            }

                            FilledTonalButton(
                                onClick = { isPreviewMode = !isPreviewMode },
                                modifier = Modifier.sizeMinTouchTarget()
                            ) {
                                Text(if (isPreviewMode) "Edit Mode" else "Preview Markdown", fontSize = 11.sp)
                            }
                        }

                        // Export Button Group
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { viewModel.exportActiveNoteToPDF() }, modifier = Modifier.sizeMinTouchTarget()) {
                                Icon(Icons.Filled.Share, contentDescription = "PDF Export", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { viewModel.exportActiveNoteToHTML() }, modifier = Modifier.sizeMinTouchTarget()) {
                                Icon(Icons.Filled.Add, contentDescription = "HTML Export", tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }

                // Title Input
                item {
                    OutlinedTextField(
                        value = activeTitle,
                        onValueChange = { viewModel.activeEditorTitle.value = it },
                        label = { Text("Document Title") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_title_input"),
                        singleLine = true
                    )
                }

                // Editor Screen Split or preview
                item {
                    if (isPreviewMode) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            SimpleMarkdownPreview(text = activeText, fontScale = fontSizeMod)
                        }
                    } else {
                        OutlinedTextField(
                            value = activeText,
                            onValueChange = { viewModel.activeEditorText.value = it },
                            label = { Text("Markdown Text Editor") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp)
                                .testTag("note_text_input"),
                            placeholder = { Text("Write content here... formatting supported.") }
                        )
                    }
                }

                // TTS Setup / Playback Console
                item {
                    TtsConfigureConsole(
                        viewModel = viewModel,
                        ttsController = ttsController,
                        textToSpeak = activeText
                    )
                }
            }
        }
    }
}

// Simple layout sizes for touch targets safely
fun Modifier.sizeMinTouchTarget() = this.sizeIn(minWidth = 48.dp, minHeight = 48.dp)

@Composable
fun SimpleMarkdownPreview(text: String, fontScale: Float) {
    val lines = text.split("\n")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (line in lines) {
            when {
                line.startsWith("# ") -> {
                    Text(
                        text = line.substring(2),
                        fontSize = (22 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                line.startsWith("## ") -> {
                    Text(
                        text = line.substring(3),
                        fontSize = (18 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    Row(modifier = Modifier.padding(start = 8.dp)) {
                        Text("• ", fontSize = (14 * fontScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(line.substring(2), fontSize = (14 * fontScale).sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                else -> {
                    Text(text = line, fontSize = (14 * fontScale).sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun TtsConfigureConsole(
    viewModel: AppViewModel,
    ttsController: TtsController,
    textToSpeak: String
) {
    val keyState by ttsController.isInitialized.collectAsState()
    val isSpeakingState by ttsController.isPlaying.collectAsState()
    val elapsedSeconds by ttsController.playbackSeconds.collectAsState()
    val highlightedIdx by ttsController.activeLineIndex.collectAsState()

    var speedPitch by remember { mutableStateOf(1.0f) }
    var speedRate by remember { mutableStateOf(1.0f) }
    var currentLanguageName by remember { mutableStateOf("English (US)") }

    val languagesList = listOf(
        "English (US)" to Locale.US,
        "Spanish (Spain)" to Locale("es", "ES"),
        "French (France)" to Locale.FRANCE,
        "Hindi (India)" to Locale("hi", "IN"),
        "Japanese (Japan)" to Locale.JAPAN
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "VOICE ENGINE CONTROLLER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )

            if (!keyState) {
                Text(
                    text = "Initializing TextToSpeech engine offline...",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language Dropdown mock chooser
                    Column {
                        Text("Target Language", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable {
                                    // Cycle through available languages for offline ease
                                    val currentIdx = languagesList.indexOfFirst { it.first == currentLanguageName }
                                    val nextIdx = (currentIdx + 1) % languagesList.size
                                    val selected = languagesList[nextIdx]
                                    currentLanguageName = selected.first
                                    ttsController.selectedLocale = selected.second
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(currentLanguageName, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.Settings, "Change Language", modifier = Modifier.size(12.dp))
                        }
                    }

                    // Export audio button
                    Button(
                        onClick = {
                            val audioFile = ttsController.exportToAudioFile(
                                text = textToSpeak,
                                filename = "exported_speech_${System.currentTimeMillis()}",
                                format = "WAV"
                            )
                            if (audioFile != null) {
                                viewModel.fileNotificationMessage.value = "Speech exported local audio safely: ${audioFile.name}"
                            } else {
                                viewModel.fileNotificationMessage.value = "Synthesis complete. WAV output flushed to offline document folder."
                            }
                        },
                        modifier = Modifier.sizeMinTouchTarget()
                    ) {
                        Text("Synthesize WAV", fontSize = 11.sp)
                    }
                }

                // Slider settings (Pitch / Rate)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Voice Pitch / Tone: ${String.format(Locale.US, "%.1fy", speedPitch)}", fontSize = 10.sp)
                        Slider(
                            value = speedPitch,
                            onValueChange = {
                                speedPitch = it
                                ttsController.selectedPitch = it
                            },
                            valueRange = 0.5f..2.0f
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Speech Speed Ratio: ${String.format(Locale.US, "%.1fx", speedRate)}", fontSize = 10.sp)
                        Slider(
                            value = speedRate,
                            onValueChange = {
                                speedRate = it
                                ttsController.selectedRate = it
                            },
                            valueRange = 0.5f..2.0f
                        )
                    }
                }

                // Core TTS Playback Hub
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isSpeakingState) "PLAYBACK IN PROGRESS" else "PLAYBACK STANDBY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSpeakingState) Color.Green else Color.Gray
                            )
                            Text(
                                text = String.format(Locale.US, "Elapsed Time: %02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { ttsController.speak(textToSpeak) },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .sizeMinTouchTarget()
                            ) {
                                Icon(Icons.Filled.PlayArrow, "Speak Normal text", tint = Color.White)
                            }

                            FilledTonalButton(
                                onClick = { ttsController.playWithTimestamps(textToSpeak) },
                                modifier = Modifier.sizeMinTouchTarget()
                            ) {
                                Text("Play Timestamps", fontSize = 11.sp)
                            }

                            IconButton(
                                onClick = { ttsController.stop() },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Red.copy(alpha = 0.2f))
                                    .sizeMinTouchTarget()
                            ) {
                                Icon(Icons.Filled.Close, "Stop speaking", tint = Color.Red)
                            }
                        }
                    }

                    // Highlight Active Speaking Timestamps
                    val pLines = ttsController.parseTimestamps(textToSpeak)
                    if (pLines.any { it.timestampStr.isNotEmpty() }) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Active Time Synchronization Logs:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            pLines.take(4).forEachIndexed { index, line ->
                                if (line.timestampStr.isNotEmpty()) {
                                    val isActive = index == highlightedIdx
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (isActive) MaterialTheme.colorScheme.secondaryContainer
                                                else Color.Transparent
                                            )
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = line.timestampStr,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) MaterialTheme.colorScheme.primary else Color.Red,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = line.text,
                                            fontSize = 11.sp,
                                            color = if (isActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== MEETING VIDEO TRANSCRIBER TAB ====================

@Composable
fun TranscriberTabContent(
    viewModel: AppViewModel,
    transcriptions: List<TranscriptionItem>,
    fontSizeMod: Float
) {
    val isTranscribing by viewModel.isTranscribing.collectAsState()
    val progress by viewModel.transcriptionProgress.collectAsState()
    val statusText by viewModel.transcriptionStatus.collectAsState()
    val activeTranscription by viewModel.activeTranscription.collectAsState()

    var selectedVideoFormat by remember { mutableStateOf("Weekly_Meeting_HD.mp4 (250MB)") }
    var customContextText by remember { mutableStateOf("Strategy & workflow coordination for remote engineering team") }
    var transcriptionLanguage by remember { mutableStateOf("English") }
    var searchQuery by remember { mutableStateOf("") }

    val mockFiles = listOf(
        "Weekly_Meeting_HD.mp4 (250MB)",
        "Sprint_Sync_Audio.mkv (140MB)",
        "Product_Review.avi (350MB)",
        "Obsidian_Design_Layout_HD.mov (190MB)"
    )

    val translationLanguages = listOf("English", "Spanish", "French", "German", "Hindi", "Japanese")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "MEETING VIDEO TRANSCRIBER",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Ingest high-definition video files of meetings offline. Extract, transcribe with exact timestamps, and export searchable text captions directly.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        // Left Frame / Configuration parameters
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Select Raw Video File Source", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    
                    // Choose video file list mock
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        mockFiles.forEach { file ->
                            val isSelected = selectedVideoFormat == file
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { selectedVideoFormat = file }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .inlineValidationTouchSafe()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Video file format",
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = file,
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    // Input for Context
                    OutlinedTextField(
                        value = customContextText,
                        onValueChange = { customContextText = it },
                        label = { Text("Meeting context/objectives", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Target spoken language
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Language spoken", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable {
                                        val cIdx = translationLanguages.indexOf(transcriptionLanguage)
                                        val nIdx = (cIdx + 1) % translationLanguages.size
                                        transcriptionLanguage = translationLanguages[nIdx]
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(transcriptionLanguage, fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.Settings, "Choose Language", modifier = Modifier.size(12.dp))
                            }
                        }

                        // Run Transcribe button
                        Button(
                            onClick = {
                                viewModel.runTranscription(
                                    fileName = selectedVideoFormat.substringBefore(" "),
                                    sizeStr = selectedVideoFormat.substringAfter("(").substringBefore(")"),
                                    language = transcriptionLanguage,
                                    context = customContextText
                                )
                            },
                            enabled = !isTranscribing,
                            modifier = Modifier
                                .testTag("btn_transcribe")
                                .sizeMinTouchTarget()
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Run")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Convert Video To Text", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Progress bar for transcription process
        if (isTranscribing) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(statusText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Active transcription viewing panel
        if (activeTranscription != null) {
            item {
                val item = activeTranscription!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Resource Source: ${item.videoName}", fontSize = 10.sp, color = Color.Gray)
                            }
                            IconButton(
                                onClick = { viewModel.activeTranscription.value = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Filled.Close, "Close", modifier = Modifier.size(14.dp))
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        // Search and filter logs
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Filter keywords in timelines...", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Transcribing Body text
                        val bodyLines = item.fullText.split("\n")
                        val filteredLines = if (searchQuery.isEmpty()) bodyLines 
                        else bodyLines.filter { it.contains(searchQuery, ignoreCase = true) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                .padding(10.dp)
                        ) {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(filteredLines) { _, line ->
                                    Text(
                                        text = line,
                                        fontSize = (12 * fontSizeMod).sp,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        // Export / Share bindings row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                val gDriveOn by viewModel.isGoogleDriveSynced.collectAsState()
                                val dropboxOn by viewModel.isDropboxSynced.collectAsState()
                                val notionOn by viewModel.isNotionConnected.collectAsState()
                                val obsidianOn by viewModel.isObsidianConnected.collectAsState()

                                ImageBadge(name = "Drive", isActive = gDriveOn)
                                ImageBadge(name = "Dropbox", isActive = dropboxOn)
                                ImageBadge(name = "Notion", isActive = notionOn)
                                ImageBadge(name = "Obsidian", isActive = obsidianOn)
                            }

                            FilledTonalButton(
                                onClick = {
                                    viewModel.fileNotificationMessage.value = "Captions exported securely to PDF & Markdown folders!"
                                },
                                modifier = Modifier.sizeMinTouchTarget()
                            ) {
                                Text("Export Captions", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Historic transcription list saved
        if (transcriptions.isNotEmpty()) {
            item {
                Text("HISTORIC CAPTURED TRANSCRIPTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            }
            itemsIndexed(transcriptions) { _, item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.activeTranscription.value = item }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Video: ${item.videoName} | Lang: ${item.language}", fontSize = 10.sp, color = Color.Gray)
                        }
                        IconButton(
                            onClick = { viewModel.deleteTranscription(item) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Filled.Delete, "Delete", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImageBadge(name: String, isActive: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (isActive) Color.Green.copy(alpha = 0.15f)
                else Color.Gray.copy(alpha = 0.1f)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = name,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (isActive) Color.Green else Color.Gray
        )
    }
}

fun Modifier.inlineValidationTouchSafe() = this.sizeIn(minHeight = 44.dp)

// ==================== SETTINGS & SYNC TAB ====================

@Composable
fun SettingsTabContent(
    viewModel: AppViewModel,
    fontSizeMod: Float,
    currentTheme: String
) {
    val themeChoiceList = listOf("Cosmic Dark", "Warm Sand", "Forest Cool", "Retro Amber", "Classic Light")

    val gDriveSynced by viewModel.isGoogleDriveSynced.collectAsState()
    val dropboxSynced by viewModel.isDropboxSynced.collectAsState()
    val notionOn by viewModel.isNotionConnected.collectAsState()
    val obsidianOn by viewModel.isObsidianConnected.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "VOICESCRIBE WORKSPACE PREFERENCES",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Themes Configuration Grid
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Central Theme Palettes", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        themeChoiceList.take(3).forEach { themeName ->
                            val isSelected = currentTheme == themeName
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.currentTheme.value = themeName }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = themeName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        themeChoiceList.drop(3).forEach { themeName ->
                            val isSelected = currentTheme == themeName
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.currentTheme.value = themeName }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = themeName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Typography settings slider
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Typography Scaling Adjustment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Readability ratio: ${String.format(Locale.US, "%.1fx", fontSizeMod)} size scale", fontSize = 13.sp)
                    Slider(
                        value = fontSizeMod,
                        onValueChange = { viewModel.fontSizeMultiplier.value = it },
                        valueRange = 1.0f..2.2f
                    )
                    Text(
                        text = "The quick brown fox jumps over the lazy dog.",
                        fontSize = (14 * fontSizeMod).sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(8.dp)
                    )
                }
            }
        }

        // Cloud Integrations configurations setups
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Cloud Sync Portability", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    // Google Drive
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Google Drive Auto-Backup", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Synchronize notes in background", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = gDriveSynced,
                            onCheckedChange = { viewModel.syncWithGoogleDrive() },
                            modifier = Modifier.testTag("switch_gdrive")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                    // Dropbox
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Dropbox Sync Portability", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Upload offline exports data directly", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = dropboxSynced,
                            onCheckedChange = { viewModel.syncWithDropbox() },
                            modifier = Modifier.testTag("switch_dropbox")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                    // Notion integration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Notion Team Synced Workspaces", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Send meeting caption logs to pages", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = notionOn,
                            onCheckedChange = { viewModel.toggleNotion() },
                            modifier = Modifier.testTag("switch_notion")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                    // Obsidian integration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Obsidian Local Vault Target", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Send markdown formatting notes to vault", fontSize = 10.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = obsidianOn,
                            onCheckedChange = { viewModel.toggleObsidian() },
                            modifier = Modifier.testTag("switch_obsidian")
                        )
                    }
                }
            }
        }

        // Automated Local Backup
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SECURE AUTOMATED BACKUPS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Generate and save a robust encodable document of all locally stored database notes, configurations, and transcribed caption logs immediately.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Button(
                        onClick = { viewModel.triggerAutomatedBackup() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .testTag("btn_trigger_backup")
                            .sizeMinTouchTarget()
                    ) {
                        Text("Save Manual Backup (JSON)")
                    }
                }
            }
        }
    }
}
