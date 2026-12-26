package com.gdmessenger.alpha.data

data class AccountSession(
    val accountId: Long,
    val username: String,
    /** GJP2 is a password-derived credential. Persist it only through SessionStore. */
    val gjp2: String,
    val udid: String,
    val uuid: Int,
)

data class GdThread(
    val id: Long,
    val title: String,
    val preview: String,
    val accountId: Long,
    val isDm: Boolean,
    val unreadCount: Int,
    val memberCount: Int,
    val status: Int,
    val lastMessageAge: String,
    val rawFields: List<String> = emptyList(),
    val lastSenderId: Long = 0L,
    val isMuted: Boolean = false,
    val isPinned: Boolean = false,
) {
    val isRemoved: Boolean get() = status == 8
}

data class GdMessage(
    val id: Long,
    val senderId: Long,
    val text: String,
    val timestamp: Long?,
    val deleted: Boolean,
    val isSystem: Boolean,
    val rawFields: List<String> = emptyList(),
)

data class ThreadFetchResult(
    val threads: List<GdThread>,
    val rawResponse: String,
)

data class MessageFetchResult(
    val messages: List<GdMessage>,
    val rawResponse: String,
)

class GdApiException(message: String, val serverResponse: String? = null) : Exception(message)

data class GdThreadMember(
    val accountId: Long,
    val username: String,
    val userId: Long = 0L,
)

data class GdThreadMembersResult(
    val members: List<GdThreadMember>,
    val formerMembers: List<GdThreadMember>,
    val invites: List<GdThreadMember>,
    val rawResponse: String,
)

data class GdFriend(
    val accountId: Long,
    val username: String,
    val userId: Long = 0L,
)

data class GdUserSearch(
    val accountId: Long,
    val username: String,
    val userId: Long = 0L,
    /** 0/empty = not friends, 1 = friends, 3 = request sent, 4 = request received. */
    val friendState: Int = 0,
    val friendRequestId: Long = 0L,
    val messageState: Int = 0,
    /** 0 = everyone, 1 = nobody, 2 = everyone (message can be attached). */
    val friendRequestPrivacy: Int = 0,
    /** True only when getGJUserInfo20 supplied the privacy fields. */
    val privacyLoaded: Boolean = false,
)

data class GdFriendRequest(
    val accountId: Long,
    val username: String,
    val requestId: Long,
    val message: String = "",
    val age: String = "",
    val isNew: Boolean = false,
    val sentByMe: Boolean = false,
)

data class GdThreadInvite(
    val threadId: Long,
    val inviterAccountId: Long,
    val inviterUsername: String,
    val title: String,
    val memberCount: Int,
    val inviteAge: String,
    val message: String,
    val description: String,
    val type: Int,
    val ignored: Boolean,
    val emoteIcon: String,
    val timestamp: Long,
) {
    val isMessageRequest: Boolean get() = type == 1
}


data class GdLegacyMessage(
    val id: Long,
    val accountId: Long,
    val username: String,
    val subject: String,
    val age: String,
    val isRead: Boolean,
    val isSent: Boolean,
)

/** Geometry Dash account privacy and profile-link settings (getGJUserInfo20/updateGJAccSettings20). */
data class GdAccountSettings(
    val messageState: Int = 1,
    val friendRequestState: Int = 0,
    val commentHistoryState: Int = 0,
    val groupInviteState: Int = 1,
    val youtube: String = "",
    val twitter: String = "",
    val twitch: String = "",
    val instagram: String = "",
    val tiktok: String = "",
    val discord: String = "",
    val customToken: String = "",
)
