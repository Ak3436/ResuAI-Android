package com.alok.resumemind.data.remote.api

import android.os.Build
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val EMULATOR_BASE_URL = "http://10.0.2.2:5000/"
    private const val DEVICE_BASE_URL = "http://127.0.0.1:5000/"

    private val isEmulator: Boolean by lazy {
        Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.FINGERPRINT.lowercase().contains("sdk_gphone") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MODEL.lowercase().contains("gphone") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                Build.BRAND.startsWith("generic") ||
                Build.DEVICE.startsWith("generic") ||
                Build.PRODUCT.lowercase().contains("sdk") ||
                Build.PRODUCT.lowercase().contains("google_sdk") ||
                Build.PRODUCT.lowercase().contains("emulator") ||
                Build.PRODUCT.lowercase().contains("gphone") ||
                Build.HARDWARE.contains("goldfish") ||
                Build.HARDWARE.contains("ranchu")
    }

    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    private val baseUrl: String
        get() = if (isEmulator) EMULATOR_BASE_URL else DEVICE_BASE_URL

    private val okHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(90, TimeUnit.SECONDS)
            .callTimeout(120, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    val resumeApiService: ResumeApiService by lazy {
        retrofit.create(ResumeApiService::class.java)
    }

    val skillLearningApiService: SkillLearningApiService by lazy {
        retrofit.create(SkillLearningApiService::class.java)
    }

}
