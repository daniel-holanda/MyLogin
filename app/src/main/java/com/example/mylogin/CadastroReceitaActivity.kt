package com.example.mylogin

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class CadastroReceitaActivity : AppCompatActivity() {

    private lateinit var etNome: TextInputEditText
    private lateinit var etIngredientes: TextInputEditText
    private lateinit var etModoPreparo: TextInputEditText
    private lateinit var etCalorias: TextInputEditText
    private lateinit var etTempoPreparo: TextInputEditText
    private lateinit var btnSalvar: Button
    private lateinit var btnCancelar: Button

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_receita)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("receitas")

        etNome = findViewById(R.id.etNome)
        etIngredientes = findViewById(R.id.etIngredientes)
        etModoPreparo = findViewById(R.id.etModoPreparo)
        etCalorias = findViewById(R.id.etCalorias)
        etTempoPreparo = findViewById(R.id.etTempoPreparo)
        btnSalvar = findViewById(R.id.btnSalvar)
        btnCancelar = findViewById(R.id.btnCancelar)

        btnSalvar.setOnClickListener {
            salvarReceita()
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun salvarReceita() {
        val nome = etNome.text.toString().trim()
        val ingredientes = etIngredientes.text.toString().trim()
        val modoPreparo = etModoPreparo.text.toString().trim()
        val calorias = etCalorias.text.toString().trim()
        val tempoPreparo = etTempoPreparo.text.toString().trim()

        if (nome.isEmpty()) {
            etNome.error = "Nome obrigatório"
            etNome.requestFocus()
            return
        }

        if (ingredientes.isEmpty()) {
            etIngredientes.error = "Ingredientes obrigatórios"
            etIngredientes.requestFocus()
            return
        }

        if (modoPreparo.isEmpty()) {
            etModoPreparo.error = "Modo de preparo obrigatório"
            etModoPreparo.requestFocus()
            return
        }

        if (calorias.isEmpty()) {
            etCalorias.error = "Calorias obrigatórias"
            etCalorias.requestFocus()
            return
        }

        if (tempoPreparo.isEmpty()) {
            etTempoPreparo.error = "Tempo obrigatório"
            etTempoPreparo.requestFocus()
            return
        }

        val receitaId = database.push().key ?: return
        val userId = auth.currentUser?.uid ?: "anonimo"

        val receita = Receita(
            id = receitaId,
            nome = nome,
            ingredientes = ingredientes,
            modoPreparo = modoPreparo,
            calorias = calorias,
            tempoPreparo = tempoPreparo,
            userId = userId
        )

        database.child(receitaId).setValue(receita)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Receita salva!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Erro: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}