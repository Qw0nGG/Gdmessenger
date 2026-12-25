package com.gdmessenger.alpha

import android.os.Bundle
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.core.content.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import kotlin.math.abs
import androidx.compose.ui.unit.sp
import com.gdmessenger.alpha.data.AccountSession
import com.gdmessenger.alpha.data.GdApi
import com.gdmessenger.alpha.data.GdApiException
import com.gdmessenger.alpha.data.GdMessage
import com.gdmessenger.alpha.data.GdThread
import com.gdmessenger.alpha.data.GdThreadMember
import com.gdmessenger.alpha.data.GdThreadMembersResult
import com.gdmessenger.alpha.data.GdFriend
import com.gdmessenger.alpha.data.GdFriendRequest
import com.gdmessenger.alpha.data.GdThreadInvite
import com.gdmessenger.alpha.data.GdUserSearch
import com.gdmessenger.alpha.data.GdLegacyMessage
import com.gdmessenger.alpha.data.GdProtocol
import com.gdmessenger.alpha.data.SessionStore
import com.gdmessenger.alpha.data.MessageEncryption
import com.gdmessenger.alpha.notifications.MessageNotifications
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private var AppBackground by mutableStateOf(Color(0xFF10151D))
private var PanelBackground by mutableStateOf(Color(0xFF1A2330))
private var Accent by mutableStateOf(Color(0xFF42D7F5))
private var Muted by mutableStateOf(Color(0xFF9BAABD))
internal var AppLanguage by mutableStateOf("ru")
internal fun tr(ru: String, en: String): String = if (AppLanguage == "en") en else ru

private fun localizeUiMessage(value: String): String {
    if (AppLanguage != "en") return value
    val fixed = mapOf(
        "Не удалось загрузить беседы." to "Could not load chats.",
        "Не удалось обновить переписку." to "Could not refresh the conversation.",
        "Ошибка входа." to "Login failed.",
        "Не удалось отметить чат прочитанным." to "Could not mark the chat as read.",
        "Не удалось изменить mute." to "Could not update notification settings.",
        "Не удалось изменить pin." to "Could not update the pinned status.",
        "Не удалось принять приглашение." to "Could not accept the invitation.",
        "Не удалось отклонить приглашение." to "Could not decline the invitation.",
        "Не удалось принять запрос." to "Could not accept the request.",
        "Не удалось отклонить запрос." to "Could not decline the request.",
        "Сессия удалена с устройства." to "The session was removed from this device.",
        "Обновлено" to "Updated",
        "Ошибка обновления." to "Update failed.",
        "Данные группы обновлены" to "Group data updated",
        "Не удалось обновить группу." to "Could not update the group.",
        "Сообщение удалено" to "Message deleted",
        "Не удалось удалить сообщение." to "Could not delete the message.",
        "Поиск не удался." to "Search failed.",
        "Жалоба отправлена в Geometry Dash" to "Report submitted to Geometry Dash",
        "Не удалось отправить жалобу." to "Could not submit the report.",
        "История очищена на стороне Geometry Dash" to "History cleared on Geometry Dash's server",
        "Не удалось очистить историю." to "Could not clear the history.",
        "Переписка удалена из списка" to "Conversation removed from the list",
        "Вы вышли из группы" to "You left the group",
        "Уведомления включены" to "Notifications enabled",
        "Чат приглушён" to "Chat muted",
        "Чат откреплён" to "Chat unpinned",
        "Чат закреплён" to "Chat pinned",
        "Не удалось отправить сообщение." to "Could not send the message.",
        "Не удалось загрузить данные группы." to "Could not load group data.",
        "Действие не выполнено." to "The action failed.",
        "Введите имя пользователя." to "Enter a username.",
        "Введите пароль." to "Enter a password.",
        "Сервер отклонил запрос истории переписки (ответ -1)." to "The server rejected the conversation history request (response -1).",
        "Сервер отклонил отправку сообщения (ответ -1)." to "The server rejected the message (response -1).",
        "Не удалось получить участников группы." to "Could not load group members.",
        "Сервер не вернул список друзей." to "The server did not return the friends list.",
        "Не удалось загрузить приглашения в группы." to "Could not load group invitations.",
        "Не удалось загрузить запросы дружбы." to "Could not load friend requests.",
        "Поиск игрока не удался." to "Player search failed.",
        "Не удалось отправить запрос дружбы." to "Could not send the friend request.",
        "Не удалось принять запрос дружбы." to "Could not accept the friend request.",
        "Не удалось удалить запрос дружбы." to "Could not remove the friend request.",
        "Не удалось отметить беседу прочитанной." to "Could not mark the conversation as read.",
        "Чтобы начать чат, напиши первое сообщение." to "Send a first message to start the chat.",
        "Название группы не может быть пустым." to "The group name cannot be empty.",
        "Выбери хотя бы одного друга." to "Select at least one friend.",
        "Некорректное сообщение." to "Invalid message.",
        "Выбери хотя бы одну причину." to "Select at least one reason.",
        "Введи текст для поиска." to "Enter text to search for.",
        "Поиск сообщений не удался." to "Message search failed.",
        "Сервер вернул пустой ответ." to "The server returned an empty response.",
        "Сообщение пустое." to "The message cannot be empty.",
        "В сообщении действует ограничение 500 символов." to "The message limit is 500 characters.",
        "Некорректный ID группы." to "Invalid group ID.",
        "Некорректный ID беседы." to "Invalid conversation ID.",
        "Некорректный ID сообщения." to "Invalid message ID.",
        "Некорректный игрок." to "Invalid player.",
        "Некорректный получатель." to "Invalid recipient.",
        "Некорректный запрос дружбы." to "Invalid friend request.",
        "Сообщение слишком длинное (максимум 500 символов)." to "The message is too long (500 characters maximum).",
        "Название группы слишком длинное (максимум 30 символов)." to "The group name is too long (30 characters maximum).",
        "Описание слишком длинное (максимум 300 символов)." to "The description is too long (300 characters maximum).",
        "Некорректный внутриигровой emote." to "Invalid in-game emote.",
        "Geometry Dash не создал личную переписку." to "Geometry Dash did not create the direct conversation.",
        "Geometry Dash не принял жалобу." to "Geometry Dash did not accept the report.",
        "Не удалось удалить друга." to "Could not remove the friend.",
        "Legacy inbox недоступен." to "The Legacy inbox is unavailable.",
        "Некорректный запрос." to "Invalid request.",
        "Не удалось начать чат." to "Could not start the chat.",
        "Не удалось удалить чат." to "Could not leave the chat.",
        "Не удалось сохранить зашифрованную сессию." to "Could not save the encrypted session.",
        "Повреждённая сессия." to "The saved session is corrupted.",
        "Сохранённая сессия неполная." to "The saved session is incomplete.",
        "Сервер вернул структурированную ошибку." to "The server returned a structured error.",
        "Не удалось распознать ответ авторизации." to "Could not recognize the login response.",
        "Введи имя или User ID игрока." to "Enter a player's name or User ID.",
        "Сервер отклонил запрос авторизации (ошибка -1). Проверьте конфигурацию запроса; это не обязательно означает неверный пароль." to "The server rejected the login request (error -1). Check request configuration; this does not necessarily mean the password is wrong.",
        "Пароль слишком короткий: требуется минимум 6 символов." to "The password is too short: at least 6 characters are required.",
        "Имя пользователя слишком короткое: требуется минимум 3 символа." to "The username is too short: at least 3 characters are required.",
        "Неверное имя пользователя или пароль (ошибка -11)." to "Incorrect username or password (error -11).",
        "Аккаунт отключён (ошибка -12)." to "The account is disabled (error -12).",
        "Аккаунт привязан к другому Steam-аккаунту." to "The account is linked to another Steam account.",
        "[Не удалось декодировать сообщение]" to "[Could not decode message]",
        "Групповое приглашение" to "Group invitation",
        "Неожиданный ответ сервера на отправку сообщения." to "Unexpected server response when sending the message.",
        "Geometry Dash отклонил действие (mode 0). Проверь права владельца и состав группы." to "Geometry Dash rejected the action. Check group owner permissions and membership.",
    )
    fixed[value]?.let { return it }
    return when {
        value.startsWith("Сессия восстановлена: ") -> "Session restored: " + value.removePrefix("Сессия восстановлена: ")
        value.startsWith("Вход выполнен: ") -> "Signed in as " + value.removePrefix("Вход выполнен: ")
        value.startsWith("Бесед: ") -> "Chats: " + value.removePrefix("Бесед: ")
        value.startsWith("Запрос от ") && value.endsWith(" отклонён") -> "Request from " + value.removePrefix("Запрос от ").removeSuffix(" отклонён") + " declined"
        value.startsWith("Ответ сервера на отправку: ") -> "Server response to send: " + value.removePrefix("Ответ сервера на отправку: ")
        value.startsWith("Не удалось разобрать список бесед") -> "Could not parse the chat list. Raw server output is available in diagnostics."
        value.startsWith("Сервер отклонил запрос списка бесед") -> "The server rejected the chat list request."
        value.startsWith("Неожиданный ответ сервера") -> "Unexpected server response."
        value.startsWith("Не удалось найти игрока") -> "Could not find the player."
        value.startsWith("Неожиданный ответ Geometry Dash на действие группы") -> "Unexpected Geometry Dash response to the group action."
        value.startsWith("Geometry Dash отклонил действие") -> "Geometry Dash rejected the action. Check group owner permissions and membership."
        value.startsWith("Сообщение слишком длинное") -> "The message is too long."
        value.startsWith("Не удалось удалить друга") -> "Could not remove the friend."
        value.startsWith("Не удалось начать чат") -> "Could not start the chat."
        value.startsWith("Описание слишком длинное") -> "The description is too long."
        value.startsWith("Название группы слишком длинное") -> "The group name is too long."
        value.startsWith("Ошибка: ") -> "Error: " + localizeUiMessage(value.removePrefix("Ошибка: "))
        value.startsWith("Личный чат · ") -> "Direct message · " + value.removePrefix("Личный чат · ")
        value.startsWith("Групповой чат #") -> "Group chat #" + value.removePrefix("Групповой чат #")
        value.startsWith("Игрок ") -> "Player " + value.removePrefix("Игрок ")
        value.startsWith("Системное событие · тип ") -> "System event · type " + value.removePrefix("Системное событие · тип ")
        value.startsWith("Последнее сообщение · ") -> "Last message · " + value.removePrefix("Последнее сообщение · ")
        value == "Нет сообщений" -> "No messages"
        value == "Системное сообщение" -> "System message"
        value.endsWith(" присоединился к группе") -> value.removeSuffix(" присоединился к группе") + " joined the group"
        value.endsWith(" покинул группу") -> value.removeSuffix(" покинул группу") + " left the group"
        value.endsWith(" исключён из группы") -> value.removeSuffix(" исключён из группы") + " was removed from the group"
        value.endsWith(" приглашён в группу") -> value.removeSuffix(" приглашён в группу") + " was invited to the group"
        value.startsWith("Владелец группы: ") -> "Group owner: " + value.removePrefix("Владелец группы: ")
        value == "Новый участник присоединился к группе" -> "A new member joined the group"
        value == "Участник покинул группу" -> "A member left the group"
        value == "Участник исключён из группы" -> "A member was removed from the group"
        value == "Переданы права владельца группы" -> "Group ownership was transferred"
        value == "Отправлено приглашение в группу" -> "A group invitation was sent"
        value == "Изменено описание группы" -> "Group description changed"
        value == "Изменено название группы" -> "Group name changed"
        value == "Начат диалог с советником" -> "Advisor conversation started"
        value == "Начат диалог с модератором" -> "Moderator conversation started"
        value == "Диалог закрыт" -> "Conversation closed"
        else -> value
    }
}

private fun localizedThreadTitle(value: String): String = localizeUiMessage(value)
private fun localizedThreadPreview(value: String): String = localizeUiMessage(value)

/** Observes completed swipe gestures without consuming the LazyColumn's own scroll events. */
private fun Modifier.swipeActions(
    onSwipeLeft: (() -> Unit)? = null,
    onSwipeRight: (() -> Unit)? = null,
    onSwipeUp: (() -> Unit)? = null,
    onSwipeDown: (() -> Unit)? = null,
): Modifier = pointerInput(onSwipeLeft, onSwipeRight, onSwipeUp, onSwipeDown) {
    val threshold = 88.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val pointerId = down.id
        val start = down.position
        var end = start
        var pressed = true
        while (pressed) {
            val event = awaitPointerEvent(PointerEventPass.Final)
            val change = event.changes.firstOrNull { it.id == pointerId } ?: break
            end = change.position
            pressed = change.pressed
        }
        val dx = end.x - start.x
        val dy = end.y - start.y
        when {
            onSwipeLeft != null && dx <= -threshold && abs(dx) > abs(dy) * 1.25f -> onSwipeLeft()
            onSwipeRight != null && dx >= threshold && abs(dx) > abs(dy) * 1.25f -> onSwipeRight()
            onSwipeUp != null && dy <= -threshold && abs(dy) > abs(dx) * 1.25f -> onSwipeUp()
            onSwipeDown != null && dy >= threshold && abs(dy) > abs(dx) * 1.25f -> onSwipeDown()
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = if (AppBackground == Color(0xFFF3F5F8)) lightColorScheme(
                    primary = Accent,
                    secondary = Color(0xFF6D63D9),
                    background = AppBackground,
                    surface = PanelBackground,
                    onPrimary = Color.White,
                    onBackground = Color(0xFF18202B),
                    onSurface = Color(0xFF18202B),
                ) else darkColorScheme(
                    primary = Accent,
                    secondary = Color(0xFF8A7CFF),
                    background = AppBackground,
                    surface = PanelBackground,
                    onPrimary = Color(0xFF071117),
                    onBackground = Color(0xFFEAF2FA),
                    onSurface = Color(0xFFEAF2FA),
                ),
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = AppBackground) {
                    MessengerRoot()
                }
            }
        }
    }
}

@Composable
private fun MessengerRoot() {
    val api = remember { GdApi() }
    val context = LocalContext.current.applicationContext
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    val sessionStore = remember { SessionStore(context) }
    val scope = rememberCoroutineScope()

    var session by remember { mutableStateOf<AccountSession?>(null) }
    var restoringSession by remember { mutableStateOf(true) }
    var showExitConfirm by remember { mutableStateOf(false) }
    val hostActivity = LocalContext.current as? Activity

    var threads by remember { mutableStateOf<List<GdThread>>(emptyList()) }
    var threadInvites by remember { mutableStateOf<List<GdThreadInvite>>(emptyList()) }
    var friendRequests by remember { mutableStateOf<List<GdFriendRequest>>(emptyList()) }
    var selectedThread by remember { mutableStateOf<GdThread?>(null) }
    var messages by remember { mutableStateOf<List<GdMessage>>(emptyList()) }
    var rawMessageResponse by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var showDiagnostics by remember { mutableStateOf(false) }

    // Android system Back first returns from a conversation to the inbox.
    // Only the inbox asks for confirmation before finishing the activity.
    BackHandler(enabled = session != null && !showExitConfirm) {
        if (selectedThread != null) {
            selectedThread = null
            error = null
            info = null
        } else {
            showExitConfirm = true
        }
    }
    val securityPrefs = remember { context.getSharedPreferences("message_security", android.content.Context.MODE_PRIVATE) }
    var encryptionDefault by remember { mutableStateOf(securityPrefs.getBoolean("default_enabled", false)) }
    var encryptionRevision by remember { mutableStateOf(0) }
    val encryptionEnabledForThread = remember(selectedThread?.id, encryptionDefault, encryptionRevision) {
        selectedThread?.let { thread ->
            val key = "thread_${thread.id}"
            if (securityPrefs.contains(key)) securityPrefs.getBoolean(key, false) else encryptionDefault
        } ?: false
    }
    val gifPrefs = remember { context.getSharedPreferences("gif_providers", android.content.Context.MODE_PRIVATE) }
    var gifCredentialsRevision by remember { mutableStateOf(0) }
    val giphyApiKey = remember(gifCredentialsRevision) { gifPrefs.getString("giphy_api_key", "").orEmpty() }
    val klipyAppKey = remember(gifCredentialsRevision) { gifPrefs.getString("klipy_app_key", "").orEmpty() }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("appearance", android.content.Context.MODE_PRIVATE)
        val dark = prefs.getBoolean("dark", true)
        AppLanguage = prefs.getString("language", "ru") ?: "ru"
        Accent = Color(prefs.getLong("accent", 0xFF42D7F5L))
        AppBackground = if (dark) Color(0xFF10151D) else Color(0xFFF3F5F8)
        PanelBackground = if (dark) Color(0xFF1A2330) else Color.White
        Muted = if (dark) Color(0xFF9BAABD) else Color(0xFF596579)
    }

    LaunchedEffect(sessionStore) {
        val restored = withContext(Dispatchers.IO) { sessionStore.load() }
        session = restored
        if (restored != null) {
            username = restored.username
            info = tr("Сессия восстановлена: ${restored.username}", "Session restored: ${restored.username}")
        }
        restoringSession = false
    }

    LaunchedEffect(session?.accountId) {
        if (session != null) {
            MessageNotifications.schedule(context)
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            MessageNotifications.cancel(context)
        }
    }

    fun loadThreads(current: AccountSession, openThreadId: Long? = null) {
        scope.launch {
            refreshing = true
            error = null
            var mainListLoaded = false
            try {
                // The chat list is the main screen's critical path. Render it as soon
                // as getGJThreads.php responds; social inboxes must not hold the UI
                // behind two additional network requests.
                val result = api.getThreads(current)
                threads = result.threads
                MessageNotifications.checkAndNotify(context, result.threads)
                rawMessageResponse = result.rawResponse
                openThreadId?.let { id ->
                    result.threads.firstOrNull { it.id == id }?.let { selectedThread = it }
                }
                info = tr("Бесед: ${threads.size}", "Chats: ${threads.size}")
                mainListLoaded = true
            } catch (e: Exception) {
                error = e.message ?: tr("Не удалось загрузить беседы.", "Could not load chats.")
                if (e is GdApiException) rawMessageResponse = e.serverResponse.orEmpty()
            } finally {
                refreshing = false
            }

            // Update invitations and friend requests in the background. Their
            // failures must never blank or lock the already-rendered chat list.
            if (mainListLoaded) {
                launch {
                    try { threadInvites = api.getThreadInvites(current) } catch (_: Exception) { }
                    try { friendRequests = api.getFriendRequests(current, sentByMe = false) } catch (_: Exception) { }
                    info = tr("Бесед: ${threads.size} · приглашений: ${threadInvites.size} · запросов дружбы: ${friendRequests.size}", "Chats: ${threads.size} · invitations: ${threadInvites.size} · friend requests: ${friendRequests.size}")
                }
            }
        }
    }

    LaunchedEffect(session?.accountId) {
        val current = session ?: return@LaunchedEffect
        loadThreads(current)
        while (true) {
            delay(30_000L)
            if (selectedThread == null) {
                loadThreads(current)
            } else {
                // Keep notifications for other conversations alive while one chat is open.
                try {
                    val inbox = api.getThreads(current)
                    threads = inbox.threads
                    MessageNotifications.checkAndNotify(context, inbox.threads)
                    selectedThread = inbox.threads.firstOrNull { it.id == selectedThread?.id } ?: selectedThread
                } catch (_: Exception) { }
            }
        }
    }

    LaunchedEffect(session?.accountId, selectedThread?.id) {
        val currentSession = session
        val currentThread = selectedThread
        if (currentSession != null && currentThread != null) {
            while (true) {
                try {
                    val result = api.getThreadMessages(currentSession, currentThread.id)
                    messages = result.messages
                    rawMessageResponse = result.rawResponse
                    // The open conversation is considered read. Re-apply this after
                    // each history refresh so newly arriving messages do not trigger
                    // notifications while the user is already viewing this thread.
                    runCatching { api.markThreadRead(currentSession, currentThread.id) }
                    threads = threads.map { item ->
                        if (item.id == currentThread.id) item.copy(unreadCount = 0) else item
                    }
                    error = null
                    info = when {
                        result.messages.isNotEmpty() -> tr("История обновлена", "Conversation updated")
                        result.rawResponse.substringBefore('#').trim().equals("none", ignoreCase = true) ||
                            result.rawResponse.substringBefore('#').isBlank() -> tr("В этой переписке пока нет сообщений.", "This conversation has no messages yet.")
                        else -> tr("История получена, но часть записей не распознана.", "History was received, but some entries could not be parsed.")
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = e.message ?: "Не удалось обновить переписку."
                    if (e is GdApiException) rawMessageResponse = e.serverResponse.orEmpty()
                }
                delay(15_000L)
            }
        } else {
            messages = emptyList()
            rawMessageResponse = ""
            draft = ""
            showDiagnostics = false
        }
    }

    if (restoringSession) {
        Box(Modifier.fillMaxSize().background(AppBackground), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (session == null) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 12 }),
        ) {
        LoginScreen(
            username = username,
            onUsernameChange = { username = it },
            password = password,
            onPasswordChange = { password = it },
            busy = busy,
            error = error,
            rawResponse = rawMessageResponse,
            showDiagnostics = showDiagnostics,
            onToggleDiagnostics = { showDiagnostics = !showDiagnostics },
            onLogin = {
                scope.launch {
                    busy = true
                    error = null
                    info = null
                    try {
                        val signedIn = api.login(username.trim(), password)
                        withContext(Dispatchers.IO) { sessionStore.save(signedIn) }
                        session = signedIn
                        password = ""
                        info = tr("Вход выполнен: ${signedIn.username}", "Signed in as ${signedIn.username}")
                    } catch (e: Exception) {
                        error = e.message ?: "Ошибка входа."
                        if (e is GdApiException) rawMessageResponse = e.serverResponse.orEmpty()
                        showDiagnostics = rawMessageResponse.isNotBlank()
                    } finally {
                        busy = false
                    }
                }
            },
        )
        }
    } else {
        val current = session!!
        if (selectedThread == null) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInHorizontally(initialOffsetX = { -it / 14 }),
            ) {
            ThreadListScreen(
                api = api,
                session = current,
                username = current.username,
                threads = threads,
                threadInvites = threadInvites,
                friendRequests = friendRequests,
                refreshing = refreshing,
                error = error,
                info = info,
                onRefresh = { loadThreads(current) },
                onSelect = { thread ->
                    error = null
                    info = null
                    messages = emptyList()
                    selectedThread = thread
                    scope.launch {
                        try {
                            api.markThreadRead(current, thread.id)
                            val fresh = api.getThreads(current)
                            threads = fresh.threads
                            selectedThread = fresh.threads.firstOrNull { it.id == thread.id } ?: thread.copy(unreadCount = 0)
                        } catch (e: Exception) {
                            error = e.message ?: "Не удалось отметить чат прочитанным."
                        }
                    }
                },
                onAcceptThreadInvite = { invite ->
                    scope.launch {
                        try {
                            api.acceptThreadInvite(current, invite.threadId)
                            loadThreads(current, invite.threadId)
                            info = tr("Приглашение принято", "Invitation accepted")
                        } catch (e: Exception) { error = e.message ?: "Не удалось принять приглашение." }
                    }
                },
                onIgnoreThreadInvite = { invite ->
                    scope.launch {
                        try { api.ignoreThreadInvite(current, invite.threadId); loadThreads(current); info = tr("Приглашение скрыто", "Invitation hidden") }
                        catch (e: Exception) { error = e.message ?: "Не удалось отклонить приглашение." }
                    }
                },
                onAcceptFriendRequest = { request ->
                    scope.launch {
                        try { api.acceptFriendRequest(current, request.accountId, request.requestId); loadThreads(current); info = tr("${request.username} добавлен в друзья", "${request.username} added as a friend") }
                        catch (e: Exception) { error = e.message ?: "Не удалось принять запрос." }
                    }
                },
                onIgnoreFriendRequest = { request ->
                    scope.launch {
                        try { api.ignoreFriendRequest(current, request.accountId); loadThreads(current); info = tr("Запрос от ${request.username} отклонён", "Request from ${request.username} declined") }
                        catch (e: Exception) { error = e.message ?: "Не удалось отклонить запрос." }
                    }
                },
                onNewChatCreated = { threadId -> loadThreads(current, threadId) },
                onLogout = {
                    scope.launch {
                        withContext(Dispatchers.IO) { sessionStore.clear() }
                        MessageNotifications.reset(context)
                        selectedThread = null
                        session = null
                        threads = emptyList()
                        threadInvites = emptyList()
                        friendRequests = emptyList()
                        messages = emptyList()
                        rawMessageResponse = ""
                        info = tr("Сессия удалена с устройства.", "The session was removed from this device.")
                    }
                },
            )
            }
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 8 }),
            ) {
            ConversationScreen(
                api = api,
                session = current,
                thread = selectedThread!!,
                messages = messages,
                draft = draft,
                onDraftChange = { draft = it.take(500) },
                refreshing = refreshing,
                sending = sending,
                error = error,
                info = info,
                showDiagnostics = showDiagnostics,
                rawResponse = rawMessageResponse,
                encryptionEnabled = encryptionEnabledForThread,
                giphyApiKey = giphyApiKey,
                klipyAppKey = klipyAppKey,
                onToggleEncryption = {
                    val threadId = selectedThread!!.id
                    val key = "thread_$threadId"
                    val next = !encryptionEnabledForThread
                    securityPrefs.edit().putBoolean(key, next).apply()
                    encryptionRevision++
                    info = if (next) tr("Шифрование включено для этого чата", "Encryption enabled for this chat") else tr("Шифрование выключено для этого чата", "Encryption disabled for this chat")
                },
                onOpenThread = { threadId -> loadThreads(current, threadId) },
                onBack = {
                    selectedThread = null
                    error = null
                    info = null
                },
                onRefresh = {
                    scope.launch {
                        refreshing = true
                        try {
                            val result = api.getThreadMessages(current, selectedThread!!.id)
                            messages = result.messages
                            rawMessageResponse = result.rawResponse
                            info = tr("Обновлено", "Updated")
                        } catch (e: Exception) {
                            error = e.message ?: "Ошибка обновления."
                            if (e is GdApiException) rawMessageResponse = e.serverResponse.orEmpty()
                        } finally {
                            refreshing = false
                        }
                    }
                },
                onGroupUpdated = {
                    scope.launch {
                        val threadId = selectedThread?.id ?: return@launch
                        try {
                            val threadResult = api.getThreads(current)
                            threads = threadResult.threads
                            selectedThread = threadResult.threads.firstOrNull { it.id == threadId } ?: selectedThread
                            val messageResult = api.getThreadMessages(current, threadId)
                            messages = messageResult.messages
                            rawMessageResponse = messageResult.rawResponse
                            info = tr("Данные группы обновлены", "Group data updated")
                        } catch (e: Exception) {
                            error = e.message ?: "Не удалось обновить группу."
                            if (e is GdApiException) rawMessageResponse = e.serverResponse.orEmpty()
                        }
                    }
                },
                onDeleteMessage = { messageId ->
                    scope.launch {
                        error = null
                        try {
                            api.deleteThreadMessage(current, selectedThread!!.id, messageId)
                            val result = api.getThreadMessages(current, selectedThread!!.id)
                            messages = result.messages
                            rawMessageResponse = result.rawResponse
                            info = tr("Сообщение удалено", "Message deleted")
                        } catch (e: Exception) {
                            error = e.message ?: "Не удалось удалить сообщение."
                            if (e is GdApiException) rawMessageResponse = e.serverResponse.orEmpty()
                        }
                    }
                },
                onSearchMessages = { query ->
                    scope.launch {
                        try {
                            val result = api.searchThreadMessages(current, selectedThread!!.id, query)
                            messages = result.messages
                            rawMessageResponse = result.rawResponse
                            info = tr("Поиск завершён", "Search completed")
                        } catch (e: Exception) { error = e.message ?: "Поиск не удался." }
                    }
                },
                onReportMessage = { messageId, reasons ->
                    scope.launch {
                        try {
                            api.reportThreadMessage(current, selectedThread!!.id, messageId, reasons)
                            info = tr("Жалоба отправлена в Geometry Dash", "Report submitted to Geometry Dash")
                        } catch (e: Exception) { error = e.message ?: "Не удалось отправить жалобу." }
                    }
                },
                onClearChat = {
                    scope.launch {
                        val target = selectedThread ?: return@launch
                        try {
                            api.clearThreadHistory(current, target.id)
                            messages = emptyList()
                            info = tr("История очищена на стороне Geometry Dash", "History cleared on Geometry Dash’s server")
                        } catch (e: Exception) { error = e.message ?: "Не удалось очистить историю." }
                    }
                },
                onDeleteChat = {
                    scope.launch {
                        val target = selectedThread ?: return@launch
                        try {
                            api.leaveThread(current, target.id)
                            selectedThread = null
                            messages = emptyList()
                            loadThreads(current)
                            info = if (target.isDm) tr("Переписка удалена из списка", "Conversation removed from the list") else tr("Вы вышли из группы", "You left the group")
                        } catch (e: Exception) { error = e.message ?: "Не удалось удалить чат." }
                    }
                },
                onToggleMute = {
                    scope.launch {
                        val target = selectedThread ?: return@launch
                        try {
                            api.setThreadMuted(current, target.id, !target.isMuted)
                            val fresh = api.getThreads(current)
                            threads = fresh.threads
                            selectedThread = fresh.threads.firstOrNull { it.id == target.id } ?: target.copy(isMuted = !target.isMuted)
                            info = if (target.isMuted) tr("Уведомления включены", "Notifications enabled") else tr("Чат приглушён", "Chat muted")
                        } catch (e: Exception) { error = e.message ?: "Не удалось изменить mute." }
                    }
                },
                onTogglePin = {
                    scope.launch {
                        val target = selectedThread ?: return@launch
                        try {
                            api.setThreadPinned(current, target.id, !target.isPinned)
                            val fresh = api.getThreads(current)
                            threads = fresh.threads
                            selectedThread = fresh.threads.firstOrNull { it.id == target.id } ?: target.copy(isPinned = !target.isPinned)
                            info = if (target.isPinned) tr("Чат откреплён", "Chat unpinned") else tr("Чат закреплён", "Chat pinned")
                        } catch (e: Exception) { error = e.message ?: "Не удалось изменить pin." }
                    }
                },
                onToggleDiagnostics = { showDiagnostics = !showDiagnostics },
                onSend = {
                    val text = draft.trim()
                    if (text.isNotEmpty() && !sending) {
                        scope.launch {
                            sending = true
                            error = null
                            try {
                                val outgoingText = if (encryptionEnabledForThread) MessageEncryption.encrypt(text) else text
                                if (outgoingText.length > 500) {
                                    error = tr("После шифрования сообщение превышает лимит Geometry Dash в 500 символов. Сократи текст.", "The encrypted message exceeds Geometry Dash's 500-character limit. Shorten it.")
                                    return@launch
                                }
                                val response = api.sendMessage(current, selectedThread!!.id, outgoingText)
                                draft = ""
                                info = tr("Ответ сервера на отправку: ${response.take(240)}", "Server response to send: ${response.take(240)}")
                                // Refresh immediately; the regular poll remains as a fallback.
                                val result = api.getThreadMessages(current, selectedThread!!.id)
                                messages = result.messages
                                rawMessageResponse = result.rawResponse
                            } catch (e: Exception) {
                                error = e.message ?: "Не удалось отправить сообщение."
                                if (e is GdApiException) rawMessageResponse = e.serverResponse.orEmpty()
                            } finally {
                                sending = false
                            }
                        }
                    }
                },
            )
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(tr("Выйти из GD Messenger?", "Exit GD Messenger?"), fontWeight = FontWeight.Bold) },
            text = { Text(tr("Приложение будет закрыто. Текущая сессия останется сохранённой.", "The app will close. Your current session will remain saved.")) },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    hostActivity?.finish()
                }) { Text(tr("Выйти", "Exit"), color = Color(0xFFFF8585)) }
            },
            dismissButton = {
                FilledTonalButton(onClick = { showExitConfirm = false }) { Text(tr("Остаться", "Stay")) }
            },
            containerColor = PanelBackground,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = Muted,
        )
    }
}

@Composable
private fun LoginScreen(
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    busy: Boolean,
    error: String?,
    rawResponse: String,
    showDiagnostics: Boolean,
    onToggleDiagnostics: () -> Unit,
    onLogin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AppBackground, AppBackground.copy(alpha = 0.96f), PanelBackground.copy(alpha = 0.72f))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = PanelBackground.copy(alpha = 0.82f),
            tonalElevation = 5.dp,
        ) {
        Column(Modifier.fillMaxWidth().padding(22.dp)) {
        Surface(color = Accent.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
            Text("GD", modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = Accent, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text("GD Messenger", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        Text(tr("Неофициальный клиент сообщений Geometry Dash", "Unofficial Geometry Dash messaging client"), color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(tr("Имя аккаунта Geometry Dash", "Geometry Dash account name")) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(tr("Пароль Geometry Dash", "Geometry Dash password")) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onLogin,
            enabled = !busy && username.isNotBlank() && password.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (busy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text(tr("Войти", "Log in"))
        }
        if (!error.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            ErrorText(error)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            tr("Пароль не сохраняется. GJP2 хранится на устройстве в зашифрованном виде через Android Keystore.", "Your password is not stored. GJP2 is kept encrypted on this device using Android Keystore."),
            color = Muted,
            fontSize = 12.sp,
        )
        }
        }
    }
}

@Composable
private fun ThreadListScreen(
    api: GdApi,
    session: AccountSession,
    username: String,
    threads: List<GdThread>,
    threadInvites: List<GdThreadInvite>,
    friendRequests: List<GdFriendRequest>,
    refreshing: Boolean,
    error: String?,
    info: String?,
    onRefresh: () -> Unit,
    onSelect: (GdThread) -> Unit,
    onAcceptThreadInvite: (GdThreadInvite) -> Unit,
    onIgnoreThreadInvite: (GdThreadInvite) -> Unit,
    onAcceptFriendRequest: (GdFriendRequest) -> Unit,
    onIgnoreFriendRequest: (GdFriendRequest) -> Unit,
    onNewChatCreated: (Long) -> Unit,
    onLogout: () -> Unit,
) {
    var tab by remember { mutableStateOf("ALL") }
    var newChatOpen by remember { mutableStateOf(false) }
    var newChatInitialQuery by remember { mutableStateOf("") }
    var friendsOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var legacyOpen by remember { mutableStateOf(false) }
    var chatSearchOpen by remember { mutableStateOf(false) }
    var chatQuery by remember { mutableStateOf("") }
    val visibleThreads = remember(threads, tab, chatQuery) {
        threads.filter { thread ->
            val tabMatch = when (tab) {
                "GROUPS" -> !thread.isDm
                "DMS" -> thread.isDm
                else -> true
            }
            tabMatch && (chatQuery.isBlank() || thread.title.contains(chatQuery, ignoreCase = true) || thread.preview.contains(chatQuery, ignoreCase = true))
        }.sortedByDescending { it.isPinned }
    }
    val unreadTotal = threads.sumOf { it.unreadCount.coerceAtLeast(0) }
    val inviteTotal = threadInvites.size + friendRequests.size

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AppBackground, AppBackground.copy(alpha = 0.96f), PanelBackground.copy(alpha = 0.48f)))),
    ) {
        Column(Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier.fillMaxWidth().swipeActions(onSwipeDown = onRefresh),
                color = PanelBackground.copy(alpha = 0.76f),
                shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
                tonalElevation = 4.dp,
            ) {
                Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = Accent.copy(alpha = 0.16f), shape = RoundedCornerShape(9.dp)) {
                                    Text("GD", modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                }
                                Text(tr("Беседы", "Chats"), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "$username  ·  ${threads.size} ${tr("чатов", "chats")}  ·  $unreadTotal ${tr("непрочитанных", "unread")}",
                                color = Muted,
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                        TextButton(onClick = { chatSearchOpen = !chatSearchOpen; if (!chatSearchOpen) chatQuery = "" }) {
                            Text(if (chatSearchOpen) "✕" else "⌕", color = Accent, fontSize = 23.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalButton(onClick = { friendsOpen = true }) { Text(tr("Друзья", "Friends"), maxLines = 1) }
                        TextButton(onClick = { legacyOpen = true }) { Text("Legacy", color = Muted, maxLines = 1) }
                        TextButton(onClick = { settingsOpen = true }) { Text(tr("Настройки", "Settings"), color = Accent, maxLines = 1) }
                        TextButton(onClick = onRefresh, enabled = !refreshing) { Text(if (refreshing) "…" else "↻", color = Accent, fontSize = 19.sp) }
                    }
                }
            }
            AnimatedVisibility(
                visible = chatSearchOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                OutlinedTextField(
                    value = chatQuery,
                    onValueChange = { chatQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    label = { Text(tr("Поиск чатов", "Search chats")) },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val tabs = listOf(
                    "ALL" to tr("Все", "All"),
                    "GROUPS" to tr("Группы", "Groups"),
                    "DMS" to tr("Личные", "Direct"),
                    "INVITES" to (tr("Входящие", "Inbox") + if (inviteTotal > 0) " · $inviteTotal" else ""),
                )
                tabs.forEach { (key, label) ->
                    FilterChip(
                        selected = tab == key,
                        onClick = { tab = key },
                        label = { Text(label, fontWeight = if (tab == key) FontWeight.Bold else FontWeight.Medium, maxLines = 1) },
                    )
                }
            }
            AnimatedVisibility(visible = !error.isNullOrBlank() || !info.isNullOrBlank(), enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                StatusLine(error = error, info = info)
            }
            if (tab == "INVITES") {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    item { Text(tr("Приглашения в группы", "Group invitations"), color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                    if (threadInvites.isEmpty()) item { EmptyStateCard(tr("Нет приглашений в группы.", "No group invitations.")) }
                    items(threadInvites, key = { "threadInvite_${it.threadId}" }) { invite ->
                        Card(
                            modifier = Modifier.fillMaxWidth().animateContentSize(),
                            colors = CardDefaults.cardColors(containerColor = PanelBackground),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(if (invite.isMessageRequest) tr("Запрос на переписку · ${invite.title}", "Message request · ${invite.title}") else invite.title, fontWeight = FontWeight.SemiBold)
                                Text(tr("От ${invite.inviterUsername} · ${invite.memberCount} участников · ${invite.inviteAge}", "From ${invite.inviterUsername} · ${invite.memberCount} members · ${invite.inviteAge}"), color = Muted, fontSize = 11.sp)
                                if (invite.ignored) Text(tr("Ранее скрыто — всё ещё можно принять", "Previously hidden — you can still accept it"), color = Muted, fontSize = 10.sp)
                                if (invite.description.isNotBlank()) Text(invite.description, color = Muted, fontSize = 12.sp)
                                if (invite.message.isNotBlank()) Text(invite.message, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    TextButton(onClick = { onIgnoreThreadInvite(invite) }) { Text(tr("Отклонить", "Decline"), color = Muted) }
                                    Button(onClick = { onAcceptThreadInvite(invite) }) { Text(tr("Принять", "Accept")) }
                                }
                            }
                        }
                    }
                    item {
                        Divider(color = Color(0xFF344354))
                        Spacer(Modifier.height(8.dp))
                        Text(tr("Запросы дружбы", "Friend requests"), color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    if (friendRequests.isEmpty()) item { EmptyStateCard(tr("Нет входящих запросов дружбы.", "No incoming friend requests.")) }
                    items(friendRequests, key = { "friendRequest_${it.requestId}_${it.accountId}" }) { request ->
                        Card(
                            modifier = Modifier.fillMaxWidth().animateContentSize(),
                            colors = CardDefaults.cardColors(containerColor = PanelBackground),
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(request.username, fontWeight = FontWeight.SemiBold)
                                Text("${request.age} · Account ID ${request.accountId}", color = Muted, fontSize = 10.sp)
                                if (request.message.isNotBlank()) Text(request.message, color = Muted, fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    TextButton(onClick = { onIgnoreFriendRequest(request) }) { Text(tr("Отклонить", "Decline"), color = Muted) }
                                    Button(onClick = { onAcceptFriendRequest(request) }) { Text(tr("Добавить", "Add")) }
                                }
                            }
                        }
                    }
                }
            } else if (refreshing && visibleThreads.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Accent) }
            } else if (visibleThreads.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(22.dp), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        if (tab == "GROUPS") tr("Групповых чатов пока нет.", "No group chats yet.")
                        else if (tab == "DMS") tr("Личных чатов пока нет.", "No direct chats yet.")
                        else tr("Беседы не найдены.", "No chats found."),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 13.dp, top = 5.dp, end = 13.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(visibleThreads, key = { it.id }) { thread ->
                        Card(
                            modifier = Modifier.fillMaxWidth().animateContentSize().clickable(enabled = !thread.isRemoved) { onSelect(thread) },
                            colors = CardDefaults.cardColors(containerColor = PanelBackground.copy(alpha = 0.96f)),
                            shape = RoundedCornerShape(21.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    ThreadAvatar(title = thread.title, seed = thread.id)
                                    Column(Modifier.weight(1f)) {
                                        Text(localizedThreadTitle(thread.title), fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                                        Text(localizedThreadPreview(thread.preview).ifBlank { tr("Нет текста предпросмотра", "No preview") }, color = Muted, maxLines = 2, fontSize = 12.sp)
                                    }
                                    if (thread.unreadCount > 0) {
                                        Surface(color = Accent, shape = RoundedCornerShape(30.dp)) {
                                            Text(thread.unreadCount.toString(), color = Color(0xFF071117), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (thread.isDm) tr("ЛИЧНЫЙ ЧАТ", "DIRECT CHAT") else tr("ГРУППА", "GROUP"), color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                    if (thread.isPinned) Text("  ·  ${tr("ЗАКРЕПЛЕНО", "PINNED")}", color = Muted, fontSize = 9.sp)
                                    if (thread.isMuted) Text("  ·  ${tr("БЕЗ ЗВУКА", "MUTED")}", color = Muted, fontSize = 9.sp)
                                    Spacer(Modifier.weight(1f))
                                    Text("#${thread.id}", color = Muted.copy(alpha = 0.75f), fontSize = 9.sp)
                                }
                                if (thread.isRemoved) Text(tr("Нет доступа: вы больше не участник", "No access: you are no longer a member"), color = Color(0xFFFF8C8C), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        if (tab != "INVITES") {
            FloatingActionButton(
                onClick = { newChatInitialQuery = ""; newChatOpen = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 22.dp),
                containerColor = Accent,
                contentColor = Color(0xFF071117),
                shape = RoundedCornerShape(19.dp),
            ) { Text("+", fontSize = 28.sp, fontWeight = FontWeight.Normal) }
        }
    }
    if (friendsOpen) {
        FriendsDialog(
            api = api,
            session = session,
            onDismiss = { friendsOpen = false },
            onMessageFriend = { friend ->
                friendsOpen = false
                newChatInitialQuery = friend.username
                newChatOpen = true
            },
        )
    }
    if (settingsOpen) SettingsDialog(
        onDismiss = { settingsOpen = false },
        onLogout = onLogout,
        encryptionDefault = encryptionDefault,
        onSaveEncryptionDefault = { value -> encryptionDefault = value; encryptionRevision++ },
        onGifKeysSaved = { giphy, klipy ->
            gifPrefs.edit().putString("giphy_api_key", giphy).putString("klipy_app_key", klipy).apply()
            gifCredentialsRevision++
        },
    )
    if (legacyOpen) LegacyMessengerDialog(api = api, session = session, onDismiss = { legacyOpen = false })
    if (newChatOpen) {
        NewChatDialog(
            api = api,
            session = session,
            initialQuery = newChatInitialQuery,
            encryptFirstMessage = encryptionDefault,
            onDismiss = { newChatOpen = false; newChatInitialQuery = "" },
            onCreated = { threadId -> newChatOpen = false; newChatInitialQuery = ""; onNewChatCreated(threadId) },
        )
    }
}

@Composable
private fun ThreadAvatar(title: String, seed: Long, size: androidx.compose.ui.unit.Dp = 48.dp) {
    val avatarColors = listOf(
        Color(0xFF28516A), Color(0xFF4A3F78), Color(0xFF27665D),
        Color(0xFF76513A), Color(0xFF37557D), Color(0xFF6D3E5D),
    )
    val color = avatarColors[Math.floorMod(seed, avatarColors.size.toLong()).toInt()]
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(size * 0.34f),
        color = color,
        tonalElevation = 2.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title.trim().firstOrNull()?.uppercase() ?: "G",
                color = Color.White,
                fontSize = if (size < 44.dp) 15.sp else 18.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun EmptyStateCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PanelBackground.copy(alpha = 0.72f),
        tonalElevation = 1.dp,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("◇", color = Accent, fontSize = 28.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(6.dp))
            Text(message, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun FriendsDialog(
    api: GdApi,
    session: AccountSession,
    onDismiss: () -> Unit,
    onMessageFriend: (GdFriend) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var friends by remember { mutableStateOf<List<GdFriend>>(emptyList()) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingRemoval by remember { mutableStateOf<GdFriend?>(null) }
    var removing by remember { mutableStateOf(false) }
    LaunchedEffect(session.accountId) {
        try { friends = api.getFriends(session) } catch (e: Exception) { error = e.message }
        finally { busy = false }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Список друзей · ${friends.size}", "Friends · ${friends.size}")) },
        text = {
            Column(Modifier.fillMaxWidth().height(420.dp).verticalScroll(rememberScrollState())) {
                if (busy) CircularProgressIndicator()
                if (error != null) ErrorText(error!!)
                if (!busy && friends.isEmpty() && error == null) Text(tr("Список друзей пуст.", "Your friends list is empty."), color = Muted)
                friends.forEach { friend ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(friend.username, fontWeight = FontWeight.SemiBold)
                            Text(tr("ID аккаунта ${friend.accountId}", "Account ID ${friend.accountId}"), color = Muted, fontSize = 10.sp)
                        }
                        TextButton(onClick = { onMessageFriend(friend) }, enabled = !removing) {
                            Text(tr("Написать другу", "Message friend"), color = Accent, fontSize = 11.sp)
                        }
                        TextButton(onClick = { pendingRemoval = friend }, enabled = !removing) {
                            Text(tr("Удалить", "Remove"), color = Color(0xFFFF9B9B), fontSize = 11.sp)
                        }
                    }
                    Divider(color = Color(0xFF344354))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Закрыть", "Close")) } },
    )
    if (pendingRemoval != null) {
        val target = pendingRemoval!!
        AlertDialog(
            onDismissRequest = { if (!removing) pendingRemoval = null },
            title = { Text(tr("Удалить друга?", "Remove friend?")) },
            text = { Text(tr("${target.username} будет удалён из списка друзей. Продолжить?", "${target.username} will be removed from your friends list. Continue?")) },
            confirmButton = {
                TextButton(
                    enabled = !removing,
                    onClick = {
                        scope.launch {
                            removing = true
                            error = null
                            try {
                                api.removeFriend(session, target.accountId)
                                friends = friends.filterNot { it.accountId == target.accountId }
                                pendingRemoval = null
                            } catch (e: Exception) { error = e.message }
                            finally { removing = false }
                        }
                    },
                ) { Text(if (removing) tr("Удаление…", "Removing…") else tr("Удалить", "Remove"), color = Color(0xFFFF9B9B)) }
            },
            dismissButton = { TextButton(onClick = { pendingRemoval = null }, enabled = !removing) { Text(tr("Отмена", "Cancel")) } },
        )
    }
}

@Composable
private fun SettingsDialog(
    onDismiss: () -> Unit,
    onLogout: () -> Unit,
    encryptionDefault: Boolean,
    onSaveEncryptionDefault: (Boolean) -> Unit,
    onGifKeysSaved: (String, String) -> Unit,
) {
    val context = LocalContext.current
    var logoutConfirmOpen by remember { mutableStateOf(false) }
    var creditsOpen by remember { mutableStateOf(false) }
    val prefs = remember { context.getSharedPreferences("appearance", android.content.Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
    var language by remember { mutableStateOf(prefs.getString("language", "ru") ?: "ru") }
    var encryptNewChats by remember { mutableStateOf(encryptionDefault) }
    val gifPrefs = remember { context.getSharedPreferences("gif_providers", android.content.Context.MODE_PRIVATE) }
    var giphyKey by remember { mutableStateOf(gifPrefs.getString("giphy_api_key", "") ?: "") }
    var klipyKey by remember { mutableStateOf(gifPrefs.getString("klipy_app_key", "") ?: "") }
    val accents = listOf(0xFF42D7F5L to "Cyan", 0xFF8A7CFFL to "Violet", 0xFF67D391L to "Green", 0xFFFFB454L to "Orange", 0xFFFF7195L to "Pink")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Настройки приложения", "App settings")) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Тема", "Theme"), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipLike(tr("Тёмная", "Dark"), dark) { dark = true }
                    FilterChipLike(tr("Светлая", "Light"), !dark) { dark = false }
                }
                Text(tr("Язык интерфейса", "Interface language"), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipLike("Русский", language == "ru") { language = "ru" }
                    FilterChipLike("English", language == "en") { language = "en" }
                }
                Text(tr("Цвет акцента", "Accent color"), fontWeight = FontWeight.Bold)
                accents.forEach { (argb, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(argb), shape = RoundedCornerShape(20.dp), modifier = Modifier.size(22.dp)) {}
                        TextButton(onClick = { Accent = Color(argb); prefs.edit().putLong("accent", argb).apply() }) { Text(label, color = if (Accent == Color(argb)) Accent else Muted) }
                    }
                }
                Text(tr("Язык применяется после сохранения.", "Language changes apply after saving."), color = Muted, fontSize = 11.sp)
                Divider(color = Color(0xFF344354))
                Text(tr("Шифрование сообщений", "Message encryption"), fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = encryptNewChats, onCheckedChange = { encryptNewChats = it })
                    Text(tr("Включать шифрование по умолчанию в чатах без отдельной настройки", "Enable encryption by default in chats without an override"), fontSize = 12.sp)
                }
                Text(tr("Шифрование использует общий ключ GD Messenger. Оно совместимо только с клиентами, поддерживающими этот формат.", "Encryption uses the shared GD Messenger key. It works only with clients supporting this format."), color = Muted, fontSize = 10.sp)
                Divider(color = Color(0xFF344354))
                Text(tr("GIF-провайдеры", "GIF providers"), fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = giphyKey,
                    onValueChange = { giphyKey = it.trim() },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("GIPHY API key") },
                    visualTransformation = PasswordVisualTransformation(),
                )
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://developers.giphy.com/dashboard/"))) }
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Получить GIPHY API key", "Get a GIPHY API key")) }
                OutlinedTextField(
                    value = klipyKey,
                    onValueChange = { klipyKey = it.trim() },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("KLIPY app key") },
                    visualTransformation = PasswordVisualTransformation(),
                )
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://partner.klipy.com/"))) }
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Получить KLIPY app key", "Get a KLIPY app key")) }
                Text(tr("Ключи API сохраняются на устройстве. Провайдеры будут доступны после добавления соответствующих ключей.", "API keys are stored on this device. Providers become available after their keys are added."), color = Muted, fontSize = 10.sp)
                Divider(color = Color(0xFF344354))
                OutlinedButton(onClick = { creditsOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(tr("О приложении и авторе · Credits", "About & Credits"), color = Accent)
                }
                OutlinedButton(onClick = { logoutConfirmOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Выйти из аккаунта", "Log out"), color = Color(0xFFFF9B9B))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                AppLanguage = language
                AppBackground = if (dark) Color(0xFF10151D) else Color(0xFFF3F5F8)
                PanelBackground = if (dark) Color(0xFF1A2330) else Color.White
                Muted = if (dark) Color(0xFF9BAABD) else Color(0xFF596579)
                prefs.edit().putBoolean("dark", dark).putString("language", language).apply()
                onSaveEncryptionDefault(encryptNewChats)
                onGifKeysSaved(giphyKey, klipyKey)
                onDismiss()
            }) { Text(tr("Сохранить", "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Отмена", "Cancel")) } },
    )
    if (creditsOpen) {
        AlertDialog(
            onDismissRequest = { creditsOpen = false },
            title = { Text(tr("О приложении", "About GD Messenger")) },
            text = {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("GD Messenger", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("Версия ${BuildConfig.VERSION_NAME}", "Version ${BuildConfig.VERSION_NAME}"), color = Muted, fontSize = 12.sp)
                    Divider(color = Color(0xFF344354))
                    Text(tr("Разработчик", "Developer"), color = Muted, fontSize = 11.sp)
                    Text("Qw0nGG", fontWeight = FontWeight.SemiBold)
                    Text(tr("Исходный код", "Source code"), color = Muted, fontSize = 11.sp)
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Qw0nGG/Gdmessenger")))
                            }
                        },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    ) {
                        Text("github.com/Qw0nGG/Gdmessenger", color = Accent)
                    }
                    Text(tr("Лицензия", "License"), color = Muted, fontSize = 11.sp)
                    Text("MIT License · Copyright © 2026 Qw0nGG", fontWeight = FontWeight.Medium)
                    Divider(color = Color(0xFF344354))
                    Text(
                        tr(
                            "GD Messenger — неофициальный сторонний клиент и не связан с RobTop Games. Названия, игровые emotes и другие материалы Geometry Dash принадлежат соответствующим правообладателям и не распространяются по MIT-лицензии этого приложения.",
                            "GD Messenger is an unofficial third-party client and is not affiliated with RobTop Games. Geometry Dash names, in-game emotes, and other game assets remain the property of their respective rights holders and are not licensed under this app's MIT License."
                        ),
                        color = Muted,
                        fontSize = 11.sp,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { creditsOpen = false }) { Text(tr("Закрыть", "Close")) }
            },
        )
    }
    if (logoutConfirmOpen) {
        AlertDialog(
            onDismissRequest = { logoutConfirmOpen = false },
            title = { Text(tr("Выйти из аккаунта?", "Log out?")) },
            text = { Text(tr("Сохранённая сессия будет удалена с этого устройства.", "The saved session will be removed from this device.")) },
            confirmButton = {
                TextButton(onClick = { logoutConfirmOpen = false; onDismiss(); onLogout() }) {
                    Text(tr("Выйти", "Log out"), color = Color(0xFFFF9B9B))
                }
            },
            dismissButton = { TextButton(onClick = { logoutConfirmOpen = false }) { Text(tr("Отмена", "Cancel")) } },
        )
    }
}

@Composable
private fun FilterChipLike(label: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) { Text(label, color = if (selected) Accent else Muted) }
}

@Composable
private fun LegacyMessengerDialog(api: GdApi, session: AccountSession, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var received by remember { mutableStateOf<List<GdLegacyMessage>>(emptyList()) }
    var sent by remember { mutableStateOf<List<GdLegacyMessage>>(emptyList()) }
    var selected by remember { mutableStateOf<GdLegacyMessage?>(null) }
    var body by remember { mutableStateOf("") }
    var loadingBody by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(session.accountId) {
        try { received = api.getLegacyMessages(session); sent = api.getLegacyMessages(session, sent = true) }
        catch (e: Exception) { error = e.message }
        finally { busy = false }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Legacy Messenger") },
        text = {
            Column(Modifier.fillMaxWidth().height(440.dp)) {
                Text(tr("Старые сообщения Geometry Dash 2.0. Доступен только просмотр.", "Legacy Geometry Dash 2.0 messages. Read-only."), color = Muted, fontSize = 11.sp)
                if (busy) CircularProgressIndicator()
                if (error != null) ErrorText(error!!)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    item { Text(tr("Входящие", "Inbox") + " (${received.size})", color = Accent, fontWeight = FontWeight.Bold) }
                    items(received, key = { "in_${it.id}" }) { item ->
                        TextButton(onClick = {
                            selected = item; body = ""; loadingBody = true
                            scope.launch { body = runCatching { api.downloadLegacyMessage(session, item.id) }.getOrElse { localizeUiMessage("Ошибка: ${it.message}") }; loadingBody = false }
                        }, modifier = Modifier.fillMaxWidth()) { Text("${item.username}: ${item.subject.ifBlank { tr("(без темы)", "(no subject)") }} · ${item.age}", maxLines = 2) }
                    }
                    item { Text(tr("Отправленные", "Sent") + " (${sent.size})", color = Accent, fontWeight = FontWeight.Bold) }
                    items(sent, key = { "out_${it.id}" }) { item ->
                        TextButton(onClick = {
                            selected = item; body = ""; loadingBody = true
                            scope.launch { body = runCatching { api.downloadLegacyMessage(session, item.id, sent = true) }.getOrElse { localizeUiMessage("Ошибка: ${it.message}") }; loadingBody = false }
                        }, modifier = Modifier.fillMaxWidth()) { Text("${item.username}: ${item.subject.ifBlank { tr("(без темы)", "(no subject)") }} · ${item.age}", maxLines = 2) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Закрыть", "Close")) } },
    )
    if (selected != null) {
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(selected!!.subject.ifBlank { tr("Без темы", "No subject") }) },
            text = {
                Column(Modifier.fillMaxWidth().height(360.dp)) {
                    Text("${selected!!.username} · ${selected!!.age}", color = Muted, fontSize = 11.sp)
                    Divider(Modifier.padding(vertical = 8.dp))
                    if (loadingBody) Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    else androidx.compose.foundation.text.selection.SelectionContainer {
                        LazyColumn(Modifier.weight(1f)) { item { Text(body.ifBlank { tr("Пустое сообщение", "Empty message") }, color = MaterialTheme.colorScheme.onSurface) } }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text(tr("Назад", "Back")) } },
        )
    }
}

@Composable
private fun NewChatDialog(
    api: GdApi,
    session: AccountSession,
    initialQuery: String = "",
    encryptFirstMessage: Boolean = false,
    onDismiss: () -> Unit,
    onCreated: (Long) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var found by remember { mutableStateOf<GdUserSearch?>(null) }
    var firstMessage by remember { mutableStateOf("") }
    var friendComment by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialQuery, session.accountId) {
        if (initialQuery.isNotBlank()) {
            busy = true
            error = null
            try {
                found = api.searchUser(session, initialQuery)
                if (found == null) error = tr("Игрок не найден. Проверь ник или User ID.", "Player not found. Check the username or User ID.")
            } catch (e: Exception) {
                error = e.message ?: tr("Не удалось найти игрока.", "Could not search for player.")
            } finally { busy = false }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Новый чат", "New chat")) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().height(440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(tr("Найди игрока по нику или User ID Geometry Dash.", "Find a player by Geometry Dash username or User ID."), color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it; found = null },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(tr("Имя игрока или User ID", "Player name or User ID")) },
                )
                Button(
                    onClick = {
                        scope.launch {
                            busy = true; error = null; status = null; found = null
                            try {
                                found = api.searchUser(session, query)
                                if (found == null) error = tr("Игрок не найден. Проверь ник или User ID.", "Player not found. Check the username or User ID.")
                             } catch (e: Exception) { error = e.message ?: tr("Ошибка поиска.", "Search failed.") }
                            finally { busy = false }
                        }
                    },
                    enabled = !busy && query.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (busy) tr("Поиск…", "Searching…") else tr("Найти игрока", "Find player")) }
                found?.let { user ->
                    val canMessage = user.privacyLoaded &&
                        (user.messageState == 0 || (user.messageState == 1 && user.friendState == 1))
                    val canRequestFriend = user.privacyLoaded && user.friendRequestPrivacy != 1 &&
                        user.friendState !in setOf(1, 3, 4)
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202C3A))) {
                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(user.username, fontWeight = FontWeight.Bold)
                            Text(tr("ID аккаунта ${user.accountId} · ID игрока ${user.userId}", "Account ID ${user.accountId} · User ID ${user.userId}"), color = Muted, fontSize = 10.sp)
                            Text(
                                when (user.friendState) {
                                    1 -> tr("Уже в друзьях", "Already friends")
                                    3 -> tr("Запрос дружбы уже отправлен", "Friend request already sent")
                                    4 -> tr("У этого игрока уже есть запрос к тебе", "This player has already sent you a friend request")
                                    else -> tr("Не в списке друзей", "Not on your friends list")
                                }, color = Accent, fontSize = 11.sp,
                            )
                            if (!user.privacyLoaded) {
                                Text(tr("Настройки приватности не удалось получить. Повтори поиск перед отправкой запроса или сообщения.", "Could not load privacy settings. Search again before sending a request or message."), color = Color(0xFFFFC078), fontSize = 11.sp)
                            } else if (user.friendRequestPrivacy == 1 && user.friendState !in setOf(1, 3, 4)) {
                                Text(tr("Игрок не принимает запросы дружбы.", "This player is not accepting friend requests."), color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                    if (user.accountId != session.accountId && canRequestFriend) {
                        OutlinedTextField(
                            value = friendComment,
                            onValueChange = { friendComment = it.take(250) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(tr("Комментарий к запросу дружбы (необязательно)", "Friend request message (optional)")) },
                            maxLines = 2,
                        )
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    busy = true; error = null; status = null
                                    try {
                                        api.sendFriendRequest(session, user.accountId, friendComment)
                                        found = api.searchUser(session, user.username)
                                        status = tr("Запрос дружбы отправлен", "Friend request sent")
                                    }
                                    catch (e: Exception) { error = e.message ?: tr("Не удалось отправить запрос.", "Could not send friend request.") }
                                    finally { busy = false }
                                }
                            }, enabled = !busy, modifier = Modifier.fillMaxWidth(),
                        ) { Text(tr("Добавить в друзья", "Add friend")) }
                    }
                    Divider(color = Color(0xFF344354))
                    Text(tr("Чтобы начать личную переписку, отправь первое сообщение.", "Send a first message to start a direct conversation."), color = Muted, fontSize = 11.sp)
                    if (!canMessage) {
                        Text(
                            when {
                                !user.privacyLoaded -> tr("Пока нельзя начать чат: не удалось проверить настройки приватности. Повтори поиск.", "You cannot start a chat yet because privacy settings could not be checked. Search again.")
                                user.messageState == 2 -> tr("Этот игрок запретил личные сообщения.", "This player has disabled direct messages.")
                                user.messageState == 1 -> tr("Этот игрок принимает сообщения только от друзей. Сначала добавь его в друзья и дождись принятия.", "This player only accepts messages from friends. Add them as a friend and wait for acceptance.")
                                else -> tr("Нельзя начать переписку с этим аккаунтом.", "You cannot start a conversation with this account.")
                            },
                            color = Color(0xFFFFC078), fontSize = 11.sp,
                        )
                    }
                    OutlinedTextField(
                        value = firstMessage,
                        onValueChange = { firstMessage = it.take(500) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr("Первое сообщение", "First message")) },
                        minLines = 2,
                        maxLines = 4,
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                busy = true; error = null
                                try {
                                    val firstMessageText = firstMessage.trim()
                                    val outgoingFirstMessage = if (encryptFirstMessage) MessageEncryption.encrypt(firstMessageText) else firstMessageText
                                    if (outgoingFirstMessage.length > 500) {
                                        error = tr("Зашифрованное первое сообщение превышает лимит 500 символов. Сократи текст.", "The encrypted first message exceeds the 500-character limit. Shorten it.")
                                        return@launch
                                    }
                                    val created = api.createDirectMessage(session, user.accountId, outgoingFirstMessage)
                                    onCreated(created.first)
                                } catch (e: Exception) { error = e.message ?: tr("Не удалось начать чат.", "Could not start chat.") }
                                finally { busy = false }
                            }
                        },
                        enabled = !busy && firstMessage.isNotBlank() && user.accountId != session.accountId && canMessage &&
                            (!encryptFirstMessage || MessageEncryption.estimatedEncryptedLength(firstMessage.trim()) <= 500),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(if (busy) tr("Создание…", "Creating…") else tr("Начать чат", "Start chat")) }
                }
                if (!status.isNullOrBlank()) Text(status!!, color = Accent, fontSize = 12.sp)
                if (!error.isNullOrBlank()) ErrorText(error!!)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Закрыть", "Close")) } },
    )
}

@Composable
private fun ConversationScreen(
    api: GdApi,
    session: AccountSession,
    thread: GdThread,
    messages: List<GdMessage>,
    draft: String,
    onDraftChange: (String) -> Unit,
    refreshing: Boolean,
    sending: Boolean,
    error: String?,
    info: String?,
    showDiagnostics: Boolean,
    rawResponse: String,
    encryptionEnabled: Boolean,
    giphyApiKey: String,
    klipyAppKey: String,
    onToggleEncryption: () -> Unit,
    onBack: () -> Unit,
    onOpenThread: (Long) -> Unit,
    onRefresh: () -> Unit,
    onGroupUpdated: () -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onSearchMessages: (String) -> Unit,
    onReportMessage: (Long, Set<Int>) -> Unit,
    onClearChat: () -> Unit,
    onDeleteChat: () -> Unit,
    onToggleMute: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleDiagnostics: () -> Unit,
    onSend: () -> Unit,
) {
    var emotePickerOpen by remember { mutableStateOf(false) }
    var gifPickerOpen by remember { mutableStateOf(false) }
    var groupDialogOpen by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var dateQuery by remember { mutableStateOf("") }
    val visibleMessages = remember(messages, searchText, dateQuery) {
        messages.filter { message ->
            val displayText = MessageEncryption.decryptOrOriginal(message.text)
            val textOk = searchText.isBlank() || displayText.contains(searchText, ignoreCase = true)
            val dateOk = dateQuery.isBlank() || runCatching {
                val day = java.time.Instant.ofEpochSecond(message.timestamp ?: 0L)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()
                day == dateQuery.trim()
            }.getOrDefault(false)
            textOk && dateOk
        }
    }
    val messageListState = rememberLazyListState()
    val messageScrollScope = rememberCoroutineScope()
    var isAtBottom by remember(thread.id) { mutableStateOf(true) }
    var showJumpToLatest by remember(thread.id) { mutableStateOf(false) }
    LaunchedEffect(messageListState, thread.id) {
        snapshotFlow {
            val layout = messageListState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: -1
            layout.totalItemsCount == 0 || lastVisible >= layout.totalItemsCount - 1
        }.collect { atBottom ->
            isAtBottom = atBottom
            if (atBottom) showJumpToLatest = false
        }
    }
    LaunchedEffect(thread.id, visibleMessages.size, visibleMessages.lastOrNull()?.id, searchText, dateQuery) {
        if (searchText.isNotBlank() || dateQuery.isNotBlank()) {
            showJumpToLatest = false
        } else if (visibleMessages.isNotEmpty()) {
            if (isAtBottom || messageListState.layoutInfo.totalItemsCount == 0) {
                messageListState.animateScrollToItem(visibleMessages.lastIndex)
                showJumpToLatest = false
            } else {
                showJumpToLatest = true
            }
        }
    }
    var deleteTarget by remember { mutableStateOf<GdMessage?>(null) }
    var reportTarget by remember { mutableStateOf<GdMessage?>(null) }
    var reportTargetName by remember { mutableStateOf("") }
    var actionDialog by remember { mutableStateOf("") }
    var actionsMenuOpen by remember { mutableStateOf(false) }
    var messageActionTarget by remember { mutableStateOf<GdMessage?>(null) }
    var forwardTarget by remember { mutableStateOf<GdMessage?>(null) }
    var forwardThreads by remember { mutableStateOf<List<GdThread>>(emptyList()) }
    var forwardLoading by remember { mutableStateOf(false) }
    var forwardError by remember { mutableStateOf<String?>(null) }
    var dmQuery by remember { mutableStateOf<String?>(null) }
    var dmFriendPrompt by remember { mutableStateOf<GdUserSearch?>(null) }
    var dmPromptBusy by remember { mutableStateOf(false) }
    var dmPromptError by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current
    val actionScope = rememberCoroutineScope()
    var senderNames by remember(thread.id) { mutableStateOf<Map<Long, String>>(emptyMap()) }
    val emoteCount = remember(draft) { countGdEmoteTokens(draft) }
    val groupOwnerId = thread.rawFields.getOrNull(9)?.toLongOrNull() ?: 0L
    val canDeleteGroupMessages = !thread.isDm && groupOwnerId == session.accountId
    LaunchedEffect(thread.id, session.accountId, thread.isDm) {
        senderNames = emptyMap()
        if (!thread.isDm) {
            runCatching { api.getThreadMembers(session, thread.id) }
                .onSuccess { data -> senderNames = data.members.associate { it.accountId to it.username } }
        }
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(AppBackground, AppBackground.copy(alpha = 0.97f), PanelBackground.copy(alpha = 0.38f)))).swipeActions(onSwipeRight = onBack)) {
        Surface(
            modifier = Modifier.fillMaxWidth().swipeActions(onSwipeDown = onRefresh),
            color = PanelBackground.copy(alpha = 0.86f),
            tonalElevation = 4.dp,
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
        ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextButton(onClick = onBack) { Text("‹", color = Accent, fontSize = 28.sp) }
            ThreadAvatar(title = thread.title, seed = thread.id, size = 40.dp)
            Column(Modifier.weight(1f)) {
                Text(localizedThreadTitle(thread.title), fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(
                    "${if (thread.isDm) tr("Личный чат", "Direct message") else tr("Групповой чат", "Group chat")} · #${thread.id}${if (encryptionEnabled) " · 🔒" else ""}",
                    color = Muted,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
            if (!thread.isDm) TextButton(onClick = { groupDialogOpen = true }) { Text(tr("Группа", "Group"), fontSize = 11.sp) }
            TextButton(onClick = onRefresh, enabled = !refreshing) { Text(if (refreshing) "…" else "↻", color = Accent, fontSize = 18.sp) }
            Box {
                TextButton(onClick = { actionsMenuOpen = true }) { Text("⋮", color = Accent, fontSize = 22.sp) }
                DropdownMenu(expanded = actionsMenuOpen, onDismissRequest = { actionsMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(if (encryptionEnabled) tr("🔓 Выключить шифрование", "🔓 Disable encryption") else tr("🔒 Включить шифрование", "🔒 Enable encryption")) },
                        onClick = { actionsMenuOpen = false; onToggleEncryption() },
                    )
                    DropdownMenuItem(
                        text = { Text(if (searchOpen) tr("Скрыть поиск сообщений", "Hide message search") else tr("Поиск сообщений", "Search messages")) },
                        onClick = {
                            actionsMenuOpen = false
                            val wasSearchOpen = searchOpen
                            searchOpen = !wasSearchOpen
                            if (wasSearchOpen) { searchText = ""; dateQuery = "" }
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(if (thread.isMuted) tr("Включить уведомления", "Unmute") else tr("Отключить уведомления", "Mute")) },
                        onClick = { actionsMenuOpen = false; onToggleMute() },
                    )
                    DropdownMenuItem(
                        text = { Text(if (thread.isPinned) tr("Открепить чат", "Unpin chat") else tr("Закрепить чат", "Pin chat")) },
                        onClick = { actionsMenuOpen = false; onTogglePin() },
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Очистить историю", "Clear history")) },
                        onClick = { actionsMenuOpen = false; actionDialog = "clear" },
                    )
                    DropdownMenuItem(
                        text = { Text(if (thread.isDm) tr("Удалить переписку", "Leave chat") else tr("Выйти из группы", "Leave group"), color = Color(0xFFFF9B9B)) },
                        onClick = { actionsMenuOpen = false; actionDialog = "delete" },
                    )
                }
            }
        }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(tr("Сообщений: ${messages.size}", "Messages: ${messages.size}"), color = Muted, fontSize = 10.sp)
        }
        AnimatedVisibility(visible = searchOpen, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = searchText, onValueChange = { searchText = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text(tr("Поиск сообщения", "Search messages")) })
                TextButton(onClick = {
                    val q = searchText.trim()
                    if (q.isNotEmpty()) onSearchMessages(q)
                }) { Text(tr("Найти", "Search")) }
            }
            OutlinedTextField(
                value = dateQuery,
                onValueChange = { dateQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                singleLine = true,
                label = { Text(tr("Дата (ГГГГ-ММ-ДД)", "Date (YYYY-MM-DD)")) },
                placeholder = { Text("2026-12-24") },
                shape = RoundedCornerShape(18.dp),
            )
            }
        }
        AnimatedVisibility(visible = !error.isNullOrBlank(), enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            StatusLine(error = error, info = null)
        }

        if (messages.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr("Пока нет сообщений", "No messages yet"), fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(7.dp))
                    Text(tr("Здесь пока нет сообщений или сервер не вернул историю.", "There are no messages here yet, or the server returned no history."), color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                }
            }
        } else if (visibleMessages.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(tr("Сообщения не найдены.", "No matching messages."), color = Muted)
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = messageListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(visibleMessages, key = { it.id }) { message ->
                    val isMine = message.senderId == session.accountId
                    val isSystemMessage = message.isSystem || message.senderId == 0L
                    val senderLabel = when {
                        isMine -> tr("Вы", "You")
                        thread.isDm -> thread.title
                        else -> senderNames[message.senderId] ?: tr("Участник", "Member")
                    }
                    if (isSystemMessage) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.88f),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF26313E)),
                                shape = RoundedCornerShape(18.dp),
                            ) {
                                Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(tr("СИСТЕМА", "SYSTEM"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    GdMessageContent(if (isSystemMessage) localizeUiMessage(MessageEncryption.decryptOrOriginal(message.text)) else MessageEncryption.decryptOrOriginal(message.text), giphyApiKey, klipyAppKey)
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.84f).widthIn(max = 440.dp).animateContentSize().combinedClickable(
                                    onClick = {},
                                    onLongClick = { messageActionTarget = message },
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isMine) Color(0xFF174354) else PanelBackground,
                                ),
                                shape = RoundedCornerShape(
                                    topStart = 19.dp,
                                    topEnd = 19.dp,
                                    bottomEnd = if (isMine) 6.dp else 19.dp,
                                    bottomStart = if (isMine) 19.dp else 6.dp,
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            ) {
                                Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp)) {
                                    Text(senderLabel, color = if (isMine) Accent else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    GdMessageContent(MessageEncryption.decryptOrOriginal(message.text), giphyApiKey, klipyAppKey)
                                }
                            }
                        }
                    }
                }
            }
            if (showJumpToLatest) {
                TextButton(
                    onClick = {
                        if (visibleMessages.isNotEmpty()) {
                            messageScrollScope.launch { messageListState.animateScrollToItem(visibleMessages.lastIndex) }
                            showJumpToLatest = false
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                ) { Text(tr("↓ Новые сообщения", "↓ New messages")) }
            }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            shape = RoundedCornerShape(24.dp),
            color = PanelBackground.copy(alpha = 0.96f),
            tonalElevation = 4.dp,
        ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            TextButton(onClick = { emotePickerOpen = true }) {
                GdEmoteIcon(GdEmotesByName.getValue("easy"), iconSize = 28.dp)
            }
            TextButton(onClick = { gifPickerOpen = true }) { Text("GIF", color = Accent, fontWeight = FontWeight.Bold) }
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(tr("Сообщение…", "Message…")) },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                shape = RoundedCornerShape(18.dp),
            )
            Button(
                onClick = onSend,
                enabled = draft.isNotBlank() && !sending && emoteCount <= GD_MAX_MESSAGE_EMOTES &&
                    (!encryptionEnabled || MessageEncryption.estimatedEncryptedLength(draft.trim()) <= 500),
            ) {
                Text(if (sending) "…" else tr("Отпр.", "Send"))
            }
        }
        }
        if (emotePickerOpen) {
            GdEmotePickerDialog(
                currentCount = emoteCount,
                onPick = { emote ->
                    if (countGdEmoteTokens(draft) < GD_MAX_MESSAGE_EMOTES) {
                        onDraftChange(draft + ":${emote.name}:")
                    }
                },
                onDismiss = { emotePickerOpen = false },
            )
        }
        if (gifPickerOpen) {
            GifPickerDialog(
                giphyKey = giphyApiKey,
                klipyKey = klipyAppKey,
                onPick = { token ->
                    onDraftChange((if (draft.isBlank()) token else "$draft $token").take(500))
                    gifPickerOpen = false
                },
                onDismiss = { gifPickerOpen = false },
            )
        }
        val displayedLength = if (encryptionEnabled) MessageEncryption.estimatedEncryptedLength(draft.trim()) else draft.length
        Text(
            "${if (encryptionEnabled) "enc $displayedLength/500" else "${draft.length}/500"} · emotes $emoteCount/$GD_MAX_MESSAGE_EMOTES · ${BuildConfig.VERSION_NAME}",
            modifier = Modifier.align(Alignment.End).padding(end = 14.dp, bottom = 6.dp),
            color = if (encryptionEnabled && displayedLength > 500) Color(0xFFFF9B9B) else Muted,
            fontSize = 10.sp,
        )
    }
    if (groupDialogOpen && !thread.isDm) {
        GroupManagementDialog(
            api = api,
            session = session,
            thread = thread,
            onDismiss = { groupDialogOpen = false },
            onUpdated = onGroupUpdated,
        )
    }
    if (messageActionTarget != null) {
        val target = messageActionTarget!!
        val mine = target.senderId == session.accountId
        val canDeleteTarget = !target.deleted && (mine || (!thread.isDm && canDeleteGroupMessages))
        val senderName = senderNames[target.senderId].orEmpty()
        AlertDialog(
            onDismissRequest = { messageActionTarget = null },
            title = { Text(tr("Действия с сообщением", "Message actions")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(onClick = {
                        clipboard.setText(AnnotatedString(MessageEncryption.decryptOrOriginal(target.text)))
                        messageActionTarget = null
                    }, modifier = Modifier.fillMaxWidth()) { Text(tr("Копировать", "Copy"), modifier = Modifier.fillMaxWidth()) }
                    TextButton(onClick = {
                        messageActionTarget = null
                        forwardTarget = target
                        forwardLoading = true
                        forwardError = null
                        actionScope.launch {
                            try { forwardThreads = api.getThreads(session).threads.filter { it.id != thread.id && !it.isRemoved } }
                            catch (e: Exception) { forwardError = e.message ?: tr("Не удалось загрузить чаты", "Could not load chats") }
                            finally { forwardLoading = false }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text(tr("Переслать", "Forward"), modifier = Modifier.fillMaxWidth()) }
                    if (!thread.isDm && !mine && senderName.isNotBlank()) {
                        TextButton(onClick = {
                            messageActionTarget = null
                            dmPromptBusy = true
                            dmPromptError = null
                            actionScope.launch {
                                try {
                                    val user = api.searchUser(session, senderName)
                                    if (user == null) dmPromptError = tr("Не удалось найти автора сообщения.", "Could not find the message author.")
                                    else if (user.friendState == 1) dmQuery = user.username
                                    else dmFriendPrompt = user
                                } catch (e: Exception) { dmPromptError = e.message ?: tr("Не удалось проверить игрока.", "Could not check player.") }
                                finally { dmPromptBusy = false }
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text(tr("Написать лично", "Message privately"), modifier = Modifier.fillMaxWidth()) }
                    }
                    if (!mine && !target.deleted) TextButton(onClick = {
                        messageActionTarget = null
                        reportTarget = target
                        reportTargetName = senderName.ifBlank { thread.title }
                    }, modifier = Modifier.fillMaxWidth()) { Text(tr("Пожаловаться", "Report"), modifier = Modifier.fillMaxWidth()) }
                    if (canDeleteTarget) TextButton(onClick = {
                        messageActionTarget = null
                        deleteTarget = target
                    }, modifier = Modifier.fillMaxWidth()) { Text(tr("Удалить", "Delete"), color = Color(0xFFFF9B9B), modifier = Modifier.fillMaxWidth()) }
                }
            },
            confirmButton = { TextButton(onClick = { messageActionTarget = null }) { Text(tr("Закрыть", "Close")) } },
        )
    }
    if (forwardTarget != null) {
        val target = forwardTarget!!
        AlertDialog(
            onDismissRequest = { forwardTarget = null },
            title = { Text(tr("Переслать сообщение", "Forward message")) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                    when {
                        forwardLoading -> CircularProgressIndicator()
                        forwardError != null -> ErrorText(forwardError!!)
                        forwardThreads.isEmpty() -> Text(tr("Нет других чатов для пересылки.", "No other chats to forward to."))
                        else -> LazyColumn { items(forwardThreads, key = { it.id }) { destination ->
                            TextButton(onClick = {
                                val body = target.text
                                actionScope.launch {
                                    try {
                                        api.sendMessage(session, destination.id, body)
                                        forwardTarget = null
                                        info = tr("Сообщение переслано в ${destination.title}", "Message forwarded to ${destination.title}")
                                    } catch (e: Exception) { forwardError = e.message ?: tr("Не удалось переслать сообщение.", "Could not forward message.") }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text(destination.title, modifier = Modifier.fillMaxWidth()) }
                        } }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { forwardTarget = null }) { Text(tr("Отмена", "Cancel")) } },
        )
    }
    if (dmPromptBusy) AlertDialog(onDismissRequest = {}, title = { Text(tr("Проверка игрока…", "Checking player…")) }, text = { CircularProgressIndicator() }, confirmButton = {})
    if (dmFriendPrompt != null) {
        val user = dmFriendPrompt!!
        AlertDialog(
            onDismissRequest = { dmFriendPrompt = null },
            title = { Text(tr("Добавить в друзья?", "Add friend?")) },
            text = { Text(tr("${user.username} не находится в твоём списке друзей. Отправить запрос дружбы?", "${user.username} is not on your friends list. Send a friend request?")) },
            confirmButton = { TextButton(onClick = {
                dmFriendPrompt = null
                actionScope.launch {
                    try { api.sendFriendRequest(session, user.accountId); info = tr("Запрос дружбы отправлен ${user.username}", "Friend request sent to ${user.username}") }
                    catch (e: Exception) { dmPromptError = e.message ?: tr("Не удалось отправить запрос.", "Could not send request.") }
                }
            }) { Text(tr("Да", "Yes")) } },
            dismissButton = { TextButton(onClick = { dmFriendPrompt = null }) { Text(tr("Нет", "No")) } },
        )
    }
    if (dmQuery != null) {
        NewChatDialog(api = api, session = session, initialQuery = dmQuery!!, encryptFirstMessage = encryptionEnabled,
            onDismiss = { dmQuery = null }, onCreated = { threadId -> dmQuery = null; onOpenThread(threadId) })
    }
    if (!dmPromptError.isNullOrBlank()) {
        AlertDialog(onDismissRequest = { dmPromptError = null }, title = { Text(tr("Не удалось выполнить действие", "Action failed")) }, text = { Text(dmPromptError!!) }, confirmButton = { TextButton(onClick = { dmPromptError = null }) { Text("OK") } })
    }
    if (reportTarget != null) {
        ReportMessageDialog(
            message = reportTarget!!,
            reportedName = reportTargetName.ifBlank { thread.title },
            onDismiss = { reportTarget = null },
            onSubmit = { reasons ->
                val id = reportTarget!!.id
                reportTarget = null
                onReportMessage(id, reasons)
            },
        )
    }
    if (actionDialog == "clear" || actionDialog == "delete") {
        val isClear = actionDialog == "clear"
        AlertDialog(
            onDismissRequest = { actionDialog = "" },
            title = { Text(if (isClear) tr("Очистить историю?", "Clear history?") else if (thread.isDm) tr("Удалить переписку?", "Delete conversation?") else tr("Выйти из группы?", "Leave group?")) },
            text = { Text(if (isClear) tr("История сообщений будет очищена для твоего аккаунта. Другие участники её сохранят.", "The message history will be cleared for your account only. Other members will keep their copies.") else tr("Беседа будет удалена из твоего списка. Для группы повторное вступление возможно только по приглашению.", "The conversation will be removed from your list. To rejoin a group, you will need a new invitation.")) },
            confirmButton = {
                TextButton(onClick = {
                    actionDialog = ""
                    if (isClear) onClearChat() else onDeleteChat()
                }) { Text(if (isClear) tr("Очистить", "Clear") else tr("Продолжить", "Continue"), color = if (isClear) Accent else Color(0xFFFF9B9B)) }
            },
            dismissButton = { TextButton(onClick = { actionDialog = "" }) { Text(tr("Отмена", "Cancel")) } },
        )
    }
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(tr("Удалить сообщение?", "Delete message?")) },
            text = { Text(tr("Сообщение #${deleteTarget!!.id} будет удалено через сервер Geometry Dash.", "Message #${deleteTarget!!.id} will be deleted through the Geometry Dash server.")) },
            confirmButton = {
                TextButton(onClick = {
                    val id = deleteTarget!!.id
                    deleteTarget = null
                    onDeleteMessage(id)
                }) { Text(tr("Удалить", "Delete"), color = Color(0xFFFF9B9B)) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(tr("Отмена", "Cancel")) } },
        )
    }
}

@Composable
private fun ReportMessageDialog(
    message: GdMessage,
    reportedName: String,
    onDismiss: () -> Unit,
    onSubmit: (Set<Int>) -> Unit,
) {
    val reasons = listOf(
        0 to "INAPPROPRIATE CONTENT",
        1 to "HARASSMENT / HATE",
        2 to "SPAM / TROLLING",
        3 to "SCAM / PHISHING",
        7 to "THREATS / DANGER",
    )
    var selected by remember(message.id) { mutableStateOf(setOf<Int>()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("ЖАЛОБА", "REPORT")) },
        text = {
            Column(Modifier.fillMaxWidth().height(330.dp).verticalScroll(rememberScrollState())) {
                Text(reportedName, fontWeight = FontWeight.Bold)
                Text("Message #${message.id}", color = Muted, fontSize = 11.sp)
                Text(tr("ВЫБЕРИ ОДНУ ИЛИ НЕСКОЛЬКО ПРИЧИН:", "SELECT ONE OR MORE REASONS:"), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
                reasons.forEach { (id, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = id in selected, onCheckedChange = { checked -> selected = if (checked) selected + id else selected - id })
                        Text(label, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSubmit(selected) }, enabled = selected.isNotEmpty()) { Text(tr("ОТПРАВИТЬ ЖАЛОБУ", "REPORT")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("ОТМЕНА", "CANCEL")) } },
    )
}

@Composable
private fun GroupManagementDialog(
    api: GdApi,
    session: AccountSession,
    thread: GdThread,
    onDismiss: () -> Unit,
    onUpdated: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val ownerId = thread.rawFields.getOrNull(9)?.toLongOrNull() ?: 0L
    val isOwner = ownerId == session.accountId
    val currentIcon = thread.rawFields.getOrNull(22).orEmpty().trim()
    val currentDescription = remember(thread.id, thread.rawFields) {
        GdProtocol.decodeBase64(thread.rawFields.getOrNull(21))
    }

    var memberData by remember(thread.id) { mutableStateOf<GdThreadMembersResult?>(null) }
    var friends by remember(thread.id) { mutableStateOf<List<GdFriend>>(emptyList()) }
    var loading by remember(thread.id) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var titleText by remember(thread.id, thread.title) { mutableStateOf(thread.title) }
    var descriptionText by remember(thread.id, currentDescription) { mutableStateOf(currentDescription) }
    var friendQuery by remember { mutableStateOf("") }
    var selectedFriends by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var iconPickerOpen by remember { mutableStateOf(false) }
    var pendingMemberAction by remember { mutableStateOf<Pair<GdThreadMember, Boolean>?>(null) }

    suspend fun reloadLists() {
        memberData = api.getThreadMembers(session, thread.id)
        friends = api.getFriends(session)
        selectedFriends = emptySet()
    }

    LaunchedEffect(thread.id, session.accountId) {
        loading = true
        error = null
        try {
            reloadLists()
        } catch (e: Exception) {
            error = e.message ?: "Не удалось загрузить данные группы."
        } finally {
            loading = false
        }
    }

    fun performAction(successText: String, action: suspend () -> String) {
        if (busy) return
        scope.launch {
            busy = true
            error = null
            status = null
            try {
                action()
                status = successText
                onUpdated()
                reloadLists()
            } catch (e: Exception) {
                error = e.message ?: "Действие не выполнено."
                if (e is GdApiException && !e.serverResponse.isNullOrBlank()) {
                    val serverText = GdProtocol.parseServerError(e.serverResponse)
                    if (!serverText.isNullOrBlank()) error = serverText
                }
            } finally {
                busy = false
            }
        }
    }

    val activeMembers = memberData?.members.orEmpty()
    val pendingInvites = memberData?.invites.orEmpty()
    val occupiedIds = (activeMembers + pendingInvites).map { it.accountId }.toSet()
    val slotsLeft = (10 - occupiedIds.size).coerceAtLeast(0)
    val candidates = friends.filter { friend ->
        friend.accountId != session.accountId && friend.accountId !in occupiedIds &&
            (friendQuery.isBlank() || friend.username.contains(friendQuery.trim(), ignoreCase = true))
    }

    Dialog(
        onDismissRequest = { if (!busy && !iconPickerOpen) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.92f),
            shape = RoundedCornerShape(18.dp),
            color = PanelBackground,
        ) {
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Управление группой", "Group management"), color = Accent, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text(tr("${thread.title} · ${activeMembers.size}/10 участников", "${thread.title} · ${activeMembers.size}/10 members"), color = Muted, fontSize = 11.sp)
                    }
                    TextButton(onClick = onDismiss, enabled = !busy) { Text(tr("Закрыть", "Close")) }
                }
                Divider(color = Color(0xFF344354), modifier = Modifier.padding(vertical = 8.dp))
                StatusLine(error = error, info = status)
                if (loading) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Text(tr("Участники", "Members"), color = Accent, fontWeight = FontWeight.Bold)
                        if (activeMembers.isEmpty()) {
                            Text(tr("Список участников пуст или недоступен.", "The member list is empty or unavailable."), color = Muted, fontSize = 12.sp)
                        }
                        activeMembers.forEach { member ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Color(0xFF202C3A), RoundedCornerShape(10.dp)).padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(member.username, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        when {
                                            member.accountId == ownerId -> tr("Владелец · ${member.accountId}", "Owner · ${member.accountId}")
                                            member.accountId == session.accountId -> tr("Это вы · ${member.accountId}", "You · ${member.accountId}")
                                            else -> "Account ID ${member.accountId}"
                                        },
                                        color = Muted,
                                        fontSize = 10.sp,
                                    )
                                }
                                if (isOwner && member.accountId != ownerId && member.accountId != session.accountId) {
                                    TextButton(onClick = { pendingMemberAction = member to true }, enabled = !busy) {
                                        Text(tr("Передать", "Transfer"), color = Accent, fontSize = 10.sp)
                                    }
                                    TextButton(onClick = { pendingMemberAction = member to false }, enabled = !busy) {
                                        Text(tr("Кик", "Remove"), color = Color(0xFFFF9B9B), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                        if (pendingInvites.isNotEmpty()) {
                            Text(tr("Ожидают принятия приглашения: ${pendingInvites.size}", "Pending invitations: ${pendingInvites.size}"), color = Muted, fontSize = 11.sp)
                            pendingInvites.forEach { invite ->
                                Text("• ${invite.username}", color = Muted, fontSize = 11.sp)
                            }
                        }

                        Divider(color = Color(0xFF344354))
                        Text(tr("Добавить друзей", "Add friends"), color = Accent, fontWeight = FontWeight.Bold)
                        Text(tr("В GD можно пригласить только друзей. Они появятся в группе после принятия приглашения.", "In Geometry Dash, only friends can be invited. They will join the group after accepting the invitation."), color = Muted, fontSize = 11.sp)
                        Text(tr("Свободно мест: $slotsLeft из 10", "Available slots: $slotsLeft of 10"), color = Muted, fontSize = 11.sp)
                        OutlinedTextField(
                            value = friendQuery,
                            onValueChange = { friendQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(tr("Поиск среди друзей", "Search friends")) },
                        )
                        if (candidates.isEmpty()) {
                            Text(tr("Нет подходящих друзей для добавления.", "No eligible friends to add."), color = Muted, fontSize = 12.sp)
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().height(180.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                items(candidates, key = { it.accountId }) { friend ->
                                    val checked = friend.accountId in selectedFriends
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable(
                                            enabled = !busy && (checked || selectedFriends.size < slotsLeft),
                                        ) {
                                            selectedFriends = if (checked) selectedFriends - friend.accountId else selectedFriends + friend.accountId
                                        }.padding(horizontal = 4.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { value ->
                                                selectedFriends = if (value) selectedFriends + friend.accountId else selectedFriends - friend.accountId
                                            },
                                            enabled = !busy && (checked || selectedFriends.size < slotsLeft),
                                        )
                                        Column {
                                            Text(friend.username, fontSize = 12.sp)
                                            Text(tr("ID аккаунта ${friend.accountId}", "Account ID ${friend.accountId}"), color = Muted, fontSize = 9.sp)
                                        }
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = {
                                val ids = selectedFriends.toList()
                                performAction(tr("Приглашения отправлены", "Invitations sent")) { api.inviteThreadMembers(session, thread.id, ids) }
                            },
                            enabled = !busy && selectedFriends.isNotEmpty() && selectedFriends.size <= slotsLeft,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(if (busy) tr("Выполняется…", "Working…") else tr("Пригласить выбранных (${selectedFriends.size})", "Invite selected (${selectedFriends.size})")) }

                        if (isOwner) {
                            Divider(color = Color(0xFF344354))
                            Text(tr("Параметры владельца", "Owner settings"), color = Accent, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = titleText,
                                onValueChange = { titleText = it.take(30) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                label = { Text(tr("Название группы", "Group name")) },
                            )
                            OutlinedButton(
                                onClick = { performAction(tr("Название группы изменено", "Group name updated")) { api.renameThread(session, thread.id, titleText.trim()) } },
                                enabled = !busy && titleText.trim().isNotBlank() && titleText.trim() != thread.title,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(tr("Переименовать группу", "Rename group")) }

                            OutlinedTextField(
                                value = descriptionText,
                                onValueChange = { descriptionText = it.take(300) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 4,
                                label = { Text(tr("Описание группы", "Group description")) },
                            )
                            Text("${descriptionText.length}/300", color = Muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                            OutlinedButton(
                                onClick = { performAction(tr("Описание группы изменено", "Group description updated")) { api.changeThreadDescription(session, thread.id, descriptionText) } },
                                enabled = !busy && descriptionText != currentDescription,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(tr("Сохранить описание", "Save description")) }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(tr("Иконка группы", "Group icon"), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(if (currentIcon.isBlank()) tr("Не выбрана", "Not selected") else tr("Текущий emote: $currentIcon", "Current emote: $currentIcon"), color = Muted, fontSize = 10.sp)
                                }
                                GdEmotesByName[currentIcon.lowercase()]?.let { GdEmoteIcon(it, iconSize = 34.dp) }
                                OutlinedButton(onClick = { iconPickerOpen = true }, enabled = !busy) { Text(tr("Изменить", "Change")) }
                            }

                            Text(tr("Кто может добавлять участников", "Who can add members"), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { performAction(tr("Теперь добавлять могут все участники", "All members can now add people")) { api.setThreadInvitePolicy(session, thread.id, ownerOnly = false) } },
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                ) { Text("Anyone") }
                                OutlinedButton(
                                    onClick = { performAction(tr("Добавлять может только владелец", "Only the owner can now add people")) { api.setThreadInvitePolicy(session, thread.id, ownerOnly = true) } },
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                ) { Text("Owner only") }
                            }
                            Text(tr("Сервер применяет права сразу; после смены приглашать участников смогут только выбранные роли.", "Permissions take effect immediately. Only the selected roles can invite members after this change."), color = Muted, fontSize = 10.sp)
                        } else {
                            Text(tr("Настройки владельца недоступны для вашего аккаунта.", "Owner settings are not available for your account."), color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (pendingMemberAction != null) {
        val (member, transfer) = pendingMemberAction!!
        AlertDialog(
            onDismissRequest = { pendingMemberAction = null },
            title = { Text(if (transfer) tr("Передать лидерство?", "Transfer ownership?") else tr("Исключить участника?", "Remove member?")) },
            text = {
                Text(
                    if (transfer) tr("${member.username} станет новым владельцем группы. У вас больше не будет прав владельца.", "${member.username} will become the new group owner. You will no longer have owner permissions.")
                    else tr("${member.username} будет исключён из этой группы.", "${member.username} will be removed from this group.")
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingMemberAction = null
                    if (transfer) {
                        performAction(tr("Владелец группы изменён", "Group owner changed")) { api.transferThreadOwner(session, thread.id, member.accountId) }
                    } else {
                        performAction(tr("Участник исключён", "Member removed")) { api.kickThreadMember(session, thread.id, member.accountId) }
                    }
                }) { Text(if (transfer) tr("Передать", "Transfer") else tr("Исключить", "Remove")) }
            },
            dismissButton = { TextButton(onClick = { pendingMemberAction = null }) { Text(tr("Отмена", "Cancel")) } },
        )
    }

    if (iconPickerOpen) {
        GdEmotePickerDialog(
            currentCount = 0,
            title = tr("Иконка группового чата", "Group chat icon"),
            helperText = tr("Выбери встроенный emote Geometry Dash для иконки группы.", "Choose a built-in Geometry Dash emote for the group icon."),
            onPick = { emote ->
                iconPickerOpen = false
                performAction(tr("Иконка группы изменена", "Group icon updated")) { api.changeThreadIcon(session, thread.id, emote.name) }
            },
            onDismiss = { iconPickerOpen = false },
        )
    }
}

@Composable
private fun StatusLine(error: String?, info: String?) {
    if (!error.isNullOrBlank() || !info.isNullOrBlank()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
            if (!error.isNullOrBlank()) ErrorText(error)
            if (!info.isNullOrBlank()) Text(localizeUiMessage(info), color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ErrorText(message: String) {
    Text(localizeUiMessage(message), color = Color(0xFFFF8C8C), fontSize = 12.sp)
}
