package com.KevinVicente.brainstormcards.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.KevinVicente.brainstormcards.R
import com.KevinVicente.brainstormcards.model.GameRecord
import com.KevinVicente.brainstormcards.model.Question
import com.KevinVicente.brainstormcards.util.Constants
import java.io.InputStreamReader

object DataManager {

    private lateinit var context: Context
    private val gson = Gson()

    // FIX: Caché en memoria para las preguntas. Se cargan una sola vez.
    private var _todasLasPreguntas: List<Question> = emptyList()

    fun initialize(appContext: Context) {
        context = appContext.applicationContext
        // Carga las preguntas desde el archivo JSON si la caché está vacía.
        if (_todasLasPreguntas.isEmpty()) {
            _todasLasPreguntas = cargarPreguntasDesdeRaw()
        }
    }

    private fun getPrefs() = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    // --- LÓGICA DE PREGUNTAS (SIMPLIFICADA) ---

    /**
     * Carga las preguntas directamente desde el archivo `res/raw/questions.json`.
     * Esta función se llama una sola vez al iniciar la app.
     */
    private fun cargarPreguntasDesdeRaw(): List<Question> {
        return try {
            val inputStream = context.resources.openRawResource(R.raw.questions)
            val reader = InputStreamReader(inputStream)
            val listType = object : TypeToken<List<Question>>() {}.type
            // Devora el JSON y lo convierte a una lista de objetos Question.
            gson.fromJson(reader, listType) ?: emptyList()
        } catch (e: Exception) {
            // Si hay un error, imprime el mensaje y devuelve una lista vacía para evitar crasheos.
            println("Error cargando preguntas desde JSON: ${e.message}")
            emptyList()
        }
    }

    /**
     * Devuelve la lista completa de preguntas que está en la caché de memoria.
     * La lista es estable y no cambia durante la ejecución de la app.
     */
    fun obtenerTodasLasPreguntas(): List<Question> {
        return _todasLasPreguntas
    }

    // --- LÓGICA DE PARTIDAS (SIN CAMBIOS) ---

    fun guardarPartida(record: GameRecord) {
        val partidasActuales = obtenerTodasLasPartidas().toMutableList()
        partidasActuales.add(record)
        val json = gson.toJson(partidasActuales)
        getPrefs().edit().putString(Constants.CLAVE_PARTIDAS, json).apply()
    }

    fun obtenerTodasLasPartidas(): List<GameRecord> {
        val json = getPrefs().getString(Constants.CLAVE_PARTIDAS, null)
        if (json == null) return emptyList()
        val listType = object : TypeToken<List<GameRecord>>() {}.type
        return gson.fromJson(json, listType)
    }

    fun obtenerEstadisticasFiltradas(nombre: String? = null, dificultad: String? = null): List<GameRecord> {
        return obtenerTodasLasPartidas().filter { record ->
            (nombre == null || record.nombre == nombre) &&
                    (dificultad == null || record.dificultad == dificultad)
        }
    }

    fun limpiarHistorialDePartidas() {
        getPrefs().edit().remove(Constants.CLAVE_PARTIDAS).apply()
    }

    // --- LÓGICA DE USUARIO Y CONFIGURACIÓN (SIN CAMBIOS) ---

    fun guardarUsuarioActual(nombre: String) {
        getPrefs().edit().putString(Constants.CLAVE_USUARIO, nombre).apply()
    }

    fun obtenerUsuarioActual(): String? {
        return getPrefs().getString(Constants.CLAVE_USUARIO, null)
    }

    fun limpiarUsuarioActual() {
        getPrefs().edit().remove(Constants.CLAVE_USUARIO).apply()
    }

    fun guardarConfiguracion(soundOn: Boolean) {
        getPrefs().edit()
            .putBoolean(Constants.KEY_SOUND_ON, soundOn)
            .apply()
    }

    fun leerConfiguracionBooleana(key: String, defaultValue: Boolean): Boolean {
        return getPrefs().getBoolean(key, defaultValue)
    }
}