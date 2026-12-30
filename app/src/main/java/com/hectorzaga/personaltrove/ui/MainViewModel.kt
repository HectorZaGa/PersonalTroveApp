package com.hectorzaga.personaltrove.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hectorzaga.personaltrove.PersonalTroveApplication
import com.hectorzaga.personaltrove.data.AppearanceSettings
import com.hectorzaga.personaltrove.data.CatalogSnapshot
import com.hectorzaga.personaltrove.data.CatalogSyncWorker
import com.hectorzaga.personaltrove.data.RepoItem
import com.hectorzaga.personaltrove.data.SearchMatcher
import com.hectorzaga.personaltrove.data.SyncConfig
import com.hectorzaga.personaltrove.data.SyncUiState
import com.hectorzaga.personaltrove.data.TagInfo
import com.hectorzaga.personaltrove.data.TagType
import com.hectorzaga.personaltrove.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    EXPLORE("Explorar"),
    COLLECTIONS("Colecciones"),
    ALTERNATIVES("Alternativas"),
    SETTINGS("Ajustes")
}

enum class TagFilterTab(val label: String) {
    ALL("Todas"),
    ALTERNATIVE("Alternativas"),
    FUNCTION("Función")
}

data class FilterState(
    val selectedCollection: String? = null,
    val searchQuery: String = "",
    val selectedTags: Set<String> = emptySet(),
    val tagFilterTab: TagFilterTab = TagFilterTab.ALL,
    val tagSearchQuery: String = "",
    val filtersExpanded: Boolean = false
)

data class ExploreUiState(
    val catalog: CatalogSnapshot = CatalogSnapshot(),
    val filter: FilterState = FilterState(),
    val filteredRepos: List<RepoItem> = emptyList(),
    val availableTags: List<TagInfo> = emptyList(),
    val activeDescription: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PersonalTroveApplication
    private val repository = app.repository
    private val tokenStore = app.tokenStore
    private val prefsStore = app.prefsStore

    private val _currentTab = MutableStateFlow(AppTab.EXPLORE)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _filter = MutableStateFlow(FilterState())

    private val _tokenPreview = MutableStateFlow(tokenStore.getMaskedPreview())
    val tokenPreview: StateFlow<String?> = _tokenPreview.asStateFlow()

    val appearance: StateFlow<AppearanceSettings> = prefsStore.appearance
    val syncConfig: StateFlow<SyncConfig> = prefsStore.syncConfig
    val syncState: StateFlow<SyncUiState> = repository.syncState
    val catalog: StateFlow<CatalogSnapshot> = repository.catalog

    val exploreState: StateFlow<ExploreUiState> = combine(
        repository.catalog,
        _filter
    ) { snapshot, filter ->
        val byCollection = if (filter.selectedCollection == null) {
            snapshot.repos
        } else {
            snapshot.repos.filter { filter.selectedCollection in it.collections }
        }

        // Compute available tags scoped to the active collection
        val altCounts = mutableMapOf<String, Int>()
        val funcCounts = mutableMapOf<String, Int>()
        for (repo in byCollection) {
            for (alt in repo.alternatives) altCounts[alt] = (altCounts[alt] ?: 0) + 1
            for (tag in repo.tags) funcCounts[tag] = (funcCounts[tag] ?: 0) + 1
        }

        val allScopedTags = buildList {
            if (filter.tagFilterTab != TagFilterTab.FUNCTION) {
                altCounts.entries.forEach { add(TagInfo(it.key, TagType.ALTERNATIVE, it.value)) }
            }
            if (filter.tagFilterTab != TagFilterTab.ALTERNATIVE) {
                funcCounts.entries.forEach { add(TagInfo(it.key, TagType.FUNCTION, it.value)) }
            }
        }
            .filter { tag ->
                filter.tagSearchQuery.isBlank() || SearchMatcher.matches(tag.name, filter.tagSearchQuery)
            }
            .sortedWith(
                compareByDescending<TagInfo> { it.name in filter.selectedTags }
                    .thenByDescending { it.count }
                    .thenBy { it.name.lowercase() }
            )

        val filtered = byCollection.filter { repo ->
            val tagsMatch = filter.selectedTags.isEmpty() || filter.selectedTags.all { selected ->
                selected in repo.alternatives || selected in repo.tags
            }
            tagsMatch && SearchMatcher.matchesRepo(repo, filter.searchQuery)
        }

        val description = if (filter.selectedCollection == null) {
            snapshot.allDescription
        } else {
            snapshot.collections.firstOrNull { it.key == filter.selectedCollection }?.description.orEmpty()
        }

        ExploreUiState(
            catalog = snapshot,
            filter = filter,
            filteredRepos = filtered,
            availableTags = allScopedTags,
            activeDescription = description
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState()
    )

    init {
        viewModelScope.launch {
            repository.loadInitialCatalog()
            if (prefsStore.syncConfig.value.autoSyncEnabled) {
                repository.syncNow(force = false)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectCollection(collectionKey: String?, switchToExplore: Boolean = false) {
        _filter.value = _filter.value.copy(selectedCollection = collectionKey)
        if (switchToExplore) _currentTab.value = AppTab.EXPLORE
    }

    fun updateSearchQuery(query: String) {
        _filter.value = _filter.value.copy(searchQuery = query)
    }

    fun toggleTag(tag: String, switchToExplore: Boolean = false) {
        val current = _filter.value.selectedTags
        val next = if (tag in current) current - tag else current + tag
        _filter.value = _filter.value.copy(selectedTags = next)
        if (switchToExplore) _currentTab.value = AppTab.EXPLORE
    }

    fun selectExclusiveTag(tag: String, switchToExplore: Boolean = true) {
        _filter.value = _filter.value.copy(
            selectedCollection = null,
            selectedTags = setOf(tag),
            searchQuery = ""
        )
        if (switchToExplore) _currentTab.value = AppTab.EXPLORE
    }

    fun clearSelectedTags() {
        _filter.value = _filter.value.copy(selectedTags = emptySet())
    }

    fun clearAllFilters() {
        _filter.value = FilterState()
    }

    fun setTagFilterTab(tab: TagFilterTab) {
        _filter.value = _filter.value.copy(tagFilterTab = tab)
    }

    fun updateTagSearchQuery(query: String) {
        _filter.value = _filter.value.copy(tagSearchQuery = query)
    }

    fun toggleFiltersExpanded() {
        _filter.value = _filter.value.copy(filtersExpanded = !_filter.value.filtersExpanded)
    }

    fun syncNow(force: Boolean = false) {
        viewModelScope.launch {
            repository.syncNow(force = force)
        }
    }

    fun savePatToken(token: String) {
        tokenStore.saveToken(token)
        _tokenPreview.value = tokenStore.getMaskedPreview()
    }

    fun clearPatToken() {
        tokenStore.clearToken()
        _tokenPreview.value = null
    }

    fun updateSyncConfig(config: SyncConfig) {
        val previous = prefsStore.syncConfig.value
        prefsStore.updateSyncConfig(config)
        if (previous.owner != config.owner ||
            previous.repo != config.repo ||
            previous.branch != config.branch ||
            previous.filePath != config.filePath
        ) {
            prefsStore.setEtag(null)
        }
        CatalogSyncWorker.schedule(app, prefsStore.syncConfig.value)
    }

    fun updateThemeMode(mode: ThemeMode) = prefsStore.updateThemeMode(mode)
    fun updatePureBlackOled(enabled: Boolean) = prefsStore.updatePureBlackOled(enabled)
    fun updateDynamicColor(enabled: Boolean) = prefsStore.updateDynamicColor(enabled)
    fun updateAccentHex(hex: Long) = prefsStore.updateAccentHex(hex)
}
