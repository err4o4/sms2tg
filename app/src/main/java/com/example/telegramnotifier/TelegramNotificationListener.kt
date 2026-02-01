package com.example.telegramnotifier

import android.app.Notification
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class TelegramNotificationListener : NotificationListenerService() {

    private val client = OkHttpClient()

    override fun onNotificationPosted(sbn: StatusBarNotification) {

        // ✅ ONLY Google Messages
        if (sbn.packageName != "com.google.android.apps.messaging") return

        val extras = sbn.notification.extras ?: return

        // Optional: ignore ongoing notifications
        if ((sbn.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text  = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()

        val content = when {
            bigText.isNotBlank() -> bigText
            text.isNotBlank() -> text
            else -> ""
        }

        if (title.isBlank() && content.isBlank()) return

        val msg = buildString {
            append("💬 Google Messages\n")
            if (title.isNotBlank()) append("From: ").append(title).append('\n')
            if (content.isNotBlank()) append(content)
        }.trim()

        TelegramSender.send(this, msg)
    }
}

private fun String.toJson(): String =
    "\"" + replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n") + "\""
