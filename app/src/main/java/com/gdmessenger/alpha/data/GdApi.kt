package com.gdmessenger.alpha.data

import com.gdmessenger.alpha.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.SecureRandom
import java.util.UUID
import java.util.concurrent.TimeUnit

/** HTTP client for the Geometry Dash database endpoints observed in 2.2091. */
class GdApi {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    suspend fun login(username: String, password: String): AccountSession = withContext(Dispatchers.IO) {
        require(username.isNotBlank()) { "Введите имя пользователя." }
        require(password.isNotEmpty()) { "Введите пароль." }

        val identity = DeviceIdentity.create()
        val gjp2 = GdProtocol.passwordToGjp2(password)
        // loginGJAccount.php uses the Account Secret, not the Common Secret
        // used by ordinary database endpoints. Keep this request minimal.
        val fields = mutableListOf(
            "udid" to identity.udid,
            "userName" to username,
            "gjp2" to gjp2,
            "secret" to BuildConfig.GD_ACCOUNT_SECRET,
        )
        val response = postLogin(fields)
        val accountId = GdProtocol.parseLoginAccountId(response)
            ?: throw GdApiException(
                GdProtocol.loginErrorMessage(response),
                response,
            )

        AccountSession(
            accountId = accountId,
            username = username,
            gjp2 = gjp2,
            udid = identity.udid,
            uuid = identity.uuid,
        )
    }

    suspend fun getThreads(session: AccountSession, page: Int = 0, filter: Int = 0): ThreadFetchResult =
        withContext(Dispatchers.IO) {
            val fields = authFields(session).apply {
                add("page" to page.toString())
                add("filter" to filter.toString())
                add("removed" to "1")
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("getGJThreads.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() == "-1") {
                throw GdApiException("Сервер отклонил запрос списка бесед (ответ -1).", raw)
            }
            val threads = GdProtocol.parseThreads(raw)
            if (threads.isEmpty() && raw.substringBefore('#').trim().isNotEmpty() && raw.substringBefore('#').trim() != "none") {
                throw GdApiException("Не удалось разобрать список бесед. Сырой ответ доступен для диагностики.", raw)
            }
            ThreadFetchResult(threads = threads, rawResponse = raw)
        }

    suspend fun getThreadMessages(
        session: AccountSession,
        threadId: Long,
        beforeId: Long = 0L,
        afterId: Long = 0L,
    ): MessageFetchResult = withContext(Dispatchers.IO) {
        val fields = authFields(session).apply {
            add("threadID" to threadId.toString())
            add("beforeID" to beforeId.toString())
            add("afterID" to afterId.toString())
            add("secret" to BuildConfig.GD_API_SECRET)
        }
        val raw = post("getGJThreadMessages.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        if (raw.trim() == "-1") {
            throw GdApiException("Сервер отклонил запрос истории переписки (ответ -1).", raw)
        }
        MessageFetchResult(
            messages = GdProtocol.parseMessages(raw),
            rawResponse = raw,
        )
    }

    suspend fun sendMessage(
        session: AccountSession,
        threadId: Long,
        body: String,
    ): String = withContext(Dispatchers.IO) {
        require(body.isNotBlank()) { "Сообщение пустое." }
        require(body.length <= 500) { "В альфе пока действует ограничение 500 символов." }

        // Argument mapping follows GameLevelManager::sendThreadMessage in 2.2091.
        // Existing-thread mode: threadID > 0, toAccountID = 0, no subject/targets/token.
        val fields = authFields(session).apply {
            add("threadID" to threadId.toString())
            add("secret" to BuildConfig.GD_API_SECRET)
            add("body" to GdProtocol.encodeUrlSafeBase64(body))
        }
        val raw = post("sendGJThreadMessage.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        if (raw.trim() == "-1") {
            throw GdApiException("Сервер отклонил отправку сообщения (ответ -1).", raw)
        }
        val responseParts = raw.trim().split(':')
        val returnedThreadId = responseParts.getOrNull(0)?.toLongOrNull()
        val returnedMessageId = responseParts.getOrNull(1)?.toLongOrNull()
        if (returnedThreadId != threadId || returnedMessageId == null) {
            throw GdApiException("Неожиданный ответ сервера на отправку сообщения.", raw)
        }
        raw
    }

    /** Fetches the three member sections used by Geometry Dash group threads. */
    suspend fun getThreadMembers(session: AccountSession, threadId: Long): GdThreadMembersResult =
        withContext(Dispatchers.IO) {
            require(threadId > 0L) { "Некорректный ID группы." }
            val fields = authFields(session).apply {
                add("threadID" to threadId.toString())
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("getGJThreadMembers.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() == "-1") throw GdApiException("Не удалось получить участников группы.", raw)
            GdProtocol.parseThreadMembers(raw)
        }

    /** Loads the account's actual Geometry Dash friend list (UserListType 0). */
    suspend fun getFriends(session: AccountSession): List<GdFriend> =
        withContext(Dispatchers.IO) {
            val fields = authFields(session).apply {
                add("type" to "0")
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("getGJUserList20.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() == "-1") throw GdApiException("Сервер не вернул список друзей.", raw)
            GdProtocol.parseFriends(raw)
        }

    /** Loads pending group invites from Geometry Dash. */
    suspend fun getThreadInvites(session: AccountSession): List<GdThreadInvite> =
        withContext(Dispatchers.IO) {
            val fields = authFields(session).apply { add("secret" to BuildConfig.GD_API_SECRET) }
            val raw = post("getGJThreadInvites.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() == "-1") throw GdApiException("Не удалось загрузить приглашения в группы.", raw)
            GdProtocol.parseThreadInvites(raw)
        }

    /** Loads incoming (or outgoing) friend requests. */
    suspend fun getFriendRequests(session: AccountSession, sentByMe: Boolean = false): List<GdFriendRequest> =
        withContext(Dispatchers.IO) {
            val fields = authFields(session).apply {
                add("page" to "0")
                add("total" to "0")
                if (sentByMe) add("getSent" to "1")
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("getGJFriendRequests20.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() == "-1") throw GdApiException("Не удалось загрузить запросы дружбы.", raw)
            GdProtocol.parseFriendRequests(raw, sentByMe)
        }

    /** Searches by Geometry Dash username or numeric user ID. */
    suspend fun searchUser(session: AccountSession, query: String): GdUserSearch? =
        withContext(Dispatchers.IO) {
            val value = query.trim()
            require(value.isNotEmpty()) { "Введи имя или User ID игрока." }
            val fields = authFields(session).apply {
                add("str" to value)
                add("page" to "0")
                add("total" to "0")
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("getGJUsers20.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() == "-1") throw GdApiException("Поиск игрока не удался.", raw)
            val searched = GdProtocol.parseSearchedUser(raw) ?: return@withContext null

            // The search endpoint does not include message/friend privacy fields.
            // Fetch the full profile before offering DM or friend-request actions.
            val infoFields = authFields(session).apply {
                add("targetAccountID" to searched.accountId.toString())
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val infoRaw = runCatching { post("getGJUserInfo20.php", infoFields) }.getOrNull()
            if (infoRaw.isNullOrBlank()) searched else {
                GdProtocol.parseServerError(infoRaw)?.let { searched }
                    ?: GdProtocol.parseUserInfo(infoRaw, searched)
            }
        }

    suspend fun sendFriendRequest(session: AccountSession, targetAccountId: Long, comment: String = ""): String =
        withContext(Dispatchers.IO) {
            require(targetAccountId > 0L && targetAccountId != session.accountId) { "Некорректный игрок." }
            val fields = authFields(session).apply {
                add("toAccountID" to targetAccountId.toString())
                add("comment" to comment.take(250))
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("uploadFriendRequest20.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() != "1") throw GdApiException("Не удалось отправить запрос дружбы.", raw)
            raw
        }

    suspend fun acceptFriendRequest(session: AccountSession, targetAccountId: Long, requestId: Long): String =
        withContext(Dispatchers.IO) {
            require(targetAccountId > 0L && requestId > 0L) { "Некорректный запрос дружбы." }
            val fields = authFields(session).apply {
                add("targetAccountID" to targetAccountId.toString())
                add("requestID" to requestId.toString())
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("acceptGJFriendRequest20.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() != "1") throw GdApiException("Не удалось принять запрос дружбы.", raw)
            raw
        }

    suspend fun ignoreFriendRequest(session: AccountSession, targetAccountId: Long, sentByMe: Boolean = false): String =
        withContext(Dispatchers.IO) {
            require(targetAccountId > 0L) { "Некорректный игрок." }
            val fields = authFields(session).apply {
                add("targetAccountID" to targetAccountId.toString())
                add("isSender" to if (sentByMe) "1" else "0")
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("deleteGJFriendRequests20.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() != "1") throw GdApiException("Не удалось удалить запрос дружбы.", raw)
            raw
        }

    suspend fun acceptThreadInvite(session: AccountSession, threadId: Long): String =
        updateThreadWithoutValue(session, threadId, 8)

    suspend fun ignoreThreadInvite(session: AccountSession, threadId: Long): String =
        updateThreadWithoutValue(session, threadId, 9)

    suspend fun setThreadMuted(session: AccountSession, threadId: Long, muted: Boolean): String =
        updateThread(session, threadId, 10, if (muted) "1" else "0")

    suspend fun setThreadPinned(session: AccountSession, threadId: Long, pinned: Boolean): String =
        updateThread(session, threadId, 15, if (pinned) "1" else "0")

    /** Mode 3 uses threadID=0 and puts the actual thread ID in the Base64 value. */
    suspend fun markThreadRead(session: AccountSession, threadId: Long): String = withContext(Dispatchers.IO) {
        require(threadId > 0L) { "Некорректный ID беседы." }
        val fields = authFields(session).apply {
            add("threadID" to "0")
            add("mode" to "3")
            add("secret" to BuildConfig.GD_API_SECRET)
            add("value" to GdProtocol.encodeBase64(threadId.toString()))
        }
        val raw = post("updateGJThread.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        if (raw.trim() != "1") throw GdApiException("Не удалось отметить беседу прочитанной.", raw)
        raw
    }

    /** First message creates a new direct thread on the server. */
    suspend fun createDirectMessage(session: AccountSession, targetAccountId: Long, body: String): Pair<Long, Long> =
        withContext(Dispatchers.IO) {
            require(targetAccountId > 0L && targetAccountId != session.accountId) { "Некорректный получатель." }
            require(body.isNotBlank()) { "Чтобы начать чат, напиши первое сообщение." }
            require(body.length <= 500) { "Сообщение слишком длинное (максимум 500 символов)." }
            val token = (System.currentTimeMillis() / 1000L) shl 20
            val fields = authFields(session).apply {
                add("threadID" to "0")
                add("body" to GdProtocol.encodeUrlSafeBase64(body))
                add("isDM" to "1")
                add("toAccountID" to targetAccountId.toString())
                add("token" to token.toString())
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("sendGJThreadMessage.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            val parts = raw.trim().split(':')
            val threadId = parts.getOrNull(0)?.toLongOrNull()?.takeIf { it > 0L }
            val messageId = parts.getOrNull(1)?.toLongOrNull()?.takeIf { it > 0L }
            if (threadId == null || messageId == null) {
                throw GdApiException("Geometry Dash не создал личную переписку.", raw)
            }
            threadId to messageId
        }

    suspend fun renameThread(session: AccountSession, threadId: Long, newName: String): String {
        require(newName.isNotBlank()) { "Название группы не может быть пустым." }
        require(newName.length <= 30) { "Название группы слишком длинное (максимум 30 символов)." }
        return updateThread(session, threadId, 2, newName)
    }

    suspend fun inviteThreadMembers(session: AccountSession, threadId: Long, accountIds: List<Long>): String {
        val ids = accountIds.distinct().filter { it > 0L }
        require(ids.isNotEmpty()) { "Выбери хотя бы одного друга." }
        return updateThread(session, threadId, 4, ids.joinToString(","))
    }

    suspend fun kickThreadMember(session: AccountSession, threadId: Long, accountId: Long): String {
        require(accountId > 0L)
        return updateThread(session, threadId, 6, accountId.toString())
    }

    suspend fun transferThreadOwner(session: AccountSession, threadId: Long, accountId: Long): String {
        require(accountId > 0L)
        return updateThread(session, threadId, 7, accountId.toString())
    }

    suspend fun setThreadInvitePolicy(session: AccountSession, threadId: Long, ownerOnly: Boolean): String =
        updateThread(session, threadId, 13, if (ownerOnly) "1" else "0")

    suspend fun changeThreadDescription(session: AccountSession, threadId: Long, description: String): String {
        require(description.length <= 300) { "Описание слишком длинное (максимум 300 символов)." }
        return updateThread(session, threadId, 14, description)
    }

    suspend fun changeThreadIcon(session: AccountSession, threadId: Long, emoteName: String): String {
        require(emoteName.matches(Regex("[A-Za-z0-9_]+"))) { "Некорректный внутриигровой emote." }
        return updateThread(session, threadId, 16, emoteName)
    }

    /** Delete a message from a modern DM or group thread (updateGJThread mode 12). */
    suspend fun deleteThreadMessage(session: AccountSession, threadId: Long, messageId: Long): String {
        require(messageId > 0L) { "Некорректный ID сообщения." }
        return updateThread(session, threadId, 12, messageId.toString())
    }

    /** @deprecated Use [deleteThreadMessage]; mode 12 applies to both DMs and groups. */
    @Deprecated("Use deleteThreadMessage")
    suspend fun deleteGroupMessage(session: AccountSession, threadId: Long, messageId: Long): String =
        deleteThreadMessage(session, threadId, messageId)


    /** Clear this thread's message history for the current account (Geometry Dash mode 1). */
    suspend fun clearThreadHistory(session: AccountSession, threadId: Long): String =
        updateThreadWithoutValue(session, threadId, 1)

    /** Leave/remove a conversation from the account's thread list (Geometry Dash mode 5). */
    suspend fun leaveThread(session: AccountSession, threadId: Long): String =
        updateThreadWithoutValue(session, threadId, 5)

    suspend fun removeFriend(session: AccountSession, targetAccountId: Long): String = withContext(Dispatchers.IO) {
        require(targetAccountId > 0L && targetAccountId != session.accountId) { "Некорректный игрок." }
        val fields = authFields(session).apply {
            add("targetAccountID" to targetAccountId.toString())
            add("secret" to BuildConfig.GD_API_SECRET)
        }
        val raw = post("removeGJFriend20.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        if (raw.trim() != "1") throw GdApiException("Не удалось удалить друга.", raw)
        raw
    }

    suspend fun reportThreadMessage(
        session: AccountSession,
        threadId: Long,
        messageId: Long,
        reasons: Set<Int>,
    ): String = withContext(Dispatchers.IO) {
        require(threadId > 0L && messageId > 0L) { "Некорректное сообщение." }
        val allowed = setOf(0, 1, 2, 3, 7)
        val selected = reasons.intersect(allowed)
        require(selected.isNotEmpty()) { "Выбери хотя бы одну причину." }
        val fields = authFields(session).apply {
            add("targetID" to threadId.toString())
            add("type" to "8")
            add("reasons" to selected.sorted().joinToString(","))
            add("messageID" to messageId.toString())
            add("secret" to BuildConfig.GD_API_SECRET)
        }
        val raw = post("reportGJContent.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        if (raw.trim() != "1") throw GdApiException("Geometry Dash не принял жалобу.", raw)
        raw
    }

    suspend fun searchThreadMessages(session: AccountSession, threadId: Long, query: String): MessageFetchResult = withContext(Dispatchers.IO) {
        require(threadId > 0L) { "Некорректный ID беседы." }
        require(query.isNotBlank()) { "Введи текст для поиска." }
        val fields = authFields(session).apply {
            add("threadID" to threadId.toString())
            add("query" to GdProtocol.encodeBase64(query.trim()))
            add("secret" to BuildConfig.GD_API_SECRET)
        }
        val raw = post("searchGJThreadMessages.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        if (raw.trim() == "-1") throw GdApiException("Поиск сообщений не удался.", raw)
        MessageFetchResult(GdProtocol.parseMessages(raw), raw)
    }

    suspend fun getLegacyMessages(session: AccountSession, sent: Boolean = false): List<GdLegacyMessage> = withContext(Dispatchers.IO) {
        val fields = authFields(session).apply {
            add("page" to "0")
            add("total" to "0")
            if (sent) add("getSent" to "1")
            add("secret" to BuildConfig.GD_API_SECRET)
        }
        val raw = post("getGJMessages20.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        if (raw.trim() == "-1") throw GdApiException("Legacy inbox недоступен.", raw)
        GdProtocol.parseLegacyMessages(raw)
    }

    suspend fun downloadLegacyMessage(session: AccountSession, messageId: Long, sent: Boolean = false): String = withContext(Dispatchers.IO) {
        require(messageId > 0L)
        val fields = authFields(session).apply {
            add("messageID" to messageId.toString())
            if (sent) add("isSender" to "1")
            add("secret" to BuildConfig.GD_API_SECRET)
        }
        val raw = post("downloadGJMessage20.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        val values = GdProtocol.parseLegacyObject(raw)
        GdProtocol.decodeLegacyMessageBody(values["5"].orEmpty())
    }

    /** updateGJThread encodes its optional value as standard Base64. */
    private suspend fun updateThread(
        session: AccountSession,
        threadId: Long,
        mode: Int,
        value: String,
    ): String = withContext(Dispatchers.IO) {
        require(threadId > 0L) { "Некорректный ID группы." }
        val fields = authFields(session).apply {
            add("threadID" to threadId.toString())
            add("mode" to mode.toString())
            add("secret" to BuildConfig.GD_API_SECRET)
            add("value" to GdProtocol.encodeBase64(value))
        }
        val raw = post("updateGJThread.php", fields)
        GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
        when (raw.trim()) {
            "1" -> raw
            "-1" -> throw GdApiException("Geometry Dash отклонил действие (mode $mode). Проверь права владельца и состав группы.", raw)
            else -> throw GdApiException("Неожиданный ответ Geometry Dash на действие группы (mode $mode).", raw)
        }
    }

    private suspend fun updateThreadWithoutValue(session: AccountSession, threadId: Long, mode: Int): String =
        withContext(Dispatchers.IO) {
            require(threadId > 0L) { "Некорректный ID беседы." }
            val fields = authFields(session).apply {
                add("threadID" to threadId.toString())
                add("mode" to mode.toString())
                add("secret" to BuildConfig.GD_API_SECRET)
            }
            val raw = post("updateGJThread.php", fields)
            GdProtocol.parseServerError(raw)?.let { throw GdApiException(it, raw) }
            if (raw.trim() != "1") throw GdApiException("Geometry Dash отклонил действие (mode $mode).", raw)
            raw
        }

    private fun authFields(session: AccountSession): MutableList<Pair<String, String>> =
        baseFields(DeviceIdentity(session.udid, session.uuid)).apply {
            add("accountID" to session.accountId.toString())
            add("gjp2" to session.gjp2)
        }

    private fun baseFields(identity: DeviceIdentity): MutableList<Pair<String, String>> = mutableListOf(
        "gameVersion" to "22",
        "binaryVersion" to "51",
        "udid" to identity.udid,
        "uuid" to identity.uuid.toString(),
        "dvs" to "2",
    )

    /**
     * Account endpoints are whitelisted by the server and do not require an empty
     * User-Agent. Let OkHttp send its normal User-Agent for login instead of forcing
     * an empty one (the other database endpoints retain the previous behavior).
     */
    private fun postLogin(fields: List<Pair<String, String>>): String =
        executePost("accounts/loginGJAccount.php", fields, forceEmptyUserAgent = false)

    private fun post(endpoint: String, fields: List<Pair<String, String>>): String =
        executePost(endpoint, fields, forceEmptyUserAgent = true)

    private fun executePost(
        endpoint: String,
        fields: List<Pair<String, String>>,
        forceEmptyUserAgent: Boolean,
    ): String {
        val form = FormBody.Builder().apply {
            fields.forEach { (name, value) -> add(name, value) }
        }.build()
        val requestBuilder = Request.Builder()
            .url(BuildConfig.GD_DATABASE_URL + endpoint)
            .post(form)
        if (forceEmptyUserAgent) requestBuilder.header("User-Agent", "")
        val request = requestBuilder.build()

        http.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw GdApiException("HTTP ${response.code}: ${response.message}", text)
            }
            if (text.isBlank()) throw GdApiException("Сервер вернул пустой ответ.", text)
            return text
        }
    }

    private data class DeviceIdentity(val udid: String, val uuid: Int) {
        companion object {
            fun create(): DeviceIdentity {
                val random = SecureRandom()
                return DeviceIdentity(
                    udid = UUID.randomUUID().toString().replace("-", ""),
                    uuid = random.nextInt(Int.MAX_VALUE - 1) + 1,
                )
            }
        }
    }
}
