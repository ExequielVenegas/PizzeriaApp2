package cl.duoc.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.modelo.*
import cl.duoc.pizzeriaapp.servicio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.utilidades.mensajeDeError
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

data class EstadoPizzeria(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val clienteSeleccionado: Cliente? = null,
    val resultado: String = "",
    val error: String? = null,
    val ocupado: Boolean = false,
    val mensajeProgreso: String = ""
)

class PizzeriaViewModel : ViewModel() {
    private val repositorio = RepositorioPizzeria()
    private val mutableEstado = MutableLiveData(EstadoPizzeria())
    val estado: LiveData<EstadoPizzeria> = mutableEstado
    val catalogo get() = repositorio.catalogo

    init { actualizarResumen() }

    fun actualizarResumen() = ejecutar("Generando resumen...") { actual ->
        actual.copy(clientes = repositorio.consultarClientes(), pedidos = repositorio.consultarPedidos())
    }

    fun seleccionarCliente(cliente: Cliente) {
        val actual = requireNotNull(mutableEstado.value)
        if (!actual.ocupado && cliente in actual.clientes) mutableEstado.value = actual.copy(clienteSeleccionado = cliente, error = null)
    }

    fun cotizar(cliente: Cliente?, indice: Int, cantidad: String): Pedido? =
        if (cliente == null || mutableEstado.value?.ocupado == true) null else try {
            repositorio.cotizar(cliente, indice, cantidad)
        } catch (_: IllegalArgumentException) { null }

    fun registrarCliente(nombre: String, correo: String, telefono: String) = ejecutar("Registrando cliente...") { actual ->
        val cliente = repositorio.registrarCliente(nombre, correo, telefono)
        actual.copy(
            clientes = repositorio.consultarClientes(), clienteSeleccionado = cliente,
            resultado = "Cliente registrado: ${cliente.nombre}"
        )
    }

    fun confirmarPedido(indice: Int, cantidad: String) = ejecutar("Registrando pedido...") { actual ->
        val cliente = requireNotNull(actual.clienteSeleccionado) { "Registra o selecciona un cliente." }
        val pedido = repositorio.confirmar(cliente, indice, cantidad)
        actual.copy(pedidos = repositorio.consultarPedidos(), resultado = pedido.resumen())
    }

    private fun ejecutar(mensaje: String, accion: (EstadoPizzeria) -> EstadoPizzeria) {
        val actual = requireNotNull(mutableEstado.value)
        if (actual.ocupado) return
        mutableEstado.value = actual.copy(ocupado = true, error = null, mensajeProgreso = mensaje)
        viewModelScope.launch {
            try {
                val resultado = withContext(Dispatchers.Default) { accion(actual) }
                delay(500)
                mutableEstado.value = resultado.copy(ocupado = false, error = null, mensajeProgreso = "")
            } catch (error: IllegalArgumentException) {
                mutableEstado.value = requireNotNull(mutableEstado.value).copy(
                    ocupado = false, error = mensajeDeError(error), mensajeProgreso = ""
                )
            }
        }
    }
}

