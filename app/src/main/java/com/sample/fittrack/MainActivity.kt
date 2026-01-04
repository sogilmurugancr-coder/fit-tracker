package com.sample.fittrack

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvSteps: TextView
    private lateinit var tvCalories: TextView

    private val dataUpdateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == FitTrackManager.ACTION_DATA_UPDATED) {
                updateUi()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSteps = findViewById(R.id.tvSteps)
        tvCalories = findViewById(R.id.tvCalories)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)

        btnStart.setOnClickListener {
            var steps = FitTrackManager.getSteps(this)
            var calories = FitTrackManager.getCalories(this)
            steps += 100
            calories += 5
            FitTrackManager.setSteps(this, steps)
            FitTrackManager.setCalories(this, calories)
            updateUi()
            FitTrackManager.broadcastUpdate(this)
        }

        btnStop.setOnClickListener {
            FitTrackManager.setSteps(this, 0)
            FitTrackManager.setCalories(this, 0)
            updateUi()
            FitTrackManager.broadcastUpdate(this)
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

    private fun updateUi() {
        val steps = FitTrackManager.getSteps(this)
        val calories = FitTrackManager.getCalories(this)
        tvSteps.text = "Steps: $steps"
        tvCalories.text = "Calories: $calories kcal"
    }
}
