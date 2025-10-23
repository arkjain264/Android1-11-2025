package com.example.byosync_merchant.merchant.repository

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.byosync_merchant.merchant.models.*
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class MerchantProfileUpdateRepository @Inject constructor(
    private val apiService: MerchantApiService
) {

    // --------------------------------------------------------------------
    // 1️⃣ Upload Image to Cloudinary
    // --------------------------------------------------------------------
    suspend fun uploadProfileImage(context: Context, uri: Uri): Result<String> =
        suspendCancellableCoroutine { cont ->
            try {
                MediaManager.get().upload(uri)
                    .option("resource_type", "image")
                    .callback(object : UploadCallback {
                        override fun onStart(requestId: String) {
                            Timber.d("Cloudinary upload started")
                        }

                        override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                            val progress = (bytes.toDouble() / totalBytes * 100).toInt()
                            Timber.d("Cloudinary upload progress: $progress%")
                        }

                        override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                            val imageUrl = resultData["secure_url"] as? String
                            if (imageUrl != null) {
                                Timber.d("Cloudinary upload success: $imageUrl")
                                cont.resume(Result.success(imageUrl))
                            } else {
                                cont.resume(Result.failure(Exception("Upload succeeded but URL missing.")))
                            }
                        }

                        override fun onError(requestId: String, error: ErrorInfo) {
                            Timber.e("Cloudinary upload error: ${error.description}")
                            cont.resume(Result.failure(Exception("Upload failed: ${error.description}")))
                        }

                        override fun onReschedule(requestId: String, error: ErrorInfo) {}
                    })
                    .dispatch()
            } catch (e: Exception) {
                Timber.e(e, "Unexpected Cloudinary init or upload failure")
                cont.resume(Result.failure(e))
            }
        }

    // --------------------------------------------------------------------
    // 2️⃣ Update profile picture URL on backend
    // --------------------------------------------------------------------
    suspend fun updateProfilePicture(imageUrl: String): Result<String> = runCatching {
        val response = apiService.changeProfilePic(ChangeProfilePicRequest(profilePicUrl = imageUrl))
        handleResponse(response, "Profile picture updated successfully!")
    }

    // --------------------------------------------------------------------
    // 3️⃣ Update merchant details
    // --------------------------------------------------------------------
    suspend fun updateMerchantDetails(firstName: String, lastName: String, email: String): Result<String> = runCatching {
        val body = ChangeMerchantDetailsRequest(firstName, lastName, email)
        val response = apiService.changeMerchantDetails(body)
        handleResponse(response, "Merchant details updated successfully!")
    }

    // --------------------------------------------------------------------
    // 4️⃣ Send Email OTP
    // --------------------------------------------------------------------
    suspend fun sendEmailOtp(email: String): Result<String> = runCatching {
        val response = apiService.sendEmailOtp(SendEmailOtpRequest(email))
        handleResponse(response, "OTP sent successfully!")
    }

    // --------------------------------------------------------------------
    // 5️⃣ Verify Email OTP
    // --------------------------------------------------------------------
    suspend fun verifyEmailOtp(otp: String): Result<String> = runCatching {
        val response = apiService.verifyEmailOtp(VerifyEmailOtpRequest(otp))
        handleResponse(response, "Email verified successfully!")
    }

    // --------------------------------------------------------------------
    // 🔧 Common response handler
    // --------------------------------------------------------------------
    private fun handleResponse(response: Response<*>, successMessage: String): String {
        return if (response.isSuccessful && response.body() != null) {
            response.body()?.let {
                val message = it.javaClass.getMethod("getMessage").invoke(it) as? String
                message ?: successMessage
            } ?: successMessage
        } else {
            val msg = response.errorBody()?.string() ?: "Unknown error"
            throw Exception("Failed: $msg")
        }
    }
}
