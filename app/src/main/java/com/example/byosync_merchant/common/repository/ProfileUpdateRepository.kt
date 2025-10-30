package com.example.byosync_merchant.common.repository

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.database.MerchantProfileDao
import com.example.byosync_merchant.common.database.UserProfileDao
import com.example.byosync_merchant.common.database.entities.toCached
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.*
import com.example.byosync_merchant.common.retro.CommonApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import kotlin.coroutines.resume

class ProfileUpdateRepository @Inject constructor(
    private val apiService: CommonApiService,
    private val merchantProfileDao: MerchantProfileDao,
    private val userProfileDao: UserProfileDao,
    private val informationStore: InformationStore,
    private val sessionManager: SessionManager // ✅ Use this for role access
) {
    private val tag = "ProfileUpdateRepo"

    // ✅ Upload to Cloudinary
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
                            AppLogger.d(tag, "Upload rescheduled ($requestId): ${error.description}")
                        }
                    }).dispatch()
            } catch (e: Exception) {
                AppLogger.e(tag, "Unexpected Cloudinary upload failure", e)
                cont.resume(Result.failure(e))
            }
        }

    // ✅ Update Profile Picture + Refresh Local Cache
    suspend fun updateProfilePicture(imageUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/profile/updatePic", "url=$imageUrl", "Started")

            val response = apiService.changeProfilePic(ChangeProfilePicRequest(profilePicUrl = imageUrl))
            val message = handleResponse(response, "Profile picture updated successfully!")

            // 🔄 Update Room cache
            refreshLocalProfileCache()

            AppLogger.api(tag, "/profile/updatePic", null, message, System.currentTimeMillis() - start)
            message
        }.onFailure { e -> AppLogger.e(tag, "Failed to update profile picture", e) }
    }

    // ✅ Update Profile Details + Refresh Cache
    // ✅ Update Profile Details + Refresh Cache (Dynamic Role Response)
    suspend fun updateProfileDetails(firstName: String, lastName: String, email: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val start = System.currentTimeMillis()
                AppLogger.api(tag, "/profile/updateDetails", "first=$firstName,last=$lastName,email=$email", "Started")

                // Use dynamic API since backend returns different structure by role
                val response = apiService.changeProfileDetails(ChangeProfileDetailsRequest(firstName, lastName, email))

                if (!response.isSuccessful || response.body() == null) {
                    val err = response.errorBody()?.string() ?: "Unknown API error"
                    throw Exception(err)
                }

                val gson = com.google.gson.Gson()
                val json = response.body()!!
                val role = json["data"]?.asJsonObject?.get("role")?.asString?.uppercase()
                val message = json["message"]?.asString ?: "Profile updated successfully!"

                when (role) {
                    "MERCHANT" -> {
                        val merchantResponse = gson.fromJson(
                            json,
                            com.example.byosync_merchant.merchant.models.MerchantProfileResponse::class.java
                        )
                        merchantProfileDao.insertProfile(merchantResponse.data.toCached())
                        AppLogger.d(tag, "💾 Merchant cache updated after PATCH")
                    }

                    "USER" -> {
                        val userResponse = gson.fromJson(
                            json,
                            com.example.byosync_merchant.user.models.UserProfileResponse::class.java
                        )
                        userProfileDao.insertProfile(userResponse.data.toCached())
                        AppLogger.d(tag, "💾 User cache updated after PATCH")
                    }

                    else -> {
                        AppLogger.i(tag, "⚠️ Unknown role in PATCH response — skipping cache update")
                    }
                }

                AppLogger.api(tag, "/profile/updateDetails", null, message, System.currentTimeMillis() - start)
                message
            }.onFailure { e ->
                AppLogger.e(tag, "Failed to update profile details", e)
            }
        }


    // ✅ Send Email OTP
    suspend fun sendEmailOtp(email: String): Result<String> = runCatching {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/profile/sendEmailOtp", "email=$email", "Started")
        val response = apiService.sendEmailOtp(SendEmailOtpRequest(email))
        val message = handleResponse(response, "OTP sent successfully!")
        AppLogger.api(tag, "/profile/sendEmailOtp", null, message, System.currentTimeMillis() - start)
        message
    }.onFailure { e -> AppLogger.e(tag, "Failed to send email OTP", e) }

    // ✅ Verify Email OTP + Refresh Cache
    suspend fun verifyEmailOtp(otp: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/profile/verifyEmailOtp", "otp=******", "Started")

            val response = apiService.verifyEmailOtp(VerifyEmailOtpRequest(otp))
            val message = handleResponse(response, "Email verified successfully!")

            // 🔄 Refresh cache since verification status changed
            refreshLocalProfileCache()

            AppLogger.api(tag, "/profile/verifyEmailOtp", null, message, System.currentTimeMillis() - start)
            message
        }.onFailure { e -> AppLogger.e(tag, "Email OTP verification failed", e) }
    }

    // ✅ Refresh local Room cache from latest backend data
    private suspend fun refreshLocalProfileCache() {
        val role = sessionManager.getUserRole()?.uppercase() ?: return
        val userId = informationStore.userMongoId.first() ?: return

        try {
            val response = apiService.getUserData()
            if (!response.isSuccessful || response.body() == null) {
                AppLogger.i(tag, "⚠️ get-user-data failed: ${response.code()}")
                return
            }

            val gson = com.google.gson.Gson()
            val json = response.body()!!

            // Detect actual role from the payload
            val roleFromPayload = json["data"]?.asJsonObject?.get("role")?.asString?.uppercase()

            when (roleFromPayload) {
                "MERCHANT" -> {
                    val merchantResponse = gson.fromJson(json,
                        com.example.byosync_merchant.merchant.models.MerchantProfileResponse::class.java)
                    merchantProfileDao.insertProfile(merchantResponse.data.toCached())
                    AppLogger.d(tag, "💾 Merchant cache updated after profile change")
                }

                "USER" -> {
                    val userResponse = gson.fromJson(json,
                        com.example.byosync_merchant.user.models.UserProfileResponse::class.java)
                    userProfileDao.insertProfile(userResponse.data.toCached())
                    AppLogger.d(tag, "💾 User cache updated after profile change")
                }

                else -> {
                    AppLogger.i(tag, "⚠️ Unknown role in token payload: $roleFromPayload — skipping cache update")
                }
            }
        } catch (e: Exception) {
            AppLogger.e(tag, "💥 Error refreshing local cache", e)
        }
    }


    // ✅ Generic response handler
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
