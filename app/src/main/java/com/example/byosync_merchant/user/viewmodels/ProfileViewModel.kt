package com.example.byosync_merchant.user.viewmodels


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.user.models.NewUser
import com.example.byosync_merchant.user.retro.UserApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


data class ProfileState(
    val isLoading: Boolean = false,
    val user: NewUser? = null,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val apiService: UserApiService
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state


    fun loadProfile(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                // Call API
                val response = apiService.getUserProfile(userId)

                if (response.isSuccessful) {
                    val user = response.body()
                    _state.value = ProfileState(user = user)
                    Log.d("ProfileViewModel", "✅ Profile loaded for userId=$userId")
                } else {
                    _state.value = ProfileState(
                        error = "Error ${response.code()}: ${response.message()}"
                    )
                    Log.e("ProfileViewModel", " Failed: ${response.message()}")
                }
            } catch (e: Exception) {
                _state.value = ProfileState(error = "Network error: ${e.localizedMessage}")
                Log.e("ProfileViewModel", " Exception: ${e.localizedMessage}")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }


    fun refreshProfile(userId: String) {
        loadProfile(userId)
    }


    fun clearState() {
        _state.value = ProfileState()
    }
}
