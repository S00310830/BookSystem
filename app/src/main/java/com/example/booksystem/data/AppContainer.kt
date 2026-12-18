package com.example.booksystem.data

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.booksystem.sensors.DeviceSensorMonitor
import com.example.booksystem.worker.CatalogSyncWorker
import java.util.concurrent.TimeUnit

/**
 * Holds apps repositories and instantiates them as well as work manager helpers
 */
class AppContainer(private val context: Context) {

    private val database: BookDatabase by lazy {
        BookDatabase.getDatabase(context)
    }

    val booksRepository: BooksRepository by lazy {
        OfflineBooksRepository(
            bookDao = database.bookDao(),
            userProfileDao = database.userProfileDao()
        )
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }

    val librariesRepository: LibrariesRepository by lazy {
        LibrariesRepository()
    }

    val sensorMonitor: DeviceSensorMonitor by lazy {
        DeviceSensorMonitor(context)
    }

    private val workManager: WorkManager by lazy {
        WorkManager.getInstance(context)
    }

    // Builds a work manager background process to run every 24 hours and sync the book catalog
    fun schedulePeriodicCatalogSync() {
        val request = PeriodicWorkRequestBuilder<CatalogSyncWorker>(24, TimeUnit.HOURS).build()
        workManager.enqueueUniquePeriodicWork(
            CatalogSyncWorker.PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    // Function to trigger immediate catalog sync if sync request through UI is sent
    fun triggerImmediateCatalogSync() {
        val request = OneTimeWorkRequestBuilder<CatalogSyncWorker>().build()
        workManager.enqueueUniqueWork(
            CatalogSyncWorker.ONE_TIME_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
