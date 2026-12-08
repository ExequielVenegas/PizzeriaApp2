package cl.duoc.pizzeriaapp.servicio

import cl.duoc.pizzeriaapp.modelo.*
import cl.duoc.pizzeriaapp.utilidades.validarCantidad

class RepositorioPizzeria(inicial: EstadoGuardado = EstadoGuardado(), private val guardar: (EstadoGuardado) -> Unit = {}) : PizzeriaRepository {
    private val mutableDatos = kotlinx.coroutines.flow.MutableStateFlow(DatosPizzeria())
    override val datos: kotlinx.coroutines.flow.StateFlow<DatosPizzeria> = mutableDatos
    override val catalogo = listOf(
        Pizza("Margarita", 7000.0, mapOf("Masa" to 1, "Queso" to 2, "Tomate" to 1)),
        Pizza("Pepperoni", 8500.0, mapOf("Masa" to 1, "Queso" to 2, "Pepperoni" to 1)),
        Pizza("Vegetariana", 8000.0, mapOf("Masa" to 1, "Queso" to 1, "Tomate" to 2))
    )
    private val clientes = linkedSetOf<Cliente>()
    private val pizzeria = Pizzeria(
        mapOf("Masa" to 100, "Queso" to 200, "Tomate" to 200, "Pepperoni" to 100),
        listOf(Repartidor(1, "Camila", "+56911111111", 2.5), Repartidor(2, "Diego", "+56922222222", 1.0))
    )
    init {
        inicial.clientes.forEach { clientes.add(Cliente(it.nombre, "Retiro en local", it.telefono, it.correo)) }
        inicial.pedidos.forEach { registro ->
            val pedido = Pedido(registro.id, clientes.toList()[registro.cliente], registro.productos.map { catalogo[it] },
                fecha = java.time.LocalDate.parse(registro.fecha))
            pizzeria.registrarPedido(pedido)
            pizzeria.procesarPedido(pedido)
            val objetivo = EstadoPedido.valueOf(registro.estado)
            if (objetivo == EstadoPedido.CANCELADO) {
                reponer(pedido)
                pedido.cancelar()
            } else {
                if (objetivo in setOf(EstadoPedido.LISTO, EstadoPedido.EN_CAMINO, EstadoPedido.ENTREGADO))
                    pedido.cambiarEstado(EstadoPedido.LISTO)
                if (objetivo in setOf(EstadoPedido.EN_CAMINO, EstadoPedido.ENTREGADO)) {
                    if (objetivo == EstadoPedido.ENTREGADO) {
                        val repartidorHistorico = Repartidor(1000 + pedido.idPedido, registro.repartidor ?: "Entrega completada", "Local", 0.0)
                        pedido.asignar(repartidorHistorico)
                        repartidorHistorico.entregarPedido(pedido)
                    } else pizzeria.despachar(pedido)
                }
            }
        }
        mutableDatos.value = DatosPizzeria(consultarClientes(), consultarPedidos())
    }

    @Synchronized
    private fun publicar() {
        mutableDatos.value = DatosPizzeria(consultarClientes(), consultarPedidos(), mutableDatos.value.revision + 1)
        guardar(EstadoGuardado(
            clientes.map { ClienteGuardado(it.nombre, it.correo, it.telefono) },
            consultarPedidos().map { pedido -> PedidoGuardado(pedido.idPedido, clientes.toList().indexOf(pedido.cliente),
                pedido.productos.map { catalogo.indexOf(it) }, pedido.fecha.toString(), pedido.estado.name, pedido.repartidorAsignado?.nombre) }
        ))
    }

    private fun buscar(id: Int) = consultarPedidos().find { it.idPedido == id }
        ?: throw IllegalArgumentException("No existe el pedido #$id.")

    private fun reponer(pedido: Pedido) {
        pizzeria.calcularIngredientes(pedido.productos).forEach { (ingrediente, unidades) -> pizzeria.reabastecer(ingrediente, unidades) }
    }

    @Synchronized
    override fun avanzarPedido(id: Int): Pedido {
        val pedido = buscar(id)
        when (pedido.estado) {
            EstadoPedido.PENDIENTE -> pizzeria.procesarPedido(pedido)
            EstadoPedido.EN_PREPARACION -> pedido.cambiarEstado(EstadoPedido.LISTO)
            EstadoPedido.LISTO -> {
                pizzeria.despachar(pedido)
                require(pedido.estado == EstadoPedido.EN_CAMINO) { "No hay repartidores disponibles." }
            }
            EstadoPedido.EN_CAMINO -> requireNotNull(pedido.repartidorAsignado).entregarPedido(pedido)
            else -> throw IllegalArgumentException("El pedido ya está finalizado.")
        }
        publicar()
        return pedido
    }

    @Synchronized
    override fun cancelarPedido(id: Int): Pedido {
        val pedido = buscar(id)
        require(pedido.estado in setOf(EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO)) { "No se puede cancelar un pedido despachado o finalizado." }
        reponer(pedido)
        pedido.cancelar()
        publicar()
        return pedido
    }

    @Synchronized
    override fun consultarClientes() = clientes.toList()
    @Synchronized
    override fun consultarPedidos() = pizzeria.consultarPedidos().toList()

    @Synchronized
    override fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente {
        val cliente = Cliente(nombre, "Retiro en local", telefono, correo)
        require(clientes.add(cliente)) { "Este cliente ya está registrado." }
        publicar()
        return cliente
    }

    @Synchronized
    override fun cotizar(cliente: Cliente, indice: Int, cantidad: String): Pedido {
        require(cliente in clientes) { "Selecciona un cliente registrado." }
        require(indice in catalogo.indices) { "Selecciona una pizza válida." }
        return Pedido(consultarPedidos().size + 1, cliente, List(validarCantidad(cantidad)) { catalogo[indice] })
    }

    @Synchronized
    override fun confirmar(cliente: Cliente, indice: Int, cantidad: String): Pedido {
        val pedido = cotizar(cliente, indice, cantidad)
        val inventario = pizzeria.consultarInventario()
        require(pizzeria.calcularIngredientes(pedido.productos).all { (nombre, necesario) ->
            (inventario[nombre] ?: 0) >= necesario
        }) { "Stock insuficiente. Prueba con una cantidad menor." }
        pizzeria.registrarPedido(pedido)
        pizzeria.procesarPedido(pedido)
        publicar()
        return pedido
    }
}




