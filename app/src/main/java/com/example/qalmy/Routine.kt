package com.example.qalmy

import java.io.Serializable

data class Routine(
    val title: String,
    val subtitle: String,
    var count: Int = 0,
    var target: Int = 100,
    var isCompleted: Boolean = false,
    val dhikir: Dhikir? = null
) : Serializable