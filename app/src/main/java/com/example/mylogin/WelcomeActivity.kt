package com.example.mylogin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

class WelcomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_screen)

        auth = FirebaseAuth.getInstance()

        // Pegar informações do usuário
        val user = auth.currentUser
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val tvUserEmail = findViewById<TextView>(R.id.tvUserEmail)
        val btnContinue = findViewById<Button>(R.id.btnContinue)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Mostrar nome e email do usuário
        val firstName = user?.displayName?.split(" ")?.firstOrNull() ?: "Usuário"
        tvWelcome.text = "Olá, $firstName! 👋"
        tvUserEmail.text = user?.email

        // Botão Continuar - NAVEGA PARA RECEITAS
        btnContinue.setOnClickListener {
            startActivity(Intent(this, ReceitasActivity::class.java))
        }

        // Botão de logout
        btnLogout.setOnClickListener {
            // Fazer logout do Firebase
            auth.signOut()

            // Fazer logout do Google
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
            val googleSignInClient = GoogleSignIn.getClient(this, gso)
            googleSignInClient.signOut().addOnCompleteListener {
                Toast.makeText(this, "Logout realizado com sucesso!", Toast.LENGTH_SHORT).show()
                // Voltar para tela de login
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }
}