package com.example.byosync_merchant.merchant.utility

import com.example.byosync_merchant.BuildConfig
import com.example.byosync_merchant.common.logging.AppLogger
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.util.*

object HmacUtils {
    private const val SECRET = BuildConfig.HMAC_SECRET_KEY
    private const val TAG = "SecurityUtils"

    fun generateHeaders(jsonBody: String): Map<String, String> {
        val start = System.currentTimeMillis()

        val timestamp = System.currentTimeMillis()
        val nonce = timestamp.toString()
        val randomSuffix = UUID.randomUUID().toString().take(8) // short 8-char string
        val idempotencyKey = "$timestamp-$randomSuffix"

        val signature = try {
            hmacSha256(jsonBody, SECRET)
        } catch (e: Exception) {
            AppLogger.e(TAG, "[CRYPTO] HMAC signing failed", e)
            throw e
        }

        val timeTaken = System.currentTimeMillis() - start
        val idKeyPreview = "${idempotencyKey.take(4)}...${idempotencyKey.takeLast(4)}"

        // 🔐 Do NOT log body, signature, or secret
        AppLogger.i(
            TAG,
            "[CRYPTO] Headers generated | payloadBytes=${jsonBody.toByteArray(Charsets.UTF_8).size} | timeTaken=${timeTaken}ms"
        )
        AppLogger.d(
            TAG,
            "[CRYPTO] Nonce/Idempotency set | nonceLen=${nonce.length} | idKey=$idKeyPreview"
        )

        return mapOf(
            "x-signature" to signature,
            "x-timestamp" to timestamp.toString(),
            "x-nonce" to nonce,
            "x-idempotency-key" to idempotencyKey
        )
    }

    private fun hmacSha256(data: String, secret: String): String {
        return try {
            val algorithm = "HmacSHA256"
            val keySpec = SecretKeySpec(secret.toByteArray(Charsets.UTF_8), algorithm)
            val mac = Mac.getInstance(algorithm)
            mac.init(keySpec)
            val bytes = mac.doFinal(data.toByteArray(Charsets.UTF_8))
            bytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            AppLogger.e(TAG, "[CRYPTO] hmacSha256 error", e)
            throw e
        }
    }
}

