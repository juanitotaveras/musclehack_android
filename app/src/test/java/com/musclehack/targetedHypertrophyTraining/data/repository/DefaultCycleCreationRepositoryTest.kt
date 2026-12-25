package com.musclehack.targetedHypertrophyTraining.data.repository

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DefaultCycleCreationRepositoryTest {

    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var repository: DefaultCycleCreationRepository

    @Before
    fun setUp() {
        dataSource = FakeTrackerDataSource()
        repository = DefaultCycleCreationRepository(
            dataSource,
            Dispatchers.Unconfined,
            ApplicationProvider.getApplicationContext()
        )
    }

    @Test
    fun `createBlank creates a cycle with no workouts`() = runTest {
        repository.createBlank("My Blank Cycle", 6)

        assertThat(dataSource.cycles).hasSize(1)
        assertThat(dataSource.cycles.first().name).isEqualTo("My Blank Cycle")
        assertThat(dataSource.cycles.first().numWeeks).isEqualTo(6)
        assertThat(dataSource.workouts).isEmpty()
    }

    @Test
    fun `createThreeDayFull creates cycle with two workouts named for their days`() = runTest {
        repository.createThreeDayFull("Full Body", 8, 8, 12)

        assertThat(dataSource.cycles).hasSize(1)
        assertThat(dataSource.cycles.first().name).isEqualTo("Full Body")
        assertThat(dataSource.workouts).hasSize(2)
        assertThat(dataSource.workouts.map { it.name })
            .containsExactly("Monday and Friday Workout", "Wednesday Workout")
        assertThat(dataSource.sets).isNotEmpty()
        assertThat(dataSource.sets.all { it.cycleId == dataSource.cycles.first().id }).isTrue()
    }

    @Test
    fun `createThreeDaySplit creates cycle with three workouts`() = runTest {
        repository.createThreeDaySplit("Split", 10, 6, 10)

        assertThat(dataSource.workouts).hasSize(3)
        assertThat(dataSource.workouts.map { it.name })
            .containsExactly("Monday Workout", "Wednesday Workout", "Friday Workout")
        assertThat(dataSource.sets).isNotEmpty()
    }

    @Test
    fun `createFiveDaySplit creates cycle with five workouts`() = runTest {
        repository.createFiveDaySplit("Five Day", 12, 8, 12)

        assertThat(dataSource.workouts).hasSize(5)
        assertThat(dataSource.sets).isNotEmpty()
        assertThat(dataSource.sets.all { it.workoutId != -1L }).isTrue()
    }
}
