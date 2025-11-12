package com.example.aplicacionclimamovil

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicacionclimamovil.databinding.ActivityLoginBinding
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.coroutines.launch

class LoginActivity : ComponentActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar si ya está logueado
        val prefs = getSharedPreferences("WeatherAppPrefs", MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("isLoggedIn", false)

        if (isLoggedIn) {
            // Verificar que la sesión en Supabase siga activa
            lifecycleScope.launch {
                val session = Supabase.client.auth.currentSessionOrNull()
                if (session != null) {
                    navigateToMain()
                } else {
                    // Sesión expirada, limpiar preferencias
                    prefs.edit().clear().apply()
                }
            }
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            val email = binding.usernameInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (!validateInputs(email, password)) {
                return@setOnClickListener
            }

            loginUser(email, password)
        }

        binding.registerButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Ocultar error al escribir
        binding.usernameInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) binding.errorMessage.visibility = View.GONE
        }

        binding.passwordInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) binding.errorMessage.visibility = View.GONE
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        when {
            email.isEmpty() -> {
                binding.usernameInput.error = "Ingrese su email"
                return false
            }
            password.isEmpty() -> {
                binding.passwordInput.error = "Ingrese su contraseña"
                return false
            }
        }
        return true
    }

    private fun loginUser(email: String, password: String) {
        // Mostrar loading
        binding.loginButton.isEnabled = false
        binding.loginButton.text = "Iniciando..."
        binding.errorMessage.visibility = View.GONE

        lifecycleScope.launch {
            try {
                // Iniciar sesión en Supabase
                Supabase.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }

                // Obtener información del usuario
                val user = Supabase.client.auth.currentUserOrNull()

                if (user != null) {
                    // Guardar estado de login
                    saveLoginState(email, user.id)

                    runOnUiThread {
                        Toast.makeText(
                            this@LoginActivity,
                            "¡Bienvenido! 🌤️",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateToMain()
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    binding.loginButton.isEnabled = true
                    binding.loginButton.text = "Iniciar Sesión"

                    val errorMessage = when {
                        e.message?.contains("Invalid login credentials") == true ->
                            "Email o contraseña incorrectos"
                        e.message?.contains("Email not confirmed") == true ->
                            "Por favor confirma tu email"
                        e.message?.contains("network", ignoreCase = true) == true ->
                            "Error de conexión. Verifica tu internet"
                        else -> "Error al iniciar sesión"
                    }

                    binding.errorMessage.text = errorMessage
                    binding.errorMessage.visibility = View.VISIBLE
                    binding.passwordInput.error = " "

                    // Animar error
                    binding.errorMessage.alpha = 0f
                    binding.errorMessage.animate()
                        .alpha(1f)
                        .setDuration(300)
                        .start()
                }
            }
        }
    }

    private fun saveLoginState(email: String, userId: String) {
        val prefs = getSharedPreferences("WeatherAppPrefs", MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("isLoggedIn", true)
            putString("email", email)
            putString("userId", userId)
            putLong("loginTime", System.currentTimeMillis())
            apply()
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}