package com.example.alertavecinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.alertavecinal.presentation.auth.LoginScreen
import com.example.alertavecinal.presentation.auth.LoginViewModel
import com.example.alertavecinal.presentation.create.CreateReportScreen
import com.example.alertavecinal.presentation.create.CreateReportViewModel
import com.example.alertavecinal.presentation.feed.IncidentsScreen
import com.example.alertavecinal.presentation.feed.IncidentsViewModel
import com.example.alertavecinal.presentation.preferences.PreferencesScreen
import com.example.alertavecinal.presentation.preferences.PreferencesViewModel
import com.example.alertavecinal.ui.theme.AlertaVecinalTheme
import org.koin.androidx.compose.koinViewModel

private enum class AppRoute {
    FEED,
    CREATE,
    LOGIN,
    PREFERENCES
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferencesViewModel: PreferencesViewModel = koinViewModel()
            val prefsState by preferencesViewModel.uiState.collectAsState()

            AlertaVecinalTheme(darkTheme = prefsState.darkTheme) {
                var currentRoute by remember { mutableStateOf(AppRoute.FEED) }

                BackHandler(enabled = currentRoute != AppRoute.FEED) {
                    currentRoute = AppRoute.FEED
                }

                when (currentRoute) {
                    AppRoute.FEED -> {
                        val incidentsViewModel: IncidentsViewModel = koinViewModel()
                        IncidentsScreen(
                            viewModel = incidentsViewModel,
                            onNavigateToCreate = { currentRoute = AppRoute.CREATE },
                            onNavigateToPreferences = { currentRoute = AppRoute.PREFERENCES },
                            onNavigateToLogin = { currentRoute = AppRoute.LOGIN }
                        )
                    }

                    AppRoute.CREATE -> {
                        val createViewModel: CreateReportViewModel = koinViewModel()
                        CreateReportScreen(
                            viewModel = createViewModel,
                            onNavigateBack = { currentRoute = AppRoute.FEED }
                        )
                    }

                    AppRoute.LOGIN -> {
                        val loginViewModel: LoginViewModel = koinViewModel()
                        LoginScreen(
                            viewModel = loginViewModel,
                            onAuthenticated = { currentRoute = AppRoute.FEED },
                            onNavigateBack = { currentRoute = AppRoute.FEED }
                        )
                    }

                    AppRoute.PREFERENCES -> {
                        PreferencesScreen(
                            viewModel = preferencesViewModel,
                            onNavigateBack = { currentRoute = AppRoute.FEED },
                            onNavigateToLogin = { currentRoute = AppRoute.LOGIN }
                        )
                    }
                }
            }
        }
    }
}