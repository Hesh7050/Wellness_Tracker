package com.wellnessapp.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import com.wellnessapp.databinding.FragmentSettingsBinding
import com.wellnessapp.model.UserSettings
import com.wellnessapp.service.HydrationReminderService
import com.wellnessapp.service.StepCounterService
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var hydrationService: HydrationReminderService
    private var currentSettings: UserSettings = UserSettings()
    private val REQ_POST_NOTIFICATIONS = 300

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        hydrationService = HydrationReminderService(requireContext())
        
        loadSettings()
        setupClickListeners()
    }

    private fun loadSettings() {
        currentSettings = dataManager.getUserSettings()
        updateUI()
    }

    private fun updateUI() {
        binding.switchHydrationReminders.isChecked = currentSettings.hydrationReminderEnabled
        binding.switchStepCounter.isChecked = currentSettings.stepCounterEnabled
        binding.switchShakeDetection.isChecked = currentSettings.shakeDetectionEnabled
        binding.switchNotificationSound.isChecked = currentSettings.notificationSound
        binding.switchNotificationVibration.isChecked = currentSettings.notificationVibration
        
        binding.textHydrationInterval.text = "${currentSettings.hydrationIntervalMinutes} minutes"
        binding.textDailyGoal.text = currentSettings.dailyGoal.toString()
    }

    private fun setupClickListeners() {
        // Hydration reminders
        binding.switchHydrationReminders.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (!checkNotificationPermission()) {
                    // Permission flow started; revert toggle and setting for now
                    binding.switchHydrationReminders.isChecked = false
                    currentSettings = currentSettings.copy(hydrationReminderEnabled = false)
                    dataManager.saveUserSettings(currentSettings)
                    Toast.makeText(context, "Notification permission required", Toast.LENGTH_SHORT).show()
                    return@setOnCheckedChangeListener
                }
            }

            currentSettings = currentSettings.copy(hydrationReminderEnabled = isChecked)
            dataManager.saveUserSettings(currentSettings)

            if (isChecked) {
                hydrationService.startHydrationReminders()
                Toast.makeText(context, "Hydration reminders enabled", Toast.LENGTH_SHORT).show()
            } else {
                hydrationService.stopHydrationReminders()
                Toast.makeText(context, "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
            }
        }

        // Hydration interval
        binding.layoutHydrationInterval.setOnClickListener {
            showIntervalDialog()
        }

        // Step counter
        binding.switchStepCounter.setOnCheckedChangeListener { _, isChecked ->
            currentSettings = currentSettings.copy(stepCounterEnabled = isChecked)
            dataManager.saveUserSettings(currentSettings)
            
            if (isChecked) {
                if (checkActivityRecognitionPermission()) {
                    startStepCounterService()
                } else {
                    binding.switchStepCounter.isChecked = false
                    currentSettings = currentSettings.copy(stepCounterEnabled = false)
                    dataManager.saveUserSettings(currentSettings)
                }
            } else {
                stopStepCounterService()
            }
        }

        // Shake detection
        binding.switchShakeDetection.setOnCheckedChangeListener { _, isChecked ->
            currentSettings = currentSettings.copy(shakeDetectionEnabled = isChecked)
            dataManager.saveUserSettings(currentSettings)
        }

        // Notification sound
        binding.switchNotificationSound.setOnCheckedChangeListener { _, isChecked ->
            currentSettings = currentSettings.copy(notificationSound = isChecked)
            dataManager.saveUserSettings(currentSettings)
        }

        // Notification vibration
        binding.switchNotificationVibration.setOnCheckedChangeListener { _, isChecked ->
            currentSettings = currentSettings.copy(notificationVibration = isChecked)
            dataManager.saveUserSettings(currentSettings)
        }

        // Daily goal
        binding.layoutDailyGoal.setOnClickListener {
            showDailyGoalDialog()
        }

        // Theme
        binding.layoutTheme.setOnClickListener {
            showThemeDialog()
        }

        // About
        binding.layoutAbout.setOnClickListener {
            showAboutDialog()
        }

        // Export data
        binding.layoutExportData.setOnClickListener {
            exportData()
        }

        // Clear data
        binding.layoutClearData.setOnClickListener {
            showClearDataDialog()
        }
    }

    private fun showIntervalDialog() {
        val intervals = arrayOf("15", "30", "45", "60", "90", "120")
        val currentIndex = intervals.indexOf(currentSettings.hydrationIntervalMinutes.toString())
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hydration Reminder Interval")
            .setSingleChoiceItems(intervals, currentIndex) { dialog, which ->
                val newInterval = intervals[which].toInt()
                currentSettings = currentSettings.copy(hydrationIntervalMinutes = newInterval)
                dataManager.saveUserSettings(currentSettings)
                updateUI()
                hydrationService.updateHydrationReminders()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDailyGoalDialog() {
        val goals = arrayOf("3", "5", "7", "10", "15")
        val currentIndex = goals.indexOf(currentSettings.dailyGoal.toString())
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Daily Goal")
            .setMessage("How many habits would you like to complete daily?")
            .setSingleChoiceItems(goals, currentIndex) { dialog, which ->
                val newGoal = goals[which].toInt()
                currentSettings = currentSettings.copy(dailyGoal = newGoal)
                dataManager.saveUserSettings(currentSettings)
                updateUI()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showThemeDialog() {
        val themes = arrayOf("Light", "Dark", "System")
        val currentIndex = when (currentSettings.theme) {
            "light" -> 0
            "dark" -> 1
            "system" -> 2
            else -> 2
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Theme")
            .setSingleChoiceItems(themes, currentIndex) { dialog, which ->
                val newTheme = when (which) {
                    0 -> "light"
                    1 -> "dark"
                    2 -> "system"
                    else -> "system"
                }
                currentSettings = currentSettings.copy(theme = newTheme)
                dataManager.saveUserSettings(currentSettings)
                updateUI()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("About Wellness Tracker")
            .setMessage("Version 1.0\n\nA comprehensive wellness app to help you track daily habits, log moods, and maintain a healthy lifestyle.\n\nFeatures:\n• Daily habit tracking\n• Mood journaling\n• Hydration reminders\n• Step counting\n• Home screen widget")
            .setPositiveButton("OK", null)
            .show()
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
        val shareIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, data)
            putExtra(android.content.Intent.EXTRA_SUBJECT, "Wellness Data Export")
        }
        startActivity(android.content.Intent.createChooser(shareIntent, getString(R.string.export_data)))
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
                val shareIntent = android.content.Intent().apply {
                    action = android.content.Intent.ACTION_SEND
                    type = "application/json"
                    putExtra(android.content.Intent.EXTRA_STREAM, android.net.Uri.fromFile(file))
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Wellness Data Export")
                }
                startActivity(android.content.Intent.createChooser(shareIntent, getString(R.string.export_data)))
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

    private fun showClearDataDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all data? This action cannot be undone.")
            .setPositiveButton("Clear") { _, _ ->
                dataManager.clearAllData()
                loadSettings()
                Toast.makeText(context, "All data cleared", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun checkActivityRecognitionPermission(): Boolean {
        return if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
                100
            )
            false
        } else {
            true
        }
    }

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
        } else {
            true
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_POST_NOTIFICATIONS) {
            val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (granted) {
                // If user intended to enable reminders, start them now
                currentSettings = currentSettings.copy(hydrationReminderEnabled = true)
                dataManager.saveUserSettings(currentSettings)
                binding.switchHydrationReminders.isChecked = true
                hydrationService.startHydrationReminders()
            } else {
                Toast.makeText(context, "Notifications permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startStepCounterService() {
        val intent = android.content.Intent(requireContext(), StepCounterService::class.java)
        requireContext().startService(intent)
    }

    private fun stopStepCounterService() {
        val intent = android.content.Intent(requireContext(), StepCounterService::class.java)
        requireContext().stopService(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
