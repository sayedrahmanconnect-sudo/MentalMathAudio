package com.example.mentalmathaudio

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StatsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        val tvAvgTime = findViewById<TextView>(R.id.tvAvgTime)
        val tvAccuracy = findViewById<TextView>(R.id.tvAccuracy)
        val btnClose = findViewById<Button>(R.id.btnClose)

        btnClose.setOnClickListener { finish() }

        val db = AppDatabase.getDatabase(this)
        
        lifecycleScope.launch(Dispatchers.IO) {
            val avgTime = db.sessionDao().getAverageTimePerQuestion() ?: 0f
            val accuracy = db.sessionDao().getAverageAccuracy() ?: 0f
            
            withContext(Dispatchers.Main) {
                tvAvgTime.text = String.format("%.2f s", avgTime / 1000f) // 2 decimal places
                tvAccuracy.text = String.format("%.1f %%", accuracy)
            }
        }
    }
}
