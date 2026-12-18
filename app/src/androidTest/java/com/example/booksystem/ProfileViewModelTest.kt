package com.example.booksystem

import android.content.Context
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.booksystem.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val viewModelStore = ViewModelStore()
    private lateinit var database: InMemoryBookDatabase

    private val repository
        get() = database.booksRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = InMemoryBookDatabase(context)
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun saveProfile_validDetails_persistsProfileAndPhoto() = runTest(context = testDispatcher) {
        val viewModel = ProfileViewModel(repository)
        viewModelStore.put("profile", viewModel)

        viewModel.updateFullName("Isaac Murphy")
        viewModel.updateDateOfBirth("2001-05-14")
        viewModel.updateProfilePicturePath("/data/user/0/com.example.booksystem/files/photos/avatar.jpg")

        assertTrue(viewModel.formState.value.isValid)
        assertTrue(viewModel.saveProfile())

        val saved = repository.getUserProfileStream().first()
        assertEquals("Isaac Murphy", saved?.fullName)
        assertEquals("2001-05-14", saved?.dateOfBirth)
        assertEquals(
            "/data/user/0/com.example.booksystem/files/photos/avatar.jpg",
            saved?.profilePicturePath
        )
    }

    @Test
    fun clearProfilePicture_removesPicturePathAndRejectsBlankName() = runTest(context = testDispatcher) {
        val viewModel = ProfileViewModel(repository)
        viewModelStore.put("profile", viewModel)

        viewModel.updateProfilePicturePath("/tmp/pic.jpg")
        viewModel.clearProfilePicture()
        assertNull(viewModel.formState.value.profilePicturePath)

        viewModel.updateFullName("")
        viewModel.updateDateOfBirth("2001-05-14")
        assertFalse(viewModel.formState.value.isValid)
        assertFalse(viewModel.saveProfile())
    }
}
