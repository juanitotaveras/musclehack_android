package com.musclehack.targetedHypertrophyTraining.workoutTracker.entities

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "exerciseNotes", primaryKeys = ["setId", "day"],
    foreignKeys = [ForeignKey(
        entity = ExerciseLog::class,
        parentColumns = arrayOf("setId", "day"),
        childColumns = arrayOf("setId", "day"),
        onDelete = ForeignKey.CASCADE
    )]
)
data class ExerciseNote(
    val setId: Long,
    val day: Int,
    val note: String,
    val date: Long
)