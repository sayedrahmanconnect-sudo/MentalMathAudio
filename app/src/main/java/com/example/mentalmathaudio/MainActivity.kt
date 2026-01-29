package com.example.mentalmathaudio

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.children
import com.example.mentalmathaudio.R
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class MainActivity : AppCompatActivity() {

    private lateinit var audioPlayer: AudioPlayer
    private var currentQuestion: Question? = null
    private var score = 0
    private var totalAttempts = 0
    private var sessionStartTime = 0L
    private var currentInput = ""
    
    // UI Elements
    private lateinit var tvScore: TextView
    private lateinit var tvInput: TextView
    private lateinit var btnStart: Button
    private lateinit var btnSettings: Button
    private lateinit var btnReplay: ImageButton
    private lateinit var ivFeedback: ImageView
    private lateinit var gridLayout: GridLayout
    private lateinit var btnSubmit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply Theme
        val prefs = getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
        val isDark = prefs.getBoolean("dark_mode", false)
        if (isDark) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }
        
        setContentView(R.layout.activity_main)

        audioPlayer = AudioPlayer(this)

        // Initialize Views
        tvScore = findViewById(R.id.tvScore)
        tvInput = findViewById(R.id.tvInput)
        btnStart = findViewById(R.id.btnStart)
        btnSettings = findViewById(R.id.btnSettings)
        btnReplay = findViewById(R.id.btnReplay)
        ivFeedback = findViewById(R.id.ivFeedback)
        gridLayout = findViewById(R.id.gridLayout)
        btnSubmit = findViewById(R.id.btnSubmit)

        setupKeypad()

        btnSettings.setOnClickListener {
            startActivity(android.content.Intent(this, SettingsActivity::class.java))
        }

        btnStart.setOnClickListener {
            startGame()
        }
// ...

        btnReplay.setOnClickListener {
            currentQuestion?.let { q ->
                audioPlayer.playSequence(q.getAudioSequence())
            }
        }
        
        btnSubmit.setOnClickListener {
            checkAnswer()
        }

        // Initial State
        setGameActive(false)
    }

    override fun onResume() {
        super.onResume()
        // If the game is not active, or if we want to valid settings change...
        // Ideally, if settings changed, we should probably reset/restart or at least apply to next question.
        // For simplicity and "fix everything perfectly", let's just update the difficulty display or invalidate current question if it hasn't started?
        // Actually, easiest valid UX: If user went to settings, they likely want to apply changes.
        // Let's just update the score/mode display if we had one.
        // But the user reported "it test me with easy problems only".
        // This implies even after changing, it stays easy.
        
        // Let's force a reload of preferences into a variable?
        // No, nextQuestion reads it freshly every time.
        // But if the user hit "Start" -> "Easy" question generates.
        // User plays... then hits "Settings" -> Changes to "Hard".
        // User hits "Back".
        // Use is still on the "Easy" question. They answer it.
        // The NEXT question should be "Hard".
        
        // If the user says "it test me with easy only", maybe they expect the CURRENT question to change?
        // Or maybe my saving logic is flawed in SettingsActivity? "selectedDifficulty" vs prefs.
        
        // Let's debug by showing a Toast of the current difficulty when a question starts.
    }

    private fun setupKeypad() {
        // Loop through children of gridLayout to find buttons
        // Logic: Buttons with numbers set text. 'Del' deletes.
        for (i in 0 until gridLayout.childCount) {
            val view = gridLayout.getChildAt(i)
            if (view is Button && view.id != R.id.btnSubmit) {
                view.setOnClickListener {
                    val text = view.text.toString()
                    if (text == "Del") {
                        if (currentInput.isNotEmpty()) {
                            currentInput = currentInput.dropLast(1)
                        }
                    } else {
                        currentInput += text
                    }
                    updateInputDisplay()
                }
            }
        }
    }

    private fun updateInputDisplay() {
        tvInput.text = if (currentInput.isEmpty()) "..." else currentInput
    }

    private fun startGame() {
        score = 0
        totalAttempts = 0
        sessionStartTime = System.currentTimeMillis()
        updateScore()
        setGameActive(true)
        nextQuestion()
    }

    private fun setGameActive(active: Boolean) {
        btnStart.visibility = if (active) View.GONE else View.VISIBLE
        gridLayout.visibility = if (active) View.VISIBLE else View.GONE
        btnReplay.visibility = if (active) View.VISIBLE else View.GONE
        tvInput.visibility = if (active) View.VISIBLE else View.GONE
        ivFeedback.visibility = View.INVISIBLE
        
        if (!active) {
            currentInput = ""
            updateInputDisplay()
            audioPlayer.stop()
        }
    }
    
    private fun updateScore() {
        tvScore.text = "Score: $score"
    }


    private fun nextQuestion() {
        currentInput = ""
        updateInputDisplay()
        ivFeedback.visibility = View.INVISIBLE
        
        val prefs = getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
        val difficulty = prefs.getString("difficulty", "Easy") ?: "Easy"
        
        val operations = mutableSetOf<Operation>()
        if (prefs.getBoolean("op_add", true)) operations.add(Operation.ADDITION)
        if (prefs.getBoolean("op_sub", true)) operations.add(Operation.SUBTRACTION)
        if (prefs.getBoolean("op_mult", false)) operations.add(Operation.MULTIPLICATION)
        if (prefs.getBoolean("op_div", false)) operations.add(Operation.DIVISION)

        if (operations.isEmpty()) operations.add(Operation.ADDITION) // Fallback

        // Debug/Feedback for user
        Toast.makeText(this, "Mode: $difficulty", Toast.LENGTH_SHORT).show()

        currentQuestion = MathQuestionGenerator.generateQuestion(difficulty, operations)

        // Play Audio
        // Delay slightly to ensure previous audio is fully cleared if needed
        audioPlayer.stop()
        
        currentQuestion?.let { q ->
            audioPlayer.playSequence(q.getAudioSequence())
        }
    }

    private fun checkAnswer() {
        val q = currentQuestion ?: return
        
        // Stop any question audio immediately
        audioPlayer.stop()
        
        val userAnswer = currentInput.toIntOrNull()
        
        if (userAnswer == null) {
            Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show()
            return
        }

        if (userAnswer == q.answer) {
            // Correct
            score++
            totalAttempts++
            updateScore()
            showFeedback(true)
            audioPlayer.playSequence(listOf("feedback/correct.wav", "sounds/success.wav")) // Assuming generic names
            
            Handler(Looper.getMainLooper()).postDelayed({
                nextQuestion()
            }, 2000)
        } else {
            // Wrong
            totalAttempts++
            showFeedback(false)
            // Play "Wrong", then REPLAY the question.
            val feedbackSeq = mutableListOf("feedback/wrong.wav") // "Wrong!"
            // Original question audio
            q.getAudioSequence().forEach { feedbackSeq.add(it) }
            
            audioPlayer.playSequence(feedbackSeq)
            
            // Do NOT go to next question automatically? Or give them a chance to retry?
            // "tell the problem again"... usually implies retry.
            // Let's clear input and let them try again.
            // Remove the auto-next-question handler.
            
            currentInput = ""
            updateInputDisplay()
            
            // Re-enable input after a short delay?
            // Nothing needed, just don't advance.
        }
    }

    private fun showFeedback(isCorrect: Boolean) {
        ivFeedback.visibility = View.VISIBLE
        if (isCorrect) {
            ivFeedback.setImageResource(android.R.drawable.checkbox_on_background)
        } else {
            ivFeedback.setImageResource(android.R.drawable.ic_delete)
        }
    }

    override fun onStop() {
        super.onStop()
        audioPlayer.stop()
        saveSession()
    }

    private fun saveSession() {
        if (totalAttempts > 0) {
            val db = AppDatabase.getDatabase(this)
            val sessionTime = System.currentTimeMillis() - sessionStartTime
            
            val prefs = getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
            val difficulty = prefs.getString("difficulty", "Easy") ?: "Easy"
            
            val session = SessionEntity(
                correctCount = score,
                totalAttempts = totalAttempts,
                totalTimeMs = sessionTime,
                difficulty = difficulty
            )
            
            lifecycleScope.launch(Dispatchers.IO) {
                db.sessionDao().insert(session)
            }
        }
    }
}
