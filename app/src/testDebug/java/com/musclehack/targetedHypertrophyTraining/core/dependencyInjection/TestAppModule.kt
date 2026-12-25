package com.musclehack.targetedHypertrophyTraining.core.dependencyInjection

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import androidx.room.Room
import com.musclehack.targetedHypertrophyTraining.data.source.BlogDataSource
import com.musclehack.targetedHypertrophyTraining.data.source.BookDataSource
import com.musclehack.targetedHypertrophyTraining.data.source.TrackerDataSource
import com.musclehack.targetedHypertrophyTraining.data.source.local.AppDatabase
import com.musclehack.targetedHypertrophyTraining.fakes.FakeBlogDataSource
import com.musclehack.targetedHypertrophyTraining.fakes.FakeBookDataSource
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.workoutTracker.training.TimerService
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

/**
 * Test replacement for [AppModule], used by [com.musclehack.targetedHypertrophyTraining.TestApp].
 * Swaps every I/O-touching data source for an in-memory fake so Dagger-injected Fragment/Activity
 * tests never hit the network or a persistent database. [ApplicationModuleBinds] (the
 * interface-to-implementation bindings) is reused unchanged from production, since those
 * Default*Repository classes contain real business logic, not I/O.
 */
@Module(includes = [ApplicationModuleBinds::class])
class TestAppModule {
    val fakeTrackerDataSource = FakeTrackerDataSource()
    val fakeBookDataSource = FakeBookDataSource()
    val fakeBlogDataSource = FakeBlogDataSource()

    @Singleton
    @AppModule.TrackerLocalDataSource
    @Provides
    fun provideTrackerLocalDataSource(): TrackerDataSource = fakeTrackerDataSource

    @Singleton
    @AppModule.AssetsLocalDataSource
    @Provides
    fun provideAssetsLocalDataSource(): BookDataSource = fakeBookDataSource

    @Singleton
    @AppModule.BlogRemoteDataSource
    @Provides
    fun provideBlogRemoteDataSource(): BlogDataSource = fakeBlogDataSource

    @Singleton
    @Provides
    fun provideDatabase(context: Context): AppDatabase {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @Singleton
    @Provides
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.Unconfined

    @Singleton
    @Provides
    fun provideSharedPreferences(context: Context): SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext)

    @Provides
    fun provideTimerService(): TimerService = TimerService()
}
