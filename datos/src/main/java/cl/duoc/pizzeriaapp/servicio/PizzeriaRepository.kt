package cl.duoc.pizzeriaapp.servicio

import cl.duoc.pizzeriaapp.modelo.*
import kotlinx.coroutines.flow.StateFlow

data class DatosPizzeria(val clientes: List<Cliente> = emptyList(), val pedidos: List<Pedido> = emptyList())

interface PizzeriaRepository {
    val datos: StateFlow<DatosPizzeria>
    val catalogo: List<Producto>
    fun consultarClientes(): List<Cliente>
    fun consultarPedidos(): List<Pedido>
    fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente
    fun cotizar(cliente: Cliente, indice: Int, cantidad: String): Pedido
    fun confirmar(cliente: Cliente, indice: Int, cantidad: String): Pedido
}
