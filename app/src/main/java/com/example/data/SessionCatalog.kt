package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Tag
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberBg
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueBg
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoBg
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentOrangeBg
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPinkBg
import com.example.ui.theme.AccentRose
import com.example.ui.theme.AccentRoseBg
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentSkyBg
import com.example.ui.theme.AccentSlate
import com.example.ui.theme.AccentSlateBg
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.webview.ChatGptWebActivity
import com.example.ui.webview.ClaudeWebActivity
import com.example.ui.webview.FacebookWebActivity
import com.example.ui.webview.GeminiWebActivity
import com.example.ui.webview.GmailWebActivity
import com.example.ui.webview.InstagramWebActivity
import com.example.ui.webview.MultiWebActivity
import com.example.ui.webview.TelegramWebActivity
import com.example.ui.webview.TwitterWebActivity
import com.example.ui.webview.WeChatWebActivity
import com.example.ui.webview.WhatWebActivity

object SessionCatalog {

    val whatWeb = WebSessionConfig(
        id = "whatweb",
        title = "WhatWeb",
        subtitle = "Primary WhatsApp Web session with QR login",
        domain = "web.whatsapp.com",
        url = "https://web.whatsapp.com",
        isPro = false,
        defaultDesktopMode = true,
        icon = Icons.Rounded.Chat,
        iconTint = EmeraldDark,
        iconBackground = EmeraldSoft,
        activityClassName = WhatWebActivity::class.java.name,
        sessionTag = "Session 1",
    )

    val multiWeb = WebSessionConfig(
        id = "multiweb",
        title = "Multi Web",
        subtitle = "Second isolated WhatsApp account session",
        domain = "web.whatsapp.com",
        url = "https://web.whatsapp.com",
        isPro = true,
        defaultDesktopMode = true,
        icon = Icons.Rounded.Groups,
        iconTint = AccentTeal,
        iconBackground = AccentTealBg,
        activityClassName = MultiWebActivity::class.java.name,
        sessionTag = "Session 2",
    )

    val webApps: List<WebSessionConfig> = listOf(
        WebSessionConfig(
            id = "wechat",
            title = "WeChat",
            subtitle = "Isolated desktop web chat",
            domain = "web.wechat.com",
            url = "https://web.wechat.com",
            isPro = false,
            defaultDesktopMode = true,
            icon = Icons.Rounded.Forum,
            iconTint = EmeraldDark,
            iconBackground = EmeraldSoft,
            activityClassName = WeChatWebActivity::class.java.name,
            sessionTag = "Isolated",
        ),
        WebSessionConfig(
            id = "telegram",
            title = "Telegram",
            subtitle = "Fast cloud web messenger",
            domain = "web.telegram.org",
            url = "https://web.telegram.org",
            isPro = false,
            defaultDesktopMode = false,
            icon = Icons.AutoMirrored.Rounded.Send,
            iconTint = AccentSky,
            iconBackground = AccentSkyBg,
            activityClassName = TelegramWebActivity::class.java.name,
            sessionTag = "Isolated",
        ),
        WebSessionConfig(
            id = "facebook",
            title = "Facebook",
            subtitle = "Feed, pages & messages",
            domain = "m.facebook.com",
            url = "https://m.facebook.com",
            isPro = false,
            defaultDesktopMode = false,
            icon = Icons.Rounded.Public,
            iconTint = AccentBlue,
            iconBackground = AccentBlueBg,
            activityClassName = FacebookWebActivity::class.java.name,
            sessionTag = "Isolated",
        ),
        WebSessionConfig(
            id = "twitter",
            title = "Twitter",
            subtitle = "Posts, replies & trends",
            domain = "x.com",
            url = "https://x.com",
            isPro = true,
            defaultDesktopMode = false,
            icon = Icons.Rounded.Tag,
            iconTint = AccentSlate,
            iconBackground = AccentSlateBg,
            activityClassName = TwitterWebActivity::class.java.name,
            sessionTag = "Isolated",
        ),
        WebSessionConfig(
            id = "instagram",
            title = "Instagram",
            subtitle = "Reels, DMs & stories",
            domain = "instagram.com",
            url = "https://www.instagram.com",
            isPro = true,
            defaultDesktopMode = false,
            icon = Icons.Rounded.CameraAlt,
            iconTint = AccentPink,
            iconBackground = AccentPinkBg,
            activityClassName = InstagramWebActivity::class.java.name,
            sessionTag = "Isolated",
        ),
        WebSessionConfig(
            id = "gmail",
            title = "Gmail",
            subtitle = "Separate inbox workspace",
            domain = "mail.google.com",
            url = "https://mail.google.com",
            isPro = true,
            defaultDesktopMode = false,
            icon = Icons.Rounded.Mail,
            iconTint = AccentRose,
            iconBackground = AccentRoseBg,
            activityClassName = GmailWebActivity::class.java.name,
            sessionTag = "Isolated",
        ),
    )

    val aiApps: List<WebSessionConfig> = listOf(
        WebSessionConfig(
            id = "chatgpt",
            title = "ChatGPT Web",
            subtitle = "Conversations, coding & file analysis in a dedicated browser session",
            domain = "chatgpt.com",
            url = "https://chatgpt.com",
            isPro = false,
            defaultDesktopMode = false,
            icon = Icons.Rounded.SmartToy,
            iconTint = EmeraldDark,
            iconBackground = EmeraldSoft,
            activityClassName = ChatGptWebActivity::class.java.name,
            sessionTag = "AI Session",
        ),
        WebSessionConfig(
            id = "claude",
            title = "Claude Web",
            subtitle = "Long-context writing, research & artifacts in an isolated workspace",
            domain = "claude.ai",
            url = "https://claude.ai",
            isPro = true,
            defaultDesktopMode = false,
            icon = Icons.Rounded.Psychology,
            iconTint = AccentOrange,
            iconBackground = AccentOrangeBg,
            activityClassName = ClaudeWebActivity::class.java.name,
            sessionTag = "AI Session",
        ),
        WebSessionConfig(
            id = "gemini",
            title = "Gemini Web",
            subtitle = "Multimodal answers, brainstorming & web-connected assistant",
            domain = "gemini.google.com",
            url = "https://gemini.google.com",
            isPro = false,
            defaultDesktopMode = false,
            icon = Icons.Rounded.AutoAwesome,
            iconTint = AccentIndigo,
            iconBackground = AccentIndigoBg,
            activityClassName = GeminiWebActivity::class.java.name,
            sessionTag = "AI Session",
        ),
    )

    val faqItems: List<FaqItem> = listOf(
        FaqItem(
            question = "How do separate WebView sessions work?",
            answer = "Every web app (including WhatWeb and Multi Web) launches in its own dedicated Android process with a unique data directory suffix. Cookies, login tokens, local storage, and cache stay completely isolated between accounts.",
        ),
        FaqItem(
            question = "Why does WhatsApp Web show a desktop page?",
            answer = "WhatsApp Web requires a desktop browser user-agent to display the QR linking code. WhatWeb, Multi Web, and WeChat enable Desktop Mode automatically, and you can toggle Desktop or Mobile view anytime from the WebView toolbar.",
        ),
        FaqItem(
            question = "Can I upload photos and files inside WebView?",
            answer = "Yes. All sessions support JavaScript, cookies, and file upload through Android's built-in file picker without requiring broad storage permissions.",
        ),
        FaqItem(
            question = "How does PRO pricing and bKash payment work?",
            answer = "PRO unlocks Multi Web, Twitter, Instagram, Gmail, and Claude Web. Payment is a one-time 150 BDT via bKash to 01719359646. This app does not use Google Play in-app purchases or show ads.",
        ),
        FaqItem(
            question = "How does Direct Chat open a conversation?",
            answer = "Direct Chat builds an official wa.me link with your country code, phone number, and optional message so you can start chatting without saving the contact to your phonebook.",
        ),
        FaqItem(
            question = "Are there any ads or tracking?",
            answer = "No. WebCloner AI is completely ad-free and stores your preferences locally on your device.",
        ),
    )

    val proFeatures: List<String> = listOf(
        "Multi Web — run a second isolated WhatsApp account",
        "Twitter Web (x.com) in its own session",
        "Instagram Web with cookies & media upload",
        "Gmail Web separate inbox container",
        "Claude Web isolated AI workspace",
        "100% ad-free experience across all tools",
    )
}
