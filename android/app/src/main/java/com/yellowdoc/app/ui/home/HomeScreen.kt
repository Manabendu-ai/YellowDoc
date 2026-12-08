package com.yellowdoc.app.ui.home

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableChart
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yellowdoc.app.core.AppContainer
import com.yellowdoc.app.ui.theme.YellowAccent
import com.yellowdoc.app.ui.components.ActionCard
import com.yellowdoc.app.ui.components.LmCard
import com.yellowdoc.app.ui.components.PrimaryButton
import com.yellowdoc.app.ui.settings.ServerSettingsSheet

@Composable
fun HomeScreen(
    container: AppContainer,
    onOpenConvert: () -> Unit,
    onOpenChat: () -> Unit,
) {
    var showSettings by remember { mutableStateOf(false) }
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
            Spacer(Modifier.height(24.dp))

            // ── Brand row ────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(
                        text = "YellowDoc.ai",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Document intelligence",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showSettings = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Server settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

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

            Spacer(Modifier.height(24.dp))

            // ── Server status ────────────────────────────────────────
            LmCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Box(
                        modifier = Modifier.size(8.dp),
                    ) {
                        // Soft glow behind the status dot.
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF55D98C).copy(alpha = 0.25f), CircleShape),
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF55D98C), CircleShape),
                        )
                    }
                    Spacer(Modifier.size(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Connected to",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = host,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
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

            Spacer(Modifier.height(32.dp))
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
    val gradientColors = listOf(
        Color(0xFFD17A61),
        Color(0xFFE39A5B),
        Color(0xFFD8B963),
    )
    val shape = RoundedCornerShape(30.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(colors = gradientColors),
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

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 34.dp, end = 34.dp)
                .size(64.dp)
                .background(Color(0xFF71391F).copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                tint = YellowAccent,
                modifier = Modifier.size(30.dp),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
        ) {
            Text(
                text = "DOCUMENT STUDIO",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF684436),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Your docs,\nin focus.",
                style = MaterialTheme.typography.displaySmall,
                color = Color(0xFF3B2117),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "PDF to Excel, without the busywork.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF5F4132),
                modifier = Modifier.padding(end = 58.dp),
            )
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = "Convert a PDF",
                onClick = onConvert,
                modifier = Modifier.width(190.dp),
            )
        }
    }
}
