package com.gdmessenger.alpha.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageEncryptionTest {
    @Test
    fun encryptedMessagesRoundTrip() {
        listOf("hello", "Привет, мир!", "gp_AbC123 kl_funny-cat").forEach { original ->
            val encrypted = MessageEncryption.encrypt(original)
            assertTrue(encrypted.startsWith(MessageEncryption.PREFIX))
            assertEquals(original, MessageEncryption.decryptOrNull(encrypted))
        }
    }

    @Test
    fun encryptionUsesFreshNonce() {
        val first = MessageEncryption.encrypt("same message")
        val second = MessageEncryption.encrypt("same message")
        assertNotEquals(first, second)
    }

    @Test
    fun invalidCiphertextIsNotReturnedAsPlainText() {
        assertNull(MessageEncryption.decryptOrNull("gdm1_invalid"))
        assertEquals("plain text", MessageEncryption.decryptOrOriginal("plain text"))
    }

    @Test
    fun estimatedPayloadLengthMatchesActualLength() {
        assertEquals(0, MessageEncryption.estimatedEncryptedLength(""))
        val samples = listOf("abc", "кириллица", "a".repeat(330))
        samples.forEach { sample ->
            assertEquals(MessageEncryption.encrypt(sample).length, MessageEncryption.estimatedEncryptedLength(sample))
        }
    }
}
