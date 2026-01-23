package com.example.collegeschedule.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.collegeschedule.data.dto.GroupDto
import com.example.collegeschedule.data.dto.ScheduleByDateDto
import com.example.collegeschedule.data.local.PreferencesManager
import com.example.collegeschedule.data.repository.ScheduleRepository
import com.example.collegeschedule.utils.getWeekDateRange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

sealed class ScheduleState {
    object Loading : ScheduleState()
    data class Success(val schedule: List<ScheduleByDateDto>) : ScheduleState()
    data class Error(val message: String) : ScheduleState()
    data class GroupSelection(
        val groups: List<GroupDto>,
        val filteredGroups: List<GroupDto>,
        val searchQuery: String
    ) : ScheduleState()
}

class ScheduleViewModel(
    private val repository: ScheduleRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow<ScheduleState>(ScheduleState.Loading)
    val state: StateFlow<ScheduleState> = _state.asStateFlow()

    private val _selectedGroup = MutableStateFlow<String?>(null)
    val selectedGroup: StateFlow<String?> = _selectedGroup.asStateFlow()

    private val _favoriteGroups = MutableStateFlow<Set<String>>(emptySet())
    val favoriteGroups: StateFlow<Set<String>> = _favoriteGroups.asStateFlow()

    private var allGroups: List<GroupDto> = emptyList()
    private var isInGroupSelectionMode = true

    init {
        viewModelScope.launch {
            preferencesManager.favoriteGroups.collect { favorites ->
                _favoriteGroups.value = favorites
            }
        }

        viewModelScope.launch {
            preferencesManager.selectedGroup.collect { selected ->
                _selectedGroup.value = selected
                if (selected != null && !isInGroupSelectionMode) {
                    loadSchedule(selected, shouldSaveSelection = false)
                }
            }
        }

        loadAllGroups()
    }

    fun loadSchedule(groupName: String, shouldSaveSelection: Boolean = true) {
        isInGroupSelectionMode = false
        viewModelScope.launch {
            _state.value = ScheduleState.Loading
            try {
                val (start, end) = getWeekDateRange()
                val schedule = repository.loadSchedule(groupName, start, end)
                _state.value = ScheduleState.Success(schedule)

                if (shouldSaveSelection) {
                    preferencesManager.saveSelectedGroup(groupName)
                }
            } catch (e: Exception) {
                _state.value = ScheduleState.Error(e.message ?: "Ошибка загрузки расписания")
            }
        }
    }

    private fun loadAllGroups() {
        viewModelScope.launch {
            try {
                allGroups = repository.getAllGroups()
                showGroupSelection()
            } catch (e: Exception) {
                _state.value = ScheduleState.Error("Ошибка загрузки списка групп")
            }
        }
    }

    fun showGroupSelection() {
        isInGroupSelectionMode = true
        updateGroupSelectionState()
    }

    private fun updateGroupSelectionState(query: String = "") {
        val filtered = if (query.isBlank()) {
            allGroups
        } else {
            allGroups.filter { group ->
                group.groupName.contains(query, ignoreCase = true) ||
                        group.specialty.contains(query, ignoreCase = true)
            }
        }

        _state.value = ScheduleState.GroupSelection(
            groups = allGroups,
            filteredGroups = filtered,
            searchQuery = query
        )
    }

    fun searchGroups(query: String) {
        updateGroupSelectionState(query)
    }

    fun toggleFavoriteGroup(groupName: String) {
        viewModelScope.launch {
            val favorites = _favoriteGroups.value.toMutableSet()
            if (groupName in favorites) {
                preferencesManager.removeFavoriteGroup(groupName)
            } else {
                preferencesManager.addFavoriteGroup(groupName)
            }
        }
    }
}