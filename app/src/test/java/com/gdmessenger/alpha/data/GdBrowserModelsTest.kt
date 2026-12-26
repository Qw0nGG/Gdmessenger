package com.gdmessenger.alpha.data

import org.junit.Assert.*
import org.junit.Test
import java.util.Base64

class GdBrowserModelsTest {
    @Test fun parsesLevelFieldsAndCreatorIds() {
        val row = "1:6508283:2:ReTraY:3:VGhhbmtzIGZvciBwbGF5aW5nIEdlb21ldHJ5IERhc2g=:5:3:6:4993756:8:10:9:10:10:39431612:12:0:13:21:14:4125578:17::43:3:25::18:2:19:7730:42:0:45:20000:15:3:30:0:31:0:28:5 years:29:1 year:35:557117:36:0:37:3:38:1:39:2:46:7729:47:13773:40:0:27:AwMABAYDBw=="
        val level = parseGdLevels("$row#4993756:ReTraY:8927557#").single()
        assertEquals(6508283L, level.id)
        assertEquals("ReTraY", level.creator)
        assertEquals(4993756L, level.creatorId)
        assertEquals(8927557L, level.creatorAccountId)
        assertEquals(39431612L, level.downloads)
        assertEquals(4125578L, level.likes)
        assertEquals("Easy", level.difficulty)
    }

    @Test fun parsesProfileAndLevelCommentAuthor() {
        val player = "1:Rifct:2:81183402:13:132:17:1921:10:17:11:12:51:105:3:23843:52:1607:46:36431:4:502:8:66:18:0:19:0:50:0:20:Rifct:21:334:22:129:23:67:24:148:25:62:26:40:28:1:43:38:48:1:53:25:54:1:30:6481:16:8927557:31::44:Rifct:45:RifctGD:59:RifctGD:60::58:Rifct:61:balls:49:0:55:...:56:...:57:...:29:1"
        val profile = parseGdPlayer(player)!!
        assertEquals("Rifct", profile.username)
        assertEquals(81183402L, profile.userId)
        assertEquals(8927557L, profile.accountId)
        assertEquals(6481, profile.rank)

        val comment = "2~R0QgRG9jcyBhcmUgZXBpYw==~3~84696119~4~7~7~0~10~35~9~2 seconds~6~12872819:1~TheWylieMaster~9~1~10~4~11~16~51~38~14~3~15~2~16~9276649"
        val parsed = parseGdComments(comment).single()
        assertEquals(12872819L, parsed.id)
        assertEquals("TheWylieMaster", parsed.user)
        assertEquals(7, parsed.likes)
        assertEquals(35, parsed.percent)
        assertEquals(9276649L, parsed.accountId)
    }

    @Test fun parsesNativeGameNotificationsWithSpriteNameAndText() {
        val response = "1:238895:2:15:3:star:4:UmF0ZWQh:5:PGNnPjFNYWRKYWNrMTwvYz4ncyBsZXZlbCA8Y3k-U0hVU0g8L2M-IGlzIG5vdyA8Y3M-UmF0ZWQ8L2M-IQ==:6:1 week:7:1:8:1:9:149626560:10::11:0:12:0:13:0:14:0:15:14452988:16:1MadJack1#2:0:10"
        val notification = parseGdNotifications(response).single()
        assertEquals(238895L, notification.id)
        assertEquals(15, notification.type)
        assertEquals("star", notification.emoteIcon)
        assertEquals("Rated!", notification.title)
        assertEquals("1MadJack1's level SHUSH is now Rated!", notification.description)
        assertTrue(notification.isNew)
        assertTrue(notification.hasLevel)
        assertEquals(149626560L, notification.levelId)
        assertEquals(14452988L, notification.accountId)
        assertEquals("1MadJack1", notification.username)
    }

    @Test fun parsesPlayerLevelCommentHistoryUsingPlayerIdAndLevelId() {
        val row = "2~SGVsbG8gOk5pa286~1~6508283~3~81183402~4~23~10~87~9~2 weeks~6~123456789:1~Rifct~9~1~10~4~11~16~51~38~14~3~15~2~16~8927557"
        val parsed = parseGdPlayerLevelComments("$row#20:0:20")
        assertEquals(1, parsed.size)
        assertEquals(123456789L, parsed.single().id)
        assertEquals(6508283L, parsed.single().levelId)
        assertEquals("Hello :Niko:", parsed.single().text)
        assertEquals(23, parsed.single().likes)
        assertEquals(87, parsed.single().percent)
        assertEquals("2 weeks", parsed.single().age)
    }

    @Test fun parsesCurrentAccountPrivacyAndSocialSettings() {
        val row = "1:Niko:2:12345:16:98765:18:1:19:2:20:UC123:44:qwonc:45:qwoncct:50:1:58:qwonc:59:qwonc_ig:60:qwonc_tt:61:ARC-455046199:62:2"
        val settings = parseGdAccountSettings(row, 98765L)!!
        assertEquals(1, settings.messageState)
        assertEquals(2, settings.friendRequestState)
        assertEquals(1, settings.commentHistoryState)
        assertEquals(2, settings.groupInviteState)
        assertEquals("UC123", settings.youtube)
        assertEquals("qwonc", settings.twitter)
        assertEquals("qwoncct", settings.twitch)
        assertEquals("qwonc", settings.discord)
        assertEquals("qwonc_ig", settings.instagram)
        assertEquals("qwonc_tt", settings.tiktok)
        assertEquals("ARC-455046199", settings.customToken)
    }

    @Test fun refusesAccountSettingsResponseWithoutRequiredPrivacyFields() {
        assertNull(parseGdAccountSettings("1:Niko:16:98765:18:1:19:2", 98765L))
        assertNull(parseGdAccountSettings("1:Niko:16:98765:18:1:19:2:50:1:62:2", 123L))
    }

    @Test fun resolvesGlobalLevelListSearchTypes() {
        assertEquals(0, gdLevelListSearchType("my list", 2))
        assertEquals(0, gdLevelListSearchType("  my list  ", 4))
        assertEquals(1, gdLevelListSearchType("", 1))
        assertEquals(2, gdLevelListSearchType("", 2))
        assertEquals(3, gdLevelListSearchType("", 3))
        assertEquals(4, gdLevelListSearchType("", 4))
        assertEquals(4, gdLevelListSearchType("", 99))
    }

    @Test fun parsesServerLevelListsAndAuthorIds() {
        val row = "1:4788:2:Progression Level 1:3:R0QgQmVnaW5uZXJzIExpc3QgbGV2ZWwgMSE=:5:5:49:6061424:50:tricipital:10:1451689:7:1:14:61715:19:1:51:90752263,59760047,88982532:55:20:56:5"
        val parsed = parseGdLevelLists("$row#15479163:tricipital:6061424#9999:0:10#f5da5823d94bbe7208dd83a30ff427c7d88fdb99").single()
        assertEquals(4788L, parsed.id)
        assertEquals("Progression Level 1", parsed.name)
        assertEquals("tricipital", parsed.creator)
        assertEquals(15479163L, parsed.creatorId)
        assertEquals(6061424L, parsed.accountId)
        assertEquals(1451689L, parsed.downloads)
        assertEquals(61715, parsed.likes)
        assertEquals(listOf(90752263L, 59760047L, 88982532L), parsed.levelIds)
    }

    @Test fun parsesCopyAccessFlags() {
        fun encrypt(value: String): String {
            val key = "26364"
            val xored = ByteArray(value.length) { i -> (value[i].code xor key[i % key.length].code).toByte() }
            return Base64.getEncoder().encodeToString(xored)
        }
        assertEquals(false, parseGdCopyAccess(encrypt("0")).copyable)
        assertEquals(true, parseGdCopyAccess(encrypt("1")).copyable)
        assertEquals(null, parseGdCopyAccess(encrypt("0")).password)
        assertEquals("1234", parseGdCopyAccess(encrypt("1234")).password)
    }
}
