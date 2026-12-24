package com.gdmessenger.alpha.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores the active Geometry Dash session encrypted with an AES-GCM key held by Android Keystore.
 * The password itself is never persisted; only the derived GJP2 credential is stored.
 */
class SessionStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun save(session: AccountSession) {
        val json = JSONObject()
            .put("accountId", session.accountId)
            .put("username", session.username)
            .put("gjp2", session.gjp2)
            .put("udid", session.udid)
            .put("uuid", session.uuid)
            .toString()
            .toByteArray(StandardCharsets.UTF_8)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(json)
        val payload = ByteArray(cipher.iv.size + encrypted.size)
        System.arraycopy(cipher.iv, 0, payload, 0, cipher.iv.size)
        System.arraycopy(encrypted, 0, payload, cipher.iv.size, encrypted.size)

        check(preferences.edit().putString(PAYLOAD_KEY, Base64.encodeToString(payload, Base64.NO_WRAP)).commit()) {
            "Не удалось сохранить зашифрованную сессию."
        }
    }

    @Synchronized
    fun load(): AccountSession? {
        val encoded = preferences.getString(PAYLOAD_KEY, null) ?: return null
        return try {
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            require(payload.size > GCM_IV_LENGTH) { "Повреждённая сессия." }
            val iv = payload.copyOfRange(0, GCM_IV_LENGTH)
            val ciphertext = payload.copyOfRange(GCM_IV_LENGTH, payload.size)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            val json = JSONObject(String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8))

            AccountSession(
                accountId = json.getLong("accountId"),
                username = json.getString("username"),
                gjp2 = json.getString("gjp2"),
                udid = json.getString("udid"),
                uuid = json.getInt("uuid"),
            ).takeIf { it.accountId > 0 && it.username.isNotBlank() && it.gjp2.isNotBlank() }
                ?: throw IllegalStateException("Сохранённая сессия неполная.")
        } catch (_: Exception) {
            // A corrupted payload or a missing/invalidated Keystore key must not block startup.
            clear()
            null
        }
    }

    @Synchronized
    fun clear() {
        preferences.edit().remove(PAYLOAD_KEY).commit()
        runCatching {
            val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val PREFERENCES_NAME = "gd_messenger_session"
        const val PAYLOAD_KEY = "encrypted_session_v1"
        const val KEY_ALIAS = "gd_messenger_session_aes_gcm"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_LENGTH = 12
        const val GCM_TAG_LENGTH_BITS = 128
    }
}
