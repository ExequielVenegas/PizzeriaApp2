package cl.duoc.pizzeriaapp.servicio

import cl.duoc.pizzeriaapp.modelo.*
import kotlinx.coroutines.flow.StateFlow

data class DatosPizzeria(val clientes: List<Cliente> = emptyList(), val pedidos: List<Pedido> = emptyList(), val revision: Long = 0)

interface PizzeriaRepository {
    val datos: StateFlow<DatosPizzeria>
    val catalogo: List<Producto>
    fun consultarClientes(): List<Cliente>
    fun consultarPedidos(): List<Pedido>
    fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente
    fun cotizar(cliente: Cliente, indice: Int, cantidad: String): Pedido
    fun avanzarPedido(id: Int): Pedido
    fun cancelarPedido(id: Int): Pedido
    fun confirmar(cliente: Cliente, indice: Int, cantidad: String): Pedido
}

data class ClienteGuardado(val nombre: String, val correo: String, val telefono: String)
data class PedidoGuardado(val id: Int, val cliente: Int, val productos: List<Int>, val fecha: String, val estado: String, val repartidor: String? = null)
data class EstadoGuardado(val clientes: List<ClienteGuardado> = emptyList(), val pedidos: List<PedidoGuardado> = emptyList())

