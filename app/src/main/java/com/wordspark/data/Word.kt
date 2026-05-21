package com.wordspark.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey val word: String,
    val length: Int,
    val meaning: String,
    val phonetic: String,
    val partOfSpeech: String,
    val example: String,
    val lastShownDate: Long = 0L // 0 means never shown
)
