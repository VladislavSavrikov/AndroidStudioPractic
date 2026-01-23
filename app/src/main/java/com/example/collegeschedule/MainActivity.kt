package com.example.collegeschedule

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.collegeschedule.data.local.PreferencesManager
import com.example.collegeschedule.data.network.RetrofitInstance
import com.example.collegeschedule.data.repository.ScheduleRepository
import com.example.collegeschedule.ui.schedule.ScheduleViewModel
import com.example.collegeschedule.ui.theme.CollegeScheduleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CollegeScheduleTheme {
                CollegeScheduleApp()
            }
        }
    }
}

@Composable
fun CollegeScheduleApp() {
    val context = LocalContext.current

    // Создаем зависимости
    val api = remember { RetrofitInstance.api }
    val repository = remember { ScheduleRepository(api) }
    val preferencesManager = remember { PreferencesManager(context) }

    // Получаем ViewModel
    val viewModel: ScheduleViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ScheduleViewModel(repository, preferencesManager) as T
            }
        }
    )

    // Получаем состояние выбранной группы (используем collectAsState для StateFlow)
    val selectedGroup by viewModel.selectedGroup.collectAsState()

    // Навигация
    if (selectedGroup == null) {
        // Простой экран выбора группы
        androidx.compose.material3.Text(
            text = "Выберите группу",
            modifier = Modifier.fillMaxSize()
        )
    } else {
        // Основная навигация
        MainNavigation(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}