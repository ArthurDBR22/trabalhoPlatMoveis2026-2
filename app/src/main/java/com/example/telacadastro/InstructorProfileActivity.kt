package com.example.telacadastro

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.ConfiguracoesActivity
import com.example.myapplication.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class InstructorProfileActivity : AppCompatActivity() {

    private var isEditingPersonalInfo = false
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instructor_profile)

        val txtInstructorName = findViewById<TextView>(R.id.txtInstructorName)
        val edtName = findViewById<EditText>(R.id.edtInfoName)
        val edtEmail = findViewById<EditText>(R.id.edtInfoEmail)
        val edtPhone = findViewById<EditText>(R.id.edtInfoPhone)
        val edtAge = findViewById<EditText>(R.id.edtInfoAge)
        val edtEducation = findViewById<EditText>(R.id.edtInfoEducation)
        val btnEdit = findViewById<Button>(R.id.btnEditPersonalInfo)
        val btnConfigHeader = findViewById<ImageButton>(R.id.btnConfiguracoesHeader)

        loadInstructorProfile(txtInstructorName, edtName, edtEmail, edtPhone, edtAge, edtEducation)

        btnConfigHeader?.setOnClickListener {
            startActivity(Intent(this, ConfiguracoesActivity::class.java))
        }

        btnEdit?.setOnClickListener {
            isEditingPersonalInfo = !isEditingPersonalInfo
            val fields = listOf(edtName, edtEmail, edtPhone, edtAge, edtEducation)

            if (isEditingPersonalInfo) {
                btnEdit.text = "Salvar"
                fields.forEach { field ->
                    field?.isEnabled = true
                    field?.isFocusable = true
                    field?.isFocusableInTouchMode = true
                }
                edtName?.requestFocus()
                Toast.makeText(this, "Modo de edição ativado", Toast.LENGTH_SHORT).show()
            } else {
                btnEdit.text = "Editar"
                fields.forEach { field ->
                    field?.isEnabled = false
                    field?.isFocusable = false
                    field?.isFocusableInTouchMode = false
                }
                saveInstructorProfile(txtInstructorName, edtName, edtEmail, edtPhone, edtAge, edtEducation)
            }
        }

        setupBottomNavigation()
    }

    private fun currentUserId(): String? = auth.currentUser?.uid

    private fun loadInstructorProfile(
        txtInstructorName: TextView?,
        edtName: EditText?,
        edtEmail: EditText?,
        edtPhone: EditText?,
        edtAge: EditText?,
        edtEducation: EditText?
    ) {
        val uid = currentUserId() ?: return
        lifecycleScope.launch {
            try {
                val doc = firestore.collection("users").document(uid).get().await()
                if (doc.exists()) {
                    val name = doc.getString("name") ?: "Pedro"
                    val email = doc.getString("email") ?: "pedro@unifit.com"
                    val phone = doc.getString("phone") ?: "(85) 98765-4321"
                    val age = doc.getString("age") ?: "24 anos"
                    val education = doc.getString("education") ?: "Educação Física"

                    txtInstructorName?.text = name
                    edtName?.setText(name)
                    edtEmail?.setText(email)
                    edtPhone?.setText(phone)
                    edtAge?.setText(age)
                    edtEducation?.setText(education)
                }
            } catch (e: Exception) {
                // Fallback de demonstração caso esteja offline
                txtInstructorName?.text = "Pedro"
                edtName?.setText("Pedro")
                edtEmail?.setText("pedro@unifit.com")
                edtPhone?.setText("(85) 98765-4321")
                edtAge?.setText("24 anos")
                edtEducation?.setText("Educação Física")
            }
        }
    }

    private fun saveInstructorProfile(
        txtInstructorName: TextView?,
        edtName: EditText?,
        edtEmail: EditText?,
        edtPhone: EditText?,
        edtAge: EditText?,
        edtEducation: EditText?
    ) {
        val uid = currentUserId()
        if (uid == null) {
            Toast.makeText(this, "Usuário não autenticado.", Toast.LENGTH_SHORT).show()
            return
        }

        val nameStr = edtName?.text?.toString()?.trim().orEmpty()
        val emailStr = edtEmail?.text?.toString()?.trim().orEmpty()
        val phoneStr = edtPhone?.text?.toString()?.trim().orEmpty()
        val ageStr = edtAge?.text?.toString()?.trim().orEmpty()
        val educationStr = edtEducation?.text?.toString()?.trim().orEmpty()

        if (nameStr.isNotBlank()) {
            txtInstructorName?.text = nameStr
        }

        val profileData = mapOf(
            "name" to nameStr,
            "email" to emailStr,
            "phone" to phoneStr,
            "age" to ageStr,
            "education" to educationStr
        )

        lifecycleScope.launch {
            try {
                firestore.collection("users")
                    .document(uid)
                    .set(profileData, SetOptions.merge())
                    .await()
                Toast.makeText(this@InstructorProfileActivity, "Perfil de instrutor salvo!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@InstructorProfileActivity, "Erro ao salvar no Firebase: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupBottomNavigation() {
        findViewById<LinearLayout>(R.id.navInicio)?.setOnClickListener {
            startActivity(Intent(this, InstructorHomeActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navAlunos)?.setOnClickListener {
            startActivity(Intent(this, StudentsListActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navTreinos)?.setOnClickListener {
            startActivity(Intent(this, CreateWorkoutActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navAgenda)?.setOnClickListener {
            startActivity(Intent(this, InstructorAgendaActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navPerfil)?.setOnClickListener {
            // Já está no perfil do instrutor
        }
    }
}
