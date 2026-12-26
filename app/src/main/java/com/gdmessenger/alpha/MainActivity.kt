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
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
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
import com.gdmessenger.alpha.data.GdAccountSettings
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
import com.gdmessenger.alpha.data.GdGameNotification
import com.gdmessenger.alpha.data.GdPlayerLevelComment
import com.gdmessenger.alpha.data.GdProtocol
import com.gdmessenger.alpha.data.SessionStore
import com.gdmessenger.alpha.data.MessageEncryption
import com.gdmessenger.alpha.notifications.MessageNotifications
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Telegram-style color scheme
private var AppBackground by mutableStateOf(Color(0xFF0E1621))
private var PanelBackground by mutableStateOf(Color(0xFF17212B))
private var ChatBackground by mutableStateOf(Color(0xFF0E1621))
private var Accent by mutableStateOf(Color(0xFF5288C1))
private var Muted by mutableStateOf(Color(0xFF8A95A0))
private var IncomingBubble by mutableStateOf(Color(0xFF182533))
private var OutgoingBubble by mutableStateOf(Color(0xFF2B5278))
private var Divider by mutableStateOf(Color(0xFF0F1A25))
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
    var conversationProfileTarget by remember { mutableStateOf<Long?>(null) }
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
        Accent = Color(prefs.getLong("accent", 0xFF5288C1L))
        if (dark) {
            AppBackground = Color(0xFF0E1621)
            PanelBackground = Color(0xFF17212B)
            ChatBackground = Color(0xFF0E1621)
            Muted = Color(0xFF8A95A0)
            IncomingBubble = Color(0xFF182533)
            OutgoingBubble = Color(0xFF2B5278)
            Divider = Color(0xFF0F1A25)
        } else {
            AppBackground = Color(0xFFFFFFFF)
            PanelBackground = Color(0xFFFFFFFF)
            ChatBackground = Color(0xFFF4F4F5)
            Muted = Color(0xFF707579)
            IncomingBubble = Color(0xFFFFFFFF)
            OutgoingBubble = Color(0xFFEFFFDE)
            Divider = Color(0xFFE7E8EA)
        }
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
                encryptionDefault = encryptionDefault,
                onSaveEncryptionDefault = { value -> encryptionDefault = value; encryptionRevision++ },
                onGifKeysSaved = { giphy, klipy ->
                    gifPrefs.edit().putString("giphy_api_key", giphy).putString("klipy_app_key", klipy).apply()
                    gifCredentialsRevision++
                },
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
                onInfo = { info = it },
                onOpenProfile = { accountId -> conversationProfileTarget = accountId },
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

    if (session != null && conversationProfileTarget != null) {
        GdBrowserHub(
            api = api, session = session!!, onDismiss = { conversationProfileTarget = null },
            startPage = "profile", initialAccountId = conversationProfileTarget!!,
        )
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
    encryptionDefault: Boolean,
    onSaveEncryptionDefault: (Boolean) -> Unit,
    onGifKeysSaved: (String, String) -> Unit,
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
    var browserOpen by remember { mutableStateOf(false) }
    var accountSettingsOpen by remember { mutableStateOf(false) }
    var browserStartPage by remember { mutableStateOf("browser") }
    var browserTargetAccountId by remember { mutableStateOf(session.accountId) }
    var gameNotifications by remember { mutableStateOf<List<GdGameNotification>>(emptyList()) }
    var gameNotificationsOpen by remember { mutableStateOf(false) }
    var gameNotificationsLoading by remember { mutableStateOf(false) }
    var gameNotificationsError by remember { mutableStateOf<String?>(null) }
    val notificationScope = rememberCoroutineScope()
    fun refreshGameNotifications() {
        notificationScope.launch {
            gameNotificationsLoading = true
            gameNotificationsError = null
            try { gameNotifications = api.getGameNotifications(session) }
            catch (e: Exception) { gameNotificationsError = e.message ?: tr("Не удалось загрузить уведомления Geometry Dash.", "Could not load Geometry Dash notifications.") }
            finally { gameNotificationsLoading = false }
        }
    }
    LaunchedEffect(session.accountId) { refreshGameNotifications() }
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
            .background(AppBackground),
    ) {
        Column(Modifier.fillMaxSize()) {
            // Telegram-style header with shadow
            Surface(
                modifier = Modifier.fillMaxWidth().swipeActions(onSwipeDown = onRefresh),
                color = PanelBackground,
                shadowElevation = 2.dp,
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Гамбургер меню (в Telegram слева)
                        IconButton(onClick = { settingsOpen = true }) {
                            Text("☰", fontSize = 28.sp, color = MaterialTheme.colorScheme.onSurface)
                        }

                        Text(
                            tr("GD Messenger", "GD Messenger"),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f).padding(start = 8.dp)
                        )

                        // Native Geometry Dash notification feed, immediately left of chat search.
                        Box {
                            IconButton(onClick = { gameNotificationsOpen = true; refreshGameNotifications() }) {
                                Text("🔔", fontSize = 20.sp)
                            }
                            val newNotifications = gameNotifications.count { it.isNew }
                            if (newNotifications > 0) {
                                Surface(
                                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp),
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    color = Color(0xFFE45B65),
                                ) {
                                    Text(
                                        if (newNotifications > 99) "99+" else newNotifications.toString(),
                                        color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        // Поиск
                        IconButton(onClick = { chatSearchOpen = !chatSearchOpen; if (!chatSearchOpen) chatQuery = "" }) {
                            Text(if (chatSearchOpen) "✕" else "🔍", fontSize = 20.sp)
                        }
                    }

                    // Кнопки быстрого доступа
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(onClick = { friendsOpen = true }, modifier = Modifier.weight(1f)) {
                            Text(tr("Друзья", "Friends"), maxLines = 1, fontSize = 13.sp)
                        }
                        OutlinedButton(onClick = { legacyOpen = true }, modifier = Modifier.weight(1f)) {
                            Text("Legacy", maxLines = 1, fontSize = 13.sp)
                        }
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
                        // Telegram-style chat card
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !thread.isRemoved) { onSelect(thread) },
                            color = Color.Transparent,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (thread.isDm && thread.accountId > 0L) {
                                    GdLocalAvatar(thread.accountId, thread.title, 56.dp)
                                } else {
                                    GdLocalAvatar(thread.id, thread.title, 56.dp, storageKey = "group_${thread.id}")
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            localizedThreadTitle(thread.title),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp,
                                            maxLines = 1,
                                            modifier = Modifier.weight(1f)
                                        )

                                        // Время последнего сообщения
                                        Text(
                                            "12:34", // TODO: format timestamp
                                            color = Muted,
                                            fontSize = 13.sp
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            localizedThreadPreview(thread.preview).ifBlank { tr("Нет текста предпросмотра", "No preview") },
                                            color = Muted,
                                            maxLines = 1,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )

                                        // Счётчик непрочитанных
                                        if (thread.unreadCount > 0) {
                                            Surface(
                                                color = Accent,
                                                shape = androidx.compose.foundation.shape.CircleShape
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        thread.unreadCount.toString(),
                                                        color = Color.White,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Индикаторы pin/mute
                                    if (thread.isPinned || thread.isMuted) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (thread.isPinned) {
                                                Text("📌", fontSize = 12.sp)
                                            }
                                            if (thread.isMuted) {
                                                Text("🔕", fontSize = 12.sp)
                                            }
                                        }
                                    }

                                    if (thread.isRemoved) {
                                        Text(
                                            tr("Нет доступа: вы больше не участник", "No access: you are no longer a member"),
                                            color = Color(0xFFFF6B6B),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Разделитель между чатами
                        Divider(
                            color = Divider,
                            modifier = Modifier.padding(start = 82.dp)
                        )
                    }
                }
            }
        }
        if (tab != "INVITES") {
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                FloatingActionButton(
                    onClick = { browserStartPage = "profile"; browserTargetAccountId = session.accountId; browserOpen = true },
                    containerColor = PanelBackground, contentColor = Accent,
                    shape = androidx.compose.foundation.shape.CircleShape,
                ) { GdLocalAvatar(session.accountId, session.username, 40.dp) }
                FloatingActionButton(
                    onClick = { browserStartPage = "lists"; browserTargetAccountId = session.accountId; browserOpen = true },
                    containerColor = PanelBackground, contentColor = Accent,
                    shape = androidx.compose.foundation.shape.CircleShape,
                ) { Text("☷", fontSize = 22.sp) }
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                    FloatingActionButton(
                        onClick = { browserStartPage = "browser"; browserTargetAccountId = session.accountId; browserOpen = true },
                        containerColor = PanelBackground, contentColor = Accent,
                        shape = androidx.compose.foundation.shape.CircleShape,
                    ) { Text("🌐", fontSize = 22.sp) }
                    FloatingActionButton(
                        onClick = { accountSettingsOpen = true },
                        containerColor = PanelBackground, contentColor = Accent,
                        shape = androidx.compose.foundation.shape.CircleShape,
                    ) { Text("⚙", fontSize = 22.sp) }
                }
            }
            // New chat action
            FloatingActionButton(
                onClick = { newChatInitialQuery = ""; newChatOpen = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 16.dp),
                containerColor = Accent,
                contentColor = Color.White,
                shape = androidx.compose.foundation.shape.CircleShape,
            ) {
                Text("✎", fontSize = 26.sp, fontWeight = FontWeight.Normal)
            }
        }
    }
    if (browserOpen) GdBrowserHub(api = api, session = session, onDismiss = { browserOpen = false }, startPage = browserStartPage, initialAccountId = browserTargetAccountId)
    if (accountSettingsOpen) {
        AccountSettingsDialog(
            api = api,
            session = session,
            onDismiss = { accountSettingsOpen = false },
        )
    }
    if (gameNotificationsOpen) {
        GameNotificationsDialog(
            notifications = gameNotifications,
            loading = gameNotificationsLoading,
            error = gameNotificationsError,
            onRefresh = ::refreshGameNotifications,
            onDismiss = { gameNotificationsOpen = false },
        )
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
            onOpenProfile = { friend ->
                friendsOpen = false
                browserStartPage = "profile"
                browserTargetAccountId = friend.accountId
                browserOpen = true
            },
        )
    }
    if (settingsOpen) SettingsDialog(
        onDismiss = { settingsOpen = false },
        onLogout = onLogout,
        encryptionDefault = encryptionDefault,
        onSaveEncryptionDefault = onSaveEncryptionDefault,
        onGifKeysSaved = onGifKeysSaved,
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
private fun MessageActionItem(
    icon: String,
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = icon,
                fontSize = 22.sp,
            )
            Text(
                text = text,
                fontSize = 16.sp,
                color = textColor,
            )
        }
    }
}

@Composable
private fun ThreadAvatar(title: String, seed: Long, size: androidx.compose.ui.unit.Dp = 48.dp) {
    // Telegram-style gradient avatars
    val avatarColors = listOf(
        Color(0xFFE17076) to Color(0xFFD55A5F), // Red
        Color(0xFFFAA774) to Color(0xFFF89053), // Orange
        Color(0xFF6EC9CB) to Color(0xFF53B9BC), // Cyan
        Color(0xFF72D572) to Color(0xFF5AC55A), // Green
        Color(0xFF8E85EE) to Color(0xFF7E75DD), // Purple
        Color(0xFFEE7AAE) to Color(0xFFDD699D), // Pink
    )
    val (startColor, endColor) = avatarColors[Math.floorMod(seed, avatarColors.size.toLong()).toInt()]

    Surface(
        modifier = Modifier.size(size),
        shape = androidx.compose.foundation.shape.CircleShape,  // Круглая форма как в Telegram
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(startColor, endColor))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title.trim().firstOrNull()?.uppercase() ?: "G",
                color = Color.White,
                fontSize = if (size < 44.dp) 16.sp else 20.sp,
                fontWeight = FontWeight.Medium,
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
private fun GameNotificationsDialog(
    notifications: List<GdGameNotification>,
    loading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Geometry Dash", modifier = Modifier.weight(1f))
                TextButton(onClick = onRefresh, enabled = !loading) { Text("↻") }
            }
        },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 480.dp)) {
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (!error.isNullOrBlank()) ErrorText(error)
                if (!loading && notifications.isEmpty() && error.isNullOrBlank()) {
                    Text(tr("Игровых уведомлений пока нет.", "No game notifications yet."), color = Muted)
                }
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 430.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(notifications, key = { it.id }) { notification ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = PanelBackground)) {
                            Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                                Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                    val emote = GdEmotesByName[notification.emoteIcon.lowercase()]
                                    if (emote != null) GdEmoteIcon(emote, iconSize = 34.dp)
                                    else Text(
                                        when (notification.type) {
                                            11 -> "⬇️"
                                            13 -> "👥"
                                            14 -> "🤝"
                                            15 -> "⭐"
                                            10 -> "🆕"
                                            else -> "🔔"
                                        }, fontSize = 24.sp,
                                    )
                                    if (notification.isNew) {
                                        Surface(Modifier.align(Alignment.TopStart).size(8.dp), color = Color(0xFF65D58A), shape = androidx.compose.foundation.shape.CircleShape) {}
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        notification.title.ifBlank {
                                            when (notification.type) {
                                                11 -> tr("Загрузка уровня", "Level downloads")
                                                13 -> tr("Подписчики", "Followers")
                                                14 -> tr("Запрос дружбы принят", "Friend request accepted")
                                                15 -> tr("Уровень получил оценку", "Level rated")
                                                10 -> tr("Новый уровень", "New level")
                                                else -> tr("Уведомление игры", "Game notification")
                                            }
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                    )
                                    if (notification.description.isNotBlank()) GdMessageText(notification.description)
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(notification.age, color = Muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                        if (notification.levelId > 0) Text("Level ${notification.levelId}", color = Accent, fontSize = 10.sp)
                                        else if (notification.username.isNotBlank()) Text(notification.username, color = Accent, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Закрыть", "Close")) } },
    )
}

@Composable
private fun FriendsDialog(
    api: GdApi,
    session: AccountSession,
    onDismiss: () -> Unit,
    onMessageFriend: (GdFriend) -> Unit,
    onOpenProfile: (GdFriend) -> Unit,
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
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(Modifier.size(44.dp).clickable(enabled = !removing) { onOpenProfile(friend) }) {
                            GdLocalAvatar(friend.accountId, friend.username, 44.dp)
                        }
                        Column(
                            Modifier.weight(1f).clickable(enabled = !removing) { onOpenProfile(friend) }.padding(vertical = 3.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(friend.username, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Account ID ${friend.accountId}", color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { onMessageFriend(friend) }, enabled = !removing,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        ) { Text(tr("Чат", "Chat"), fontSize = 11.sp, maxLines = 1) }
                        TextButton(
                            onClick = { pendingRemoval = friend }, enabled = !removing,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 3.dp, vertical = 4.dp),
                        ) { Text("✕", color = Color(0xFFFF9B9B), fontSize = 13.sp) }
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
                var customAccentHex by remember { mutableStateOf(prefs.getLong("accent", 0xFF5288C1L).toString(16).takeLast(6).uppercase()) }
                val accents = listOf(
                    0xFF5288C1L to tr("Telegram Синий", "Telegram Blue"),
                    0xFF8A7CFFL to tr("Фиолетовый", "Purple"),
                    0xFF67D391L to tr("Зелёный", "Green"),
                    0xFFFF6B6BL to tr("Красный", "Red")
                )
                accents.forEach { (argb, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(argb), shape = androidx.compose.foundation.shape.CircleShape, modifier = Modifier.size(28.dp)) {}
                        TextButton(onClick = { Accent = Color(argb); prefs.edit().putLong("accent", argb).apply(); customAccentHex = argb.toString(16).takeLast(6).uppercase() }) { Text(label, color = if (Accent == Color(argb)) Accent else Muted) }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customAccentHex, onValueChange = { customAccentHex = it.filter { ch -> ch.isLetterOrDigit() }.take(6).uppercase() },
                        modifier = Modifier.weight(1f), singleLine = true, label = { Text("HEX · RRGGBB") },
                    )
                    Button(onClick = {
                        val rgb = customAccentHex.toLongOrNull(16)
                        if (customAccentHex.length == 6 && rgb != null && rgb in 0L..0xFFFFFFL) {
                            val argb = 0xFF000000L or rgb
                            Accent = Color(argb); prefs.edit().putLong("accent", argb).apply()
                        }
                    }, enabled = customAccentHex.length == 6) { Text("OK") }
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
                    onValueChange = { value -> giphyKey = value.trim(); gifPrefs.edit().putString("giphy_api_key", giphyKey).apply() },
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
                    onValueChange = { value -> klipyKey = value.trim(); gifPrefs.edit().putString("klipy_app_key", klipyKey).apply() },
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
                if (dark) {
                    AppBackground = Color(0xFF0E1621)
                    PanelBackground = Color(0xFF17212B)
                    ChatBackground = Color(0xFF0E1621)
                    Muted = Color(0xFF8A95A0)
                    IncomingBubble = Color(0xFF182533)
                    OutgoingBubble = Color(0xFF2B5278)
                    Divider = Color(0xFF0F1A25)
                } else {
                    AppBackground = Color(0xFFFFFFFF)
                    PanelBackground = Color(0xFFFFFFFF)
                    ChatBackground = Color(0xFFF4F4F5)
                    Muted = Color(0xFF707579)
                    IncomingBubble = Color(0xFFFFFFFF)
                    OutgoingBubble = Color(0xFFEFFFDE)
                    Divider = Color(0xFFE7E8EA)
                }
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
private fun AccountSettingsDialog(
    api: GdApi,
    session: AccountSession,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var settings by remember(session.accountId) { mutableStateOf(GdAccountSettings()) }
    var loading by remember { mutableStateOf(true) }
    var loaded by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var loadAttempt by remember { mutableStateOf(0) }
    var socialLinksOpen by remember { mutableStateOf(false) }
    var customTokenOpen by remember { mutableStateOf(false) }

    LaunchedEffect(session.accountId, loadAttempt) {
        loading = true
        loaded = false
        loadError = null
        try {
            settings = api.getAccountSettings(session)
            loaded = true
        } catch (e: Exception) {
            loadError = e.message ?: tr("Не удалось загрузить настройки аккаунта.", "Could not load account settings.")
        } finally {
            loading = false
        }
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("ACCOUNT SETTINGS", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp)
                Text(session.username, color = Muted, fontSize = 12.sp)
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 540.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (!loadError.isNullOrBlank()) {
                    ErrorText(loadError!!)
                    OutlinedButton(onClick = { loadAttempt++ }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                        Text(tr("Повторить загрузку", "Retry loading"))
                    }
                }
                if (loaded) {
                    AccountSettingChoice(
                        title = "DIRECT MESSAGES",
                        selectedValue = settings.messageState,
                        choices = if (settings.messageState == 0) listOf("ALL" to 0, "FRIENDS" to 1, "OFF" to 2) else listOf("FRIENDS" to 1, "OFF" to 2),
                        onSelect = { settings = settings.copy(messageState = it) },
                        enabled = !saving,
                    )
                    AccountSettingChoice(
                        title = "FRIEND REQUESTS",
                        selectedValue = settings.friendRequestState,
                        choices = listOf("MESSAGES" to 2, "ON" to 0, "OFF" to 1),
                        onSelect = { settings = settings.copy(friendRequestState = it) },
                        enabled = !saving,
                    )
                    AccountSettingChoice(
                        title = "GROUP INVITES",
                        selectedValue = settings.groupInviteState,
                        choices = if (settings.groupInviteState == 0) listOf("ALL" to 0, "FRIENDS" to 1, "OFF" to 2) else listOf("FRIENDS" to 1, "OFF" to 2),
                        onSelect = { settings = settings.copy(groupInviteState = it) },
                        enabled = !saving,
                    )
                    AccountSettingChoice(
                        title = "SHOW COMMENT HISTORY TO",
                        selectedValue = settings.commentHistoryState,
                        choices = listOf("ALL" to 0, "FRIENDS" to 1, "ME" to 2),
                        onSelect = { settings = settings.copy(commentHistoryState = it) },
                        enabled = !saving,
                    )
                    Divider(color = Divider)
                    OutlinedButton(
                        onClick = { socialLinksOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !saving,
                    ) { Text("SOCIAL LINK SETTINGS") }
                    Text(
                        tr(
                            "Изменения применятся к аккаунту Geometry Dash после нажатия UPDATE.",
                            "Changes are sent to your Geometry Dash account when you press UPDATE."
                        ),
                        color = Muted,
                        fontSize = 11.sp,
                    )
                }
                if (!saveError.isNullOrBlank()) ErrorText(saveError!!)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss, enabled = !saving) { Text("CANCEL") }
                Button(
                    onClick = {
                        if (loaded && !saving) {
                            saving = true
                            saveError = null
                            scope.launch {
                                try {
                                    api.updateAccountSettings(session, settings.copy(
                                        youtube = normaliseGdSocialInput(settings.youtube, "youtube"),
                                        twitter = normaliseGdSocialInput(settings.twitter, "twitter"),
                                        twitch = normaliseGdSocialInput(settings.twitch, "twitch"),
                                        instagram = normaliseGdSocialInput(settings.instagram, "instagram"),
                                        tiktok = normaliseGdSocialInput(settings.tiktok, "tiktok"),
                                    ))
                                    onDismiss()
                                } catch (e: Exception) {
                                    saveError = e.message ?: tr("Не удалось обновить настройки.", "Could not update settings.")
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    },
                    enabled = loaded && !loading && !saving,
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Text("UPDATE")
                }
            }
        },
    )

    if (socialLinksOpen) {
        AlertDialog(
            onDismissRequest = { socialLinksOpen = false },
            title = { Text("SOCIAL LINKS", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    AccountSocialField("YOUTUBE", "youtube.com/channel/...", settings.youtube) {
                        settings = settings.copy(youtube = it)
                    }
                    AccountSocialField("TWITTER", "twitter.com/...", settings.twitter) {
                        settings = settings.copy(twitter = it)
                    }
                    AccountSocialField("TWITCH", "twitch.tv/...", settings.twitch) {
                        settings = settings.copy(twitch = it)
                    }
                    AccountSocialField("INSTAGRAM", "instagram.com/...", settings.instagram) {
                        settings = settings.copy(instagram = it)
                    }
                    AccountSocialField("TIKTOK", "tiktok.com/@...", settings.tiktok) {
                        settings = settings.copy(tiktok = it)
                    }
                    AccountSocialField("DISCORD", "Discord username...", settings.discord) {
                        settings = settings.copy(discord = it)
                    }
                    Divider(color = Divider)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("CUSTOM", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(
                                if (settings.customToken.isBlank()) tr("Токен не задан", "No token set") else tr("Токен сохранён · скрыт", "Token saved · hidden"),
                                color = Muted,
                                fontSize = 11.sp,
                            )
                        }
                        OutlinedButton(onClick = { customTokenOpen = true }) { Text(tr("Изменить", "Edit")) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { socialLinksOpen = false }) { Text("OK") } },
        )
    }

    if (customTokenOpen) {
        var tokenDraft by remember(settings.customToken) { mutableStateOf(settings.customToken) }
        AlertDialog(
            onDismissRequest = { customTokenOpen = false },
            title = { Text("CUSTOM", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tokenDraft,
                        onValueChange = { tokenDraft = it.take(512) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("CUSTOM") },
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    Text(
                        tr(
                            "Это поле предназначено для собственного одноразового токена аутентификации, созданного сторонним сервисом (например, модом). После сохранения сервис сможет связать и подтвердить твой аккаунт. Не передавай этот токен другим пользователям.",
                            "This field can be used for a custom, one-time authentication token generated by a third-party service (such as a mod). Once saved here, the service can link and verify your account. Do not share any tokens generated for you with other users."
                        ),
                        color = Muted,
                        fontSize = 11.sp,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    settings = settings.copy(customToken = tokenDraft.trim())
                    customTokenOpen = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { customTokenOpen = false }) { Text("CANCEL") } },
        )
    }
}

@Composable
private fun AccountSettingChoice(
    title: String,
    selectedValue: Int,
    choices: List<Pair<String, Int>>,
    onSelect: (Int) -> Unit,
    enabled: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.3.sp)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            choices.forEach { (label, value) ->
                FilterChip(
                    selected = selectedValue == value,
                    onClick = { onSelect(value) },
                    enabled = enabled,
                    label = { Text(label, fontSize = 11.sp) },
                )
            }
        }
    }
}

@Composable
private fun AccountSocialField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = Muted) },
    )
}

private fun normaliseGdSocialInput(input: String, kind: String): String {
    var value = input.trim()
    // Accept either the handle or a profile URL; Geometry Dash stores the identifier, not the URL.
    if (value.startsWith("https://", true) || value.startsWith("http://", true)) {
        val withoutScheme = value.substringAfter("://")
        val pathStart = withoutScheme.indexOf('/')
        value = if (pathStart >= 0) withoutScheme.substring(pathStart + 1) else ""
    }
    val hostPrefixes = when (kind) {
        "youtube" -> listOf("www.youtube.com/", "youtube.com/")
        "twitter" -> listOf("www.twitter.com/", "twitter.com/", "www.x.com/", "x.com/")
        "twitch" -> listOf("www.twitch.tv/", "twitch.tv/")
        "instagram" -> listOf("www.instagram.com/", "instagram.com/")
        "tiktok" -> listOf("www.tiktok.com/", "tiktok.com/")
        else -> emptyList()
    }
    hostPrefixes.firstOrNull { value.startsWith(it, ignoreCase = true) }?.let { value = value.drop(it.length) }
    if (kind == "youtube" && value.startsWith("channel/", ignoreCase = true)) {
        value = value.drop("channel/".length)
    }
    if (kind in setOf("twitter", "twitch", "instagram", "tiktok") && value.startsWith('@')) value = value.drop(1)
    return value.substringBefore('?').trimEnd('/').substringBefore('/').trim()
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

@OptIn(ExperimentalFoundationApi::class)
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
    onInfo: (String?) -> Unit,
    onOpenProfile: (Long) -> Unit,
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
    Column(Modifier.fillMaxSize().background(ChatBackground).swipeActions(onSwipeRight = onBack)) {
        // Telegram-style header with shadow
        Surface(
            modifier = Modifier.fillMaxWidth().swipeActions(onSwipeDown = onRefresh),
            color = PanelBackground,
            shadowElevation = 2.dp,
        ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Кнопка назад в стиле Telegram
            IconButton(onClick = onBack) {
                Text("←", color = Accent, fontSize = 24.sp, fontWeight = FontWeight.Normal)
            }

            Box(
                modifier = Modifier
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable {
                        if (thread.isDm && thread.accountId > 0L && thread.accountId != session.accountId) onOpenProfile(thread.accountId)
                        else if (!thread.isDm) groupDialogOpen = true
                    },
            ) {
                if (thread.isDm && thread.accountId > 0L) GdLocalAvatar(thread.accountId, thread.title, 42.dp)
                else GdLocalAvatar(thread.id, thread.title, 42.dp, storageKey = "group_${thread.id}")
            }

            Column(
                modifier = Modifier.weight(1f).clickable {
                    if (thread.isDm && thread.accountId > 0L && thread.accountId != session.accountId) onOpenProfile(thread.accountId)
                    else if (!thread.isDm) groupDialogOpen = true
                },
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    localizedThreadTitle(thread.title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    if (thread.isDm) tr("был(а) недавно", "last seen recently")
                    else tr("${messages.size} сообщений", "${messages.size} messages"),
                    color = Muted,
                    fontSize = 13.sp,
                    maxLines = 1,
                )
            }

            // Дополнительные действия, включая управление группой, собраны в одном меню.
            Box {
                IconButton(onClick = { actionsMenuOpen = true }) {
                    Text("⋮", color = MaterialTheme.colorScheme.onSurface, fontSize = 24.sp)
                }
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
                        text = { Text(if (thread.isDm) tr("Удалить переписку", "Leave chat") else tr("Выйти из группы", "Leave group"), color = Color(0xFFFF6B6B)) },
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
                        // Telegram-style message bubbles
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                        ) {
                            Surface(
                                modifier = Modifier
                                    .widthIn(max = 440.dp)
                                    .animateContentSize()
                                    .combinedClickable(
                                        onClick = {},
                                        onLongClick = { messageActionTarget = message },
                                    ),
                                color = if (isMine) OutgoingBubble else IncomingBubble,
                                shape = RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomEnd = if (isMine) 4.dp else 18.dp,
                                    bottomStart = if (isMine) 18.dp else 4.dp,
                                ),
                                shadowElevation = 0.dp,
                                tonalElevation = 0.dp,
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    if (!thread.isDm && !isMine) {
                                        Text(
                                            senderLabel,
                                            color = Accent,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(2.dp))
                                    }
                                    GdMessageContent(MessageEncryption.decryptOrOriginal(message.text), giphyApiKey, klipyAppKey)

                                    // Время отправки (как в Telegram)
                                    message.timestamp?.let { ts ->
                                        Text(
                                            text = java.time.Instant.ofEpochSecond(ts)
                                                .atZone(java.time.ZoneId.systemDefault())
                                                .toLocalTime()
                                                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
                                            color = Muted.copy(alpha = 0.6f),
                                            fontSize = 11.sp,
                                            modifier = Modifier.align(Alignment.End).padding(top = 2.dp)
                                        )
                                    }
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

        // Telegram-style input panel
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            shape = RoundedCornerShape(22.dp),
            color = PanelBackground,
            shadowElevation = 2.dp,
        ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = { emotePickerOpen = true }) {
                GdEmoteIcon(GdEmotesByName.getValue("easy"), iconSize = 26.dp)
            }

            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(tr("Сообщение", "Message"), color = Muted) },
                maxLines = 5,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                shape = RoundedCornerShape(20.dp),
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                )
            )

            if (draft.isBlank()) {
                IconButton(onClick = { gifPickerOpen = true }) {
                    Text("🎬", fontSize = 24.sp)
                }
            } else {
                IconButton(
                    onClick = onSend,
                    enabled = !sending && emoteCount <= GD_MAX_MESSAGE_EMOTES &&
                        (!encryptionEnabled || MessageEncryption.estimatedEncryptedLength(draft.trim()) <= 500),
                ) {
                    Surface(
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = if (draft.isNotBlank() && !sending) Accent else Muted.copy(alpha = 0.3f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                if (sending) "⏳" else "➤",
                                color = Color.White,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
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
    // Telegram-style Bottom Sheet для действий с сообщением
    if (messageActionTarget != null) {
        val target = messageActionTarget!!
        val mine = target.senderId == session.accountId
        val canDeleteTarget = !target.deleted && (mine || (!thread.isDm && canDeleteGroupMessages))
        val senderName = senderNames[target.senderId].orEmpty()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(enabled = true) { messageActionTarget = null }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                color = PanelBackground,
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    // Сообщение превью (опционально)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (mine) OutgoingBubble.copy(alpha = 0.3f) else IncomingBubble.copy(alpha = 0.5f),
                    ) {
                        Text(
                            text = MessageEncryption.decryptOrOriginal(target.text).take(60) + if (target.text.length > 60) "..." else "",
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            maxLines = 2,
                        )
                    }

                    Divider(color = Divider, modifier = Modifier.padding(vertical = 4.dp))

                    // Действия в стиле Telegram
                    MessageActionItem(
                        icon = "📋",
                        text = tr("Копировать", "Copy"),
                        onClick = {
                            clipboard.setText(AnnotatedString(MessageEncryption.decryptOrOriginal(target.text)))
                            messageActionTarget = null
                        }
                    )

                    MessageActionItem(
                        icon = "➤",
                        text = tr("Переслать", "Forward"),
                        onClick = {
                            messageActionTarget = null
                            forwardTarget = target
                            forwardLoading = true
                            forwardError = null
                            actionScope.launch {
                                try { forwardThreads = api.getThreads(session).threads.filter { it.id != thread.id && !it.isRemoved } }
                                catch (e: Exception) { forwardError = e.message ?: tr("Не удалось загрузить чаты", "Could not load chats") }
                                finally { forwardLoading = false }
                            }
                        }
                    )

                    if (!thread.isDm && !mine && senderName.isNotBlank()) {
                        MessageActionItem(
                            icon = "💬",
                            text = tr("Написать лично", "Message privately"),
                            onClick = {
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
                            }
                        )
                    }

                    if (!mine && !target.deleted) {
                        MessageActionItem(
                            icon = "⚠️",
                            text = tr("Пожаловаться", "Report"),
                            onClick = {
                                messageActionTarget = null
                                reportTarget = target
                                reportTargetName = senderName.ifBlank { thread.title }
                            }
                        )
                    }

                    if (canDeleteTarget) {
                        MessageActionItem(
                            icon = "🗑️",
                            text = tr("Удалить", "Delete"),
                            textColor = Color(0xFFFF6B6B),
                            onClick = {
                                messageActionTarget = null
                                deleteTarget = target
                            }
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                }
            }
        }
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
                                        onInfo(tr("Сообщение переслано в ${destination.title}", "Message forwarded to ${destination.title}"))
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
                    try { api.sendFriendRequest(session, user.accountId); onInfo(tr("Запрос дружбы отправлен ${user.username}", "Friend request sent to ${user.username}")) }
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
    val groupAvatarContext = LocalContext.current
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
    var groupAvatarEmotesOpen by remember { mutableStateOf(false) }
    var groupAvatarCropOpen by remember { mutableStateOf(false) }
    var groupAvatarUri by remember(thread.id) { mutableStateOf(groupAvatarContext.getSharedPreferences("gd_social_local", android.content.Context.MODE_PRIVATE).getString("avatar_group_${thread.id}", null)) }
    var groupAvatarEmoteId by remember(thread.id) { mutableStateOf(groupAvatarContext.getSharedPreferences("gd_social_local", android.content.Context.MODE_PRIVATE).getInt("avatar_emote_group_${thread.id}", 0)) }
    var groupAvatarZoom by remember { mutableStateOf(1f) }
    var groupAvatarX by remember { mutableStateOf(0f) }
    var groupAvatarY by remember { mutableStateOf(0f) }
    val groupAvatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { groupAvatarContext.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            groupAvatarUri = uri.toString(); groupAvatarZoom = 1f; groupAvatarX = 0f; groupAvatarY = 0f; groupAvatarCropOpen = true
        }
    }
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
        onDismissRequest = { if (!busy && !iconPickerOpen && !groupAvatarCropOpen && !groupAvatarEmotesOpen) onDismiss() },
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
                        Row(Modifier.fillMaxWidth().background(Color(0xFF202C3A), RoundedCornerShape(12.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GdLocalAvatar(thread.id, thread.title, 52.dp, storageKey = "group_${thread.id}")
                            Column(Modifier.weight(1f)) {
                                Text(tr("Аватар группы", "Group avatar"), fontWeight = FontWeight.SemiBold)
                                Text(tr("Локальный значок для списка чатов и заголовка.", "Local image shown in the chat list and header."), color = Muted, fontSize = 10.sp)
                            }
                            OutlinedButton(onClick = { groupAvatarPicker.launch(arrayOf("image/*")) }, enabled = !busy, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) { Text("Фото", fontSize = 10.sp) }
                            OutlinedButton(onClick = { groupAvatarEmotesOpen = true }, enabled = !busy, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) { Text("Emoji", fontSize = 10.sp) }
                        }
                        Text(tr("Участники", "Members"), color = Accent, fontWeight = FontWeight.Bold)
                        if (activeMembers.isEmpty()) {
                            Text(tr("Список участников пуст или недоступен.", "The member list is empty or unavailable."), color = Muted, fontSize = 12.sp)
                        }
                        activeMembers.forEach { member ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Color(0xFF202C3A), RoundedCornerShape(10.dp)).padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GdLocalAvatar(member.accountId, member.username, 34.dp)
                                Spacer(Modifier.width(8.dp))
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
                                        GdLocalAvatar(friend.accountId, friend.username, 30.dp)
                                        Spacer(Modifier.width(7.dp))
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

    if (groupAvatarCropOpen) AlertDialog(
        onDismissRequest = { groupAvatarCropOpen = false },
        title = { Text(tr("Обрезка аватарки группы", "Crop group avatar")) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(Modifier.size(150.dp).clip(androidx.compose.foundation.shape.CircleShape)) {
                    coil.compose.AsyncImage(
                        model = groupAvatarUri, contentDescription = "Group avatar crop preview",
                        modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = groupAvatarZoom, scaleY = groupAvatarZoom, translationX = groupAvatarX, translationY = groupAvatarY),
                        contentScale = ContentScale.Crop,
                    )
                }
                Text(tr("Масштаб", "Zoom"), color = Muted, fontSize = 10.sp)
                androidx.compose.material3.Slider(groupAvatarZoom, { groupAvatarZoom = it }, valueRange = 1f..3f)
                Text(tr("Сдвиг по X", "Offset X"), color = Muted, fontSize = 10.sp)
                androidx.compose.material3.Slider(groupAvatarX, { groupAvatarX = it }, valueRange = -80f..80f)
                Text(tr("Сдвиг по Y", "Offset Y"), color = Muted, fontSize = 10.sp)
                androidx.compose.material3.Slider(groupAvatarY, { groupAvatarY = it }, valueRange = -80f..80f)
            }
        },
        confirmButton = { TextButton(onClick = {
            groupAvatarContext.getSharedPreferences("gd_social_local", android.content.Context.MODE_PRIVATE).edit()
                .putString("avatar_group_${thread.id}", groupAvatarUri)
                .putFloat("avatar_zoom_group_${thread.id}", groupAvatarZoom)
                .putFloat("avatar_x_group_${thread.id}", groupAvatarX)
                .putFloat("avatar_y_group_${thread.id}", groupAvatarY)
                .putInt("avatar_emote_group_${thread.id}", 0).apply()
            groupAvatarEmoteId = 0
            groupAvatarCropOpen = false
        }) { Text(tr("Сохранить", "Save")) } },
        dismissButton = { TextButton(onClick = { groupAvatarCropOpen = false }) { Text(tr("Отмена", "Cancel")) } },
    )
    if (groupAvatarEmotesOpen) GdEmotePickerDialog(
        currentCount = 0,
        title = tr("Эмодзи аватарки группы", "Group avatar emote"),
        onPick = { emote ->
            groupAvatarContext.getSharedPreferences("gd_social_local", android.content.Context.MODE_PRIVATE).edit()
                .putString("avatar_group_${thread.id}", "")
                .putInt("avatar_emote_group_${thread.id}", emote.spriteId).apply()
            groupAvatarUri = null; groupAvatarEmoteId = emote.spriteId; groupAvatarEmotesOpen = false
        },
        onDismiss = { groupAvatarEmotesOpen = false },
    )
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

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun GdBrowserHub(
    api: GdApi,
    session: AccountSession,
    onDismiss: () -> Unit,
    startPage: String = "browser",
    initialAccountId: Long = session.accountId,
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gd_social_local", android.content.Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var page by remember { mutableStateOf(startPage) }
    var levelReturnPage by remember { mutableStateOf("browser") }
    var browserReturnPage by remember { mutableStateOf<String?>(null) }
    var listMakerReturnPage by remember { mutableStateOf("browser") }
    var selectedPlayer by remember { mutableStateOf<com.gdmessenger.alpha.data.GdBrowserPlayer?>(null) }
    var searchType by remember { mutableStateOf("levels") }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(4) }
    var pageNumber by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var levels by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdBrowserLevel>>(emptyList()) }
    var players by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdBrowserPlayer>>(emptyList()) }
    var profile by remember { mutableStateOf<com.gdmessenger.alpha.data.GdBrowserPlayer?>(null) }
    var profileComments by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdAccountComment>>(emptyList()) }
    var profilePage by remember { mutableStateOf(0) }
    var profileLevelComments by remember { mutableStateOf<List<GdPlayerLevelComment>>(emptyList()) }
    var profileLevelCommentPage by remember { mutableStateOf(0) }
    var profileLevelCommentsMostLiked by remember { mutableStateOf(false) }
    var showProfileLevelComments by remember { mutableStateOf(false) }
    var profileLevelCommentsLoaded by remember { mutableStateOf(false) }
    var profileLists by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdLevelList>>(emptyList()) }
    var profileListsPage by remember { mutableStateOf(0) }
    var showProfileLists by remember { mutableStateOf(false) }
    var profileListsLoaded by remember { mutableStateOf(false) }
    var canLoadMoreProfileLists by remember { mutableStateOf(false) }
    var searchLists by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdLevelList>>(emptyList()) }
    var searchListsPage by remember { mutableStateOf(0) }
    var searchListsLoaded by remember { mutableStateOf(false) }
    var canLoadMoreSearchLists by remember { mutableStateOf(false) }
    var listSearchSort by remember { mutableStateOf(2) }
    var listReturnPage by remember { mutableStateOf("browser") }
    var selectedLevel by remember { mutableStateOf<com.gdmessenger.alpha.data.GdBrowserLevel?>(null) }
    var levelDetail by remember { mutableStateOf<com.gdmessenger.alpha.data.GdLevelDetail?>(null) }
    var levelVote by remember(selectedLevel?.id, session.accountId) {
        mutableStateOf(selectedLevel?.let { prefs.getInt("level_vote_${session.accountId}_${it.id}", 0) } ?: 0)
    }
    var displayedRatingScore by remember(selectedLevel?.id) { mutableStateOf<Int?>(null) }
    var commentVotes by remember(session.accountId) {
        val prefix = "comment_vote_${session.accountId}_"
        mutableStateOf(prefs.all.entries.mapNotNull { entry ->
            if (!entry.key.startsWith(prefix)) null
            else entry.key.removePrefix(prefix).toLongOrNull()?.let { id -> id to ((entry.value as? Int) ?: 0) }
        }.toMap())
    }
    var comments by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdLevelComment>>(emptyList()) }
    var commentPage by remember { mutableStateOf(0) }
    var commentsByLikes by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    var commentEmotePickerOpen by remember { mutableStateOf(false) }
    var postEmotePickerOpen by remember { mutableStateOf(false) }
    var postDraft by remember { mutableStateOf("") }
    var followingIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var followersLoaded by remember { mutableStateOf(false) }
    var leaderboard by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdLevelScore>>(emptyList()) }
    var showLeaderboard by remember { mutableStateOf(false) }
    var diffCode by remember { mutableStateOf<Int?>(null) }
    var demonTier by remember { mutableStateOf<Int?>(null) }
    var lengthCode by remember { mutableStateOf<Int?>(null) }
    var draftName by remember { mutableStateOf("") }
    var draftDescription by remember { mutableStateOf("") }
    var draftIds by remember { mutableStateOf<List<Long>>(emptyList()) }
    var ownedLists by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdLevelList>>(emptyList()) }
    var ownedListsPage by remember { mutableStateOf(0) }
    var canLoadMoreLists by remember { mutableStateOf(false) }
    var selectedList by remember { mutableStateOf<com.gdmessenger.alpha.data.GdLevelList?>(null) }
    var listLevels by remember { mutableStateOf<List<com.gdmessenger.alpha.data.GdBrowserLevel>>(emptyList()) }
    var listVote by remember(selectedList?.id, session.accountId) {
        mutableStateOf(selectedList?.let { prefs.getInt("list_vote_${session.accountId}_${it.id}", 0) } ?: 0)
    }
    var displayedListScore by remember(selectedList?.id, session.accountId) {
        val listId = selectedList?.id
        val vote = listId?.let { prefs.getInt("list_vote_${session.accountId}_$it", 0) } ?: 0
        val saved = listId?.let { prefs.getInt("list_rating_score_${session.accountId}_$it", Int.MIN_VALUE) } ?: Int.MIN_VALUE
        mutableStateOf(if (vote != 0 && saved != Int.MIN_VALUE) saved else selectedList?.likes ?: 0)
    }
    var listComments by remember(selectedList?.id) { mutableStateOf<List<com.gdmessenger.alpha.data.GdLevelComment>>(emptyList()) }
    var listCommentPage by remember(selectedList?.id) { mutableStateOf(0) }
    var listCommentsByLikes by remember(selectedList?.id) { mutableStateOf(false) }
    var listCommentDraft by remember(selectedList?.id) { mutableStateOf("") }
    var listCommentEmotePickerOpen by remember { mutableStateOf(false) }
    var avatarUri by remember { mutableStateOf<String?>(null) }
    var avatarTargetId by remember { mutableStateOf(session.accountId) }
    var avatarCropOpen by remember { mutableStateOf(false) }
    var avatarEmotesOpen by remember { mutableStateOf(false) }
    var cropZoom by remember { mutableStateOf(1f) }
    var cropX by remember { mutableStateOf(0f) }
    var cropY by remember { mutableStateOf(0f) }
    var selectedAvatarEmote by remember { mutableStateOf(0) }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            avatarUri = uri.toString()
            cropZoom = 1f; cropX = 0f; cropY = 0f
            avatarCropOpen = true
        }
    }
    val gdlvlExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val detail = levelDetail
        if (uri != null && detail != null) {
            runCatching {
                val xml = buildString {
                    append("<d>")
                    fun str(key: String, value: String) { append("<k>").append(key).append("</k><s>").append(value.xmlEscaped()).append("</s>") }
                    fun int(key: String, value: Int) { append("<k>").append(key).append("</k><i>").append(value).append("</i>") }
                    int("k1", detail.level.id.toInt()); str("k2", detail.level.name)
                    str("k3", android.util.Base64.encodeToString(detail.level.description.toByteArray(), android.util.Base64.NO_WRAP))
                    str("k4", detail.levelString); str("k5", detail.level.creator); int("k6", detail.level.creatorId.toInt())
                    int("k7", detail.level.difficultyCode); int("k11", detail.level.downloads.toInt())
                    int("k22", detail.level.likes.toInt()); int("k23", detail.level.length)
                    int("k25", if (detail.level.difficulty.contains("Demon")) 1 else 0); int("k26", detail.level.stars)
                    int("k27", if (detail.level.featured) 1 else 0); int("k41", detail.copyPasswordValue ?: 0)
                    int("k48", detail.objects); int("k60", detail.level.creatorAccountId.toInt())
                    int("k69", if (detail.level.highDetail) 1 else 0); int("k72", if (detail.level.hasLowDetailMode) 1 else 0)
                    int("k73", if (detail.level.lowDetailModeEnabled) 1 else 0); int("k75", detail.level.epic)
                    int("k76", detail.level.demonType)
                    append("</d>")
                }
                val zipped = java.io.ByteArrayOutputStream().use { output ->
                    java.util.zip.GZIPOutputStream(output).use { it.write(xml.toByteArray(Charsets.UTF_8)) }
                    output.toByteArray()
                }
                val encoded = android.util.Base64.encodeToString(zipped, android.util.Base64.NO_WRAP)
                context.contentResolver.openOutputStream(uri)?.use { it.write(encoded.toByteArray(Charsets.US_ASCII)) }
                notice = "Файл .gdlvl сохранён."
            }.onFailure { error = "Не удалось сохранить .gdlvl: ${it.message}" }
        }
    }

    fun loadLevels(nextPage: Int = 0, sortOverride: Int = sort) {
        scope.launch {
            loading = true; error = null
            try {
                val liveFollowedIds = if (sortOverride == 12) {
                    api.getFollowingIds(session).also { followingIds = it.toSet(); followersLoaded = true }
                } else followingIds.toList()
                val got = api.browseLevels(
                    session = session, query = query, sort = sortOverride, page = nextPage,
                    difficulty = diffCode, length = lengthCode, demonFilter = demonTier,
                    followedIds = liveFollowedIds,
                )
                levels = if (nextPage == 0) got else (levels + got).distinctBy { it.id }
                pageNumber = nextPage
            } catch (e: Exception) { error = e.message ?: "Не удалось загрузить уровни." }
            finally { loading = false }
        }
    }
    fun loadListSearch(nextPage: Int = 0, sortOverride: Int = listSearchSort) {
        scope.launch {
            loading = true; error = null
            if (nextPage == 0) {
                searchLists = emptyList()
                searchListsLoaded = false
                canLoadMoreSearchLists = false
            }
            try {
                val received = api.searchLevelLists(session, query, sortOverride, nextPage)
                searchLists = if (nextPage == 0) received else (searchLists + received).distinctBy { it.id }
                searchListsPage = nextPage
                searchListsLoaded = true
                canLoadMoreSearchLists = received.size >= 10
            } catch (e: Exception) { error = e.message ?: "Не удалось найти списки Geometry Dash." }
            finally { loading = false }
        }
    }
    fun loadLists(nextPage: Int = 0) {
        scope.launch {
            loading = true; error = null
            try {
                val received = api.getUserLevelLists(session, session.accountId, nextPage)
                ownedLists = if (nextPage == 0) received else (ownedLists + received).distinctBy { it.id }
                ownedListsPage = nextPage
                // GD list search uses pages of ten items. An incomplete page means there is no next page.
                canLoadMoreLists = received.size >= 10
            } catch (e: Exception) { error = e.message ?: "Не удалось загрузить списки Geometry Dash." }
            finally { loading = false }
        }
    }
    fun openList(list: com.gdmessenger.alpha.data.GdLevelList) {
        listReturnPage = page
        scope.launch {
            selectedList = list; page = "listDetail"; loading = true; error = null
            try {
                listLevels = if (list.levelIds.isEmpty()) emptyList()
                else api.browseLevels(session, query = list.levelIds.joinToString(","), sort = 10)
                listComments = api.getListComments(session, list.id, 0, listCommentsByLikes)
                listCommentPage = 0
            } catch (e: Exception) { error = e.message ?: "Не удалось загрузить список Geometry Dash." }
            finally { loading = false }
        }
    }
    fun loadFollowing() {
        scope.launch {
            runCatching { api.getFollowingIds(session) }
                .onSuccess { followingIds = it.toSet(); followersLoaded = true }
                .onFailure { error = it.message ?: "Не удалось получить подписки." }
        }
    }
    fun openProfile(accountId: Long) {
        scope.launch {
            loading = true; error = null; notice = null; page = "profile"
            profile = null
            profileComments = emptyList()
            profileLevelComments = emptyList()
            profileLists = emptyList()
            profilePage = 0
            profileLevelCommentPage = 0
            profileListsPage = 0
            showProfileLevelComments = false
            showProfileLists = false
            profileLevelCommentsLoaded = false
            profileListsLoaded = false
            canLoadMoreProfileLists = false
            try {
                val loadedProfile = api.getBrowserProfile(session, accountId)
                profile = loadedProfile
                profileComments = runCatching { api.getAccountComments(session, accountId, 0) }
                    .getOrElse { notice = "Посты профиля недоступны: ${it.message ?: "ошибка сервера"}"; emptyList() }
                profilePage = 0
                profileLevelCommentsMostLiked = false
                profileLevelComments = emptyList()
                profileLevelCommentPage = 0
                profileLists = emptyList()
                profileListsPage = 0
                showProfileLevelComments = false
                showProfileLists = false
                profileLevelCommentsLoaded = false
                profileListsLoaded = false
                canLoadMoreProfileLists = false
                avatarTargetId = accountId
                avatarUri = prefs.getString("avatar_$accountId", null)
                selectedAvatarEmote = prefs.getInt("avatar_emote_$accountId", 0)
                if (!followersLoaded) loadFollowing()
            } catch (e: Exception) { error = e.message ?: "Не удалось загрузить профиль." }
            finally { loading = false }
        }
    }
    fun loadMoreProfileLists(nextPage: Int = profileListsPage + 1) {
        val accountId = profile?.accountId ?: return
        scope.launch {
            loading = true; error = null
            try {
                val more = api.getUserLevelLists(session, accountId, nextPage)
                profileLists = if (nextPage == 0) more else (profileLists + more).distinctBy { it.id }
                profileListsPage = nextPage
                profileListsLoaded = true
                canLoadMoreProfileLists = more.size >= 10
            } catch (e: Exception) { error = e.message ?: "Не удалось загрузить списки игрока." }
            finally { loading = false }
        }
    }

    fun loadMoreProfileLevelComments(nextPage: Int = profileLevelCommentPage + 1) {
        val userId = profile?.userId ?: return
        scope.launch {
            loading = true
            try {
                val more = api.getPlayerLevelComments(session, userId, nextPage, profileLevelCommentsMostLiked)
                profileLevelComments = if (nextPage == 0) more else (profileLevelComments + more).distinctBy { it.id }
                profileLevelCommentPage = nextPage
                profileLevelCommentsLoaded = true
            } catch (e: Exception) { error = e.message ?: "Не удалось загрузить историю комментариев." }
            finally { loading = false }
        }
    }

    suspend fun displayLevel(level: com.gdmessenger.alpha.data.GdBrowserLevel) {
        levelReturnPage = page
        selectedLevel = level; levelDetail = null; comments = emptyList(); commentPage = 0
        showLeaderboard = false; page = "level"
        val loadedDetail = api.getLevelDetail(session, level)
        levelDetail = loadedDetail
        levelVote = prefs.getInt("level_vote_${session.accountId}_${level.id}", 0)
        val serverScore = (loadedDetail.level.likes - loadedDetail.level.dislikes).toInt()
        val savedBase = prefs.getInt("level_rating_base_${session.accountId}_${level.id}", Int.MIN_VALUE)
        val savedScore = prefs.getInt("level_rating_score_${session.accountId}_${level.id}", Int.MIN_VALUE)
        displayedRatingScore = if (levelVote != 0 && savedBase == serverScore && savedScore != Int.MIN_VALUE) savedScore else serverScore
        comments = api.getLevelComments(session, level.id, 0, commentsByLikes)
    }

    fun openLevel(level: com.gdmessenger.alpha.data.GdBrowserLevel) {
        scope.launch {
            loading = true; error = null
            try { displayLevel(level) }
            catch (e: Exception) { error = e.message ?: "Не удалось загрузить уровень." }
            finally { loading = false }
        }
    }

    fun openCommentedLevel(levelId: Long) {
        scope.launch {
            loading = true; error = null
            try {
                val level = api.browseLevels(session, query = levelId.toString(), sort = 4).firstOrNull()
                if (level != null) displayLevel(level) else error = "Уровень $levelId не найден или недоступен."
            } catch (e: Exception) { error = e.message ?: "Не удалось открыть уровень." }
            finally { loading = false }
        }
    }
    fun loadPlayerLevels(player: com.gdmessenger.alpha.data.GdBrowserPlayer, nextPage: Int = 0) {
        scope.launch {
            selectedPlayer = player
            loading = true; error = null; page = "playerLevels"
            try {
                val got = api.browseLevels(session, sort = 5, page = nextPage, userId = player.userId)
                levels = if (nextPage == 0) got else (levels + got).distinctBy { it.id }
                pageNumber = nextPage
            } catch (e: Exception) { error = e.message ?: "Не удалось получить уровни игрока." }
            finally { loading = false }
        }
    }

    fun navigateBack() {
        when (page) {
            "level" -> page = levelReturnPage
            "filters" -> page = "browser"
            "listMaker" -> page = listMakerReturnPage
            "lists" -> page = "browser"
            "listDetail" -> page = listReturnPage
            "playerLevels" -> page = "profile"
            "profile" -> {
                page = if (startPage == "profile") "browser" else "browser"
                profile = null
                if (startPage == "profile") onDismiss()
            }
            "postEditor" -> page = "profile"
            "browser" -> {
                val returnPage = browserReturnPage
                if (returnPage != null) {
                    page = returnPage
                    browserReturnPage = null
                } else onDismiss()
            }
            else -> onDismiss()
        }
    }

    // This nested handler takes priority over the inbox handler while the browser dialog is open.
    BackHandler(enabled = !(commentEmotePickerOpen || postEmotePickerOpen || listCommentEmotePickerOpen || avatarCropOpen || avatarEmotesOpen || showLeaderboard)) { navigateBack() }

    LaunchedEffect(startPage, initialAccountId) {
        when (startPage) {
            "profile" -> openProfile(initialAccountId)
            "listMaker" -> { page = "listMaker"; loadFollowing() }
            "lists" -> { page = "lists"; loadLists() }
            else -> { page = "browser"; loadFollowing(); loadLevels(0) }
        }
    }

    Dialog(onDismissRequest = { navigateBack() }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { navigateBack() }) { Text("‹", fontSize = 25.sp) }
                    Text(
                        when (page) {
                            "profile" -> profile?.username ?: "Профиль"
                            "level" -> levelDetail?.level?.name ?: selectedLevel?.name ?: "Уровень"
                            "filters" -> "Фильтры уровней"
                            "playerLevels" -> "Уровни игрока"
                            "listMaker" -> "Level List Maker"
                            "lists" -> "Списки уровней"
                            "listDetail" -> selectedList?.name ?: "Список"
                            else -> "GD Browser"
                        }, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = { openProfile(session.accountId) }) { Text("Профиль", color = Accent) }
                }

                when (page) {
                    "browser" -> {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            FilterChip(searchType == "levels", { searchType = "levels" }, label = { Text("Уровни") })
                            FilterChip(searchType == "players", { searchType = "players" }, label = { Text("Игроки") })
                            FilterChip(searchType == "lists", { searchType = "lists" }, label = { Text("Списки") })
                        }
                        OutlinedTextField(
                            value = query, onValueChange = {
                                query = it
                                if (searchType == "lists") { searchLists = emptyList(); searchListsLoaded = false; canLoadMoreSearchLists = false }
                            }, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                            singleLine = true, label = { Text(when (searchType) { "levels" -> "Название или ID уровня"; "players" -> "Имя или Player ID"; else -> "Название списка" }) },
                        )
                        if (searchType == "levels") {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(31 to "Hyped", 2 to "Like", 1 to "Download", 4 to "Recent", 3 to "Trending", 7 to "Magic", 11 to "Awarded", 12 to "Followed", 13 to "Friends").forEach { (value, label) ->
                                    FilterChip(sort == value, { sort = value; loadLevels(0, value) }, label = { Text(label) })
                                }
                            }
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { page = "filters" }, modifier = Modifier.weight(1f)) { Text("⚙ Фильтры${if (diffCode != null || demonTier != null || lengthCode != null) " •" else ""}") }
                                Button(onClick = { loadLevels(0) }, enabled = !loading, modifier = Modifier.weight(1f)) { Text("Искать") }
                            }
                        } else if (searchType == "lists") {
                            if (query.isBlank()) {
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(2 to "Most liked", 1 to "Most downloaded", 3 to "Trending", 4 to "Recent").forEach { (value, label) ->
                                        FilterChip(listSearchSort == value, { listSearchSort = value; loadListSearch(0, value) }, label = { Text(label) })
                                    }
                                }
                            } else {
                                Text("Поиск списков по названию", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
                            }
                            Button(onClick = { loadListSearch(0) }, Modifier.fillMaxWidth().padding(horizontal = 12.dp), enabled = !loading) { Text(if (query.isBlank()) "Показать списки" else "Найти список") }
                        } else {
                            Button(onClick = {
                                scope.launch {
                                    loading = true; error = null
                                    try { players = api.browsePlayers(session, query) }
                                    catch (e: Exception) { error = e.message ?: "Поиск игроков не удался." }
                                    finally { loading = false }
                                }
                            }, Modifier.fillMaxWidth().padding(horizontal = 12.dp), enabled = !loading && query.isNotBlank()) { Text("Найти игрока") }
                        }
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp))
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), fontSize = 12.sp) }
                        notice?.let { Text(it, color = Accent, modifier = Modifier.padding(horizontal = 12.dp), fontSize = 12.sp) }
                        LazyColumn(
                            Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            if (searchType == "players") {
                                items(players, key = { it.accountId }) { player ->
                                    Card(Modifier.fillMaxWidth().clickable { openProfile(player.accountId) }) {
                                        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                            GdLocalAvatar(player.accountId, player.username, 46.dp)
                                            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                                                Text(player.username, fontWeight = FontWeight.Bold)
                                                Text("Account ID ${player.accountId} · Player ID ${player.userId}", color = Muted, fontSize = 11.sp)
                                            }
                                            Text("›", color = Accent, fontSize = 24.sp)
                                        }
                                    }
                                }
                            } else if (searchType == "lists") {
                                items(searchLists, key = { "search_list_${it.id}" }) { list ->
                                    Card(Modifier.fillMaxWidth().clickable { openList(list) }) {
                                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(list.name, fontWeight = FontWeight.Bold)
                                            Text("${list.creator} · ${list.levelIds.size} уровней", color = Muted, fontSize = 11.sp)
                                            Text("↓ ${list.downloads} · ${list.likes} ♥", color = Muted, fontSize = 11.sp)
                                            if (list.description.isNotBlank()) Text(list.description, color = Muted, fontSize = 12.sp, maxLines = 2)
                                            Text("Открыть список →", color = Accent, fontSize = 12.sp)
                                        }
                                    }
                                }
                                if (searchLists.isEmpty() && searchListsLoaded && !loading && error == null) item {
                                    Text("Списки не найдены. Введи другое название или выбери другую сортировку.", color = Muted, modifier = Modifier.padding(12.dp))
                                }
                                if (canLoadMoreSearchLists) item {
                                    OutlinedButton(onClick = { loadListSearch(searchListsPage + 1) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Загрузка…" else "Следующая страница списков") }
                                }
                            } else {
                                items(levels, key = { it.id }) { level ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(11.dp)) {
                                            Row(Modifier.fillMaxWidth().clickable { openLevel(level) }, verticalAlignment = Alignment.CenterVertically) {
                                                coil.compose.AsyncImage(
                                                    model = "https://levelthumbs.prevter.me/thumbnail/${level.id}/small",
                                                    contentDescription = "Level thumbnail",
                                                    modifier = Modifier.size(width = 104.dp, height = 60.dp).clip(RoundedCornerShape(8.dp)),
                                                    contentScale = ContentScale.Crop,
                                                )
                                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                                    Text(level.name, fontWeight = FontWeight.Bold, maxLines = 2)
                                                    Text("${level.creator} · Player ID ${level.creatorId}", color = Muted, fontSize = 10.sp, maxLines = 1)
                                                    Text("${level.difficulty}${if (level.stars > 0) " · ★ ${level.stars}" else ""}", color = Accent, fontSize = 11.sp)
                                                }
                                            }
                                            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text("↓ ${level.downloads}   Rating score ${level.likes - level.dislikes}", color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                                TextButton(onClick = {
                                                    val wasAdded = level.id in draftIds
                                                    draftIds = if (wasAdded) draftIds - level.id else draftIds + level.id
                                                    notice = if (wasAdded) "Уровень убран из списка" else "Уровень добавлен в список"
                                                }) { Text(if (level.id in draftIds) "✓ В списке" else "+ В список") }
                                            }
                                            TextButton(onClick = { openLevel(level) }) { Text("Открыть уровень →", color = Accent) }
                                        }
                                    }
                                }
                                if (levels.isNotEmpty()) item {
                                    OutlinedButton(onClick = { loadLevels(pageNumber + 1) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Загрузка…" else "Следующая страница") }
                                }
                            }
                        }
                    }
                    "filters" -> {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Сложность", fontWeight = FontWeight.Bold)
                            val difficultyOptions = listOf(null to "Any", -3 to "Auto", 1 to "Easy", 2 to "Normal", 3 to "Hard", 4 to "Harder", 5 to "Insane", -2 to "Demon")
                            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                difficultyOptions.forEach { (value, label) -> FilterChip(diffCode == value && (value != -2 || demonTier == null), { diffCode = value; if (value != -2) demonTier = null }, label = { Text(label) }) }
                            }
                            Text("Demon difficulty", fontWeight = FontWeight.Bold)
                            val demonOptions = listOf(1 to "Easy Demon", 2 to "Medium Demon", 3 to "Hard Demon", 4 to "Insane Demon", 5 to "Extreme Demon")
                            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                demonOptions.forEach { (value, label) -> FilterChip(demonTier == value, { demonTier = value; diffCode = -2 }, label = { Text(label) }) }
                            }
                            Text("Length", fontWeight = FontWeight.Bold)
                            val lengthOptions = listOf(null to "Any", 0 to "Tiny", 1 to "Short", 2 to "Medium", 3 to "Long", 4 to "XL", 5 to "Plat")
                            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                lengthOptions.forEach { (value, label) -> FilterChip(lengthCode == value, { lengthCode = value }, label = { Text(label) }) }
                            }
                            OutlinedButton(onClick = { diffCode = null; demonTier = null; lengthCode = null }, modifier = Modifier.fillMaxWidth()) { Text("Сбросить фильтры") }
                            Button(onClick = { page = "browser"; loadLevels(0) }, modifier = Modifier.fillMaxWidth()) { Text("Применить фильтры") }
                            Text("Magic / Trending / Awarded / Followed / Friends находятся во вкладках браузера.", color = Muted, fontSize = 12.sp)
                        }
                    }
                    "profile" -> {
                        val p = profile
                        if (loading && p == null) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        if (p != null) LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            item {
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        GdLocalAvatar(p.accountId, p.username, 96.dp)
                                        Text(p.username, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
                                        Text("Account ID ${p.accountId} · Player ID ${p.userId}", color = Muted, fontSize = 11.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.padding(top = 6.dp)) {
                                            OutlinedButton(onClick = { avatarTargetId = p.accountId; avatarPicker.launch(arrayOf("image/*")) }) { Text("Фото / crop") }
                                            OutlinedButton(onClick = { avatarTargetId = p.accountId; avatarEmotesOpen = true }) { Text("GD emoji") }
                                        }
                                        if (p.accountId != session.accountId) {
                                            Button(onClick = {
                                                scope.launch {
                                                    loading = true
                                                    try {
                                                        val follow = p.accountId !in followingIds && !p.isFollowing
                                                        api.setFollowing(session, p.accountId, follow)
                                                        followingIds = if (follow) followingIds + p.accountId else followingIds - p.accountId
                                                        profile = api.getBrowserProfile(session, p.accountId)
                                                        notice = if (follow) "Подписка оформлена через Geometry Dash" else "Вы отписались через Geometry Dash"
                                                    } catch (e: Exception) { error = e.message }
                                                    finally { loading = false }
                                                }
                                            }, modifier = Modifier.fillMaxWidth()) { Text(if (p.accountId in followingIds || p.isFollowing) "Отписаться" else "Подписаться") }
                                        } else Text("Ваш профиль Geometry Dash", color = Muted, fontSize = 12.sp)
                                    }
                                }
                            }
                            item {
                                Text("Статистика Geometry Dash", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                val stats = listOf(
                                    "Stars" to p.stars.toString(), "Demons" to p.demons.toString(), "Diamonds" to p.diamonds.toString(),
                                    "Creator points" to p.creatorPoints.toString(), "Moons" to p.moons.toString(), "Global rank" to p.rank.takeIf { it > 0 }?.toString().orEmpty().ifBlank { "—" },
                                    "Followers" to p.followers.takeIf { it >= 0 }?.toString().orEmpty().ifBlank { "—" },
                                    "Following" to p.following.takeIf { it >= 0 }?.toString().orEmpty().ifBlank { "—" },
                                )
                                stats.chunked(2).forEach { pair -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { (label, value) -> Card(Modifier.weight(1f)) { Column(Modifier.padding(11.dp)) { Text(label, color = Muted, fontSize = 10.sp); Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold) } } }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                } }
                            }
                            item {
                                OutlinedButton(
                                    onClick = {
                                        val expanding = !showProfileLists
                                        showProfileLists = expanding
                                        if (expanding && !profileListsLoaded && !loading) {
                                            profileLists = emptyList()
                                            profileListsPage = 0
                                            loadMoreProfileLists(0)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(if (showProfileLists) "Скрыть списки игрока  ⌃" else "Списки игрока  ⌄")
                                }
                            }
                            if (showProfileLists) {
                                item { Text("Опубликованные списки этого аккаунта в Geometry Dash", color = Muted, fontSize = 12.sp) }
                                if (profileLists.isEmpty() && loading) item {
                                    Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) }
                                }
                                if (profileLists.isEmpty() && profileListsLoaded && !loading) item {
                                    Text("У этого игрока пока нет публичных списков.", color = Muted, fontSize = 12.sp)
                                }
                                items(profileLists, key = { "profile_list_${it.id}" }) { list ->
                                    Card(Modifier.fillMaxWidth().clickable { openList(list) }) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(list.name, fontWeight = FontWeight.Bold)
                                            Text("${list.levelIds.size} уровней · ↓ ${list.downloads} · ${list.likes} ♥", color = Muted, fontSize = 11.sp)
                                            if (list.description.isNotBlank()) Text(list.description, color = Muted, fontSize = 12.sp, maxLines = 2)
                                            Text("Открыть список →", color = Accent, fontSize = 12.sp)
                                        }
                                    }
                                }
                                if (canLoadMoreProfileLists) item {
                                    OutlinedButton(
                                        onClick = { loadMoreProfileLists(profileListsPage + 1) },
                                        enabled = !loading,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) { Text(if (loading) "Загрузка…" else "Ещё списки игрока") }
                                }
                            }
                            item {
                                OutlinedButton(
                                    onClick = {
                                        val expanding = !showProfileLevelComments
                                        showProfileLevelComments = expanding
                                        if (expanding && !profileLevelCommentsLoaded && !loading) {
                                            profileLevelComments = emptyList()
                                            profileLevelCommentPage = 0
                                            loadMoreProfileLevelComments(0)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(if (showProfileLevelComments) "Скрыть комментарии к уровням  ⌃" else "Комментарии к уровням  ⌄")
                                }
                            }
                            if (showProfileLevelComments) {
                                item {
                                    Text("Публичные комментарии игрока под уровнями Geometry Dash", color = Muted, fontSize = 12.sp)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                                        FilterChip(
                                            selected = !profileLevelCommentsMostLiked,
                                            onClick = {
                                                if (profileLevelCommentsMostLiked) {
                                                    profileLevelCommentsMostLiked = false
                                                    profileLevelComments = emptyList()
                                                    profileLevelCommentPage = 0
                                                    profileLevelCommentsLoaded = false
                                                    loadMoreProfileLevelComments(0)
                                                }
                                            },
                                            label = { Text("Новые") },
                                        )
                                        FilterChip(
                                            selected = profileLevelCommentsMostLiked,
                                            onClick = {
                                                if (!profileLevelCommentsMostLiked) {
                                                    profileLevelCommentsMostLiked = true
                                                    profileLevelComments = emptyList()
                                                    profileLevelCommentPage = 0
                                                    profileLevelCommentsLoaded = false
                                                    loadMoreProfileLevelComments(0)
                                                }
                                            },
                                            label = { Text("Популярные") },
                                        )
                                        Spacer(Modifier.weight(1f))
                                        if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                    }
                                }
                                if (profileLevelComments.isEmpty() && profileLevelCommentsLoaded && !loading) item {
                                    Text("Публичных комментариев к уровням не найдено.", color = Muted, fontSize = 12.sp)
                                }
                                items(profileLevelComments, key = { "profile_level_comment_${it.id}" }) { levelComment ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                Text("${levelComment.age} · ${levelComment.likes} ♥ · ${levelComment.percent}%", color = Muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                                Text("Level ID ${levelComment.levelId}", color = Accent, fontSize = 10.sp)
                                            }
                                            GdMessageText(levelComment.text)
                                            TextButton(onClick = { openCommentedLevel(levelComment.levelId) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                                                Text("Открыть уровень →", color = Accent)
                                            }
                                        }
                                    }
                                }
                                if (profileLevelComments.isNotEmpty()) item {
                                    OutlinedButton(
                                        onClick = { loadMoreProfileLevelComments() },
                                        enabled = !loading && profileLevelComments.size >= 20,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) { Text(if (loading) "Загрузка…" else "Ещё комментарии") }
                                }
                            }
                            item {
                                Text("Иконки игрока", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Cube ${p.cube} · Ship ${p.ship} · Ball ${p.ball} · UFO ${p.ufo} · Wave ${p.wave} · Robot ${p.robot} · Spider ${p.spider} · Swing ${p.swing} · Jetpack ${p.jetpack}", color = Muted, fontSize = 12.sp)
                                Text("Цвета: ${p.color1} / ${p.color2}", color = Muted, fontSize = 12.sp)
                                OutlinedButton(onClick = { loadPlayerLevels(p) }, modifier = Modifier.fillMaxWidth()) { Text("Уровни игрока ${p.username}") }
                            }
                            item {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Посты профиля Geometry Dash", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (p.accountId == session.accountId) TextButton(onClick = { postDraft = ""; page = "postEditor" }) { Text("＋ Пост") }
                                }
                            }
                            items(profileComments, key = { it.id }) { post ->
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("${post.age} · ${post.likes} ♥", color = Muted, fontSize = 10.sp)
                                        // These are server-side Geometry Dash account comments (profile posts).
                                        GdMessageText(post.text)
                                    }
                                }
                            }
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        scope.launch { loading = true; try { profileComments = profileComments + api.getAccountComments(session, p.accountId, ++profilePage) } catch (e: Exception) { error = e.message }; loading = false }
                                    }, modifier = Modifier.weight(1f)) { Text("Ещё посты") }
                                    OutlinedButton(onClick = { loadFollowing() }, modifier = Modifier.weight(1f)) { Text("Обновить подписки") }
                                }
                            }
                            notice?.let { item { Text(it, color = Accent, fontSize = 12.sp) } }
                            error?.let { item { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) } }
                        }
                    }
                    "postEditor" -> {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Новый пост на твоём профиле Geometry Dash", fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = postDraft,
                                onValueChange = { postDraft = it.take(140) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                label = { Text("До 140 символов") },
                            )
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { postEmotePickerOpen = true },
                                    enabled = countGdEmoteTokens(postDraft) < 10,
                                ) { Text("😀 GD emoji") }
                                Spacer(Modifier.weight(1f))
                                Text("${postDraft.length}/140 · ${countGdEmoteTokens(postDraft)}/10", color = Muted, fontSize = 11.sp)
                            }
                            if (postDraft.isNotBlank()) {
                                Text("Предпросмотр", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Card(Modifier.fillMaxWidth()) { Box(Modifier.padding(12.dp)) { GdMessageText(postDraft) } }
                            }
                            Text("GD emotes отправляются как игровые токены вида :example: и отображаются спрайтами.", color = Muted, fontSize = 11.sp)
                            Button(onClick = {
                                scope.launch {
                                    loading = true; error = null
                                    try {
                                        api.postAccountComment(session, postDraft)
                                        profileComments = api.getAccountComments(session, session.accountId, 0)
                                        profilePage = 0
                                        postDraft = ""
                                        page = "profile"
                                        notice = "Пост опубликован в Geometry Dash"
                                    } catch (e: Exception) { error = e.message }
                                    finally { loading = false }
                                }
                            }, enabled = !loading && postDraft.isNotBlank() && countGdEmoteTokens(postDraft) <= 10 && profile?.accountId == session.accountId, modifier = Modifier.fillMaxWidth()) { Text("Опубликовать на GD") }
                            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        }
                    }
                    "playerLevels" -> {
                        Column(Modifier.weight(1f)) {
                            Text("Уровни автора ${selectedPlayer?.username ?: profile?.username.orEmpty()}", modifier = Modifier.padding(12.dp), color = Muted)
                            LazyColumn(Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(levels, key = { it.id }) { level ->
                                    Card(Modifier.fillMaxWidth().clickable { openLevel(level) }) {
                                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            coil.compose.AsyncImage("https://levelthumbs.prevter.me/thumbnail/${level.id}/small", null, Modifier.size(100.dp, 58.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                                            Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(level.name, fontWeight = FontWeight.Bold); Text("ID ${level.id} · ${level.difficulty}", color = Muted, fontSize = 11.sp); Text("↓ ${level.downloads} · Rating score ${level.likes - level.dislikes}", color = Muted, fontSize = 11.sp) }
                                        }
                                    }
                                }
                            }
                            if (levels.isNotEmpty()) TextButton(onClick = { selectedPlayer?.let { loadPlayerLevels(it, pageNumber + 1) } }, enabled = !loading) { Text("Ещё уровни") }
                        }
                    }
                    "level" -> {
                        val detail = levelDetail
                        if (loading && detail == null) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        if (detail != null) LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp)) {
                                        coil.compose.AsyncImage(
                                            model = "https://levelthumbs.prevter.me/thumbnail/${detail.level.id}/medium",
                                            contentDescription = "Level thumbnail",
                                            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(10.dp)),
                                            contentScale = ContentScale.Crop,
                                        )
                                        Text(detail.level.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                                        Text("by ${detail.level.creator} · Creator Player ID ${detail.level.creatorId}", color = Muted, fontSize = 12.sp)
                                        if (detail.level.creatorAccountId > 0L) TextButton(onClick = { openProfile(detail.level.creatorAccountId) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("Открыть профиль автора", color = Accent) }
                                        Text("ID ${detail.level.id} · ${detail.level.difficulty} · ${detail.level.length.levelLabel()} · ${detail.level.stars} stars", color = Accent, fontSize = 12.sp)
                                        Text("Downloads ${detail.level.downloads} · Rating score ${displayedRatingScore ?: (detail.level.likes - detail.level.dislikes)}", fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (detail.level.highDetail) FilterChip(selected = true, onClick = {}, label = { Text("High Object Count") })
                                            if (detail.level.hasLowDetailMode) FilterChip(selected = detail.level.lowDetailModeEnabled, onClick = {}, label = { Text(if (detail.level.lowDetailModeEnabled) "LDM enabled" else "LDM available") })
                                            Text("${detail.objects} objects · Epic ${detail.level.epic}/3", color = Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterVertically))
                                        }
                                        Text("Description", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                                        Text(detail.level.description.ifBlank { "Без описания" }, fontSize = 13.sp)
                                        Text("Copy: ${when (detail.copyable) { true -> "Allowed"; false -> "Disabled"; null -> "Unknown" }}", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp))
                                        Text("Password: ${detail.password ?: if (detail.copyable == true) "Not required" else "—"}", color = Muted, fontSize = 11.sp)
                                        if (!detail.password.isNullOrBlank()) TextButton(onClick = { clipboard.setText(AnnotatedString(detail.password)); notice = "Пароль скопирован" }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("Copy password", color = Accent) }
                                        if (detail.uploaded.isNotBlank() || detail.updated.isNotBlank()) Text("Uploaded ${detail.uploaded} · Updated ${detail.updated}", color = Muted, fontSize = 10.sp)
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(detail.level.id.toString())); notice = "Level ID скопирован" }, modifier = Modifier.weight(1f)) { Text("Copy ID") }
                                            OutlinedButton(onClick = { gdlvlExporter.launch("${detail.level.id}_${detail.level.name.replace(Regex("[^A-Za-z0-9_-]"), "_")}.gdlvl") }, modifier = Modifier.weight(1f), enabled = detail.levelString.isNotBlank()) { Text("Download .gdlvl") }
                                        }
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = {
                                                scope.launch {
                                                    val voteKey = "level_vote_${session.accountId}_${detail.level.id}"
                                                    if (prefs.getInt(voteKey, 0) != 0 || levelVote != 0) {
                                                        notice = "Ты уже оценил этот уровень с этого аккаунта."
                                                        return@launch
                                                    }
                                                    loading = true
                                                    try {
                                                        val baseScore = (detail.level.likes - detail.level.dislikes).toInt()
                                                        api.setLevelLike(session, detail.level.id, true)
                                                        val newScore = (displayedRatingScore ?: baseScore) + 1
                                                        prefs.edit()
                                                            .putInt(voteKey, 1)
                                                            .putInt("level_rating_base_${session.accountId}_${detail.level.id}", baseScore)
                                                            .putInt("level_rating_score_${session.accountId}_${detail.level.id}", newScore)
                                                            .apply()
                                                        levelVote = 1
                                                        displayedRatingScore = newScore
                                                        val updatedLevel = detail.level.copy(likes = detail.level.likes + 1)
                                                        levelDetail = detail.copy(level = updatedLevel)
                                                        selectedLevel = updatedLevel
                                                        levels = levels.map { if (it.id == updatedLevel.id) updatedLevel else it }
                                                        notice = "Лайк отправлен Geometry Dash"
                                                    } catch (e: Exception) { error = e.message }
                                                    finally { loading = false }
                                                }
                                            }, modifier = Modifier.weight(1f), enabled = !loading && levelVote == 0) {
                                                Text(if (levelVote == 1) "♥ Liked" else "♥ Like")
                                            }
                                            OutlinedButton(onClick = {
                                                scope.launch {
                                                    val voteKey = "level_vote_${session.accountId}_${detail.level.id}"
                                                    if (prefs.getInt(voteKey, 0) != 0 || levelVote != 0) {
                                                        notice = "Ты уже оценил этот уровень с этого аккаунта."
                                                        return@launch
                                                    }
                                                    loading = true
                                                    try {
                                                        val baseScore = (detail.level.likes - detail.level.dislikes).toInt()
                                                        api.setLevelLike(session, detail.level.id, false)
                                                        val newScore = (displayedRatingScore ?: baseScore) - 1
                                                        prefs.edit()
                                                            .putInt(voteKey, -1)
                                                            .putInt("level_rating_base_${session.accountId}_${detail.level.id}", baseScore)
                                                            .putInt("level_rating_score_${session.accountId}_${detail.level.id}", newScore)
                                                            .apply()
                                                        levelVote = -1
                                                        displayedRatingScore = newScore
                                                        val updatedLevel = detail.level.copy(dislikes = detail.level.dislikes + 1)
                                                        levelDetail = detail.copy(level = updatedLevel)
                                                        selectedLevel = updatedLevel
                                                        levels = levels.map { if (it.id == updatedLevel.id) updatedLevel else it }
                                                        notice = "Dislike отправлен Geometry Dash"
                                                    } catch (e: Exception) { error = e.message }
                                                    finally { loading = false }
                                                }
                                            }, modifier = Modifier.weight(1f), enabled = !loading && levelVote == 0) {
                                                Text(if (levelVote == -1) "👎 Disliked" else "👎 Dislike")
                                            }
                                        }
                                        TextButton(onClick = {
                                            scope.launch { loading = true; try { leaderboard = api.getLevelLeaderboard(session, detail.level.id, platformer = detail.level.length == 5); showLeaderboard = true } catch (e: Exception) { error = e.message }; loading = false }
                                        }) { Text("Level leaderboard →", color = Accent) }
                                        notice?.let { Text(it, color = Accent, fontSize = 11.sp) }
                                        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                                    }
                                }
                            }
                            item {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Комментарии", fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    FilterChip(!commentsByLikes, { commentsByLikes = false; scope.launch { comments = api.getLevelComments(session, detail.level.id, 0, false); commentPage = 0 } }, label = { Text("New") })
                                    FilterChip(commentsByLikes, { commentsByLikes = true; scope.launch { comments = api.getLevelComments(session, detail.level.id, 0, true); commentPage = 0 } }, label = { Text("Likes") })
                                }
                                OutlinedTextField(commentDraft, { commentDraft = it.take(100) }, Modifier.fillMaxWidth(), label = { Text("Комментарий · до 100 символов") }, minLines = 2)
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(onClick = { commentEmotePickerOpen = true }, enabled = countGdEmoteTokens(commentDraft) < 10) {
                                        Text("😀 GD Emoji")
                                    }
                                    Text("Токены отображаются игровыми спрайтами.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(start = 8.dp))
                                }
                                Button(onClick = {
                                    scope.launch {
                                        loading = true
                                        try { api.postLevelComment(session, detail.level.id, commentDraft); commentDraft = ""; comments = api.getLevelComments(session, detail.level.id, 0, commentsByLikes); commentPage = 0; notice = "Комментарий опубликован" }
                                        catch (e: Exception) { error = e.message }
                                        finally { loading = false }
                                    }
                                }, enabled = !loading && commentDraft.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Отправить комментарий") }
                            }
                            if (commentDraft.isNotBlank()) item {
                                Column(Modifier.fillMaxWidth().padding(top = 2.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Предпросмотр комментария", color = Muted, fontSize = 10.sp)
                                    Surface(Modifier.fillMaxWidth(), color = PanelBackground, shape = RoundedCornerShape(10.dp)) {
                                        Box(Modifier.padding(10.dp)) { GdMessageText(commentDraft) }
                                    }
                                }
                            }
                            items(comments, key = { it.id }) { comment ->
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(11.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(comment.user, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${comment.age} · ${comment.percent}% · ♥ ${comment.likes}", color = Muted, fontSize = 10.sp)
                                        }
                                        GdMessageText(comment.text)
                                        val storedCommentVote = commentVotes[comment.id]
                                            ?: prefs.getInt("comment_vote_${session.accountId}_${comment.id}", 0)
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                            TextButton(
                                                enabled = !loading && storedCommentVote == 0,
                                                onClick = {
                                                    scope.launch {
                                                        val voteKey = "comment_vote_${session.accountId}_${comment.id}"
                                                        if ((commentVotes[comment.id] ?: prefs.getInt(voteKey, 0)) != 0) return@launch
                                                        loading = true
                                                        try {
                                                            api.setLevelCommentLike(session, detail.level.id, comment.id, true)
                                                            prefs.edit().putInt(voteKey, 1).apply()
                                                            commentVotes = commentVotes + (comment.id to 1)
                                                            comments = comments.map { row -> if (row.id == comment.id) row.copy(likes = row.likes + 1) else row }
                                                            notice = "Комментарий понравился"
                                                        } catch (e: Exception) { error = e.message }
                                                        finally { loading = false }
                                                    }
                                                },
                                            ) { Text(if (storedCommentVote == 1) "♥ Liked" else "♥ Like") }
                                            TextButton(
                                                enabled = !loading && storedCommentVote == 0,
                                                onClick = {
                                                    scope.launch {
                                                        val voteKey = "comment_vote_${session.accountId}_${comment.id}"
                                                        if ((commentVotes[comment.id] ?: prefs.getInt(voteKey, 0)) != 0) return@launch
                                                        loading = true
                                                        try {
                                                            api.setLevelCommentLike(session, detail.level.id, comment.id, false)
                                                            prefs.edit().putInt(voteKey, -1).apply()
                                                            commentVotes = commentVotes + (comment.id to -1)
                                                            notice = "Дизлайк комментария отправлен"
                                                        } catch (e: Exception) { error = e.message }
                                                        finally { loading = false }
                                                    }
                                                },
                                            ) { Text(if (storedCommentVote == -1) "👎 Disliked" else "👎 Dislike") }
                                        }
                                    }
                                }
                            }
                            item {
                                OutlinedButton(onClick = {
                                    scope.launch { loading = true; try { val more = api.getLevelComments(session, detail.level.id, commentPage + 1, commentsByLikes); comments = comments + more; commentPage++ } catch (e: Exception) { error = e.message }; loading = false }
                                }, modifier = Modifier.fillMaxWidth(), enabled = !loading) { Text("Следующая страница комментариев") }
                            }
                        }
                        if (showLeaderboard) AlertDialog(
                            onDismissRequest = { showLeaderboard = false },
                            title = { Text("Leaderboard · ${detail?.level?.name}") },
                            text = { LazyColumn(Modifier.heightIn(max = 420.dp)) { items(leaderboard) { score ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("#${score.rank.takeIf { it > 0 } ?: "—"}  ${score.username}", Modifier.weight(1f))
                                    val result = if (detail?.level?.length == 5) {
                                        val ms = score.percent.coerceAtLeast(0)
                                        "%d:%02d.%03d".format(ms / 60_000, (ms / 1_000) % 60, ms % 1_000)
                                    } else "${score.percent}%"
                                    Text(result, color = Accent)
                                }
                            } } },
                            confirmButton = { TextButton(onClick = { showLeaderboard = false }) { Text("Закрыть") } },
                        )
                    }
                    "listMaker" -> {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Собери список из уровней и опубликуй его на сервер Geometry Dash.", color = Muted, fontSize = 12.sp)
                            OutlinedTextField(draftName, { draftName = it.take(32) }, Modifier.fillMaxWidth(), label = { Text("Название списка") }, singleLine = true)
                            OutlinedTextField(draftDescription, { draftDescription = it.take(200) }, Modifier.fillMaxWidth(), label = { Text("Описание") }, minLines = 2)
                            Text("Уровней: ${draftIds.size}", fontWeight = FontWeight.Bold)
                            draftIds.forEach { id -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Level $id", Modifier.weight(1f)); TextButton(onClick = { draftIds = draftIds - id }) { Text("Убрать") } } }
                            OutlinedButton(onClick = {
                                browserReturnPage = "listMaker"
                                page = "browser"
                                searchType = "levels"
                                query = ""
                            }, Modifier.fillMaxWidth()) { Text("Найти уровни для списка") }
                            Button(onClick = {
                                scope.launch {
                                    loading = true; error = null
                                    try { val id = api.createLevelList(session, draftName, draftDescription, draftIds); notice = "Список опубликован в Geometry Dash · ID $id"; draftName = ""; draftDescription = ""; draftIds = emptyList(); loadLists(); page = "lists" }
                                    catch (e: Exception) { error = e.message ?: "Не удалось опубликовать список." }
                                    finally { loading = false }
                                }
                            }, Modifier.fillMaxWidth(), enabled = !loading && draftName.isNotBlank() && draftIds.isNotEmpty()) { Text(if (loading) "Публикация…" else "Опубликовать список на GD") }
                            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            notice?.let { Text(it, color = Accent) }
                        }
                    }
                    "lists" -> {
                        Column(Modifier.weight(1f).fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    draftName = ""; draftDescription = ""; draftIds = emptyList()
                                    listMakerReturnPage = "lists"
                                    page = "listMaker"
                                }, modifier = Modifier.weight(1f)) { Text("＋ Новый список") }
                                OutlinedButton(onClick = { loadLists() }, enabled = !loading) { Text("↻") }
                            }
                            if (loading && ownedLists.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                            if (!loading && ownedLists.isEmpty() && error == null) Box(Modifier.weight(1f).fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) { Text("У тебя пока нет опубликованных списков.", color = Muted) }
                            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp)) }
                            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ownedLists, key = { it.id }) { list ->
                                    Card(Modifier.fillMaxWidth().clickable { openList(list) }) {
                                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(list.name, fontWeight = FontWeight.Bold)
                                            Text("${list.levelIds.size} уровней · ↓ ${list.downloads} · ${list.likes} ♥", color = Muted, fontSize = 11.sp)
                                            if (list.description.isNotBlank()) Text(list.description, color = Muted, fontSize = 12.sp, maxLines = 2)
                                            Text("Открыть список →", color = Accent, fontSize = 12.sp)
                                        }
                                    }
                                }
                                if (canLoadMoreLists) item {
                                    OutlinedButton(
                                        onClick = { loadLists(ownedListsPage + 1) },
                                        enabled = !loading,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) { Text(if (loading) "Загрузка…" else "Ещё списки") }
                                }
                            }
                        }
                    }
                    "listDetail" -> {
                        val list = selectedList
                        if (list != null) {
                            LazyColumn(
                                Modifier.weight(1f).fillMaxWidth(),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp),
                            ) {
                                item {
                                    Column(Modifier.fillMaxWidth().padding(4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(list.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                        Text("${list.creator} · ${list.levelIds.size} уровней · ↓ ${list.downloads}", color = Muted, fontSize = 11.sp)
                                        if (list.description.isNotBlank()) {
                                            Text(list.description, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                        } else {
                                            Text("У этого списка нет описания.", color = Muted, fontSize = 12.sp)
                                        }
                                        Text("Rating Score: ${if (displayedListScore > 0) "+$displayedListScore" else displayedListScore}", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        val voteKey = "list_vote_${session.accountId}_${list.id}"
                                                        if (prefs.getInt(voteKey, 0) != 0 || listVote != 0 || loading) return@launch
                                                        loading = true
                                                        try {
                                                            api.setLevelListLike(session, list.id, true)
                                                            val newScore = displayedListScore + 1
                                                            prefs.edit().putInt(voteKey, 1)
                                                                .putInt("list_rating_score_${session.accountId}_${list.id}", newScore).apply()
                                                            listVote = 1
                                                            displayedListScore = newScore
                                                            selectedList = list.copy(likes = newScore)
                                                            ownedLists = ownedLists.map { if (it.id == list.id) it.copy(likes = newScore) else it }
                                                            searchLists = searchLists.map { if (it.id == list.id) it.copy(likes = newScore) else it }
                                                            profileLists = profileLists.map { if (it.id == list.id) it.copy(likes = newScore) else it }
                                                            notice = "Like отправлен Geometry Dash"
                                                        } catch (e: Exception) { error = e.message ?: "Не удалось оценить список." }
                                                        finally { loading = false }
                                                    }
                                                }, modifier = Modifier.weight(1f), enabled = !loading && listVote == 0,
                                            ) { Text(if (listVote == 1) "♥ Liked" else "♥ Like") }
                                            OutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        val voteKey = "list_vote_${session.accountId}_${list.id}"
                                                        if (prefs.getInt(voteKey, 0) != 0 || listVote != 0 || loading) return@launch
                                                        loading = true
                                                        try {
                                                            api.setLevelListLike(session, list.id, false)
                                                            val newScore = displayedListScore - 1
                                                            prefs.edit().putInt(voteKey, -1)
                                                                .putInt("list_rating_score_${session.accountId}_${list.id}", newScore).apply()
                                                            listVote = -1
                                                            displayedListScore = newScore
                                                            selectedList = list.copy(likes = newScore)
                                                            ownedLists = ownedLists.map { if (it.id == list.id) it.copy(likes = newScore) else it }
                                                            searchLists = searchLists.map { if (it.id == list.id) it.copy(likes = newScore) else it }
                                                            profileLists = profileLists.map { if (it.id == list.id) it.copy(likes = newScore) else it }
                                                            notice = "Dislike отправлен Geometry Dash"
                                                        } catch (e: Exception) { error = e.message ?: "Не удалось оценить список." }
                                                        finally { loading = false }
                                                    }
                                                }, modifier = Modifier.weight(1f), enabled = !loading && listVote == 0,
                                            ) { Text(if (listVote == -1) "👎 Disliked" else "👎 Dislike") }
                                        }
                                        notice?.let { Text(it, color = Accent, fontSize = 11.sp) }
                                        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                                    }
                                }
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text("Комментарии", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                                            FilterChip(!listCommentsByLikes, {
                                                listCommentsByLikes = false
                                                scope.launch { loading = true; try { listComments = api.getListComments(session, list.id, 0, false); listCommentPage = 0 } catch (e: Exception) { error = e.message }; loading = false }
                                            }, label = { Text("New") })
                                            Spacer(Modifier.width(4.dp))
                                            FilterChip(listCommentsByLikes, {
                                                listCommentsByLikes = true
                                                scope.launch { loading = true; try { listComments = api.getListComments(session, list.id, 0, true); listCommentPage = 0 } catch (e: Exception) { error = e.message }; loading = false }
                                            }, label = { Text("Likes") })
                                        }
                                        OutlinedTextField(
                                            value = listCommentDraft,
                                            onValueChange = { listCommentDraft = it.take(100) },
                                            modifier = Modifier.fillMaxWidth(),
                                            label = { Text("Комментарий к списку · до 100 символов") },
                                            minLines = 2,
                                        )
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedButton(onClick = { listCommentEmotePickerOpen = true }, enabled = countGdEmoteTokens(listCommentDraft) < 10) { Text("😀 GD Emoji") }
                                            Text("Можно выбрать несколько эмодзи.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(start = 8.dp))
                                        }
                                        if (listCommentDraft.isNotBlank()) {
                                            Text("Предпросмотр", color = Muted, fontSize = 10.sp)
                                            Surface(Modifier.fillMaxWidth(), color = PanelBackground, shape = RoundedCornerShape(10.dp)) {
                                                Box(Modifier.padding(10.dp)) { GdMessageText(listCommentDraft) }
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    loading = true
                                                    try {
                                                        api.postListComment(session, list.id, listCommentDraft)
                                                        listCommentDraft = ""
                                                        listComments = api.getListComments(session, list.id, 0, listCommentsByLikes)
                                                        listCommentPage = 0
                                                        notice = "Комментарий к списку опубликован"
                                                    } catch (e: Exception) { error = e.message ?: "Не удалось отправить комментарий." }
                                                    finally { loading = false }
                                                }
                                            }, modifier = Modifier.fillMaxWidth(), enabled = !loading && listCommentDraft.isNotBlank(),
                                        ) { Text("Отправить комментарий") }
                                    }
                                }
                                items(listComments, key = { "list-comment-${it.id}" }) { comment ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(11.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(comment.user, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${comment.age} · ♥ ${comment.likes}", color = Muted, fontSize = 10.sp)
                                            }
                                            GdMessageText(comment.text)
                                            val voteKey = "comment_vote_${session.accountId}_${comment.id}"
                                            val storedVote = commentVotes[comment.id] ?: prefs.getInt(voteKey, 0)
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                TextButton(enabled = !loading && storedVote == 0, onClick = {
                                                    scope.launch {
                                                        if ((commentVotes[comment.id] ?: prefs.getInt(voteKey, 0)) != 0) return@launch
                                                        loading = true
                                                        try {
                                                            api.setLevelListCommentLike(session, list.id, comment.id, true)
                                                            prefs.edit().putInt(voteKey, 1).apply()
                                                            commentVotes = commentVotes + (comment.id to 1)
                                                            listComments = listComments.map { row -> if (row.id == comment.id) row.copy(likes = row.likes + 1) else row }
                                                            notice = "Комментарий понравился"
                                                        } catch (e: Exception) { error = e.message }
                                                        finally { loading = false }
                                                    }
                                                }) { Text(if (storedVote == 1) "♥ Liked" else "♥ Like") }
                                                TextButton(enabled = !loading && storedVote == 0, onClick = {
                                                    scope.launch {
                                                        if ((commentVotes[comment.id] ?: prefs.getInt(voteKey, 0)) != 0) return@launch
                                                        loading = true
                                                        try {
                                                            api.setLevelListCommentLike(session, list.id, comment.id, false)
                                                            prefs.edit().putInt(voteKey, -1).apply()
                                                            commentVotes = commentVotes + (comment.id to -1)
                                                            listComments = listComments.map { row -> if (row.id == comment.id) row.copy(likes = row.likes - 1) else row }
                                                            notice = "Dislike комментария отправлен"
                                                        } catch (e: Exception) { error = e.message }
                                                        finally { loading = false }
                                                    }
                                                }) { Text(if (storedVote == -1) "👎 Disliked" else "👎 Dislike") }
                                            }
                                        }
                                    }
                                }
                                item {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                loading = true
                                                try {
                                                    val more = api.getListComments(session, list.id, listCommentPage + 1, listCommentsByLikes)
                                                    listComments = listComments + more
                                                    listCommentPage++
                                                } catch (e: Exception) { error = e.message }
                                                finally { loading = false }
                                            }
                                        }, modifier = Modifier.fillMaxWidth(), enabled = !loading,
                                    ) { Text("Следующая страница комментариев") }
                                }
                                item { Text("Уровни списка · ${listLevels.size}", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 5.dp)) }
                                items(listLevels, key = { "list-level-${it.id}" }) { level ->
                                    Card(Modifier.fillMaxWidth().clickable { openLevel(level) }) {
                                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            coil.compose.AsyncImage("https://levelthumbs.prevter.me/thumbnail/${level.id}/small", null, Modifier.size(88.dp, 52.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                                            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                                Text(level.name, fontWeight = FontWeight.SemiBold)
                                                Text("ID ${level.id} · ${level.difficulty}", color = Muted, fontSize = 11.sp)
                                            }
                                            Text("›", color = Accent, fontSize = 22.sp)
                                        }
                                    }
                                }
                                if (!loading && listLevels.isEmpty() && list.levelIds.isNotEmpty()) item {
                                    Text("Не удалось получить уровни списка.", color = Muted, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (postEmotePickerOpen) {
        GdEmotePickerDialog(
            currentCount = countGdEmoteTokens(postDraft),
            title = "GD emoji для поста",
            helperText = "Выбери Geometry Dash emote — в пост добавится токен :name:. Максимум 10 emotes.",
            onPick = { emote ->
                val token = ":${emote.name}:"
                if (countGdEmoteTokens(postDraft) < 10 && postDraft.length + token.length <= 140) {
                    postDraft += token
                }
            },
            onDismiss = { postEmotePickerOpen = false },
        )
    }
    if (commentEmotePickerOpen) {
        GdEmotePickerDialog(
            currentCount = countGdEmoteTokens(commentDraft),
            title = "Эмодзи для комментария",
            helperText = "Выбери Geometry Dash emote — в комментарий добавится токен :name:.",
            onPick = { emote ->
                val token = ":${emote.name}:"
                if (countGdEmoteTokens(commentDraft) < 10 && commentDraft.length + token.length <= 100) {
                    commentDraft += token
                }
            },
            onDismiss = { commentEmotePickerOpen = false },
        )
    }
    if (listCommentEmotePickerOpen) {
        GdEmotePickerDialog(
            currentCount = countGdEmoteTokens(listCommentDraft),
            title = "Эмодзи для комментария к списку",
            helperText = "Выбирай несколько Geometry Dash emotes подряд — токены добавляются в комментарий. Максимум 10.",
            onPick = { emote ->
                val token = ":${emote.name}:"
                if (countGdEmoteTokens(listCommentDraft) < 10 && listCommentDraft.length + token.length <= 100) {
                    listCommentDraft += token
                }
            },
            onDismiss = { listCommentEmotePickerOpen = false },
        )
    }
    if (avatarCropOpen) AlertDialog(
        onDismissRequest = { avatarCropOpen = false },
        title = { Text("Обрезка аватарки") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(170.dp).clip(androidx.compose.foundation.shape.CircleShape)) {
                    coil.compose.AsyncImage(
                        model = avatarUri, contentDescription = "Предпросмотр обрезки",
                        modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = cropZoom, scaleY = cropZoom, translationX = cropX, translationY = cropY),
                        contentScale = ContentScale.Crop,
                    )
                }
                Text("Масштаб", color = Muted, fontSize = 11.sp)
                androidx.compose.material3.Slider(cropZoom, { cropZoom = it }, valueRange = 1f..3f)
                Text("Сдвиг по X", color = Muted, fontSize = 11.sp)
                androidx.compose.material3.Slider(cropX, { cropX = it }, valueRange = -80f..80f)
                Text("Сдвиг по Y", color = Muted, fontSize = 11.sp)
                androidx.compose.material3.Slider(cropY, { cropY = it }, valueRange = -80f..80f)
            }
        },
        confirmButton = { TextButton(onClick = {
            prefs.edit().putString("avatar_${avatarTargetId}", avatarUri).putFloat("avatar_zoom_${avatarTargetId}", cropZoom)
                .putFloat("avatar_x_${avatarTargetId}", cropX).putFloat("avatar_y_${avatarTargetId}", cropY).putInt("avatar_emote_${avatarTargetId}", 0).apply()
            avatarCropOpen = false
        }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = { avatarCropOpen = false }) { Text("Отмена") } },
    )
    if (avatarEmotesOpen) AlertDialog(
        onDismissRequest = { avatarEmotesOpen = false }, title = { Text("Выбрать GD emoji") },
        text = {
            LazyColumn(Modifier.heightIn(max = 390.dp)) {
                items(GdEmoteDefinitions.filterNot { it.hidden }.take(100), key = { it.spriteId }) { emote ->
                    Row(Modifier.fillMaxWidth().clickable {
                        prefs.edit().putString("avatar_${avatarTargetId}", "").putInt("avatar_emote_${avatarTargetId}", emote.spriteId).apply()
                        avatarUri = null; selectedAvatarEmote = emote.spriteId; avatarEmotesOpen = false
                    }.padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        GdEmoteIcon(emote, iconSize = 30.dp)
                        Text(":${emote.name}:", Modifier.padding(start = 10.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { avatarEmotesOpen = false }) { Text("Закрыть") } },
    )
}

@Composable
private fun GdLocalAvatar(
    accountId: Long,
    username: String,
    size: androidx.compose.ui.unit.Dp,
    storageKey: String = accountId.toString(),
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gd_social_local", android.content.Context.MODE_PRIVATE) }
    // The same renderer handles account avatars and thread-local group avatars.
    val uri = prefs.getString("avatar_$storageKey", null)
    val emoteId = prefs.getInt("avatar_emote_$storageKey", 0)
    val zoom = prefs.getFloat("avatar_zoom_$storageKey", 1f)
    val x = prefs.getFloat("avatar_x_$storageKey", 0f)
    val y = prefs.getFloat("avatar_y_$storageKey", 0f)
    when {
        !uri.isNullOrBlank() -> Box(Modifier.size(size).clip(androidx.compose.foundation.shape.CircleShape)) {
            coil.compose.AsyncImage(
                model = uri, contentDescription = "Локальная аватарка $username",
                modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = zoom, scaleY = zoom, translationX = x, translationY = y),
                contentScale = ContentScale.Crop,
            )
        }
        emoteId > 0 -> {
            val emote = GdEmoteDefinitions.firstOrNull { it.spriteId == emoteId }
            if (emote != null) {
                Surface(modifier = Modifier.size(size), shape = androidx.compose.foundation.shape.CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Box(contentAlignment = Alignment.Center) { GdEmoteIcon(emote, iconSize = size * 0.78f) }
                }
            } else ThreadAvatar(username, accountId, size)
        }
        else -> ThreadAvatar(username, accountId, size)
    }
}

private fun String.xmlEscaped(): String = replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")
private fun Int.levelLabel(): String = when (this) { 0 -> "Tiny"; 1 -> "Short"; 2 -> "Medium"; 3 -> "Long"; 4 -> "XL"; 5 -> "Platformer"; else -> "Unknown length" }

