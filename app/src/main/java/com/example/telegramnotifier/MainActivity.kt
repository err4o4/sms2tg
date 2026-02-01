package com.example.telegramnotifier

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("tg_prefs", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etBotToken = findViewById<EditText>(R.id.etBotToken)
        val etChatId = findViewById<EditText>(R.id.etChatId)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        // Load saved values
        etBotToken.setText(prefs.getString("bot_token", "") ?: "")
        etChatId.setText(prefs.getString("chat_id", "") ?: "")

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            prefs.edit()
                .putString("bot_token", etBotToken.text.toString().trim())
                .putString("chat_id", etChatId.text.toString().trim())
                .apply()
            tvStatus.text = "Saved ✅"
        }

        findViewById<Button>(R.id.btnNotifAccess).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<Button>(R.id.btnTest).setOnClickListener {
            val token = prefs.getString("bot_token", "") ?: ""
            val chatId = prefs.getString("chat_id", "") ?: ""
            if (token.isBlank() || chatId.isBlank()) {
                tvStatus.text = "Enter token + chat id first."
            } else {
                TelegramSender.send(this, "✅ Test message from your phone")
                tvStatus.text = "Sent test (check Telegram)."
            }
        }
    }
}
