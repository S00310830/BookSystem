package com.example.booksystem.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.booksystem.data.Book
import com.example.booksystem.ui.components.LocalPhotoImage
import com.example.booksystem.ui.viewmodel.BookViewModel

// Composable that displays the Favourites / My Books screen, showing saved favourites and custom user-created books
@Composable
fun FavouritesScreen(
    bookViewModel: BookViewModel,
    navController: NavHostController
) {
    val myBooks by bookViewModel.myBooks.collectAsStateWithLifecycle()

    FavouritesScreen(
        books = myBooks,
        onAddBookClick = { navController.navigate("add_edit_book?bookId=0") },
        onBookClick = { bookId -> navController.navigate("book_details/$bookId") },
        onToggleFavourite = bookViewModel::toggleFavourite
    )
}

// Composable that displays the Favourites / My Books screen, showing saved favourites and custom user-created books
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(
    books: List<Book>,
    onAddBookClick: () -> Unit,
    onBookClick: (Long) -> Unit,
    onToggleFavourite: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Favourites / My Books") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddBookClick) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add a Book")
            }
        }
    ) { innerPadding ->
        if (books.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No favourites or custom books yet.",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Tap + to create a custom book or favourite one from Search.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(books, key = { it.id }) { book ->
                    FavouriteBookCard(
                        book = book,
                        onClick = { onBookClick(book.id) },
                        onToggleFavourite = { onToggleFavourite(book) }
                    )
                }
            }
        }
    }
}

// Composable that a card for a favourite book, displaying its properties and allowing favourite toggling
@Composable
private fun FavouriteBookCard(
    book: Book,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LocalPhotoImage(
                imagePath = book.coverImagePath,
                contentDescription = "${book.title} cover",
                modifier = Modifier
                    .size(width = 60.dp, height = 84.dp)
                    .clip(MaterialTheme.shapes.small)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${book.genre} • ${book.year} • ★ ${book.rating}/5",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (book.isCustom) {
                    Text(
                        text = "Custom Book",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onToggleFavourite) {
                Icon(
                    imageVector = if (book.isFavourite) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = "Toggle favourite",
                    tint = if (book.isFavourite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
