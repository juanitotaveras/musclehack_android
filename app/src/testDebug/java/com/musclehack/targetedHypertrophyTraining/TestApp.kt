package com.musclehack.targetedHypertrophyTraining

import com.musclehack.targetedHypertrophyTraining.core.dependencyInjection.DaggerTestApplicationGraph
import com.musclehack.targetedHypertrophyTraining.core.dependencyInjection.TestAppModule
import dagger.android.AndroidInjector
import dagger.android.DaggerApplication

/**
 * Test-only Application, activated per test class via `@Config(application = TestApp::class)`.
 * Wires the same Dagger injector graph as production [App] so Fragment/Activity field injection
 * behaves identically, except data sources are swapped for in-memory fakes (see [TestAppModule]).
 * Access the fakes for a given test via `(ApplicationProvider.getApplicationContext() as
 * TestApp).testAppModule`.
 */
class TestApp : DaggerApplication() {
    lateinit var testAppModule: TestAppModule
        private set

    override fun applicationInjector(): AndroidInjector<out DaggerApplication> {
        testAppModule = TestAppModule()
        return DaggerTestApplicationGraph.factory().create(applicationContext, testAppModule)
    }
}
