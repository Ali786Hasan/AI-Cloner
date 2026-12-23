package com.example.ui.webview

class WhatWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_whatweb"
    override val defaultUrl = "https://web.whatsapp.com"
    override val defaultTitle = "WhatWeb"
    override val defaultDesktopMode = true
}

class MultiWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_multiweb"
    override val defaultUrl = "https://web.whatsapp.com"
    override val defaultTitle = "Multi Web"
    override val defaultDesktopMode = true
}

class WeChatWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_wechat"
    override val defaultUrl = "https://web.wechat.com"
    override val defaultTitle = "WeChat"
    override val defaultDesktopMode = true
}

class TelegramWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_telegram"
    override val defaultUrl = "https://web.telegram.org"
    override val defaultTitle = "Telegram"
    override val defaultDesktopMode = false
}

class FacebookWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_facebook"
    override val defaultUrl = "https://m.facebook.com"
    override val defaultTitle = "Facebook"
    override val defaultDesktopMode = false
}

class TwitterWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_twitter"
    override val defaultUrl = "https://x.com"
    override val defaultTitle = "Twitter"
    override val defaultDesktopMode = false
}

class InstagramWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_instagram"
    override val defaultUrl = "https://www.instagram.com"
    override val defaultTitle = "Instagram"
    override val defaultDesktopMode = false
}

class GmailWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_gmail"
    override val defaultUrl = "https://mail.google.com"
    override val defaultTitle = "Gmail"
    override val defaultDesktopMode = false
}

class ChatGptWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_chatgpt"
    override val defaultUrl = "https://chatgpt.com"
    override val defaultTitle = "ChatGPT Web"
    override val defaultDesktopMode = false
}

class ClaudeWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_claude"
    override val defaultUrl = "https://claude.ai"
    override val defaultTitle = "Claude Web"
    override val defaultDesktopMode = false
}

class GeminiWebActivity : BaseWebViewActivity() {
    override val sessionDirectorySuffix = "web_gemini"
    override val defaultUrl = "https://gemini.google.com"
    override val defaultTitle = "Gemini Web"
    override val defaultDesktopMode = false
}
