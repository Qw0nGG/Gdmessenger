package com.gdmessenger.alpha.data

import java.util.Base64

data class GdBrowserPlayer(
    val accountId: Long, val userId: Long, val username: String,
    val stars: Int = 0, val demons: Int = 0, val diamonds: Int = 0,
    val creatorPoints: Int = 0, val moons: Int = 0, val rank: Int = 0,
    val cube: Int = 0, val ship: Int = 0, val ball: Int = 0, val ufo: Int = 0,
    val wave: Int = 0, val robot: Int = 0, val spider: Int = 0,
    val swing: Int = 0, val jetpack: Int = 0, val color1: Int = 0, val color2: Int = 0,
    val followers: Int = -1, val following: Int = -1, val isFollowing: Boolean = false,
)

data class GdBrowserLevel(
    val id: Long, val name: String, val creator: String, val creatorId: Long,
    val downloads: Long, val likes: Long, val dislikes: Long, val difficulty: String,
    val stars: Int, val length: Int, val description: String,
    val featured: Boolean, val epic: Int, val highDetail: Boolean = false,
    val creatorAccountId: Long = 0L, val hasLowDetailMode: Boolean = false,
    val lowDetailModeEnabled: Boolean = false, val demonType: Int = -1,
    val difficultyCode: Int = 0,
)

data class GdLevelDetail(
    val level: GdBrowserLevel,
    val password: String?,
    val levelString: String,
    val uploaded: String,
    val updated: String,
    val objects: Int,
    val copyable: Boolean? = null,
    val copyPasswordValue: Int? = null,
)

data class GdCopyAccess(val copyable: Boolean?, val password: String?, val encodedValue: Int?)

/** Server key 27: 0 = copying disabled, 1 = free copy, other numeric values = copy password. */
internal fun parseGdCopyAccess(encodedValue: String?): GdCopyAccess {
    val raw = GdProtocol.decodeXorBase64(encodedValue, "26364").trim()
    val code = raw.toIntOrNull()
    return when (code) {
        0 -> GdCopyAccess(copyable = false, password = null, encodedValue = 0)
        1 -> GdCopyAccess(copyable = true, password = null, encodedValue = 1)
        null -> GdCopyAccess(copyable = null, password = null, encodedValue = null)
        else -> GdCopyAccess(copyable = true, password = raw, encodedValue = code)
    }
}

data class GdLevelComment(
    val id: Long, val accountId: Long, val user: String, val text: String,
    val likes: Int, val age: String, val percent: Int = 0,
)

data class GdAccountComment(
    val id: Long, val accountId: Long, val text: String, val likes: Int, val age: String,
)

/** A level comment written by a specific player, returned by getGJCommentHistory.php. */
data class GdPlayerLevelComment(
    val id: Long, val levelId: Long, val text: String, val likes: Int,
    val age: String, val percent: Int = 0,
)

data class GdLevelScore(val username: String, val accountId: Long, val percent: Int, val age: String, val rank: Int = 0)

data class GdLevelList(
    val id: Long, val name: String, val creator: String, val creatorId: Long,
    val description: String, val levelIds: List<Long>, val likes: Int,
    val downloads: Long = 0L, val accountId: Long = 0L,
)

data class GdGameNotification(
    val id: Long,
    val type: Int,
    val emoteIcon: String,
    val title: String,
    val description: String,
    val age: String,
    val isNew: Boolean,
    val hasLevel: Boolean,
    val levelId: Long,
    val accountId: Long,
    val username: String,
)

internal fun gdLevelListSearchType(query: String, sort: Int): Int =
    if (query.isNotBlank()) 0 else sort.coerceIn(1, 4)

internal fun parseGdLevelLists(response: String): List<GdLevelList> {
    val sections = response.split('#')
    val section = sections.firstOrNull().orEmpty().trim()
    if (section.isBlank() || section in setOf("-1", "-2", "none")) return emptyList()
    val creators = mutableMapOf<Long, Pair<String, Long>>()
    sections.getOrNull(1)?.split('|')?.forEach { row ->
        val fields = row.split(':')
        val userId = fields.getOrNull(0)?.toLongOrNull() ?: return@forEach
        creators[userId] = fields.getOrNull(1).orEmpty() to (fields.getOrNull(2)?.toLongOrNull() ?: 0L)
    }
    return section.split('|').mapNotNull { row ->
        val values = parseGdKeyValues(row)
        val id = values["1"]?.toLongOrNull() ?: return@mapNotNull null
        val accountId = values["49"]?.toLongOrNull() ?: 0L
        val name = values["2"].orEmpty().ifBlank { "List $id" }
        val username = values["50"].orEmpty().ifBlank { "Player $accountId" }
        GdLevelList(
            id = id, name = name, creator = username,
            creatorId = creators.entries.firstOrNull { it.value.second == accountId }?.key ?: 0L,
            description = GdProtocol.decodeBase64(values["3"]),
            levelIds = values["51"].orEmpty().split(',').mapNotNull { it.toLongOrNull() },
            likes = values["14"]?.toIntOrNull() ?: 0,
            downloads = values["10"]?.toLongOrNull() ?: 0L,
            accountId = accountId,
        )
    }.distinctBy { it.id }
}

internal fun parseGdNotifications(response: String): List<GdGameNotification> {
    val section = response.substringBefore('#').trim()
    if (section.isBlank() || section in setOf("-1", "-2", "none")) return emptyList()
    return section.split('|').mapNotNull { row ->
        val values = parseGdKeyValues(row)
        val id = values["1"]?.toLongOrNull() ?: return@mapNotNull null
        fun clean(value: String?): String = GdProtocol.decodeBase64(value)
            .replace(Regex("</?c[a-z]*>"), "")
            .replace(Regex("</?[a-z]{1,3}>"), "")
            .trim()
        GdGameNotification(
            id = id,
            type = values["2"]?.toIntOrNull() ?: 0,
            emoteIcon = values["3"].orEmpty(),
            title = clean(values["4"]),
            description = clean(values["5"]),
            age = values["6"].orEmpty(),
            isNew = values["7"] == "1",
            hasLevel = values["8"] == "1",
            levelId = values["9"]?.toLongOrNull() ?: 0L,
            accountId = values["15"]?.toLongOrNull() ?: 0L,
            username = values["16"].orEmpty(),
        )
    }
}

internal fun parseGdKeyValues(row: String): Map<String, String> = row.split(":").chunked(2)
    .filter { it.size == 2 }.associate { it[0] to it[1] }

/** Parses the full self-profile response used to populate the account settings editor. */
internal fun parseGdAccountSettings(response: String, expectedAccountId: Long): GdAccountSettings? {
    val values = parseGdKeyValues(response.substringBefore('#').trim())
    if (values["16"]?.toLongOrNull() != expectedAccountId) return null
    // Every editable field must be present before sending a full update; otherwise an
    // omitted server value could be mistaken for an empty field and accidentally cleared.
    if (listOf("18", "19", "20", "44", "45", "50", "58", "59", "60", "61", "62").any { it !in values }) return null
    return GdAccountSettings(
        messageState = values["18"]?.toIntOrNull() ?: return null,
        friendRequestState = values["19"]?.toIntOrNull() ?: return null,
        commentHistoryState = values["50"]?.toIntOrNull() ?: return null,
        groupInviteState = values["62"]?.toIntOrNull() ?: return null,
        youtube = values["20"].orEmpty(),
        twitter = values["44"].orEmpty(),
        twitch = values["45"].orEmpty(),
        discord = values["58"].orEmpty(),
        instagram = values["59"].orEmpty(),
        tiktok = values["60"].orEmpty(),
        customToken = values["61"].orEmpty(),
    )
}

internal fun parseGdTildeValues(row: String): Map<String, String> = row.split("~").chunked(2)
    .filter { it.size == 2 }.associate { it[0] to it[1] }

internal fun parseGdPlayer(row: String): GdBrowserPlayer? {
    val m = parseGdKeyValues(row)
    val account = m["16"]?.toLongOrNull() ?: return null
    val name = m["1"].orEmpty()
    val iconType = m["14"]?.toIntOrNull() ?: 0
    val displayIcon = m["9"]?.toIntOrNull() ?: 0
    return GdBrowserPlayer(
        accountId = account,
        userId = m["2"]?.toLongOrNull() ?: 0L,
        username = name.ifBlank { "Player $account" },
        stars = m["3"]?.toIntOrNull() ?: 0,
        demons = m["4"]?.toIntOrNull() ?: 0,
        diamonds = m["46"]?.toIntOrNull() ?: 0,
        creatorPoints = m["8"]?.toIntOrNull() ?: 0,
        moons = m["52"]?.toIntOrNull() ?: 0,
        rank = m["30"]?.toIntOrNull() ?: m["6"]?.toIntOrNull() ?: 0,
        cube = m["21"]?.toIntOrNull() ?: if (iconType == 0) displayIcon else 0,
        ship = m["22"]?.toIntOrNull() ?: if (iconType == 1) displayIcon else 0,
        ball = m["23"]?.toIntOrNull() ?: if (iconType == 2) displayIcon else 0,
        ufo = m["24"]?.toIntOrNull() ?: if (iconType == 3) displayIcon else 0,
        wave = m["25"]?.toIntOrNull() ?: if (iconType == 4) displayIcon else 0,
        robot = m["26"]?.toIntOrNull() ?: if (iconType == 5) displayIcon else 0,
        spider = m["43"]?.toIntOrNull() ?: if (iconType == 6) displayIcon else 0,
        swing = m["53"]?.toIntOrNull() ?: if (iconType == 7) displayIcon else 0,
        jetpack = m["54"]?.toIntOrNull() ?: if (iconType == 8) displayIcon else 0,
        color1 = m["10"]?.toIntOrNull() ?: 0,
        color2 = m["11"]?.toIntOrNull() ?: 0,
        followers = m["67"]?.toIntOrNull() ?: -1,
        following = m["68"]?.toIntOrNull() ?: -1,
        isFollowing = m["69"] == "1",
    )
}

private fun demonName(code: Int): String = when (code) {
    3 -> "Easy Demon"; 4 -> "Medium Demon"; 0 -> "Hard Demon"; 5 -> "Insane Demon"; 6 -> "Extreme Demon"; else -> "Demon"
}

internal fun parseGdLevels(response: String): List<GdBrowserLevel> {
    val sections = response.split('#')
    val section = sections.firstOrNull().orEmpty().trim()
    if (section.isBlank() || section in setOf("-1", "-2", "none")) return emptyList()
    val creators = mutableMapOf<Long, Pair<String, Long>>()
    // getGJLevels21 creator records are positional: userID:username:accountID.
    sections.getOrNull(1)?.split('|')?.forEach { row ->
        val fields = row.split(':')
        val userId = fields.getOrNull(0)?.toLongOrNull()
        if (userId != null) creators[userId] = fields.getOrNull(1).orEmpty() to (fields.getOrNull(2)?.toLongOrNull() ?: 0L)
    }
    return section.split('|').mapNotNull { row ->
        val m = parseGdKeyValues(row)
        val id = m["1"]?.toLongOrNull() ?: return@mapNotNull null
        val playerId = m["6"]?.toLongOrNull() ?: 0L
        val demon = m["17"] == "1"
        val diffCode = m["9"]?.toIntOrNull() ?: 0
        val difficulty = when {
            demon -> demonName(m["43"]?.toIntOrNull() ?: -1)
            m["25"] == "1" -> "Auto"
            diffCode == 10 -> "Easy"
            diffCode == 20 -> "Normal"
            diffCode == 30 -> "Hard"
            diffCode == 40 -> "Harder"
            diffCode == 50 -> "Insane"
            else -> "Unrated"
        }
        val epic = m["42"]?.toIntOrNull() ?: 0
        val creatorInfo = creators[playerId]
        GdBrowserLevel(
            id = id, name = m["2"].orEmpty().ifBlank { "Level $id" },
            creator = creatorInfo?.first?.ifBlank { "Player ID $playerId" } ?: "Player ID $playerId",
            creatorId = playerId, downloads = m["10"]?.toLongOrNull() ?: 0L,
            likes = m["14"]?.toLongOrNull() ?: 0L, dislikes = m["16"]?.toLongOrNull() ?: 0L,
            difficulty = difficulty, stars = m["18"]?.toIntOrNull() ?: 0,
            length = m["15"]?.toIntOrNull() ?: 0, description = GdProtocol.decodeBase64(m["3"]),
            featured = (m["19"]?.toIntOrNull() ?: 0) > 0, epic = epic,
            creatorAccountId = creatorInfo?.second ?: 0L, demonType = m["43"]?.toIntOrNull() ?: -1,
            difficultyCode = diffCode,
            // Online search results expose object count (key 45), but not the local-save LDM flags.
            hasLowDetailMode = false,
            lowDetailModeEnabled = false,
            highDetail = (m["45"]?.toIntOrNull() ?: 0) >= 40_000,
        )
    }.distinctBy { it.id }
}

internal fun parseGdComments(response: String): List<GdLevelComment> {
    val section = response.substringBefore('#').trim()
    if (section.isBlank() || section in setOf("-1", "-2", "none")) return emptyList()
    return section.split('|').mapNotNull { item ->
        val split = item.split(':', limit = 2)
        val c = parseGdTildeValues(split[0])
        val user = split.getOrNull(1)?.let(::parseGdTildeValues).orEmpty()
        val text = GdProtocol.decodeBase64(c["2"])
        val id = c["6"]?.toLongOrNull() ?: return@mapNotNull null
        if (text.isBlank()) return@mapNotNull null
        GdLevelComment(
            id = id, accountId = user["16"]?.toLongOrNull() ?: 0L,
            user = user["1"].orEmpty().ifBlank { "Player ${c["3"] ?: "?"}" },
            text = text, likes = c["4"]?.toIntOrNull() ?: 0,
            age = c["9"].orEmpty(), percent = c["10"]?.toIntOrNull() ?: 0,
        )
    }
}

internal fun parseGdAccountComments(response: String): List<GdAccountComment> {
    val section = response.substringBefore('#').trim()
    if (section.isBlank() || section in setOf("-1", "-2", "none")) return emptyList()
    return section.split('|').mapNotNull { item ->
        val c = parseGdTildeValues(item)
        val id = c["6"]?.toLongOrNull() ?: return@mapNotNull null
        val text = GdProtocol.decodeBase64(c["2"])
        if (text.isBlank()) return@mapNotNull null
        // Account comments do not include an author name/account ID; the profile owns these posts.
        GdAccountComment(id, 0L, text, c["4"]?.toIntOrNull() ?: 0, c["9"].orEmpty())
    }
}

/** Parses getGJCommentHistory.php entries. Key 1 is the level ID and key 6 is the comment ID. */
internal fun parseGdPlayerLevelComments(response: String): List<GdPlayerLevelComment> {
    val section = response.substringBefore('#').trim()
    if (section.isBlank() || section in setOf("-1", "-2", "none")) return emptyList()
    return section.split('|').mapNotNull { item ->
        val commentPart = item.substringBefore(':')
        val values = parseGdTildeValues(commentPart)
        val levelId = values["1"]?.toLongOrNull() ?: return@mapNotNull null
        val id = values["6"]?.toLongOrNull() ?: return@mapNotNull null
        val text = GdProtocol.decodeBase64(values["2"])
        if (text.isBlank()) return@mapNotNull null
        GdPlayerLevelComment(
            id = id, levelId = levelId, text = text,
            likes = values["4"]?.toIntOrNull() ?: 0,
            age = values["9"].orEmpty(),
            percent = values["10"]?.toIntOrNull() ?: 0,
        )
    }.distinctBy { it.id }
}
