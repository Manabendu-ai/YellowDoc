package com.yellowdoc.app.core

import com.yellowdoc.app.data.api.YellowDocApi
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Builds and caches Retrofit/OkHttp instances keyed by base URL so that
 * changing the server address at runtime simply swaps the cached client.
 */
object NetworkModule {

    private const val CONNECT_TIMEOUT_SECONDS = 10L
    private const val READ_TIMEOUT_SECONDS = 300L
    private const val WRITE_TIMEOUT_SECONDS = 120L

    @Volatile
    private var cachedBaseUrl: String? = null

    @Volatile
    private var cachedApi: YellowDocApi? = null

    @Volatile
    private var cachedClient: OkHttpClient? = null

    @Volatile
    private var cachedSession: AuthSession? = null

    fun okHttpClient(session: AuthSession, baseUrl: String): OkHttpClient =
        cachedClient?.takeIf {
            cachedSession === session && cachedBaseUrl == baseUrl
        } ?: synchronized(this) {
            cachedClient?.takeIf {
                cachedSession === session && cachedBaseUrl == baseUrl
            } ?: OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val original = chain.request()
                    val apiOrigin = baseUrl.toHttpUrl()
                    val sameOrigin = original.url.scheme == apiOrigin.scheme &&
                        original.url.host == apiOrigin.host &&
                        original.url.port == apiOrigin.port
                    val token = if (sameOrigin) session.tokenFor(baseUrl) else null
                    val request = original.newBuilder()
                        .apply {
                            if (token != null) header("Authorization", "Bearer $token")
                        }
                        .build()
                    val response = chain.proceed(request)
                    if (response.code == 401 && token != null) {
                        session.clear()
                    }
                    response
                }
                .build()
                .also {
                    cachedSession = session
                    cachedClient = it
                }
        }

    fun api(baseUrl: String, session: AuthSession): YellowDocApi = synchronized(this) {
        val existing = cachedApi
        if (existing != null && baseUrl == cachedBaseUrl && session === cachedSession) {
            return existing
        }
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient(session, baseUrl))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(YellowDocApi::class.java).also {
            cachedBaseUrl = baseUrl
            cachedApi = it
            cachedSession = session
        }
    }
}
