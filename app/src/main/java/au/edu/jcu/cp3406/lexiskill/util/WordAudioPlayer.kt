package au.edu.jcu.cp3406.lexiskill.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale

class WordAudioPlayer(context: Context) {
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var mediaPlayer: MediaPlayer? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setSpeechRate(0.85f)
                isTtsReady = true
            }
        }
    }

    fun speakWord(word: String, audioUrl: String?) {
        stopMediaPlayer()
        val normalizedUrl = when {
            audioUrl.isNullOrBlank() -> null
            audioUrl.startsWith("//") -> "https:$audioUrl"
            else -> audioUrl
        }

        if (normalizedUrl != null) {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(normalizedUrl)
                    setOnPreparedListener { start() }
                    setOnErrorListener { _, _, _ ->
                        speakWithTts(word)
                        true
                    }
                    prepareAsync()
                }
                return
            } catch (_: Exception) {
            }
        }
        speakWithTts(word)
    }

    private fun speakWithTts(word: String) {
        if (isTtsReady) {
            tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "lexi_word_$word")
        }
    }

    private fun stopMediaPlayer() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    fun release() {
        stopMediaPlayer()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}