package com.puzzle.dotcipher

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.puzzle.dotcipher.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), GameView.GameListener {

    private lateinit var binding: ActivityMainBinding
    private var countDownTimer: CountDownTimer? = null

    private var currentDifficulty = "easy"
    private var currentLevel = 1
    private var attemptCount = 0 // Increments on sudden death failure to generate a brand new word on the SAME level
    private var currentScore = 0
    private var highScore = 0
    private var timeLeftSeconds = 180

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadSavedProgress()
        binding.gameView.listener = this

        // Difficulty Selector Buttons
        binding.btnDiffEasy.setOnClickListener { selectDifficulty("easy") }
        binding.btnDiffMedium.setOnClickListener { selectDifficulty("medium") }
        binding.btnDiffHard.setOnClickListener { selectDifficulty("hard") }

        // Start / Continue Game Button
        binding.btnPlay.setOnClickListener {
            binding.screenTitle.visibility = View.GONE
            binding.screenGame.visibility = View.VISIBLE
            startLevel(currentLevel)
        }

        // Back Button to Return to Menu
        binding.btnBack.setOnClickListener {
            returnToMenu()
        }
    }

    private fun loadSavedProgress() {
        val prefs = getSharedPreferences("DotCipherPrefs", Context.MODE_PRIVATE)
        currentLevel = prefs.getInt("saved_level", 1)
        currentScore = prefs.getInt("saved_score", 0)
        highScore = prefs.getInt("high_score", 0)
        currentDifficulty = prefs.getString("saved_diff", "easy") ?: "easy"

        selectDifficulty(currentDifficulty)
        updateMenuUI()
    }

    private fun saveProgress() {
        val prefs = getSharedPreferences("DotCipherPrefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putInt("saved_level", currentLevel)
            putInt("saved_score", currentScore)
            putInt("high_score", highScore)
            putString("saved_diff", currentDifficulty)
            apply()
        }
    }

    private fun updateMenuUI() {
        binding.tvSavedLevel.text = "Level $currentLevel"
        binding.tvHighScore.text = "$highScore pts"
        binding.tvScore.text = "$currentScore"
    }

    private fun selectDifficulty(diff: String) {
        currentDifficulty = diff
        binding.btnDiffEasy.alpha = if (diff == "easy") 1.0f else 0.5f
        binding.btnDiffMedium.alpha = if (diff == "medium") 1.0f else 0.5f
        binding.btnDiffHard.alpha = if (diff == "hard") 1.0f else 0.5f
    }

    private fun startLevel(level: Int) {
        val target = GameEngine.generateProceduralCipher(level, currentDifficulty, attemptCount)
        binding.tvTargetSequence.text = "CIPHER: ${target.map { it }.joinToString(" - ")}"
        binding.tvLevelBadge.text = "LVL $level"

        binding.gameView.startNewGame(target, currentDifficulty)

        val totalTime = when (currentDifficulty) {
            "easy" -> 180 // 3 Mins
            "medium" -> 120 // 2 Mins
            else -> 60 // 1 Min (Hard)
        }
        startCountdown(totalTime)
    }

    private fun startCountdown(seconds: Int) {
        countDownTimer?.cancel()
        timeLeftSeconds = seconds

        countDownTimer = object : CountDownTimer((seconds * 1000).toLong(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftSeconds = (millisUntilFinished / 1000).toInt()
                val minStr = String.format("%02d", timeLeftSeconds / 60)
                val secStr = String.format("%02d", timeLeftSeconds % 60)
                binding.tvTimer.text = "⏱ $minStr:$secStr"
            }

            override fun onFinish() {
                binding.tvTimer.text = "⏱ 00:00"
                vibratePhone()
                showSuddenDeathDialog("⏱ TIME'S UP!", "The clock expired before completing the cipher. Moving to next puzzle!")
            }
        }.start()
    }

    override fun onProgressUpdate(connectedCount: Int, total: Int) {
        // Dot progress
    }

    // SUDDEN DEATH RULE
    override fun onCollisionStrike(obstacleChar: String) {
        countDownTimer?.cancel()
        vibratePhone()

        showSuddenDeathDialog(
            "❌ SUDDEN DEATH!",
            "You hit '$obstacleChar' in the middle! As per the rules, game over for this word. Moving to the next cipher!"
        )
    }

    override fun onLevelCompleted() {
        countDownTimer?.cancel()

        val pointsEarned = 100 + (timeLeftSeconds * 2)
        currentScore += pointsEarned
        if (currentScore > highScore) highScore = currentScore
        saveProgress()

        binding.tvScore.text = "$currentScore"

        AlertDialog.Builder(this)
            .setTitle("🏆 CIPHER CLEARED!")
            .setMessage("Clean ink trace! You earned +$pointsEarned points.")
            .setCancelable(false)
            .setPositiveButton("ADVANCE TO NEXT LEVEL ▶") { _, _ ->
                currentLevel++
                attemptCount = 0
                saveProgress()
                startLevel(currentLevel)
            }
            .show()
    }

    private fun showSuddenDeathDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("$message\n\n(Level stays Level $currentLevel. Generating a brand new cipher!)")
            .setCancelable(false)
            .setPositiveButton("TRY NEW WORD (SAME LEVEL) ▶") { _, _ ->
                attemptCount++
                startLevel(currentLevel)
            }
            .setNegativeButton("MENU") { _, _ ->
                returnToMenu()
            }
            .show()
    }

    private fun returnToMenu() {
        countDownTimer?.cancel()
        saveProgress()
        binding.screenGame.visibility = View.GONE
        binding.screenTitle.visibility = View.VISIBLE
        updateMenuUI()
    }

    private fun vibratePhone() {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(300)
            }
        } catch (e: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
