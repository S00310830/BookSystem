package com.example.booksystem.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Main database for BookSystem, storing books and the user profile.
 */
@Database(
    entities = [Book::class, UserProfile::class],
    version = 1,
    exportSchema = false
)

abstract class BookDatabase : RoomDatabase() {

    // Methods allowing other callers to access the associated DAOs
    abstract fun bookDao(): BookDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var Instance: BookDatabase? = null

        // Creates and opens the database, and recreates it if there is no associated merge
        // Returns the the instance and locks it so only one call can create it if it is null
        fun getDatabase(context: Context): BookDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    BookDatabase::class.java,
                    "book_system_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
