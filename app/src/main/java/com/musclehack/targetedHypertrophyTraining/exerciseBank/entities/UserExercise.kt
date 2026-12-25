package com.musclehack.targetedHypertrophyTraining.exerciseBank.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A user-created exercise to be inserted into the Exercise Bank.
 */
@Entity(tableName = "userExercises")
data class UserExercise(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    val name: String
) {

    override fun toString() = name

    fun areContentsEqual(other: UserExercise) =
        id == other.id && name == other.name
}