package ru.fefu.publicholidays.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.fefu.publicholidays.ui.screen.FavouritesScreen
import ru.fefu.publicholidays.ui.screen.HolidayDetailScreen
import ru.fefu.publicholidays.ui.screen.HolidaysListScreen
import ru.fefu.publicholidays.ui.viewmodel.HolidayDetailViewModel
import ru.fefu.publicholidays.ui.viewmodel.HolidaysViewModel

@Composable
fun HolidaysNavGraph() {
    val navController = rememberNavController()
    val holidaysViewModel: HolidaysViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST
    ) {
        composable(Routes.LIST) {
            HolidaysListScreen(
                state = holidaysViewModel.uiState,
                onItemClick = { id -> navController.navigate(Routes.detailRoute(id)) },
                onOpenFavourites = { navController.navigate(Routes.FAVOURITES) },
                onRetry = { holidaysViewModel.loadHolidays() },
                onToggleFavourite = { date -> holidaysViewModel.toggleFavourite(date) },
                onLoad = { holidaysViewModel.loadHolidays() }
            )
        }

        composable(Routes.FAVOURITES) {
            FavouritesScreen(
                state = holidaysViewModel.favouritesUiState,
                onBack = { navController.popBackStack() },
                onItemClick = { id -> navController.navigate(Routes.detailRoute(id)) },
                onRemoveFavourite = { date -> holidaysViewModel.removeFromFavourites(date) }
            )
        }

        composable(
            route = Routes.DETAIL_ROUTE,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.StringType })
        ) {
            val detailViewModel: HolidayDetailViewModel = hiltViewModel()

            HolidayDetailScreen(
                state = detailViewModel.uiState,
                onBack = { navController.popBackStack() },
                onRetry = { detailViewModel.loadHoliday() }
            )
        }
    }
}