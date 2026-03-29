package com.example.qalmy

import java.io.Serializable

data class Habit(
    var title: String,
    var description: String,
    var isDone: Boolean = false,
    var repeatDays: List<Int> = emptyList(), // 1 for Sunday, 2 for Monday, etc.
    var isNotificationOn: Boolean = false,
    var notificationTime: String? = null, // Format "HH:mm"
    val specificDates: MutableSet<String> = mutableSetOf() // Format "yyyy-MM-dd"
) : Serializable
