package cl.duoc.pizzeriaapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import cl.duoc.pizzeriaapp.modelo.Cliente
import cl.duoc.pizzeriaapp.servicio.*
import cl.duoc.pizzeriaapp.ui.viewmodel.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class MvvmTest {
    @get:Rule val ejecucion = InstantTaskExecutorRule()
    private val dispatcher = StandardTestDispatcher()
    private val almacen = ViewModelStore()

    @Before fun preparar() { Dispatchers.setMain(dispatcher) }
    @After fun terminar() { almacen.clear(); Dispatchers.resetMain() }

    @Test fun registroActualizaInicioYConservaCatalogoCompartido() = runTest {
        val repositorio: PizzeriaRepository = RepositorioPizzeria()
        val proveedor = ViewModelProvider(almacen, PizzeriaViewModelFactory(repositorio))
        val inicio = proveedor[MainViewModel::class.java]
        val registro = proveedor[RegistroViewModel::class.java]
        val consulta = proveedor[ConsultaViewModel::class.java]
        advanceUntilIdle()
        assertEquals(0, inicio.estado.value!!.clientes)
        registro.cambiarNombre("Ana")
        registro.cambiarCorreo("ana@example.com")
        registro.cambiarTelefono("569123456789")
        registro.registrarCliente()
        assertTrue(registro.estado.value!!.ocupado)
        advanceUntilIdle()
        assertEquals(1, inicio.estado.value!!.clientes)
        assertEquals("Ana", inicio.estado.value!!.ultimoCliente)
        assertNotNull(registro.estado.value!!.cotizacion)
        registro.confirmarPedido()
        advanceUntilIdle()
        assertEquals(1, inicio.estado.value!!.pedidos)
        assertEquals(1, registro.estado.value!!.pedidos.size)
        assertFalse(registro.estado.value!!.ocupado)
        assertEquals(repositorio.catalogo, consulta.estado.value!!.productos)
    }

    @Test fun errorDeRepositorioSeReflejaSinAlterarResumen() = runTest {
        val repositorio = object : PizzeriaRepository by RepositorioPizzeria() {
            override fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente =
                throw IllegalArgumentException("Registro no disponible")
        }
        val proveedor = ViewModelProvider(almacen, PizzeriaViewModelFactory(repositorio))
        val registro = proveedor[RegistroViewModel::class.java]
        val inicio = proveedor[MainViewModel::class.java]
        advanceUntilIdle()
        registro.registrarCliente()
        advanceUntilIdle()
        assertEquals("Registro no disponible", registro.estado.value!!.error)
        assertFalse(registro.estado.value!!.ocupado)
        assertEquals("", registro.estado.value!!.mensajeProgreso)
        assertEquals(0, inicio.estado.value!!.clientes)
    }

    @Test fun cantidadInvalidaNoGeneraCotizacionNiPedido() = runTest {
        val proveedor = ViewModelProvider(almacen, PizzeriaViewModelFactory(RepositorioPizzeria()))
        val registro = proveedor[RegistroViewModel::class.java]
        advanceUntilIdle()
        registro.cambiarNombre("Ana")
        registro.cambiarCorreo("ana@example.com")
        registro.cambiarTelefono("569123456789")
        registro.registrarCliente()
        advanceUntilIdle()
        registro.cambiarCantidad("101")
        assertNull(registro.estado.value!!.cotizacion)
        registro.confirmarPedido()
        advanceUntilIdle()
        assertNotNull(registro.estado.value!!.error)
        assertTrue(registro.estado.value!!.pedidos.isEmpty())
    }
}

