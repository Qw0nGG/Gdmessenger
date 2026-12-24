package com.gdmessenger.alpha

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Geometry Dash 2.2091 EmoteDef entries; hidden aliases are kept for rendering received tokens. */
internal data class GdEmoteDef(
    val name: String,
    val spriteId: Int,
    val category: String,
    val hidden: Boolean,
    val flipX: Boolean,
    val tintRgb: Int,
)

internal val GdEmoteDefinitions: List<GdEmoteDef> = listOf(
    GdEmoteDef("easy", 53, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("normal", 54, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("hard", 55, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("harder", 56, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("insane", 57, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("easydemon", 58, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("mediumdemon", 59, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("harddemon", 60, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("insanedemon", 61, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("extremedemon", 62, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("auto", 63, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("keydemon", 205, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("featured", 227, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("epic", 228, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("legendary", 229, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("mythic", 230, "Rating", false, false, 0xFFFFFF),
    GdEmoteDef("slightsmile", 239, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sad", 240, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sus", 241, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("yay", 242, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("laugh", 243, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("grin", 327, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("beam", 328, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("joy", 244, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("starstruck", 245, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("hyped", 246, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("wink", 247, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("dead", 248, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("stare", 249, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("blank", 250, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("think", 251, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("blush", 252, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("puppyeyes", 253, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("teary", 331, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("love", 254, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("adore", 339, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("party", 255, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("plead", 256, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("smirk", 257, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("smug", 258, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("relieved", 259, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("cubeface", 260, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("grr", 261, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("evil", 329, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("ninja", 262, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("annoyed", 263, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("gasp", 264, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("tongue", 265, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sniff", 330, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("cry", 332, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sob", 266, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("bawl", 267, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("cool", 268, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("thug", 269, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("dizzy", 270, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sweat", 271, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("phew", 272, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("yikes", 273, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("shocked", 274, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("wow", 275, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sick", 276, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("gross", 277, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("ill", 278, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("puke", 279, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("shadow", 280, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sun", 281, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("facepalm", 282, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("hide", 283, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("salute", 284, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("clown", 285, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sadclown", 286, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("shrug", 287, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sleepy", 288, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("tired", 289, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("snore", 290, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("monocle", 291, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sir", 292, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("angel", 293, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("devil", 294, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("confused", 295, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("doubt", 296, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("zip", 297, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("eyeroll", 348, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("judge", 349, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("yum", 350, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("hug", 351, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("mindblown", 358, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("nerd", 359, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("sceptical", 360, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("pensive", 361, "Faces", false, false, 0xFFFFFF),
    GdEmoteDef("wave", 299, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("clap", 300, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("pray", 301, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("handshake", 302, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("flex", 303, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("fist", 304, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("ok", 305, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("peace", 306, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("pointleft", 307, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("pointright", 307, "Hands", false, true, 0xFFFFFF),
    GdEmoteDef("thumbsup", 48, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("thumbsdown", 49, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("fingerscrossed", 347, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("raisedhands", 352, "Hands", false, false, 0xFFFFFF),
    GdEmoteDef("heartbubble", 231, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("rate", 232, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("gg", 233, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("go", 234, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("ez", 235, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("98", 236, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("swear", 237, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("huh", 238, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("dots", 219, "Bubbles", false, false, 0xFFFFFF),
    GdEmoteDef("cube", 213, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("spike", 214, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("save", 216, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("checkpoint", 217, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("quest", 218, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("fireskull", 220, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("brick", 221, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("trophy", 222, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("chest", 223, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("bluechest", 224, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("demonchest", 225, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("royal", 226, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("crown", 313, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("coin", 311, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("silvercoin", 312, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("key", 314, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("bomb", 315, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("skullbomb", 316, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("eyes", 298, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("smiley", 23, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("meh", 24, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("ghost", 152, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("skull", 215, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("deathmarker", 326, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("wraith", 340, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("beast1", 341, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("beast2", 342, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("beast3", 343, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("beast4", 344, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("beast5", 345, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("poop", 308, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("popcorn", 309, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("moyai", 310, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("flag", 333, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("house", 334, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("globe", 335, "Other", false, false, 0xFFFFFF),
    GdEmoteDef("check", 50, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("cross", 193, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("star", 47, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("diamond", 51, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("orb", 195, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("heart", 355, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("favorite", 199, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("exclaim", 10, "Symbols", false, false, 0xFF3232),
    GdEmoteDef("question", 11, "Symbols", false, false, 0xFF3232),
    GdEmoteDef("arrowright", 12, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("arrowleft", 12, "Symbols", false, true, 0xFFFFFF),
    GdEmoteDef("chart", 336, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("chartup", 337, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("chartdown", 338, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("download", 201, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("mail", 207, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("moon", 208, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("clock", 197, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("lock", 194, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("tools", 196, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("gear", 200, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("music", 202, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("ban", 203, "Symbols", false, false, 0xFF3232),
    GdEmoteDef("bolt", 151, "Symbols", false, false, 0xFFDC41),
    GdEmoteDef("snow", 14, "Symbols", false, false, 0xA0E1FF),
    GdEmoteDef("bell", 346, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("sparkles", 353, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("hundred", 354, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("brokenheart", 356, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("pinkheart", 357, "Symbols", false, false, 0xFFFFFF),
    GdEmoteDef("redblock", 317, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("goldblock", 318, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("greenblock", 319, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("pinkblock", 320, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("orangeblock", 321, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("blueblock", 322, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("bluehuh", 323, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("blob", 324, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("mystery", 325, "Blocks", false, false, 0xFFFFFF),
    GdEmoteDef("like", 48, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("dislike", 49, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("yes", 50, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("no", 193, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("happy", 242, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("angry", 261, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("rage", 57, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("fire", 228, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("lol", 244, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("pls", 256, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("zzz", 290, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("bruh", 310, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("usercoin", 312, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("nuke", 316, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("slight_smile", 239, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("grinning", 327, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("smile", 327, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("laughing", 243, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("thinking", 251, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("rolling_eyes", 348, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("crossed_fingers", 347, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("raised_hands", 352, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("exploding_head", 358, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("nerd_face", 359, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("broken_heart", 356, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("pink_heart", 357, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("hugging", 351, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("100", 354, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("skeptical", 360, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("favourite", 199, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("heart_eyes", 254, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("pleading_face", 256, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("unamused", 263, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("open_mouth", 264, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("astonished", 275, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("scream", 274, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("sweat_smile", 272, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("sleeping", 290, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("tired_face", 289, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("innocent", 293, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("smiling_imp", 294, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("sunglasses", 268, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("partying_face", 255, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("tada", 255, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("star_struck", 245, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("zipper_mouth", 297, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("neutral_face", 250, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("muscle", 303, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("ok_hand", 305, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("point", 307, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("point_left", 307, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("point_right", 307, "Blocks", true, true, 0xFFFFFF),
    GdEmoteDef("arrow", 12, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("arrow_right", 12, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("arrow_left", 12, "Blocks", true, true, 0xFFFFFF),
    GdEmoteDef("x", 193, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("gem", 51, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("exclamation", 10, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("zap", 151, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("snowflake", 14, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("musical_note", 202, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("crescent_moon", 208, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("envelope", 207, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("floppy_disk", 216, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("bricks", 221, "Blocks", true, false, 0xFFFFFF),
    GdEmoteDef("checkered_flag", 333, "Blocks", true, false, 0xFFFFFF),
)

internal val GdEmotesByName: Map<String, GdEmoteDef> = GdEmoteDefinitions.associateBy { it.name }
internal val GdEmotePickerItems: List<GdEmoteDef> = GdEmoteDefinitions.filter { !it.hidden }
internal val GdEmoteCategories: List<String> = listOf("Rating", "Faces", "Hands", "Bubbles", "Other", "Symbols", "Blocks")
internal const val GD_MAX_MESSAGE_EMOTES = 10
private val GdEmoteTokenPattern = Regex(":([A-Za-z0-9_]+):")

internal fun countGdEmoteTokens(text: String): Int =
    GdEmoteTokenPattern.findAll(text).count { match -> GdEmotesByName.containsKey(match.groupValues[1].lowercase()) }

private fun emoteTint(rgb: Int): ColorFilter? =
    if (rgb == 0xFFFFFF) null else ColorFilter.tint(Color(0xFF000000L or rgb.toLong()), BlendMode.Modulate)

@Composable
internal fun GdEmoteIcon(
    emote: GdEmoteDef,
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 28.dp,
) {
    val context = LocalContext.current
    val resourceId = remember(emote.spriteId, context) {
        context.resources.getIdentifier("emote_${emote.spriteId}", "drawable", context.packageName)
    }
    if (resourceId != 0) {
        Image(
            painter = painterResource(resourceId),
            contentDescription = emote.name,
            contentScale = ContentScale.Fit,
            colorFilter = emoteTint(emote.tintRgb),
            modifier = modifier.size(iconSize).graphicsLayer { scaleX = if (emote.flipX) -1f else 1f },
        )
    } else {
        Box(modifier.size(iconSize), contentAlignment = Alignment.Center) {
            Text("?", color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun GdMessageText(value: String) {
    val context = LocalContext.current
    val displayParts = remember(value, context) {
        val inline = linkedMapOf<String, InlineTextContent>()
        val annotated = buildAnnotatedString {
            var cursor = 0
            var sequence = 0
            for (match in GdEmoteTokenPattern.findAll(value)) {
                val emote = GdEmotesByName[match.groupValues[1].lowercase()] ?: continue
                val resourceId = context.resources.getIdentifier("emote_${emote.spriteId}", "drawable", context.packageName)
                if (resourceId == 0) continue
                append(value.substring(cursor, match.range.first))
                val key = "gd_emote_${sequence++}"
                appendInlineContent(key, match.value)
                inline[key] = InlineTextContent(
                    Placeholder(18.sp, 18.sp, PlaceholderVerticalAlign.Center),
                ) {
                    Image(
                        painter = painterResource(resourceId),
                        contentDescription = emote.name,
                        contentScale = ContentScale.Fit,
                        colorFilter = emoteTint(emote.tintRgb),
                        modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = if (emote.flipX) -1f else 1f },
                    )
                }
                cursor = match.range.last + 1
            }
            append(value.substring(cursor))
        }
        annotated to inline
    }
    Text(displayParts.first, inlineContent = displayParts.second, fontSize = 15.sp)
}

@Composable
internal fun GdEmotePickerDialog(
    currentCount: Int,
    onPick: (GdEmoteDef) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Emotes Geometry Dash",
    helperText: String? = null,
) {
    var selectedCategory by remember { mutableStateOf("Rating") }
    var query by remember { mutableStateOf("") }
    val shownEmotes = remember(selectedCategory, query) {
        GdEmotePickerItems.filter { emote ->
            (query.isNotBlank() || emote.category == selectedCategory) &&
                (query.isBlank() || emote.name.contains(query.trim(), ignoreCase = true))
        }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.86f),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF1A2330),
        ) {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 18.sp)
                        Text(helperText ?: tr("Встроенные токены · ${currentCount}/$GD_MAX_MESSAGE_EMOTES", "Built-in tokens · ${currentCount}/$GD_MAX_MESSAGE_EMOTES"), color = Color(0xFF9BAABD), fontSize = 11.sp)
                    }
                    TextButton(onClick = onDismiss) { Text(tr("Закрыть", "Close")) }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(tr("Найти emote…", "Search emotes…")) },
                )
                Spacer(Modifier.height(6.dp))
                if (query.isBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        GdEmoteCategories.forEach { category ->
                            TextButton(onClick = { selectedCategory = category }) {
                                Text(
                                    when (category) {
                                        "Rating" -> tr("Рейтинг", "Rating")
                                        "Faces" -> tr("Лица", "Faces")
                                        "Hands" -> tr("Жесты", "Hands")
                                        "Bubbles" -> tr("Облачка", "Bubbles")
                                        "Other" -> tr("Другое", "Other")
                                        "Symbols" -> tr("Символы", "Symbols")
                                        "Blocks" -> tr("Блоки", "Blocks")
                                        else -> category
                                    }, color = if (selectedCategory == category) Color(0xFF42D7F5) else Color(0xFFB4C0CE), fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    Text(tr("Результаты поиска по всем категориям", "Search results across all categories"), color = Color(0xFF9BAABD), fontSize = 10.sp, modifier = Modifier.padding(vertical = 5.dp))
                }
                if (shownEmotes.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(tr("Ничего не найдено", "No results found"), color = Color(0xFF9BAABD), fontSize = 13.sp)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(shownEmotes, key = { it.name }) { emote ->
                            Column(
                                modifier = Modifier.fillMaxWidth()
                                    .background(Color(0xFF263444), RoundedCornerShape(10.dp))
                                    .clickable(enabled = currentCount < GD_MAX_MESSAGE_EMOTES) { onPick(emote) }
                                    .padding(vertical = 7.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                GdEmoteIcon(emote, iconSize = 30.dp)
                                Spacer(Modifier.height(3.dp))
                                Text(":" + emote.name + ":", color = Color(0xFFDCE6F0), fontSize = 8.sp, maxLines = 1)
                            }
                        }
                    }
                }
                Text(
                    helperText ?: if (currentCount >= GD_MAX_MESSAGE_EMOTES) tr("Лимит Geometry Dash достигнут: 10 emotes.", "Geometry Dash limit reached: 10 emotes.") else tr("Нажатие вставляет :token: в черновик. Можно выбрать несколько.", "Tap an emote to insert its :token: into the draft. You can choose multiple emotes."),
                    color = if (currentCount >= GD_MAX_MESSAGE_EMOTES) Color(0xFFFFA0A0) else Color(0xFF9BAABD),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
        }
    }
}
