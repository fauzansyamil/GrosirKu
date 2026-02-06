package com.example.grosirku

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.grosirku.database.BackupManager
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class SettingsFragment : Fragment() {

    private lateinit var btnBackupData: Button
    private lateinit var btnRestoreData: Button
    private lateinit var btnPaymentSettings: Button
    private lateinit var tvLastBackup: TextView
    private lateinit var backupManager: BackupManager

    // Permission launcher for storage
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            performBackup()
        } else {
            showMessage("Izin penyimpanan diperlukan untuk backup")
        }
    }

    // File picker for restore
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                performRestore(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        backupManager = BackupManager(requireContext())
        updateLastBackupTime()

        btnBackupData.setOnClickListener {
            checkPermissionAndBackup()
        }

        btnRestoreData.setOnClickListener {
            openFilePicker()
        }

        btnPaymentSettings.setOnClickListener {
            navigateToPaymentSettings()
        }
    }

    private fun initViews(view: View) {
        btnBackupData = view.findViewById(R.id.btnBackupData)
        btnRestoreData = view.findViewById(R.id.btnRestoreData)
        btnPaymentSettings = view.findViewById(R.id.btnPaymentSettings)
        tvLastBackup = view.findViewById(R.id.tvLastBackup)
    }

    private fun navigateToPaymentSettings() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, PaymentSettingsFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun checkPermissionAndBackup() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                // Android 11+ uses scoped storage, no permission needed for Documents
                if (Environment.isExternalStorageManager()) {
                    performBackup()
                } else {
                    // Request manage external storage permission
                    try {
                        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        intent.data = Uri.parse("package:${requireContext().packageName}")
                        startActivity(intent)
                        showMessage("Berikan izin akses file untuk melanjutkan backup")
                    } catch (e: Exception) {
                        performBackup() // Try anyway
                    }
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                // Android 6-10
                if (ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    performBackup()
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
            else -> {
                // Below Android 6, no runtime permission needed
                performBackup()
            }
        }
    }

    private fun performBackup() {
        lifecycleScope.launch {
            try {
                btnBackupData.isEnabled = false
                btnBackupData.text = "Memproses..."

                val filePath = backupManager.exportToJson()

                showMessage("Backup berhasil: $filePath")
                updateLastBackupTime()

            } catch (e: Exception) {
                showMessage("Backup gagal: ${e.message}")
                e.printStackTrace()
            } finally {
                btnBackupData.isEnabled = true
                btnBackupData.text = "Backup Data"
            }
        }
    }

    private fun openFilePicker() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
            }
            filePickerLauncher.launch(intent)
        } catch (e: Exception) {
            showMessage("Gagal membuka file picker: ${e.message}")
        }
    }

    private fun performRestore(uri: Uri) {
        lifecycleScope.launch {
            try {
                btnRestoreData.isEnabled = false
                btnRestoreData.text = "Memproses..."

                // Copy file from URI to temporary file
                val tempFile = File(requireContext().cacheDir, "temp_backup.json")
                requireContext().contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                backupManager.importFromJson(tempFile)
                tempFile.delete()

                showMessage("Restore berhasil! Data telah dipulihkan")
                updateLastBackupTime()

            } catch (e: Exception) {
                showMessage("Restore gagal: ${e.message}")
                e.printStackTrace()
            } finally {
                btnRestoreData.isEnabled = true
                btnRestoreData.text = "Restore Data"
            }
        }
    }

    private fun updateLastBackupTime() {
        val lastBackupTimestamp = backupManager.getLastBackupTimestamp()
        if (lastBackupTimestamp != null) {
            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val dateString = dateFormat.format(Date(lastBackupTimestamp))
            tvLastBackup.text = dateString
        } else {
            tvLastBackup.text = "Belum ada backup"
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
}
