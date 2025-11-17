package com.tracking.stepforward.di

import com.tracking.stepforward.data.remote.api.StepApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt-Modul für Netzwerk-Dependencies.
 * Stellt Retrofit, OkHttp und API-Services bereit.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Stellt den OkHttpClient bereit.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Stellt die Retrofit-Instanz bereit.
     */
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(StepApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Stellt den StepApiService bereit.
     */
    @Provides
    @Singleton
    fun provideStepApiService(retrofit: Retrofit): StepApiService {
        return retrofit.create(StepApiService::class.java)
    }
}
