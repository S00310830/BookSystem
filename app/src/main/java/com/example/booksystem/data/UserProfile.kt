package com.example.booksystem.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity that stores user profile
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val fullName: String = "",
    val dateOfBirth: String = "",
    val profilePicturePath: String? = null
)
