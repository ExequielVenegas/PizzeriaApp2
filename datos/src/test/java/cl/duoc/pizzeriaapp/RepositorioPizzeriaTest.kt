package cl.duoc.pizzeriaapp

import cl.duoc.pizzeriaapp.servicio.RepositorioPizzeria
import org.junit.Assert.*
import org.junit.Test

class RepositorioPizzeriaTest {
    @Test fun resumenSeActualizaConClientesYPedidos() {
        val repositorio = RepositorioPizzeria()
        assertTrue(repositorio.consultarClientes().isEmpty())
        assertTrue(repositorio.consultarPedidos().isEmpty())
        val ana = repositorio.registrarCliente("Ana", "ana@example.com", "569123456789")
        repositorio.confirmar(ana, 0, "2")
        val luis = repositorio.registrarCliente("Luis", "luis@example.com", "569123456780")
        repositorio.confirmar(luis, 1, "1")
        assertEquals(2, repositorio.consultarClientes().size)
        assertEquals(2, repositorio.consultarPedidos().size)
        assertEquals("Luis", repositorio.consultarClientes().last().nombre)
        assertEquals(listOf(ana, luis), repositorio.consultarPedidos().map { it.cliente })
        assertEquals(listOf(1, 2), repositorio.consultarPedidos().map { it.idPedido })
    }

    @Test fun duplicadosYContactosInvalidosNoCambianElResumen() {
        val repositorio = RepositorioPizzeria()
        repositorio.registrarCliente("Ana", "ana@example.com", "569123456789")
        assertThrows(IllegalArgumentException::class.java) {
            repositorio.registrarCliente("Ana", "ana@example.com", "569123456789")
        }
        assertThrows(IllegalArgumentException::class.java) {
            repositorio.registrarCliente("Luis", "invalido", "569123456789")
        }
        assertEquals(1, repositorio.consultarClientes().size)
        assertEquals("Ana", repositorio.consultarClientes().last().nombre)
    }

    @Test fun pedidosInvalidosOStockInsuficienteNoSeRegistran() {
        val repositorio = RepositorioPizzeria()
        val cliente = repositorio.registrarCliente("Ana", "ana@example.com", "569123456789")
        assertThrows(IllegalArgumentException::class.java) { repositorio.confirmar(cliente, 0, "101") }
        assertThrows(IllegalArgumentException::class.java) { repositorio.confirmar(cliente, 0, "0") }
        repositorio.confirmar(cliente, 0, "100")
        assertThrows(IllegalArgumentException::class.java) { repositorio.confirmar(cliente, 0, "1") }
        assertEquals(1, repositorio.consultarPedidos().size)
    }
}
