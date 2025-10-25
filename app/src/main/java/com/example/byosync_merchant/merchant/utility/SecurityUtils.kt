package com.example.byosync_merchant.merchant.utility

import com.example.byosync_merchant.common.logging.AppLogger
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

object SecurityUtils {

    private const val PASSWORD = "ByoSyncPayWithFace"
    private const val SALT = "ByoSync"
    private const val TAG = "SecurityUtils"

    private fun generateKey(): SecretKeySpec {
        return try {
            val start = System.currentTimeMillis()
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val spec = PBEKeySpec(PASSWORD.toCharArray(), SALT.toByteArray(), 65536, 256)
            val tmp = factory.generateSecret(spec)
            val key = SecretKeySpec(tmp.encoded, "AES")
            val time = System.currentTimeMillis() - start
            AppLogger.i(TAG, "[CRYPTO] AES key generated | algo=PBKDF2WithHmacSHA256 | timeTaken=${time}ms")
            key
        } catch (e: Exception) {
            AppLogger.e(TAG, "[CRYPTO] Failed to generate AES key", e)
            throw e
        }
    }

    fun encrypt(plainText: String): String {
        val start = System.currentTimeMillis()
        return try {
            val key = generateKey()
            val iv = ByteArray(16).apply { Random.nextBytes(this) }
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))
            val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val ivHex = iv.joinToString("") { "%02x".format(it) }
            val dataHex = encrypted.joinToString("") { "%02x".format(it) }

            val result = "$ivHex:$dataHex"
            val time = System.currentTimeMillis() - start

            AppLogger.i(TAG, "[CRYPTO] Encrypted payload | inputSize=${plainText.length} | timeTaken=${time}ms")
            result
        } catch (e: Exception) {
            AppLogger.e(TAG, "[CRYPTO] Encryption failed", e)
            throw e
        }
    }

    fun decrypt(encryptedData: String): String {
        val start = System.currentTimeMillis()
        return try {
            val (ivHex, dataHex) = encryptedData.split(":")
            val key = generateKey()
            val iv = ivHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            val data = dataHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, key, IvParameterSpec(iv))
            val decrypted = cipher.doFinal(data)
            val result = String(decrypted, Charsets.UTF_8)
            val time = System.currentTimeMillis() - start

            AppLogger.i(TAG, "[CRYPTO] Decryption success | outputSize=${result.length} | timeTaken=${time}ms")
            result
        } catch (e: Exception) {
            AppLogger.e(TAG, "[CRYPTO] Decryption failed", e)
            throw e
        }
    }

    fun encryptFields(data: Any?): Any? {
        val gson = Gson()
        return when (data) {
            null -> null
            is Map<*, *> -> data.mapValues { (_, v) -> encryptFields(v) }
            is List<*> -> data.map { encryptFields(it) }
            is Number, is Boolean -> data.toString()
            is String -> try {
                encrypt(data)
            } catch (e: Exception) {
                AppLogger.e(TAG, "[CRYPTO] Field encryption failed", e)
                data
            }
            else -> {
                val jsonString = gson.toJson(data)
                val type = object : TypeToken<Map<String, Any?>>() {}.type
                val map: Map<String, Any?> = gson.fromJson(jsonString, type)
                AppLogger.d(TAG, "[CRYPTO] Encrypting object fields recursively | type=${data::class.java.simpleName}")
                encryptFields(map)
            }
        }
    }

    fun decryptFields(data: Any?): Any? {
        val gson = Gson()
        return when (data) {
            null -> null
            is Map<*, *> -> data.mapValues { (_, v) -> decryptFields(v) }
            is List<*> -> data.map { decryptFields(it) }
            is String -> try {
                decrypt(data)
            } catch (_: Exception) {
                data
            }
            else -> {
                try {
                    val jsonString = gson.toJson(data)
                    val type = object : TypeToken<Map<String, Any?>>() {}.type
                    val map: Map<String, Any?> = gson.fromJson(jsonString, type)
                    AppLogger.d(TAG, "[CRYPTO] Decrypting object fields recursively | type=${data::class.java.simpleName}")
                    decryptFields(map)
                } catch (e: Exception) {
                    AppLogger.e(TAG, "[CRYPTO] Failed to decrypt field map", e)
                    data
                }
            }
        }
    }
}





