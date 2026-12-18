package com.example.booksystem.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booksystem.data.Book
import com.example.booksystem.data.BooksRepository
import com.example.booksystem.data.LibrariesRepository
import com.example.booksystem.data.LibraryInfo
import com.example.booksystem.data.UserPreferences
import com.example.booksystem.data.UserPreferencesRepository
import com.example.booksystem.sensors.DeviceSensorMonitor
import com.example.booksystem.sensors.SensorUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Shared view model for the app that manages the state of books, user preferences, libraries, and device sensors
class BookViewModel(
    private val booksRepository: BooksRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val librariesRepository: LibrariesRepository,
    private val sensorMonitor: DeviceSensorMonitor,
    private val onTriggerSync: () -> Unit
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val allBooks: StateFlow<List<Book>> = booksRepository.getAllBooksStream()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val searchResults: StateFlow<List<Book>> = combine(
        allBooks,
        _searchQuery
    ) { books, query ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            books
        } else {
            books.filter { book ->
                book.title.contains(trimmed, ignoreCase = true) ||
                    book.author.contains(trimmed, ignoreCase = true) ||
                    book.genre.contains(trimmed, ignoreCase = true) ||
                    book.isbn.contains(trimmed, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val myBooks: StateFlow<List<Book>> = booksRepository.getMyBooksStream()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences

    val sensorState: StateFlow<SensorUiState> = sensorMonitor.sensorState

    private val _recommendedBook = MutableStateFlow<Book?>(null)
    val recommendedBook: StateFlow<Book?> = _recommendedBook.asStateFlow()

    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    private val _selectedLibraryId = MutableStateFlow<String?>(null)

    val libraries: StateFlow<List<LibraryInfo>> = combine(
        _userLocation,
        preferences
    ) { coords, prefs ->
        if (prefs.locationServicesEnabled && coords != null) {
            librariesRepository.getLibraries(coords.first, coords.second)
        } else {
            librariesRepository.getLibraries(null, null)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = librariesRepository.getLibraries(null, null)
    )

    val selectedLibrary: StateFlow<LibraryInfo?> = combine(
        libraries,
        _selectedLibraryId
    ) { list, selectedId ->
        list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = librariesRepository.getLibraries(null, null).firstOrNull()
    )

    init {
        startSensors()
        viewModelScope.launch {
            booksRepository.ensureCatalogSeeded()
        }
        viewModelScope.launch {
            sensorMonitor.shakeCount.collect { count ->
                if (count > 0) {
                    pickRandomBook()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopSensors()
    }

    fun getBookStream(bookId: Long): Flow<Book?> = booksRepository.getBookStream(bookId)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavourite(book: Book) {
        viewModelScope.launch {
            booksRepository.toggleFavourite(book)
        }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            booksRepository.deleteBook(book)
        }
    }

    fun clearAllFavourites() {
        viewModelScope.launch {
            booksRepository.clearAllFavourites()
        }
    }

    fun setDarkMode(enabled: Boolean) {
        preferencesRepository.setDarkModeEnabled(enabled)
    }

    fun setAutoThemeByLightSensor(enabled: Boolean) {
        preferencesRepository.setAutoThemeByLightSensor(enabled)
    }

    fun setLocationServices(enabled: Boolean) {
        preferencesRepository.setLocationServicesEnabled(enabled)
    }

    fun updateUserLocation(latitude: Double?, longitude: Double?) {
        _userLocation.value = if (latitude != null && longitude != null) {
            latitude to longitude
        } else {
            null
        }
    }

    fun selectLibrary(libraryId: String) {
        _selectedLibraryId.value = libraryId
    }

    fun pickRandomBook() {
        val books = allBooks.value
        if (books.isNotEmpty()) {
            _recommendedBook.value = books.random()
        }
    }

    fun dismissRecommendedBook() {
        _recommendedBook.value = null
    }

    fun syncCatalogNow() {
        onTriggerSync()
    }

    fun startSensors() {
        sensorMonitor.startListening()
    }

    fun stopSensors() {
        sensorMonitor.stopListening()
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}
