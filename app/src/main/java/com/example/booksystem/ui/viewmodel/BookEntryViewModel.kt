package com.example.booksystem.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booksystem.data.Book
import com.example.booksystem.data.BooksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// UI state for the BookEntryViewModel, representing the current state of the book entry form
data class BookEntryUiState(
    val id: Long = 0,
    val title: String = "",
    val author: String = "",
    val year: String = "",
    val genre: String = "",
    val isbn: String = "",
    val rating: Int = 5,
    val description: String = "",
    val coverImagePath: String? = null,
    val isFavourite: Boolean = true,
    val isCustom: Boolean = true,
    val isEditing: Boolean = false
) {
    val isValid: Boolean
        get() = title.isNotBlank() &&
            author.isNotBlank() &&
            (year.toIntOrNull()?.let { it in 1000..2100 } ?: false) &&
            genre.isNotBlank()
}

// ViewModel for creating or editing a book entry
class BookEntryViewModel(
    savedStateHandle: SavedStateHandle,
    private val booksRepository: BooksRepository
) : ViewModel() {

    private val bookId: Long = savedStateHandle["bookId"] ?: 0L

    private val _uiState = MutableStateFlow(BookEntryUiState())
    val uiState: StateFlow<BookEntryUiState> = _uiState.asStateFlow()

    init {
        if (bookId > 0L) {
            viewModelScope.launch {
                val existing = booksRepository.getBookStream(bookId)
                    .filterNotNull()
                    .first()
                _uiState.value = BookEntryUiState(
                    id = existing.id,
                    title = existing.title,
                    author = existing.author,
                    year = existing.year.toString(),
                    genre = existing.genre,
                    isbn = existing.isbn,
                    rating = existing.rating,
                    description = existing.description,
                    coverImagePath = existing.coverImagePath,
                    isFavourite = existing.isFavourite,
                    isCustom = existing.isCustom,
                    isEditing = true
                )
            }
        }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value) }
    fun updateAuthor(value: String) = _uiState.update { it.copy(author = value) }
    fun updateYear(value: String) = _uiState.update { it.copy(year = value.filter { ch -> ch.isDigit() }) }
    fun updateGenre(value: String) = _uiState.update { it.copy(genre = value) }
    fun updateIsbn(value: String) = _uiState.update { it.copy(isbn = value) }
    fun updateRating(value: Int) = _uiState.update { it.copy(rating = value.coerceIn(1, 5)) }
    fun updateDescription(value: String) = _uiState.update { it.copy(description = value) }
    fun updateCoverImagePath(path: String?) = _uiState.update { it.copy(coverImagePath = path) }

    suspend fun saveBook(): Boolean {
        val state = _uiState.value
        if (!state.isValid) return false

        val book = Book(
            id = if (state.isEditing) state.id else 0L,
            title = state.title.trim(),
            author = state.author.trim(),
            year = state.year.toInt(),
            genre = state.genre.trim(),
            isbn = state.isbn.trim().ifBlank { "Custom" },
            rating = state.rating,
            isFavourite = state.isFavourite,
            isCustom = state.isCustom,
            coverImagePath = state.coverImagePath,
            description = state.description.trim()
        )
        if (state.isEditing) {
            booksRepository.updateBook(book)
        } else {
            booksRepository.insertBook(book)
        }
        return true
    }
}
