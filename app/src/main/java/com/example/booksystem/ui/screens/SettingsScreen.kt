package com.example.booksystem.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.booksystem.data.UserPreferences
import com.example.booksystem.sensors.SensorUiState
import com.example.booksystem.ui.viewmodel.BookViewModel
import com.example.booksystem.ui.viewmodel.ProfileViewModel

// Overloaded composable that uses the book view model and profile view model to display the settings screen
@Composable
fun SettingsScreen(
    bookViewModel: BookViewModel,
    profileViewModel: ProfileViewModel,
    navController: NavHostController
) {
    val preferences by bookViewModel.preferences.collectAsStateWithLifecycle()
    val sensorState by bookViewModel.sensorState.collectAsStateWithLifecycle()

    SettingsScreen(
        preferences = preferences,
        sensorState = sensorState,
        onDarkModeChange = bookViewModel::setDarkMode,
        onAutoThemeChange = bookViewModel::setAutoThemeByLightSensor,
        onLocationServicesChange = bookViewModel::setLocationServices,
        onClearFavourites = bookViewModel::clearAllFavourites,
        onViewUserProfile = { navController.navigate("view_profile") },
        onUpdateUserProfile = {
            profileViewModel.loadFromSavedProfile()
            navController.navigate("update_profile")
        },
        onSyncCatalogNow = bookViewModel::syncCatalogNow
    )
}

// Composable that displays the settings screen and all the options
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    sensorState: SensorUiState,
    onDarkModeChange: (Boolean) -> Unit,
    onAutoThemeChange: (Boolean) -> Unit,
    onLocationServicesChange: (Boolean) -> Unit,
    onClearFavourites: () -> Unit,
    onViewUserProfile: () -> Unit,
    onUpdateUserProfile: () -> Unit,
    onSyncCatalogNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearDialog by remember { mutableStateOf(false) }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                SettingsTogglesCard(
                    preferences = preferences,
                    sensorState = sensorState,
                    onDarkModeChange = onDarkModeChange,
                    onAutoThemeChange = onAutoThemeChange,
                    onLocationServicesChange = onLocationServicesChange,
                    modifier = Modifier.weight(1f)
                )
                SettingsActionsColumn(
                    preferences = preferences,
                    onClearClick = { showClearDialog = true },
                    onViewUserProfile = onViewUserProfile,
                    onUpdateUserProfile = onUpdateUserProfile,
                    onSyncCatalogNow = onSyncCatalogNow,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            SettingsTogglesCard(
                preferences = preferences,
                sensorState = sensorState,
                onDarkModeChange = onDarkModeChange,
                onAutoThemeChange = onAutoThemeChange,
                onLocationServicesChange = onLocationServicesChange,
                modifier = Modifier.fillMaxWidth()
            )
            SettingsActionsColumn(
                preferences = preferences,
                onClearClick = { showClearDialog = true },
                onViewUserProfile = onViewUserProfile,
                onUpdateUserProfile = onUpdateUserProfile,
                onSyncCatalogNow = onSyncCatalogNow,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Favourites") },
            text = { Text("Remove all books from your favourites list?") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearFavourites()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Card that displays and holds the toggles for settings
@Composable
private fun SettingsTogglesCard(
    preferences: UserPreferences,
    sensorState: SensorUiState,
    onDarkModeChange: (Boolean) -> Unit,
    onAutoThemeChange: (Boolean) -> Unit,
    onLocationServicesChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingSwitchRow(
                title = "Dark Mode",
                subtitle = "Use dark color theme across the app",
                checked = preferences.darkModeEnabled,
                onCheckedChange = onDarkModeChange
            )
            SettingSwitchRow(
                title = "Auto Dark Mode (Light Sensor)",
                subtitle = sensorState.ambientLux?.let {
                    "Current light: ${it.toInt()} lx (switches below 15 lx)"
                } ?: "Adapts theme when ambient light is low",
                checked = preferences.autoThemeByLightSensor,
                onCheckedChange = onAutoThemeChange
            )
            SettingSwitchRow(
                title = "Location Services",
                subtitle = "Sort nearby libraries by distance",
                checked = preferences.locationServicesEnabled,
                onCheckedChange = onLocationServicesChange
            )
        }
    }
}

// Column that displays the action buttons for settings
@Composable
private fun SettingsActionsColumn(
    preferences: UserPreferences,
    onClearClick: () -> Unit,
    onViewUserProfile: () -> Unit,
    onUpdateUserProfile: () -> Unit,
    onSyncCatalogNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onClearClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Clear Favourites")
        }

        OutlinedButton(
            onClick = onViewUserProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("View User Profile")
        }

        Button(
            onClick = onUpdateUserProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Update User Profile")
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Background Catalog Maintenance",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = preferences.lastSyncSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onSyncCatalogNow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Run Catalog Sync Now")
                }
            }
        }
    }
}

// Renders a setting switch,  the parent owns its checked state and handles changes
@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
