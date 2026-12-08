package com.yellowdoc.app.data.repo

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.gson.JsonParser
import com.yellowdoc.app.BuildConfig
import com.yellowdoc.app.core.AppConfig
import com.yellowdoc.app.core.AuthSession
import com.yellowdoc.app.core.NetworkModule
import com.yellowdoc.app.data.model.AuthResponse
import com.yellowdoc.app.data.model.GoogleTokenRequest
import com.yellowdoc.app.data.model.SignupRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import retrofit2.Response
import java.io.IOException

class AuthRepository(
    private val config: AppConfig,
    private val session: AuthSession,
) {
    private fun api() = NetworkModule.api(config.currentBaseUrl, session)

    suspend fun restoreSession() {
        session.setLoading()
        config.ready.first { it }

        if (session.accessToken == null) {
            session.clear()
            return
        }
        if (session.tokenFor(config.currentBaseUrl) == null) {
            session.clear()
            return
        }

        try {
            val response = api().currentUser()
            if (response.isSuccessful) {
                val user = response.body()
                    ?: throw IllegalStateException("The server returned an empty profile.")
                session.setAuthenticated(user)
            } else if (response.code() == 401) {
                session.clear()
            } else {
                session.setVerificationError(errorMessage(response))
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            session.setVerificationError(
                if (error is IOException) {
                    connectionHelp(config.currentBaseUrl)
                } else {
                    error.message ?: "Could not verify the saved sign-in. Please retry."
                },
            )
        }
    }

    suspend fun testConnection(baseUrl: String): Result<Unit> {
        return try {
            val normalizedUrl = AppConfig.normalize(baseUrl)
            val response = NetworkModule.api(normalizedUrl, session).health()
            if (!response.isSuccessful) {
                throw IllegalStateException(
                    "The server responded with HTTP ${response.code()}.",
                )
            }
            if (response.body()?.api?.application != "YellowDoc.ai") {
                throw IllegalStateException(
                    "A server responded, but it is not the YellowDoc API.",
                )
            }
            Result.success(Unit)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val detail = if (error is IOException) {
                connectionHelp(baseUrl)
            } else {
                error.message ?: "Could not connect to the backend."
            }
            Result.failure(IllegalStateException(detail, error))
        }
    }

    suspend fun login(email: String, password: String): Result<Unit> =
        authenticate { api().login(email.trim(), password) }

    suspend fun signup(name: String, email: String, password: String): Result<Unit> =
        authenticate {
            api().signup(
                SignupRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password,
                ),
            )
        }

    suspend fun signInWithGoogle(context: Context): Result<Unit> {
        val idToken = try {
            val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
            if (webClientId.isBlank()) {
                throw IllegalStateException(
                    "Google sign-in needs YELLOWDOC_GOOGLE_WEB_CLIENT_ID in " +
                        "~/.gradle/gradle.properties and GOOGLE_CLIENT_ID on the backend.",
                )
            }

            val googleOption = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()
            val result = CredentialManager.create(context).getCredential(context, request)
            val credential = result.credential as? CustomCredential
                ?: throw IllegalStateException("Google returned an unsupported credential.")
            if (credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                throw IllegalStateException("Google returned an unsupported credential.")
            }
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            return Result.failure(error)
        }

        return authenticate { api().googleLogin(GoogleTokenRequest(idToken)) }
    }

    fun logout() {
        session.clear()
    }

    private fun saveAuthResponse(response: Response<AuthResponse>) {
        if (!response.isSuccessful) {
            throw IllegalStateException(errorMessage(response))
        }
        val auth = response.body()
            ?: throw IllegalStateException("The server returned an empty sign-in response.")
        session.save(auth.accessToken, config.currentBaseUrl, auth.user)
    }

    private suspend fun authenticate(
        request: suspend () -> Response<AuthResponse>,
    ): Result<Unit> {
        return try {
            saveAuthResponse(request())
            Result.success(Unit)
        } catch (error: CancellationException) {
            throw error
        } catch (error: IOException) {
            Result.failure(IllegalStateException(connectionHelp(config.currentBaseUrl), error))
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    private fun connectionHelp(baseUrl: String): String =
        "Can't reach $baseUrl. Check that the backend is running on port 8000. " +
            "For an Android emulator use 10.0.2.2. For a physical phone, use your " +
            "computer's LAN IP, keep both devices on the same Wi-Fi, and start " +
            "Uvicorn with --host 0.0.0.0."

    private fun errorMessage(response: Response<*>): String {
        val detail = try {
            val body = response.errorBody()?.string()
            if (body.isNullOrBlank()) {
                null
            } else {
                JsonParser.parseString(body)
                    .asJsonObject
                    .get("detail")
                    ?.takeIf { !it.isJsonNull }
                    ?.asString
            }
        } catch (_: Exception) {
            null
        }
        return detail ?: when (response.code()) {
            401 -> "Email/password or sign-in token is invalid."
            409 -> "An account with this email already exists."
            422 -> "Check the information and try again."
            503 -> "Authentication is not configured on the server."
            else -> "Sign-in failed (HTTP ${response.code()})."
        }
    }
}
