package com.gdmessenger.alpha.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

internal enum class GifProvider { GIPHY, KLIPY }

internal data class GifItem(
    val provider: GifProvider,
    val token: String,
    val previewUrl: String,
    val mediaUrl: String,
    val title: String,
)

/** Direct client-side requests; KLIPY media URLs are used exactly as returned by its API. */
internal object GifApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .callTimeout(22, TimeUnit.SECONDS)
        .build()

    suspend fun search(provider: GifProvider, query: String, giphyKey: String, klipyKey: String): List<GifItem> =
        withContext(Dispatchers.IO) {
            when (provider) {
                GifProvider.GIPHY -> searchGiphy(query, giphyKey)
                GifProvider.KLIPY -> searchKlipy(query, klipyKey)
            }
        }

    suspend fun resolve(token: String, giphyKey: String, klipyKey: String): String? = withContext(Dispatchers.IO) {
        when {
            token.startsWith("gp_") && giphyKey.isNotBlank() -> resolveGiphy(token.removePrefix("gp_"), giphyKey)
            token.startsWith("kl_") && klipyKey.isNotBlank() -> resolveKlipy(token.removePrefix("kl_"), klipyKey)
            else -> null
        }
    }

    private fun searchGiphy(query: String, key: String): List<GifItem> {
        require(key.isNotBlank()) { "Добавь GIPHY API key в настройках." }
        val path = if (query.isBlank()) "trending" else "search"
        val url = "https://api.giphy.com/v1/gifs/$path".toHttpUrl().newBuilder()
            .addQueryParameter("api_key", key)
            .addQueryParameter("limit", "24")
            .addQueryParameter("rating", "g")
            .addQueryParameter("bundle", "messaging_non_clips")
            .apply { if (query.isNotBlank()) addQueryParameter("q", query.take(50)) }
            .build()
        val root = getJson(url.toString())
        val data = root.optJSONArray("data") ?: JSONArray()
        return buildList {
            for (i in 0 until data.length()) {
                val item = data.optJSONObject(i) ?: continue
                val id = item.optString("id").takeIf { it.isNotBlank() } ?: continue
                val images = item.optJSONObject("images") ?: continue
                val media = images.optJSONObject("fixed_width")?.optString("url")
                    ?.takeIf { it.startsWith("https://") }
                    ?: images.optJSONObject("original")?.optString("url")?.takeIf { it.startsWith("https://") }
                    ?: continue
                val preview = images.optJSONObject("fixed_width_small")?.optString("url")
                    ?.takeIf { it.startsWith("https://") } ?: media
                add(GifItem(GifProvider.GIPHY, "gp_$id", preview, media, item.optString("title", "GIPHY GIF")))
            }
        }
    }

    private fun searchKlipy(query: String, key: String): List<GifItem> {
        require(key.isNotBlank()) { "Добавь KLIPY app key в настройках." }
        val path = if (query.isBlank()) "trending" else "search"
        val url = "https://api.klipy.com/api/v1/$key/gifs/$path".toHttpUrl().newBuilder()
            .addQueryParameter("page", "1")
            .addQueryParameter("per_page", "24")
            .addQueryParameter("locale", "ru")
            .addQueryParameter("content_filter", "high")
            .addQueryParameter("format_filter", "gif")
            .apply { if (query.isNotBlank()) addQueryParameter("q", query.take(80)) }
            .build()
        val root = getJson(url.toString())
        val items = klipyItems(root)
        val seen = HashSet<String>()
        return buildList {
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val slug = item.optString("slug").takeIf { it.isNotBlank() } ?: continue
                if (!seen.add(slug)) continue
                val media = klipyGifUrl(item, listOf("md", "sm", "hd", "xs")) ?: continue
                val preview = klipyGifUrl(item, listOf("xs", "sm", "md", "hd")) ?: media
                add(GifItem(GifProvider.KLIPY, "kl_$slug", preview, media, item.optString("title", "KLIPY GIF")))
                if (size >= 24) break
            }
        }
    }

    private fun resolveGiphy(id: String, key: String): String? {
        if (!id.matches(Regex("[A-Za-z0-9]+"))) return null
        val url = "https://api.giphy.com/v1/gifs/$id".toHttpUrl().newBuilder()
            .addQueryParameter("api_key", key).build()
        val data = getJson(url.toString()).optJSONObject("data") ?: return null
        return data.optJSONObject("images")?.optJSONObject("fixed_width")?.optString("url")
            ?.takeIf { it.startsWith("https://") }
            ?: data.optJSONObject("images")?.optJSONObject("original")?.optString("url")?.takeIf { it.startsWith("https://") }
    }

    private fun resolveKlipy(slug: String, key: String): String? {
        if (!slug.matches(Regex("[A-Za-z0-9_-]+"))) return null
        val url = "https://api.klipy.com/api/v1/$key/gifs/items".toHttpUrl().newBuilder()
            .addQueryParameter("slugs", slug).build()
        val root = getJson(url.toString())
        val items = klipyItems(root)
        val item = items.optJSONObject(0) ?: return null
        return klipyGifUrl(item, listOf("md", "sm", "hd", "xs"))
    }

    private fun getJson(url: String): JSONObject {
        val request = Request.Builder().url(url).header("Accept", "application/json").build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("GIF API вернул HTTP ${response.code}")
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) throw IOException("GIF API вернул пустой ответ")
            return JSONObject(body)
        }
    }

    private fun klipyItems(root: JSONObject): JSONArray {
        val data = root.optJSONObject("data")
        return data?.optJSONArray("data") ?: root.optJSONArray("data") ?: JSONArray()
    }

    /** KLIPY's response shape is data.data[n].file.{size}.gif.url. */
    private fun klipyGifUrl(item: JSONObject, sizeOrder: List<String>): String? {
        val files = item.optJSONObject("file") ?: return null
        for (size in sizeOrder) {
            val url = files.optJSONObject(size)?.optJSONObject("gif")?.optString("url")
                ?.takeIf { it.startsWith("https://") }
            if (url != null) return url
        }
        return null
    }


}
