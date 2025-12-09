package com.KevinVicente.brainstormcards.model

import com.google.gson.annotations.SerializedName

data class GameRecord(
    @SerializedName("nombre_usuario")
    val nombre: String,

    @SerializedName("aciertos")
    val puntaje: Int,

    @SerializedName("total_preguntas")
    val totalPreguntas: Int,

    @SerializedName("categoria_partida")
    val categoria: String,

    @SerializedName("dificultad_partida")
    val dificultad: String,

    @SerializedName("fecha_jugada")
    val timestamp: Long = System.currentTimeMillis()
)