
package com.example.myaquatrack

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

class StatisticsActivity : AppCompatActivity() {

    private lateinit var chartContainer: LinearLayout
    private lateinit var tvAverageWater: TextView
    private lateinit var tvCompletedDays: TextView
    private lateinit var tvStatisticsGoal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_statistics)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.statisticsRoot)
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

        chartContainer = findViewById(R.id.chartContainer)
        tvAverageWater = findViewById(R.id.tvAverageWater)
        tvCompletedDays = findViewById(R.id.tvCompletedDays)
        tvStatisticsGoal = findViewById(R.id.tvStatisticsGoal)

        findViewById<TextView>(
            R.id.btnStatisticsBack
        ).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    private fun loadStatistics() {

        val records = WaterStorage.getRecords(this)
        val goal = WaterStorage.getGoal(this)

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val dayFormat = SimpleDateFormat(
            "dd.MM",
            Locale.getDefault()
        )

        val days = mutableListOf<String>()
        val amounts = mutableListOf<Int>()

        for (i in 6 downTo 0) {

            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -i)

            val date = dateFormat.format(calendar.time)
            val day = dayFormat.format(calendar.time)

            var total = 0

            for (j in 0 until records.length()) {

                val record = records.getJSONObject(j)

                if (record.getString("date") == date) {
                    total += record.getInt("amount")
                }
            }

            days.add(day)
            amounts.add(total)
        }

        val average = amounts.average().roundToInt()

        val completedDays = amounts.count {
            it >= goal
        }

        tvStatisticsGoal.text = "Дневная цель: $goal мл"
        tvAverageWater.text = "$average мл"
        tvCompletedDays.text = "$completedDays из 7"

        drawChart(days, amounts, goal)
    }

    private fun drawChart(
        days: List<String>,
        amounts: List<Int>,
        goal: Int
    ) {

        chartContainer.removeAllViews()

        val maxAmount = maxOf(
            goal,
            amounts.maxOrNull() ?: 0,
            1
        )

        for (i in days.indices) {

            val column = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL

                gravity = Gravity.BOTTOM or
                        Gravity.CENTER_HORIZONTAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                )
            }

            val amountText = TextView(this).apply {

                text = amounts[i].toString()
                textSize = 11f
                gravity = Gravity.CENTER

                setTextColor(
                    getColor(R.color.text_primary)
                )
            }

            val barHeight = (
                    amounts[i].toFloat() /
                            maxAmount * dp(180)
                    ).roundToInt()

            val bar = View(this).apply {

                layoutParams = LinearLayout.LayoutParams(
                    dp(24),
                    barHeight
                ).apply {
                    topMargin = dp(6)
                    bottomMargin = dp(8)
                }

                if (amounts[i] >= goal) {
                    setBackgroundResource(
                        R.drawable.bg_chart_bar_success
                    )
                } else {
                    setBackgroundResource(
                        R.drawable.bg_chart_bar
                    )
                }
            }

            val dayText = TextView(this).apply {

                text = days[i]
                textSize = 11f
                gravity = Gravity.CENTER

                setTextColor(
                    getColor(R.color.text_secondary)
                )
            }

            column.addView(amountText)
            column.addView(bar)
            column.addView(dayText)

            chartContainer.addView(column)
        }
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).roundToInt()
    }
}