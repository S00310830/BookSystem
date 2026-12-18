package com.example.booksystem.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.booksystem.data.Book
import com.example.booksystem.ui.viewmodel.BookViewModel

// Composable that displays the Home screen, showing the search bar and landing page
@Composable
fun HomeScreen(
    bookViewModel: BookViewModel,
    navController: NavHostController
) {
    val searchQuery by bookViewModel.searchQuery.collectAsStateWithLifecycle()
    val allBooks by bookViewModel.allBooks.collectAsStateWithLifecycle()
    val myBooks by bookViewModel.myBooks.collectAsStateWithLifecycle()
    val recommendedBook by bookViewModel.recommendedBook.collectAsStateWithLifecycle()

    HomeScreen(
        searchQuery = searchQuery,
        onSearchQueryChange = bookViewModel::updateSearchQuery,
        onSubmitSearch = { navController.navigate("search") },
        totalBookCount = allBooks.size,
        favouriteCount = myBooks.size,
        recommendedBook = recommendedBook,
        onOpenRecommendedBook = { bookId ->
            bookViewModel.dismissRecommendedBook()
            navController.navigate("book_details/$bookId")
        },
        onDismissRecommendedBook = bookViewModel::dismissRecommendedBook
    )
}

@Composable
fun HomeScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    totalBookCount: Int,
    favouriteCount: Int,
    recommendedBook: Book?,
    onOpenRecommendedBook: (Long) -> Unit,
    onDismissRecommendedBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        HomeBrandingHeader(totalBookCount = totalBookCount, favouriteCount = favouriteCount)
        Spacer(modifier = Modifier.height(8.dp))
        HomeSearchBar(
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onSubmitSearch = onSubmitSearch
        )
        Text(
            text = "Shake your phone to find a random book.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (recommendedBook != null) {
        AlertDialog(
            onDismissRequest = onDismissRecommendedBook,
            title = { Text("Book Recommendation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = recommendedBook.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("by ${recommendedBook.author} (${recommendedBook.year})")
                    Text(
                        text = "${recommendedBook.genre} • Rating: ${recommendedBook.rating}/5",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { onOpenRecommendedBook(recommendedBook.id) }) {
                    Text("View Details")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRecommendedBook) {
                    Text("Close")
                }
            }
        )
    }
}

// Composable that displays the Home screen, showing the search bar and app branding 
@Composable
private fun HomeBrandingHeader(
    totalBookCount: Int,
    favouriteCount: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = "BookSystem Logo",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = "BookSystem",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$totalBookCount books in catalog • $favouriteCount in My Books",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Search bar
@Composable
private fun HomeSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = Modifier
            .widthIn(max = 488.dp)
            .fillMaxWidth(),
        placeholder = { Text("Search a book...") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
        trailingIcon = {
            IconButton(onClick = onSubmitSearch) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search books"
                )
            }
        }
    )
}

