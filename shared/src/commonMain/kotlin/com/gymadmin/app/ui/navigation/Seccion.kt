package com.gymadmin.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.People
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Secciones principales del panel administrativo luego de autenticar al administrador.
 */
enum class Seccion(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
) {
    DASHBOARD(
        titulo = "Dashboard",
        descripcion = "Indicadores generales del gimnasio en tiempo real",
        icono = Icons.Rounded.Dashboard,
    ),
    CLIENTES(
        titulo = "Clientes",
        descripcion = "Gestión integral de socios, búsqueda y suscripciones",
        icono = Icons.Rounded.People,
    ),
    ADMINISTRADORES(
        titulo = "Administradores",
        descripcion = "Personal autorizado con acceso al sistema",
        icono = Icons.Rounded.AdminPanelSettings,
    ),
    LOGS(
        titulo = "Logs",
        descripcion = "Registro de auditoría de eventos administrativos",
        icono = Icons.Rounded.History,
    ),
    METRICAS(
        titulo = "Métricas",
        descripcion = "Indicadores financieros, morosidad y desglose por plan",
        icono = Icons.Rounded.BarChart,
    ),
}
