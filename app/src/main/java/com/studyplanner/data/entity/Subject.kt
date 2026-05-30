package com.studyplanner.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val colorHex: String = "#6750A4",
    val emoji: String = "📚",
    val createdAt: Long = System.currentTimeMillis()
)
