package com.hectorzaga.personaltrove.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

class CatalogRepository(
    private val context: Context,
    private val tokenStore: SecureTokenStore,
    private val prefsStore: PreferencesStore,
    private val client: GitHubCatalogClient = GitHubCatalogClient()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val cacheFile: File
        get() = File(context.filesDir, CACHE_FILE_NAME)

    private val _catalog = MutableStateFlow(CatalogSnapshot())
    val catalog: StateFlow<CatalogSnapshot> = _catalog.asStateFlow()

    private val _syncState = MutableStateFlow(
        SyncUiState(lastSyncEpochMs = prefsStore.getLastSyncEpochMs())
    )
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    suspend fun loadInitialCatalog() {
        withContext(Dispatchers.IO) {
            val loaded = if (cacheFile.exists()) {
                runCatching {
                    parseSnapshot(cacheFile.readText(Charsets.UTF_8), CatalogSource.CACHED_REMOTE)
                }.getOrNull()
            } else null

            val snapshot = loaded ?: runCatching {
                val seedJson = context.assets.open(SEED_ASSET_NAME)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                parseSnapshot(seedJson, CatalogSource.BUNDLED_SEED)
            }.getOrElse { CatalogSnapshot() }

            _catalog.value = snapshot
        }
    }

    suspend fun syncNow(force: Boolean = false): SyncResult {
        if (_syncState.value.isSyncing) return SyncResult.UpToDate
        _syncState.value = _syncState.value.copy(isSyncing = true, isError = false, lastMessage = null)

        val config = prefsStore.syncConfig.value
        val token = tokenStore.getToken()
        val etag = if (force) null else prefsStore.getEtag()

        return when (val response = client.fetchCatalogJson(config, token, etag, force)) {
            is GitHubFetchResponse.Modified -> {
                try {
                    val parsed = withContext(Dispatchers.Default) {
                        parseSnapshot(response.rawJson, CatalogSource.CACHED_REMOTE)
                    }
                    withContext(Dispatchers.IO) {
                        val tmp = File(context.filesDir, "$CACHE_FILE_NAME.tmp")
                        tmp.writeText(response.rawJson, Charsets.UTF_8)
                        tmp.renameTo(cacheFile)
                    }
                    val now = System.currentTimeMillis()
                    prefsStore.setEtag(response.etag)
                    prefsStore.setLastSyncEpochMs(now)
                    _catalog.value = parsed
                    val msg = "Sincronizado: ${parsed.uniqueRepoCount} repos en ${parsed.collections.size} colecciones"
                    _syncState.value = SyncUiState(
                        isSyncing = false,
                        lastSyncEpochMs = now,
                        lastMessage = msg,
                        isError = false
                    )
                    SyncResult.Updated(parsed.uniqueRepoCount, parsed.collections.size)
                } catch (e: Exception) {
                    val msg = "El archivo data.json recibido no es válido: ${e.localizedMessage}"
                    _syncState.value = _syncState.value.copy(
                        isSyncing = false,
                        lastMessage = msg,
                        isError = true
                    )
                    SyncResult.Error(msg)
                }
            }

            GitHubFetchResponse.NotModified -> {
                val now = System.currentTimeMillis()
                prefsStore.setLastSyncEpochMs(now)
                _syncState.value = SyncUiState(
                    isSyncing = false,
                    lastSyncEpochMs = now,
                    lastMessage = "Ya tienes la versión más reciente",
                    isError = false
                )
                SyncResult.UpToDate
            }

            is GitHubFetchResponse.Failure -> {
                _syncState.value = _syncState.value.copy(
                    isSyncing = false,
                    lastMessage = response.message,
                    isError = true
                )
                SyncResult.Error(response.message, response.httpCode)
            }
        }
    }

    internal fun parseSnapshot(rawJson: String, source: CatalogSource): CatalogSnapshot {
        val dto = json.decodeFromString(StarredDataDto.serializer(), rawJson)

        val repoMap = LinkedHashMap<String, RepoItem>()
        val collectionsList = mutableListOf<CollectionInfo>()
        var totalEntries = 0

        for ((colKey, entries) in dto.collections) {
            totalEntries += entries.size
            val (emoji, title) = splitCollectionKey(colKey)
            collectionsList.add(
                CollectionInfo(
                    key = colKey,
                    emoji = emoji,
                    title = title,
                    slug = dto.slugs[colKey] ?: title.lowercase(),
                    description = dto.descriptions[colKey].orEmpty(),
                    count = entries.size
                )
            )

            for (entry in entries) {
                val key = entry.n.lowercase()
                val existing = repoMap[key]
                if (existing == null) {
                    val parts = entry.n.split('/', limit = 2)
                    val owner = parts.getOrElse(0) { "" }
                    val name = parts.getOrElse(1) { entry.n }
                    repoMap[key] = RepoItem(
                        fullName = entry.n,
                        owner = owner,
                        name = name,
                        url = entry.u,
                        description = entry.d,
                        alternatives = entry.a.distinct(),
                        tags = entry.t.distinct(),
                        collections = listOf(colKey)
                    )
                } else {
                    repoMap[key] = existing.copy(
                        alternatives = (existing.alternatives + entry.a).distinct(),
                        tags = (existing.tags + entry.t).distinct(),
                        collections = if (colKey in existing.collections) existing.collections else existing.collections + colKey
                    )
                }
            }
        }

        val allRepos = repoMap.values.toList()
        val altCounts = mutableMapOf<String, Int>()
        val funcCounts = mutableMapOf<String, Int>()
        for (repo in allRepos) {
            for (alt in repo.alternatives) {
                altCounts[alt] = (altCounts[alt] ?: 0) + 1
            }
            for (tag in repo.tags) {
                funcCounts[tag] = (funcCounts[tag] ?: 0) + 1
            }
        }

        val alternatives = altCounts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key.lowercase() })
            .map { TagInfo(it.key, TagType.ALTERNATIVE, it.value) }

        val functionTags = funcCounts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key.lowercase() })
            .map { TagInfo(it.key, TagType.FUNCTION, it.value) }

        return CatalogSnapshot(
            repos = allRepos,
            collections = collectionsList,
            allDescription = dto.descriptions["__ALL__"].orEmpty(),
            alternatives = alternatives,
            functionTags = functionTags,
            totalEntries = totalEntries,
            source = source
        )
    }

    private fun splitCollectionKey(key: String): Pair<String, String> {
        val idx = key.indexOf(' ')
        return if (idx > 0 && idx < key.length - 1) {
            key.substring(0, idx).trim() to key.substring(idx + 1).trim()
        } else {
            "⭐" to key.trim()
        }
    }

    companion object {
        private const val CACHE_FILE_NAME = "catalog_cache.json"
        private const val SEED_ASSET_NAME = "seed_data.json"
    }
}
