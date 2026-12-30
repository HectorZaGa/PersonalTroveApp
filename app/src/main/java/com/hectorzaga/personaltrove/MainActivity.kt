package com.hectorzaga.personaltrove

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hectorzaga.personaltrove.data.ThemeMode
import com.hectorzaga.personaltrove.ui.AppTab
import com.hectorzaga.personaltrove.ui.MainViewModel
import com.hectorzaga.personaltrove.ui.components.AppUpdateDialog
import com.hectorzaga.personaltrove.ui.screens.AlternativesScreen
import com.hectorzaga.personaltrove.ui.screens.CollectionsScreen
import com.hectorzaga.personaltrove.ui.screens.ExploreScreen
import com.hectorzaga.personaltrove.ui.screens.SettingsScreen
import com.hectorzaga.personaltrove.ui.theme.PersonalTroveTheme
import com.hectorzaga.personaltrove.ui.theme.TroveTheme
import com.hectorzaga.personaltrove.update.AppUpdateManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PersonalTroveAppRoot(
                onSystemBarsStyle = { isDark ->
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun PersonalTroveAppRoot(
    onSystemBarsStyle: (Boolean) -> Unit,
    vm: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appearance by vm.appearance.collectAsState()
    val currentTab by vm.currentTab.collectAsState()
    val exploreState by vm.exploreState.collectAsState()
    val syncState by vm.syncState.collectAsState()
    val syncConfig by vm.syncConfig.collectAsState()
    val tokenPreview by vm.tokenPreview.collectAsState()
    val updateState by AppUpdateManager.state.collectAsState()

    val isDark = when (appearance.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    LaunchedEffect(Unit) {
        AppUpdateManager.checkForUpdatesOnStartup(context, BuildConfig.BASE_VERSION_NAME)
    }

    SideEffect {
        onSystemBarsStyle(isDark)
    }

    PersonalTroveTheme(
        darkTheme = isDark,
        pureBlackOled = appearance.pureBlackOled,
        dynamicColor = appearance.dynamicColor,
        customAccent = Color(appearance.accentHex)
    ) {
        val colors = TroveTheme.colors
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.canvas,
            bottomBar = {
                NavigationBar(
                    containerColor = colors.surfaceCard,
                    contentColor = colors.textPrimary
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val icon = when (tab) {
                            AppTab.EXPLORE -> Icons.Outlined.Explore
                            AppTab.COLLECTIONS -> Icons.Outlined.Apps
                            AppTab.ALTERNATIVES -> Icons.Outlined.SwapHoriz
                            AppTab.SETTINGS -> Icons.Outlined.Settings
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { vm.selectTab(tab) },
                            icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                            label = { Text(text = tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.accentContent,
                                selectedTextColor = colors.accentContent,
                                indicatorColor = colors.accentSoft,
                                unselectedIconColor = colors.textMuted,
                                unselectedTextColor = colors.textMuted
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            val contentModifier = Modifier.padding(innerPadding)
            when (currentTab) {
                AppTab.EXPLORE -> ExploreScreen(
                    state = exploreState,
                    syncState = syncState,
                    onSelectCollection = { vm.selectCollection(it) },
                    onSearchChange = vm::updateSearchQuery,
                    onToggleTag = { vm.toggleTag(it) },
                    onClearTags = vm::clearSelectedTags,
                    onClearAllFilters = vm::clearAllFilters,
                    onTagFilterTabChange = vm::setTagFilterTab,
                    onTagSearchChange = vm::updateTagSearchQuery,
                    onToggleFiltersExpanded = vm::toggleFiltersExpanded,
                    onSyncNow = { vm.syncNow(force = false) },
                    modifier = contentModifier
                )

                AppTab.COLLECTIONS -> CollectionsScreen(
                    collections = exploreState.catalog.collections,
                    totalUniqueRepos = exploreState.catalog.uniqueRepoCount,
                    onSelectCollection = { vm.selectCollection(it, switchToExplore = true) },
                    modifier = contentModifier
                )

                AppTab.ALTERNATIVES -> AlternativesScreen(
                    alternatives = exploreState.catalog.alternatives,
                    onSelectAlternative = { vm.selectExclusiveTag(it, switchToExplore = true) },
                    modifier = contentModifier
                )

                AppTab.SETTINGS -> SettingsScreen(
                    appearance = appearance,
                    syncConfig = syncConfig,
                    syncState = syncState,
                    catalog = exploreState.catalog,
                    tokenPreview = tokenPreview,
                    updateState = updateState,
                    onSavePat = vm::savePatToken,
                    onClearPat = vm::clearPatToken,
                    onUpdateSyncConfig = vm::updateSyncConfig,
                    onSyncNow = vm::syncNow,
                    onCheckUpdates = {
                        scope.launch {
                            AppUpdateManager.checkForUpdates(
                                context = context,
                                currentVersion = BuildConfig.BASE_VERSION_NAME,
                                openModalIfFound = true
                            )
                        }
                    },
                    onOpenUpdateModal = AppUpdateManager::openUpdateModal,
                    onThemeModeChange = vm::updateThemeMode,
                    onPureBlackChange = vm::updatePureBlackOled,
                    onDynamicColorChange = vm::updateDynamicColor,
                    onAccentChange = vm::updateAccentHex,
                    modifier = contentModifier
                )
            }
        }

        AppUpdateDialog(
            state = updateState,
            onDownloadAndInstall = { rel ->
                scope.launch { AppUpdateManager.downloadAndInstall(context, rel) }
            },
            onInstallReady = { ready ->
                AppUpdateManager.launchApkInstaller(context, ready.apkFile)
            },
            onOpenUnknownAppsSettings = {
                AppUpdateManager.clearInstallPermissionPrompt()
                AppUpdateManager.openInstallUnknownAppsSettings(context)
            },
            onDismiss = AppUpdateManager::dismissModalRemindLater
        )
    }
}
