
package com.example.myaquatrack

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SettingsActivity : AppCompatActivity() {

    private lateinit var switchReminders: SwitchCompat
    private lateinit var rgReminderInterval: RadioGroup

    private val prefs by lazy {
        getSharedPreferences(
            "AquaTrack",
            Context.MODE_PRIVATE
        )
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                saveSettings()
            } else {
                switchReminders.isChecked = false

                prefs.edit()
                    .putBoolean("reminders_enabled", false)
                    .apply()

                ReminderScheduler.cancel(this)

                Toast.makeText(
                    this,
                    "Разрешите уведомления в настройках телефона",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.settingsRoot)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        switchReminders = findViewById(
            R.id.switchReminders
        )

        rgReminderInterval = findViewById(
            R.id.rgReminderInterval
        )

        loadSettings()

        switchReminders.setOnCheckedChangeListener { _, checked ->
            updateIntervalState(checked)
        }

        findViewById<TextView>(
            R.id.btnSettingsBack
        ).setOnClickListener {
            finish()
        }

        findViewById<Button>(
            R.id.btnSaveSettings
        ).setOnClickListener {
            saveSettings()
        }
    }

    private fun loadSettings() {

        val enabled = prefs.getBoolean(
            "reminders_enabled",
            false
        )

        val interval = prefs.getInt(
            "reminder_interval",
            60
        )

        switchReminders.isChecked = enabled

        when (interval) {
            30 -> rgReminderInterval.check(R.id.rb30)
            60 -> rgReminderInterval.check(R.id.rb60)
            120 -> rgReminderInterval.check(R.id.rb120)
            180 -> rgReminderInterval.check(R.id.rb180)
            else -> rgReminderInterval.check(R.id.rb60)
        }

        updateIntervalState(enabled)
    }

    private fun updateIntervalState(enabled: Boolean) {

        for (i in 0 until rgReminderInterval.childCount) {
            rgReminderInterval.getChildAt(i).isEnabled = enabled
        }

        rgReminderInterval.alpha =
            if (enabled) 1f else 0.5f
    }

    private fun saveSettings() {

        val enabled = switchReminders.isChecked

        val interval = when (
            rgReminderInterval.checkedRadioButtonId
        ) {
            R.id.rb30 -> 30
            R.id.rb60 -> 60
            R.id.rb120 -> 120
            R.id.rb180 -> 180
            else -> 60
        }

        if (enabled && Build.VERSION.SDK_INT >= 33) {

            if (checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
                return
            }
        }

        prefs.edit()
            .putBoolean("reminders_enabled", enabled)
            .putInt("reminder_interval", interval)
            .apply()

        if (enabled) {

            ReminderScheduler.schedule(this, interval)

            Toast.makeText(
                this,
                "Напоминания включены каждые $interval мин.",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            ReminderScheduler.cancel(this)

            Toast.makeText(
                this,
                "Напоминания отключены",
                Toast.LENGTH_SHORT
            ).show()
        }

        finish()
    }
}