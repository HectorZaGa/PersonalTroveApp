package com.hectorzaga.personaltrove.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hectorzaga.personaltrove.data.SyncUiState
import com.hectorzaga.personaltrove.data.TagType
import com.hectorzaga.personaltrove.ui.ExploreUiState
import com.hectorzaga.personaltrove.ui.TagFilterTab
import com.hectorzaga.personaltrove.ui.components.RepoCard
import com.hectorzaga.personaltrove.ui.components.SmallBadgePill
import com.hectorzaga.personaltrove.ui.theme.TroveTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    state: ExploreUiState,
    syncState: SyncUiState,
    onSelectCollection: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleTag: (String) -> Unit,
    onClearTags: () -> Unit,
    onClearAllFilters: () -> Unit,
    onTagFilterTabChange: (TagFilterTab) -> Unit,
    onTagSearchChange: (String) -> Unit,
    onToggleFiltersExpanded: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = TroveTheme.colors
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var collectionMenuExpanded by remember { mutableStateOf(false) }

    val showBackToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 4 }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = syncState.isSyncing,
            onRefresh = onSyncNow,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Personal Trove",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${state.filteredRepos.size} de ${state.catalog.uniqueRepoCount} repositorios",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }

                    IconButton(
                        onClick = onSyncNow,
                        enabled = !syncState.isSyncing
                    ) {
                        if (syncState.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = colors.accent
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Sincronizar",
                                tint = colors.accentContent
                            )
                        }
                    }
                }

                // Controls: Collection dropdown + Search + Filter toggle
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Collection Selector
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { collectionMenuExpanded = true },
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.outlineGhost)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = state.filter.selectedCollection ?: "🔎 Todas las colecciones (${state.catalog.collections.size})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ExpandMore,
                                    contentDescription = "Seleccionar colección",
                                    tint = colors.textMuted
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = collectionMenuExpanded,
                            onDismissRequest = { collectionMenuExpanded = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .heightIn(max = 420.dp)
                                .background(colors.surfaceCard)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "🔎 Todas las colecciones (${state.catalog.uniqueRepoCount})",
                                        color = if (state.filter.selectedCollection == null) colors.accentContent else colors.textPrimary,
                                        fontWeight = if (state.filter.selectedCollection == null) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    collectionMenuExpanded = false
                                    onSelectCollection(null)
                                }
                            )
                            state.catalog.collections.forEach { col ->
                                val selected = state.filter.selectedCollection == col.key
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = col.key,
                                                color = if (selected) colors.accentContent else colors.textPrimary,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${col.count}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.textMuted
                                            )
                                        }
                                    },
                                    onClick = {
                                        collectionMenuExpanded = false
                                        onSelectCollection(col.key)
                                    }
                                )
                            }
                        }
                    }

                    // Search Row + Filter Toggle Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = state.filter.searchQuery,
                            onValueChange = onSearchChange,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = "Buscar nombre, uso o alternativa...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (state.filter.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Limpiar búsqueda",
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.surfaceCard,
                                unfocusedContainerColor = colors.surfaceCard,
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.outlineGhost,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                cursorColor = colors.accent
                            )
                        )

                        val hasTags = state.filter.selectedTags.isNotEmpty()
                        Surface(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleFiltersExpanded),
                            shape = RoundedCornerShape(14.dp),
                            color = if (state.filter.filtersExpanded || hasTags) colors.accentSoft else colors.surfaceCard,
                            border = BorderStroke(
                                1.dp,
                                if (state.filter.filtersExpanded || hasTags) colors.accent else colors.outlineGhost
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.FilterList,
                                    contentDescription = "Filtros de etiquetas",
                                    tint = if (state.filter.filtersExpanded || hasTags) colors.accentContent else colors.textMuted
                                )
                                if (hasTags) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(colors.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${state.filter.selectedTags.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onAccent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active selected tags strip (when panel collapsed)
                    if (state.filter.selectedTags.isNotEmpty() && !state.filter.filtersExpanded) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.filter.selectedTags.forEach { tag ->
                                SmallBadgePill(
                                    text = "$tag ×",
                                    icon = null,
                                    containerColor = colors.accent,
                                    contentColor = colors.onAccent,
                                    borderColor = colors.accent,
                                    onClick = { onToggleTag(tag) }
                                )
                            }
                            TextButton(
                                onClick = onClearTags,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Limpiar", color = colors.accentContent)
                            }
                        }
                    }

                    // Collapsible Filters Panel (matching web starred-lists)
                    AnimatedVisibility(visible = state.filter.filtersExpanded) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.outlineGhost)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TagFilterTab.entries.forEach { tab ->
                                            val active = state.filter.tagFilterTab == tab
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { onTagFilterTabChange(tab) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (active) colors.accent else colors.surfaceElevated
                                            ) {
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (active) colors.onAccent else colors.textPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (state.filter.selectedTags.isNotEmpty()) {
                                        TextButton(
                                            onClick = onClearTags,
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Text("Limpiar", style = MaterialTheme.typography.labelMedium, color = colors.accentContent)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = state.filter.tagSearchQuery,
                                    onValueChange = onTagSearchChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    placeholder = {
                                        Text(
                                            text = "Filtrar etiquetas...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textMuted
                                        )
                                    },
                                    trailingIcon = {
                                        if (state.filter.tagSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { onTagSearchChange("") }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Clear,
                                                    contentDescription = "Limpiar",
                                                    tint = colors.textMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = colors.surfaceElevated,
                                        unfocusedContainerColor = colors.surfaceElevated,
                                        focusedBorderColor = colors.accent,
                                        unfocusedBorderColor = colors.outlineGhost,
                                        focusedTextColor = colors.textPrimary,
                                        unfocusedTextColor = colors.textPrimary
                                    )
                                )

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(state.availableTags.take(80), key = { "${it.type}_${it.name}" }) { tagInfo ->
                                        val active = tagInfo.name in state.filter.selectedTags
                                        val isAlt = tagInfo.type == TagType.ALTERNATIVE
                                        SmallBadgePill(
                                            text = if (isAlt) "${tagInfo.name} (${tagInfo.count})" else "#${tagInfo.name} (${tagInfo.count})",
                                            icon = if (isAlt) Icons.Outlined.CreditCard else Icons.Outlined.Tag,
                                            containerColor = when {
                                                active -> colors.accent
                                                isAlt -> colors.statusAmberSoft
                                                else -> colors.accentSoft
                                            },
                                            contentColor = when {
                                                active -> colors.onAccent
                                                isAlt -> colors.statusAmber
                                                else -> colors.accentContent
                                            },
                                            borderColor = when {
                                                active -> colors.accent
                                                isAlt -> colors.statusAmber.copy(alpha = 0.35f)
                                                else -> colors.accentOutline.copy(alpha = 0.35f)
                                            },
                                            onClick = { onToggleTag(tagInfo.name) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.activeDescription.isNotBlank()) {
                        Text(
                            text = state.activeDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (state.filteredRepos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Sin resultados para estos filtros",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            TextButton(onClick = onClearAllFilters) {
                                Text("Restablecer filtros", color = colors.accentContent)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = state.filteredRepos,
                            key = { it.fullName }
                        ) { repo ->
                            RepoCard(
                                repo = repo,
                                selectedTags = state.filter.selectedTags,
                                onTagClick = onToggleTag,
                                onCollectionClick = onSelectCollection
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showBackToTop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { scope.launch { listState.animateScrollToItem(0) } },
                containerColor = colors.accent,
                contentColor = colors.onAccent
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = "Volver arriba"
                )
            }
        }
    }
}
