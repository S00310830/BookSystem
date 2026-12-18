package com.example.booksystem.data

import kotlinx.coroutines.flow.Flow

/**
 * Interface for the books that acts as a middleman between the backend and
 * the view models
 */
interface BooksRepository {
    fun getAllBooksStream(): Flow<List<Book>>
    fun getMyBooksStream(): Flow<List<Book>>
    fun getBookStream(bookId: Long): Flow<Book?>
    suspend fun insertBook(book: Book): Long
    suspend fun updateBook(book: Book)
    suspend fun deleteBook(book: Book)
    suspend fun toggleFavourite(book: Book)
    suspend fun clearAllFavourites()
    suspend fun ensureCatalogSeeded()

    fun getUserProfileStream(): Flow<UserProfile?>
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun getReferencedImagePaths(): Set<String>
}
