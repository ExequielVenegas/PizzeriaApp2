package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavegacionTest {
    @get:Rule val pantalla = createAndroidComposeRule<MainActivity>()

    private fun esperarTexto(texto: String) {
        pantalla.waitUntil(15000) {
            pantalla.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun navegar(destino: String) {
        pantalla.onNodeWithContentDescription("Abrir menú").performClick()
        pantalla.onNodeWithText(destino).performClick()
    }

    @Test fun menuNavegaYElResumenReflejaElRegistro() {
        val app = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as PizzeriaApplication
        val clientesIniciales = app.repositorio.consultarClientes().size
        val pedidosIniciales = app.repositorio.consultarPedidos().size
        val nombre = "Ana ${android.os.SystemClock.elapsedRealtime()}"
        esperarTexto("Resumen de la pizzería")
        navegar("Productos")
        esperarTexto("Nuestras pizzas")
        pantalla.onNodeWithText("Margarita").assertExists()
        navegar("Clientes")
        esperarTexto("Nombre")
        pantalla.onNodeWithText("Nombre").performTextInput(nombre)
        pantalla.onNodeWithText("Correo").performTextInput("ana${android.os.SystemClock.elapsedRealtime()}@example.com")
        pantalla.onNodeWithText("Teléfono").performTextInput("569123456789")
        pantalla.onNodeWithText("Registrar cliente").performScrollTo().performClick()
        esperarTexto("Cliente registrado: $nombre")
        navegar("Inicio")
        esperarTexto("Resumen de la pizzería")
        pantalla.onNodeWithText(nombre).assertExists()
        navegar("Pedidos")
        esperarTexto("Cliente del pedido")
        pantalla.onNodeWithText("Confirmar pedido").performScrollTo().performClick()
        pantalla.onNodeWithText("Pedidos registrados").performScrollTo()
        esperarTexto("Pedido #${pedidosIniciales + 1} · $nombre")
        navegar("Inicio")
        esperarTexto("Resumen de la pizzería")
        pantalla.onAllNodesWithText((clientesIniciales + 1).toString()).assertCountEquals(if (clientesIniciales == pedidosIniciales) 2 else 1)
        pantalla.onAllNodesWithText((pedidosIniciales + 1).toString()).assertCountEquals(if (clientesIniciales == pedidosIniciales) 2 else 1)
    }
}

