package com.example.byosync_merchant.common


import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.merchant.utility.PersistentCookieJar
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // ✅ Single base URL for both flows
    const val BASE_URL = "https://unrealmed-flittingly-makeda.ngrok-free.dev"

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

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        @ApplicationContext context: Context
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .cookieJar(PersistentCookieJar(context))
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
