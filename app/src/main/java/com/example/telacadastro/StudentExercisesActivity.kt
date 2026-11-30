package com.example.telacadastro

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.example.myapplication.DetalheExercicioActivity
import com.example.myapplication.R

class StudentExercisesActivity : AppCompatActivity() {

    private var selectedCategory = "Todos"
    private var searchQuery = ""

    private lateinit var categoryButtons: List<Button>
    private lateinit var exerciseCards: List<LinearLayout>
    private lateinit var exerciseRows: List<LinearLayout>

    // Dados fictícios dos 6 exercícios mapeados no XML
    private data class ExerciseItem(
        val id: Int,
        val cardId: Int,
        val rowId: Int,
        val name: String,
        val group: String,
        val series: String,
        val reps: String,
        val imageRes: Int,
        val treino: String
    )

    private val exercisesList = listOf(
        ExerciseItem(1, R.id.cardEx1, R.id.rowEx1, "Supino reto", "Peito", "4 séries", "10 a 12 repetições", R.drawable.supino_reto, "Treino A"),
        ExerciseItem(2, R.id.cardEx2, R.id.rowEx1, "Peck deck", "Peito", "4 séries", "10 a 12 repetições", R.drawable.supino_reto, "Treino A"),
        ExerciseItem(3, R.id.cardEx3, R.id.rowEx2, "Puxada alta", "Costas", "4 séries", "10 a 12 repetições", R.drawable.remada_baixa, "Treino A"),
        ExerciseItem(4, R.id.cardEx4, R.id.rowEx2, "Remada baixa", "Costas", "4 séries", "10 a 12 repetições", R.drawable.remada_baixa, "Treino A"),
        ExerciseItem(5, R.id.cardEx5, R.id.rowEx3, "Leg press", "Pernas", "4 séries", "12 a 15 repetições", R.drawable.leg_press, "Treino B"),
        ExerciseItem(6, R.id.cardEx6, R.id.rowEx3, "Cadeira extensora", "Pernas", "3 séries", "12 a 15 repetições", R.drawable.cadeira_extensora, "Treino B")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_exercises)

        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        initCategoryButtons()
        initExerciseCards()

        val edtSearch = findViewById<EditText>(R.id.edtSearchExercise)
        edtSearch?.addTextChangedListener { text ->
            searchQuery = text?.toString()?.trim().orEmpty()
            applyFilters()
        }

        setupBottomNavigation()
    }

    private fun initCategoryButtons() {
        val btnTodos = findViewById<Button>(R.id.btnCategoryTodos)
        val btnPeito = findViewById<Button>(R.id.btnCategoryPeito)
        val btnCostas = findViewById<Button>(R.id.btnCategoryCostas)
        val btnPernas = findViewById<Button>(R.id.btnCategoryPernas)
        val btnOmbros = findViewById<Button>(R.id.btnCategoryOmbros)
        val btnBracos = findViewById<Button>(R.id.btnCategoryBracos)
        val btnCore = findViewById<Button>(R.id.btnCategoryCore)

        categoryButtons = listOfNotNull(btnTodos, btnPeito, btnCostas, btnPernas, btnOmbros, btnBracos, btnCore)

        categoryButtons.forEach { button ->
            button.setOnClickListener {
                selectedCategory = button.text.toString()
                updateCategoryButtonsUI()
                applyFilters()
            }
        }
    }

    private fun updateCategoryButtonsUI() {
        categoryButtons.forEach { button ->
            val isSelected = button.text.toString().equals(selectedCategory, ignoreCase = true)
            if (isSelected) {
                button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE))
                button.setTextColor(Color.parseColor("#007BFF"))
                button.setTypeface(null, android.graphics.Typeface.BOLD)
            } else {
                button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.TRANSPARENT))
                button.setTextColor(Color.WHITE)
                button.setTypeface(null, android.graphics.Typeface.NORMAL)
            }
        }
    }

    private fun initExerciseCards() {
        exerciseCards = exercisesList.mapNotNull { findViewById<LinearLayout>(it.cardId) }
        exerciseRows = listOfNotNull(
            findViewById(R.id.rowEx1),
            findViewById(R.id.rowEx2),
            findViewById(R.id.rowEx3)
        )

        exercisesList.forEach { item ->
            findViewById<LinearLayout>(item.cardId)?.setOnClickListener {
                val intent = Intent(this, DetalheExercicioActivity::class.java).apply {
                    putExtra("numero", item.id)
                    putExtra("nome", item.name)
                    putExtra("grupo", item.group)
                    putExtra("series", item.series)
                    putExtra("repeticoes", item.reps)
                    putExtra("imagem", item.imageRes)
                    putExtra("treino", item.treino)
                    putExtra("instrucao", "Realize o exercício com atenção à postura e à execução correta.")
                }
                startActivity(intent)
            }
        }
    }

    private fun applyFilters() {
        exercisesList.forEach { item ->
            val matchesCategory = selectedCategory.equals("Todos", ignoreCase = true) ||
                    item.group.equals(selectedCategory, ignoreCase = true)

            val matchesSearch = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.group.contains(searchQuery, ignoreCase = true)

            val isVisible = matchesCategory && matchesSearch
            findViewById<LinearLayout>(item.cardId)?.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        // Esconder a linha inteira se ambos os dois cards da linha estiverem invisíveis
        hideEmptyRow(R.id.rowEx1, R.id.cardEx1, R.id.cardEx2)
        hideEmptyRow(R.id.rowEx2, R.id.cardEx3, R.id.cardEx4)
        hideEmptyRow(R.id.rowEx3, R.id.cardEx5, R.id.cardEx6)
    }

    private fun hideEmptyRow(rowId: Int, card1Id: Int, card2Id: Int) {
        val row = findViewById<LinearLayout>(rowId)
        val card1 = findViewById<LinearLayout>(card1Id)
        val card2 = findViewById<LinearLayout>(card2Id)

        val card1Visible = card1?.visibility == View.VISIBLE
        val card2Visible = card2?.visibility == View.VISIBLE

        row?.visibility = if (card1Visible || card2Visible) View.VISIBLE else View.GONE
    }

    private fun setupBottomNavigation() {
        findViewById<LinearLayout>(R.id.navInicio)?.setOnClickListener {
            startActivity(Intent(this, InstructorHomeActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navTreinos)?.setOnClickListener {
            // Already here
        }
        findViewById<LinearLayout>(R.id.navSocial)?.setOnClickListener {
            startActivity(Intent(this, com.example.telasocialepublicacao.SocialActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.navPerfil)?.setOnClickListener {
            Toast.makeText(this, "Perfil", Toast.LENGTH_SHORT).show()
        }
    }
}
