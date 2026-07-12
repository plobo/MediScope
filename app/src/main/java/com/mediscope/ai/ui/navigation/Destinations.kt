package com.mediscope.ai.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(val route: String) {
    data object Home : Destination("home")
    data object Search : Destination("search")
    data object Favorites : Destination("favorites")

    data object Details : Destination("details/{diseaseId}") {
        const val ARG_ID = "diseaseId"
        fun createRoute(diseaseId: String) = "details/$diseaseId"
    }
}

enum class TopLevelDestination(
    val destination: Destination,
    val label: String,
    val icon: ImageVector,
) {
    HOME(Destination.Home, "Home", Icons.Outlined.Home),
    SEARCH(Destination.Search, "Search", Icons.Outlined.Search),
    FAVORITES(Destination.Favorites, "Favorites", Icons.Outlined.Favorite),
}
