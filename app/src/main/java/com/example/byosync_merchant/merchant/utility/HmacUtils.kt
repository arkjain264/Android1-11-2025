package com.example.byosync_merchant.merchant.utility

import com.example.byosync_merchant.BuildConfig
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.util.*

object HmacUtils {
    private const val SECRET = BuildConfig.HMAC_SECRET_KEY

    fun generateHeaders(jsonBody: String): Map<String, String> {
        val timestamp = System.currentTimeMillis()
        val nonce = timestamp.toString()
        val randomSuffix = UUID.randomUUID().toString().take(8) // short 8-char string
        val idempotencyKey = "$timestamp-$randomSuffix"


        val signature = hmacSha256(jsonBody, SECRET)

        return mapOf(
            "x-signature" to signature,
            "x-timestamp" to timestamp.toString(),
            "x-nonce" to nonce,
            "x-idempotency-key" to idempotencyKey
        )
    }

    private fun hmacSha256(data: String, secret: String): String {
        val algorithm = "HmacSHA256"
        val keySpec = SecretKeySpec(secret.toByteArray(Charsets.UTF_8), algorithm)
        val mac = Mac.getInstance(algorithm)
        mac.init(keySpec)
        val bytes = mac.doFinal(data.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
