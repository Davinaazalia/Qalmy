package com.example.qalmy

import java.io.Serializable

data class Habit(
    val title: String,
    val description: String,
    var isDone: Boolean = false
) : Serializable
