package com.example.booksystem.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booksystem.data.BooksRepository
import com.example.booksystem.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Form state for the ProfileViewModel, representing the current state of the user profile form
data class ProfileFormState(
    val fullName: String = "",
    val dateOfBirth: String = "",
    val profilePicturePath: String? = null
) {
    val isValid: Boolean
        get() = fullName.isNotBlank() && dateOfBirth.isNotBlank()
}

// View Model for managing the user profile, including loading, updating, and saving profile information
class ProfileViewModel(
    private val booksRepository: BooksRepository
) : ViewModel() {

    val savedProfile: StateFlow<UserProfile> = booksRepository.getUserProfileStream()
        .map { it ?: UserProfile(fullName = "Reader", dateOfBirth = "2000-01-01") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserProfile(fullName = "Reader", dateOfBirth = "2000-01-01")
        )

    private val _formState = MutableStateFlow(ProfileFormState())
    val formState: StateFlow<ProfileFormState> = _formState.asStateFlow()

    init {
        viewModelScope.launch {
            booksRepository.getUserProfileStream().collect { existing ->
                if (existing != null && _formState.value.fullName.isBlank()) {
                    _formState.value = ProfileFormState(
                        fullName = existing.fullName,
                        dateOfBirth = existing.dateOfBirth,
                        profilePicturePath = existing.profilePicturePath
                    )
                }
            }
        }
    }

    fun loadFromSavedProfile() {
        val current = savedProfile.value
        _formState.value = ProfileFormState(
            fullName = current.fullName,
            dateOfBirth = current.dateOfBirth,
            profilePicturePath = current.profilePicturePath
        )
    }

    fun updateFullName(value: String) = _formState.update { it.copy(fullName = value) }
    fun updateDateOfBirth(value: String) = _formState.update { it.copy(dateOfBirth = value) }
    fun updateProfilePicturePath(path: String?) =
        _formState.update { it.copy(profilePicturePath = path) }

    fun clearProfilePicture() = _formState.update { it.copy(profilePicturePath = null) }

    suspend fun saveProfile(): Boolean {
        val form = _formState.value
        if (!form.isValid) return false
        booksRepository.saveUserProfile(
            UserProfile(
                id = 1,
                fullName = form.fullName.trim(),
                dateOfBirth = form.dateOfBirth.trim(),
                profilePicturePath = form.profilePicturePath
            )
        )
        return true
    }
}
