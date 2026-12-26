package com.gdmessenger.alpha.data

import java.util.Base64

/** Protocol helpers for the Geometry Dash 2.2091 thread endpoints. */
object GdProtocol {
    fun passwordToGjp2(password: String): String {
        val salted = password + "mI29fmAnxgTs"
        val digest = java.security.MessageDigest.getInstance("SHA-1")
            .digest(salted.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    fun decodeBase64(value: String?): String {
        if (value.isNullOrBlank()) return ""
        val decoded = runCatching { Base64.getDecoder().decode(value) }
            .recoverCatching { Base64.getUrlDecoder().decode(value) }
            .recoverCatching { Base64.getMimeDecoder().decode(value) }
            .getOrNull() ?: return ""
        return String(decoded, Charsets.UTF_8)
    }

    fun encodeBase64(value: String): String =
        Base64.getEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))

    /** downloadGJLevel22 returns key 4 as Base64(Gzip(level string)). */
    fun decodeGzipBase64(value: String?): String {
        if (value.isNullOrBlank()) return ""
        val bytes = runCatching { Base64.getDecoder().decode(value) }
            .recoverCatching { Base64.getUrlDecoder().decode(value) }.getOrNull() ?: return value
        return runCatching {
            java.util.zip.GZIPInputStream(bytes.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrElse { String(bytes, Charsets.UTF_8).takeIf { it.isNotBlank() } ?: value }
    }

    /** Thread message bodies use the URL-safe Base64 alphabet. */
    fun encodeUrlSafeBase64(value: String): String =
        Base64.getUrlEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))

    /** Geometry Dash CHK helper (SHA-1, cyclic XOR, URL-safe Base64). */
    fun generateChk(values: List<String>, salt: String, key: String = "29481"): String {
        val input = values.joinToString("") + salt
        val digest = java.security.MessageDigest.getInstance("SHA-1")
            .digest(input.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 0xff) }
        val keyBytes = key.toByteArray(Charsets.US_ASCII)
        val xored = ByteArray(digest.length) { i -> (digest[i].code xor keyBytes[i % keyBytes.size].toInt()).toByte() }
        return Base64.getUrlEncoder().encodeToString(xored)
    }

    /** Geometry Dash uses cyclic XOR for copy-password fields. */
    fun decodeXorBase64(value: String?, key: String): String {
        if (value.isNullOrBlank()) return ""
        val bytes = runCatching { Base64.getDecoder().decode(value) }
            .recoverCatching { Base64.getUrlDecoder().decode(value) }.getOrNull() ?: return ""
        val keyBytes = key.toByteArray(Charsets.US_ASCII)
        return String(ByteArray(bytes.size) { i -> (bytes[i].toInt() xor keyBytes[i % keyBytes.size].toInt()).toByte() }, Charsets.UTF_8)
    }

    fun parseLoginAccountId(response: String): Long? {
        val clean = response.trim()
        if (clean.isEmpty() || clean.startsWith("-")) return null
        val accountId = clean.substringBefore(',').trim().toLongOrNull()
        return accountId?.takeIf { it > 0 }
    }

    fun loginErrorMessage(response: String): String = when (response.trim()) {
        "-1" -> "Сервер отклонил запрос авторизации (ошибка -1). Проверьте конфигурацию запроса; это не обязательно означает неверный пароль."
        "-8" -> "Пароль слишком короткий: требуется минимум 6 символов."
        "-9" -> "Имя пользователя слишком короткое: требуется минимум 3 символа."
        "-11" -> "Неверное имя пользователя или пароль (ошибка -11)."
        "-12" -> "Аккаунт отключён (ошибка -12)."
        "-13" -> "Аккаунт привязан к другому Steam-аккаунту."
        else -> "Не удалось распознать ответ авторизации."
    }

    /**
     * getGJThreads returns thread rows BEFORE '#'. The part AFTER '#' is page metadata,
     * not a thread. Each row is a fixed positional record separated by ':' (not key:value).
     */
    fun parseThreads(response: String): List<GdThread> {
        val threadSection = response.substringBefore('#').trim()
        if (threadSection.isEmpty() || threadSection == "-1" || threadSection == "none") return emptyList()

        return threadSection.split('|').mapNotNull { row ->
            if (row.isBlank()) return@mapNotNull null
            val fields = row.split(':')
            // Index 12 (0-based) is threadType: 0 = group, 1 = DM.
            if (fields.size <= THREAD_TYPE_INDEX) return@mapNotNull null

            val id = fields.getOrNull(THREAD_ID_INDEX)?.toLongOrNull() ?: return@mapNotNull null
            if (id <= 0) return@mapNotNull null

            val accountId = fields.getOrNull(ACCOUNT_ID_INDEX)?.toLongOrNull() ?: 0L
            val isDm = fields.getOrNull(THREAD_TYPE_INDEX)?.toIntOrNull() == 1
            val dmUsername = decodeBase64(fields.getOrNull(DM_USERNAME_INDEX))
            val groupTitle = decodeBase64(fields.getOrNull(GROUP_TITLE_INDEX))
            val title = when {
                isDm && dmUsername.isNotBlank() -> dmUsername
                isDm && accountId > 0 -> "Личный чат · $accountId"
                groupTitle.isNotBlank() -> groupTitle
                else -> "Групповой чат #$id"
            }
            val lastMessageAge = fields.getOrNull(LAST_MESSAGE_AGE_INDEX).orEmpty()
            val lastSenderUsername = decodeBase64(fields.getOrNull(LAST_SENDER_USERNAME_INDEX))
            val preview = when {
                lastSenderUsername.isNotBlank() && lastMessageAge.isNotBlank() -> "$lastSenderUsername · $lastMessageAge"
                lastMessageAge.isNotBlank() -> "Последнее сообщение · $lastMessageAge"
                else -> "Нет сообщений"
            }

            GdThread(
                id = id,
                title = title,
                preview = preview,
                accountId = accountId,
                isDm = isDm,
                unreadCount = fields.getOrNull(UNREAD_COUNT_INDEX)?.toIntOrNull() ?: 0,
                memberCount = fields.getOrNull(MEMBER_COUNT_INDEX)?.toIntOrNull() ?: 0,
                status = fields.getOrNull(STATUS_INDEX)?.toIntOrNull() ?: 0,
                lastMessageAge = lastMessageAge,
                rawFields = fields,
                lastSenderId = fields.getOrNull(LAST_SENDER_ID_INDEX)?.toLongOrNull() ?: 0L,
                isMuted = fields.getOrNull(MUTED_INDEX)?.toIntOrNull() == 1,
                isPinned = fields.getOrNull(PINNED_INDEX)?.toIntOrNull() == 1,
            )
        }.distinctBy { it.id }
    }

    /** Parses the first '#' section of getGJThreadMessages.php. */
    fun parseMessages(response: String): List<GdMessage> {
        val messageSection = response.substringBefore('#').trim()
        if (messageSection.isEmpty() || messageSection == "none" || messageSection == "-1") return emptyList()

        return messageSection.split('|').mapNotNull { row ->
            if (row.isBlank()) return@mapNotNull null
            val fields = row.split(':')
            if (fields.size < 5) return@mapNotNull null

            val id = fields[0].toLongOrNull() ?: return@mapNotNull null
            val senderId = fields[1].toLongOrNull() ?: return@mapNotNull null
            if (id <= 0) return@mapNotNull null

            val encodedContent = fields[2]
            val isSystem = senderId == 0L
            val decoded = decodeBase64(encodedContent)
            val text = when {
                fields[4].toIntOrNull() == 1 -> "Сообщение удалено"
                isSystem -> describeSystemMessage(decoded)
                decoded.isNotEmpty() -> decoded
                else -> "[Не удалось декодировать сообщение]"
            }

            GdMessage(
                id = id,
                senderId = senderId,
                text = text,
                timestamp = fields[3].toLongOrNull(),
                deleted = fields[4].toIntOrNull() == 1,
                isSystem = isSystem,
                rawFields = fields,
            )
        }.distinctBy { it.id }.sortedBy { it.id }
    }

    /** Returns the decoded title/body embedded in the server's ##P## error response, if present. */
    fun parseServerError(response: String): String? {
        val marker = "##P##"
        val start = response.indexOf(marker)
        if (start < 0) return null
        val payloadStart = start + marker.length
        val payloadEnd = response.indexOf(marker, payloadStart)
        if (payloadEnd < 0) return null

        val payload = response.substring(payloadStart, payloadEnd)
        val values = payload.split(':').mapNotNull { part ->
            val separator = part.indexOf('=')
            if (separator <= 0) null else part.substring(0, separator) to part.substring(separator + 1)
        }.toMap()
        val title = decodeBase64(values["t"])
        val body = decodeBase64(values["b"])
        return listOf(title, body).filter { it.isNotBlank() }.joinToString("\n")
            .ifBlank { "Сервер вернул структурированную ошибку." }
    }

    /** Parses legacy getGJMessages20.php rows (read-only legacy inbox). */
    fun parseLegacyMessages(response: String): List<GdLegacyMessage> {
        val section = response.substringBefore('#').trim()
        if (section.isBlank() || section == "-1" || section == "none") return emptyList()
        return section.split('|').mapNotNull { row ->
            val values = parseKeyValueObject(row)
            val id = values["1"]?.toLongOrNull()?.takeIf { it > 0L } ?: return@mapNotNull null
            GdLegacyMessage(
                id = id,
                accountId = values["2"]?.toLongOrNull() ?: 0L,
                username = values["6"].orEmpty().ifBlank { "Unknown" },
                subject = decodeBase64(values["4"]),
                age = values["7"].orEmpty(),
                isRead = values["8"] == "1",
                isSent = values["9"] == "1",
            )
        }.distinctBy { it.id }
    }

    /**
     * Legacy message bodies use the cycled XOR key "14251" over the raw
     * Base64-decoded bytes. Decode UTF-8 only after XOR; converting the
     * ciphertext to a String first corrupts non-ASCII bytes.
     */
    fun decodeLegacyMessageBody(encoded: String): String {
        if (encoded.isBlank()) return ""
        val cipherBytes = runCatching { Base64.getDecoder().decode(encoded) }
            .recoverCatching { Base64.getUrlDecoder().decode(encoded) }
            .recoverCatching { Base64.getMimeDecoder().decode(encoded) }
            .getOrNull() ?: return ""
        val key = "14251".toByteArray(Charsets.US_ASCII)
        val plainBytes = ByteArray(cipherBytes.size) { index ->
            (cipherBytes[index].toInt() xor key[index % key.size].toInt()).toByte()
        }
        return String(plainBytes, Charsets.UTF_8)
    }

    /** Parses getGJUserList20.php (type 0 = friends). */
    fun parseFriends(response: String): List<GdFriend> {
        val section = response.substringBefore('#').trim()
        if (section.isBlank() || section == "-1" || section == "-2" || section == "none") return emptyList()
        return section.split('|').mapNotNull { row ->
            val values = parseKeyValueObject(row)
            val accountId = values["16"]?.toLongOrNull() ?: return@mapNotNull null
            val username = values["1"].orEmpty().ifBlank { "Игрок $accountId" }
            GdFriend(
                accountId = accountId,
                username = username,
                userId = values["2"]?.toLongOrNull() ?: 0L,
            )
        }.distinctBy { it.accountId }
    }


    /** Parses getGJUsers20.php: username search returns one key/value user record. */
    fun parseSearchedUser(response: String): GdUserSearch? {
        val row = response.substringBefore('#').trim()
        if (row.isBlank() || row == "-1" || row == "-2" || row == "none") return null
        val values = parseKeyValueObject(row)
        val accountId = values["16"]?.toLongOrNull()?.takeIf { it > 0L } ?: return null
        return GdUserSearch(
            accountId = accountId,
            username = values["1"].orEmpty().ifBlank { "Игрок $accountId" },
            userId = values["2"]?.toLongOrNull() ?: 0L,
        )
    }

    /** Merges privacy and friendship fields returned by getGJUserInfo20.php. */
    fun parseUserInfo(response: String, searched: GdUserSearch): GdUserSearch {
        val row = response.substringBefore('#').trim()
        if (row.isBlank() || row == "-1" || row == "-2" || row == "none") return searched
        val values = parseKeyValueObject(row)
        val returnedAccountId = values["16"]?.toLongOrNull() ?: return searched
        if (returnedAccountId != searched.accountId) return searched
        val privacyLoaded = "18" in values && "19" in values
        return searched.copy(
            friendState = values["31"]?.toIntOrNull() ?: 0,
            friendRequestId = values["32"]?.toLongOrNull() ?: 0L,
            messageState = values["18"]?.toIntOrNull() ?: 0,
            friendRequestPrivacy = values["19"]?.toIntOrNull() ?: 0,
            privacyLoaded = privacyLoaded,
        )
    }

    /** Parses received/sent rows from getGJFriendRequests20.php. */
    fun parseFriendRequests(response: String, sentByMe: Boolean = false): List<GdFriendRequest> {
        val section = response.substringBefore('#').trim()
        if (section.isBlank() || section == "-1" || section == "-2" || section == "none") return emptyList()
        return section.split('|').mapNotNull { row ->
            if (row.isBlank()) return@mapNotNull null
            val values = parseKeyValueObject(row)
            val accountId = values["16"]?.toLongOrNull()?.takeIf { it > 0L } ?: return@mapNotNull null
            val requestId = values["32"]?.toLongOrNull() ?: 0L
            GdFriendRequest(
                accountId = accountId,
                username = values["1"].orEmpty().ifBlank { "Игрок $accountId" },
                requestId = requestId,
                message = decodeBase64(values["35"]),
                age = values["37"].orEmpty(),
                isNew = values["41"]?.toIntOrNull() == 1,
                sentByMe = sentByMe,
            )
        }.distinctBy { it.requestId.takeIf { id -> id > 0L } ?: it.accountId }
    }

    /** Parses getGJThreadInvites.php fixed-position invite objects. */
    fun parseThreadInvites(response: String): List<GdThreadInvite> {
        val section = response.substringBefore('#').trim()
        if (section.isBlank() || section == "-1" || section == "-2" || section == "none") return emptyList()
        return section.split('|').mapNotNull { row ->
            if (row.isBlank()) return@mapNotNull null
            val fields = row.split(':')
            val threadId = fields.getOrNull(0)?.toLongOrNull()?.takeIf { it > 0L } ?: return@mapNotNull null
            val inviterId = fields.getOrNull(1)?.toLongOrNull() ?: 0L
            GdThreadInvite(
                threadId = threadId,
                inviterAccountId = inviterId,
                inviterUsername = decodeBase64(fields.getOrNull(2)).ifBlank { "Игрок $inviterId" },
                title = decodeBase64(fields.getOrNull(3)).ifBlank { "Групповое приглашение" },
                memberCount = fields.getOrNull(4)?.toIntOrNull() ?: 0,
                inviteAge = fields.getOrNull(5).orEmpty(),
                message = decodeBase64(fields.getOrNull(7)),
                description = decodeBase64(fields.getOrNull(8)),
                type = fields.getOrNull(9)?.toIntOrNull() ?: 0,
                ignored = fields.getOrNull(10)?.toIntOrNull() == 1,
                emoteIcon = fields.getOrNull(17).orEmpty(),
                timestamp = fields.getOrNull(18)?.toLongOrNull() ?: 0L,
            )
        }.distinctBy { it.threadId }
    }

    /** Parses getGJThreadMembers.php: members#former-members#pending-invites. */
    fun parseThreadMembers(response: String): GdThreadMembersResult {
        val sections = response.trim().split('#')
        fun parseCurrent(section: String): List<GdThreadMember> {
            if (section.isBlank() || section == "none" || section == "-1") return emptyList()
            return section.split('|').mapNotNull { row ->
                val values = parseKeyValueObject(row)
                val accountId = values["16"]?.toLongOrNull() ?: return@mapNotNull null
                GdThreadMember(
                    accountId = accountId,
                    username = values["1"].orEmpty().ifBlank { "Игрок $accountId" },
                    userId = values["2"]?.toLongOrNull() ?: 0L,
                )
            }.distinctBy { it.accountId }
        }
        fun parseFixed(section: String): List<GdThreadMember> {
            if (section.isBlank() || section == "none" || section == "-1") return emptyList()
            return section.split('|').mapNotNull { row ->
                val fields = row.split(':')
                val accountId = fields.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
                val userId = fields.getOrNull(1)?.toLongOrNull() ?: 0L
                val encodedName = fields.getOrNull(2).orEmpty()
                val name = decodeBase64(encodedName).ifBlank { "Игрок $accountId" }
                GdThreadMember(accountId, name, userId)
            }.distinctBy { it.accountId }
        }
        return GdThreadMembersResult(
            members = parseCurrent(sections.getOrNull(0).orEmpty()),
            formerMembers = parseFixed(sections.getOrNull(1).orEmpty()),
            invites = parseFixed(sections.getOrNull(2).orEmpty()),
            rawResponse = response,
        )
    }

    fun parseLegacyObject(row: String): Map<String, String> = parseKeyValueObject(row)

    private fun parseKeyValueObject(row: String): Map<String, String> {
        val fields = row.split(':')
        val values = linkedMapOf<String, String>()
        var index = 0
        while (index + 1 < fields.size) {
            val key = fields[index]
            if (key.isNotBlank()) values[key] = fields[index + 1]
            index += 2
        }
        return values
    }

    private fun describeSystemMessage(decoded: String): String {
        val fields = decoded.split(',')
        val type = fields.firstOrNull()?.toIntOrNull() ?: return "Системное сообщение"
        val firstUser = fields.getOrNull(2).orEmpty()
        val secondUser = fields.getOrNull(4).orEmpty()
        return when (type) {
            2 -> if (secondUser.isNotBlank()) "$secondUser присоединился к группе" else "Новый участник присоединился к группе"
            3 -> if (firstUser.isNotBlank()) "$firstUser покинул группу" else "Участник покинул группу"
            4 -> if (secondUser.isNotBlank()) "$secondUser исключён из группы" else "Участник исключён из группы"
            5 -> if (secondUser.isNotBlank()) "Владелец группы: $secondUser" else "Переданы права владельца группы"
            6 -> if (secondUser.isNotBlank()) "$secondUser приглашён в группу" else "Отправлено приглашение в группу"
            7 -> "Изменено описание группы"
            8 -> "Изменено название группы"
            9 -> "Начат диалог с советником"
            10 -> "Начат диалог с модератором"
            11 -> "Диалог закрыт"
            else -> "Системное событие · тип $type"
        }
    }

    private const val THREAD_ID_INDEX = 0
    private const val ACCOUNT_ID_INDEX = 1
    private const val DM_USERNAME_INDEX = 2
    private const val GROUP_TITLE_INDEX = 3
    private const val UNREAD_COUNT_INDEX = 4
    private const val LAST_SENDER_ID_INDEX = 5
    private const val LAST_MESSAGE_AGE_INDEX = 6
    private const val MEMBER_COUNT_INDEX = 7
    private const val LAST_SENDER_USERNAME_INDEX = 8
    private const val MUTED_INDEX = 10
    private const val THREAD_TYPE_INDEX = 12
    private const val PINNED_INDEX = 14
    private const val STATUS_INDEX = 25
}
