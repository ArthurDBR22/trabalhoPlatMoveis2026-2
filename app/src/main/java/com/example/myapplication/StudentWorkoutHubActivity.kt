package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.telacadastro.StudentExercisesActivity
import com.example.telasocialepublicacao.SocialActivity

class StudentWorkoutHubActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_workout_hub)

        // Header Buttons
        findViewById<ImageButton>(R.id.btnNotificacaoHeader)?.setOnClickListener {
            startActivity(Intent(this, NotificacoesActivity::class.java))
        }

        findViewById<ImageButton>(R.id.btnConfiguracoesHeader)?.setOnClickListener {
            startActivity(Intent(this, ConfiguracoesActivity::class.java))
        }

        // 5 Workout Hub Cards & Buttons
        val openStudentExercises = { startActivity(Intent(this, StudentExercisesActivity::class.java)) }
        val openAcademyExercises = { startActivity(Intent(this, ExerciciosActivity::class.java)) }
        val openCustomWorkout = { startActivity(Intent(this, CustomWorkoutActivity::class.java)) }
        val openTimerWorkout = { startActivity(Intent(this, WorkoutInProgressActivity::class.java)) }
        val openHistory = { startActivity(Intent(this, HistoryActivity::class.java)) }

        // Card 1: Exercícios (Ver exercícios) -> Meus Exercícios
        findViewById<CardView>(R.id.cardExercicios)?.setOnClickListener { openAcademyExercises() }
        findViewById<Button>(R.id.btnVerExercicios)?.setOnClickListener { openAcademyExercises() }

        // Card 2: Exercícios disponíveis na academia (Acessar exercícios) -> Exercícios Disponíveis
        findViewById<CardView>(R.id.cardExerciciosAcademia)?.setOnClickListener { openStudentExercises() }
        findViewById<Button>(R.id.btnAcessarExercicios)?.setOnClickListener { openStudentExercises() }

        // Card 3: Treino personalizado (Criar meu treino)
        findViewById<CardView>(R.id.cardTreinoPersonalizado)?.setOnClickListener { openCustomWorkout() }
        findViewById<Button>(R.id.btnCriarMeuTreino)?.setOnClickListener { openCustomWorkout() }

        // Card 4: Cronômetro (Ver cronômetro)
        findViewById<CardView>(R.id.cardCronometro)?.setOnClickListener { openTimerWorkout() }
        findViewById<Button>(R.id.btnVerCronometro)?.setOnClickListener { openTimerWorkout() }

        // Card 5: Histórico de treinos (Ver histórico)
        findViewById<CardView>(R.id.cardHistorico)?.setOnClickListener { openHistory() }
        findViewById<Button>(R.id.btnVerHistorico)?.setOnClickListener { openHistory() }

        // Bottom Navigation Bar
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        findViewById<LinearLayout>(R.id.navInicio)?.setOnClickListener {
            startActivity(Intent(this, StudentHomeActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navTreinos)?.setOnClickListener {
            // Already here in Workout Hub
        }

        findViewById<LinearLayout>(R.id.navSocial)?.setOnClickListener {
            startActivity(Intent(this, SocialActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.navPerfil)?.setOnClickListener {
            startActivity(Intent(this, StudentProfileActivity::class.java))
            finish()
        }
    }
}
