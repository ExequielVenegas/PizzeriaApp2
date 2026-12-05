package cl.duoc.pizzeriaapp.servicio

import cl.duoc.pizzeriaapp.modelo.*
import cl.duoc.pizzeriaapp.utilidades.validarCantidad

class RepositorioPizzeria : PizzeriaRepository {
    private val mutableDatos = kotlinx.coroutines.flow.MutableStateFlow(DatosPizzeria())
    override val datos: kotlinx.coroutines.flow.StateFlow<DatosPizzeria> = mutableDatos
    override val catalogo = listOf(
        Pizza("Margarita", 7000.0, mapOf("Masa" to 1, "Queso" to 2, "Tomate" to 1)),
        Pizza("Pepperoni", 8500.0, mapOf("Masa" to 1, "Queso" to 2, "Pepperoni" to 1)),
        Pizza("Vegetariana", 8000.0, mapOf("Masa" to 1, "Queso" to 1, "Tomate" to 2))
    )
    private val clientes = linkedSetOf<Cliente>()
    private val pizzeria = Pizzeria(
        mapOf("Masa" to 100, "Queso" to 200, "Tomate" to 200, "Pepperoni" to 100), emptyList()
    )
    override fun consultarClientes() = clientes.toList()
    override fun consultarPedidos() = pizzeria.consultarPedidos().toList()

    override fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente {
        val cliente = Cliente(nombre, "Retiro en local", telefono, correo)
        require(clientes.add(cliente)) { "Este cliente ya está registrado." }
        mutableDatos.value = DatosPizzeria(consultarClientes(), consultarPedidos())
        return cliente
    }

    override fun cotizar(cliente: Cliente, indice: Int, cantidad: String): Pedido {
        require(cliente in clientes) { "Selecciona un cliente registrado." }
        require(indice in catalogo.indices) { "Selecciona una pizza válida." }
        return Pedido(consultarPedidos().size + 1, cliente, List(validarCantidad(cantidad)) { catalogo[indice] })
    }

    override fun confirmar(cliente: Cliente, indice: Int, cantidad: String): Pedido {
        val pedido = cotizar(cliente, indice, cantidad)
        val inventario = pizzeria.consultarInventario()
        require(pizzeria.calcularIngredientes(pedido.productos).all { (nombre, necesario) ->
            (inventario[nombre] ?: 0) >= necesario
        }) { "Stock insuficiente. Prueba con una cantidad menor." }
        pizzeria.registrarPedido(pedido)
        pizzeria.procesarPedido(pedido)
        mutableDatos.value = DatosPizzeria(consultarClientes(), consultarPedidos())
        return pedido
    }
}

