package com.musclehack.targetedHypertrophyTraining.trainingCycleCreation

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.repository.CycleCreationRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

private data class CreationCall(
    val type: String,
    val name: String,
    val numWeeks: Int,
    val lowerReps: Int? = null,
    val higherReps: Int? = null
)

private class RecordingCycleCreationRepository : CycleCreationRepository {
    val calls = mutableListOf<CreationCall>()

    override suspend fun createThreeDayFull(
        newCycleName: String, newCycleDuration: Int, lowerReps: Int, higherReps: Int
    ) {
        calls.add(CreationCall("threeDayFull", newCycleName, newCycleDuration, lowerReps, higherReps))
    }

    override suspend fun createBlank(newCycleName: String, numWeeks: Int) {
        calls.add(CreationCall("blank", newCycleName, numWeeks))
    }

    override suspend fun createThreeDaySplit(
        newCycleName: String, newCycleDuration: Int, lowerReps: Int, higherReps: Int
    ) {
        calls.add(CreationCall("threeDaySplit", newCycleName, newCycleDuration, lowerReps, higherReps))
    }

    override suspend fun createFiveDaySplit(
        newCycleName: String, newCycleDuration: Int, lowerReps: Int, higherReps: Int
    ) {
        calls.add(CreationCall("fiveDaySplit", newCycleName, newCycleDuration, lowerReps, higherReps))
    }
}

@ExperimentalCoroutinesApi
class CycleCreatorViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @Test
    fun `create with three day full template calls repository with entered values`() = runTest {
        val repository = RecordingCycleCreationRepository()
        val viewModel = CycleCreatorViewModel(repository).apply {
            templateSelection = CycleTemplates0.ThreeDayFull
            newCycleName = "My Cycle"
            newCycleNumWeeks = 8
            lowerReps = 6
            higherReps = 10
        }

        viewModel.create().await()

        assertThat(repository.calls).containsExactly(
            CreationCall("threeDayFull", "My Cycle", 8, 6, 10)
        )
    }

    @Test
    fun `create with five day split template calls repository`() = runTest {
        val repository = RecordingCycleCreationRepository()
        val viewModel = CycleCreatorViewModel(repository).apply {
            templateSelection = CycleTemplates0.FiveDaySplit
            newCycleName = "Five Day"
            newCycleNumWeeks = 10
            lowerReps = 8
            higherReps = 12
        }

        viewModel.create().await()

        assertThat(repository.calls).containsExactly(
            CreationCall("fiveDaySplit", "Five Day", 10, 8, 12)
        )
    }

    @Test
    fun `create with three day split template calls repository`() = runTest {
        val repository = RecordingCycleCreationRepository()
        val viewModel = CycleCreatorViewModel(repository).apply {
            templateSelection = CycleTemplates0.ThreeDaySplit
            newCycleName = "Split"
            newCycleNumWeeks = 12
            lowerReps = 4
            higherReps = 6
        }

        viewModel.create().await()

        assertThat(repository.calls).containsExactly(
            CreationCall("threeDaySplit", "Split", 12, 4, 6)
        )
    }

    @Test
    fun `create defaults blank name to Untitled when empty`() = runTest {
        val repository = RecordingCycleCreationRepository()
        val viewModel = CycleCreatorViewModel(repository).apply {
            templateSelection = CycleTemplates0.ThreeDayFull
            newCycleName = ""
            newCycleNumWeeks = 8
            lowerReps = 6
            higherReps = 10
        }

        viewModel.create().await()

        assertThat(repository.calls.single().name).isEqualTo("Untitled")
    }

    @Test
    fun `create with blank template and only name and duration set`() = runTest {
        val repository = RecordingCycleCreationRepository()
        val viewModel = CycleCreatorViewModel(repository).apply {
            templateSelection = CycleTemplates0.Blank
            newCycleName = "Blank Cycle"
            newCycleNumWeeks = 6
        }

        viewModel.create().await()

        assertThat(repository.calls).containsExactly(CreationCall("blank", "Blank Cycle", 6))
    }

    @Test
    fun `create does nothing when template selection is missing`() = runTest {
        val repository = RecordingCycleCreationRepository()
        val viewModel = CycleCreatorViewModel(repository).apply {
            newCycleName = "My Cycle"
            newCycleNumWeeks = 8
            lowerReps = 6
            higherReps = 10
        }

        viewModel.create().await()

        assertThat(repository.calls).isEmpty()
    }

    @Test
    fun `create does nothing when required fields are missing`() = runTest {
        val repository = RecordingCycleCreationRepository()
        val viewModel = CycleCreatorViewModel(repository)

        viewModel.create().await()

        assertThat(repository.calls).isEmpty()
    }
}
