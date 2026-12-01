package com.gymadmin.app

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.gymadmin.app.ui.GymAdminApp
import java.awt.Dimension

/**
 * Punto de entrada de la aplicación de escritorio.
 * Delega toda la lógica de negocio y la interfaz gráfica al módulo multiplataforma `:shared`.
 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "GymAdmin — Panel Administrativo",
        state = rememberWindowState(width = 1280.dp, height = 800.dp),
    ) {
        window.minimumSize = Dimension(980, 640)
        GymAdminApp()
    }
}
