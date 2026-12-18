package com.example.booksystem.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.booksystem.ui.components.LocalPhotoImage
import com.example.booksystem.ui.viewmodel.BookEntryUiState
import com.example.booksystem.ui.viewmodel.BookEntryViewModel

@Composable
fun AddEditBookScreen(
    entryViewModel: BookEntryViewModel,
    navController: NavHostController
) {
    val uiState by entryViewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    AddEditBookScreen(
        uiState = uiState,
        onTitleChange = entryViewModel::updateTitle,
        onAuthorChange = entryViewModel::updateAuthor,
        onYearChange = entryViewModel::updateYear,
        onGenreChange = entryViewModel::updateGenre,
        onIsbnChange = entryViewModel::updateIsbn,
        onRatingChange = entryViewModel::updateRating,
        onDescriptionChange = entryViewModel::updateDescription,
        onTakeCoverPhoto = { navController.navigate("camera_capture") },
        onClearCoverPhoto = { entryViewModel.updateCoverImagePath(null) },
        onSave = {
            coroutineScope.launch {
                if (entryViewModel.saveBook()) {
                    navController.popBackStack()
                }
            }
        },
        onCancel = { navController.popBackStack() }
    )
}

// Composable function that allows adding and editing book entries
// It takes in the current UI state, callbacks for handling user input, and navigation actions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookScreen(
    uiState: BookEntryUiState,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onGenreChange: (String) -> Unit,
    onIsbnChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTakeCoverPhoto: () -> Unit,
    onClearCoverPhoto: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditing) "Edit Book" else "Add a Book") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Cancel"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    BookFormFields(
                        uiState = uiState,
                        onTitleChange = onTitleChange,
                        onAuthorChange = onAuthorChange,
                        onYearChange = onYearChange,
                        onGenreChange = onGenreChange,
                        onIsbnChange = onIsbnChange,
                        onRatingChange = onRatingChange,
                        onDescriptionChange = onDescriptionChange,
                        modifier = Modifier.weight(1.4f)
                    )
                    CoverPhotoSection(
                        coverImagePath = uiState.coverImagePath,
                        onTakeCoverPhoto = onTakeCoverPhoto,
                        onClearCoverPhoto = onClearCoverPhoto,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            } else {
                CoverPhotoSection(
                    coverImagePath = uiState.coverImagePath,
                    onTakeCoverPhoto = onTakeCoverPhoto,
                    onClearCoverPhoto = onClearCoverPhoto,
                    modifier = Modifier.fillMaxWidth()
                )
                BookFormFields(
                    uiState = uiState,
                    onTitleChange = onTitleChange,
                    onAuthorChange = onAuthorChange,
                    onYearChange = onYearChange,
                    onGenreChange = onGenreChange,
                    onIsbnChange = onIsbnChange,
                    onRatingChange = onRatingChange,
                    onDescriptionChange = onDescriptionChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onSave,
                    enabled = uiState.isValid,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

// Composable function that displays the form fields for adding or editing a book entry
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookFormFields(
    uiState: BookEntryUiState,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onGenreChange: (String) -> Unit,
    onIsbnChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onDescriptionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var ratingExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = { Text("Book Title *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.author,
            onValueChange = onAuthorChange,
            label = { Text("Author *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.year,
            onValueChange = onYearChange,
            label = { Text("Year of Publication *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.genre,
            onValueChange = onGenreChange,
            label = { Text("Genre *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.isbn,
            onValueChange = onIsbnChange,
            label = { Text("ISBN (Optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = ratingExpanded,
            onExpandedChange = { ratingExpanded = it }
        ) {
            OutlinedTextField(
                value = "Rating: ${uiState.rating} / 5",
                onValueChange = {},
                readOnly = true,
                label = { Text("Rating (1-5)") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ratingExpanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = ratingExpanded,
                onDismissRequest = { ratingExpanded = false }
            ) {
                (1..5).forEach { stars ->
                    DropdownMenuItem(
                        text = { Text("$stars Star${if (stars > 1) "s" else ""}") },
                        onClick = {
                            onRatingChange(stars)
                            ratingExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            label = { Text("Notes / Description") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// Composable function that displays the cover photo section, allowing users to capture or clear a book cover image
@Composable
private fun CoverPhotoSection(
    coverImagePath: String?,
    onTakeCoverPhoto: () -> Unit,
    onClearCoverPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LocalPhotoImage(
            imagePath = coverImagePath,
            contentDescription = "Book Cover Preview",
            modifier = Modifier
                .width(88.dp)
                .height(120.dp)
                .clip(MaterialTheme.shapes.small)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onTakeCoverPhoto,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Capture Cover")
            }
            if (!coverImagePath.isNullOrBlank()) {
                OutlinedButton(
                    onClick = onClearCoverPhoto,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear Cover")
                }
            }
        }
    }
}
