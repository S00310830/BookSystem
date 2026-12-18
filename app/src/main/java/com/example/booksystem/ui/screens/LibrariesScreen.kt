package com.example.booksystem.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booksystem.data.LibraryInfo
import com.example.booksystem.ui.viewmodel.BookViewModel

// Overloaded composables that display the Libraries screen, showing nearby libraries and their details
@Composable
fun LibrariesScreen(
    bookViewModel: BookViewModel
) {
    val libraries by bookViewModel.libraries.collectAsStateWithLifecycle()
    val selectedLibrary by bookViewModel.selectedLibrary.collectAsStateWithLifecycle()
    val preferences by bookViewModel.preferences.collectAsStateWithLifecycle()

    LibrariesScreen(
        libraries = libraries,
        selectedLibrary = selectedLibrary,
        locationServicesEnabled = preferences.locationServicesEnabled,
        onSelectLibrary = bookViewModel::selectLibrary,
        onUpdateUserLocation = bookViewModel::updateUserLocation
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrariesScreen(
    libraries: List<LibraryInfo>,
    selectedLibrary: LibraryInfo?,
    locationServicesEnabled: Boolean,
    onSelectLibrary: (String) -> Unit,
    onUpdateUserLocation: (Double?, Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var dropdownExpanded by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val location = getLastKnownDeviceLocation(context)
            onUpdateUserLocation(location?.latitude, location?.longitude)
        }
    }

    LaunchedEffect(locationServicesEnabled) {
        if (locationServicesEnabled) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                val location = getLastKnownDeviceLocation(context)
                onUpdateUserLocation(location?.latitude, location?.longitude)
            }
        } else {
            onUpdateUserLocation(null, null)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedLibrary?.name ?: "Select a nearby library",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select a nearby library") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    libraries.forEach { library ->
                        val distanceLabel = library.distanceKm?.let {
                            " (${"%.1f".format(it)} km)"
                        }.orEmpty()
                        DropdownMenuItem(
                            text = { Text("${library.name}$distanceLabel") },
                            onClick = {
                                onSelectLibrary(library.id)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            if (locationServicesEnabled) {
                OutlinedButton(
                    onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            val location = getLastKnownDeviceLocation(context)
                            onUpdateUserLocation(location?.latitude, location?.longitude)
                        } else {
                            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    }
                ) {
                    Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Locate")
                }
            }
        }

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    selectedLibrary?.let { library ->
                        SelectedLibraryCard(
                            library = library,
                            locationEnabled = locationServicesEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                LibraryBranchList(
                    libraries = libraries,
                    selectedId = selectedLibrary?.id,
                    onSelectLibrary = onSelectLibrary,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            selectedLibrary?.let { library ->
                SelectedLibraryCard(
                    library = library,
                    locationEnabled = locationServicesEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = "All Nearby Libraries",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            LibraryBranchList(
                libraries = libraries,
                selectedId = selectedLibrary?.id,
                onSelectLibrary = onSelectLibrary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// Card composable that displays library details
@Composable
private fun SelectedLibraryCard(
    library: LibraryInfo,
    locationEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = library.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            InfoLine(icon = Icons.Default.LocationOn, text = library.address)
            InfoLine(icon = Icons.Default.Schedule, text = library.openingHours)
            InfoLine(icon = Icons.Default.Phone, text = library.phone)

            val distanceText = when {
                !locationEnabled -> "Location Services disabled in Settings"
                library.distanceKm != null -> "${"%.1f".format(library.distanceKm)} km from your location"
                else -> "Tap the locate button to sort by distance"
            }
            Text(
                text = "Study seats available: ${library.availableSeats} • $distanceText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun InfoLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun LibraryBranchList(
    libraries: List<LibraryInfo>,
    selectedId: String?,
    onSelectLibrary: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        items(libraries, key = { it.id }) { library ->
            val isSelected = library.id == selectedId
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectLibrary(library.id) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = library.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = library.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    library.distanceKm?.let { km ->
                        Text(
                            text = "${"%.1f".format(km)} km",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun getLastKnownDeviceLocation(context: Context): Location? {
    val hasCoarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasCoarse) return null

    val manager = (context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager)
        ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
    for (provider in providers) {
        try {
            val location = manager.getLastKnownLocation(provider)
            if (location != null) return location
        } catch (_: SecurityException) {
            // Permission was revoked while checking.
        }
    }
    return null
}
