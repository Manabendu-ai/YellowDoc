package com.yellowdoc.app.ui.home

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yellowdoc.app.R
import com.yellowdoc.app.core.AppContainer
import com.yellowdoc.app.data.model.AuthUser
import com.yellowdoc.app.ui.components.ActionCard
import com.yellowdoc.app.ui.components.LmCard
import com.yellowdoc.app.ui.components.PrimaryButton
import com.yellowdoc.app.ui.settings.ServerSettingsSheet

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
        containerColor = MaterialTheme.colorScheme.background,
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
                    subtitle = "Get a quick answer",
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f),
                )
                ActionCard(
                    icon = Icons.Outlined.TableChart,
                    title = "PDF to Excel",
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
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(Color(0xFF35A66F), CircleShape),
                    )
                    Spacer(Modifier.size(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Backend",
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
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFD17A61),
                        Color(0xFFE39A5B),
                        Color(0xFFD8B963),
                    ),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            repeat(650) { index ->
                val x = ((index * 73 + index * index * 17 + 19) % 997) / 997f
                val y = ((index * 151 + index * index * 29 + 47) % 991) / 991f
                val alpha = if (index % 3 == 0) 0.075f else 0.045f
                drawCircle(
                    color = (if (index % 2 == 0) Color(0xFF71391F) else Color.White)
                        .copy(alpha = alpha),
                    radius = if (index % 4 == 0) 1.6f else 1.1f,
                    center = Offset(size.width * x, size.height * y),
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(20.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DOCUMENT STUDIO",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF684436),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Your docs,\nin focus.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF3B2117),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "PDF to Excel, without the busywork.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF5F4132),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = "Convert a PDF",
                    onClick = onConvert,
                    modifier = Modifier.width(178.dp),
                )
            }
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.hero_documents),
                contentDescription = "Illustration of a financial document becoming a spreadsheet",
                modifier = Modifier.size(width = 116.dp, height = 150.dp),
            )
        }
    }
}
