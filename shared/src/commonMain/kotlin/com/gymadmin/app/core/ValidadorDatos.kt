package com.gymadmin.app.core

import com.gymadmin.app.modelos.Fecha
import com.gymadmin.app.modelos.Suscripcion

/**
 * Validaciones centralizadas del dominio y análisis de líneas CSV en código común KMP.
 */
object ValidadorDatos {

    /**
     * Valida y normaliza el nombre completo de un cliente.
     */
    fun validarNombreCliente(nombre: String): Result<String> {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre completo es obligatorio."))
        }
        if (limpio.length < 3) {
            return Result.failure(IllegalArgumentException("El nombre debe tener al menos 3 caracteres."))
        }
        return Result.success(limpio)
    }

    /**
     * Valida que el tipo de plan pertenezca al catálogo oficial (`Mensual`, `Trimestral`, `Anual`).
     */
    fun validarTipoPlan(tipoPlan: String): Result<String> {
        return runCatching { Suscripcion.normalizarTipoPlan(tipoPlan) }
    }

    /**
     * Valida el costo ingresado en formato textual.
     */
    fun validarCosto(costoTexto: String): Result<Double> {
        val normalizado = costoTexto.trim().replace(",", ".")
        val valor = normalizado.toDoubleOrNull()
            ?: return Result.failure(IllegalArgumentException("Ingresa un costo numérico válido."))
        if (valor < 0.0) {
            return Result.failure(IllegalArgumentException("El costo no puede ser negativo."))
        }
        return Result.success(valor)
    }

    /**
     * Parsea y valida las fechas de inicio y término verificando coherencia cronológica.
     */
    fun validarRangoFechas(inicioTexto: String, finTexto: String): Result<Pair<Fecha, Fecha>> {
        val inicio = runCatching { Fecha.desdeString(inicioTexto) }.getOrElse {
            return Result.failure(IllegalArgumentException("Fecha de inicio inválida. Usa formato dd/mm/aaaa."))
        }
        val fin = runCatching { Fecha.desdeString(finTexto) }.getOrElse {
            return Result.failure(IllegalArgumentException("Fecha de término inválida. Usa formato dd/mm/aaaa."))
        }
        if (fin < inicio) {
            return Result.failure(
                IllegalArgumentException("La fecha de finalización no puede ser anterior a la fecha de inicio.")
            )
        }
        return Result.success(inicio to fin)
    }

    /**
     * Descompone una línea CSV en campos respetando comillas dobles.
     */
    fun parsearCamposCsv(linea: String): List<String> {
        val campos = mutableListOf<String>()
        val actual = StringBuilder()
        var dentroComillas = false
        for (c in linea) {
            when {
                c == '"' -> dentroComillas = !dentroComillas
                c == ',' && !dentroComillas -> {
                    campos.add(actual.toString().trim())
                    actual.clear()
                }
                else -> actual.append(c)
            }
        }
        campos.add(actual.toString().trim())
        return campos
    }
}
