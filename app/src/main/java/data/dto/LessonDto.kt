// LessonDto.kt - проверьте, что поля nullable
package com.example.collegeschedule.data.dto

data class LessonDto(
    val lessonNumber: Int,
    val time: String?, // Может быть null
    val subject: String?, // Может быть null
    val teacher: String?, // Может быть null
    val teacherPosition: String?, // Может быть null
    val classroom: String?, // Может быть null
    val building: String?, // Может быть null
    val address: String?, // Может быть null
    val groupParts: Map<LessonGroupPart, LessonPartDto?> // Уже nullable
)