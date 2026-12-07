package com.example.game

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class TitleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_title)

        val etName = findViewById<EditText>(R.id.etPlayerName)
        val btnStart = findViewById<Button>(R.id.btnStart)

        btnStart.setOnClickListener {
            val name = etName.text.toString().trim().ifEmpty { "Player 1" }
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("PLAYER_NAME", name)
            startActivity(intent)
        }
    }
}