package com.hectorzaga.personaltrove.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val pureBlackOled: Boolean = false,
    val dynamicColor: Boolean = false,
    val accentHex: Long = DEFAULT_ACCENT_HEX
) {
    companion object {
        const val DEFAULT_ACCENT_HEX: Long = 0xFF38BDF8L
    }
}

class PreferencesStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _appearance = MutableStateFlow(loadAppearance())
    val appearance: StateFlow<AppearanceSettings> = _appearance.asStateFlow()

    private val _syncConfig = MutableStateFlow(loadSyncConfig())
    val syncConfig: StateFlow<SyncConfig> = _syncConfig.asStateFlow()

    fun getEtag(): String? = prefs.getString(KEY_ETAG, null)

    fun setEtag(etag: String?) {
        prefs.edit().putString(KEY_ETAG, etag).apply()
    }

    fun getLastSyncEpochMs(): Long = prefs.getLong(KEY_LAST_SYNC_MS, 0L)

    fun setLastSyncEpochMs(epochMs: Long) {
        prefs.edit().putLong(KEY_LAST_SYNC_MS, epochMs).apply()
    }

    fun updateThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
        _appearance.value = _appearance.value.copy(themeMode = mode)
    }

    fun updatePureBlackOled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PURE_BLACK, enabled).apply()
        _appearance.value = _appearance.value.copy(pureBlackOled = enabled)
    }

    fun updateDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _appearance.value = _appearance.value.copy(dynamicColor = enabled)
    }

    fun updateAccentHex(hex: Long) {
        prefs.edit().putLong(KEY_ACCENT_HEX, hex).apply()
        _appearance.value = _appearance.value.copy(accentHex = hex)
    }

    fun updateSyncConfig(config: SyncConfig) {
        val cleaned = config.copy(
            owner = config.owner.trim().ifEmpty { SyncConfig.DEFAULT_OWNER },
            repo = config.repo.trim().ifEmpty { SyncConfig.DEFAULT_REPO },
            branch = config.branch.trim().ifEmpty { SyncConfig.DEFAULT_BRANCH },
            filePath = config.filePath.trim().removePrefix("/").ifEmpty { SyncConfig.DEFAULT_FILE_PATH }
        )
        prefs.edit()
            .putString(KEY_OWNER, cleaned.owner)
            .putString(KEY_REPO, cleaned.repo)
            .putString(KEY_BRANCH, cleaned.branch)
            .putString(KEY_FILE_PATH, cleaned.filePath)
            .putBoolean(KEY_AUTO_SYNC, cleaned.autoSyncEnabled)
            .putLong(KEY_AUTO_SYNC_HOURS, cleaned.autoSyncIntervalHours)
            .putBoolean(KEY_WIFI_ONLY, cleaned.wifiOnly)
            .apply()
        _syncConfig.value = cleaned
    }

    private fun loadAppearance(): AppearanceSettings = AppearanceSettings(
        themeMode = ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.key)),
        pureBlackOled = prefs.getBoolean(KEY_PURE_BLACK, false),
        dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false),
        accentHex = prefs.getLong(KEY_ACCENT_HEX, AppearanceSettings.DEFAULT_ACCENT_HEX)
    )

    private fun loadSyncConfig(): SyncConfig = SyncConfig(
        owner = prefs.getString(KEY_OWNER, SyncConfig.DEFAULT_OWNER) ?: SyncConfig.DEFAULT_OWNER,
        repo = prefs.getString(KEY_REPO, SyncConfig.DEFAULT_REPO) ?: SyncConfig.DEFAULT_REPO,
        branch = prefs.getString(KEY_BRANCH, SyncConfig.DEFAULT_BRANCH) ?: SyncConfig.DEFAULT_BRANCH,
        filePath = prefs.getString(KEY_FILE_PATH, SyncConfig.DEFAULT_FILE_PATH) ?: SyncConfig.DEFAULT_FILE_PATH,
        autoSyncEnabled = prefs.getBoolean(KEY_AUTO_SYNC, true),
        autoSyncIntervalHours = prefs.getLong(KEY_AUTO_SYNC_HOURS, 12L),
        wifiOnly = prefs.getBoolean(KEY_WIFI_ONLY, true)
    )

    companion object {
        private const val PREFS_NAME = "personal_trove_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_PURE_BLACK = "pure_black_oled"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_ACCENT_HEX = "accent_hex"
        private const val KEY_OWNER = "repo_owner"
        private const val KEY_REPO = "repo_name"
        private const val KEY_BRANCH = "repo_branch"
        private const val KEY_FILE_PATH = "repo_file_path"
        private const val KEY_AUTO_SYNC = "auto_sync_enabled"
        private const val KEY_AUTO_SYNC_HOURS = "auto_sync_hours"
        private const val KEY_WIFI_ONLY = "auto_sync_wifi_only"
        private const val KEY_ETAG = "catalog_etag"
        private const val KEY_LAST_SYNC_MS = "catalog_last_sync_ms"
    }
}
