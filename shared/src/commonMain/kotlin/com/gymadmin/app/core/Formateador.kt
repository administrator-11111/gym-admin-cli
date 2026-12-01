package com.gymadmin.app.core

import com.gymadmin.app.plataforma.FechaHoraSistema
import kotlin.math.roundToLong

/**
 * Utilidades de formateo puras en Kotlin común (sin APIs JVM como `String.format`).
 */
object Formateador {

    fun formatearDosDigitos(valor: Int): String =
        if (valor in 0..9) "0$valor" else valor.toString()

    /**
     * Devuelve un par `(fecha, hora)` con formato `"dd/MM/yyyy"` y `"HH:mm:ss"`.
     */
    fun formatearFechaHora(fh: FechaHoraSistema): Pair<String, String> {
        val fecha = "${formatearDosDigitos(fh.dia)}/${formatearDosDigitos(fh.mes)}/${fh.anio}"
        val hora = "${formatearDosDigitos(fh.hora)}:${formatearDosDigitos(fh.minuto)}:${formatearDosDigitos(fh.segundo)}"
        return fecha to hora
    }

    /**
     * Devuelve la fecha y hora combinadas como `"dd/MM/yyyy HH:mm:ss"`.
     */
    fun formatearTimestampCompleto(fh: FechaHoraSistema): String {
        val (fecha, hora) = formatearFechaHora(fh)
        return "$fecha $hora"
    }

    /**
     * Formatea montos monetarios enteros/decimales con separador de miles por punto (ej. `$180.000`).
     */
    fun formatearMoneda(monto: Double): String {
        val negativo = monto < 0
        val entero = kotlin.math.abs(monto).roundToLong()
        val textoEntero = entero.toString()
        val agrupado = buildString {
            for (i in textoEntero.indices) {
                if (i > 0 && (textoEntero.length - i) % 3 == 0) {
                    append('.')
                }
                append(textoEntero[i])
            }
        }
        return if (negativo) "-$$agrupado" else "$$agrupado"
    }

    /**
     * Formatea un porcentaje con un decimal fijo (ej. `24.5%`).
     */
    fun formatearPorcentaje(valor: Double): String {
        val decimas = (valor * 10.0).roundToLong()
        val entero = decimas / 10
        val decimal = kotlin.math.abs(decimas % 10)
        return "$entero.$decimal%"
    }
}
