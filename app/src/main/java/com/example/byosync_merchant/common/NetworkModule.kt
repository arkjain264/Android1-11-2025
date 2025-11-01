package com.example.byosync_merchant.common


import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.byosync_merchant.BuildConfig
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.common.utils.CertificatePinningConfig
import com.example.byosync_merchant.common.utils.CertificatePinningInterceptor
import com.example.byosync_merchant.merchant.utility.PersistentCookieJar
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.TlsVersion
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Base URL configuration
     * 
     * SECURITY: Uses HTTPS in production, HTTP only in debug builds for local development
     * 
     * Production: https://api.byosync.com (HTTPS enforced)
     * Development: http://192.168.1.10:7000 (local dev server)
     */
    val BASE_URL: String = if (BuildConfig.DEBUG) {
        BuildConfig.BASE_URL_DEV  // HTTP for local dev
    } else {
        BuildConfig.BASE_URL_PROD // HTTPS for production
    }

    /** ===============================
     *  Common OkHttp + Logging
     *  =============================== */
    @Provides
    @Singleton
    fun provideLoggingInterceptor(@ApplicationContext context: Context): HttpLoggingInterceptor {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return HttpLoggingInterceptor().apply {
            level = if (isDebuggable) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }
    }

    /**
     * TLS 1.3 Connection Spec for enforcing TLS 1.3 only
     * 
     * SECURITY ENFORCEMENT:
     * - ✅ TLS 1.3: ALLOWED (only protocol version)
     * - ❌ TLS 1.2: BLOCKED
     * - ❌ TLS 1.1: BLOCKED (explicitly disabled)
     * - ❌ TLS 1.0: BLOCKED (explicitly disabled)
     * 
     * All HTTPS connections MUST use TLS 1.3 only.
     * Connections attempting to use older TLS versions will fail.
     */
    private val tls13ConnectionSpec = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
        .tlsVersions(TlsVersion.TLS_1_3)
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        @ApplicationContext context: Context
    ): OkHttpClient {
        val isDebugMode = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        
        // Initialize certificate pin rotation manager (loads stored pin configurations)
        if (CertificatePinningConfig.shouldEnablePinning(isDebugMode)) {
            CertificatePinRotationManager.initialize(context)
        }
        
        // Configure certificate pinning based on environment
        // SPKI (Subject Public Key Information) hash-based pinning
        val certificatePinner = if (CertificatePinningConfig.shouldEnablePinning(isDebugMode)) {
            // ✅ SECURITY: Fail securely in production - do not fall back to no pinning
            // If certificate pinning is misconfigured in production, throw exception to prevent insecure operation
            try {
                CertificatePinningConfig.createProductionPinner()
            } catch (e: IllegalStateException) {
                // In production (release builds), fail securely instead of falling back to insecure configuration
                android.util.Log.e("NetworkModule", "🚨 CRITICAL SECURITY ERROR: Certificate pinning not configured in production!")
                android.util.Log.e("NetworkModule", "Certificate pinning configuration error: ${e.message}")
                android.util.Log.e("NetworkModule", "Application cannot proceed without certificate pinning in production.")
                throw IllegalStateException(
                    "Certificate pinning is required but not configured in production. " +
                    "Please configure SPKI hashes before releasing. " +
                    "Generate hashes using: python scripts/generate_spki_hash.py --host ${CertificatePinningConfig.PRODUCTION_DOMAIN}",
                    e
                )
            }
        } else {
            // Debug mode: Allow no pinning for local development
            CertificatePinningConfig.createDevelopmentPinner()
        }
        
        // Certificate pinning interceptor for graceful error handling
        val pinningInterceptor = CertificatePinningInterceptor()
        
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(pinningInterceptor) // Handle pinning failures gracefully
            .cookieJar(PersistentCookieJar(context))
            .certificatePinner(certificatePinner) // SPKI hash-based pinning
            .connectionSpecs(listOf(tls13ConnectionSpec)) // TLS 1.3 only
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /** ===============================
     *  Single Retrofit Instance
     *  =============================== */
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    /** ===============================
     *  Two API Services (different interfaces)
     *  =============================== */
    @Provides
    @Singleton
    fun provideMerchantApi(retrofit: Retrofit)
            : com.example.byosync_merchant.merchant.retro.MerchantApiService =
        retrofit.create(com.example.byosync_merchant.merchant.retro.MerchantApiService::class.java)

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit)
            : com.example.byosync_merchant.user.retro.UserApiService =
        retrofit.create(com.example.byosync_merchant.user.retro.UserApiService::class.java)

    @Provides
    @Singleton
    fun provideCommonApi(retrofit: Retrofit)
            : CommonApiService =
        retrofit.create(CommonApiService::class.java)

}