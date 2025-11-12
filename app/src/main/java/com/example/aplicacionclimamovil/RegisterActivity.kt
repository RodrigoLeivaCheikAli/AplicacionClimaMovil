package com.example.aplicacionclimamovil

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.text
import androidx.lifecycle.lifecycleScope
import com.example.aplicacionclimamovil.databinding.ActivityRegisterBinding
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class RegisterActivity : ComponentActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
    }

    private fun setupListeners() {
        binding.registerButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (!validateInputs(name, email, password)) {
                return@setOnClickListener
            }

            registerUser(name, email, password)
        }

        binding.backToLoginButton.setOnClickListener {
            finish()
        }
    }

    private fun validateInputs(name: String, email: String, password: String): Boolean {
        when {
            name.isEmpty() -> {
                binding.nameInput.error = "Ingrese su nombre"
                return false
            }
            email.isEmpty() -> {
                binding.emailInput.error = "Ingrese su email"
                return false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.emailInput.error = "Email inválido"
                return false
            }
            password.isEmpty() -> {
                binding.passwordInput.error = "Ingrese una contraseña"
                return false
            }
            password.length < 6 -> {
                binding.passwordInput.error = "Mínimo 6 caracteres"
                return false
            }
        }
        return true
    }

    private fun registerUser(name: String, email: String, password: String) {
        // Mostrar loading
        binding.registerButton.isEnabled = false
        binding.registerButton.text = "Registrando..."

        lifecycleScope.launch {
            try {
                // 1. Registrar usuario en Supabase Auth
                val result = Supabase.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                // --- INICIO DE LA SOLUCIÓN ---
                // Usamos una llamada segura (?.) y el bloque 'let' para ejecutar este código
                // solo si 'result' NO es nulo.
                result?.let { authResult ->
                    // Dentro de este bloque, 'authResult' es la versión no-nula de 'result'.
                    val userId = authResult.id
                    if (userId != null) {
                        try {
                            // 2. Guardar perfil en la tabla "users"
                            Supabase.client.from("users").insert(
                                mapOf(
                                    "id" to userId, // ¡Ahora es seguro usar userId!
                                    "nombre" to name,
                                    "email" to email
                                )
                            )
                        } catch (e: Exception) {
                            // Si falla guardar el perfil, no es crítico, pero lo registramos
                            println("Error al guardar perfil: ${e.message}")
                        }
                    }
                }
                // --- FIN DE LA SOLUCIÓN ---

                // 3. Mostrar mensaje de éxito
                // Nota: Dependiendo de tu configuración de Supabase (si requiere confirmación de email),
                // quizás quieras mover este mensaje dentro del bloque 'let' o cambiar el texto.
                runOnUiThread {
                    Toast.makeText(
                        this@RegisterActivity,
                        "✅ Registro completado. Revisa tu email para confirmar la cuenta.",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    binding.registerButton.isEnabled = true
                    binding.registerButton.text = "Crear Cuenta"

                    val errorMessage = when {
                        e.message?.contains("already registered") == true ->
                            "Este email ya está registrado"
                        e.message?.contains("Invalid email") == true ->
                            "Email inválido"
                        e.message?.contains("Password") == true ->
                            "La contraseña debe tener al menos 6 caracteres"
                        else -> "Error: ${e.message}"
                    }

                    Toast.makeText(
                        this@RegisterActivity,
                        errorMessage,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}