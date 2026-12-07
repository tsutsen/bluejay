package com.tsutsen.platformplayer.feature.search.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsutsen.platformplayer.core.data.repository.SearchRepository
import com.tsutsen.platformplayer.core.data.repository.SettingsRepository
import com.tsutsen.platformplayer.core.model.SearchResult
import com.tsutsen.platformplayer.core.model.SearchSort
import com.tsutsen.platformplayer.core.model.SourceInfo
import com.tsutsen.platformplayer.core.model.SearchType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

/**
 * UI state for the Search screen.
 * Merges repository results with local search history.
 */
data class SearchUiState(
    val query: String = "",
    val items: List<com.tsutsen.platformplayer.core.model.Card> = emptyList(),
    val isLoading: Boolean = false,
    val hasMorePages: Boolean = false,
    val error: String? = null,
    val searchHistory: List<String> = emptyList(),
)

/**
 * Search screen ViewModel.
 * Manages search queries, results, and search history.
 */
@HiltViewModel
class SearchViewModel
    @Inject
    constructor(
        private val searchRepository: SearchRepository,
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        /** Live grid columns from the single config — grids reflow when it changes. */
        val gridColumns: StateFlow<Int> =
            settingsRepository.preferences
                .map { it.gridColumns }
                .stateIn(viewModelScope, SharingStarted.Lazily, settingsRepository.preferences.value.gridColumns)

        /** Enabled sources (id, name, icon) for the source selector. */
        val enabledSources: StateFlow<List<SourceInfo>> = searchRepository.enabledSources

        val repositoryResults: StateFlow<SearchResult> =
            searchRepository.results.stateIn(
                scope = viewModelScope,
                started =
                    kotlinx.coroutines.flow.SharingStarted
                        .WhileSubscribed(5000),
                initialValue = SearchResult(),
            )

        // History lives in persisted settings (survives tab switches and app
        // restarts); this is the live view over it. Demo mode never exposes
        // the real account's queries: it shows a fixed sample list instead.
        val searchHistoryFlow: StateFlow<List<String>> =
            settingsRepository.preferences
                .map { prefs ->
                    if (prefs.other.demoMode) DEMO_QUERIES else prefs.searchHistory
                }
                .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        // Which kind of content to search for (media / creators / playlists).
        private val _searchType = MutableStateFlow(SearchType.MEDIA)
        val searchType: StateFlow<SearchType> = _searchType.asStateFlow()

        /** Text currently in the search field — survives tab navigation. */
        private val _query = MutableStateFlow("")
        val query: StateFlow<String> = _query.asStateFlow()

        fun setQuery(value: String) {
            _query.value = value
        }

        private var lastQuery: String = ""

        // Cancels the previous in-flight search so results can't arrive out
        // of order when the query / type / sort / sources change mid-flight.
        private var searchJob: Job? = null

        // Serializes history read-modify-writes from concurrent searches.
        private val historyMutex = Mutex()

        /** Result sorting (views / date / rating); media search only. */
        private val _sort = MutableStateFlow(SearchSort.RELEVANCE)
        val sort: StateFlow<SearchSort> = _sort.asStateFlow()

        /**
         * Restricts results to these sources (client ids). Empty = all
         * enabled sources.
         */
        private val _selectedSources = MutableStateFlow<Set<String>>(emptySet())
        val selectedSources: StateFlow<Set<String>> = _selectedSources.asStateFlow()

        /** Re-runs the last search against a different source selection. */
        fun setSelectedSources(sources: Set<String>) {
            if (sources == _selectedSources.value) return
            _selectedSources.value = sources
            if (lastQuery.isNotBlank()) {
                searchJob?.cancel()
                searchJob =
                    viewModelScope.launch {
                        searchRepository.search(
                            lastQuery,
                            _searchType.value,
                            _sort.value,
                            _selectedSources.value,
                        )
                    }
            }
        }

        /**
         * Switch the content type and submit the search with the current
         * field query: when the user typed something new (different from
         * the last query) the chip press submits it. Nothing changes
         * (same query, same type) — don't re-query what we already have.
         */
        fun setSearchType(type: SearchType) {
            val oldType = _searchType.value
            _searchType.value = type
            val q = _query.value.trim()
            if (q.isBlank()) return
            if (q == lastQuery && type == oldType) return
            lastQuery = q
            searchJob?.cancel()
            searchJob =
                viewModelScope.launch {
                    searchRepository.search(q, type, _sort.value, _selectedSources.value)
                    addToHistory(q)
                }
        }

        /** Re-runs the last search with a different sort order. */
        fun setSort(newSort: SearchSort) {
            if (newSort == _sort.value) return
            _sort.value = newSort
            if (lastQuery.isNotBlank()) {
                searchJob?.cancel()
                searchJob =
                    viewModelScope.launch {
                        searchRepository.search(lastQuery, _searchType.value, _sort.value, _selectedSources.value)
                    }
            }
        }

        /**
         * Perform a search with the given query.
         */
        fun search(query: String) {
            if (query.isBlank()) return
            lastQuery = query
            _query.value = query
            searchJob?.cancel()
            searchJob =
                viewModelScope.launch {
                    searchRepository.search(query, _searchType.value, _sort.value, _selectedSources.value)
                    addToHistory(query)
                }
        }

        /**
         * Load the next page of results.
         */
        fun nextPage() {
            viewModelScope.launch {
                searchRepository.nextPage()
            }
        }

        /**
         * Clear current search results.
         */
        fun clearResults() {
            viewModelScope.launch {
                searchRepository.clearResults()
            }
        }

        /**
         * Add a query to search history (deduplicated, max 10, persisted).
         */
        private suspend fun addToHistory(query: String) {
            if (settingsRepository.preferences.value.other.demoMode) return
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return
            // Mutex guards the read-modify-write: two concurrent searches
            // would otherwise read the same history and drop an entry.
            historyMutex.withLock {
                val current =
                    settingsRepository.preferences.value.searchHistory
                        .toMutableList()
                current.remove(trimmed)
                current.add(0, trimmed)
                while (current.size > 10) {
                    current.removeAt(current.size - 1)
                }
                settingsRepository.updateGeneral("searchHistory", current)
            }
        }

        /**
         * Clear all search history.
         */
        fun clearHistory() {
            if (settingsRepository.preferences.value.other.demoMode) return
            viewModelScope.launch {
                settingsRepository.updateGeneral("searchHistory", emptyList<String>())
            }
        }

        /**
         * Delete a single query from search history.
         */
        fun deleteFromHistory(query: String) {
            if (settingsRepository.preferences.value.other.demoMode) return
            viewModelScope.launch {
                val current =
                    settingsRepository.preferences.value.searchHistory
                        .toMutableList()
                        .apply { remove(query) }
                settingsRepository.updateGeneral("searchHistory", current)
            }
        }

    private companion object {
        /** Placeholder search history shown only in demo mode. */
        val DEMO_QUERIES =
            listOf(
                "starry night",
                "great wave",
                "portrait",
                "sunrise",
                "museum",
            )
    }
}
