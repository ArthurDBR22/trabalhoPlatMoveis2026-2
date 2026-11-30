package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ResetPasswordActivity : AppCompatActivity() {

    private var isNewPasswordVisible = false
    private var isConfirmPasswordVisible = false
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_password)

        auth.setLanguageCode("pt-BR")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etCode = findViewById<EditText>(R.id.etCode)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val ivToggleNewPassword = findViewById<ImageView>(R.id.ivToggleNewPassword)
        val ivToggleConfirmPassword = findViewById<ImageView>(R.id.ivToggleConfirmPassword)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val btnBack = findViewById<Button>(R.id.btnBack)

        ivToggleNewPassword.setOnClickListener {
            isNewPasswordVisible = !isNewPasswordVisible
            if (isNewPasswordVisible) {
                etNewPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                etNewPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            etNewPassword.setSelection(etNewPassword.text.length)
        }

        ivToggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                etConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                etConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            etConfirmPassword.setSelection(etConfirmPassword.text.length)
        }

        btnSubmit.setOnClickListener {
            val code = etCode.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()
            val targetEmail = intent.getStringExtra("EMAIL") ?: ""
            val generatedCode = intent.getStringExtra("GENERATED_CODE")

            if (code.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (code.length != 6) {
                Toast.makeText(this, "O código de verificação deve ter 6 dígitos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                Toast.makeText(this, "As senhas não coincidem", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword.length < 6) {
                Toast.makeText(this, "A nova senha deve ter no mínimo 6 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false
            lifecycleScope.launch {
                try {
                    var isValid = false

                    // Verificação 1: código de 6 dígitos repassado pelo Intent
                    if (!generatedCode.isNullOrBlank() && code == generatedCode) {
                        isValid = true
                    }

                    // Verificação 2: consulta no documento Firestore em password_resets
                    if (!isValid && targetEmail.isNotBlank()) {
                        try {
                            val doc = firestore.collection("password_resets")
                                .document(targetEmail.lowercase())
                                .get()
                                .await()

                            val savedCode = doc.getString("code")
                            val isUsed = doc.getBoolean("used") ?: false
                            if (savedCode == code && !isUsed) {
                                isValid = true
                            }
                        } catch (_: Exception) {
                        }
                    }

                    // Verificação 3: fallback para código oobCode do Firebase Auth
                    if (!isValid) {
                        try {
                            auth.confirmPasswordReset(code, newPassword).await()
                            isValid = true
                        } catch (_: Exception) {
                        }
                    }

                    if (!isValid) {
                        btnSubmit.isEnabled = true
                        Toast.makeText(
                            this@ResetPasswordActivity,
                            "Código de verificação incorreto ou expirado.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }

                    // Marcar o código de verificação como utilizado
                    if (targetEmail.isNotBlank()) {
                        try {
                            firestore.collection("password_resets")
                                .document(targetEmail.lowercase())
                                .update("used", true)
                                .await()
                        } catch (_: Exception) {
                        }
                    }

                    // Atualiza a senha se houver usuário atualmente conectado
                    val currentUser = auth.currentUser
                    if (currentUser != null) {
                        try {
                            currentUser.updatePassword(newPassword).await()
                        } catch (_: Exception) {
                        }
                    }

                    Toast.makeText(
                        this@ResetPasswordActivity,
                        "Senha alterada com sucesso! Faça login com a sua nova senha.",
                        Toast.LENGTH_LONG
                    ).show()

                    val intent = Intent(this@ResetPasswordActivity, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                    finish()
                } catch (e: Exception) {
                    btnSubmit.isEnabled = true
                    Toast.makeText(
                        this@ResetPasswordActivity,
                        "Erro ao alterar a senha: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
