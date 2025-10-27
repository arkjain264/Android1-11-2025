package com.example.byosync_merchant.common.repository

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.ChangeProfileDetailsRequest
import com.example.byosync_merchant.common.models.ChangeProfilePicRequest
import com.example.byosync_merchant.common.models.SendEmailOtpRequest
import com.example.byosync_merchant.common.models.VerifyEmailOtpRequest
import com.example.byosync_merchant.common.retro.CommonApiService
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.Response
import javax.inject.Inject
import kotlin.collections.get
import kotlin.coroutines.resume

class ProfileUpdateRepository @Inject constructor(
    private val apiService: CommonApiService
) {
    private val tag = "ProfileUpdateRepo"

    suspend fun uploadProfileImage(context: Context, uri: Uri): Result<String> =
        suspendCancellableCoroutine { cont ->
            try {
                AppLogger.api(tag, "/profile/upload", "uri=$uri", "Dispatching Cloudinary upload")
                MediaManager.get().upload(uri)
                    .option("resource_type", "image")
                    .callback(object : UploadCallback {
                        override fun onStart(requestId: String) {
                            AppLogger.d(tag, "Cloudinary upload started ($requestId)")
                        }

                        override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                            val progress = (bytes.toDouble() / totalBytes * 100).toInt()
                            AppLogger.d(tag, "Upload progress: $progress% ($requestId)")
                        }

                        override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                            val imageUrl = resultData["secure_url"] as? String
                            if (imageUrl != null) {
                                AppLogger.api(tag, "/profile/upload", null, "Success: $imageUrl")
                                cont.resume(Result.success(imageUrl))
                            } else {
                                AppLogger.e(tag, "Upload succeeded but URL missing")
                                cont.resume(Result.failure(Exception("Upload succeeded but URL missing.")))
                            }
                        }

                        override fun onError(requestId: String, error: ErrorInfo) {
                            AppLogger.e(tag, "Cloudinary upload error: ${error.description}")
                            cont.resume(Result.failure(Exception("Upload failed: ${error.description}")))
                        }

                        override fun onReschedule(requestId: String, error: ErrorInfo) {
                            AppLogger.d(
                                tag,
                                "Upload rescheduled ($requestId): ${error.description}"
                            )
                        }
                    }).dispatch()
            } catch (e: Exception) {
                AppLogger.e(tag, "Unexpected Cloudinary upload failure", e)
                cont.resume(Result.failure(e))
            }
        }

    suspend fun updateProfilePicture(imageUrl: String): Result<String> = runCatching {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/profile/updatePic", "url=$imageUrl", "Started")
        val response = apiService.changeProfilePic(ChangeProfilePicRequest(profilePicUrl = imageUrl))
        val time = System.currentTimeMillis() - start
        handleResponse(response, "Profile picture updated successfully!").also {
            AppLogger.api(tag, "/profile/updatePic", null, it, time)
        }
    }.onFailure { e -> AppLogger.e(tag, "Failed to update profile picture", e) }

    suspend fun updateProfileDetails(firstName: String, lastName: String, email: String): Result<String> = runCatching {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/profile/updateDetails", "first=$firstName,last=$lastName,email=$email", "Started")
        val response = apiService.changeMerchantDetails(
            ChangeProfileDetailsRequest(
                firstName,
                lastName,
                email
            )
        )
        val time = System.currentTimeMillis() - start
        handleResponse(response, "Merchant details updated successfully!").also {
            AppLogger.api(tag, "/profile/updateDetails", null, it, time)
        }
    }.onFailure { e -> AppLogger.e(tag, "Failed to update merchant details", e) }

    suspend fun sendEmailOtp(email: String): Result<String> = runCatching {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/profile/sendEmailOtp", "email=$email", "Started")
        val response = apiService.sendEmailOtp(SendEmailOtpRequest(email))
        val time = System.currentTimeMillis() - start
        handleResponse(response, "OTP sent successfully!").also {
            AppLogger.api(tag, "/profile/sendEmailOtp", null, it, time)
        }
    }.onFailure { e -> AppLogger.e(tag, "Failed to send email OTP", e) }

    suspend fun verifyEmailOtp(otp: String): Result<String> = runCatching {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/profile/verifyEmailOtp", "otp=******", "Started")
        val response = apiService.verifyEmailOtp(VerifyEmailOtpRequest(otp))
        val time = System.currentTimeMillis() - start
        handleResponse(response, "Email verified successfully!").also {
            AppLogger.api(tag, "/profile/verifyEmailOtp", null, it, time)
        }
    }.onFailure { e -> AppLogger.e(tag, "Email OTP verification failed", e) }

    private fun handleResponse(response: Response<*>, successMessage: String): String {
        return if (response.isSuccessful && response.body() != null) {
            val message = response.body()?.javaClass?.getMethod("getMessage")?.invoke(response.body()) as? String
            message ?: successMessage
        } else {
            val msg = response.errorBody()?.string() ?: "Unknown error"
            AppLogger.e(tag, "API failure: $msg")
            throw Exception("Failed: $msg")
        }
    }
}