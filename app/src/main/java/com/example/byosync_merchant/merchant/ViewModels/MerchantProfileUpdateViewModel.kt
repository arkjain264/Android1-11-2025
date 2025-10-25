package com.example.byosync_merchant.merchant.ViewModels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.repository.MerchantProfileUpdateRepository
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
    private val repository: MerchantProfileUpdateRepository
) : ViewModel() {

    private val _updateState = MutableStateFlow<ProfileUpdateState>(ProfileUpdateState.Idle)
    val updateState: StateFlow<ProfileUpdateState> = _updateState
    private val tag = "MerchantProfileUpdateVM"

    fun uploadProfileImageAndUpdate(context: Context, uri: Uri) {
        _updateState.value = ProfileUpdateState.Uploading
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/profile/upload", "Starting Cloudinary upload", "uri=$uri")
            val uploadResult = repository.uploadProfileImage(context, uri)

            uploadResult.onSuccess { imageUrl ->
                AppLogger.api(tag, "/profile/upload", "Upload success", "url=$imageUrl")
                _updateState.value = ProfileUpdateState.Updating

                val updateResult = repository.updateProfilePicture(imageUrl)
                updateResult.onSuccess { msg ->
                    val time = System.currentTimeMillis() - start
                    AppLogger.api(tag, "/profile/updatePic", "url=$imageUrl", msg, time)
                    _updateState.value = ProfileUpdateState.Success(msg)
                }.onFailure { e ->
                    val time = System.currentTimeMillis() - start
                    AppLogger.e(tag, "Backend update failed in ${time}ms", e)
                    _updateState.value = ProfileUpdateState.Error(e.message ?: "Failed to update backend")
                }
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Cloudinary upload failed in ${time}ms", e)
                _updateState.value = ProfileUpdateState.Error(e.message ?: "Upload failed")
            }
        }
    }

    fun updateMerchantDetails(firstName: String, lastName: String, email: String) {
        _updateState.value = ProfileUpdateState.Updating
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/profile/updateDetails", "first=$firstName,last=$lastName,email=$email", "Started")

            val result = repository.updateMerchantDetails(firstName, lastName, email)
            result.onSuccess {
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/profile/updateDetails", null, it, time)
                _updateState.value = ProfileUpdateState.Success(it)
            }.onFailure {
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Profile update failed in ${time}ms", it)
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Update failed")
            }
        }
    }

    fun sendEmailOtp(email: String) {
        _updateState.value = ProfileUpdateState.Updating
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/profile/sendEmailOtp", "email=$email", "Started")

            val result = repository.sendEmailOtp(email)
            result.onSuccess {
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/profile/sendEmailOtp", null, it, time)
                _updateState.value = ProfileUpdateState.Success(it)
            }.onFailure {
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Failed to send OTP in ${time}ms", it)
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Failed to send OTP")
            }
        }
    }

    fun verifyEmailOtp(otp: String) {
        _updateState.value = ProfileUpdateState.Updating
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/profile/verifyEmailOtp", "otp=$otp", "Started")

            val result = repository.verifyEmailOtp(otp)
            result.onSuccess {
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/profile/verifyEmailOtp", null, it, time)
                _updateState.value = ProfileUpdateState.Success(it)
            }.onFailure {
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "OTP verification failed in ${time}ms", it)
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Failed to verify OTP")
            }
        }
    }

    fun resetState() {
        AppLogger.d(tag, "Resetting update state to Idle")
        _updateState.value = ProfileUpdateState.Idle
    }
}

