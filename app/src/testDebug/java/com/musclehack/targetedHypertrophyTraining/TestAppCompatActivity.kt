package com.musclehack.targetedHypertrophyTraining

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentContainerView

/**
 * Minimal AppCompatActivity host for Fragment unit tests. Several fragments in this app cast
 * `activity`/`context` to [AppCompatActivity] (e.g. to reach `supportActionBar` or
 * `supportFragmentManager` for showing a child DialogFragment) and would crash under
 * FragmentScenario's default `EmptyFragmentActivity`, which is not an AppCompatActivity.
 * Use via [launchFragmentInAppCompatActivity].
 */
class TestAppCompatActivity : AppCompatActivity() {
    companion object {
        const val CONTAINER_ID = 1_000_001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(FragmentContainerView(this).apply { id = CONTAINER_ID })
    }
}
