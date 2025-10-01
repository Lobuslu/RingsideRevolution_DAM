package com.example.ringsiderevolution

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase Application principal de Ringside Revolution
 * Configurada con Hilt para inyección de dependencias
 */
@HiltAndroidApp
class RingsideApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Inicializaciones adicionales si son necesarias (al final pues no, nos casuso problemas)
    }
}