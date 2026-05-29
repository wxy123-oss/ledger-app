package com.example.ledger.voice

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.StorageService

class SpeechRecognizerManager(private val context: Context) {

    companion object {
        private const val SAMPLE_RATE = 16000f
        private const val MAX_RECORD_SECONDS = 5
        private const val SILENCE_THRESHOLD = 500
        private const val SILENCE_DURATION_MS = 800
    }

    private var model: Model? = null
    private var recognizer: Recognizer? = null

    fun isAvailable(): Boolean {
        return try {
            getModel() != null
        } catch (_: Exception) {
            false
        }
    }

    private fun getModel(): Model? {
        if (model != null) return model
        return try {
            val path = StorageService.sync(context, "vosk-model-small-cn-0.22.zip", "vosk-model-small-cn-0.22")
            Model(path).also { model = it }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun listen(): String? = withContext(Dispatchers.IO) {
        val voskModel = getModel() ?: return@withContext null
        recognizer = Recognizer(voskModel, SAMPLE_RATE)

        val bufferSize = AudioRecord.getMinBufferSize(
            SAMPLE_RATE.toInt(),
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        var recorder: AudioRecord? = null
        try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SAMPLE_RATE.toInt(),
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize * 2
            )

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recognizer?.close()
                return@withContext null
            }

            val buffer = ShortArray(bufferSize)
            recorder.startRecording()

            val startTime = System.currentTimeMillis()
            var lastSoundTime = startTime
            var finalResult: String? = null

            while (System.currentTimeMillis() - startTime < MAX_RECORD_SECONDS * 1000) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    val rms = rms(buffer, read)
                    if (rms > SILENCE_THRESHOLD) {
                        lastSoundTime = System.currentTimeMillis()
                    }

                    if (recognizer?.acceptWaveForm(buffer, read) == true) {
                        val json = recognizer?.finalResult ?: ""
                        finalResult = parseVoskResult(json)
                        break
                    }

                    if (System.currentTimeMillis() - lastSoundTime > SILENCE_DURATION_MS) {
                        val partialJson = recognizer?.finalResult ?: ""
                        finalResult = parseVoskResult(partialJson)
                        if (finalResult.isNullOrEmpty()) {
                            val pj = recognizer?.partialResult ?: ""
                            finalResult = parseVoskPartial(pj)
                        }
                        break
                    }
                }
            }

            if (finalResult.isNullOrEmpty()) {
                val json = recognizer?.finalResult ?: ""
                finalResult = parseVoskResult(json)
                if (finalResult.isNullOrEmpty()) {
                    finalResult = parseVoskPartial(recognizer?.partialResult ?: "")
                }
            }

            finalResult
        } catch (e: Exception) {
            null
        } finally {
            recorder?.apply {
                stop()
                release()
            }
            recognizer?.close()
            recognizer = null
        }
    }

    fun releaseModel() {
        recognizer?.close()
        recognizer = null
        model?.close()
        model = null
    }

    private fun rms(buffer: ShortArray, length: Int): Double {
        var sum = 0.0
        for (i in 0 until length) {
            sum += (buffer[i] * buffer[i]).toDouble()
        }
        return Math.sqrt(sum / length)
    }

    private fun parseVoskResult(json: String): String? {
        if (json.isBlank()) return null
        val textRegex = Regex(""""text"\s*:\s*"(.*?)"""")
        val match = textRegex.find(json) ?: return null
        val text = match.groupValues[1].replace("\\\"", "\"").replace("\\n", "\n")
        return text.trim().ifBlank { null }
    }

    private fun parseVoskPartial(json: String): String? {
        if (json.isBlank()) return null
        val partialRegex = Regex(""""partial"\s*:\s*"(.*?)"""")
        val match = partialRegex.find(json) ?: return null
        val text = match.groupValues[1].replace("\\\"", "\"").replace("\\n", "\n")
        return text.trim().ifBlank { null }
    }
}
