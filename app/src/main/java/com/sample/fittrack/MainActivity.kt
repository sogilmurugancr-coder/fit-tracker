package com.sample.fittrack

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvSteps: TextView
    private lateinit var tvCalories: TextView
    private lateinit var btnVoice: Button

    private val dataUpdateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == FitTrackManager.ACTION_DATA_UPDATED) {
                updateUi()
            }
        }
    }

    private var speechRecognizer: SpeechRecognizer? = null
    private val recordAudioPermissionCode = 1
    private var isListening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSteps = findViewById(R.id.tvSteps)
        tvCalories = findViewById(R.id.tvCalories)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)
        btnVoice = findViewById(R.id.btnVoice)

        btnStart.setOnClickListener {
            startTracking()
        }

        btnStop.setOnClickListener {
            stopTracking()
        }

        btnVoice.setOnClickListener {
            if (isListening) {
                speechRecognizer?.stopListening()
            } else {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    if (SpeechRecognizer.isRecognitionAvailable(this)) {
                        startSpeechRecognition()
                    } else {
                        Toast.makeText(this, "Speech recognition is not available on this device", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), recordAudioPermissionCode)
                }
            }
        }

        setupSpeechRecognizer()
    }

    private fun setupSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    btnVoice.text = "Listening..."
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                    btnVoice.text = "Voice Command"
                }

                override fun onError(error: Int) {
                    val errorMessage = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                        SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                        SpeechRecognizer.ERROR_NETWORK -> "Network error"
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                        SpeechRecognizer.ERROR_NO_MATCH -> "I didn't catch that. Please try again."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                        SpeechRecognizer.ERROR_SERVER -> "Error from server"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                        else -> "Unknown speech recognizer error"
                    }
                    Toast.makeText(this@MainActivity, errorMessage, Toast.LENGTH_SHORT).show()
                    isListening = false
                    btnVoice.text = "Voice Command"
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    btnVoice.text = "Voice Command"
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (matches != null && matches.isNotEmpty()) {
                        val command = matches[0].lowercase(Locale.ROOT)
                        Toast.makeText(this@MainActivity, "Recognized: '$command'", Toast.LENGTH_LONG).show()
                        when {
                            "\\bstart\\b".toRegex().containsMatchIn(command) -> startTracking()
                            "\\bstop\\b".toRegex().containsMatchIn(command) -> stopTracking()
                            else -> Toast.makeText(this@MainActivity, "Command not recognized", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (matches != null && matches.isNotEmpty()) {
                        val partialText = matches[0]
                        if(partialText.isNotEmpty()) {
                           btnVoice.text = partialText
                        }
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        } else {
            Toast.makeText(this, "Speech recognition is not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say 'start' or 'stop' to control tracking")
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        speechRecognizer?.startListening(intent)
    }

    private fun startTracking() {
        var steps = FitTrackManager.getSteps(this)
        var calories = FitTrackManager.getCalories(this)
        steps += 100
        calories += 5
        FitTrackManager.setSteps(this, steps)
        FitTrackManager.setCalories(this, calories)
        updateUi()
        FitTrackManager.broadcastUpdate(this)
    }

    private fun stopTracking() {
        FitTrackManager.setSteps(this, 0)
        FitTrackManager.setCalories(this, 0)
        updateUi()
        FitTrackManager.broadcastUpdate(this)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == recordAudioPermissionCode) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSpeechRecognition()
            } else {
                Toast.makeText(this, "Permission to record audio denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateUi()
        val intentFilter = IntentFilter(FitTrackManager.ACTION_DATA_UPDATED)
        ContextCompat.registerReceiver(this, dataUpdateReceiver, intentFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(dataUpdateReceiver)
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
    }

    private fun updateUi() {
        val steps = FitTrackManager.getSteps(this)
        val calories = FitTrackManager.getCalories(this)
        tvSteps.text = "Steps: $steps"
        tvCalories.text = "Calories: $calories kcal"
    }
}
