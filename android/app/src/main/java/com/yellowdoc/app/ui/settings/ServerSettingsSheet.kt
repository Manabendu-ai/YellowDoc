package com.yellowdoc.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yellowdoc.app.core.AppConfig
import com.yellowdoc.app.ui.components.PrimaryButton
import com.yellowdoc.app.ui.components.SectionLabel
import kotlinx.coroutines.launch

/**
 * Bottom sheet for pointing the app at the FastAPI server.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSettingsSheet(
    config: AppConfig,
    onDismiss: () -> Unit,
    onTestConnection: (suspend (String) -> Result<Unit>)? = null,
) {
    val scope = rememberCoroutineScope()
    var value by remember { mutableStateOf(config.currentBaseUrl) }
    var isTesting by remember { mutableStateOf(false) }
    var connectionMessage by remember { mutableStateOf<String?>(null) }
    var connectionSucceeded by remember { mutableStateOf<Boolean?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            SectionLabel(text = "Settings")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Server address",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Enter the address this device can reach. The backend must be running on port 8000.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = value,
                onValueChange = {
                    value = it
                    connectionMessage = null
                    connectionSucceeded = null
                },
                label = { Text("Base URL") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = false,
                    onClick = {
                        value = AppConfig.DEFAULT_BASE_URL
                        connectionMessage = null
                        connectionSucceeded = null
                    },
                    label = { Text("Android emulator") },
                )
            }

            if (onTestConnection != null) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isTesting = true
                            connectionMessage = null
                            connectionSucceeded = null
                            onTestConnection(value).fold(
                                onSuccess = {
                                    connectionSucceeded = true
                                    connectionMessage = "YellowDoc backend is reachable."
                                },
                                onFailure = {
                                    connectionSucceeded = false
                                    connectionMessage = it.message
                                        ?: "Could not connect to the backend."
                                },
                            )
                            isTesting = false
                        }
                    },
                    enabled = !isTesting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (isTesting) "Testing connection…" else "Test connection")
                }
                connectionMessage?.let { message ->
                    Text(
                        text = message,
                        color = if (connectionSucceeded == true) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            PrimaryButton(
                text = "Save address",
                onClick = {
                    scope.launch {
                        config.setBaseUrl(value)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}
