package cl.duoc.pizzeriaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.modelo.*
import cl.duoc.pizzeriaapp.servicio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.utilidades.mensajeDeError
import kotlinx.coroutines.launch

data class EstadoPizzeria(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val clienteSeleccionado: Cliente? = null,
    val resultado: String = "",
    val error: String? = null,
    val ocupado: Boolean = false
)

class PizzeriaViewModel : ViewModel() {
    private val repositorio = RepositorioPizzeria()
    private val mutableEstado = MutableLiveData(EstadoPizzeria())
    val estado: LiveData<EstadoPizzeria> = mutableEstado
    val catalogo get() = repositorio.catalogo

    fun seleccionarCliente(cliente: Cliente) {
        val actual = requireNotNull(mutableEstado.value)
        if (cliente in actual.clientes) mutableEstado.value = actual.copy(clienteSeleccionado = cliente, error = null)
    }

    fun cotizar(cliente: Cliente?, indice: Int, cantidad: String): Pedido? =
        if (cliente == null) null else try {
            repositorio.cotizar(cliente, indice, cantidad)
        } catch (_: IllegalArgumentException) { null }

    fun registrarCliente(nombre: String, correo: String, telefono: String) = ejecutar {
        val cliente = repositorio.registrarCliente(nombre, correo, telefono)
        requireNotNull(mutableEstado.value).copy(
            clientes = repositorio.consultarClientes(), clienteSeleccionado = cliente,
            resultado = "Cliente registrado: ${cliente.nombre}"
        )
    }

    fun confirmarPedido(indice: Int, cantidad: String) = ejecutar {
        val actual = requireNotNull(mutableEstado.value)
        val cliente = requireNotNull(actual.clienteSeleccionado) { "Registra o selecciona un cliente." }
        val pedido = repositorio.confirmar(cliente, indice, cantidad)
        actual.copy(pedidos = repositorio.consultarPedidos(), resultado = pedido.resumen())
    }

    private fun ejecutar(accion: () -> EstadoPizzeria) {
        val actual = requireNotNull(mutableEstado.value)
        if (actual.ocupado) return
        mutableEstado.value = actual.copy(ocupado = true, error = null)
        viewModelScope.launch {
            try {
                mutableEstado.value = accion().copy(ocupado = false, error = null)
            } catch (error: IllegalArgumentException) {
                mutableEstado.value = requireNotNull(mutableEstado.value).copy(
                    ocupado = false, error = mensajeDeError(error)
                )
            }
        }
    }
}
