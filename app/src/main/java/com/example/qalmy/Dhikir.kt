package com.example.qalmy

import java.io.Serializable

data class Dhikir(
    val title: String,
    val arabic: String = "",
    val transliteration: String = "",
    val translation: String = ""
) : Serializable