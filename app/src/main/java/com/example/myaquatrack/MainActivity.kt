
package com.example.myaquatrack

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvGoal: TextView
    private lateinit var tvWaterAmount: TextView
    private lateinit var tvPercent: TextView
    private lateinit var waterProgress: ProgressBar
    private lateinit var recentRecords: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(
            "AquaTrack",
            MODE_PRIVATE
        )

        if (!prefs.getBoolean("is_logged_in", false)) {

            val intent = Intent(
                this,
                AuthActivity::class.java
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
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

        tvGoal = findViewById(R.id.tvGoal)
        tvWaterAmount = findViewById(R.id.tvWaterAmount)
        tvPercent = findViewById(R.id.tvPercent)
        waterProgress = findViewById(R.id.waterProgress)
        recentRecords = findViewById(R.id.recentRecords)

        findViewById<Button>(
            R.id.btnAddWater
        ).setOnClickListener {
            openAddWater()
        }

        findViewById<View>(
            R.id.navAdd
        ).setOnClickListener {
            openAddWater()
        }

        findViewById<View>(
            R.id.navHistory
        ).setOnClickListener {
            openHistory()
        }

        findViewById<View>(
            R.id.btnAllHistory
        ).setOnClickListener {
            openHistory()
        }

        findViewById<View>(
            R.id.navStatistics
        ).setOnClickListener {
            startActivity(
                Intent(this, StatisticsActivity::class.java)
            )
        }

        findViewById<View>(
            R.id.navProfile
        ).setOnClickListener {
            startActivity(
                Intent(this, ProfileActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()

        if (::tvGoal.isInitialized) {
            updateScreen()
        }
    }

    private fun openAddWater() {
        startActivity(
            Intent(this, AddWaterActivity::class.java)
        )
    }

    private fun openHistory() {
        startActivity(
            Intent(this, HistoryActivity::class.java)
        )
    }

    private fun updateScreen() {

        val total = WaterStorage.getTodayTotal(this)
        val goal = WaterStorage.getGoal(this)
            .coerceAtLeast(1)

        val percent = total * 100L / goal

        tvGoal.text = "Твоя цель: $goal мл"
        tvWaterAmount.text = "$total мл"
        tvPercent.text = "$percent% от дневной нормы"

        waterProgress.max = goal
        waterProgress.progress = total.coerceAtMost(goal)

        updateRecentRecords()
    }

    private fun updateRecentRecords() {

        recentRecords.removeAllViews()

        val records = WaterStorage.getRecords(this)

        var count = 0

        for (i in records.length() - 1 downTo 0) {

            val record = records.getJSONObject(i)

            if (record.getString("date") !=
                WaterStorage.today()
            ) {
                continue
            }

            val amount = record.getInt("amount")
            val time = record.getString("time")

            val row = LinearLayout(this).apply {

                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL

                setPadding(
                    dp(16), dp(14),
                    dp(16), dp(14)
                )

                setBackgroundResource(R.drawable.bg_card)
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = dp(10)
            row.layoutParams = params

            val icon = TextView(this).apply {

                text = "💧"
                textSize = 26f

                setPadding(0, 0, dp(12), 0)
            }

            val info = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val title = TextView(this).apply {

                text = "Стакан воды"
                textSize = 16f

                setTextColor(
                    getColor(R.color.text_primary)
                )
            }

            val timeText = TextView(this).apply {

                text = time
                textSize = 14f

                setTextColor(
                    getColor(R.color.text_secondary)
                )
            }

            val amountText = TextView(this).apply {

                text = "+$amount мл"
                textSize = 16f

                setTextColor(
                    getColor(R.color.primary)
                )
            }

            info.addView(title)
            info.addView(timeText)

            row.addView(icon)
            row.addView(info)
            row.addView(amountText)

            recentRecords.addView(row)

            count++

            if (count == 2) break
        }

        if (count == 0) {

            val empty = TextView(this).apply {

                text = "Записей пока нет"
                textSize = 16f
                gravity = Gravity.CENTER

                setTextColor(
                    getColor(R.color.text_secondary)
                )

                setBackgroundResource(R.drawable.bg_card)

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(80)
                )
            }

            recentRecords.addView(empty)
        }
    }

    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}