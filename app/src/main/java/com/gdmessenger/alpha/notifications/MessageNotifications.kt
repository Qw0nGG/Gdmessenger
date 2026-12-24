package com.gdmessenger.alpha.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.gdmessenger.alpha.MainActivity
import com.gdmessenger.alpha.data.AccountSession
import com.gdmessenger.alpha.data.GdApi
import com.gdmessenger.alpha.data.GdThread
import com.gdmessenger.alpha.data.SessionStore
import java.util.concurrent.TimeUnit

object MessageNotifications {
    private const val PREFS = "gd_notification_state"
    private const val APPEARANCE_PREFS = "appearance"
    private const val THREAD_PREFIX = "thread_unread_"
    private const val BASELINE = "baseline_saved"
    private const val WORK_NAME = "gd_message_background_check"

    private fun isEnglish(context: Context): Boolean =
        context.getSharedPreferences(APPEARANCE_PREFS, Context.MODE_PRIVATE).getString("language", "ru") == "en"

    private fun channelId(context: Context): String = if (isEnglish(context)) "gd_messages_en" else "gd_messages_ru"
    fun schedule(context: Context) {
        createChannel(context)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<ThreadNotificationWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        runCatching { NotificationManagerCompat.from(context).cancelAll() }
    }

    /** Tracks unread counters independently, so a busy thread won't hide another thread's notification. */
    @Synchronized
    fun checkAndNotify(context: Context, threads: List<GdThread>) {
        createChannel(context)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val firstRun = !prefs.getBoolean(BASELINE, false)
        val activeKeys = threads.map { THREAD_PREFIX + it.id }.toSet()

        threads.forEach { thread ->
            val key = THREAD_PREFIX + thread.id
            val now = thread.unreadCount.coerceAtLeast(0)
            val old = prefs.getInt(key, 0)
            editor.putInt(key, now)
            if (!firstRun && now > old && !thread.isMuted) {
                notifyThread(context, thread, now - old)
            }
            if (now == 0) {
                runCatching { NotificationManagerCompat.from(context).cancel(thread.id.toInt()) }
            }
        }
        // Remove stale counters (e.g. threads the account has left) to keep preferences bounded.
        prefs.all.keys.filter { it.startsWith(THREAD_PREFIX) && it !in activeKeys }.forEach { editor.remove(it) }
        editor.putBoolean(BASELINE, true).apply()
    }

    private fun notifyThread(context: Context, thread: GdThread, delta: Int) {
        val intent = android.content.Intent(context, MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            thread.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, channelId(context))
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle(thread.title.ifBlank { "Geometry Dash Messenger" })
            .setContentText(
                if (isEnglish(context)) {
                    if (delta == 1) "New message" else "$delta new messages"
                } else {
                    if (delta == 1) "Новое сообщение" else "Новых сообщений: $delta"
                },
            )
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                if (isEnglish(context)) {
                    if (delta == 1) "There is a new message in this conversation." else "There are $delta new messages in this conversation."
                } else {
                    if (delta == 1) "В этой беседе появилось новое сообщение." else "В этой беседе появилось новых сообщений: $delta."
                },
            ))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(thread.id.toInt(), notification)
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val english = isEnglish(context)
            val id = channelId(context)
            if (manager.getNotificationChannel(id) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(
                        id,
                        if (english) "New messages" else "Новые сообщения",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply {
                        description = if (english) {
                            "Geometry Dash message notifications. Muted conversations do not notify."
                        } else {
                            "Уведомления о новых сообщениях Geometry Dash. Приглушённые беседы не уведомляют."
                        }
                    },
                )
            }
        }
    }
}

class ThreadNotificationWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val session: AccountSession = SessionStore(applicationContext).load() ?: return Result.success()
        return try {
            val result = GdApi().getThreads(session)
            MessageNotifications.checkAndNotify(applicationContext, result.threads)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
