package com.yellowdoc.app.core

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.yellowdoc.app.data.model.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthState {
    data object Loading : AuthState
    data object Unauthenticated : AuthState
    data class Authenticated(val user: AuthUser) : AuthState
    data class VerificationError(val message: String) : AuthState
}

class AuthSession(context: Context) {
    private val preferences = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFERENCES_NAME,
        MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    private val _state = MutableStateFlow<AuthState>(AuthState.Loading)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    val accessToken: String?
        get() = preferences.getString(KEY_ACCESS_TOKEN, null)

    val authenticatedBaseUrl: String?
        get() = preferences.getString(KEY_BASE_URL, null)

    fun tokenFor(baseUrl: String): String? =
        accessToken?.takeIf {
            AppConfig.normalize(authenticatedBaseUrl.orEmpty()) ==
                AppConfig.normalize(baseUrl)
        }

    fun save(token: String, baseUrl: String, user: AuthUser) {
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, token)
            .putString(KEY_BASE_URL, AppConfig.normalize(baseUrl))
            .apply()
        _state.value = AuthState.Authenticated(user)
    }

    fun setAuthenticated(user: AuthUser) {
        _state.value = AuthState.Authenticated(user)
    }

    fun setLoading() {
        _state.value = AuthState.Loading
    }

    fun setVerificationError(message: String) {
        _state.value = AuthState.VerificationError(message)
    }

    fun clear() {
        preferences.edit().clear().apply()
        _state.value = AuthState.Unauthenticated
    }

    companion object {
        private const val PREFERENCES_NAME = "yellowdoc_auth"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_BASE_URL = "base_url"
    }
}
