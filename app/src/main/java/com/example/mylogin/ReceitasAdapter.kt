package com.example.mylogin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReceitasAdapter(private val receitas: List<Receita>) :
    RecyclerView.Adapter<ReceitasAdapter.ReceitaViewHolder>() {

    class ReceitaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNome: TextView = view.findViewById(R.id.tvNomeReceita)
        val tvCalorias: TextView = view.findViewById(R.id.tvCalorias)
        val tvTempo: TextView = view.findViewById(R.id.tvTempo)
        val tvIngredientes: TextView = view.findViewById(R.id.tvIngredientes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReceitaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receita, parent, false)
        return ReceitaViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReceitaViewHolder, position: Int) {
        val receita = receitas[position]
        holder.tvNome.text = receita.nome
        holder.tvCalorias.text = "🔥 ${receita.calorias} kcal"
        holder.tvTempo.text = "⏱️ ${receita.tempoPreparo} min"
        holder.tvIngredientes.text = "Ingredientes: ${receita.ingredientes}"
    }

    override fun getItemCount() = receitas.size
}