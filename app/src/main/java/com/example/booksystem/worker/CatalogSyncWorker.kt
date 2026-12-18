package com.example.booksystem.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.booksystem.BookSystemApplication
import kotlinx.coroutines.flow.first
import java.io.File

// Work manager worker that synchronizes the catalog, cleans up unused images, and records sync results
class CatalogSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? BookSystemApplication ?: return Result.failure()
        val repository = app.container.booksRepository
        val preferences = app.container.userPreferencesRepository

        // Ensure the catalog is seeded before performing any work
        repository.ensureCatalogSeeded()

        // Clean up and remove any images without associated entries
        val referencedPaths = repository.getReferencedImagePaths()
        val photosDir = File(applicationContext.filesDir, PHOTOS_DIR_NAME)
        var removedFiles = 0
        if (photosDir.exists() && photosDir.isDirectory) {
            photosDir.listFiles()?.forEach { file ->
                if (file.isFile && file.absolutePath !in referencedPaths) {
                    if (file.delete()) {
                        removedFiles++
                    }
                }
            }
        }

        // Record a summary of the sync work done for logging
        val totalBooks = repository.getAllBooksStream().first().size
        val summary = "Synced $totalBooks books; cleaned $removedFiles unused photo(s)"
        preferences.recordSyncResult(summary)
        return Result.success()
    }

    // Constants for use throughout work manager processes
    companion object {
        const val PERIODIC_WORK_NAME = "booksystem_periodic_catalog_sync"
        const val ONE_TIME_WORK_NAME = "booksystem_immediate_catalog_sync"
        const val PHOTOS_DIR_NAME = "photos"
    }
}
