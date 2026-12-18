package com.example.booksystem.data

import kotlinx.coroutines.flow.Flow

/**
 * Implementation of book repository
 */
class OfflineBooksRepository(
    private val bookDao: BookDao,
    private val userProfileDao: UserProfileDao
) : BooksRepository {

    override fun getAllBooksStream(): Flow<List<Book>> = bookDao.getAllBooks()

    override fun getMyBooksStream(): Flow<List<Book>> = bookDao.getMyBooks()

    override fun getBookStream(bookId: Long): Flow<Book?> = bookDao.getBookById(bookId)

    override suspend fun insertBook(book: Book): Long = bookDao.insertBook(book)

    override suspend fun updateBook(book: Book) = bookDao.updateBook(book)

    override suspend fun deleteBook(book: Book) = bookDao.deleteBook(book)

    override suspend fun toggleFavourite(book: Book) {
        bookDao.updateBook(book.copy(isFavourite = !book.isFavourite))
    }

    override suspend fun clearAllFavourites() = bookDao.clearAllFavourites()

    override suspend fun ensureCatalogSeeded() {
        if (bookDao.getBookCount() == 0) {
            bookDao.insertBooks(SampleBookCatalog.initialBooks)
        }
    }

    override fun getUserProfileStream(): Flow<UserProfile?> = userProfileDao.getProfile()

    override suspend fun saveUserProfile(profile: UserProfile) =
        userProfileDao.upsertProfile(profile)

    override suspend fun getReferencedImagePaths(): Set<String> {
        val paths = mutableSetOf<String>()
        paths.addAll(bookDao.getAllCoverImagePaths())
        userProfileDao.getProfilePicturePath()?.let { paths.add(it) }
        return paths
    }
}
