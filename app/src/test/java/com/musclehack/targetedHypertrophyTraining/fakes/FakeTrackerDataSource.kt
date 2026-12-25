package com.musclehack.targetedHypertrophyTraining.fakes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.musclehack.targetedHypertrophyTraining.WorkoutDataProto
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.source.TrackerDataSource
import com.musclehack.targetedHypertrophyTraining.exerciseBank.entities.UserExercise
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.CycleMap
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseLog
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseNote
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.PrevSetData
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.TrainingPagerData
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import com.musclehack.targetedHypertrophyTraining.workoutTracker.training.LogCardModel

/**
 * In-memory fake of [TrackerDataSource] for unit tests. Single-threaded; intended for use with
 * a test coroutine dispatcher only.
 */
class FakeTrackerDataSource(
    initialCycles: List<Cycle> = emptyList(),
    initialWorkouts: List<Workout> = emptyList(),
    initialSets: List<ExerciseSet> = emptyList(),
    initialLogs: List<ExerciseLog> = emptyList(),
    initialNotes: List<ExerciseNote> = emptyList(),
    initialUserExercises: List<UserExercise> = emptyList()
) : TrackerDataSource {

    val cycles = initialCycles.toMutableList()
    val workouts = initialWorkouts.toMutableList()
    val sets = initialSets.toMutableList()
    val logs = initialLogs.toMutableList()
    val notes = initialNotes.toMutableList()
    val userExercises = initialUserExercises.toMutableList()
    val exerciseBankNames = mutableSetOf<String>()

    var lastExportedBytes: ByteArray? = null
    var temporaryTablesMade = false
    var newTablesMade = false

    private var nextCycleId = (cycles.maxOfOrNull { it.id } ?: 0L) + 1
    private var nextWorkoutId = (workouts.maxOfOrNull { it.id } ?: 0L) + 1
    private var nextSetId = (sets.maxOfOrNull { it.id } ?: 0L) + 1
    private var nextUserExerciseId = (userExercises.maxOfOrNull { it.id } ?: 0L) + 1

    /** When set, the next call throws this instead of executing normally, then clears itself. */
    var exceptionToThrow: Exception? = null

    private fun maybeThrow() {
        val e = exceptionToThrow ?: return
        exceptionToThrow = null
        throw e
    }

    private val cyclesLiveData = MutableLiveData<List<Cycle>>(cycles.toList())

    /**
     * Re-publishes [cycles] to [observeCycles]'s LiveData. Called automatically by every method
     * on this class that mutates cycles. Tests that mutate [cycles]/[workouts]/[sets] directly
     * (e.g. to seed state before launching a Fragment) must call this themselves afterward,
     * since the LiveData only reflects a snapshot taken at construction or the last notify.
     */
    fun notifyCyclesChanged() {
        cyclesLiveData.value = cycles.sortedBy { it.position }
    }

    override suspend fun getCycles(): Result<List<Cycle>> {
        maybeThrow()
        return Result.Success(cycles.sortedBy { it.position })
    }

    override fun observeCycles(): LiveData<List<Cycle>> = cyclesLiveData

    override suspend fun deleteCycle(cycle: Cycle) {
        cycles.removeAll { it.id == cycle.id }
        workouts.removeAll { it.cycleId == cycle.id }
        notifyCyclesChanged()
    }

    override suspend fun getCycleById(cycleId: Long): Result<Cycle> {
        val cycle = cycles.find { it.id == cycleId }
            ?: return Result.Error(Exception("Cycle not found: $cycleId"))
        return Result.Success(cycle)
    }

    override suspend fun changeCycleDuration(cycle: Cycle, newDuration: Int) {
        val index = cycles.indexOfFirst { it.id == cycle.id }
        if (index >= 0) cycles[index] = cycles[index].copy(numWeeks = newDuration)
        notifyCyclesChanged()
    }

    override suspend fun changeCycleName(cycle: Cycle, newName: String) {
        val index = cycles.indexOfFirst { it.id == cycle.id }
        if (index >= 0) cycles[index] = cycles[index].copy(name = newName)
        notifyCyclesChanged()
    }

    override suspend fun insertSet(exerciseSet: ExerciseSet) {
        sets.add(exerciseSet.copy(id = if (exerciseSet.id == 0L) nextSetId++ else exerciseSet.id))
    }

    override fun observeWorkouts(cycleId: Long): LiveData<Result<List<Workout>>> {
        return MutableLiveData(
            Result.Success(workouts.filter { it.cycleId == cycleId }.sortedBy { it.position })
        )
    }

    override suspend fun createNestedCycle(nestedCycle: CycleMap) {
        for ((cycle, workoutMaps) in nestedCycle) {
            val newCycleId = nextCycleId++
            cycles.add(cycle.copy(id = newCycleId))
            for (workoutMap in workoutMaps) {
                for ((workout, exerciseSets) in workoutMap) {
                    val newWorkoutId = nextWorkoutId++
                    workouts.add(workout.copy(id = newWorkoutId, cycleId = newCycleId))
                    exerciseSets.forEach { set ->
                        sets.add(
                            set.copy(
                                id = nextSetId++,
                                cycleId = newCycleId,
                                workoutId = newWorkoutId
                            )
                        )
                    }
                }
            }
        }
        notifyCyclesChanged()
    }

    override suspend fun getTrainingPagerData(
        cycleId: Long,
        workoutId: Long
    ): Result<TrainingPagerData> {
        val cycle = cycles.find { it.id == cycleId }
            ?: return Result.Error(Exception("Cycle not found: $cycleId"))
        val workout = workouts.find { it.id == workoutId }
            ?: return Result.Error(Exception("Workout not found: $workoutId"))
        return Result.Success(Pair(cycle, workout))
    }

    override fun getExerciseSets(cycleId: Long, workoutId: Long): LiveData<List<ExerciseSet>> {
        return MutableLiveData(
            sets.filter { it.cycleId == cycleId && it.workoutId == workoutId }
                .sortedBy { it.position }
        )
    }

    override suspend fun getExerciseSetsSync(cycleId: Long, workoutId: Long): List<ExerciseSet> {
        return sets.filter { it.cycleId == cycleId && it.workoutId == workoutId }
            .sortedBy { it.position }
    }

    override fun getExerciseLogs(
        exerciseSets: List<ExerciseSet>,
        day: Int
    ): LiveData<List<ExerciseLog>> {
        val setIds = exerciseSets.map { it.id }.toSet()
        return MutableLiveData(logs.filter { it.setId in setIds && it.day == day })
    }

    override suspend fun updateExerciseLog(exerciseLog: ExerciseLog) {
        val index = logs.indexOfFirst { it.setId == exerciseLog.setId && it.day == exerciseLog.day }
        if (index >= 0) logs[index] = exerciseLog else logs.add(exerciseLog)
    }

    override suspend fun getNote(setId: Long, day: Int): Result<ExerciseNote> {
        val note = notes.find { it.setId == setId && it.day == day }
            ?: return Result.Error(Exception("Note not found"))
        return Result.Success(note)
    }

    override suspend fun updateNote(exerciseNote: ExerciseNote) {
        val index = notes.indexOfFirst {
            it.setId == exerciseNote.setId && it.day == exerciseNote.day
        }
        if (index >= 0) notes[index] = exerciseNote else notes.add(exerciseNote)
    }

    override suspend fun insertNote(setId: Long, day: Int, newNote: String) {
        notes.add(ExerciseNote(setId, day, newNote, System.currentTimeMillis()))
    }

    override suspend fun updateWorkout(workout: Workout) {
        val index = workouts.indexOfFirst { it.id == workout.id }
        if (index >= 0) workouts[index] = workout
    }

    override suspend fun getLogCardModels(
        exerciseSets: List<ExerciseSet>,
        day: Int
    ): List<LogCardModel> {
        return exerciseSets.map { set ->
            val log = logs.find { it.setId == set.id && it.day == day }
                ?: ExerciseLog.createDefault(set.id, day)
            LogCardModel(log, set, PrevSetData(null, null, null))
        }
    }

    override suspend fun saveNewSetPositions(exerciseSets: List<ExerciseSet>) {
        exerciseSets.forEach { updated ->
            val index = sets.indexOfFirst { it.id == updated.id }
            if (index >= 0) sets[index] = updated
        }
    }

    override suspend fun updateExerciseSet(exerciseSet: ExerciseSet) {
        val index = sets.indexOfFirst { it.id == exerciseSet.id }
        if (index >= 0) sets[index] = exerciseSet
    }

    override suspend fun deleteExerciseSet(exerciseSet: ExerciseSet) {
        sets.removeAll { it.id == exerciseSet.id }
    }

    override suspend fun addExerciseSets(
        position: Int,
        numSets: Int,
        cycleId: Long,
        workoutId: Long,
        exerciseName: String,
        lowerReps: Int,
        higherReps: Int,
        restTime: Int
    ) {
        repeat(numSets) {
            sets.add(
                ExerciseSet(
                    id = nextSetId++,
                    position = position,
                    cycleId = cycleId,
                    workoutId = workoutId,
                    exerciseName = exerciseName,
                    lowerReps = lowerReps,
                    higherReps = higherReps,
                    restTime = restTime
                )
            )
        }
    }

    override suspend fun saveNewWorkoutPositions(workouts: List<Workout>) {
        workouts.forEach { updated ->
            val index = this.workouts.indexOfFirst { it.id == updated.id }
            if (index >= 0) this.workouts[index] = updated
        }
    }

    override suspend fun insertWorkout(workout: Workout) {
        workouts.add(workout.copy(id = if (workout.id == 0L) nextWorkoutId++ else workout.id))
    }

    override suspend fun deleteWorkout(workout: Workout) {
        workouts.removeAll { it.id == workout.id }
        sets.removeAll { it.workoutId == workout.id }
    }

    override suspend fun sortCyclesByDateUsed() {
        val sorted = cycles.sortedByDescending { it.dateLastLogged }
        cycles.clear()
        sorted.forEachIndexed { i, c -> cycles.add(c.copy(position = i)) }
        notifyCyclesChanged()
    }

    override suspend fun sortCyclesByDateCreated() {
        val sorted = cycles.sortedByDescending { it.dateCreated }
        cycles.clear()
        sorted.forEachIndexed { i, c -> cycles.add(c.copy(position = i)) }
        notifyCyclesChanged()
    }

    override suspend fun updateWorkoutName(workout: Workout, newName: String) {
        val index = workouts.indexOfFirst { it.id == workout.id }
        if (index >= 0) workouts[index] = workouts[index].copy(name = newName)
    }

    override suspend fun updateRepRange(setId: Long, minReps: Int, maxReps: Int) {
        val index = sets.indexOfFirst { it.id == setId }
        if (index >= 0) sets[index] =
            sets[index].copy(lowerReps = minReps, higherReps = maxReps)
    }

    override suspend fun updateRestTime(setId: Long, restTime: Int) {
        val index = sets.indexOfFirst { it.id == setId }
        if (index >= 0) sets[index] = sets[index].copy(restTime = restTime)
    }

    override suspend fun updateExerciseName(setId: Long, newExerciseName: String) {
        val index = sets.indexOfFirst { it.id == setId }
        if (index >= 0) sets[index] = sets[index].copy(exerciseName = newExerciseName)
    }

    override suspend fun updateReps(setId: Long, day: Int, reps: Int?) {
        val index = logs.indexOfFirst { it.setId == setId && it.day == day }
        if (index >= 0) {
            logs[index] = logs[index].copy(reps = reps)
        } else {
            logs.add(ExerciseLog.createDefault(setId, day).copy(reps = reps))
        }
    }

    override suspend fun updateWeight(setId: Long, day: Int, weight: Double?) {
        val index = logs.indexOfFirst { it.setId == setId && it.day == day }
        if (index >= 0) {
            logs[index] = logs[index].copy(weight = weight)
        } else {
            logs.add(ExerciseLog.createDefault(setId, day).copy(weight = weight))
        }
    }

    override suspend fun createBlankCycle(newCycleName: String, numWeeks: Int) {
        maybeThrow()
        cycles.add(Cycle.createDefault(newCycleName, numWeeks).copy(id = nextCycleId++))
        notifyCyclesChanged()
    }

    override suspend fun changeLogExerciseName(setId: Long, day: Int, newName: String) {
        maybeThrow()
        val index = logs.indexOfFirst { it.setId == setId && it.day == day }
        if (index >= 0) {
            logs[index] = logs[index].copy(subName = newName)
        } else {
            logs.add(ExerciseLog.createDefault(setId, day).copy(subName = newName))
        }
    }

    override suspend fun skipDay(cycleId: Long, workoutId: Long, day: Int) {
        val setIds = sets.filter { it.cycleId == cycleId && it.workoutId == workoutId }
            .map { it.id }
        setIds.forEach { setId -> skipExercise(setId, day) }
    }

    override suspend fun saveTrainingDate(cycleId: Long) {
        val index = cycles.indexOfFirst { it.id == cycleId }
        if (index >= 0) cycles[index] = cycles[index].copy(
            dateLastLogged = System.currentTimeMillis()
        )
    }

    override suspend fun skipExercise(setId: Long, day: Int) {
        val index = logs.indexOfFirst { it.setId == setId && it.day == day }
        if (index >= 0) {
            logs[index] = logs[index].copy(skip = true)
        } else {
            logs.add(ExerciseLog.createDefault(setId, day).copy(skip = true))
        }
    }

    override suspend fun undoSkipExercise(setId: Long, day: Int) {
        val index = logs.indexOfFirst { it.setId == setId && it.day == day }
        if (index >= 0) logs[index] = logs[index].copy(skip = false)
    }

    override suspend fun getNextExerciseName(setId: Long, currentDay: Int): Result<String> {
        val set = sets.find { it.id == setId }
            ?: return Result.Error(Exception("Set not found: $setId"))
        return Result.Success(set.exerciseName)
    }

    override suspend fun exportDatabase(): WorkoutDataProto.WorkoutData? {
        maybeThrow()
        return WorkoutDataProto.WorkoutData.newBuilder()
            .addAllCycles(cycles.map { it.toProto() })
            .build()
    }

    override suspend fun importDatabase(protoBytes: ByteArray) {
        maybeThrow()
        lastExportedBytes = protoBytes
    }

    override suspend fun dropTemporaryTables() {
        temporaryTablesMade = false
    }

    override suspend fun restoreTemporaryTables() {
        temporaryTablesMade = true
    }

    override suspend fun makeNewTables() {
        newTablesMade = true
    }

    override suspend fun makeTemporaryTables() {
        temporaryTablesMade = true
    }

    override suspend fun cloneCycle(cycleId: Long) {
        maybeThrow()
        val cycle = cycles.find { it.id == cycleId } ?: throw Exception("Cycle not found")
        cycles.add(cycle.copy(id = nextCycleId++, name = "${cycle.name} (copy)"))
        notifyCyclesChanged()
    }

    override suspend fun getExerciseLog(setId: Long, day: Int): ExerciseLog? {
        return logs.find { it.setId == setId && it.day == day }
    }

    override suspend fun addExerciseNameToBank(exerciseName: String) {
        maybeThrow()
        exerciseBankNames.add(exerciseName)
    }

    override suspend fun isExerciseNameInBank(exerciseName: String): Boolean {
        return exerciseName in exerciseBankNames
    }

    override suspend fun getAllUserExercises(): List<UserExercise> {
        maybeThrow()
        return userExercises.toList()
    }

    override suspend fun deleteUserExercise(exerciseName: String) {
        maybeThrow()
        userExercises.removeAll { it.name == exerciseName }
    }
}
