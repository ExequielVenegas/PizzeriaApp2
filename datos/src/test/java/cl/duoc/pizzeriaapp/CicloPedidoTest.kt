package cl.duoc.pizzeriaapp

import cl.duoc.pizzeriaapp.modelo.EstadoPedido
import cl.duoc.pizzeriaapp.servicio.*
import org.junit.Assert.*
import org.junit.Test

class CicloPedidoTest {
    @Test fun avanceEntregaYCancelacionConservanReglas() {
        val repo = RepositorioPizzeria()
        val cliente = repo.registrarCliente("Ana", "ana@example.com", "569123456789")
        val pedido = repo.confirmar(cliente, 0, "1")
        val version = repo.datos.value.revision
        assertEquals(EstadoPedido.LISTO, repo.avanzarPedido(pedido.idPedido).estado)
        assertTrue(repo.datos.value.revision > version)
        assertEquals(EstadoPedido.EN_CAMINO, repo.avanzarPedido(pedido.idPedido).estado)
        assertNotNull(pedido.repartidorAsignado)
        assertThrows(IllegalArgumentException::class.java) { repo.cancelarPedido(pedido.idPedido) }
        assertEquals(EstadoPedido.ENTREGADO, repo.avanzarPedido(pedido.idPedido).estado)
        assertThrows(IllegalArgumentException::class.java) { repo.avanzarPedido(pedido.idPedido) }
    }

    @Test fun cancelarReponeStockUnaSolaVez() {
        val repo = RepositorioPizzeria()
        val cliente = repo.registrarCliente("Ana", "ana@example.com", "569123456789")
        val pedido = repo.confirmar(cliente, 0, "100")
        repo.cancelarPedido(pedido.idPedido)
        assertEquals(EstadoPedido.CANCELADO, pedido.estado)
        assertThrows(IllegalArgumentException::class.java) { repo.cancelarPedido(pedido.idPedido) }
        assertNotNull(repo.confirmar(cliente, 0, "100"))
        assertThrows(IllegalArgumentException::class.java) { repo.confirmar(cliente, 0, "1") }
    }

    @Test fun restaurarRecuperaEstadosEIdentificadores() {
        var guardado = EstadoGuardado()
        val repo = RepositorioPizzeria(guardar = { guardado = it })
        val cliente = repo.registrarCliente("Ana", "ana@example.com", "569123456789")
        val uno = repo.confirmar(cliente, 0, "1")
        val dos = repo.confirmar(cliente, 1, "1")
        repo.cancelarPedido(uno.idPedido)
        repo.avanzarPedido(dos.idPedido)
        repo.avanzarPedido(dos.idPedido)
        val restaurado = RepositorioPizzeria(guardado)
        assertEquals(1, restaurado.consultarClientes().size)
        assertEquals(listOf(EstadoPedido.CANCELADO, EstadoPedido.EN_CAMINO), restaurado.consultarPedidos().map { it.estado })
        assertEquals(3, restaurado.confirmar(restaurado.consultarClientes().first(), 2, "1").idPedido)
        assertEquals(EstadoPedido.ENTREGADO, restaurado.avanzarPedido(2).estado)
    }
}
