package com.wellnessapp.fragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.wellnessapp.LoginActivity
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import com.wellnessapp.data.SampleDataInitializer
import com.wellnessapp.model.UserSettings
import com.wellnessapp.service.HydrationReminderService
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class SimpleSettingsFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var switchNotifications: Switch
    private lateinit var switchStepCounter: Switch
    private lateinit var switchHydrationReminder: Switch
    private lateinit var textAppVersion: TextView
    private lateinit var btnLogout: Button
    private lateinit var layoutExportData: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_simple_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            dataManager = DataManager(requireContext())
            
            // Initialize sample data if needed
            val sampleDataInitializer = SampleDataInitializer(dataManager)
            sampleDataInitializer.initializeSampleData()
            
            setupViews(view)
            loadSettings()
            setupClickListeners()
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error in SimpleSettingsFragment: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupViews(view: View) {
        switchNotifications = view.findViewById(R.id.switch_notifications)
        switchStepCounter = view.findViewById(R.id.switch_step_counter)
        switchHydrationReminder = view.findViewById(R.id.switch_hydration_reminder)
        textAppVersion = view.findViewById(R.id.text_app_version)
        btnLogout = view.findViewById(R.id.btn_logout)
        layoutExportData = view.findViewById(R.id.layout_export_data)
    }
    
    private fun loadSettings() {
        val settings = dataManager.getUserSettings()
        
        switchNotifications.isChecked = settings.notificationSound
        switchStepCounter.isChecked = settings.stepCounterEnabled
        switchHydrationReminder.isChecked = settings.hydrationReminderEnabled
        
        textAppVersion.text = "Version 1.0.0"
    }
    
    private fun setupClickListeners() {
        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            val settings = dataManager.getUserSettings()
            val updatedSettings = settings.copy(notificationSound = isChecked)
            dataManager.saveUserSettings(updatedSettings)
        }
        
        switchStepCounter.setOnCheckedChangeListener { _, isChecked ->
            val settings = dataManager.getUserSettings()
            val updatedSettings = settings.copy(stepCounterEnabled = isChecked)
            dataManager.saveUserSettings(updatedSettings)
        }
        
        switchHydrationReminder.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !checkNotificationPermission()) {
                switchHydrationReminder.isChecked = false
                val s = dataManager.getUserSettings()
                dataManager.saveUserSettings(s.copy(hydrationReminderEnabled = false))
                Toast.makeText(context, "Notification permission required", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }

            val settings = dataManager.getUserSettings()
            val updatedSettings = settings.copy(hydrationReminderEnabled = isChecked)
            dataManager.saveUserSettings(updatedSettings)

            val service = HydrationReminderService(requireContext())
            if (isChecked) service.startHydrationReminders() else service.stopHydrationReminders()
        }
        
        layoutExportData.setOnClickListener {
            exportData()
        }
        
        btnLogout.setOnClickListener {
            dataManager.logout()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private val REQ_POST_NOTIFICATIONS = 301

    private fun checkNotificationPermission(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQ_POST_NOTIFICATIONS
            )
            false
        } else true
    }
    
    private fun exportData() {
        try {
            val data = dataManager.exportData()
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "wellness_export_$timestamp.json"
            
            // Show export options dialog
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.export_options_title))
                .setMessage(getString(R.string.export_options_message))
                .setPositiveButton(getString(R.string.share_as_text)) { _, _ ->
                    shareAsText(data)
                }
                .setNeutralButton(getString(R.string.save_to_file)) { _, _ ->
                    saveToFile(data, fileName)
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
                
        } catch (e: Exception) {
            Toast.makeText(context, "${getString(R.string.export_error)}: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun shareAsText(data: String) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, data)
            putExtra(Intent.EXTRA_SUBJECT, "Wellness Data Export")
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.export_data)))
        Toast.makeText(context, getString(R.string.data_ready_to_share), Toast.LENGTH_SHORT).show()
    }
    
    private fun saveToFile(data: String, fileName: String) {
        try {
            // Check for storage permission
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    200
                )
                return
            }
            
            // Try to save to Downloads folder
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (downloadsDir != null && downloadsDir.exists()) {
                val file = File(downloadsDir, fileName)
                FileWriter(file).use { writer ->
                    writer.write(data)
                }
                
                // Share the saved file
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, android.net.Uri.fromFile(file))
                    putExtra(Intent.EXTRA_SUBJECT, "Wellness Data Export")
                }
                startActivity(Intent.createChooser(shareIntent, getString(R.string.export_data)))
                Toast.makeText(context, getString(R.string.data_saved_to_downloads), Toast.LENGTH_SHORT).show()
            } else {
                // Fallback to sharing as text
                shareAsText(data)
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error saving file: ${e.message}", Toast.LENGTH_LONG).show()
            // Fallback to sharing as text
            shareAsText(data)
        }
    }
}
