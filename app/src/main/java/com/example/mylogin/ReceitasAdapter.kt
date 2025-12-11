package com.example.mylogin

import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

class ReceitasAdapter(
    private val receitas: MutableList<Receita>
) : RecyclerView.Adapter<ReceitasAdapter.ReceitaViewHolder>() {

    class ReceitaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNome: TextView = view.findViewById(R.id.tvNomeReceita)
        val tvCalorias: TextView = view.findViewById(R.id.tvCalorias)
        val tvTempo: TextView = view.findViewById(R.id.tvTempo)
        val tvIngredientes: TextView = view.findViewById(R.id.tvIngredientes)
        val ivRecipeImage: ImageView = view.findViewById(R.id.ivRecipeImage)
        val btnEditar: ImageButton = view.findViewById(R.id.btnEditar)
        val btnDeletar: ImageButton = view.findViewById(R.id.btnDeletar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReceitaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receita, parent, false)
        return ReceitaViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReceitaViewHolder, position: Int) {
        val receita = receitas[position]

        holder.tvNome.text = receita.nome
        holder.tvCalorias.text = "${receita.calorias} kcal"
        holder.tvTempo.text = "${receita.tempoPreparo} min"
        holder.tvIngredientes.text = "Ingredientes: ${receita.ingredientes}"

        // TODO: Se você tiver URLs de imagens, pode usar Glide ou Picasso aqui
        // Por enquanto, usamos a imagem padrão

        holder.btnEditar.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditarReceitaActivity::class.java).apply {
                putExtra("RECEITA_ID", receita.id)
                putExtra("RECEITA_NOME", receita.nome)
                putExtra("RECEITA_INGREDIENTES", receita.ingredientes)
                putExtra("RECEITA_MODO", receita.modoPreparo)
                putExtra("RECEITA_CALORIAS", receita.calorias)
                putExtra("RECEITA_TEMPO", receita.tempoPreparo)
            }
            context.startActivity(intent)
        }

        holder.btnDeletar.setOnClickListener {
            mostrarDialogDeletar(holder, receita, position)
        }

        // Click no card inteiro para ver detalhes (opcional)
        holder.itemView.setOnClickListener {
            // Pode abrir uma tela de detalhes da receita aqui
            Toast.makeText(
                holder.itemView.context,
                "Clicou em: ${receita.nome}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount() = receitas.size

    private fun mostrarDialogDeletar(
        holder: ReceitaViewHolder,
        receita: Receita,
        position: Int
    ) {
        AlertDialog.Builder(holder.itemView.context)
            .setTitle("Deletar Receita")
            .setMessage("Tem certeza que deseja deletar '${receita.nome}'?")
            .setPositiveButton("Deletar") { dialog, _ ->
                deletarReceita(holder, receita, position)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deletarReceita(
        holder: ReceitaViewHolder,
        receita: Receita,
        position: Int
    ) {
        val database = FirebaseDatabase.getInstance().reference
            .child("receitas")
            .child(receita.id)

        database.removeValue()
            .addOnSuccessListener {
                receitas.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, receitas.size)

                Toast.makeText(
                    holder.itemView.context,
                    "✅ Receita deletada com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    holder.itemView.context,
                    "❌ Erro ao deletar: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
