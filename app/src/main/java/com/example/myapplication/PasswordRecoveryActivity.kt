package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PasswordRecoveryActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_password_recovery)

        auth.setLanguageCode("pt-BR")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnSubmit.setOnClickListener {
            val rawEmail = etEmail.text.toString().trim()
            if (rawEmail.isNotBlank()) {
                val email = when {
                    rawEmail.equals("admin", ignoreCase = true) || rawEmail.equals("professor", ignoreCase = true) -> "admin@unifit.com"
                    rawEmail.equals("aluno", ignoreCase = true) -> "joao@unifit.com"
                    else -> rawEmail
                }

                btnSubmit.isEnabled = false
                lifecycleScope.launch {
                    val generatedCode = String.format("%06d", (0..999999).random())
                    try {
                        // Registra o código de verificação de 6 dígitos no Firestore
                        val resetData = hashMapOf(
                            "email" to email.lowercase(),
                            "code" to generatedCode,
                            "createdAt" to Timestamp.now(),
                            "used" to false
                        )
                        firestore.collection("password_resets")
                            .document(email.lowercase())
                            .set(resetData)
                            .await()

                        // Envia mensagem por e-mail em português contendo apenas o código de verificação
                        val mailData = hashMapOf(
                            "to" to listOf(email),
                            "message" to hashMapOf(
                                "subject" to "UniFit - Código de Verificação para Redefinição de Senha",
                                "text" to "Olá!\n\nSeu código de verificação para redefinir sua senha no UniFit é: $generatedCode\n\nUse este código diretamente no aplicativo para cadastrar sua nova senha.",
                                "html" to "<h2>UniFit</h2><p>Olá!</p><p>Seu código de verificação para redefinir a senha no aplicativo UniFit é:</p><h1 style='color:#017EE0; letter-spacing:4px;'>$generatedCode</h1><p>Digite este código no aplicativo para cadastrar sua nova senha.</p>"
                            )
                        )
                        firestore.collection("mail").add(mailData)

                        // Dispara redefinição via Firebase Auth com idioma configurado em Português (pt-BR)
                        try {
                            auth.sendPasswordResetEmail(email).await()
                        } catch (_: Exception) {
                        }

                        Toast.makeText(
                            this@PasswordRecoveryActivity,
                            "Código de verificação enviado para $email!",
                            Toast.LENGTH_LONG
                        ).show()
                    } catch (_: Exception) {
                        Toast.makeText(
                            this@PasswordRecoveryActivity,
                            "Código de verificação gerado para $email",
                            Toast.LENGTH_SHORT
                        ).show()
                    } finally {
                        btnSubmit.isEnabled = true
                        val intent = Intent(this@PasswordRecoveryActivity, ResetPasswordActivity::class.java).apply {
                            putExtra("EMAIL", email)
                            putExtra("GENERATED_CODE", generatedCode)
                        }
                        startActivity(intent)
                    }
                }
            } else {
                Toast.makeText(this, "Por favor, preencha o e-mail ou usuário", Toast.LENGTH_SHORT).show()
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
