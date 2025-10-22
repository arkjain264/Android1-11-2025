package com.example.byosync_merchant.merchant.ViewModels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.byosync_merchant.merchant.models.ChangeMerchantDetailsRequest
import com.example.byosync_merchant.merchant.models.ChangeProfilePicRequest
import com.example.byosync_merchant.merchant.models.SendEmailOtpRequest
import com.example.byosync_merchant.merchant.models.VerifyEmailOtpRequest
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// ---------------------------------------------------------------
// STATE CLASS — Represents each stage of the profile update process
// ---------------------------------------------------------------
sealed class ProfileUpdateState {
    object Idle : ProfileUpdateState()
    object Uploading : ProfileUpdateState()
    object Updating : ProfileUpdateState()
    data class Success(val message: String) : ProfileUpdateState()
    data class Error(val message: String) : ProfileUpdateState()
}

@HiltViewModel
class MerchantProfileUpdateViewModel @Inject constructor(
    private val apiService: MerchantApiService
) : ViewModel() {

    private val _updateState = MutableStateFlow<ProfileUpdateState>(ProfileUpdateState.Idle)
    val updateState: StateFlow<ProfileUpdateState> = _updateState

    // --------------------------------------------------------------------
    // 1️⃣ Upload to Cloudinary → then update backend profilePic
    // --------------------------------------------------------------------
    fun uploadProfileImageAndUpdate(context: Context, uri: Uri) {
        _updateState.value = ProfileUpdateState.Uploading

        try {
            MediaManager.get().upload(uri)
                // ⚠️ REMOVE upload_preset if you're using api_key/api_secret config
                // OR use "unsigned" preset if that’s how your Cloudinary account is set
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
                        Timber.d("Cloudinary upload success: $imageUrl")
                        if (imageUrl != null) {
                            updateProfilePic(imageUrl)
                        } else {
                            _updateState.value = ProfileUpdateState.Error("Upload succeeded but URL missing.")
                        }
                    }

                    override fun onError(requestId: String, error: ErrorInfo) {
                        Timber.e("Cloudinary upload error: ${error.description}")
                        _updateState.value = ProfileUpdateState.Error("Upload failed: ${error.description}")
                    }

                    override fun onReschedule(requestId: String, error: ErrorInfo) {}
                })
                .dispatch()

        } catch (e: Exception) {
            Timber.e(e, "Unexpected Cloudinary init or upload failure")
            _updateState.value = ProfileUpdateState.Error("Cloudinary init failed: ${e.localizedMessage}")
        }
    }

    // --------------------------------------------------------------------
    // 2️⃣ Update profile picture URL on backend
    // --------------------------------------------------------------------
    private fun updateProfilePic(imageUrl: String) {
        _updateState.value = ProfileUpdateState.Updating

        viewModelScope.launch {
            try {
                val response = apiService.changeProfilePic(ChangeProfilePicRequest(profilePicUrl = imageUrl))

                if (response.isSuccessful && response.body() != null) {
                    val msg = response.body()?.message ?: "Profile picture updated successfully!"
                    _updateState.value = ProfileUpdateState.Success(msg)
                } else {
                    val msg = response.errorBody()?.string() ?: "Unknown error"
                    _updateState.value = ProfileUpdateState.Error("Backend update failed: $msg")
                }
            } catch (e: Exception) {
                Timber.e(e, "Network error during backend update")
                _updateState.value = ProfileUpdateState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }


    // --------------------------------------------------------------------
    // 3️⃣ Update Merchant Details (firstName, lastName, email)
    // --------------------------------------------------------------------
    fun updateMerchantDetails(firstName: String, lastName: String, email: String) {
        _updateState.value = ProfileUpdateState.Updating

        viewModelScope.launch {
            try {
                val body = ChangeMerchantDetailsRequest(firstName, lastName, email)
                val response = apiService.changeMerchantDetails(body)

                if (response.isSuccessful && response.body() != null) {
                    _updateState.value = ProfileUpdateState.Success("Merchant details updated successfully!")
                } else {
                    val msg = response.errorBody()?.string() ?: "Unknown error"
                    _updateState.value = ProfileUpdateState.Error("Failed to update details: $msg")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error updating merchant details")
                _updateState.value = ProfileUpdateState.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    // --------------------------------------------------------------------
    // 4️⃣ Send Email OTP
    // --------------------------------------------------------------------
    fun sendEmailOtp(email: String) {
        _updateState.value = ProfileUpdateState.Updating

        viewModelScope.launch {
            try {
                val response = apiService.sendEmailOtp(SendEmailOtpRequest(email))
                if (response.isSuccessful && response.body() != null) {
                    val msg = response.body()?.message ?: "OTP sent successfully"
                    _updateState.value = ProfileUpdateState.Success(msg)
                } else {
                    val msg = response.errorBody()?.string() ?: "Unknown error"
                    _updateState.value = ProfileUpdateState.Error("Failed to send OTP: $msg")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error sending email OTP")
                _updateState.value = ProfileUpdateState.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    // --------------------------------------------------------------------
    // 5️⃣ Verify Email OTP
    // --------------------------------------------------------------------
    fun verifyEmailOtp(otp: String) {
        _updateState.value = ProfileUpdateState.Updating

        viewModelScope.launch {
            try {
                val response = apiService.verifyEmailOtp(VerifyEmailOtpRequest(otp))
                if (response.isSuccessful && response.body() != null) {
                    val msg = response.body()?.message ?: "Email verified successfully"
                    _updateState.value = ProfileUpdateState.Success(msg)
                } else {
                    val msg = response.errorBody()?.string() ?: "Unknown error"
                    _updateState.value = ProfileUpdateState.Error("Failed to verify email: $msg")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error verifying email OTP")
                _updateState.value = ProfileUpdateState.Error(e.localizedMessage ?: "Network error")
            }
        }
    }

    // --------------------------------------------------------------------
    // 6️⃣ Reset state helper
    // --------------------------------------------------------------------
    fun resetState() {
        _updateState.value = ProfileUpdateState.Idle
    }
}
