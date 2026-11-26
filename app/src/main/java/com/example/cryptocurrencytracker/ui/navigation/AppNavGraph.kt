package com.example.cryptocurrencytracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cryptocurrencytracker.domain.repository.CoinRepository
import com.example.cryptocurrencytracker.domain.repository.SettingsRepository
import com.example.cryptocurrencytracker.ui.details.CoinDetailsRoute
import com.example.cryptocurrencytracker.ui.details.CoinDetailsViewModel
import com.example.cryptocurrencytracker.ui.details.CoinDetailsViewModelFactory
import com.example.cryptocurrencytracker.ui.list.CoinListRoute
import com.example.cryptocurrencytracker.ui.list.CoinListViewModel
import com.example.cryptocurrencytracker.ui.list.CoinListViewModelFactory
import com.example.cryptocurrencytracker.ui.settings.SettingsRoute
import com.example.cryptocurrencytracker.ui.settings.SettingsViewModel
import com.example.cryptocurrencytracker.ui.settings.SettingsViewModelFactory

@Composable
fun AppNavGraph(
    repository: CoinRepository,
    settingsRepository: SettingsRepository,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LIST,
        modifier = modifier
    ) {
        composable(Routes.LIST) {
            val viewModel: CoinListViewModel = viewModel(
                factory = CoinListViewModelFactory(repository, settingsRepository)
            )
            CoinListRoute(
                viewModel = viewModel,
                onNavigateToDetails = { coinId ->
                    navController.navigateSingleTop(Routes.details(coinId))
                },
                onNavigateToSettings = {
                    navController.navigateSingleTop(Routes.SETTINGS)
                }
            )
        }

        composable(
            route = Routes.DETAILS,
            arguments = listOf(
                navArgument(Routes.ARG_COIN_ID) { type = NavType.StringType }
            )
        ) {
            val viewModel: CoinDetailsViewModel = viewModel(
                factory = CoinDetailsViewModelFactory(repository, settingsRepository)
            )
            CoinDetailsRoute(
                viewModel = viewModel,
                onBack = { navController.navigateBack() }
            )
        }

        composable(Routes.SETTINGS) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(settingsRepository)
            )
            SettingsRoute(
                viewModel = viewModel,
                onBack = { navController.navigateBack() }
            )
        }
    }
}

private fun NavController.navigateSingleTop(route: String) {
    navigate(route) { launchSingleTop = true }
}

private fun NavController.navigateBack() {
    if (previousBackStackEntry != null) {
        popBackStack()
    }
}