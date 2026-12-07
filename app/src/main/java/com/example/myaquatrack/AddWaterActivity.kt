
package com.example.myaquatrack

import android.os.Bundle
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.enableEdgeToEdge

class AddWaterActivity : AppCompatActivity() {

    private var selectedAmount = 250

    private lateinit var tvSelectedAmount: TextView
    private lateinit var tvCustomAmount: TextView

    private lateinit var btn150: TextView
    private lateinit var btn250: TextView
    private lateinit var btn500: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_add_water)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.addWaterRoot)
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

        tvSelectedAmount = findViewById(R.id.tvSelectedAmount)
        tvCustomAmount = findViewById(R.id.tvCustomAmount)

        btn150 = findViewById(R.id.btn150)
        btn250 = findViewById(R.id.btn250)
        btn500 = findViewById(R.id.btn500)

        val btnMinus = findViewById<TextView>(R.id.btnMinus)
        val btnPlus = findViewById<TextView>(R.id.btnPlus)
        val btnBack = findViewById<TextView>(R.id.btnBack)
        val btnSave = findViewById<Button>(R.id.btnSaveWater)

        btn150.setOnClickListener {
            selectedAmount = 150
            updateAmount()
        }

        btn250.setOnClickListener {
            selectedAmount = 250
            updateAmount()
        }

        btn500.setOnClickListener {
            selectedAmount = 500
            updateAmount()
        }

        btnMinus.setOnClickListener {
            selectedAmount =
                (selectedAmount - 50).coerceAtLeast(50)

            updateAmount()
        }

        btnPlus.setOnClickListener {
            selectedAmount =
                (selectedAmount + 50).coerceAtMost(2000)

            updateAmount()
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnSave.setOnClickListener {
            WaterStorage.addWater(this, selectedAmount)

            Toast.makeText(
                this,
                "Добавлено $selectedAmount мл воды",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }

        updateAmount()
    }

    private fun updateAmount() {
        tvSelectedAmount.text = "$selectedAmount мл"
        tvCustomAmount.text = selectedAmount.toString()

        val buttons = listOf(
            btn150 to 150,
            btn250 to 250,
            btn500 to 500
        )

        for ((button, amount) in buttons) {
            if (selectedAmount == amount) {
                button.setBackgroundResource(
                    R.drawable.bg_circle_selected
                )
            } else {
                button.setBackgroundResource(
                    R.drawable.bg_circle_button
                )
            }
        }
    }
}