package com.yellowdoc.app.core

import android.content.Context
import com.yellowdoc.app.data.repo.AuthRepository
import com.yellowdoc.app.data.repo.YellowRepository

/**
 * Minimal manual dependency container owned by the [Application] instance.
 */
class AppContainer(context: Context) {
    val authSession = AuthSession(context)
    val config = AppConfig(context, onBaseUrlChanged = authSession::clear)
    val repository = YellowRepository(config, authSession)
    val authRepository = AuthRepository(config, authSession)
}
