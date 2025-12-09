package com.KevinVicente.brainstormcards.model

import com.google.gson.annotations.SerializedName

data class Question(
    @SerializedName("id")
    val id: Int,
    @SerializedName("texto_pregunta")
    val pregunta: String,
    @SerializedName("respuesta_correcta")
    val respuestaCorrecta: String,
    @SerializedName("opciones")
    val opciones: List<String>,
    @SerializedName("categoria")
    val categoria: String,
    @SerializedName("dificultad")
    val dificultad: String,
    @SerializedName("dato_curioso")
    val datoCurioso: String
)