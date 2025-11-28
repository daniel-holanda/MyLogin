package com.example.mylogin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ReceitasActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var receitasList: MutableList<Receita>
    private lateinit var adapter: ReceitasAdapter
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receitas)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("receitas")

        // Inicializar views com tipos explícitos
        recyclerView = findViewById<RecyclerView>(R.id.recyclerViewReceitas)
        tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val btnAdd = findViewById<ImageButton>(R.id.btnAddReceita)

        receitasList = mutableListOf()
        adapter = ReceitasAdapter(receitasList)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Botão adicionar receita
        btnAdd.setOnClickListener {
            startActivity(Intent(this, CadastroReceitaActivity::class.java))
        }

        // Carregar receitas do Firebase
        carregarReceitas()

        // Adicionar receitas padrão se não houver nenhuma
        adicionarReceitasPadrao()
    }

    private fun carregarReceitas() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                receitasList.clear()

                for (receitaSnapshot in snapshot.children) {
                    val receita = receitaSnapshot.getValue(Receita::class.java)
                    receita?.let { receitasList.add(it) }
                }

                if (receitasList.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Tratar erro
            }
        })
    }

    private fun adicionarReceitasPadrao() {
        database.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists() || snapshot.childrenCount < 10L) {
                val receitasPadrao = listOf(
                    Receita("", "Salada de Quinoa", "Quinoa, tomate, pepino, cebola roxa, azeite, limão", "Cozinhe a quinoa. Misture com os vegetais picados. Tempere com azeite e limão.", "250", "15", "sistema"),
                    Receita("", "Frango Grelhado com Legumes", "Peito de frango, brócolis, cenoura, abobrinha, alho, temperos", "Grelhe o frango temperado. Cozinhe os legumes no vapor. Sirva junto.", "320", "25", "sistema"),
                    Receita("", "Omelete de Claras", "4 claras, espinafre, tomate, cebola, sal, pimenta", "Bata as claras. Adicione os vegetais picados. Frite em frigideira antiaderente.", "180", "10", "sistema"),
                    Receita("", "Sopa Detox", "Couve, abobrinha, chuchu, cebola, alho, gengibre", "Refogue alho e cebola. Adicione os vegetais e água. Cozinhe e bata no liquidificador.", "120", "20", "sistema"),
                    Receita("", "Wrap de Atum", "Atum em água, alface, tomate, cenoura ralada, wrap integral", "Escorra o atum. Monte o wrap com vegetais e atum. Enrole e sirva.", "280", "5", "sistema"),
                    Receita("", "Smoothie Verde", "Espinafre, banana, maçã, água de coco, gengibre", "Bata tudo no liquidificador até ficar homogêneo. Sirva gelado.", "150", "5", "sistema"),
                    Receita("", "Peixe Assado", "Filé de peixe branco, limão, ervas finas, azeite", "Tempere o peixe. Asse em forno médio por 20 minutos. Sirva com limão.", "200", "30", "sistema"),
                    Receita("", "Salada Caprese Light", "Tomate, mussarela de búfala light, manjericão, azeite", "Intercale fatias de tomate e queijo. Decore com manjericão e azeite.", "220", "5", "sistema"),
                    Receita("", "Berinjela Grelhada", "Berinjela, azeite, alho, salsinha, sal", "Corte a berinjela. Tempere e grelhe. Finalize com salsinha.", "90", "15", "sistema"),
                    Receita("", "Iogurte com Frutas", "Iogurte natural desnatado, morangos, granola, mel", "Monte em camadas: iogurte, frutas e granola. Finalize com mel.", "180", "5", "sistema")
                )

                receitasPadrao.forEach { receita ->
                    val key = database.push().key ?: return@forEach
                    receita.id = key
                    database.child(key).setValue(receita)
                }
            }
        }
    }
}