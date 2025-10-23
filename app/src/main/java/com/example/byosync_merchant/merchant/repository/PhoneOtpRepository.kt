package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.merchant.models.OtpVerify
import com.example.byosync_merchant.merchant.models.Phone
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PhoneOtpRepository @Inject constructor(
    private val api: MerchantApiService
) {

    suspend fun requestOtp(phoneNumber: String): Result<Unit> {
        return try {
            val response = api.requestOtp(Phone(phoneNumber))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val msg = response.errorBody()?.string() ?: "Failed to send OTP"
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network Error: Please check your connection."))
        } catch (e: HttpException) {
            Result.failure(Exception("Server Error: Please try again later."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyOtp(phoneNumber: String, otpCode: String): Result<Unit> {
        return try {
            val response = api.verifyOtp(OtpVerify(otpCode, phoneNumber))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val msg = response.errorBody()?.string() ?: "Invalid OTP"
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network Error"))
        } catch (e: HttpException) {
            Result.failure(Exception("Server Error"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
