package com.gymadmin.app.modelos

/**
 * Desglose estadístico por tipo de plan de suscripción.
 */
data class DesglosePlan(
    val tipoPlan: String,
    val cantidadClientes: Int,
    val clientesAlDia: Int,
    val clientesMorosos: Int,
    val montoNominal: Double,
)

/**
 * Indicadores generales del gimnasio mostrados en el Dashboard.
 * Se calculan exclusivamente desde los registros reales cargados en memoria.
 */
data class ResumenDashboard(
    val totalUsuarios: Int,
    val totalClientes: Int,
    val totalAdministradores: Int,
    val usuariosActivos: Int,
    val usuariosInactivos: Int,
    val suscripcionesActivas: Int,
    val suscripcionesInactivas: Int,
    val desglosePlanes: List<DesglosePlan>,
)

/**
 * Indicadores financieros y de cartera de clientes del gimnasio.
 */
data class ResumenFinanciero(
    val totalClientes: Int,
    val clientesAlDia: Int,
    val clientesMorosos: Int,
    val tasaMorosidad: Double,
    val recaudacionAcumulada: Double,
    val ticketPromedio: Double,
    val tienePagosRegistradosSeparados: Boolean,
    val desglosePlanes: List<DesglosePlan>,
    val notaFuenteDatos: String,
)
