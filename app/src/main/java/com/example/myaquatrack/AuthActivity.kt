package com.example.myaquatrack

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.security.SecureRandom
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AuthActivity : AppCompatActivity() {

    private var isRegistration = false

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var tvAuthTitle: TextView
    private lateinit var tvSwitchAuth: TextView
    private lateinit var btnAuth: Button

    private val prefs by lazy {
        getSharedPreferences("AquaTrack", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (prefs.getBoolean("is_logged_in", false)) {
            openMain()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_auth)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.authRoot)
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

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword =
            findViewById(R.id.etConfirmPassword)

        tvAuthTitle = findViewById(R.id.tvAuthTitle)
        tvSwitchAuth = findViewById(R.id.tvSwitchAuth)
        btnAuth = findViewById(R.id.btnAuth)

        val cbShowPassword =
            findViewById<CheckBox>(R.id.cbShowPassword)

        cbShowPassword.setOnCheckedChangeListener { _, checked ->

            val method = if (checked) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }

            etPassword.transformationMethod = method
            etConfirmPassword.transformationMethod = method

            etPassword.setSelection(etPassword.text.length)
        }

        tvSwitchAuth.setOnClickListener {
            isRegistration = !isRegistration
            updateMode()
        }

        btnAuth.setOnClickListener {

            if (isRegistration) {
                register()
            } else {
                login()
            }
        }
    }

    private fun updateMode() {

        if (isRegistration) {

            tvAuthTitle.text = "Регистрация"
            btnAuth.text = "Зарегистрироваться"

            tvSwitchAuth.text =
                "Уже есть аккаунт? Войти"

            etName.visibility = View.VISIBLE
            etConfirmPassword.visibility = View.VISIBLE

        } else {

            tvAuthTitle.text = "Вход в аккаунт"
            btnAuth.text = "Войти"

            tvSwitchAuth.text =
                "Нет аккаунта? Зарегистрироваться"

            etName.visibility = View.GONE
            etConfirmPassword.visibility = View.GONE
        }
    }

    private fun register() {

        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        val confirmPassword =
            etConfirmPassword.text.toString()

        if (name.isEmpty()) {
            etName.error = "Введите имя"
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Введите корректную почту"
            return
        }

        if (password.length < 6) {
            etPassword.error = "Минимум 6 символов"
            return
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Пароли не совпадают"
            return
        }

        if (prefs.contains("user_email")) {
            showMessage("Аккаунт уже зарегистрирован")
            return
        }

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val hash = hashPassword(password, salt)

        prefs.edit()
            .putString("user_name", name)
            .putString("user_email", email)
            .putString(
                "password_salt",
                Base64.encodeToString(salt, Base64.NO_WRAP)
            )
            .putString(
                "password_hash",
                Base64.encodeToString(hash, Base64.NO_WRAP)
            )
            .putBoolean("is_logged_in", true)
            .apply()

        showMessage("Регистрация выполнена")
        openMain()
    }

    private fun login() {

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        val savedEmail =
            prefs.getString("user_email", null)

        val savedHash =
            prefs.getString("password_hash", null)

        val savedSalt =
            prefs.getString("password_salt", null)

        if (savedEmail == null ||
            savedHash == null ||
            savedSalt == null
        ) {
            showMessage("Сначала зарегистрируйтесь")
            return
        }

        val salt = Base64.decode(
            savedSalt,
            Base64.NO_WRAP
        )

        val enteredHash = hashPassword(password, salt)

        val correctHash = Base64.decode(
            savedHash,
            Base64.NO_WRAP
        )

        if (email.equals(savedEmail, ignoreCase = true) &&
            MessageDigest.isEqual(enteredHash, correctHash)
        ) {

            prefs.edit()
                .putBoolean("is_logged_in", true)
                .apply()

            showMessage("Вход выполнен")
            openMain()

        } else {
            showMessage("Неверная почта или пароль")
        }
    }

    private fun hashPassword(
        password: String,
        salt: ByteArray
    ): ByteArray {

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            600000,
            256
        )

        return try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun openMain() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}