package com.example.booksystem

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.booksystem.data.Book
import com.example.booksystem.data.BookDao
import com.example.booksystem.data.BookDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDaoTest {

    private lateinit var database: BookDatabase
    private lateinit var bookDao: BookDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, BookDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        bookDao = database.bookDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun crudOperations_insertReadUpdateDelete() = runBlocking {
        val id = bookDao.insertBook(
            Book(
                title = "Kotlin Book",
                author = "Isaac",
                year = 2024,
                genre = "Programming",
                isbn = "978-1111111111",
                rating = 5,
                isFavourite = true,
                isCustom = true
            )
        )

        val loaded = bookDao.getBookById(id).first()
        assertEquals("Kotlin Book", loaded?.title)

        bookDao.updateBook(loaded!!.copy(title = "Updated Kotlin Book"))
        assertEquals("Updated Kotlin Book", bookDao.getBookById(id).first()?.title)

        bookDao.clearAllFavourites()
        assertTrue(bookDao.getAllBooks().first().none { it.isFavourite })

        bookDao.deleteBook(bookDao.getBookById(id).first()!!)
        assertNull(bookDao.getBookById(id).first())
    }
}
