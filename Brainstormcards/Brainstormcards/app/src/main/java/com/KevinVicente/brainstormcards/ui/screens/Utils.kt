package com.KevinVicente.brainstormcards.ui.screens

import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalView
import com.KevinVicente.brainstormcards.data.DataManager
import com.KevinVicente.brainstormcards.util.Constants

/**
 * Helper para reproducir un sonido de clic estándar de Android,
 * solo si la configuración de sonido ('KEY_SOUND_ON') está activa.
 */
@Composable
fun rememberSoundPlayer(): (Int) -> Unit {
    val view = LocalView.current

    // 💡 CORREGIDO: La comprobación del sonido se mueve dentro del lambda.
    // Esto asegura que se lee el valor más reciente de la configuración cada vez que se llama.
    return { soundConstant ->
        val isSoundOn = DataManager.leerConfiguracionBooleana(Constants.KEY_SOUND_ON, true)
        if (isSoundOn) {
            view.playSoundEffect(soundConstant)
        }
    }
}
