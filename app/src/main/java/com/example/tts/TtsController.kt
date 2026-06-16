package com.example.tts

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.util.*
import java.util.regex.Pattern

data class TimestampedLine(
    val timeSeconds: Int,
    val text: String,
    val timestampStr: String
)

class TtsController(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _playbackSeconds = MutableStateFlow(0)
    val playbackSeconds: StateFlow<Int> = _playbackSeconds

    private val _activeLineIndex = MutableStateFlow(-1)
    val activeLineIndex: StateFlow<Int> = _activeLineIndex

    private var playbackJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // Currently selected parameters
    var selectedLocale: Locale = Locale.US
    var selectedPitch: Float = 1.0f
    var selectedRate: Float = 1.0f

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    Log.d("TtsController", "TTS Started speaking: $utteranceId")
                }

                override fun onDone(utteranceId: String?) {
                    Log.d("TtsController", "TTS Done speaking: $utteranceId")
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    Log.e("TtsController", "TTS Error: $utteranceId")
                }
            })
            _isInitialized.value = true
        } else {
            Log.e("TtsController", "TTS Initialization failed")
            _isInitialized.value = false
        }
    }

    // Speak single text chunk
    fun speak(text: String, stopPrevious: Boolean = true) {
        if (!_isInitialized.value || tts == null) return
        if (stopPrevious) {
            tts?.stop()
        }
        
        applyVoiceSettings()

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "single_speak_${System.currentTimeMillis()}")
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "single_speak")
    }

    fun stop() {
        playbackJob?.cancel()
        tts?.stop()
        _isPlaying.value = false
        _playbackSeconds.value = 0
        _activeLineIndex.value = -1
    }

    private fun applyVoiceSettings() {
        tts?.language = selectedLocale
        tts?.setPitch(selectedPitch)
        tts?.setSpeechRate(selectedRate)
    }

    /**
     * Synthesizes text directly to an audio file
     * Returns the created file, or null if failed
     */
    fun exportToAudioFile(text: String, filename: String, format: String): File? {
        if (!_isInitialized.value || tts == null) return null
        
        val cleanText = parseTimestamps(text).map { it.text }.joinToString(" ")
        val directory = context.getExternalFilesDir("exported_audio") ?: context.filesDir
        if (!directory.exists()) {
            directory.mkdirs()
        }
        
        // Android synthesis outputs encoded WAV / PCM audio
        val ext = when (format.uppercase()) {
            "MP3" -> "mp3"
            "WAV" -> "wav"
            "M4A" -> "m4a"
            else -> "wav"
        }
        
        val outputFile = File(directory, "$filename.$ext")
        applyVoiceSettings()
        
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "export_${System.currentTimeMillis()}")
        }
        
        val result = tts?.synthesizeToFile(cleanText, params, outputFile, "export_uid")
        return if (result == TextToSpeech.SUCCESS) {
            outputFile
        } else {
            null
        }
    }

    /**
     * Parses notes text into lines and extracts timestamps format like [mm:ss] or [hh:mm:ss]
     */
    fun parseTimestamps(text: String): List<TimestampedLine> {
        val lines = text.split("\n")
        val result = mutableListOf<TimestampedLine>()
        
        // Regex matches [00:03] or [01:04:12]
        val pattern = Pattern.compile("\\[(\\d{2}):(\\d{2}):?(\\d{2})?\\]")
        
        for (line in lines) {
            if (line.trim().isEmpty()) continue
            val matcher = pattern.matcher(line)
            if (matcher.find()) {
                val fullTimestamp = matcher.group(0) ?: ""
                val group1 = matcher.group(1)?.toIntOrNull() ?: 0
                val group2 = matcher.group(2)?.toIntOrNull() ?: 0
                val group3 = matcher.group(3)?.toIntOrNull()
                
                val seconds = if (group3 != null) {
                    // It is HH:MM:SS
                    (group1 * 3600) + (group2 * 60) + group3
                } else {
                    // It is MM:SS
                    (group1 * 60) + group2
                }
                
                val speechText = line.replace(fullTimestamp, "").trim()
                result.add(TimestampedLine(seconds, speechText, fullTimestamp))
            } else {
                // Return default non-timestamp line as starting at 0
                result.add(TimestampedLine(0, line.trim(), ""))
            }
        }
        // Return sorted by seconds
        return result.sortedBy { it.timeSeconds }
    }

    /**
     * Starts timestamp speech playback loop
     * Delay schedules are used to play speech chunks and update UI timings
     */
    fun playWithTimestamps(text: String) {
        stop() // Reset previous
        
        val timestampedLines = parseTimestamps(text)
        if (timestampedLines.isEmpty()) return

        _isPlaying.value = true
        _playbackSeconds.value = 0
        
        playbackJob = scope.launch {
            val maxSeconds = (timestampedLines.lastOrNull()?.timeSeconds ?: 0) + 10
            
            for (sec in 0..maxSeconds) {
                if (!isActive) break
                _playbackSeconds.value = sec

                // Catch lines matching current seconds
                val linesToSpeak = timestampedLines.filter { it.timeSeconds == sec }
                for (line in linesToSpeak) {
                    val idx = timestampedLines.indexOf(line)
                    _activeLineIndex.value = idx
                    speak(line.text, stopPrevious = false)
                }

                delay(1000)
            }
            _isPlaying.value = false
            _activeLineIndex.value = -1
        }
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
        scope.cancel()
    }
}
