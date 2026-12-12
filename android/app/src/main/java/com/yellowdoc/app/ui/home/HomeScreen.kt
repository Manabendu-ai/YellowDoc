package com.yellowdoc.app.ui.home

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yellowdoc.app.R
import com.yellowdoc.app.core.AppContainer
import com.yellowdoc.app.data.model.AuthUser
import com.yellowdoc.app.ui.components.ActionCard
import com.yellowdoc.app.ui.components.LmCard
import com.yellowdoc.app.ui.components.grainGradient
import com.yellowdoc.app.ui.settings.ServerSettingsSheet
import com.yellowdoc.app.ui.theme.Apricot
import com.yellowdoc.app.ui.theme.Sky

@Composable
fun HomeScreen(
    container: AppContainer,
    user: AuthUser,
    onLogout: () -> Unit,
    onOpenConvert: () -> Unit,
    onOpenChat: () -> Unit,
) {
    var showSettings by remember { mutableStateOf(false) }
    var showProfileMenu by remember { mutableStateOf(false) }
    val baseUrl by container.config.baseUrl.collectAsStateWithLifecycle()
    val host = remember(baseUrl) { Uri.parse(baseUrl).host ?: baseUrl }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 12.dp),
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.brand_mark),
                    contentDescription = "YellowDoc logo",
                    modifier = Modifier.size(42.dp),
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    text = "YellowDoc.ai",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showSettings = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Server settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(onClick = { showProfileMenu = true }) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = user.name.trim().firstOrNull()?.uppercase() ?: "?",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showProfileMenu,
                        onDismissRequest = { showProfileMenu = false },
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Sign out") },
                            onClick = {
                                showProfileMenu = false
                                onLogout()
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            DocumentStudioHero(onConvert = onOpenConvert)

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard(
                    icon = Icons.Outlined.Forum,
                    title = "Ask your docs",
                    accent = Sky,
                    subtitle = "Get a quick answer",
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f),
                )
                ActionCard(
                    icon = Icons.Outlined.TableChart,
                    title = "PDF to Excel",
                    accent = Apricot,
                    subtitle = "Create a workbook",
                    onClick = onOpenConvert,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(20.dp))

            LmCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Server address",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = host,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit server address",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showSettings) {
        ServerSettingsSheet(
            config = container.config,
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun DocumentStudioHero(onConvert: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 258.dp)
            .clip(RoundedCornerShape(28.dp))
            .grainGradient(
                highlight = Color(0xFFFFAC60),
                midtone = Color(0xFFB74C24),
                base = Color(0xFF18100E),
            )
            .clickable(role = Role.Button, onClickLabel = "Open PDF to Excel", onClick = onConvert)
            .padding(22.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            text = "Document\nstudio",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tap to convert a PDF to Excel",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
