package com.example.collegeschedule.data.repository

import com.example.collegeschedule.data.api.ScheduleApi
import com.example.collegeschedule.data.dto.GroupDto
import com.example.collegeschedule.data.dto.ScheduleByDateDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ScheduleRepository(private val api: ScheduleApi) {

    suspend fun loadSchedule(
        group: String,
        start: String,
        end: String
    ): List<ScheduleByDateDto> {
        return api.getSchedule(group, start, end)
    }

    suspend fun getAllGroups(): List<GroupDto> {
        return api.getAllGroups()
    }

    fun searchGroups(query: String, allGroups: List<GroupDto>): List<GroupDto> {
        return if (query.isBlank()) {
            allGroups
        } else {
            allGroups.filter { group ->
                group.groupName.contains(query, ignoreCase = true) ||
                        group.specialty.contains(query, ignoreCase = true)
            }
        }
    }
}