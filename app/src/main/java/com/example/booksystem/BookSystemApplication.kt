package com.example.booksystem

import android.app.Application
import com.example.booksystem.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Sets up the app and seeds the catalog on first launch, and schedules periodic catalog syncs
class BookSystemApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        applicationScope.launch {
            container.booksRepository.ensureCatalogSeeded()
        }
        container.schedulePeriodicCatalogSync()
    }
}
