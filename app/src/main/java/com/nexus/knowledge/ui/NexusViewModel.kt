package com.nexus.knowledge.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexus.knowledge.data.Note
import com.nexus.knowledge.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesFilter(
    val query: String = "",
    val category: String? = null,
    val onlyFavorites: Boolean = false,
)

class NexusViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NoteRepository(application)

    val notes: StateFlow<List<Note>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categories: StateFlow<List<String>> = repository.notes
        .map { list -> list.map { it.category }.filter { it.isNotBlank() }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filter = MutableStateFlow(NotesFilter())

    val filteredNotes: StateFlow<List<Note>> = combine(repository.notes, filter) { list, f ->
        applyFilter(list, f)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { repository.seedIfNeeded() }
    }

    fun setQuery(query: String) {
        filter.value = filter.value.copy(query = query)
    }

    fun setCategory(category: String?) {
        filter.value = filter.value.copy(category = category)
    }

    fun setOnlyFavorites(only: Boolean) {
        filter.value = filter.value.copy(onlyFavorites = only)
    }

    fun save(note: Note) {
        viewModelScope.launch { repository.save(note) }
    }

    fun delete(note: Note) {
        viewModelScope.launch { repository.delete(note) }
    }

    fun toggleFavorite(note: Note) {
        viewModelScope.launch { repository.updateState(note.copy(isFavorite = !note.isFavorite)) }
    }

    /** Resultado de una tarjeta de repaso: si se sabe sube un nivel; si no, vuelve a 0. */
    fun rate(note: Note, known: Boolean) {
        val mastery = if (known) (note.mastery + 1).coerceAtMost(Note.MAX_MASTERY) else 0
        viewModelScope.launch {
            repository.updateState(
                note.copy(mastery = mastery, lastReviewedAt = System.currentTimeMillis()),
            )
        }
    }

    companion object {
        fun applyFilter(notes: List<Note>, filter: NotesFilter): List<Note> {
            val q = filter.query.trim()
            return notes.filter { note ->
                (!filter.onlyFavorites || note.isFavorite) &&
                    (filter.category == null || note.category == filter.category) &&
                    (q.isEmpty() ||
                        note.title.contains(q, ignoreCase = true) ||
                        note.content.contains(q, ignoreCase = true) ||
                        note.tags.contains(q, ignoreCase = true))
            }
        }

        /** Cola de repaso: primero lo menos dominado y, a igualdad, lo repasado hace más tiempo. */
        fun reviewQueue(notes: List<Note>, category: String?): List<Note> =
            notes.filter { it.isConcept && (category == null || it.category == category) }
                .sortedWith(compareBy<Note> { it.mastery }.thenBy { it.lastReviewedAt ?: 0L })
    }
}
