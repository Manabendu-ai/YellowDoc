package com.yellowdoc.app.ui.auth

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.yellowdoc.app.R
import com.yellowdoc.app.core.AppConfig
import com.yellowdoc.app.data.repo.AuthRepository
import com.yellowdoc.app.ui.components.GhostButton
import com.yellowdoc.app.ui.components.PrimaryButton
import com.yellowdoc.app.ui.components.grainGradient
import com.yellowdoc.app.ui.settings.ServerSettingsSheet
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    config: AppConfig,
    authRepository: AuthRepository,
    verificationMessage: String? = null,
    onRetryVerification: (suspend () -> Unit)? = null,
) {
    var isSignup by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showServerSettings by remember { mutableStateOf(false) }
    val baseUrl by config.baseUrl.collectAsState()
    val backendHost = remember(baseUrl) { Uri.parse(baseUrl).host ?: baseUrl }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent,
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .grainGradient(
                                highlight = if (isSignup) Color(0xFFB998FF) else Color(0xFFFFA862),
                                midtone = if (isSignup) Color(0xFF62439B) else Color(0xFFA74422),
                                base = Color(0xFF171316),
                            )
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.brand_mark),
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = "YellowDoc.ai",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(Modifier.height(if (isSignup) 36.dp else 66.dp))
                        Text(
                            text = if (isSignup) "Create account" else "Welcome back",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column(modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 24.dp, bottom = 16.dp)) {
                        verificationMessage?.let { message ->
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            onRetryVerification?.let { retry ->
                                TextButton(
                                    onClick = { scope.launch { retry() } },
                                    enabled = !isBusy,
                                    modifier = Modifier.align(Alignment.End),
                                ) {
                                    Text("Retry")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }

                        if (isSignup) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it; errorMessage = null },
                                label = { Text("Full name") },
                                shape = MaterialTheme.shapes.medium,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; errorMessage = null },
                            label = { Text("Email") },
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; errorMessage = null },
                            label = { Text("Password") },
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = if (isSignup) ImeAction.Next else ImeAction.Done,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (isSignup) {
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; errorMessage = null },
                                label = { Text("Confirm password") },
                                shape = MaterialTheme.shapes.medium,
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        errorMessage?.let { message ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(
                            text = if (isBusy) "Please wait…" else if (isSignup) "Create account" else "Sign in",
                            loading = isBusy,
                            onClick = {
                                val validationError = when {
                                    email.isBlank() || password.isBlank() ->
                                        "Enter your email and password."
                                    isSignup && name.isBlank() ->
                                        "Enter your name."
                                    isSignup && password.length < 8 ->
                                        "Use a password with at least 8 characters."
                                    isSignup && password != confirmPassword ->
                                        "The passwords do not match."
                                    else -> null
                                }
                                if (validationError != null) {
                                    errorMessage = validationError
                                    return@PrimaryButton
                                }

                                scope.launch {
                                    isBusy = true
                                    errorMessage = null
                                    val result = if (isSignup) {
                                        authRepository.signup(name, email, password)
                                    } else {
                                        authRepository.login(email, password)
                                    }
                                    result.onFailure {
                                        errorMessage = it.message ?: "Authentication failed."
                                    }
                                    isBusy = false
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(Modifier.height(10.dp))
                        GhostButton(
                            text = "Continue with Google",
                            onClick = {
                                scope.launch {
                                    isBusy = true
                                    errorMessage = null
                                    authRepository.signInWithGoogle(context).onFailure {
                                        errorMessage = it.message ?: "Google sign-in failed."
                                    }
                                    isBusy = false
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                isSignup = !isSignup
                                errorMessage = null
                            },
                            enabled = !isBusy,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) {
                            Text(
                                if (isSignup) "Already have an account? Sign in"
                                else "New to YellowDoc? Create an account",
                            )
                        }
                        TextButton(
                            onClick = { showServerSettings = true },
                            enabled = !isBusy,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) {
                            Text(
                                text = "Server settings · $backendHost",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showServerSettings) {
        ServerSettingsSheet(
            config = config,
            onDismiss = { showServerSettings = false },
            onTestConnection = authRepository::testConnection,
        )
    }
}
