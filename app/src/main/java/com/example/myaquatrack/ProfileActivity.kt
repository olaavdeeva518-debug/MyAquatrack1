package com.example.myaquatrack

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvProfileGoal: TextView
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView

    private val prefs by lazy {
        getSharedPreferences("AquaTrack", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.profileRoot)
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

        tvProfileGoal = findViewById(R.id.tvProfileGoal)
        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)

        findViewById<TextView>(
            R.id.btnProfileBack
        ).setOnClickListener {
            finish()
        }

        findViewById<Button>(
            R.id.btnChangeGoal
        ).setOnClickListener {
            changeGoal()
        }

        findViewById<LinearLayout>(
            R.id.btnReminders
        ).setOnClickListener {
            startActivity(
                Intent(this, SettingsActivity::class.java)
            )
        }

        findViewById<TextView>(
            R.id.btnLogout
        ).setOnClickListener {
            logout()
        }

        updateProfile()
    }

    override fun onResume() {
        super.onResume()
        updateProfile()
    }

    private fun updateProfile() {

        tvProfileName.text = prefs.getString(
            "user_name",
            "Пользователь"
        )

        tvProfileEmail.text = prefs.getString(
            "user_email",
            "Электронная почта не указана"
        )

        val goal = WaterStorage.getGoal(this)
        tvProfileGoal.text = "$goal мл"
    }

    private fun changeGoal() {

        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Введите объём в мл"

            setText(
                WaterStorage.getGoal(
                    this@ProfileActivity
                ).toString()
            )

            selectAll()
        }

        val container = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            val padding =
                (24 * resources.displayMetrics.density).toInt()

            setPadding(padding, 0, padding, 0)
            addView(input)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Дневная цель")
            .setMessage("Укажи новую норму воды в миллилитрах")
            .setView(container)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val goal = input.text.toString().toIntOrNull()

                if (goal == null || goal !in 100..10000) {

                    input.error =
                        "Введите значение от 100 до 10000"

                } else {

                    WaterStorage.setGoal(this, goal)

                    updateProfile()

                    Toast.makeText(
                        this,
                        "Дневная цель изменена",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun logout() {

        AlertDialog.Builder(this)
            .setTitle("Выход из аккаунта")
            .setMessage("Ты действительно хочешь выйти?")
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Выйти") { _, _ ->

                prefs.edit()
                    .putBoolean("is_logged_in", false)
                    .apply()

                val intent = Intent(
                    this,
                    AuthActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()
            }
            .show()
    }
}