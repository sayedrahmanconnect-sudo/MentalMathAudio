package com.example.mentalmathaudio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.RadioGroup
import android.widget.RadioButton
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_settings)

            val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)

            // UI Elements
            val rgDifficulty = findViewById<RadioGroup>(R.id.rgDifficulty)
            val btnStats = findViewById<Button>(R.id.btnStats)
            val cbAdd = findViewById<CheckBox>(R.id.cbAdd)
            val cbSub = findViewById<CheckBox>(R.id.cbSub)
            val cbMult = findViewById<CheckBox>(R.id.cbMult)
            val cbDiv = findViewById<CheckBox>(R.id.cbDiv)
            val swDarkMode = findViewById<Switch>(R.id.swDarkMode)
            val btnSave = findViewById<Button>(R.id.btnSave)

            // Load saved state
            val dif = prefs.getString("difficulty", "Easy")
            when (dif) {
                "Medium" -> rgDifficulty.check(R.id.rbMedium)
                "Hard" -> rgDifficulty.check(R.id.rbHard)
                else -> rgDifficulty.check(R.id.rbEasy)
            }

            cbAdd.isChecked = prefs.getBoolean("op_add", true)
            cbSub.isChecked = prefs.getBoolean("op_sub", true)
            cbMult.isChecked = prefs.getBoolean("op_mult", false)
            cbDiv.isChecked = prefs.getBoolean("op_div", false)
            
            // Dark Mode
            val isDark = prefs.getBoolean("dark_mode", false)
            swDarkMode.isChecked = isDark

            // Stats Listener
            btnStats.setOnClickListener {
                 startActivity(Intent(this, StatsActivity::class.java))
            }

            // Save Listener
            btnSave.setOnClickListener {
                if (!cbAdd.isChecked && !cbSub.isChecked && !cbMult.isChecked && !cbDiv.isChecked) {
                    Toast.makeText(this, "Select at least one operation", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Get selected difficulty from RadioGroup
                val selectedDifficulty = when (rgDifficulty.checkedRadioButtonId) {
                    R.id.rbMedium -> "Medium"
                    R.id.rbHard -> "Hard"
                    else -> "Easy"
                }

                prefs.edit()
                    .putString("difficulty", selectedDifficulty)
                    .putBoolean("op_add", cbAdd.isChecked)
                    .putBoolean("op_sub", cbSub.isChecked)
                    .putBoolean("op_mult", cbMult.isChecked)
                    .putBoolean("op_div", cbDiv.isChecked)
                    .putBoolean("dark_mode", swDarkMode.isChecked)
                    .apply()

                // Apply Dark Mode immediately
                if (swDarkMode.isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }

                Toast.makeText(this, "Settings Saved!", Toast.LENGTH_SHORT).show()
                finish()
            }
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Error in onCreate", e)
            Toast.makeText(this, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}
