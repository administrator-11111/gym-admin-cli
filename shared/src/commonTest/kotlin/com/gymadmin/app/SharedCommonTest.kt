package com.gymadmin.app

import com.gymadmin.app.core.Formateador
import com.gymadmin.app.core.ValidadorDatos
import com.gymadmin.app.modelos.Administrador
import com.gymadmin.app.modelos.Cliente
import com.gymadmin.app.modelos.Fecha
import com.gymadmin.app.modelos.RegistroLog
import com.gymadmin.app.modelos.Suscripcion
import com.gymadmin.app.modelos.TipoAccionLog
import com.gymadmin.app.plataforma.FechaHoraSistema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun validadorRechazaNombresYCostosInvalidos() {
        assertTrue(ValidadorDatos.validarNombreCliente("").isFailure)
        assertTrue(ValidadorDatos.validarNombreCliente("AB").isFailure)
        assertEquals("Juan Pérez", ValidadorDatos.validarNombreCliente("  Juan Pérez  ").getOrThrow())

        assertTrue(ValidadorDatos.validarCosto("-500").isFailure)
        assertTrue(ValidadorDatos.validarCosto("abc").isFailure)
        assertEquals(25000.0, ValidadorDatos.validarCosto("25000").getOrThrow())

        assertTrue(ValidadorDatos.validarTipoPlan("mensual").isSuccess)
        assertEquals("Trimestral", ValidadorDatos.validarTipoPlan("  trimestral ").getOrThrow())
        assertTrue(ValidadorDatos.validarTipoPlan("Semanal").isFailure)
    }

    @Test
    fun validadorCompruebaCoherenciaDeRangoDeFechas() {
        val invalido = ValidadorDatos.validarRangoFechas("15/10/2027", "10/10/2027")
        assertTrue(invalido.isFailure)

        val valido = ValidadorDatos.validarRangoFechas("01/10/2027", "01/11/2027")
        assertTrue(valido.isSuccess)
    }

    @Test
    fun parsearCamposCsvRespetaComillas() {
        val campos = ValidadorDatos.parsearCamposCsv("12,\"Pérez, Juan\",Mensual,25000.0,01/10/2027,01/11/2027")
        assertEquals(6, campos.size)
        assertEquals("Pérez, Juan", campos[1])
        assertEquals("Mensual", campos[2])
    }

    @Test
    fun formateadorGeneraMonedaPorcentajeYHoraCorrectamente() {
        assertEquals("$180.000", Formateador.formatearMoneda(180000.0))
        assertEquals("$0", Formateador.formatearMoneda(0.0))
        assertEquals("24.5%", Formateador.formatearPorcentaje(24.5))

        val (fecha, hora) = Formateador.formatearFechaHora(FechaHoraSistema(5, 3, 2026, 9, 4, 7))
        assertEquals("05/03/2026", fecha)
        assertEquals("09:04:07", hora)
    }

    @Test
    fun suscripcionCalculaVencimientoSinMutarFechaInicio() {
        val inicio = Fecha(15, 1, 2027)
        val fin = Suscripcion.calcularFechaFinDesde(inicio, "Trimestral")
        assertEquals("15/1/2027", inicio.toString())
        assertEquals("15/4/2027", fin.toString())
    }

    @Test
    fun clienteActualizaDatosYConservaId() {
        val original = Cliente(
            id = 7,
            nombreCompleto = "Antonia Lagos",
            suscripcionActual = Suscripcion("Mensual", 25000.0, Fecha(1, 1, 2027), Fecha(1, 2, 2027)),
        )
        val actualizado = original.conDatosActualizados(
            nuevoNombre = "Antonia Lagos Vidal",
            nuevaSuscripcion = Suscripcion("Anual", 190000.0, Fecha(1, 1, 2027), Fecha(1, 1, 2028)),
        )
        assertEquals(7, actualizado.id)
        assertEquals("Antonia Lagos Vidal", actualizado.nombreCompleto)
        assertEquals("Anual", actualizado.obtenerTipoPlan())
    }

    @Test
    fun administradorYRegistroLogSerializanSinExponerClaveEnLogs() {
        val admin = Administrador(1, "Lucas Sierra", "lucas", "secreto")
        assertTrue(admin.validarCredenciales("lucas", "secreto"))
        assertFalse(admin.validarCredenciales("lucas", "incorrecta"))

        val log = RegistroLog("01/12/2026", "10:15:30", TipoAccionLog.LOGIN_FALLIDO, "lucas", "Intento fallido 1 de 3")
        assertFalse(log.toCsvRow().contains("secreto"))
        assertTrue(log.resumenDatos().contains("Intento fallido"))
    }
}
