package com.gdmessenger.alpha.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GdProtocolTest {
    @Test
    fun passwordToGjp2ReturnsFortyCharacterSha1Hex() {
        val result = GdProtocol.passwordToGjp2("test-password")
        assertEquals("1cde2acd69b805c029de693fc50e693cc2385bff", result)
    }

    @Test
    fun base64RoundTrip() {
        val text = "Привет, Geometry Dash! :wave:"
        assertEquals(text, GdProtocol.decodeBase64(GdProtocol.encodeBase64(text)))
        assertEquals(text, GdProtocol.decodeBase64(GdProtocol.encodeUrlSafeBase64(text)))
    }

    @Test
    fun decodesLegacyMessageBodyWithCycledXorBeforeUtf8() {
        val original = "Привет, мир! Legacy message — café, 世界"
        val plainBytes = original.toByteArray(Charsets.UTF_8)
        val key = "14251".toByteArray(Charsets.US_ASCII)
        val encryptedBytes = ByteArray(plainBytes.size) { index ->
            (plainBytes[index].toInt() xor key[index % key.size].toInt()).toByte()
        }
        val encoded = java.util.Base64.getEncoder().encodeToString(encryptedBytes)
        val downloadedFields = GdProtocol.parseLegacyObject("5:$encoded:1:0")

        assertEquals(original, GdProtocol.decodeLegacyMessageBody(downloadedFields["5"].orEmpty()))
    }

    @Test
    fun parsesLoginAccountAndPlayerIds() {
        assertEquals(71L, GdProtocol.parseLoginAccountId("71,16"))
    }

    @Test
    fun rejectsLoginErrorResponse() {
        assertEquals(null, GdProtocol.parseLoginAccountId("-1"))
        assertTrue(GdProtocol.loginErrorMessage("-1").contains("ошибка -1"))
    }

    @Test
    fun parsesActualThreadSectionAndDoesNotTreatPageMetadataAsAThread() {
        val response = """
            49028:0::T2h5ZXM6:0:26068292:8 minutes:3::26068292:0:0:0:0:0:0:0:0:0:0:0:dGVzdHR0dHQ=:globe:1792167374:0:0|
            53803:44153388:QWlBc3Npc3RhbnQ=::0:44153388:12 hours:2:QWlBc3Npc3RhbnQ=:44153388:0:0:1:0:0:1:2:3:0:0:0:::1792174565:0:0#2:0:20:0:60
        """.trimIndent().replace("\n", "")

        val threads = GdProtocol.parseThreads(response)
        assertEquals(2, threads.size)
        assertEquals(49028L, threads[0].id)
        assertFalse(threads[0].isDm)
        assertEquals("Ohyes:", threads[0].title)
        assertEquals(53803L, threads[1].id)
        assertTrue(threads[1].isDm)
        assertEquals("AiAssistant", threads[1].title)
        assertEquals(44153388L, threads[1].accountId)
    }

    @Test
    fun parsesNormalAndSystemThreadMessages() {
        val system = encode("2,14054365,Zalt2,26068292,GMDAntiMatter")
        val response = "589789:0:$system:1792229420:0|589939:26068292:aGk=:1792229483:0#members#former#invites#metadata#0#3,1,10,50"

        val messages = GdProtocol.parseMessages(response)
        assertEquals(2, messages.size)
        assertTrue(messages[0].isSystem)
        assertEquals("GMDAntiMatter присоединился к группе", messages[0].text)
        assertFalse(messages[1].isSystem)
        assertEquals("hi", messages[1].text)
        assertEquals(26068292L, messages[1].senderId)
    }

    @Test
    fun parsesStructuredServerError() {
        val response = "##P##t=R3JvdXAgQ2hhdA==:b=WW91IGFyZSBubyBsb25nZXIgaW4gdGhpcyBncm91cCBjaGF0Lg==##P##-1"
        assertEquals(
            "Group Chat\nYou are no longer in this group chat.",
            GdProtocol.parseServerError(response),
        )
    }


    @Test
    fun parsesFriendsFromUserObjects() {
        val friends = GdProtocol.parseFriends("1:Alice:2:101:16:201|1:Bob:2:102:16:202")
        assertEquals(2, friends.size)
        assertEquals(201L, friends[0].accountId)
        assertEquals("Alice", friends[0].username)
        assertEquals(102L, friends[1].userId)
    }

    @Test
    fun parsesCurrentFormerAndInvitedThreadMembers() {
        val active = "1:Alice:2:101:16:201|1:Bob:2:102:16:202"
        val former = "203:103:RmVsaXg=:15:1:2:3:4:5:6"
        val invited = "204:104:Q2hhcmxpZQ==:201:15:1:2:3:4:5:6:7:8:9:10:11:12"
        val result = GdProtocol.parseThreadMembers("$active#$former#$invited")

        assertEquals(2, result.members.size)
        assertEquals("Alice", result.members[0].username)
        assertEquals("Felix", result.formerMembers.single().username)
        assertEquals(204L, result.invites.single().accountId)
        assertEquals("Charlie", result.invites.single().username)
    }

    @Test
    fun parsesThreadMuteAndPinFlags() {
        val fields = MutableList(26) { "0" }
        fields[0] = "90001"
        fields[1] = "0"
        fields[3] = GdProtocol.encodeBase64("Pinned group")
        fields[4] = "3"
        fields[6] = "5 minutes"
        fields[7] = "4"
        fields[10] = "1"
        fields[12] = "0"
        fields[14] = "1"
        fields[25] = "0"

        val thread = GdProtocol.parseThreads(fields.joinToString(":" )).single()
        assertTrue(thread.isMuted)
        assertTrue(thread.isPinned)
        assertEquals(3, thread.unreadCount)
        assertEquals("Pinned group", thread.title)
    }

    @Test
    fun parsesUserSearchAndFriendRequestMetadata() {
        // getGJUsers20 returns identity fields; privacy is fetched separately.
        val searched = "1:PlayerName:2:12345:16:999"
        val user = GdProtocol.parseSearchedUser(searched)
        assertEquals(999L, user?.accountId)
        assertEquals("PlayerName", user?.username)
        assertEquals(false, user?.privacyLoaded)

        val profile = "1:PlayerName:2:12345:18:1:19:0:31:3:32:7654:16:999"
        val withPrivacy = GdProtocol.parseUserInfo(profile, user!!)
        assertEquals(3, withPrivacy.friendState)
        assertEquals(7654L, withPrivacy.friendRequestId)
        assertEquals(1, withPrivacy.messageState)
        assertEquals(0, withPrivacy.friendRequestPrivacy)
        assertEquals(true, withPrivacy.privacyLoaded)

        val request = "1:Friend:2:123:16:888:32:456:35:aGVsbG8=:41:1:37:2 days"
        val parsed = GdProtocol.parseFriendRequests(request).single()
        assertEquals(888L, parsed.accountId)
        assertEquals(456L, parsed.requestId)
        assertEquals("hello", parsed.message)
        assertTrue(parsed.isNew)
    }

    @Test
    fun parsesThreadInvites() {
        val row = listOf(
            "77", "1234", GdProtocol.encodeBase64("Inviter"), GdProtocol.encodeBase64("Group"),
            "5", "1 hour", "2 minutes", GdProtocol.encodeBase64("Come in"),
            GdProtocol.encodeBase64("Description"), "0", "0", "41", "2", "13", "0", "2", "0",
            "wave", "1792278851",
        ).joinToString(":")
        val invite = GdProtocol.parseThreadInvites(row).single()
        assertEquals(77L, invite.threadId)
        assertEquals("Inviter", invite.inviterUsername)
        assertEquals("Group", invite.title)
        assertEquals("Come in", invite.message)
        assertEquals("Description", invite.description)
        assertEquals("wave", invite.emoteIcon)
    }

    private fun encode(value: String): String = GdProtocol.encodeBase64(value)
}
