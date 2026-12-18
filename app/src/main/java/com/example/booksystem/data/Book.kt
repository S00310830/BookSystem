package com.example.booksystem.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Book data class entity
 */
@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val year: Int,
    val genre: String,
    val isbn: String,
    val rating: Int = 4,
    val isFavourite: Boolean = false,
    val isCustom: Boolean = false,
    val coverImagePath: String? = null,
    val description: String = ""
)
