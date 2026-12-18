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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.booksystem.data.UserProfile
import com.example.booksystem.ui.components.LocalPhotoImage
import com.example.booksystem.ui.viewmodel.ProfileFormState
import com.example.booksystem.ui.viewmodel.ProfileViewModel

// Overload composables using view models
@Composable
fun ViewProfileScreen(
    profileViewModel: ProfileViewModel,
    navController: NavHostController
) {
    val profile by profileViewModel.savedProfile.collectAsStateWithLifecycle()

    ViewProfileScreen(
        profile = profile,
        onUpdateClick = {
            profileViewModel.loadFromSavedProfile()
            navController.navigate("update_profile")
        },
        onBackClick = { navController.popBackStack() }
    )
}

@Composable
fun UpdateProfileScreen(
    profileViewModel: ProfileViewModel,
    navController: NavHostController
) {
    val formState by profileViewModel.formState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    UpdateProfileScreen(
        formState = formState,
        onFullNameChange = profileViewModel::updateFullName,
        onDateOfBirthChange = profileViewModel::updateDateOfBirth,
        onUploadPhotoClick = { navController.navigate("camera_capture") },
        onClearUploadClick = profileViewModel::clearProfilePicture,
        onSaveClick = {
            coroutineScope.launch {
                if (profileViewModel.saveProfile()) {
                    navController.popBackStack()
                }
            }
        },
        onCancelClick = { navController.popBackStack() }
    )
}

// Composable that displays the profile screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewProfileScreen(
    profile: UserProfile,
    onUpdateClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("View Profile") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LocalPhotoImage(
                        imagePath = profile.profilePicturePath,
                        contentDescription = "Profile Picture",
                        fallbackIcon = Icons.Default.Person,
                        modifier = Modifier
                            .size(150.dp)
                            .clip(MaterialTheme.shapes.large)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProfileInfoCard(label = "Full Name", value = profile.fullName)
                        ProfileInfoCard(label = "Date of Birth", value = profile.dateOfBirth)
                    }
                }
            } else {
                ProfileInfoCard(label = "Full Name", value = profile.fullName)
                ProfileInfoCard(label = "Date of Birth", value = profile.dateOfBirth)
                LocalPhotoImage(
                    imagePath = profile.profilePicturePath,
                    contentDescription = "Profile Picture",
                    fallbackIcon = Icons.Default.Person,
                    modifier = Modifier
                        .size(180.dp)
                        .clip(MaterialTheme.shapes.large)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onUpdateClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Update")
                }
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }
            }
        }
    }
}

// Composable that allows the user to update their profile, including full name, date of birth, and profile picture
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProfileScreen(
    formState: ProfileFormState,
    onFullNameChange: (String) -> Unit,
    onDateOfBirthChange: (String) -> Unit,
    onUploadPhotoClick: () -> Unit,
    onClearUploadClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Update Profile") },
                navigationIcon = {
                    IconButton(onClick = onCancelClick) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = formState.fullName,
                            onValueChange = onFullNameChange,
                            label = { Text("Full Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = formState.dateOfBirth,
                            onValueChange = onDateOfBirthChange,
                            label = { Text("Date of Birth (YYYY-MM-DD) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    ProfilePictureControls(
                        profilePicturePath = formState.profilePicturePath,
                        onUploadPhotoClick = onUploadPhotoClick,
                        onClearUploadClick = onClearUploadClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                OutlinedTextField(
                    value = formState.fullName,
                    onValueChange = onFullNameChange,
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = formState.dateOfBirth,
                    onValueChange = onDateOfBirthChange,
                    label = { Text("Date of Birth (YYYY-MM-DD) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ProfilePictureControls(
                    profilePicturePath = formState.profilePicturePath,
                    onUploadPhotoClick = onUploadPhotoClick,
                    onClearUploadClick = onClearUploadClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onSaveClick,
                    enabled = formState.isValid,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

// Composable that displays the profile picture controls, including upload and clear buttons
@Composable
private fun ProfilePictureControls(
    profilePicturePath: String?,
    onUploadPhotoClick: () -> Unit,
    onClearUploadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LocalPhotoImage(
            imagePath = profilePicturePath,
            contentDescription = "Profile Picture",
            fallbackIcon = Icons.Default.Person,
            modifier = Modifier
                .size(130.dp)
                .clip(MaterialTheme.shapes.medium)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onUploadPhotoClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload")
            }
            OutlinedButton(
                onClick = onClearUploadClick,
                enabled = !profilePicturePath.isNullOrBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear Upload")
            }
        }
    }
}

// Composable that displays a card with the profile information, including a label and its corresponding value
@Composable
private fun ProfileInfoCard(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = value.ifBlank { "Not set" },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
