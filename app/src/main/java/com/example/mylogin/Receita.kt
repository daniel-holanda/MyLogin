package com.example.mylogin

data class Receita(
    var id: String = "",
    var nome: String = "",
    var ingredientes: String = "",
    var modoPreparo: String = "",
    var calorias: String = "",
    var tempoPreparo: String = "",
    var userId: String = ""
) {
    // Construtor vazio necessário para Firebase
    constructor() : this("", "", "", "", "", "", "")
}