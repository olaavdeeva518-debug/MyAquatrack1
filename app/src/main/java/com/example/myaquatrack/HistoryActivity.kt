
package com.example.myaquatrack

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var historyContainer: LinearLayout
    private lateinit var tvHistoryDate: TextView
    private lateinit var tvHistoryTotal: TextView
    private lateinit var tvHistoryEmpty: TextView

    private val calendar = Calendar.getInstance()

    private val dateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val displayFormat =
        SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    private val prefs by lazy {
        getSharedPreferences("AquaTrack", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_history)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.historyRoot)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left + dp(20),
                bars.top + dp(20),
                bars.right + dp(20),
                bars.bottom + dp(20)
            )

            insets
        }

        historyContainer =
            findViewById(R.id.historyContainer)

        tvHistoryDate =
            findViewById(R.id.tvHistoryDate)

        tvHistoryTotal =
            findViewById(R.id.tvHistoryTotal)

        tvHistoryEmpty =
            findViewById(R.id.tvHistoryEmpty)

        findViewById<TextView>(
            R.id.btnHistoryBack
        ).setOnClickListener {
            finish()
        }

        findViewById<Button>(
            R.id.btnSelectDate
        ).setOnClickListener {
            selectDate()
        }

        loadHistory()
    }

    private fun selectDate() {

        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->

                calendar.set(year, month, day)
                loadHistory()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        dialog.datePicker.maxDate =
            System.currentTimeMillis()

        dialog.show()
    }

    private fun getRecords(): JSONArray {

        return JSONArray(
            prefs.getString("water_records", "[]") ?: "[]"
        )
    }

    private fun loadHistory() {

        historyContainer.removeAllViews()

        val selectedDate =
            dateFormat.format(calendar.time)

        tvHistoryDate.text =
            displayFormat.format(calendar.time)

        val records = getRecords()

        var total = 0
        var count = 0

        for (i in records.length() - 1 downTo 0) {

            val record = records.getJSONObject(i)

            if (record.optString("date") != selectedDate) {
                continue
            }

            val amount = record.optInt("amount")
            val time = record.optString("time")

            total += amount
            count++

            addRecordCard(i, amount, time)
        }

        tvHistoryTotal.text = "$total мл"

        tvHistoryEmpty.visibility =
            if (count == 0) View.VISIBLE else View.GONE
    }

    private fun addRecordCard(
        index: Int,
        amount: Int,
        time: String
    ) {

        val card = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setBackgroundResource(R.drawable.bg_card)

            setPadding(
                dp(16), dp(16), dp(16), dp(16)
            )

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
        }

        val title = TextView(this).apply {

            text = "💧 $amount мл"

            textSize = 22f

            setTextColor(
                ContextCompat.getColor(
                    this@HistoryActivity,
                    R.color.primary
                )
            )
        }

        val timeText = TextView(this).apply {

            text = "Время: $time"

            textSize = 16f

            setTextColor(
                ContextCompat.getColor(
                    this@HistoryActivity,
                    R.color.text_secondary
                )
            )
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val editButton = Button(this).apply {

            text = "Изменить"
            isAllCaps = false

            layoutParams = LinearLayout.LayoutParams(
                0, dp(48), 1f
            )

            setOnClickListener {
                editRecord(index, amount)
            }
        }

        val deleteButton = Button(this).apply {

            text = "Удалить"
            isAllCaps = false

            layoutParams = LinearLayout.LayoutParams(
                0, dp(48), 1f
            )

            setOnClickListener {
                deleteRecord(index)
            }
        }

        buttons.addView(editButton)
        buttons.addView(deleteButton)

        card.addView(title)
        card.addView(timeText)
        card.addView(buttons)

        historyContainer.addView(card)
    }

    private fun editRecord(
        index: Int,
        oldAmount: Int
    ) {

        val input = EditText(this).apply {

            inputType = InputType.TYPE_CLASS_NUMBER

            setText(oldAmount.toString())

            hint = "Объём воды в мл"
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Изменить запись")
            .setView(input)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val amount =
                    input.text.toString().toIntOrNull()

                if (amount == null || amount <= 0) {

                    input.error = "Введите корректный объём"

                } else {

                    val records = getRecords()

                    records.getJSONObject(index)
                        .put("amount", amount)

                    saveRecords(records)

                    dialog.dismiss()

                    loadHistory()
                }
            }
        }

        dialog.show()
    }

    private fun deleteRecord(index: Int) {

        AlertDialog.Builder(this)
            .setTitle("Удалить запись?")
            .setMessage("Запись будет удалена из истории.")
            .setPositiveButton("Удалить") { _, _ ->

                val records = getRecords()

                records.remove(index)

                saveRecords(records)

                loadHistory()

                Toast.makeText(
                    this,
                    "Запись удалена",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun saveRecords(records: JSONArray) {

        prefs.edit()
            .putString("water_records", records.toString())
            .apply()
    }

    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}