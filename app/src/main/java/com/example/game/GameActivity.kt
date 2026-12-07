package com.example.game

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    private lateinit var gameContainer: FrameLayout
    private lateinit var meteorView: View
    private lateinit var tvHud: TextView
    private lateinit var gameOverLayout: LinearLayout
    private lateinit var tvFinalScore: TextView

    private var playerName = "Player 1"
    private var score = 0
    private var lives = 3
    private var isGameOver = false
    private var wasHit = false

    private var dropAnimator: ObjectAnimator? = null
    private var hitAnimatorSet: AnimatorSet? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        gameContainer = findViewById(R.id.gameContainer)
        meteorView = findViewById(R.id.meteorView)
        tvHud = findViewById(R.id.tvHud)
        gameOverLayout = findViewById(R.id.gameOverLayout)
        tvFinalScore = findViewById(R.id.tvFinalScore)

        playerName = intent.getStringExtra("PLAYER_NAME") ?: "Player 1"

        if (savedInstanceState != null) {
            score = savedInstanceState.getInt("SCORE", 0)
            lives = savedInstanceState.getInt("LIVES", 3)
            isGameOver = savedInstanceState.getBoolean("GAME_OVER", false)
        } else if (playerName.equals("GODMODE", ignoreCase = true)) {
            lives = 99
        }

        updateHud()

        meteorView.setOnClickListener {
            if (!isGameOver && !wasHit) {
                wasHit = true
                dropAnimator?.cancel()
                score++
                updateHud()
                playExplosionAnimation()
            }
        }

        findViewById<Button>(R.id.btnPlayAgain).setOnClickListener { restartGame() }
        findViewById<Button>(R.id.btnShare).setOnClickListener { shareScore() }

        if (isGameOver) {
            showGameOver()
        } else {
            gameContainer.post { spawnMeteor() }
        }
    }

    private fun spawnMeteor() {
        if (isGameOver || gameContainer.width == 0) return

        wasHit = false
        meteorView.scaleX = 1f
        meteorView.scaleY = 1f
        meteorView.alpha = 1f
        meteorView.visibility = View.VISIBLE

        val maxX = (gameContainer.width - meteorView.width).coerceAtLeast(1)
        meteorView.x = Random.nextInt(0, maxX).toFloat()
        meteorView.y = 0f

        val duration = (2500L - (score * 80L)).coerceAtLeast(800L)

        dropAnimator = ObjectAnimator.ofFloat(
            meteorView, "translationY", 0f, gameContainer.height.toFloat()
        ).apply {
            this.duration = duration
            interpolator = LinearInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (!wasHit && !isGameOver) {
                        lives--
                        updateHud()
                        if (lives <= 0) {
                            showGameOver()
                        } else {
                            spawnMeteor()
                        }
                    }
                }
            })
            start()
        }
    }

    private fun playExplosionAnimation() {
        val scaleX = ObjectAnimator.ofFloat(meteorView, "scaleX", 1f, 2.2f)
        val scaleY = ObjectAnimator.ofFloat(meteorView, "scaleY", 1f, 2.2f)
        val fade = ObjectAnimator.ofFloat(meteorView, "alpha", 1f, 0f)

        hitAnimatorSet = AnimatorSet().apply {
            playTogether(scaleX, scaleY, fade)
            duration = 250L
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (!isGameOver) spawnMeteor()
                }
            })
            start()
        }
    }

    private fun updateHud() {
        tvHud.text = "$playerName | Score: $score | Lives: $lives"
    }

    private fun showGameOver() {
        isGameOver = true
        meteorView.visibility = View.GONE
        tvFinalScore.text = "GAME OVER\n$playerName: $score pts"
        gameOverLayout.visibility = View.VISIBLE
    }

    private fun restartGame() {
        dropAnimator?.cancel()
        hitAnimatorSet?.cancel()
        score = 0
        lives = if (playerName.equals("GODMODE", ignoreCase = true)) 99 else 3
        isGameOver = false
        gameOverLayout.visibility = View.GONE
        updateHud()
        spawnMeteor()
    }

    private fun shareScore() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "$playerName scored $score points in Meteor Tap!")
        }
        startActivity(Intent.createChooser(shareIntent, "Share your score"))
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_game, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_restart) {
            restartGame()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("SCORE", score)
        outState.putInt("LIVES", lives)
        outState.putBoolean("GAME_OVER", isGameOver)
    }

    override fun onDestroy() {
        dropAnimator?.cancel()
        hitAnimatorSet?.cancel()
        super.onDestroy()
    }
}
