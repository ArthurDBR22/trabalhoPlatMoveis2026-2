package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.telasocialepublicacao.SocialActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class StudentProfileActivity : AppCompatActivity() {

    private var isEditingPersonalInfo = false
    private var isEditingPreferences = false

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_profile)

        val edtName = findViewById<EditText>(R.id.edtProfileName)
        val edtEmail = findViewById<EditText>(R.id.edtProfileEmail)
        val edtDob = findViewById<EditText>(R.id.edtProfileDob)
        val edtGender = findViewById<EditText>(R.id.edtProfileGender)
        val edtHeight = findViewById<EditText>(R.id.edtProfileHeight)
        val edtWeight = findViewById<EditText>(R.id.edtProfileWeight)
        val btnEditPersonalInfo = findViewById<TextView>(R.id.btnEditPersonalInfo)

        val edtPrefDays = findViewById<EditText>(R.id.edtPrefDays)
        val edtPrefTime = findViewById<EditText>(R.id.edtPrefTime)
        val edtPrefEquipment = findViewById<EditText>(R.id.edtPrefEquipment)
        val edtPrefFocus = findViewById<EditText>(R.id.edtPrefFocus)
        val btnEditPreferences = findViewById<TextView>(R.id.btnEditPreferences)

        loadUserProfile(edtName, edtEmail, edtDob, edtGender, edtHeight, edtWeight, edtPrefDays, edtPrefTime, edtPrefEquipment, edtPrefFocus)

        btnEditPersonalInfo?.setOnClickListener {
            isEditingPersonalInfo = !isEditingPersonalInfo
            val fields = listOf(edtName, edtEmail, edtDob, edtGender, edtHeight, edtWeight)

            if (isEditingPersonalInfo) {
                btnEditPersonalInfo.text = "Salvar"
                fields.forEach { field ->
                    field?.isEnabled = true
                    field?.isFocusable = true
                    field?.isFocusableInTouchMode = true
                }
                edtName?.requestFocus()
                Toast.makeText(this, "Modo de edição de dados pessoais ativado", Toast.LENGTH_SHORT).show()
            } else {
                btnEditPersonalInfo.text = "Editar"
                fields.forEach { field ->
                    field?.isEnabled = false
                    field?.isFocusable = false
                    field?.isFocusableInTouchMode = false
                }
                saveUserProfile(edtName, edtEmail, edtDob, edtGender, edtHeight, edtWeight)
            }
        }

        btnEditPreferences?.setOnClickListener {
            isEditingPreferences = !isEditingPreferences
            val prefFields = listOf(edtPrefDays, edtPrefTime, edtPrefEquipment, edtPrefFocus)

            if (isEditingPreferences) {
                btnEditPreferences.text = "Salvar"
                prefFields.forEach { field ->
                    field?.isEnabled = true
                    field?.isFocusable = true
                    field?.isFocusableInTouchMode = true
                }
                edtPrefDays?.requestFocus()
                Toast.makeText(this, "Modo de edição de preferências ativado", Toast.LENGTH_SHORT).show()
            } else {
                btnEditPreferences.text = "Editar"
                prefFields.forEach { field ->
                    field?.isEnabled = false
                    field?.isFocusable = false
                    field?.isFocusableInTouchMode = false
                }
                saveUserPreferences(edtPrefDays, edtPrefTime, edtPrefEquipment, edtPrefFocus)
            }
        }

        findViewById<Button>(R.id.btnSaveProfile)?.setOnClickListener {
            saveUserProfile(edtName, edtEmail, edtDob, edtGender, edtHeight, edtWeight)
            saveUserPreferences(edtPrefDays, edtPrefTime, edtPrefEquipment, edtPrefFocus)
        }

        findViewById<Button>(R.id.btnLogout)?.setOnClickListener {
            confirmLogout()
        }

        // Bottom Navigation
        findViewById<LinearLayout>(R.id.navInicio)?.setOnClickListener {
            startActivity(Intent(this, StudentHomeActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navTreinos)?.setOnClickListener {
            startActivity(Intent(this, StudentWorkoutHubActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navSocial)?.setOnClickListener {
            startActivity(Intent(this, SocialActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navPerfil)?.setOnClickListener {
            // Already here
        }
    }

    override fun onResume() {
        super.onResume()
        val edtName = findViewById<EditText>(R.id.edtProfileName)
        val edtEmail = findViewById<EditText>(R.id.edtProfileEmail)
        val edtDob = findViewById<EditText>(R.id.edtProfileDob)
        val edtGender = findViewById<EditText>(R.id.edtProfileGender)
        val edtHeight = findViewById<EditText>(R.id.edtProfileHeight)
        val edtWeight = findViewById<EditText>(R.id.edtProfileWeight)

        val edtPrefDays = findViewById<EditText>(R.id.edtPrefDays)
        val edtPrefTime = findViewById<EditText>(R.id.edtPrefTime)
        val edtPrefEquipment = findViewById<EditText>(R.id.edtPrefEquipment)
        val edtPrefFocus = findViewById<EditText>(R.id.edtPrefFocus)

        loadUserProfile(edtName, edtEmail, edtDob, edtGender, edtHeight, edtWeight, edtPrefDays, edtPrefTime, edtPrefEquipment, edtPrefFocus)
    }

    private fun currentUserId(): String? = auth.currentUser?.uid

    private fun loadUserProfile(
        edtName: EditText?,
        edtEmail: EditText?,
        edtDob: EditText?,
        edtGender: EditText?,
        edtHeight: EditText?,
        edtWeight: EditText?,
        edtPrefDays: EditText?,
        edtPrefTime: EditText?,
        edtPrefEquipment: EditText?,
        edtPrefFocus: EditText?
    ) {
        val uid = currentUserId() ?: return
        val txtProfileName = findViewById<TextView>(R.id.txtProfileName)
        val txtProfileHandle = findViewById<TextView>(R.id.txtProfileHandle)
        val txtStatTreinos = findViewById<TextView>(R.id.txtStatTreinos)
        val txtStatDias = findViewById<TextView>(R.id.txtStatDias)
        val txtStatConquistas = findViewById<TextView>(R.id.txtStatConquistas)
        val txtStatFreq = findViewById<TextView>(R.id.txtStatFreq)

        lifecycleScope.launch {
            try {
                val doc = firestore.collection("users").document(uid).get().await()
                if (doc.exists()) {
                    val nomeSalvo = doc.getString("name") ?: ""
                    val handleSalvo = doc.getString("handle") ?: ""
                    
                    val treinos = doc.getLong("completedWorkouts")?.toString() ?: "0"
                    val dias = doc.getLong("consecutiveDays")?.toString() ?: "0"
                    val conquistas = doc.getLong("achievements")?.toString() ?: "0"
                    val freq = doc.getString("frequency") ?: "0%"

                    if (nomeSalvo.isNotBlank()) {
                        edtName?.setText(nomeSalvo)
                        txtProfileName?.text = nomeSalvo
                    }
                    if (handleSalvo.isNotBlank()) {
                        txtProfileHandle?.text = if (handleSalvo.startsWith("@")) handleSalvo else "@$handleSalvo"
                    }
                    
                    txtStatTreinos?.text = treinos
                    txtStatDias?.text = dias
                    txtStatConquistas?.text = conquistas
                    txtStatFreq?.text = freq

                    doc.getString("email")?.takeIf { it.isNotBlank() }?.let { edtEmail?.setText(it) }
                    doc.getString("birthDate")?.takeIf { it.isNotBlank() }?.let { edtDob?.setText(it) }
                    doc.getString("gender")?.takeIf { it.isNotBlank() }?.let { edtGender?.setText(it) }
                    doc.getString("height")?.takeIf { it.isNotBlank() }?.let { edtHeight?.setText(it) }
                    doc.getString("weight")?.takeIf { it.isNotBlank() }?.let { edtWeight?.setText(it) }

                    // Preferências
                    doc.getString("prefDays")?.takeIf { it.isNotBlank() }?.let { edtPrefDays?.setText(it) }
                    doc.getString("prefTime")?.takeIf { it.isNotBlank() }?.let { edtPrefTime?.setText(it) }
                    doc.getString("prefEquipment")?.takeIf { it.isNotBlank() }?.let { edtPrefEquipment?.setText(it) }
                    doc.getString("prefFocus")?.takeIf { it.isNotBlank() }?.let { edtPrefFocus?.setText(it) }
                }
            } catch (_: Exception) {
                Toast.makeText(
                    this@StudentProfileActivity,
                    "Não foi possível carregar os dados do perfil.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveUserProfile(
        edtName: EditText?,
        edtEmail: EditText?,
        edtDob: EditText?,
        edtGender: EditText?,
        edtHeight: EditText?,
        edtWeight: EditText?
    ) {
        val uid = currentUserId()
        if (uid == null) {
            Toast.makeText(this, "Usuário não autenticado.", Toast.LENGTH_SHORT).show()
            return
        }

        val profileData = mapOf(
            "name" to (edtName?.text?.toString()?.trim().orEmpty()),
            "email" to (edtEmail?.text?.toString()?.trim().orEmpty()),
            "birthDate" to (edtDob?.text?.toString()?.trim().orEmpty()),
            "gender" to (edtGender?.text?.toString()?.trim().orEmpty()),
            "height" to (edtHeight?.text?.toString()?.trim().orEmpty()),
            "weight" to (edtWeight?.text?.toString()?.trim().orEmpty())
        )

        lifecycleScope.launch {
            try {
                firestore.collection("users")
                    .document(uid)
                    .set(profileData, SetOptions.merge())
                    .await()
                Toast.makeText(
                    this@StudentProfileActivity,
                    "Informações pessoais salvas com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@StudentProfileActivity,
                    "Erro ao salvar no Firebase: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun saveUserPreferences(
        edtPrefDays: EditText?,
        edtPrefTime: EditText?,
        edtPrefEquipment: EditText?,
        edtPrefFocus: EditText?
    ) {
        val uid = currentUserId()
        if (uid == null) {
            Toast.makeText(this, "Usuário não autenticado.", Toast.LENGTH_SHORT).show()
            return
        }

        val prefData = mapOf(
            "prefDays" to (edtPrefDays?.text?.toString()?.trim().orEmpty()),
            "prefTime" to (edtPrefTime?.text?.toString()?.trim().orEmpty()),
            "prefEquipment" to (edtPrefEquipment?.text?.toString()?.trim().orEmpty()),
            "prefFocus" to (edtPrefFocus?.text?.toString()?.trim().orEmpty())
        )

        lifecycleScope.launch {
            try {
                firestore.collection("users")
                    .document(uid)
                    .set(prefData, SetOptions.merge())
                    .await()
                Toast.makeText(
                    this@StudentProfileActivity,
                    "Preferências salvas com sucesso no Firebase!",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@StudentProfileActivity,
                    "Erro ao salvar preferências: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Sair da conta")
            .setMessage("Deseja realmente sair da sua conta?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Sair") { _, _ ->
                auth.signOut()
                Toast.makeText(this, "Você saiu da conta.", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finishAffinity()
            }
            .show()
    }
}
