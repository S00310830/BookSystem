package com.example.booksystem

import android.content.Context
import androidx.room.Room
import com.example.booksystem.data.BookDatabase
import com.example.booksystem.data.OfflineBooksRepository

internal class InMemoryBookDatabase(context: Context) : AutoCloseable {

    private val database = Room.inMemoryDatabaseBuilder(context, BookDatabase::class.java)
        .allowMainThreadQueries()
        .build()

    val booksRepository = OfflineBooksRepository(
        bookDao = database.bookDao(),
        userProfileDao = database.userProfileDao()
    )

    override fun close() {
        database.close()
    }
}
