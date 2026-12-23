package com.example.ui.webview

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AppConstants
import com.example.ui.theme.BackgroundGray
import com.example.ui.theme.BorderLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ProRedDark
import com.example.ui.theme.ProRedSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WebClonerTheme

abstract class BaseWebViewActivity : ComponentActivity() {

    protected abstract val sessionDirectorySuffix: String
    protected abstract val defaultUrl: String
    protected abstract val defaultTitle: String
    protected abstract val defaultDesktopMode: Boolean

    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null
    private var webViewRef: WebView? = null
    private val destroyedWebViews = mutableSetOf<WebView>()

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val callback = fileUploadCallback ?: return@registerForActivityResult
        fileUploadCallback = null

        val uris: Array<Uri>? = if (result.resultCode == RESULT_OK && result.data != null) {
            val data = result.data!!
            val clipData = data.clipData
            when {
                clipData != null && clipData.itemCount > 0 -> {
                    Array(clipData.itemCount) { index -> clipData.getItemAt(index).uri }
                }
                data.data != null -> arrayOf(data.data!!)
                else -> WebChromeClient.FileChooserParams.parseResult(result.resultCode, data)
            }
        } else {
            null
        }
        callback.onReceiveValue(uris)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called BEFORE super.onCreate() / any WebView initialization in this process
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                WebView.setDataDirectorySuffix(sessionDirectorySuffix)
            } catch (_: IllegalStateException) {
                // Suffix already initialized for this process
            }
        }

        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(EmeraldDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.White.toArgb(), Color.White.toArgb()),
        )

        val initialUrl = intent.getStringExtra(AppConstants.EXTRA_URL).orEmpty().ifBlank { defaultUrl }
        val sessionTitle = intent.getStringExtra(AppConstants.EXTRA_TITLE).orEmpty().ifBlank { defaultTitle }
        val initialDesktopMode = intent.getBooleanExtra(AppConstants.EXTRA_DESKTOP_MODE, defaultDesktopMode)
        val acceptThirdPartyCookies = intent.getBooleanExtra(AppConstants.EXTRA_THIRD_PARTY_COOKIES, true)
        val confirmBeforeExit = intent.getBooleanExtra(AppConstants.EXTRA_CONFIRM_EXIT, false)
        val clearToken = intent.getLongExtra(AppConstants.EXTRA_CLEAR_TOKEN, 0L)

        maybeApplyPendingClear(clearToken)

        setContent {
            WebClonerTheme {
                WebViewSessionScreen(
                    title = sessionTitle,
                    initialUrl = initialUrl,
                    sessionTag = sessionDirectorySuffix,
                    initialDesktopMode = initialDesktopMode,
                    acceptThirdPartyCookies = acceptThirdPartyCookies,
                    confirmBeforeExit = confirmBeforeExit,
                    onWebViewCreated = { webView ->
                        webViewRef = webView
                    },
                    onWebViewReleased = { webView ->
                        destroyWebViewSafely(webView)
                    },
                    onFileChooser = { callback, params ->
                        handleFileChooser(callback, params)
                    },
                    onClearSession = { clearCurrentSession(initialUrl) },
                    onCopyUrl = { url -> copyToClipboard(url) },
                    onOpenExternal = { url -> openExternally(url) },
                    onClose = { finish() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val wv = webViewRef ?: return
        if (wv !in destroyedWebViews) {
            runCatching { wv.onResume() }
        }
    }

    override fun onPause() {
        val wv = webViewRef
        if (wv != null && wv !in destroyedWebViews) {
            runCatching {
                wv.onPause()
                CookieManager.getInstance().flush()
            }
        }
        super.onPause()
    }

    private fun destroyWebViewSafely(webView: WebView) {
        if (!destroyedWebViews.add(webView)) return
        if (webViewRef === webView) {
            webViewRef = null
        }
        runCatching {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.stopLoading()
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.loadUrl("about:blank")
            webView.clearHistory()
            webView.removeAllViews()
            webView.destroy()
        }
    }

    private fun maybeApplyPendingClear(incomingToken: Long) {
        if (incomingToken <= 0L) return
        val prefs = getSharedPreferences("session_state_$sessionDirectorySuffix", Context.MODE_PRIVATE)
        val lastApplied = prefs.getLong(KEY_LAST_CLEAR_TOKEN, 0L)
        if (incomingToken > lastApplied) {
            clearCookiesAndStorage()
            prefs.edit().putLong(KEY_LAST_CLEAR_TOKEN, incomingToken).apply()
        }
    }

    private fun clearCurrentSession(reloadUrl: String) {
        clearCookiesAndStorage()
        val wv = webViewRef
        if (wv != null && wv !in destroyedWebViews) {
            runCatching {
                wv.clearCache(true)
                wv.clearFormData()
                wv.clearHistory()
                wv.loadUrl(reloadUrl)
            }
        }
        Toast.makeText(this, "Session data cleared", Toast.LENGTH_SHORT).show()
    }

    private fun clearCookiesAndStorage() {
        runCatching {
            CookieManager.getInstance().apply {
                removeAllCookies(null)
                flush()
            }
            WebStorage.getInstance().deleteAllData()
        }
    }

    private fun handleFileChooser(
        callback: ValueCallback<Array<Uri>>,
        params: WebChromeClient.FileChooserParams?,
    ): Boolean {
        fileUploadCallback?.onReceiveValue(null)
        fileUploadCallback = callback

        return try {
            val allowMultiple = params?.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
            val rawAcceptTypes = params?.acceptTypes?.filter { it.isNotBlank() }.orEmpty()
            val primaryMime = when {
                rawAcceptTypes.size == 1 && rawAcceptTypes.first().contains("/") -> rawAcceptTypes.first()
                else -> "*/*"
            }

            val contentIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = primaryMime
                if (rawAcceptTypes.size > 1 && rawAcceptTypes.all { it.contains("/") }) {
                    putExtra(Intent.EXTRA_MIME_TYPES, rawAcceptTypes.toTypedArray())
                }
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowMultiple)
            }

            val chooser = Intent.createChooser(contentIntent, "Select file to upload")
            fileChooserLauncher.launch(chooser)
            true
        } catch (_: Exception) {
            fileUploadCallback = null
            Toast.makeText(this, "Unable to open file picker", Toast.LENGTH_SHORT).show()
            false
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Session URL", text))
        Toast.makeText(this, "URL copied", Toast.LENGTH_SHORT).show()
    }

    private fun openExternally(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No browser app found", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        fileUploadCallback?.onReceiveValue(null)
        fileUploadCallback = null
        webViewRef?.let { destroyWebViewSafely(it) }
        destroyedWebViews.clear()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "BaseWebViewActivity"
        private const val KEY_LAST_CLEAR_TOKEN = "last_clear_token"
        const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

        fun logRendererGone(suffix: String, detail: RenderProcessGoneDetail?) {
            val crashed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                detail?.didCrash() == true
            } else {
                true
            }
            Log.w(TAG, "WebView renderer gone for $suffix (didCrash=$crashed); recovering cleanly.")
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun WebViewSessionScreen(
    title: String,
    initialUrl: String,
    sessionTag: String,
    initialDesktopMode: Boolean,
    acceptThirdPartyCookies: Boolean,
    confirmBeforeExit: Boolean,
    onWebViewCreated: (WebView) -> Unit,
    onWebViewReleased: (WebView) -> Unit,
    onFileChooser: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams?) -> Boolean,
    onClearSession: () -> Unit,
    onCopyUrl: (String) -> Unit,
    onOpenExternal: (String) -> Unit,
    onClose: () -> Unit,
) {
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var desktopMode by remember { mutableStateOf(initialDesktopMode) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    // Renderer recovery & error states
    var rendererCrashed by remember { mutableStateOf(false) }
    var rendererCrashCount by remember { mutableIntStateOf(0) }
    var useSoftwareLayer by remember { mutableStateOf(false) }
    var sessionInstanceKey by remember { mutableIntStateOf(0) }
    var loadErrorText by remember { mutableStateOf<String?>(null) }

    val recreateSession: (Boolean) -> Unit = { softwareMode ->
        useSoftwareLayer = softwareMode
        loadErrorText = null
        rendererCrashed = false
        progress = 0
        isLoading = true
        webViewInstance = null
        sessionInstanceKey += 1
    }

    val handleBack: () -> Unit = {
        val wv = webViewInstance
        if (!rendererCrashed && wv != null && wv.canGoBack()) {
            wv.goBack()
        } else if (confirmBeforeExit) {
            showExitDialog = true
        } else {
            onClose()
        }
    }

    BackHandler(onBack = handleBack)

    DisposableEffect(Unit) {
        onDispose {
            runCatching { CookieManager.getInstance().flush() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        // Emerald Top App Toolbar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(EmeraldDeep, EmeraldDark, EmeraldPrimary),
                    ),
                )
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = handleBack,
                    modifier = Modifier.testTag("webview_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = runCatching { Uri.parse(currentUrl).host }.getOrNull() ?: sessionTag,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                        color = EmeraldSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = {
                        val nextDesktop = !desktopMode
                        desktopMode = nextDesktop
                        if (rendererCrashed) {
                            recreateSession(useSoftwareLayer)
                        } else {
                            webViewInstance?.apply {
                                settings.userAgentString = if (nextDesktop) {
                                    BaseWebViewActivity.DESKTOP_USER_AGENT
                                } else {
                                    null
                                }
                                loadErrorText = null
                                reload()
                            }
                        }
                    },
                    modifier = Modifier.testTag("webview_desktop_toggle"),
                ) {
                    Icon(
                        imageVector = if (desktopMode) Icons.Rounded.DesktopWindows else Icons.Rounded.Smartphone,
                        contentDescription = if (desktopMode) "Switch to mobile mode" else "Switch to desktop mode",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                IconButton(
                    onClick = {
                        if (rendererCrashed) {
                            recreateSession(useSoftwareLayer)
                        } else {
                            loadErrorText = null
                            webViewInstance?.reload()
                        }
                    },
                    modifier = Modifier.testTag("webview_reload_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reload page",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("webview_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Session options",
                            tint = Color.White,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Copy URL") },
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onCopyUrl(currentUrl)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Open in Browser") },
                            leadingIcon = { Icon(Icons.Rounded.OpenInBrowser, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenExternal(currentUrl)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Clear Session Data") },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                if (rendererCrashed) {
                                    onClearSession()
                                    recreateSession(useSoftwareLayer)
                                } else {
                                    onClearSession()
                                }
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Close Session") },
                            leadingIcon = { Icon(Icons.Rounded.Close, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onClose()
                            },
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = !rendererCrashed && isLoading && progress < 100) {
            LinearProgressIndicator(
                progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = EmeraldPrimary,
                trackColor = EmeraldSoft,
            )
        }

        if (rendererCrashed) {
            RendererRecoveryCard(
                title = title,
                message = "The web renderer stopped unexpectedly. You can restart this session safely or open the page in your browser.",
                useSoftwareLayer = useSoftwareLayer,
                onReload = { recreateSession(useSoftwareLayer) },
                onToggleSoftwareReload = { recreateSession(!useSoftwareLayer) },
                onOpenExternal = { onOpenExternal(currentUrl) },
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                key(sessionInstanceKey) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            WebView(context).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )

                                // Fallback to software layer if hardware acceleration triggered a renderer crash
                                if (useSoftwareLayer) {
                                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                }

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    setRendererPriorityPolicy(
                                        WebView.RENDERER_PRIORITY_IMPORTANT,
                                        true,
                                    )
                                }

                                runCatching {
                                    val cookieManager = CookieManager.getInstance()
                                    cookieManager.setAcceptCookie(true)
                                    cookieManager.setAcceptThirdPartyCookies(this, acceptThirdPartyCookies)
                                }

                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    allowFileAccess = true
                                    allowContentAccess = true
                                    loadWithOverviewMode = true
                                    useWideViewPort = true
                                    builtInZoomControls = true
                                    displayZoomControls = false
                                    setSupportMultipleWindows(false)
                                    javaScriptCanOpenWindowsAutomatically = true
                                    mediaPlaybackRequiresUserGesture = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    if (desktopMode) {
                                        userAgentString = BaseWebViewActivity.DESKTOP_USER_AGENT
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        isLoading = true
                                        loadErrorText = null
                                        if (!url.isNullOrBlank() && url != "about:blank") {
                                            currentUrl = url
                                        }
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                        progress = 100
                                        if (!url.isNullOrBlank() && url != "about:blank") {
                                            currentUrl = url
                                        }
                                        runCatching { CookieManager.getInstance().flush() }
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?,
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            isLoading = false
                                            loadErrorText = error?.description?.toString()
                                                ?.takeIf { it.isNotBlank() }
                                                ?: "Unable to load this page. Check your connection and try again."
                                        }
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?,
                                    ): Boolean {
                                        BaseWebViewActivity.logRendererGone(sessionTag, detail)
                                        view?.post { onWebViewReleased(view) }
                                        webViewInstance = null
                                        isLoading = false
                                        val nextCount = rendererCrashCount + 1
                                        rendererCrashCount = nextCount
                                        // Automatically retry once in software rendering mode before showing fallback card
                                        if (nextCount == 1 && !useSoftwareLayer) {
                                            recreateSession(true)
                                        } else {
                                            rendererCrashed = true
                                        }
                                        // Returning true prevents Android from killing the app process
                                        return true
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val targetUri = request?.url ?: return false
                                        val scheme = targetUri.scheme?.lowercase().orEmpty()
                                        return if (scheme == "http" || scheme == "https") {
                                            false
                                        } else {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, targetUri))
                                            }
                                            true
                                        }
                                    }
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        progress = newProgress
                                        if (newProgress >= 100) {
                                            isLoading = false
                                        }
                                    }

                                    override fun onShowFileChooser(
                                        webView: WebView?,
                                        filePathCallback: ValueCallback<Array<Uri>>?,
                                        fileChooserParams: FileChooserParams?,
                                    ): Boolean {
                                        if (filePathCallback == null) return false
                                        return onFileChooser(filePathCallback, fileChooserParams)
                                    }
                                }

                                webViewInstance = this
                                onWebViewCreated(this)
                                loadUrl(currentUrl)
                            }
                        },
                        onRelease = { view ->
                            onWebViewReleased(view)
                        },
                    )
                }

                if (loadErrorText != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ProRedSoft),
                        shadowElevation = 4.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = ProRedDark,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = loadErrorText!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    loadErrorText = null
                                    webViewInstance?.reload()
                                },
                            ) {
                                Text("Retry", color = EmeraldDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Close $title?") },
            text = {
                Text("Your login session and cookies will stay saved safely in this isolated container.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onClose()
                }) {
                    Text("Close")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Stay")
                }
            },
        )
    }
}

@Composable
private fun RendererRecoveryCard(
    title: String,
    message: String,
    useSoftwareLayer: Boolean,
    onReload: () -> Unit,
    onToggleSoftwareReload: () -> Unit,
    onOpenExternal: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ProRedSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ProRedDark,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Text(
                    text = "$title Session Interrupted",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onReload,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("webview_recovery_reload"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reload Session")
                }

                OutlinedButton(
                    onClick = onToggleSoftwareReload,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("webview_recovery_mode_toggle"),
                ) {
                    Text(
                        text = if (useSoftwareLayer) "Try Hardware Rendering" else "Try Compatibility Mode",
                        color = TextPrimary,
                    )
                }

                TextButton(
                    onClick = onOpenExternal,
                    modifier = Modifier.testTag("webview_recovery_open_browser"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = null,
                        tint = EmeraldDark,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open in Browser", color = EmeraldDark, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
