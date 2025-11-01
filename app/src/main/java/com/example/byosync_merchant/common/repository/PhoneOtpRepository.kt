package com.example.byosync_merchant.common.repository

import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.OtpVerify
import com.example.byosync_merchant.common.models.Phone
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.common.utils.CertificatePinningErrorHandler
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.net.ssl.SSLPeerUnverifiedException

class PhoneOtpRepository @Inject constructor(
    private val api: CommonApiService
) {
    private val tag = "PhoneOtpRepo"

    suspend fun requestOtp(phoneNumber: String): Result<Unit> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/otp/request", "number=$phoneNumber", "Started")
        return try {
            val response = api.requestOtp(Phone(phoneNumber))
            val time = System.currentTimeMillis() - start
            if (response.isSuccessful) {
                AppLogger.api(tag, "/otp/request", null, "Success", time)
                Result.success(Unit)
            } else {
                val msg = response.errorBody()?.string() ?: "Failed to send OTP"
                AppLogger.e(tag, "OTP request failed: $msg")
                Result.failure(Exception(msg))
            }
        } catch (e: SSLPeerUnverifiedException) {
            // Certificate pinning failure
            val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
            Result.failure(Exception(errorMessage))
        } catch (e: IOException) {
            // Check if it's a certificate pinning error wrapped in IOException
            if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
                val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
                Result.failure(Exception(errorMessage))
            } else {
                AppLogger.e(tag, "Network error", e)
                Result.failure(Exception("Network Error: Please check your connection."))
            }
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error", e)
            Result.failure(Exception("Server Error: Please try again later."))
        } catch (e: Exception) {
            if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
                val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
                Result.failure(Exception(errorMessage))
            } else {
                AppLogger.e(tag, "Unexpected exception during OTP request", e)
                Result.failure(e)
            }
        }
    }

    suspend fun verifyOtp(phoneNumber: String, otpCode: String): Result<Unit> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/otp/verify", "number=$phoneNumber, otp=******", "Started")
        return try {
            val response = api.verifyOtp(OtpVerify(otpCode, phoneNumber))
            val time = System.currentTimeMillis() - start
            if (response.isSuccessful) {
                AppLogger.api(tag, "/otp/verify", null, "Success", time)
                Result.success(Unit)
            } else {
                val msg = response.errorBody()?.string() ?: "Invalid OTP"
                AppLogger.e(tag, "OTP verification failed: $msg")
                Result.failure(Exception(msg))
            }
        } catch (e: SSLPeerUnverifiedException) {
            // Certificate pinning failure
            val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
            Result.failure(Exception(errorMessage))
        } catch (e: IOException) {
            // Check if it's a certificate pinning error wrapped in IOException
            if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
                val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
                Result.failure(Exception(errorMessage))
            } else {
                AppLogger.e(tag, "Network error during OTP verify", e)
                Result.failure(Exception("Network Error"))
            }
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error during OTP verify", e)
            Result.failure(Exception("Server Error"))
        } catch (e: Exception) {
            if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
                val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
                Result.failure(Exception(errorMessage))
            } else {
                AppLogger.e(tag, "Unexpected error during OTP verification", e)
                Result.failure(e)
            }
        }
    }
}