package com.example.booksystem

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.booksystem.data.LibrariesRepository
import com.example.booksystem.data.SampleBookCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BooksRepositoryAndLibrariesTest {

    private lateinit var database: InMemoryBookDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = InMemoryBookDatabase(context)
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun repository_seedFavouriteAndClear_worksCorrectly() = runTest {
        val repo = database.booksRepository
        repo.ensureCatalogSeeded()

        val allBooks = repo.getAllBooksStream().first()
        assertEquals(SampleBookCatalog.initialBooks.size, allBooks.size)

        val dune = allBooks.first { it.title == "Dune" }
        assertFalse(dune.isFavourite)
        repo.toggleFavourite(dune)
        assertTrue(repo.getBookStream(dune.id).first()?.isFavourite == true)

        repo.clearAllFavourites()
        assertTrue(repo.getAllBooksStream().first().none { it.isFavourite })
    }

    @Test
    fun librariesRepository_withoutLocation_returnsDefaultBranches() {
        val librariesRepo = LibrariesRepository()
        val branches = librariesRepo.getLibraries(userLatitude = null, userLongitude = null)

        assertEquals(5, branches.size)
        assertTrue(branches.any { it.name.contains("ATU") })
    }
}
