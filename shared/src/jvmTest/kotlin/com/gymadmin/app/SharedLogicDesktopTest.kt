package com.gymadmin.app

import com.gymadmin.app.core.Gestor
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.modelos.TipoAccionLog
import com.gymadmin.app.repositories.CsvLogRepository
import com.gymadmin.app.services.AuthService
import com.gymadmin.app.services.GymAdminFacade
import com.gymadmin.app.services.MetricsService
import com.gymadmin.app.services.ResultadoLogin
import com.gymadmin.app.viewmodel.LoginViewModel
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SharedLogicDesktopTest {

    private lateinit var tempDir: File
    private lateinit var clientesCsv: File
    private lateinit var adminsCsv: File
    private lateinit var logsCsv: File
    private lateinit var facade: GymAdminFacade
    private lateinit var logRepo: CsvLogRepository
    private lateinit var authService: AuthService

    @BeforeTest
    fun prepararEntornoAislado() {
        tempDir = Files.createTempDirectory("gymadmin-test").toFile()
        clientesCsv = File(tempDir, "usuarios.csv")
        adminsCsv = File(tempDir, "administradores.csv")
        logsCsv = File(tempDir, "logs.csv")

        adminsCsv.writeText(
            """
            Id,Nombre Completo,Usuario,Clave
            1,"Iván Maldonado",return,1234
            2,"Lucas Sierra",lucas,1234
            """.trimIndent() + "\n",
            Charsets.UTF_8,
        )

        clientesCsv.writeText(
            """
            Id,Nombre Completo,Suscripcion,Costo,FechaInicio,FechaFin
            1,"Alejandra Moran",Mensual,20000.0,01/01/2027,01/02/2028
            2,"Trinidad Parra",Mensual,30000.0,01/01/2024,01/02/2024
            3,"Cesar Vidal",Trimestral,70000.0,01/06/2027,01/09/2027
            """.trimIndent() + "\n",
            Charsets.UTF_8,
        )

        Gestor.reiniciarEstado(clientesCsv.absolutePath, adminsCsv.absolutePath)
        logRepo = CsvLogRepository(logsCsv.absolutePath)
        authService = AuthService()
        facade = GymAdminFacade(
            repositorioLogs = logRepo,
            authService = authService,
            metricsService = MetricsService(),
        )
        assertTrue(
            facade.inicializar(
                rutaClientes = clientesCsv.absolutePath,
                rutaAdmins = adminsCsv.absolutePath,
                rutaLogs = logsCsv.absolutePath,
                forzarRecarga = true,
            ).isSuccess,
        )
    }

    @AfterTest
    fun limpiarEntornoAislado() {
        Gestor.reiniciarEstado()
        tempDir.deleteRecursively()
    }

    @Test
    fun loginExitosoRegistraUltimoAccesoYNoGuardaClaveEnLogs() {
        val resultado = facade.iniciarSesion("return", "1234")
        val exito = assertIs<ResultadoLogin.Exito>(resultado)
        assertEquals("Iván Maldonado", exito.administrador.nombreCompleto)
        assertNotNull(exito.administrador.obtenerUltimoInicioSesion())

        val logs = facade.obtenerLogs()
        assertEquals(1, logs.size)
        assertEquals(TipoAccionLog.LOGIN_EXITOSO, logs.first().accion)
        assertFalse(logsCsv.readText(Charsets.UTF_8).contains("1234"))
    }

    @Test
    fun bloqueoTrasTresIntentosPersisteEnLaEjecucionYSeReiniciaEnNuevaInstancia() {
        val intento1 = assertIs<ResultadoLogin.CredencialesInvalidas>(facade.iniciarSesion("lucas", "mal1"))
        assertEquals(1, intento1.intentosFallidos)
        assertEquals(2, intento1.intentosRestantes)

        val intento2 = assertIs<ResultadoLogin.CredencialesInvalidas>(facade.iniciarSesion("lucas", "mal2"))
        assertEquals(2, intento2.intentosFallidos)
        assertEquals(1, intento2.intentosRestantes)

        assertIs<ResultadoLogin.Bloqueado>(facade.iniciarSesion("lucas", "mal3"))
        assertTrue(facade.estaLoginBloqueado())

        // Aunque se ingrese la clave correcta después del bloqueo, o se cree un nuevo LoginViewModel, sigue bloqueado.
        assertIs<ResultadoLogin.Bloqueado>(facade.iniciarSesion("lucas", "1234"))
        val nuevoLoginVm = LoginViewModel(facade)
        assertTrue(nuevoLoginVm.uiState.value.bloqueado)

        // Verifica que los eventos fallidos y de bloqueo quedaron en logs.csv y sin bloqueo persistido en administradores.csv.
        val acciones = facade.obtenerLogs().map { it.accion }
        assertEquals(
            listOf(
                TipoAccionLog.LOGIN_FALLIDO,
                TipoAccionLog.LOGIN_FALLIDO,
                TipoAccionLog.LOGIN_BLOQUEADO,
                TipoAccionLog.LOGIN_BLOQUEADO,
            ),
            acciones,
        )
        assertFalse(adminsCsv.readText(Charsets.UTF_8).contains("BLOQUEADO", ignoreCase = true))

        // Simula reiniciar la aplicación creando una nueva instancia en memoria sobre los mismos CSV.
        val nuevoAuth = AuthService()
        val nuevaFacade = GymAdminFacade(
            repositorioLogs = CsvLogRepository(logsCsv.absolutePath),
            authService = nuevoAuth,
            metricsService = MetricsService(),
        )
        nuevaFacade.inicializar(
            rutaClientes = clientesCsv.absolutePath,
            rutaAdmins = adminsCsv.absolutePath,
            rutaLogs = logsCsv.absolutePath,
            forzarRecarga = true,
        )
        assertFalse(nuevaFacade.estaLoginBloqueado())
        assertIs<ResultadoLogin.Exito>(nuevaFacade.iniciarSesion("lucas", "1234"))
    }

    @Test
    fun crudCompletoPersisteEnCsvYNotificaObservadores() {
        facade.iniciarSesion("lucas", "1234")
        val eventos = mutableListOf<EventoSistema>()
        val observador = object : ObservadorSistema {
            override fun onDatosActualizados(evento: EventoSistema) {
                eventos.add(evento)
            }
        }
        facade.agregarObservador(observador)

        // CREATE
        val creado = facade.crearCliente(
            nombreCompleto = "Sofía Valenzuela",
            tipoPlan = "Anual",
            costoTexto = "190000",
            fechaInicioTexto = "01/03/2027",
            fechaFinTexto = "01/03/2028",
        ).getOrThrow()
        assertEquals(4, creado.id)
        assertTrue(EventoSistema.CLIENTES_ACTUALIZADOS in eventos)

        // SEARCH por nombre e ID
        assertEquals(1, facade.buscarClientesPorNombre("Sofía").size)
        assertEquals(1, facade.buscarClientesPorId("4").size)

        // UPDATE
        val actualizado = facade.actualizarCliente(
            id = 4,
            nombreCompleto = "Sofía Valenzuela Rojas",
            tipoPlan = "Trimestral",
            costoTexto = "85000",
            fechaInicioTexto = "01/03/2027",
            fechaFinTexto = "01/06/2027",
        ).getOrThrow()
        assertEquals("Sofía Valenzuela Rojas", actualizado.nombreCompleto)
        assertEquals("Trimestral", actualizado.obtenerTipoPlan())

        // DELETE
        val eliminado = facade.eliminarCliente(2).getOrThrow()
        assertEquals(2, eliminado.id)

        // Recarga desde CSV para comprobar persistencia real en disco
        Gestor.reiniciarEstado(clientesCsv.absolutePath, adminsCsv.absolutePath)
        Gestor.cargarDatos(clientesCsv.absolutePath)
        assertNull(Gestor.buscarClientePorId(2))
        val recargado = Gestor.buscarClientePorId(4)
        assertNotNull(recargado)
        assertEquals("Sofía Valenzuela Rojas", recargado.nombreCompleto)
        assertEquals(85000.0, recargado.obtenerCostoSuscripcion())

        val acciones = facade.obtenerLogs().map { it.accion }
        assertTrue(TipoAccionLog.REGISTRAR_CLIENTE in acciones)
        assertTrue(TipoAccionLog.MODIFICAR_CLIENTE in acciones)
        assertTrue(TipoAccionLog.ELIMINAR_CLIENTE in acciones)
    }

    @Test
    fun dashboardYMetricasFinancierasUsanDatosRealesConsistentes() {
        val dashboard = facade.obtenerResumenDashboard()
        val financiero = facade.obtenerResumenFinanciero()

        assertEquals(3, dashboard.totalClientes)
        assertEquals(2, dashboard.totalAdministradores)
        assertEquals(5, dashboard.totalUsuarios)
        assertEquals(2, dashboard.suscripcionesActivas)
        assertEquals(1, dashboard.suscripcionesInactivas)

        assertEquals(dashboard.totalClientes, financiero.totalClientes)
        assertEquals(dashboard.suscripcionesActivas, financiero.clientesAlDia)
        assertEquals(dashboard.suscripcionesInactivas, financiero.clientesMorosos)
        assertEquals(120000.0, financiero.recaudacionAcumulada, 0.001)
        assertEquals(40000.0, financiero.ticketPromedio, 0.001)
        assertFalse(financiero.tienePagosRegistradosSeparados)
    }

    @Test
    fun datosRealesDelRepositorioSeLeenSinAlterarse() {
        val raizProyecto = if (File("data/usuarios.csv").exists()) File(".") else File("..")
        val csvUsuariosReal = File(raizProyecto, "data/usuarios.csv")
        val csvAdminsReal = File(raizProyecto, "data/administradores.csv")

        assertTrue(csvUsuariosReal.exists(), "Debe existir data/usuarios.csv")
        assertTrue(csvAdminsReal.exists(), "Debe existir data/administradores.csv")

        Gestor.reiniciarEstado(csvUsuariosReal.path, csvAdminsReal.path)
        Gestor.cargarAdministradores(csvAdminsReal.path)
        Gestor.cargarDatos(csvUsuariosReal.path)

        assertEquals(4, Gestor.obtenerAdministradores().size)
        assertEquals(99, Gestor.obtenerListaClientes().size)
    }
}
