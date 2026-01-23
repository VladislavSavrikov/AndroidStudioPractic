package com.example.collegeschedule

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.example.collegeschedule.ui.favorites.FavoritesScreen
import com.example.collegeschedule.ui.schedule.ScheduleScreen
import com.example.collegeschedule.ui.schedule.ScheduleViewModel

enum class AppDestination(
    val label: String,
    val icon: ImageVector
) {
    SCHEDULE("Расписание", Icons.Default.Home),
    FAVORITES("Избранное", Icons.Default.Favorite),
    SETTINGS("Настройки", Icons.Default.Settings)
}

@Composable
fun MainNavigation(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    var currentDestination by rememberSaveable {
        mutableStateOf(AppDestination.SCHEDULE)
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) },
                        selected = currentDestination == destination,
                        onClick = { currentDestination = destination }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (currentDestination) {
            AppDestination.SCHEDULE -> {
                ScheduleScreen(
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            AppDestination.FAVORITES -> {
                FavoritesScreen(
                    viewModel = viewModel,
                    onGroupClick = { groupName ->
                        viewModel.loadSchedule(groupName)
                        currentDestination = AppDestination.SCHEDULE
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            AppDestination.SETTINGS -> {
                // Экран настроек (можно реализовать позже)
                Text(
                    text = "Настройки",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

// Preview функция без параметров
@Preview(showBackground = true)
@Composable
fun MainNavigationPreview() {
    // Для Preview создаем моковый ViewModel
    MainNavigation(
        viewModel = ScheduleViewModel(
            repository = com.example.collegeschedule.data.repository.ScheduleRepository(
                api = com.example.collegeschedule.data.network.RetrofitInstance.api
            ),
            preferencesManager = com.example.collegeschedule.data.local.PreferencesManager(
                context = androidx.compose.ui.platform.LocalContext.current
            )
        ),
        modifier = Modifier.fillMaxSize()
    )
}

// Или более простая Preview
@Preview
@Composable
fun SimpleNavigationPreview() {
    MaterialTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    AppDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) },
                            selected = destination == AppDestination.SCHEDULE,
                            onClick = { }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Text(
                text = "Preview экрана",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}