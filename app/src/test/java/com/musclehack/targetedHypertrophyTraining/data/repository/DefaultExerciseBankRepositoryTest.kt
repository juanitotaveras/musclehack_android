package com.musclehack.targetedHypertrophyTraining.data.repository

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.exerciseBank.entities.UserExercise
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DefaultExerciseBankRepositoryTest {

    private fun repositoryWith(dataSource: FakeTrackerDataSource): DefaultExerciseBankRepository {
        return DefaultExerciseBankRepository(
            ApplicationProvider.getApplicationContext(),
            dataSource
        )
    }

    @Test
    fun `getDefaultExercises returns non-empty default exercise list`() = runTest {
        val repository = repositoryWith(FakeTrackerDataSource())

        val defaults = repository.getDefaultExercises()

        assertThat(defaults.categories).isNotEmpty()
        assertThat(defaults.allExercises).isNotEmpty()
    }

    @Test
    fun `isExerciseNameInBank returns true when name was added`() = runTest {
        val dataSource = FakeTrackerDataSource()
        dataSource.exerciseBankNames.add("Barbell Squat")
        val repository = repositoryWith(dataSource)

        assertThat(repository.isExerciseNameInBank("Barbell Squat")).isTrue()
        assertThat(repository.isExerciseNameInBank("Unknown Exercise")).isFalse()
    }

    @Test
    fun `addExerciseNameToBank returns success and stores name`() = runTest {
        val dataSource = FakeTrackerDataSource()
        val repository = repositoryWith(dataSource)

        val result = repository.addExerciseNameToBank("Deadlift")

        assertThat(result).isEqualTo(Result.Success("Deadlift"))
        assertThat(dataSource.exerciseBankNames).contains("Deadlift")
    }

    @Test
    fun `addExerciseNameToBank returns error when data source throws`() = runTest {
        val dataSource = FakeTrackerDataSource()
        dataSource.exceptionToThrow = Exception("insert failed")
        val repository = repositoryWith(dataSource)

        val result = repository.addExerciseNameToBank("Deadlift")

        assertThat(result).isInstanceOf(Result.Error::class.java)
    }

    @Test
    fun `getUserExercises returns success with exercises from data source`() = runTest {
        val exercise = UserExercise(1L, "Custom Exercise")
        val dataSource = FakeTrackerDataSource(initialUserExercises = listOf(exercise))
        val repository = repositoryWith(dataSource)

        val result = repository.getUserExercises()

        assertThat(result).isEqualTo(Result.Success(listOf(exercise)))
    }

    @Test
    fun `getUserExercises returns error when data source throws`() = runTest {
        val dataSource = FakeTrackerDataSource()
        dataSource.exceptionToThrow = Exception("query failed")
        val repository = repositoryWith(dataSource)

        val result = repository.getUserExercises()

        assertThat(result).isInstanceOf(Result.Error::class.java)
    }

    @Test
    fun `deleteUserExercise removes exercise and returns success`() = runTest {
        val exercise = UserExercise(1L, "Custom Exercise")
        val dataSource = FakeTrackerDataSource(initialUserExercises = listOf(exercise))
        val repository = repositoryWith(dataSource)

        val result = repository.deleteUserExercise("Custom Exercise")

        assertThat(result).isEqualTo(Result.Success(null))
        assertThat(dataSource.userExercises).isEmpty()
    }

    @Test
    fun `deleteUserExercise returns error when data source throws`() = runTest {
        val dataSource = FakeTrackerDataSource()
        dataSource.exceptionToThrow = Exception("delete failed")
        val repository = repositoryWith(dataSource)

        val result = repository.deleteUserExercise("Custom Exercise")

        assertThat(result).isInstanceOf(Result.Error::class.java)
    }
}
