package com.gymadmin.app.core

import com.gymadmin.app.interfaces.Imprimible
import com.gymadmin.app.modelos.Administrador
import com.gymadmin.app.modelos.Cliente
import com.gymadmin.app.modelos.Fecha
import com.gymadmin.app.modelos.Suscripcion
import com.gymadmin.app.plataforma.escribirLineas
import com.gymadmin.app.plataforma.existeArchivo
import com.gymadmin.app.plataforma.leerLineas
import com.gymadmin.app.plataforma.resolverRutaDatos

/**
 * Objeto singleton encargado de centralizar la lógica de negocio, la gestión en memoria
 * y la persistencia en archivos CSV tanto de [Cliente] como de [Administrador].
 *
 * Provee operaciones CRUD completas (incluido UPDATE), autenticación de administradores,
 * generación automática de identificadores y cálculo de métricas operativas del sistema.
 */
object Gestor {

    private val clientes: MutableList<Cliente> = mutableListOf()
    private val administradores: MutableList<Administrador> = mutableListOf()

    private var siguienteClienteId: Int = 1
    private var siguienteAdminId: Int = 1

    private var rutaArchivoClientes: String = resolverRutaDatos("usuarios.csv")
    private var rutaArchivoAdmins: String = resolverRutaDatos("administradores.csv")

    /** Último error de lectura/escritura ocurrido en disco, o `null` si las operaciones están limpias. */
    var ultimoErrorPersistencia: String? = null
        private set

    fun limpiarUltimoErrorPersistencia() {
        ultimoErrorPersistencia = null
    }

    /**
     * Reinicia por completo las colecciones en memoria y reasigna rutas base.
     * Uso pensado para pruebas automatizadas aisladas.
     */
    fun reiniciarEstado(
        rutaClientes: String = resolverRutaDatos("usuarios.csv"),
        rutaAdmins: String = resolverRutaDatos("administradores.csv"),
    ) {
        clientes.clear()
        administradores.clear()
        siguienteClienteId = 1
        siguienteAdminId = 1
        rutaArchivoClientes = rutaClientes
        rutaArchivoAdmins = rutaAdmins
        ultimoErrorPersistencia = null
    }

    fun generarSiguienteClienteId(): Int = siguienteClienteId

    fun generarSiguienteAdminId(): Int = siguienteAdminId

    private fun resolverRutaEfectiva(rutaSolicitada: String, nombrePorDefecto: String): String {
        val limpia = rutaSolicitada.trim()
        return if (limpia.isEmpty() || limpia == "data/$nombrePorDefecto") {
            resolverRutaDatos(nombrePorDefecto)
        } else {
            limpia
        }
    }

    /**
     * Carga los registros de administradores desde un archivo CSV hacia la lista en memoria.
     *
     * Conserva el encabezado original (`Id,Nombre Completo,Usuario,Clave`). Si el archivo no existe,
     * crea un administrador por defecto (`usuario: "admin"`) y lo persiste.
     */
    fun cargarAdministradores(rutaArchivo: String = resolverRutaDatos("administradores.csv")) {
        val rutaEfectiva = resolverRutaEfectiva(rutaArchivo, "administradores.csv")
        this.rutaArchivoAdmins = rutaEfectiva
        administradores.clear()
        ultimoErrorPersistencia = null

        if (!existeArchivo(rutaEfectiva)) {
            val adminDefecto = Administrador(1, "Administrador Sistema", "admin", "admin")
            administradores.add(adminDefecto)
            siguienteAdminId = 2
            guardarAdministradores(rutaEfectiva)
            return
        }

        try {
            val lineas = leerLineas(rutaEfectiva)
            for (i in 1 until lineas.size) {
                val linea = lineas[i].trim()
                if (linea.isEmpty()) continue
                try {
                    val campos = ValidadorDatos.parsearCamposCsv(linea)
                    if (campos.size < 4) continue
                    val id = campos[0].toInt()
                    val nombreCompleto = campos[1]
                    val usuario = campos[2]
                    val clave = campos[3]

                    if (administradores.none { it.id == id }) {
                        administradores.add(Administrador(id, nombreCompleto, usuario, clave))
                    }
                } catch (_: Exception) {
                    // Omite filas malformadas sin interrumpir la carga del resto de administradores.
                }
            }

            val maxId = administradores.maxOfOrNull { it.id } ?: 0
            siguienteAdminId = maxId + 1
        } catch (e: Exception) {
            ultimoErrorPersistencia = "No se pudo leer el archivo de administradores ($rutaEfectiva): ${e.message}"
        }
    }

    /**
     * Persiste la lista actual de administradores en memoria dentro del archivo CSV configurado.
     */
    fun guardarAdministradores(rutaArchivo: String = rutaArchivoAdmins): Boolean {
        return try {
            val lineas = listOf("Id,Nombre Completo,Usuario,Clave") + administradores.map { it.toCsvRow() }
            escribirLineas(rutaArchivo, lineas)
            true
        } catch (e: Exception) {
            ultimoErrorPersistencia = "Error al guardar administradores en $rutaArchivo: ${e.message}"
            false
        }
    }

    /**
     * Carga los registros de clientes y sus respectivas suscripciones desde un archivo CSV.
     *
     * Si el archivo no existe, registra el error sin lanzar una excepción no controlada.
     */
    fun cargarDatos(rutaArchivo: String = resolverRutaDatos("usuarios.csv")) {
        val rutaEfectiva = resolverRutaEfectiva(rutaArchivo, "usuarios.csv")
        this.rutaArchivoClientes = rutaEfectiva
        clientes.clear()
        ultimoErrorPersistencia = null

        if (!existeArchivo(rutaEfectiva)) {
            ultimoErrorPersistencia = "Archivo de clientes no encontrado en $rutaEfectiva"
            siguienteClienteId = 1
            return
        }

        try {
            val lineas: List<String> = leerLineas(rutaEfectiva)
            for (i in 1 until lineas.size) {
                val linea: String = lineas[i].trim()
                if (linea.isEmpty()) continue
                try {
                    val campos = ValidadorDatos.parsearCamposCsv(linea)
                    if (campos.size < 6) continue

                    val id: Int = campos[0].toInt()
                    val nombreCompleto: String = campos[1]
                    val tipoPlan: String = campos[2]
                    val costo: Double = campos[3].toDouble()
                    val fechaInicio: Fecha = Fecha.desdeString(campos[4])
                    val fechaFin: Fecha = Fecha.desdeString(campos[5])

                    val suscripcion = Suscripcion(tipoPlan, costo, fechaInicio, fechaFin)
                    val cliente = Cliente(id, nombreCompleto, suscripcion)

                    if (clientes.none { it.id == id }) {
                        clientes.add(cliente)
                    }
                } catch (_: Exception) {
                    // Omite líneas dañadas manteniendo el resto de registros válidos.
                }
            }

            val maxId = clientes.maxOfOrNull { it.id } ?: 0
            siguienteClienteId = maxId + 1
        } catch (e: Exception) {
            ultimoErrorPersistencia = "Error al leer clientes desde $rutaEfectiva: ${e.message}"
        }
    }

    /**
     * Guarda la totalidad de los clientes almacenados en memoria dentro del archivo CSV.
     */
    fun guardarDatos(rutaArchivo: String = rutaArchivoClientes): Boolean {
        return try {
            val lineas = listOf("Id,Nombre Completo,Suscripcion,Costo,FechaInicio,FechaFin") +
                clientes.map { it.toCsvRow() }
            escribirLineas(rutaArchivo, lineas)
            true
        } catch (e: Exception) {
            ultimoErrorPersistencia = "Error al guardar clientes en $rutaArchivo: ${e.message}"
            false
        }
    }

    /**
     * Registra un nuevo cliente en el sistema y persiste los cambios en el archivo CSV.
     */
    fun inscribirCliente(cliente: Cliente): Boolean {
        if (clientes.any { it.id == cliente.id }) {
            return false
        }
        clientes.add(cliente)
        if (cliente.id >= siguienteClienteId) {
            siguienteClienteId = cliente.id + 1
        }
        return guardarDatos()
    }

    /**
     * Actualiza un cliente existente manteniendo su identificador y su posición en la lista,
     * y persiste la modificación en el archivo CSV.
     */
    fun actualizarCliente(clienteActualizado: Cliente): Boolean {
        val indice = clientes.indexOfFirst { it.id == clienteActualizado.id }
        if (indice < 0) return false

        val anterior = clientes[indice]
        clientes[indice] = clienteActualizado
        if (!guardarDatos()) {
            clientes[indice] = anterior
            return false
        }
        return true
    }

    /**
     * Elimina un cliente del sistema según su identificador único y actualiza el archivo CSV.
     */
    fun quitarCliente(id: Int): Boolean {
        val indice = clientes.indexOfFirst { it.id == id }
        if (indice < 0) return false
        val eliminado = clientes.removeAt(indice)
        if (!guardarDatos()) {
            clientes.add(indice, eliminado)
            return false
        }
        return true
    }

    /**
     * Busca clientes por coincidencia exacta de ID o fragmento en sus datos resumidos.
     */
    fun buscarCliente(criterio: String): List<Cliente> {
        val limpio = criterio.trim()
        if (limpio.isEmpty()) return clientes.toList()
        val idNumerico = limpio.toIntOrNull()
        return clientes.filter { cliente ->
            (idNumerico != null && cliente.id == idNumerico) ||
                cliente.nombreCompleto.contains(limpio, ignoreCase = true) ||
                cliente.resumenDatos().contains(limpio, ignoreCase = true)
        }
    }

    /**
     * Busca clientes filtrando exclusivamente por coincidencias en su nombre completo.
     */
    fun buscarClientesPorNombre(nombre: String): List<Cliente> {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) return clientes.toList()
        return clientes.filter { it.nombreCompleto.contains(limpio, ignoreCase = true) }
    }

    /**
     * Busca clientes filtrando exclusivamente por coincidencia exacta o parcial de su ID.
     */
    fun buscarClientesPorIdTexto(textoId: String): List<Cliente> {
        val limpio = textoId.trim()
        if (limpio.isEmpty()) return clientes.toList()
        val idExacto = limpio.toIntOrNull()
        return if (idExacto != null) {
            clientes.filter { it.id == idExacto }
        } else {
            emptyList()
        }
    }

    fun buscarClientePorId(id: Int): Cliente? = clientes.find { it.id == id }

    fun obtenerMorosos(): List<Cliente> = clientes.filter { it.esMoroso() }

    fun obtenerTodosLosUsuarios(): List<Imprimible> = clientes + administradores

    fun obtenerListaClientes(): List<Cliente> = clientes.toList()

    fun obtenerAdministradores(): List<Administrador> = administradores.toList()

    fun registrarAdministrador(admin: Administrador) {
        if (administradores.none { it.id == admin.id }) {
            administradores.add(admin)
            if (admin.id >= siguienteAdminId) {
                siguienteAdminId = admin.id + 1
            }
            guardarAdministradores()
        }
    }

    /**
     * Autentica a un administrador activo verificando sus credenciales de acceso.
     */
    fun iniciarSesion(usuario: String, clave: String): Administrador? {
        return administradores.find { it.estaActivo() && it.validarCredenciales(usuario, clave) }
    }

    /**
     * Registra en memoria el último inicio de sesión exitoso del administrador indicado.
     */
    fun registrarInicioSesionAdmin(adminId: Int, fechaHora: String) {
        administradores.find { it.id == adminId }?.registrarInicioSesion(fechaHora)
    }

    /**
     * Hidrata los últimos inicios de sesión conocidos a partir del historial de logs.
     */
    fun hidratarUltimosIniciosSesion(ultimoLoginPorUsuario: Map<String, String>) {
        administradores.forEach { admin ->
            val timestamp = ultimoLoginPorUsuario[admin.obtenerNombreUsuario()]
            if (timestamp != null) {
                admin.registrarInicioSesion(timestamp)
            }
        }
    }

    fun calcularGanancias(): Double = clientes.sumOf { it.obtenerCostoSuscripcion() }

    fun obtenerMetricas(): Map<String, Any> {
        val total = clientes.size
        val morosos = obtenerMorosos().size
        val activos = total - morosos
        val tasaMorosidad = if (total > 0) (morosos.toDouble() / total) * 100.0 else 0.0
        val ganancias = calcularGanancias()
        val ticketPromedio = if (total > 0) ganancias / total else 0.0

        return mapOf(
            "total" to total,
            "activos" to activos,
            "morosos" to morosos,
            "tasaMorosidad" to tasaMorosidad,
            "ganancias" to ganancias,
            "ticketPromedio" to ticketPromedio,
        )
    }
}
