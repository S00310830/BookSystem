package com.example.booksystem.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.booksystem.BookSystemApplication
import com.example.booksystem.ui.viewmodel.BookEntryViewModel
import com.example.booksystem.ui.viewmodel.BookViewModel
import com.example.booksystem.ui.viewmodel.ProfileViewModel

// Simple viewModel factory that provides instances of BookViewModel, BookEntryViewModel, and ProfileViewModel with their required dependencies
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val app = bookSystemApplication()
            BookViewModel(
                booksRepository = app.container.booksRepository,
                preferencesRepository = app.container.userPreferencesRepository,
                librariesRepository = app.container.librariesRepository,
                sensorMonitor = app.container.sensorMonitor,
                onTriggerSync = { app.container.triggerImmediateCatalogSync() }
            )
        }

        initializer {
            val app = bookSystemApplication()
            BookEntryViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                booksRepository = app.container.booksRepository
            )
        }

        initializer {
            val app = bookSystemApplication()
            ProfileViewModel(
                booksRepository = app.container.booksRepository
            )
        }
    }
}

fun CreationExtras.bookSystemApplication(): BookSystemApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BookSystemApplication)
