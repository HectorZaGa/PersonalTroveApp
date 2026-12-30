package com.hectorzaga.personaltrove.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StarredDataDto(
    val collections: Map<String, List<RepoEntryDto>> = emptyMap(),
    val descriptions: Map<String, String> = emptyMap(),
    @SerialName("descriptions_en")
    val descriptionsEn: Map<String, String> = emptyMap(),
    val slugs: Map<String, String> = emptyMap(),
    val stats: CatalogStatsDto? = null
)

@Serializable
data class RepoEntryDto(
    val n: String,
    val u: String,
    val d: String = "",
    val a: List<String> = emptyList(),
    val t: List<String> = emptyList()
)

@Serializable
data class CatalogStatsDto(
    @SerialName("total_collections")
    val totalCollections: Int = 0,
    @SerialName("total_entries")
    val totalEntries: Int = 0,
    @SerialName("unique_repos")
    val uniqueRepos: Int = 0,
    @SerialName("unique_alternatives")
    val uniqueAlternatives: Int = 0,
    @SerialName("unique_function_tags")
    val uniqueFunctionTags: Int = 0
)

data class RepoItem(
    val fullName: String,
    val owner: String,
    val name: String,
    val url: String,
    val description: String,
    val alternatives: List<String>,
    val tags: List<String>,
    val collections: List<String>
)

data class CollectionInfo(
    val key: String,
    val emoji: String,
    val title: String,
    val slug: String,
    val description: String,
    val count: Int
)

enum class TagType {
    ALTERNATIVE,
    FUNCTION
}

data class TagInfo(
    val name: String,
    val type: TagType,
    val count: Int
)

data class CatalogSnapshot(
    val repos: List<RepoItem> = emptyList(),
    val collections: List<CollectionInfo> = emptyList(),
    val allDescription: String = "",
    val alternatives: List<TagInfo> = emptyList(),
    val functionTags: List<TagInfo> = emptyList(),
    val totalEntries: Int = 0,
    val source: CatalogSource = CatalogSource.BUNDLED_SEED
) {
    val uniqueRepoCount: Int get() = repos.size
}

enum class CatalogSource {
    BUNDLED_SEED,
    CACHED_REMOTE
}

enum class ThemeMode(val key: String, val label: String) {
    DARK("dark", "Oscuro"),
    LIGHT("light", "Claro"),
    SYSTEM("system", "Sistema");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: DARK
    }
}

data class SyncConfig(
    val owner: String = DEFAULT_OWNER,
    val repo: String = DEFAULT_REPO,
    val branch: String = DEFAULT_BRANCH,
    val filePath: String = DEFAULT_FILE_PATH,
    val autoSyncEnabled: Boolean = true,
    val autoSyncIntervalHours: Long = 12L,
    val wifiOnly: Boolean = true
) {
    companion object {
        const val DEFAULT_OWNER = "HectorZaGa"
        const val DEFAULT_REPO = "personal-trove"
        const val DEFAULT_BRANCH = "main"
        const val DEFAULT_FILE_PATH = "starred-lists/data.json"
    }
}

sealed interface SyncResult {
    data class Updated(val uniqueRepos: Int, val collections: Int) : SyncResult
    data object UpToDate : SyncResult
    data class Error(val message: String, val httpCode: Int? = null) : SyncResult
}

data class SyncUiState(
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val lastMessage: String? = null,
    val isError: Boolean = false
)
