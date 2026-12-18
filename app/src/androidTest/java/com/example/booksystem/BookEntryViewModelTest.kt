package com.example.booksystem

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.booksystem.data.Book
import com.example.booksystem.ui.viewmodel.BookEntryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class BookEntryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val viewModelStore = ViewModelStore()
    private lateinit var database: InMemoryBookDatabase

    private val repository
        get() = database.booksRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = InMemoryBookDatabase(context)
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun saveBook_validInput_insertsCustomBookIntoRepository() = runTest(context = testDispatcher) {
        val viewModel = BookEntryViewModel(SavedStateHandle(), repository)
        viewModelStore.put("bookEntry", viewModel)

        assertFalse(viewModel.uiState.value.isValid)

        viewModel.updateTitle("Compose Essentials")
        viewModel.updateAuthor("Jane Doe")
        viewModel.updateYear("2025")
        viewModel.updateGenre("Programming")
        viewModel.updateRating(5)

        assertTrue(viewModel.uiState.value.isValid)
        val saved = viewModel.saveBook()
        assertTrue(saved)

        val allBooks = repository.getAllBooksStream().first()
        assertEquals(1, allBooks.size)
        assertEquals("Compose Essentials", allBooks.first().title)
        assertTrue(allBooks.first().isCustom)
        assertTrue(allBooks.first().isFavourite)
    }

    @Test
    fun saveBook_invalidYear_returnsFalseAndDoesNotSave() = runTest(context = testDispatcher) {
        val viewModel = BookEntryViewModel(SavedStateHandle(), repository)
        viewModelStore.put("bookEntry", viewModel)

        viewModel.updateTitle("Incomplete Book")
        viewModel.updateAuthor("Author")
        viewModel.updateYear("99")
        viewModel.updateGenre("Fiction")

        assertFalse(viewModel.uiState.value.isValid)
        assertFalse(viewModel.saveBook())
        assertEquals(0, repository.getAllBooksStream().first().size)
    }

    @Test
    fun editExistingBook_loadsAndUpdatesBook() = runTest(context = testDispatcher) {
        val insertedId = repository.insertBook(
            Book(
                title = "Old Title",
                author = "Old Author",
                year = 2020,
                genre = "Fiction",
                isbn = "12345",
                rating = 3,
                isCustom = true,
                isFavourite = true
            )
        )

        val viewModel = BookEntryViewModel(
            SavedStateHandle(mapOf("bookId" to insertedId)),
            repository
        ).also { viewModelStore.put("bookEntry", it) }

        viewModel.uiState.first { it.isEditing }
        assertEquals("Old Title", viewModel.uiState.value.title)
        viewModel.updateTitle("Updated Title")
        assertTrue(viewModel.saveBook())

        val updated = repository.getBookStream(insertedId).first()
        assertEquals("Updated Title", updated?.title)
    }
}
