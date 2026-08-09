package com.musclehack.targetedHypertrophyTraining.core.dependencyInjection

import android.content.Context
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.about.AboutModule
import com.musclehack.targetedHypertrophyTraining.blog.BlogModule
import com.musclehack.targetedHypertrophyTraining.book.BookModule
import com.musclehack.targetedHypertrophyTraining.databackup.BackupModule
import com.musclehack.targetedHypertrophyTraining.exerciseBank.ExerciseBankModule
import com.musclehack.targetedHypertrophyTraining.more.ContributeModule
import com.musclehack.targetedHypertrophyTraining.premium.ProductsModule
import com.musclehack.targetedHypertrophyTraining.testimonials.TestimonialsModule
import com.musclehack.targetedHypertrophyTraining.trainingCycleCreation.CycleCreatorModule
import com.musclehack.targetedHypertrophyTraining.workoutTracker.di.TrackerModule
import dagger.BindsInstance
import dagger.Component
import dagger.android.AndroidInjector
import dagger.android.support.AndroidSupportInjectionModule
import javax.inject.Singleton

/**
 * Test mirror of [ApplicationGraph]: identical feature modules (so every real
 * `@ContributesAndroidInjector` Fragment/Activity/ViewModel binding is available), but
 * [TestAppModule] instead of [AppModule] at the data-source boundary.
 */
@Singleton
@Component(
    modules = [
        AboutModule::class,
        TestAppModule::class,
        AndroidSupportInjectionModule::class,
        BackupModule::class,
        ContributeModule::class,
        TrackerModule::class,
        BlogModule::class,
        BookModule::class,
        ExerciseBankModule::class,
        ProductsModule::class,
        CycleCreatorModule::class,
        TestimonialsModule::class,
        ViewModelBuilder::class
    ]
)
interface TestApplicationGraph : AndroidInjector<TestApp> {

    @Component.Factory
    interface Factory {
        fun create(
            @BindsInstance applicationContext: Context,
            testAppModule: TestAppModule
        ): TestApplicationGraph
    }
}
