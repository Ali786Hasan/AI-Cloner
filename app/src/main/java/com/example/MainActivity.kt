package com.example

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppConstants
import com.example.data.AppDestination
import com.example.data.InstalledAppInfo
import com.example.data.MainTab
import com.example.data.WebSessionConfig
import com.example.ui.components.ProFeatureDialog
import com.example.ui.components.WebClonerTopBar
import com.example.ui.screens.AiTab
import com.example.ui.screens.AppsTab
import com.example.ui.screens.DirectChatScreen
import com.example.ui.screens.FaqScreen
import com.example.ui.screens.GoPremiumScreen
import com.example.ui.screens.SecretTextScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TextRepeaterScreen
import com.example.ui.screens.WebTab
import com.example.ui.screens.WhatsAppTab
import com.example.ui.theme.BackgroundGray
import com.example.ui.theme.BorderLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.ProRed
import com.example.ui.theme.ProRedSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WebClonerTheme
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(EmeraldDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.White.toArgb(), Color.White.toArgb()),
        )
        setContent {
            WebClonerTheme {
                WebClonerApp()
            }
        }
    }
}

private data class BottomNavItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val bottomNavItems = listOf(
    BottomNavItem(
        tab = MainTab.WHATSAPP,
        label = "WhatsApp",
        selectedIcon = Icons.Rounded.Chat,
        unselectedIcon = Icons.Outlined.Chat,
        testTag = "nav_tab_whatsapp",
    ),
    BottomNavItem(
        tab = MainTab.WEB,
        label = "Web",
        selectedIcon = Icons.Rounded.Language,
        unselectedIcon = Icons.Outlined.Language,
        testTag = "nav_tab_web",
    ),
    BottomNavItem(
        tab = MainTab.AI,
        label = "AI",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_ai",
    ),
    BottomNavItem(
        tab = MainTab.APPS,
        label = "Apps",
        selectedIcon = Icons.Rounded.Apps,
        unselectedIcon = Icons.Outlined.Apps,
        testTag = "nav_tab_apps",
    ),
)

@Composable
fun WebClonerApp(
    viewModel: MainViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val copyText: (String, String) -> Unit = { label, value ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        showMessage("$label copied")
    }

    val pasteText: () -> String = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(context).toString()
        } else {
            ""
        }
    }

    val shareText: (String, String) -> Unit = { subject, text ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Share via"))
        }.onFailure {
            Toast.makeText(context, "No app available to share", Toast.LENGTH_SHORT).show()
        }
    }

    val launchSession: (WebSessionConfig) -> Unit = { session ->
        if (session.isPro && !state.isProUnlocked) {
            viewModel.showProDialog(session.title)
        } else {
            runCatching {
                context.startActivity(viewModel.buildSessionIntent(session))
            }.onFailure {
                Toast.makeText(context, "Could not launch ${session.title}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val openInstalledApp: (InstalledAppInfo) -> Unit = { app ->
        val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent != null) {
            runCatching {
                context.startActivity(launchIntent)
            }.onFailure {
                showMessage("Unable to open ${app.label}")
            }
        } else {
            showMessage("${app.label} cannot be opened directly")
        }
    }

    val shareInstalledApp: (InstalledAppInfo) -> Unit = { app ->
        val link = "https://play.google.com/store/apps/details?id=${app.packageName}"
        shareText(app.label, "Check out ${app.label}: $link")
    }

    val openAppInfo: (InstalledAppInfo) -> Unit = { app ->
        val infoIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${app.packageName}")
        }
        runCatching {
            context.startActivity(infoIntent)
        }.onFailure {
            showMessage("Unable to open app info")
        }
    }

    val openWaLink: (String) -> Unit = { url ->
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            showMessage("No app found to open wa.me link")
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val appShareSubject = stringResource(id = R.string.share_app_subject)
    val appShareText = stringResource(id = R.string.share_app_text)

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = state.destination is AppDestination.Home,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SurfaceWhite,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
            ) {
                // Branded Emerald Drawer Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(EmeraldDeep, EmeraldDark, EmeraldPrimary),
                            ),
                        )
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_art),
                                contentDescription = "WebCloner AI logo",
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "WebCloner AI",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Multi-Session Hub • v${AppConstants.APP_VERSION}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldTint,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = "Ad-Free • Isolated WebView Profiles",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                NavigationDrawerItem(
                    label = { Text("Settings") },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    selected = state.destination is AppDestination.Settings,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(AppDestination.Settings)
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = EmeraldTint,
                        selectedIconColor = EmeraldDark,
                        selectedTextColor = EmeraldDeep,
                    ),
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .testTag("drawer_settings_item"),
                )

                NavigationDrawerItem(
                    label = { Text("FAQ") },
                    icon = { Icon(Icons.Rounded.HelpOutline, contentDescription = null) },
                    selected = state.destination is AppDestination.Faq,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(AppDestination.Faq)
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = EmeraldTint,
                        selectedIconColor = EmeraldDark,
                        selectedTextColor = EmeraldDeep,
                    ),
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .testTag("drawer_faq_item"),
                )

                NavigationDrawerItem(
                    label = { Text("Share") },
                    icon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        shareText(appShareSubject, appShareText)
                    },
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .testTag("drawer_share_item"),
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    color = BorderLight,
                )

                NavigationDrawerItem(
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Go Premium", fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(50), color = ProRed) {
                                Text(
                                    text = AppConstants.PRO_PRICE,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = ProRed,
                        )
                    },
                    selected = state.destination is AppDestination.GoPremium,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(AppDestination.GoPremium)
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = ProRedSoft.copy(alpha = 0.45f),
                        selectedContainerColor = ProRedSoft,
                        unselectedTextColor = TextPrimary,
                        selectedTextColor = ProRed,
                    ),
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .testTag("drawer_premium_item"),
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "bKash: ${AppConstants.BKASH_NUMBER}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                )
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BackgroundGray,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (state.destination is AppDestination.Home) {
                    val subtitle = when (state.selectedTab) {
                        MainTab.WHATSAPP -> "WhatsApp Web & Tools"
                        MainTab.WEB -> "Social & Email Sessions"
                        MainTab.AI -> "AI Web Assistants"
                        MainTab.APPS -> "Installed App Manager"
                    }
                    WebClonerTopBar(
                        title = "WebCloner AI",
                        subtitle = subtitle,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onProClick = { viewModel.navigateTo(AppDestination.GoPremium) },
                    )
                }
            },
            bottomBar = {
                if (state.destination is AppDestination.Home) {
                    Surface(
                        color = SurfaceWhite,
                        shadowElevation = 6.dp,
                    ) {
                        Column {
                            HorizontalDivider(color = BorderLight, thickness = 1.dp)
                            NavigationBar(
                                containerColor = SurfaceWhite,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                bottomNavItems.forEach { item ->
                                    val selected = state.selectedTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = EmeraldDark,
                                            selectedTextColor = EmeraldDark,
                                            indicatorColor = EmeraldSoft,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary,
                                        ),
                                        modifier = Modifier.testTag(item.testTag),
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AnimatedContent(
                    targetState = state.destination,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
                    },
                    label = "destination_transition",
                ) { destination ->
                    when (destination) {
                        AppDestination.Home -> {
                            AnimatedContent(
                                targetState = state.selectedTab,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
                                },
                                label = "tab_transition",
                            ) { tab ->
                                when (tab) {
                                    MainTab.WHATSAPP -> WhatsAppTab(
                                        onLaunchSession = launchSession,
                                        onOpenSecretText = { viewModel.navigateTo(AppDestination.SecretText) },
                                        onOpenTextRepeater = { viewModel.navigateTo(AppDestination.TextRepeater) },
                                        onOpenDirectChat = { viewModel.navigateTo(AppDestination.DirectChat) },
                                    )

                                    MainTab.WEB -> WebTab(
                                        onLaunchSession = launchSession,
                                    )

                                    MainTab.AI -> AiTab(
                                        onLaunchSession = launchSession,
                                    )

                                    MainTab.APPS -> AppsTab(
                                        apps = state.installedApps,
                                        isLoading = state.isLoadingApps,
                                        query = state.appsQuery,
                                        showSystemApps = state.showSystemApps,
                                        onQueryChange = viewModel::updateAppsQuery,
                                        onToggleSystemApps = viewModel::toggleShowSystemApps,
                                        onRefresh = viewModel::refreshInstalledApps,
                                        onOpenApp = openInstalledApp,
                                        onShareApp = shareInstalledApp,
                                        onInfoApp = openAppInfo,
                                    )
                                }
                            }
                        }

                        AppDestination.SecretText -> SecretTextScreen(
                            onBack = viewModel::navigateBackHome,
                            onCopy = { text -> copyText("Text", text) },
                            onPaste = pasteText,
                            onShare = { text -> shareText("Secret Text", text) },
                        )

                        AppDestination.TextRepeater -> TextRepeaterScreen(
                            onBack = viewModel::navigateBackHome,
                            onCopy = { text -> copyText("Repeated text", text) },
                            onShare = { text -> shareText("Repeated Text", text) },
                        )

                        AppDestination.DirectChat -> DirectChatScreen(
                            onBack = viewModel::navigateBackHome,
                            onOpenWaLink = openWaLink,
                            onCopyLink = { link -> copyText("wa.me link", link) },
                        )

                        AppDestination.GoPremium -> GoPremiumScreen(
                            onBack = viewModel::navigateBackHome,
                            onCopyBkash = { copyText("bKash number", AppConstants.BKASH_NUMBER) },
                        )

                        AppDestination.Settings -> SettingsScreen(
                            settings = state.settings,
                            onBack = viewModel::navigateBackHome,
                            onDesktopModeChange = viewModel::updateDesktopModeDefault,
                            onThirdPartyCookiesChange = viewModel::updateThirdPartyCookies,
                            onConfirmExitChange = viewModel::updateConfirmBeforeExit,
                            onClearAllSessions = {
                                viewModel.markClearAllSessions()
                                runCatching {
                                    CookieManager.getInstance().removeAllCookies(null)
                                    CookieManager.getInstance().flush()
                                    WebStorage.getInstance().deleteAllData()
                                }
                                showMessage("All WebView sessions scheduled to reset")
                            },
                        )

                        AppDestination.Faq -> FaqScreen(
                            onBack = viewModel::navigateBackHome,
                        )
                    }
                }
            }
        }
    }

    val pendingProName = state.pendingProFeatureName
    if (pendingProName != null) {
        ProFeatureDialog(
            featureName = pendingProName,
            onDismiss = viewModel::dismissProDialog,
            onCopyBkash = { copyText("bKash number", AppConstants.BKASH_NUMBER) },
            onGoPremium = viewModel::openGoPremiumFromDialog,
        )
    }
}
