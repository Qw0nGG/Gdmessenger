package com.gdmessenger.alpha.data

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Shared-key message envelope used only by GD Messenger clients. */
object MessageEncryption {
    const val PREFIX = "gdm1_"
    private const val SHARED_KEY = "127638208"
    private const val IV_LENGTH = 12
    private const val TAG_LENGTH_BITS = 128
    private val random = SecureRandom()
    private val key by lazy {
        // The shared key is intentionally identical in all clients; it is not a per-user secret.
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(("GD-Messenger-shared-key:" + SHARED_KEY).toByteArray(StandardCharsets.UTF_8))
        SecretKeySpec(digest, "AES")
    }

    fun encrypt(plainText: String): String {
        require(plainText.isNotEmpty()) { "Message cannot be empty" }
        val iv = ByteArray(IV_LENGTH).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
        val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(iv + encrypted)
    }

    fun estimatedEncryptedLength(plainText: String): Int {
        if (plainText.isEmpty()) return 0
        val payloadBytes = plainText.toByteArray(StandardCharsets.UTF_8).size + IV_LENGTH + 16
        val base64WithoutPaddingLength = (payloadBytes * 8 + 5) / 6
        return PREFIX.length + base64WithoutPaddingLength
    }

    fun decryptOrNull(value: String): String? {
        if (!value.startsWith(PREFIX)) return null
        return runCatching {
            val payload = Base64.getUrlDecoder().decode(value.removePrefix(PREFIX))
            require(payload.size > IV_LENGTH)
            val iv = payload.copyOfRange(0, IV_LENGTH)
            val encrypted = payload.copyOfRange(IV_LENGTH, payload.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
        }.getOrNull()
    }

    fun decryptOrOriginal(value: String): String =
        if (!value.startsWith(PREFIX)) value else decryptOrNull(value) ?: "[Не удалось расшифровать сообщение]"
}
