package com.example.byosync_merchant.merchant.ViewModels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    // --------------------------------------------------------------------
    // 1️⃣ Upload to Cloudinary → then update backend profilePic
    // --------------------------------------------------------------------
    fun uploadProfileImageAndUpdate(context: Context, uri: Uri) {
        _updateState.value = ProfileUpdateState.Uploading

        viewModelScope.launch {
            val uploadResult = repository.uploadProfileImage(context, uri)
            uploadResult.onSuccess { imageUrl ->
                _updateState.value = ProfileUpdateState.Updating
                val updateResult = repository.updateProfilePicture(imageUrl)
                updateResult.onSuccess { msg ->
                    _updateState.value = ProfileUpdateState.Success(msg)
                }.onFailure { e ->
                    _updateState.value = ProfileUpdateState.Error(e.message ?: "Failed to update backend")
                }
            }.onFailure { e ->
                Timber.e(e, "Upload failed")
                _updateState.value = ProfileUpdateState.Error(e.message ?: "Upload failed")
            }
        }
    }

    // --------------------------------------------------------------------
    // 2️⃣ Update Merchant Details (firstName, lastName, email)
    // --------------------------------------------------------------------
    fun updateMerchantDetails(firstName: String, lastName: String, email: String) {
        _updateState.value = ProfileUpdateState.Updating
        viewModelScope.launch {
            val result = repository.updateMerchantDetails(firstName, lastName, email)
            result.onSuccess {
                _updateState.value = ProfileUpdateState.Success(it)
            }.onFailure {
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Update failed")
            }
        }
    }

    // --------------------------------------------------------------------
    // 3️⃣ Send Email OTP
    // --------------------------------------------------------------------
    fun sendEmailOtp(email: String) {
        _updateState.value = ProfileUpdateState.Updating
        viewModelScope.launch {
            val result = repository.sendEmailOtp(email)
            result.onSuccess {
                _updateState.value = ProfileUpdateState.Success(it)
            }.onFailure {
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Failed to send OTP")
            }
        }
    }

    // --------------------------------------------------------------------
    // 4️⃣ Verify Email OTP
    // --------------------------------------------------------------------
    fun verifyEmailOtp(otp: String) {
        _updateState.value = ProfileUpdateState.Updating
        viewModelScope.launch {
            val result = repository.verifyEmailOtp(otp)
            result.onSuccess {
                _updateState.value = ProfileUpdateState.Success(it)
            }.onFailure {
                _updateState.value = ProfileUpdateState.Error(it.message ?: "Failed to verify OTP")
            }
        }
    }

    // --------------------------------------------------------------------
    // 5️⃣ Reset state helper
    // --------------------------------------------------------------------
    fun resetState() {
        _updateState.value = ProfileUpdateState.Idle
    }
}
