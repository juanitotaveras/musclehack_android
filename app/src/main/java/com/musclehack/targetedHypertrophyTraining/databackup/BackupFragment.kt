package com.musclehack.targetedHypertrophyTraining.databackup

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.data.source.local.AppDatabase
import com.roomdbexportimport.RoomDBExportImport
import dagger.android.support.DaggerFragment
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "BackupFragment"

class BackupFragment : DaggerFragment() {

    @Inject
    lateinit var appDatabase: AppDatabase

    @Inject
    lateinit var ioDispatcher: CoroutineDispatcher

    internal lateinit var dbHelper: RoomDBExportImport
    internal var exportAction: (android.content.Context, Uri) -> Unit = { ctx, uri ->
        dbHelper.export(ctx, uri)
    }
    internal var importAction: (android.content.Context, Uri) -> Unit = { ctx, uri ->
        dbHelper.import(ctx, uri, true)
    }

    private var backupButton: Button? = null
    private var restoreButton: Button? = null

    private val exportDbLauncher =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/zip"),
        ) { uri ->
            uri?.also { exportDatabase(it) }
        }

    private val importDbLauncher =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument(),
        ) { uri ->
            uri?.also { importDatabase(it) }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_backup, container, false)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            return@setOnApplyWindowInsetsListener WindowInsetsCompat.CONSUMED
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize the database helper
        dbHelper = RoomDBExportImport(appDatabase.openHelper)

        backupButton = view.findViewById(R.id.btn_backup)
        restoreButton = view.findViewById(R.id.btn_restore)

        backupButton?.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                showToast("Database backup requires Android 8.0 or higher")
                return@setOnClickListener
            }
            exportDbLauncher.launch("tht_backup_${System.currentTimeMillis()}.zip")
        }

        restoreButton?.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                showToast("Database restore requires Android 8.0 or higher")
                return@setOnClickListener
            }
            importDbLauncher.launch(arrayOf("application/zip"))
        }
    }

    override fun onDestroyView() {
        backupButton = null
        restoreButton = null
        super.onDestroyView()
    }

    internal fun exportDatabase(uri: Uri) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            showToast("Database backup requires Android 8.0 or higher")
            return
        }
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            setButtonsEnabled(false)
            try {
                withContext(ioDispatcher) {
                    exportAction(appContext, uri)
                }
                showToast("Database exported successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to export database", e)
                showToast("Failed to export database")
            } finally {
                setButtonsEnabled(true)
            }
        }
    }

    internal fun importDatabase(uri: Uri) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            showToast("Database restore requires Android 8.0 or higher")
            return
        }
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            setButtonsEnabled(false)
            try {
                withContext(ioDispatcher) {
                    importAction(appContext, uri)
                }
                showToast("Database restored successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to restore database", e)
                showToast("Failed to restore database")
            } finally {
                setButtonsEnabled(true)
            }
        }
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        backupButton?.isEnabled = enabled
        restoreButton?.isEnabled = enabled
    }

    private fun showToast(message: String) {
        context?.let {
            Toast.makeText(it, message, Toast.LENGTH_SHORT).show()
        }
    }
}
