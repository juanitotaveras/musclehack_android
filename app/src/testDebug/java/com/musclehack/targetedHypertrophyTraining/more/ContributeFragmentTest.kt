package com.musclehack.targetedHypertrophyTraining.more

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ContributeFragmentTest {

    @Test
    fun `fragment loads and starts the coffee animation`() {
        val scenario = launchFragmentInContainer<ContributeFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val coffeeIcon = fragment.requireView().findViewById<android.view.View>(R.id.coffeeIcon)
            assertThat(coffeeIcon.background).isInstanceOf(android.graphics.drawable.AnimationDrawable::class.java)
        }
    }
}
