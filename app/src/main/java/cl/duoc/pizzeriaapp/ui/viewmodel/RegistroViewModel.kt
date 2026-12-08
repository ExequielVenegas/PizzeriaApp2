package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.*
import cl.duoc.pizzeriaapp.modelo.*
import cl.duoc.pizzeriaapp.servicio.PizzeriaRepository
import cl.duoc.pizzeriaapp.utilidades.mensajeDeError
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

data class CotizacionUi(val subtotal: String, val descuento: String, val impuestos: String, val total: String)
data class PedidoUi(val titulo: String, val detalle: String, val total: String, val id: Int = 0, val estado: EstadoPedido = EstadoPedido.EN_PREPARACION)

data class EstadoRegistro(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<PedidoUi> = emptyList(),
    val clienteSeleccionado: Cliente? = null,
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val producto: Int = 0,
    val cantidad: String = "1",
    val cotizacion: CotizacionUi? = null,
    val resultado: String = "",
    val error: String? = null,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorTelefono: String? = null,
    val errorCantidad: String? = null,
    val ocupado: Boolean = false,
    val mensajeProgreso: String = ""
)

class RegistroViewModel(private val repositorio: PizzeriaRepository, private val avisar: (Pedido) -> Unit = {}) : ViewModel() {
    private val mutableEstado = MutableLiveData(EstadoRegistro())
    val estado: LiveData<EstadoRegistro> = mutableEstado
    private val moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))

    init {
        viewModelScope.launch {
            repositorio.datos.collect { datos ->
                val actual = requireNotNull(mutableEstado.value)
                publicar(actual.copy(clientes = datos.clientes, clienteSeleccionado = actual.clienteSeleccionado ?: datos.clientes.lastOrNull(), pedidos = datos.pedidos.asReversed().map {
                    PedidoUi("Pedido #${it.idPedido} · ${it.cliente.nombre}",
                        "${it.productos.size} pizzas · ${it.estado.etiqueta} · ${it.repartidorAsignado?.nombre ?: "Retiro / sin repartir"}", moneda.format(it.calcularTotal()), it.idPedido, it.estado)
                }))
            }
        }
    }

    fun cambiarNombre(valor: String) = modificar { it.copy(nombre = valor.take(200)) }
    fun cambiarCorreo(valor: String) = modificar { it.copy(correo = valor.take(254)) }
    fun cambiarTelefono(valor: String) = modificar { it.copy(telefono = valor.take(30)) }
    fun cambiarCantidad(valor: String) = modificar { it.copy(cantidad = valor.take(10)) }
    fun seleccionarProducto(indice: Int) = modificar { it.copy(producto = indice) }
    fun seleccionarCliente(cliente: Cliente) = modificar {
        if (cliente in it.clientes) it.copy(clienteSeleccionado = cliente) else it
    }

    private fun modificar(accion: (EstadoRegistro) -> EstadoRegistro) {
        val actual = requireNotNull(mutableEstado.value)
        if (!actual.ocupado) publicar(validar(accion(actual).copy(error = null)))
    }

    private fun validar(actual: EstadoRegistro): EstadoRegistro {
        fun error(accion: () -> Unit) = try { accion(); null } catch (e: IllegalArgumentException) { e.message }
        return actual.copy(
            errorNombre = error { require(actual.nombre.isNotBlank() && actual.nombre.none { it.isISOControl() }) { "Ingresa un nombre válido." } },
            errorCorreo = error { Cliente.validarCorreo(actual.correo) },
            errorTelefono = error { Cliente.validarTelefono(actual.telefono) },
            errorCantidad = error { cl.duoc.pizzeriaapp.utilidades.validarCantidad(actual.cantidad) }
        )
    }

    fun avanzarPedido(id: Int) = ejecutar("Actualizando pedido...") {
        val pedido = repositorio.avanzarPedido(id)
        avisar(pedido)
        requireNotNull(mutableEstado.value).copy(resultado = pedido.resumen())
    }

    fun cancelarPedido(id: Int) = ejecutar("Cancelando pedido...") {
        val pedido = repositorio.cancelarPedido(id)
        requireNotNull(mutableEstado.value).copy(resultado = pedido.resumen())
    }

    private fun publicar(actual: EstadoRegistro) {
        val propuesta = try {
            actual.clienteSeleccionado?.let { repositorio.cotizar(it, actual.producto, actual.cantidad) }
        } catch (_: IllegalArgumentException) { null }
        mutableEstado.value = actual.copy(cotizacion = propuesta?.let {
            CotizacionUi(moneda.format(it.subtotal), moneda.format(it.descuento),
                moneda.format(it.impuestos), moneda.format(it.calcularTotal()))
        })
    }

    fun registrarCliente() = ejecutar("Registrando cliente...") { actual ->
        val cliente = repositorio.registrarCliente(actual.nombre, actual.correo, actual.telefono)
        requireNotNull(mutableEstado.value).copy(clienteSeleccionado = cliente, resultado = "Cliente registrado: ${cliente.nombre}")
    }

    fun confirmarPedido() = ejecutar("Registrando pedido...") { actual ->
        val cliente = requireNotNull(actual.clienteSeleccionado) { "Registra o selecciona un cliente." }
        val pedido = repositorio.confirmar(cliente, actual.producto, actual.cantidad)
        requireNotNull(mutableEstado.value).copy(resultado = pedido.resumen())
    }

    private fun ejecutar(mensaje: String, accion: (EstadoRegistro) -> EstadoRegistro) {
        val actual = requireNotNull(mutableEstado.value)
        if (actual.ocupado) return
        mutableEstado.value = actual.copy(ocupado = true, error = null, mensajeProgreso = mensaje)
        viewModelScope.launch {
            try {
                delay(500)
                val resultado = accion(actual)
                publicar(resultado.copy(ocupado = false, error = null, mensajeProgreso = ""))
            } catch (error: IllegalArgumentException) {
                publicar(requireNotNull(mutableEstado.value).copy(ocupado = false,
                    error = mensajeDeError(error), mensajeProgreso = ""))
            }
        }
    }
}


