package com.KevinVicente.brainstormcards.util

object Constants {
    // Nombre del archivo de preferencias compartidas donde se guarda todo.
    const val PREFS_NAME = "brainstorm_prefs"

    // Claves para guardar datos en las preferencias.
    const val CLAVE_PREGUNTAS = "lista_de_preguntas"
    const val CLAVE_PARTIDAS = "historial_de_partidas"
    const val CLAVE_USUARIO = "usuario_actual"
    const val KEY_SOUND_ON = "sonido_activado"

    // Lista de categorías disponibles en el juego.
    val CATEGORIAS = listOf(
        "Anime",
        "Peliculas",
        "Paises",
        "Musica"
        // Se pueden añadir más categorías aquí.
    )

    // Lista de dificultades disponibles. IMPORTANTE: deben coincidir con el JSON.
    val DIFICULTADES = listOf(
        "Facil",
        "Normal",
        "Dificil"
    )
}
