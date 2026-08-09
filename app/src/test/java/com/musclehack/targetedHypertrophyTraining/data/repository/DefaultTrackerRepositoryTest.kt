package com.musclehack.targetedHypertrophyTraining.data.repository

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.Event
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseLog
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseNote
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import com.musclehack.targetedHypertrophyTraining.workoutTracker.training.TimerChangeEvent
import com.musclehack.targetedHypertrophyTraining.workoutTracker.training.TimerEventType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class DefaultTrackerRepositoryTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var repository: DefaultTrackerRepository

    private val cycle = Cycle.createDefault("Cycle A", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val set = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L)

    @Before
    fun setUp() {
        dataSource = FakeTrackerDataSource(
            initialCycles = listOf(cycle),
            initialWorkouts = listOf(workout),
            initialSets = listOf(set)
        )
        repository = DefaultTrackerRepository(
            dataSource,
            Dispatchers.Unconfined,
            ApplicationProvider.getApplicationContext()
        )
    }

    @Test
    fun `getCycles delegates to data source`() = runTest {
        assertThat(repository.getCycles()).isEqualTo(Result.Success(listOf(cycle)))
    }

    @Test
    fun `observeCycles delegates to data source`() {
        assertThat(repository.observeCycles().getOrAwaitValue()).containsExactly(cycle)
    }

    @Test
    fun `deleteCycle removes cycle via data source`() = runTest {
        repository.deleteCycle(cycle)

        assertThat(dataSource.cycles).isEmpty()
    }

    @Test
    fun `changeCycleDuration updates duration via data source`() = runTest {
        repository.changeCycleDuration(cycle, 16)

        assertThat(dataSource.cycles.first().numWeeks).isEqualTo(16)
    }

    @Test
    fun `changeCycleName updates name via data source`() = runTest {
        repository.changeCycleName(cycle, "New Name")

        assertThat(dataSource.cycles.first().name).isEqualTo("New Name")
    }

    @Test
    fun `insertSet adds set via data source`() = runTest {
        val newSet = ExerciseSet.createDefault("Bench", 8, 12, 90)

        repository.insertSet(newSet)

        assertThat(dataSource.sets).hasSize(2)
    }

    @Test
    fun `observeWorkouts delegates to data source`() {
        val result = repository.observeWorkouts(cycle.id).getOrAwaitValue()

        assertThat(result).isEqualTo(Result.Success(listOf(workout)))
    }

    @Test
    fun `getCycleById delegates to data source`() = runTest {
        assertThat(repository.getCycleById(cycle.id)).isEqualTo(Result.Success(cycle))
    }

    @Test
    fun `updateWorkout delegates to data source`() = runTest {
        val updated = workout.copy(lastDayViewed = 3)

        repository.updateWorkout(updated)

        assertThat(dataSource.workouts.first().lastDayViewed).isEqualTo(3)
    }

    @Test
    fun `updateWorkoutName delegates to data source`() = runTest {
        repository.updateWorkoutName(workout, "New Workout Name")

        assertThat(dataSource.workouts.first().name).isEqualTo("New Workout Name")
    }

    @Test
    fun `getTrainingPagerData delegates to data source`() = runTest {
        val result = repository.getTrainingPagerData(cycle.id, workout.id)

        assertThat(result).isEqualTo(Result.Success(Pair(cycle, workout)))
    }

    @Test
    fun `getExerciseSets delegates to data source`() {
        val result = repository.getExerciseSets(cycle.id, workout.id).getOrAwaitValue()

        assertThat(result).containsExactly(set)
    }

    @Test
    fun `getExerciseLogs delegates to data source`() = runTest {
        val log = ExerciseLog.createDefault(set.id, 0)
        dataSource.logs.add(log)

        val result = repository.getExerciseLogs(listOf(set), 0).getOrAwaitValue()

        assertThat(result).containsExactly(log)
    }

    @Test
    fun `updateExerciseLog delegates to data source`() = runTest {
        val log = ExerciseLog.createDefault(set.id, 0).copy(reps = 8)

        repository.updateExerciseLog(log)

        assertThat(dataSource.logs).containsExactly(log)
    }

    @Test
    fun `getNote delegates to data source`() = runTest {
        val note = ExerciseNote(set.id, 0, "note text", 0L)
        dataSource.notes.add(note)

        assertThat(repository.getNote(set.id, 0)).isEqualTo(Result.Success(note))
    }

    @Test
    fun `updateNote delegates to data source`() = runTest {
        val note = ExerciseNote(set.id, 0, "note text", 0L)

        repository.updateNote(note)

        assertThat(dataSource.notes).containsExactly(note)
    }

    @Test
    fun `insertNote delegates to data source`() = runTest {
        repository.insertNote(set.id, 0, "a new note")

        assertThat(dataSource.notes).hasSize(1)
        assertThat(dataSource.notes.first().note).isEqualTo("a new note")
    }

    @Test
    fun `getLogCardModels delegates to data source`() = runTest {
        val models = repository.getLogCardModels(listOf(set), 0)

        assertThat(models).hasSize(1)
        assertThat(models.first().exerciseSet).isEqualTo(set)
    }

    @Test
    fun `saveNewSetPositions delegates to data source`() = runTest {
        val moved = set.copy(position = 5)

        repository.saveNewSetPositions(listOf(moved))

        assertThat(dataSource.sets.first().position).isEqualTo(5)
    }

    @Test
    fun `updateExerciseSet delegates to data source`() = runTest {
        val updated = set.copy(exerciseName = "New Exercise")

        repository.updateExerciseSet(updated)

        assertThat(dataSource.sets.first().exerciseName).isEqualTo("New Exercise")
    }

    @Test
    fun `deleteExerciseSet delegates to data source`() = runTest {
        repository.deleteExerciseSet(set)

        assertThat(dataSource.sets).isEmpty()
    }

    @Test
    fun `addExerciseSets delegates to data source`() = runTest {
        repository.addExerciseSets(0, 2, cycle.id, workout.id, "Curls", 8, 12, 60)

        assertThat(dataSource.sets).hasSize(3)
    }

    @Test
    fun `saveNewWorkoutPositions delegates to data source`() = runTest {
        val moved = workout.copy(position = 4)

        repository.saveNewWorkoutPositions(listOf(moved))

        assertThat(dataSource.workouts.first().position).isEqualTo(4)
    }

    @Test
    fun `insertWorkout delegates to data source`() = runTest {
        val newWorkout = Workout.createDefault("Day 2", 1, 1)

        repository.insertWorkout(newWorkout)

        assertThat(dataSource.workouts).hasSize(2)
    }

    @Test
    fun `deleteWorkout delegates to data source`() = runTest {
        repository.deleteWorkout(workout)

        assertThat(dataSource.workouts).isEmpty()
    }

    @Test
    fun `sortCyclesByDateUsed delegates to data source`() = runTest {
        repository.sortCyclesByDateUsed()

        assertThat(dataSource.cycles).hasSize(1)
    }

    @Test
    fun `sortCyclesByDateCreated delegates to data source`() = runTest {
        repository.sortCyclesByDateCreated()

        assertThat(dataSource.cycles).hasSize(1)
    }

    @Test
    fun `updateRepRange delegates to data source`() = runTest {
        repository.updateRepRange(set.id, 4, 6)

        assertThat(dataSource.sets.first().lowerReps).isEqualTo(4)
        assertThat(dataSource.sets.first().higherReps).isEqualTo(6)
    }

    @Test
    fun `updateRestTime delegates to data source`() = runTest {
        repository.updateRestTime(set.id, 120)

        assertThat(dataSource.sets.first().restTime).isEqualTo(120)
    }

    @Test
    fun `updateExerciseName delegates to data source`() = runTest {
        repository.updateExerciseName(set.id, "Renamed")

        assertThat(dataSource.sets.first().exerciseName).isEqualTo("Renamed")
    }

    @Test
    fun `updateReps delegates to data source`() = runTest {
        repository.updateReps(set.id, 0, 10)

        assertThat(dataSource.logs.first().reps).isEqualTo(10)
    }

    @Test
    fun `updateWeight delegates to data source`() = runTest {
        repository.updateWeight(set.id, 0, 135.0)

        assertThat(dataSource.logs.first().weight).isEqualTo(135.0)
    }

    @Test
    fun `changeLogExerciseName returns success with updated log`() = runTest {
        val result = repository.changeLogExerciseName(set.id, 0, "Substitute Exercise")

        assertThat(result).isInstanceOf(Result.Success::class.java)
        val log = (result as Result.Success).data
        assertThat(log?.subName).isEqualTo("Substitute Exercise")
    }

    @Test
    fun `changeLogExerciseName returns error when data source throws`() = runTest {
        dataSource.exceptionToThrow = Exception("failure")

        val result = repository.changeLogExerciseName(set.id, 0, "Substitute Exercise")

        assertThat(result).isInstanceOf(Result.Error::class.java)
    }

    @Test
    fun `skipDay delegates to data source`() = runTest {
        repository.skipDay(cycle.id, workout.id, 0)

        assertThat(dataSource.logs.first().skip).isTrue()
    }

    @Test
    fun `saveTrainingDate delegates to data source`() = runTest {
        repository.saveTrainingDate(cycle.id)

        assertThat(dataSource.cycles.first().dateLastLogged).isGreaterThan(0L)
    }

    @Test
    fun `skipExercise delegates to data source`() = runTest {
        repository.skipExercise(set.id, 0)

        assertThat(dataSource.logs.first().skip).isTrue()
    }

    @Test
    fun `undoSkipExercise delegates to data source`() = runTest {
        dataSource.logs.add(ExerciseLog.createDefault(set.id, 0).copy(skip = true))

        repository.undoSkipExercise(set.id, 0)

        assertThat(dataSource.logs.first().skip).isFalse()
    }

    @Test
    fun `timer change source forwards events to observers`() {
        val source = MutableLiveData<Event<TimerChangeEvent>>()
        repository.addTimerChangeSource(source)

        source.value = Event(TimerChangeEvent(30, TimerEventType.TICK))

        val received = repository.observeTimerChangeEvent().getOrAwaitValue()
        assertThat(received.peekContent().newTime).isEqualTo(30)

        repository.removeTimerChangeSource(source)
        source.value = Event(TimerChangeEvent(0, TimerEventType.FINISH))
        // No crash after removal is the behavior under test.
    }

    @Test
    fun `getNextExerciseName delegates to data source`() = runTest {
        assertThat(repository.getNextExerciseName(set.id, 0)).isEqualTo(Result.Success(set.exerciseName))
    }

    @Test
    fun `exportDatabase returns success with data`() = runTest {
        val result = repository.exportDatabase()

        assertThat(result).isInstanceOf(Result.Success::class.java)
    }

    @Test
    fun `exportDatabase returns error when data source throws`() = runTest {
        dataSource.exceptionToThrow = Exception("export failed")

        val result = repository.exportDatabase()

        assertThat(result).isInstanceOf(Result.Error::class.java)
    }

    @Test
    fun `importDatabase returns success and drops temporary tables`() = runTest {
        val result = repository.importDatabase(ByteArray(0))

        assertThat(result).isEqualTo(Result.Success(null))
        assertThat(dataSource.temporaryTablesMade).isFalse()
        assertThat(dataSource.newTablesMade).isTrue()
    }

    @Test
    fun `importDatabase returns error and restores temporary tables on failure`() = runTest {
        dataSource.exceptionToThrow = Exception("import failed")

        val result = repository.importDatabase(ByteArray(0))

        assertThat(result).isInstanceOf(Result.Error::class.java)
        assertThat(dataSource.temporaryTablesMade).isTrue()
    }

    @Test
    fun `cloneCycle adds a cloned cycle via data source`() = runTest {
        repository.cloneCycle(cycle.id)

        assertThat(dataSource.cycles).hasSize(2)
        assertThat(dataSource.cycles[1].name).isEqualTo("${cycle.name} (copy)")
    }

    @Test
    fun `cloneCycle swallows exception from data source`() = runTest {
        dataSource.exceptionToThrow = Exception("clone failed")

        repository.cloneCycle(cycle.id)

        assertThat(dataSource.cycles).hasSize(1)
    }
}
