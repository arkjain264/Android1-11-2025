package com.example.byosync_merchant.merchant.utility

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

    private fun generateKey(): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(PASSWORD.toCharArray(), SALT.toByteArray(), 65536, 256)
        val tmp = factory.generateSecret(spec)
        return SecretKeySpec(tmp.encoded, "AES")
    }

    fun encrypt(plainText: String): String {
        val key = generateKey()
        val iv = ByteArray(16).apply { Random.nextBytes(this) }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivHex = iv.joinToString("") { "%02x".format(it) }
        val dataHex = encrypted.joinToString("") { "%02x".format(it) }
        return "$ivHex:$dataHex"
    }

    fun decrypt(encryptedData: String): String {
        val (ivHex, dataHex) = encryptedData.split(":")
        val key = generateKey()
        val iv = ivHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val data = dataHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, key, IvParameterSpec(iv))
        val decrypted = cipher.doFinal(data)
        return String(decrypted, Charsets.UTF_8)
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
                e.printStackTrace()
                data
            }
            else -> {
                // convert any object (like Merchant, Address) into a Map first
                val jsonString = gson.toJson(data)
                val type = object : TypeToken<Map<String, Any?>>() {}.type
                val map: Map<String, Any?> = gson.fromJson(jsonString, type)
                encryptFields(map) // recursively encrypt its fields
            }
        }
    }



    fun decryptFields(data: Any?): Any? {
        val gson = Gson()
        return when (data) {
            null -> null
            is Map<*, *> -> data.mapValues { (_, value) -> decryptFields(value) }
            is List<*> -> data.map { decryptFields(it) }
            is String -> try {
                decrypt(data)
            } catch (_: Exception) {
                data // skip if not decryptable
            }
            else -> {
                // force any object to Map<String, Any?>
                return try {
                    val jsonString = gson.toJson(data)
                    val type = object : com.google.gson.reflect.TypeToken<Map<String, Any?>>() {}.type
                    val map: Map<String, Any?> = gson.fromJson(jsonString, type)
                    decryptFields(map)
                } catch (e: Exception) {
                    e.printStackTrace()
                    data // fallback if conversion fails
                }
            }
        }
    }



}




