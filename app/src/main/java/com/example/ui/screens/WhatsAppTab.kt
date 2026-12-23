package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SessionCatalog
import com.example.data.WebSessionConfig
import com.example.ui.components.ActionFeatureCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberBg
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueBg
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVioletBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WhatsAppTab(
    onLaunchSession: (WebSessionConfig) -> Unit,
    onOpenSecretText: () -> Unit,
    onOpenTextRepeater: () -> Unit,
    onOpenDirectChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, EmeraldSoft),
                shadowElevation = 2.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(EmeraldDeep, EmeraldDark, EmeraldPrimary),
                            ),
                        )
                        .padding(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WhatsApp Multi-Session Hub",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Separate browser data directories keep every session signed in independently. No ads.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldTint,
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "WEB SESSIONS",
                badgeText = "2 Sessions",
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .padding(top = 6.dp),
            )
        }

        item {
            ActionFeatureCard(
                title = SessionCatalog.whatWeb.title,
                subtitle = SessionCatalog.whatWeb.subtitle,
                tag = "${SessionCatalog.whatWeb.domain} • ${SessionCatalog.whatWeb.sessionTag}",
                icon = SessionCatalog.whatWeb.icon,
                iconTint = SessionCatalog.whatWeb.iconTint,
                iconBackground = SessionCatalog.whatWeb.iconBackground,
                isPro = SessionCatalog.whatWeb.isPro,
                onClick = { onLaunchSession(SessionCatalog.whatWeb) },
                testTag = "card_whatweb",
                modifier = Modifier.widthIn(max = 640.dp),
            )
        }

        item {
            ActionFeatureCard(
                title = SessionCatalog.multiWeb.title,
                subtitle = SessionCatalog.multiWeb.subtitle,
                tag = "${SessionCatalog.multiWeb.domain} • ${SessionCatalog.multiWeb.sessionTag}",
                icon = SessionCatalog.multiWeb.icon,
                iconTint = SessionCatalog.multiWeb.iconTint,
                iconBackground = SessionCatalog.multiWeb.iconBackground,
                isPro = SessionCatalog.multiWeb.isPro,
                onClick = { onLaunchSession(SessionCatalog.multiWeb) },
                testTag = "card_multiweb",
                modifier = Modifier.widthIn(max = 640.dp),
            )
        }

        item {
            SectionHeader(
                title = "UTILITY TOOLS",
                badgeText = "3 Tools",
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .padding(top = 8.dp),
            )
        }

        item {
            ActionFeatureCard(
                title = "Secret Text",
                subtitle = "Encode or decode private messages with Base64",
                tag = "Base64 Converter",
                icon = Icons.Rounded.LockOpen,
                iconTint = AccentViolet,
                iconBackground = AccentVioletBg,
                isPro = false,
                onClick = onOpenSecretText,
                testTag = "card_secret_text",
                modifier = Modifier.widthIn(max = 640.dp),
            )
        }

        item {
            ActionFeatureCard(
                title = "Text Repeater",
                subtitle = "Repeat any phrase N times with custom spacing",
                tag = "Copy & Share",
                icon = Icons.Rounded.Repeat,
                iconTint = AccentAmber,
                iconBackground = AccentAmberBg,
                isPro = false,
                onClick = onOpenTextRepeater,
                testTag = "card_text_repeater",
                modifier = Modifier.widthIn(max = 640.dp),
            )
        }

        item {
            ActionFeatureCard(
                title = "Direct Chat",
                subtitle = "Start a wa.me chat without saving the phone number",
                tag = "wa.me Launcher",
                icon = Icons.Rounded.MarkChatUnread,
                iconTint = AccentBlue,
                iconBackground = AccentBlueBg,
                isPro = false,
                onClick = onOpenDirectChat,
                testTag = "card_direct_chat",
                modifier = Modifier.widthIn(max = 640.dp),
            )
        }

        item {
            Text(
                text = "Tip: Desktop mode is enabled automatically on WhatWeb and Multi Web for QR code login.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
