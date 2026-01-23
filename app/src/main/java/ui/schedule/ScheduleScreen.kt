package com.example.collegeschedule.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeschedule.data.dto.LessonDto
import com.example.collegeschedule.data.dto.ScheduleByDateDto

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val selectedGroup by viewModel.selectedGroup.collectAsState()

    Column(modifier = modifier.padding(16.dp)) {
        selectedGroup?.let { groupName ->
            Text(
                text = "Группа: $groupName",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        when (state) {
            is ScheduleState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ScheduleState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = (state as ScheduleState.Error).message)
                }
            }

            is ScheduleState.Success -> {
                val schedule = (state as ScheduleState.Success).schedule
                if (schedule.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Расписание отсутствует")
                    }
                } else {
                    BasicScheduleList(schedule)
                }
            }

            else -> {}
        }
    }
}

@Composable
fun BasicScheduleList(data: List<ScheduleByDateDto>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(data) { day ->
            BasicDayCard(day)
        }
    }
}

@Composable
fun BasicDayCard(day: ScheduleByDateDto) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${day.weekday} (${day.lessonDate})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (day.lessons.isEmpty()) {
                Text("Нет занятий")
            } else {
                day.lessons.forEach { lesson ->
                    BasicLessonItem(lesson)
                }
            }
        }
    }
}

@Composable
fun BasicLessonItem(lesson: LessonDto) {
    Column(
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Row {
            Text(
                text = "${lesson.lessonNumber}. ${lesson.time ?: "Время не указано"}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Text(
            text = lesson.subject ?: "Предмет не указан",
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = lesson.teacher ?: "Преподаватель не указан",
            style = MaterialTheme.typography.bodyMedium
        )

        val buildingText = lesson.building ?: "Корпус не указан"
        val classroomText = if (lesson.classroom.isNullOrBlank()) "Аудитория не указана" else "ауд. ${lesson.classroom}"
        Text(
            text = "$buildingText, $classroomText",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}