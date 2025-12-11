package com.example.mylogin

import android.content.Intent
import android.widget.FrameLayout
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ReceitasActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private val receitasList = mutableListOf<Receita>()
    private lateinit var adapter: ReceitasAdapter
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receitas)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("receitas")

        // Inicializar views
        recyclerView = findViewById(R.id.recyclerViewReceitas)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)

        // Configurar RecyclerView
        adapter = ReceitasAdapter(receitasList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Bottom Navigation Buttons
        val btnHome = findViewById<LinearLayout>(R.id.btnHome)
        val btnAddReceita = findViewById<FrameLayout>(R.id.btnAddReceita)
        val btnSettings = findViewById<LinearLayout>(R.id.btnSettings)

        // Botão Home já está ativo (estamos na tela de receitas/home)
        btnHome.setOnClickListener {
            // Já estamos aqui, não faz nada ou recarrega
            carregarReceitas()
        }

        // Botão Adicionar Receita
        btnAddReceita.setOnClickListener {
            startActivity(Intent(this, CadastroReceitaActivity::class.java))
        }

        // Botão Configurações/Sair
        btnSettings.setOnClickListener {
            mostrarDialogSair()
        }

        carregarReceitas()
        adicionarReceitasPadrao()
    }

    override fun onResume() {
        super.onResume()
        // Recarregar receitas quando voltar para esta tela
        carregarReceitas()
    }

    private fun mostrarDialogSair() {
        AlertDialog.Builder(this)
            .setTitle("Sair do App")
            .setMessage("Deseja fazer logout e sair do aplicativo?")
            .setPositiveButton("Logout") { dialog, _ ->
                fazerLogout()
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun fazerLogout() {
        // Logout do Firebase
        auth.signOut()

        // Logout do Google
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        val googleSignInClient = GoogleSignIn.getClient(this, gso)
        googleSignInClient.signOut().addOnCompleteListener {
            Toast.makeText(this, "Logout realizado com sucesso!", Toast.LENGTH_SHORT).show()

            // Voltar para tela de login
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun carregarReceitas() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                receitasList.clear()

                for (receitaSnapshot in snapshot.children) {
                    val receita = receitaSnapshot.getValue(Receita::class.java)
                    if (receita != null) {
                        receitasList.add(receita)
                    }
                }

                // Mostrar/ocultar empty state
                if (receitasList.isEmpty()) {
                    emptyStateLayout.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyStateLayout.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@ReceitasActivity,
                    "Erro ao carregar receitas: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun adicionarReceitasPadrao() {
        database.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists() || snapshot.childrenCount < 10L) {
                val receitasPadrao = listOf(
                    Receita("", "Salada de Quinoa", "Quinoa, tomate, pepino, cebola roxa, azeite, limão", "Cozinhe a quinoa. Misture com os vegetais picados. Tempere com azeite e limão.", "250", "15", "sistema"),
                    Receita("", "Frango Grelhado", "Peito de frango, brócolis, cenoura, abobrinha", "Grelhe o frango. Cozinhe os legumes no vapor.", "320", "25", "sistema"),
                    Receita("", "Omelete de Claras", "4 claras, espinafre, tomate, cebola", "Bata as claras. Adicione vegetais. Frite.", "180", "10", "sistema"),
                    Receita("", "Sopa Detox", "Couve, abobrinha, chuchu, cebola, alho", "Refogue e cozinhe. Bata no liquidificador.", "120", "20", "sistema"),
                    Receita("", "Wrap de Atum", "Atum, alface, tomate, cenoura, wrap", "Monte o wrap com vegetais e atum.", "280", "5", "sistema"),
                    Receita("", "Smoothie Verde", "Espinafre, banana, maçã, água de coco", "Bata tudo no liquidificador.", "150", "5", "sistema"),
                    Receita("", "Peixe Assado", "Filé de peixe, limão, ervas, azeite", "Tempere e asse por 20 minutos.", "200", "30", "sistema"),
                    Receita("", "Salada Caprese", "Tomate, mussarela light, manjericão", "Intercale tomate e queijo.", "220", "5", "sistema"),
                    Receita("", "Berinjela Grelhada", "Berinjela, azeite, alho, salsinha", "Corte, tempere e grelhe.", "90", "15", "sistema"),
                    Receita("", "Iogurte com Frutas", "Iogurte, morangos, granola, mel", "Monte em camadas.", "180", "5", "sistema")
                )

                for (receita in receitasPadrao) {
                    val key = database.push().key
                    if (key != null) {
                        receita.id = key
                        database.child(key).setValue(receita)
                    }
                }
            }
        }
    }
}
