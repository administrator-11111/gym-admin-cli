package com.gymadmin.app.services

import com.gymadmin.app.core.Gestor
import com.gymadmin.app.modelos.Cliente
import com.gymadmin.app.modelos.DesglosePlan
import com.gymadmin.app.modelos.ResumenDashboard
import com.gymadmin.app.modelos.ResumenFinanciero
import com.gymadmin.app.modelos.Suscripcion

/**
 * Servicio centralizado de métricas operativas y financieras.
 *
 * Garantiza que tanto el Dashboard como la pantalla de Métricas Financieras utilicen
 * exactamente las mismas fuentes de datos reales (`Gestor`) y los mismos criterios de cálculo.
 */
class MetricsService {

    /**
     * Calcula los indicadores generales mostrados en el Dashboard a partir de los
     * clientes y administradores cargados en [Gestor].
     */
    fun obtenerResumenDashboard(): ResumenDashboard {
        val clientes = Gestor.obtenerListaClientes()
        val administradores = Gestor.obtenerAdministradores()

        val suscripcionesActivas = clientes.count { !it.esMoroso() }
        val suscripcionesInactivas = clientes.size - suscripcionesActivas

        val adminsActivos = administradores.count { it.estaActivo() }
        val adminsInactivos = administradores.size - adminsActivos

        return ResumenDashboard(
            totalUsuarios = clientes.size + administradores.size,
            totalClientes = clientes.size,
            totalAdministradores = administradores.size,
            usuariosActivos = suscripcionesActivas + adminsActivos,
            usuariosInactivos = suscripcionesInactivas + adminsInactivos,
            suscripcionesActivas = suscripcionesActivas,
            suscripcionesInactivas = suscripcionesInactivas,
            desglosePlanes = calcularDesglosePorPlan(clientes),
        )
    }

    /**
     * Calcula los indicadores financieros reutilizando [Gestor.obtenerMetricas].
     *
     * El proyecto no cuenta con un registro independiente de pagos (`pagos.csv`), por lo que
     * la recaudación acumulada y el ticket promedio se basan en el monto nominal de las
     * suscripciones registradas en `usuarios.csv`. Esta limitación queda explícita en [ResumenFinanciero].
     */
    fun obtenerResumenFinanciero(): ResumenFinanciero {
        val clientes = Gestor.obtenerListaClientes()
        val metricas = Gestor.obtenerMetricas()

        val total = metricas["total"] as? Int ?: clientes.size
        val alDia = metricas["activos"] as? Int ?: 0
        val morosos = metricas["morosos"] as? Int ?: 0
        val tasaMorosidad = metricas["tasaMorosidad"] as? Double ?: 0.0
        val recaudacion = metricas["ganancias"] as? Double ?: 0.0
        val ticketPromedio = metricas["ticketPromedio"] as? Double ?: 0.0

        val notaFuente = "Fuente de datos: data/usuarios.csv. El proyecto no incorpora un archivo " +
            "independiente de transacciones (pagos.csv), por lo que la recaudación total acumulada " +
            "y el ticket promedio reflejan la suma del costo nominal de las suscripciones registradas."

        return ResumenFinanciero(
            totalClientes = total,
            clientesAlDia = alDia,
            clientesMorosos = morosos,
            tasaMorosidad = tasaMorosidad,
            recaudacionAcumulada = recaudacion,
            ticketPromedio = ticketPromedio,
            tienePagosRegistradosSeparados = false,
            desglosePlanes = calcularDesglosePorPlan(clientes),
            notaFuenteDatos = notaFuente,
        )
    }

    private fun calcularDesglosePorPlan(clientes: List<Cliente>): List<DesglosePlan> {
        val ordenBase = Suscripcion.PLANES_VALIDOS
        val agrupados = clientes.groupBy { cliente ->
            runCatching { Suscripcion.normalizarTipoPlan(cliente.obtenerTipoPlan()) }
                .getOrElse { cliente.obtenerTipoPlan() }
        }

        val clavesOrdenadas = ordenBase.filter { agrupados.containsKey(it) } +
            agrupados.keys.filter { it !in ordenBase }

        return clavesOrdenadas.map { plan ->
            val lista = agrupados[plan].orEmpty()
            val morosos = lista.count { it.esMoroso() }
            DesglosePlan(
                tipoPlan = plan,
                cantidadClientes = lista.size,
                clientesAlDia = lista.size - morosos,
                clientesMorosos = morosos,
                montoNominal = lista.sumOf { it.obtenerCostoSuscripcion() },
            )
        }
    }
}
