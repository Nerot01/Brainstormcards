package com.KevinVicente.brainstormcards.ui.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.KevinVicente.brainstormcards.data.DataManager
import com.KevinVicente.brainstormcards.model.GameRecord
import com.KevinVicente.brainstormcards.model.Question
import com.KevinVicente.brainstormcards.ui.screens.*
import com.KevinVicente.brainstormcards.ui.theme.BrainstromCardsTheme
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

// =========================================================
// 💡 FUNCIONES DE EXTENSIÓN PARA MANEJO SEGURO DE URLS
// =========================================================

fun String.urlEncode(): String {
    // Manejo de la excepción de codificación de forma segura
    return try {
        URLEncoder.encode(this, StandardCharsets.UTF_8.toString())
    } catch (e: Exception) {
        this // Retorna el string original si la codificación falla
    }
}

fun String.urlDecode(): String {
    return try {
        URLDecoder.decode(this, StandardCharsets.UTF_8.toString())
    } catch (e: Exception) {
        this // Retorna el string original si la decodificación falla
    }
}

// =========================================================
// DEFINICIÓN DE CLASES Y RUTAS
// =========================================================

object Routes {
    const val LOGIN = "login_screen"
    const val MENU = "menu_screen"
    const val USER_STATS = "user_stats_screen"
    const val GLOBAL_STATS = "global_stats_screen"
    const val SETTINGS = "settings_screen"
    const val CORRECT_ANSWER = "correct_answer_screen"
    const val INCORRECT_ANSWER = "incorrect_answer_screen" // 💡 RUTA NUEVA
    fun gameRoute(category: String, difficulty: String) = "game_screen/$category/$difficulty"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DataManager.initialize(applicationContext)
        setContent {
            BrainstromCardsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val startDestination = remember {
        if (DataManager.obtenerUsuarioActual() != null) Routes.MENU else Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // 1. LOGIN
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { username ->
                    DataManager.guardarUsuarioActual(username)
                    navController.navigate(Routes.MENU) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        // 2. MENÚ
        composable(Routes.MENU) {
            MenuScreen(
                onStartGame = { category, difficulty -> navController.navigate(Routes.gameRoute(category, difficulty)) },
                onViewGlobalStats = { navController.navigate(Routes.GLOBAL_STATS) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onViewUserStats = { navController.navigate(Routes.USER_STATS) },
                onLogout = {
                    DataManager.limpiarUsuarioActual()
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.MENU) { inclusive = true } }
                }
            )
        }

        // 3. JUEGO (GAME)
        composable(
            route = "game_screen/{category}/{difficulty}",
            arguments = listOf(navArgument("category") { defaultValue = "Peliculas" }, navArgument("difficulty") { defaultValue = "Facil" })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "Peliculas"
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "Facil"

            // FIX: Se crea la lista de 10 preguntas aleatorias aquí, de forma estable.
            val gameQuestions: List<Question> = remember(category, difficulty) {
                DataManager.obtenerTodasLasPreguntas()
                    .filter { it.categoria == category && it.dificultad == difficulty }
                    .shuffled()
                    .take(10)
            }

            GameScreen(
                preguntas = gameQuestions,
                categoria = category,
                dificultad = difficulty,

                onGameEnd = { finalScore ->
                    DataManager.guardarPartida(
                        GameRecord(
                            nombre = DataManager.obtenerUsuarioActual() ?: "Error",
                            puntaje = finalScore,
                            totalPreguntas = gameQuestions.size, // Usar el tamaño real de la lista
                            categoria = category,
                            dificultad = difficulty
                        )
                    )
                    navController.navigate(Routes.USER_STATS)
                },

                onCorrectAnswer = { datoCurioso, currentScore, totalQuestions, questionIndex ->
                    val encodedDato = datoCurioso.urlEncode()
                    navController.navigate("${Routes.CORRECT_ANSWER}?dato=$encodedDato&score=$currentScore&total=$totalQuestions&questionIndex=$questionIndex")
                },

                onIncorrectAnswer = { correctAnswer, currentScore, totalQuestions, questionIndex ->
                    val encodedAnswer = correctAnswer.urlEncode()
                    navController.navigate("${Routes.INCORRECT_ANSWER}?answer=$encodedAnswer&score=$currentScore&total=$totalQuestions&questionIndex=$questionIndex")
                },

                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        // 4. RESPUESTA CORRECTA
        composable(
            route = "${Routes.CORRECT_ANSWER}?dato={dato}&score={score}&total={total}&questionIndex={questionIndex}",
            arguments = listOf(
                navArgument("dato") { nullable = true },
                navArgument("score") { defaultValue = 0 },
                navArgument("total") { defaultValue = 10 },
                navArgument("questionIndex") { defaultValue = 0 }
            )
        ) { backStackEntry ->
            val datoCuriosoEncoded = backStackEntry.arguments?.getString("dato")
            val decodedDatoCurioso = datoCuriosoEncoded?.urlDecode() ?: "No se encontró un dato curioso."
            val currentScore = backStackEntry.arguments?.getInt("score") ?: 0
            val totalQuestions = backStackEntry.arguments?.getInt("total") ?: 10
            val questionIndex = backStackEntry.arguments?.getInt("questionIndex") ?: 0

            CorrectAnswerScreen(
                datoCurioso = decodedDatoCurioso,
                currentScore = currentScore,
                totalQuestions = totalQuestions,
                currentQuestionIndex = questionIndex,
                onContinue = { navController.popBackStack() }
            )
        }

        // 5. RESPUESTA INCORRECTA (NUEVA PANTALLA)
        composable(
            route = "${Routes.INCORRECT_ANSWER}?answer={answer}&score={score}&total={total}&questionIndex={questionIndex}",
            arguments = listOf(
                navArgument("answer") { nullable = true },
                navArgument("score") { defaultValue = 0 },
                navArgument("total") { defaultValue = 10 },
                navArgument("questionIndex") { defaultValue = 0 }
            )
        ) { backStackEntry ->
            val correctAnswerEncoded = backStackEntry.arguments?.getString("answer")
            val decodedCorrectAnswer = correctAnswerEncoded?.urlDecode() ?: "No disponible"
            val currentScore = backStackEntry.arguments?.getInt("score") ?: 0
            val totalQuestions = backStackEntry.arguments?.getInt("total") ?: 10
            val questionIndex = backStackEntry.arguments?.getInt("questionIndex") ?: 0

            IncorrectAnswerScreen(
                correctAnswer = decodedCorrectAnswer,
                currentScore = currentScore,
                totalQuestions = totalQuestions,
                currentQuestionIndex = questionIndex,
                onContinue = { navController.popBackStack() }
            )
        }

        // 6. ESTADÍSTICAS USUARIO (MI PROGRESO)
        composable(Routes.USER_STATS) {
            UserStatsScreen(
                onNavigateToMenu = { navController.navigate(Routes.MENU) { popUpTo(Routes.MENU) { inclusive = true } } },
                onViewTotalStats = { navController.navigate(Routes.GLOBAL_STATS) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onResetGame = { navController.navigate(Routes.MENU) { popUpTo(Routes.MENU) { inclusive = true } } },
            )
        }

        // 7. ESTADÍSTICAS GENERAL (PROGRESO TOTAL)
        composable(Routes.GLOBAL_STATS) {
            GlobalStatsScreen(
                onBackToMenu = { navController.navigate(Routes.MENU) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onResetData = { /* Lógica de DataManager para limpiar las partidas */ }
            )
        }

        // 8. CONFIGURACIÓN
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
