package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.data.model.WorkoutSession
import com.example.telasocialepublicacao.SocialActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import java.util.UUID

class WorkoutInProgressActivity : AppCompatActivity() {

    private val firestore = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "default"

    private var timeRemainingSeconds: Long = 45L
    private var isTimerRunning: Boolean = false
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_workout_in_progress)

        findViewById<android.view.View?>(R.id.main)?.let { v ->
            ViewCompat.setOnApplyWindowInsetsListener(v) { view, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        findViewById<LinearLayout>(R.id.tvVerTreino)?.setOnClickListener {
            startActivity(Intent(this, CustomWorkoutActivity::class.java))
        }

        findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            finish()
        }

        updateTimerDisplay()

        // Botão -1 min
        findViewById<LinearLayout>(R.id.btnMinusTime)?.setOnClickListener {
            timeRemainingSeconds = (timeRemainingSeconds - 60).coerceAtLeast(0)
            updateTimerDisplay()
            if (isTimerRunning) {
                startCountDown()
            }
        }

        // Botão +1 min
        findViewById<LinearLayout>(R.id.btnPlusTime)?.setOnClickListener {
            timeRemainingSeconds += 60
            updateTimerDisplay()
            if (isTimerRunning) {
                startCountDown()
            }
        }

        // Botão Iniciar / Pausar treino
        findViewById<LinearLayout>(R.id.btnStart)?.setOnClickListener {
            if (isTimerRunning) {
                pauseCountDown()
            } else {
                if (timeRemainingSeconds <= 0) {
                    timeRemainingSeconds = 45
                }
                startCountDown()
            }
        }

        // Botão Parar treino (Encerrar sessão)
        findViewById<LinearLayout>(R.id.btnStop)?.setOnClickListener {
            pauseCountDown()
            saveWorkoutSessionToFirebase()
        }

        setupBottomNavigation()
    }

    private fun startCountDown() {
        countDownTimer?.cancel()
        isTimerRunning = true

        countDownTimer = object : CountDownTimer(timeRemainingSeconds * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeRemainingSeconds = millisUntilFinished / 1000
                updateTimerDisplay()
            }

            override fun onFinish() {
                isTimerRunning = false
                timeRemainingSeconds = 0
                updateTimerDisplay()
                Toast.makeText(this@WorkoutInProgressActivity, "Tempo de descanso encerrado! 💪", Toast.LENGTH_SHORT).show()
            }
        }.start()
    }

    private fun pauseCountDown() {
        countDownTimer?.cancel()
        isTimerRunning = false
    }

    private fun updateTimerDisplay() {
        val minutes = timeRemainingSeconds / 60
        val seconds = timeRemainingSeconds % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        findViewById<TextView>(R.id.tvTime)?.text = timeString
    }

    private fun saveWorkoutSessionToFirebase() {
        Toast.makeText(this, "Salvando sessão de treino...", Toast.LENGTH_SHORT).show()

        val sessionId = UUID.randomUUID().toString()
        val session = WorkoutSession(
            id = sessionId,
            title = "Treino de Pernas",
            type = "Personalizado",
            exercisesCompletedCount = 6,
            caloriesKcal = 420,
            durationSeconds = 3000 // ~50 min
        )

        val batch = firestore.batch()

        // 1. Salvar na coleção de histórico do usuário
        val historyRef = firestore.collection("users")
            .document(userId)
            .collection("workout_sessions")
            .document(sessionId)
        batch.set(historyRef, session)

        // 2. Incrementar o contador 'completedWorkouts' e atualizar o 'updatedAt' no documento do usuário
        val userRef = firestore.collection("users").document(userId)
        batch.update(userRef, mapOf(
            "completedWorkouts" to com.google.firebase.firestore.FieldValue.increment(1),
            "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        ))

        batch.commit()
            .addOnSuccessListener {
                Toast.makeText(this, "Treino finalizado! Histórico e contador atualizados (+1).", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao salvar: ${e.message}", Toast.LENGTH_LONG).show()
                finish()
            }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav?.let { nav ->
            nav.selectedItemId = R.id.nav_workout
            nav.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> {
                        startActivity(Intent(this, StudentHomeActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_workout -> {
                        startActivity(Intent(this, StudentWorkoutHubActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_social -> {
                        startActivity(Intent(this, SocialActivity::class.java))
                        finish()
                        true
                    }
                    R.id.nav_profile -> {
                        startActivity(Intent(this, StudentProfileActivity::class.java))
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
