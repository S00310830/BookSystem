package com.example.booksystem.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.booksystem.ui.AppViewModelProvider
import com.example.booksystem.ui.screens.AddEditBookScreen
import com.example.booksystem.ui.screens.BookDetailsScreen
import com.example.booksystem.ui.screens.CameraCaptureScreen
import com.example.booksystem.ui.screens.FavouritesScreen
import com.example.booksystem.ui.screens.HomeScreen
import com.example.booksystem.ui.screens.LibrariesScreen
import com.example.booksystem.ui.screens.SearchScreen
import com.example.booksystem.ui.screens.SettingsScreen
import com.example.booksystem.ui.screens.UpdateProfileScreen
import com.example.booksystem.ui.screens.ViewProfileScreen
import com.example.booksystem.ui.theme.BookSystemTheme
import com.example.booksystem.ui.viewmodel.BookEntryViewModel
import com.example.booksystem.ui.viewmodel.BookViewModel
import com.example.booksystem.ui.viewmodel.ProfileViewModel

@Composable
fun BookSystemApp(
    bookViewModel: BookViewModel = viewModel(factory = AppViewModelProvider.Factory),
    profileViewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val navController = rememberNavController()
    val preferences by bookViewModel.preferences.collectAsStateWithLifecycle()
    val sensorState by bookViewModel.sensorState.collectAsStateWithLifecycle()
    val useDarkTheme = preferences.darkModeEnabled || (preferences.autoThemeByLightSensor && sensorState.isLowLight)

    BookSystemTheme(darkTheme = useDarkTheme) {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = currentRoute == "home", onClick = { navController.navigate("home") }, icon = { Icon(Icons.Default.Home, "Home") }, label = { Text("Home") })
                    NavigationBarItem(selected = currentRoute == "search", onClick = { navController.navigate("search") }, icon = { Icon(Icons.Default.Search, "Search") }, label = { Text("Search") })
                    NavigationBarItem(selected = currentRoute == "libraries", onClick = { navController.navigate("libraries") }, icon = { Icon(Icons.Default.LocalLibrary, "Libraries") }, label = { Text("Libraries") })
                    NavigationBarItem(selected = currentRoute == "favourites", onClick = { navController.navigate("favourites") }, icon = { Icon(Icons.Default.Favorite, "Favourites") }, label = { Text("Favourites") })
                    NavigationBarItem(selected = currentRoute == "settings", onClick = { navController.navigate("settings") }, icon = { Icon(Icons.Default.Settings, "Settings") }, label = { Text("Settings") })
                }
            }
        ) { padding ->
            NavHost(navController = navController, startDestination = "home", modifier = Modifier.fillMaxSize().padding(padding)) {
                composable("home") { HomeScreen(bookViewModel, navController) }
                composable("search") { SearchScreen(bookViewModel, navController) }
                composable("libraries") { LibrariesScreen(bookViewModel) }
                composable("favourites") { FavouritesScreen(bookViewModel, navController) }
                composable("settings") { SettingsScreen(bookViewModel, profileViewModel, navController) }
                composable("book_details/{bookId}", listOf(navArgument("bookId") { type = NavType.LongType })) { backStack ->
                    val bookId = backStack.arguments?.getLong("bookId") ?: 0L
                    BookDetailsScreen(bookId, bookViewModel, navController)
                }
                composable("add_edit_book?bookId={bookId}", listOf(navArgument("bookId") { type = NavType.LongType; defaultValue = 0L })) { backStack ->
                    val entryViewModel: BookEntryViewModel = viewModel(factory = AppViewModelProvider.Factory)
                    val capturedPhoto = backStack.savedStateHandle.get<String>("captured_photo_path")
                    if (capturedPhoto != null) {
                        entryViewModel.updateCoverImagePath(capturedPhoto)
                        backStack.savedStateHandle.remove<String>("captured_photo_path")
                    }
                    AddEditBookScreen(entryViewModel, navController)
                }
                composable("view_profile") { ViewProfileScreen(profileViewModel, navController) }
                composable("update_profile") { backStack ->
                    val capturedPhoto = backStack.savedStateHandle.get<String>("captured_photo_path")
                    if (capturedPhoto != null) {
                        profileViewModel.updateProfilePicturePath(capturedPhoto)
                        backStack.savedStateHandle.remove<String>("captured_photo_path")
                    }
                    UpdateProfileScreen(profileViewModel, navController)
                }
                composable("camera_capture") {
                    CameraCaptureScreen(
                        onPhotoCaptured = { path ->
                            navController.previousBackStackEntry?.savedStateHandle?.set("captured_photo_path", path)
                            navController.popBackStack()
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
