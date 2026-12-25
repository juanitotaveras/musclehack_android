package com.musclehack.targetedHypertrophyTraining

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.testing.FragmentScenario
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.robolectric.Robolectric

const val FRAGMENT_UNDER_TEST_TAG = "fragment_under_test"

/**
 * Launches [fragment] inside a real [TestAppCompatActivity] host, for fragments that cast
 * their `activity`/`context` to `AppCompatActivity` (e.g. to reach `supportActionBar` or show
 * a child DialogFragment via `supportFragmentManager`) and would crash under
 * `FragmentScenario`'s default `EmptyFragmentActivity`, which is not an AppCompatActivity.
 * Uses [Robolectric.buildActivity] rather than `ActivityScenario.launch`, since the latter
 * resolves the activity from a real launcher `Intent` and requires a manifest declaration;
 * `buildActivity` instantiates and drives the lifecycle directly. Retrieve the fragment for
 * assertions via [testFragment].
 */
fun <F : Fragment> launchFragmentInAppCompatActivity(
    fragmentArgs: Bundle? = null,
    fragment: () -> F
): TestAppCompatActivity {
    val activity = Robolectric.buildActivity(TestAppCompatActivity::class.java)
        .create().start().resume().get()
    val frag = fragment()
    frag.arguments = fragmentArgs
    activity.supportFragmentManager.beginTransaction()
        .add(TestAppCompatActivity.CONTAINER_ID, frag, FRAGMENT_UNDER_TEST_TAG)
        .commitNow()
    return activity
}

@Suppress("UNCHECKED_CAST")
fun <F : Fragment> TestAppCompatActivity.testFragment(): F =
    supportFragmentManager.findFragmentByTag(FRAGMENT_UNDER_TEST_TAG) as F

inline fun <reified F : Fragment, reified VM : ViewModel> TestAppCompatActivity.getActivityViewModel(
    crossinline factoryOf: (F) -> ViewModelProvider.Factory
): VM {
    val fragment = testFragment<F>()
    return ViewModelProvider(fragment.requireActivity(), factoryOf(fragment))[VM::class.java]
}

/**
 * Retrieves the activity-scoped [ViewModel] a Dagger-injected fragment exposes via
 * `by activityViewModels<VM> { viewModelFactory }`. [factoryOf] should return the fragment's
 * own (Dagger-injected) `viewModelFactory` field. Using that real factory means this works
 * whether or not the fragment has already touched its `activityViewModels` delegate: if it
 * has, [ViewModelProvider] returns the same cached instance; if not, this call creates it
 * (via the real, fake-backed Dagger factory) and the fragment's own delegate will later pick
 * up that same cached instance.
 */
inline fun <F : Fragment, reified VM : ViewModel> FragmentScenario<F>.getActivityViewModel(
    crossinline factoryOf: (F) -> ViewModelProvider.Factory
): VM {
    var viewModel: VM? = null
    onFragment { fragment ->
        viewModel = ViewModelProvider(fragment.requireActivity(), factoryOf(fragment))[VM::class.java]
    }
    return viewModel!!
}
