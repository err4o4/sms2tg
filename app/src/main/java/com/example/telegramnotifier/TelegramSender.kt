package com.example.telegramnotifier

import android.content.Context
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

object TelegramSender {
    private val client = OkHttpClient()

    fun send(context: Context, text: String) {
        val prefs = context.getSharedPreferences("tg_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("bot_token", "") ?: return
        val chatId = prefs.getString("chat_id", "") ?: return
        if (token.isBlank() || chatId.isBlank()) return

        val url = "https://api.telegram.org/bot$token/sendMessage"
        val json = """
            {
              "chat_id": "$chatId",
              "text": ${text.toJson()},
              "disable_web_page_preview": true
            }
        """.trimIndent()

        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val req = Request.Builder().url(url).post(body).build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) { response.close() }
        })
    }
}

private fun String.toJson(): String =
    "\"" + replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n") + "\""
