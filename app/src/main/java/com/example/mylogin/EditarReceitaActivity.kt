package com.example.mylogin

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class EditarReceitaActivity : AppCompatActivity() {

    private lateinit var etNome: TextInputEditText
    private lateinit var etIngredientes: TextInputEditText
    private lateinit var etModoPreparo: TextInputEditText
    private lateinit var etCalorias: TextInputEditText
    private lateinit var etTempoPreparo: TextInputEditText
    private lateinit var btnSalvar: Button
    private lateinit var btnCancelar: Button

    private lateinit var database: DatabaseReference
    private var receitaId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_receita)

        database = FirebaseDatabase.getInstance().reference.child("receitas")

        etNome = findViewById(R.id.etNome)
        etIngredientes = findViewById(R.id.etIngredientes)
        etModoPreparo = findViewById(R.id.etModoPreparo)
        etCalorias = findViewById(R.id.etCalorias)
        etTempoPreparo = findViewById(R.id.etTempoPreparo)
        btnSalvar = findViewById(R.id.btnSalvar)
        btnCancelar = findViewById(R.id.btnCancelar)

        // Pegar dados da receita
        receitaId = intent.getStringExtra("RECEITA_ID") ?: ""
        val nome = intent.getStringExtra("RECEITA_NOME") ?: ""
        val ingredientes = intent.getStringExtra("RECEITA_INGREDIENTES") ?: ""
        val modoPreparo = intent.getStringExtra("RECEITA_MODO") ?: ""
        val calorias = intent.getStringExtra("RECEITA_CALORIAS") ?: ""
        val tempo = intent.getStringExtra("RECEITA_TEMPO") ?: ""

        // Preencher campos
        etNome.setText(nome)
        etIngredientes.setText(ingredientes)
        etModoPreparo.setText(modoPreparo)
        etCalorias.setText(calorias)
        etTempoPreparo.setText(tempo)

        btnSalvar.text = "Atualizar Receita"

        btnSalvar.setOnClickListener {
            atualizarReceita()
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun atualizarReceita() {
        val nome = etNome.text.toString().trim()
        val ingredientes = etIngredientes.text.toString().trim()
        val modoPreparo = etModoPreparo.text.toString().trim()
        val calorias = etCalorias.text.toString().trim()
        val tempoPreparo = etTempoPreparo.text.toString().trim()

        if (nome.isEmpty() || ingredientes.isEmpty() || modoPreparo.isEmpty() ||
            calorias.isEmpty() || tempoPreparo.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show()
            return
        }

        val receitaAtualizada = mapOf(
            "nome" to nome,
            "ingredientes" to ingredientes,
            "modoPreparo" to modoPreparo,
            "calorias" to calorias,
            "tempoPreparo" to tempoPreparo
        )

        database.child(receitaId).updateChildren(receitaAtualizada)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Receita atualizada!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Erro: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}