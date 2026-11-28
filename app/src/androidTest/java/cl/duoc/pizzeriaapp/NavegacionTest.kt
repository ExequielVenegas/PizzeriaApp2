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
        pantalla.waitUntil(5000) {
            pantalla.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun navegar(destino: String) {
        pantalla.onNodeWithContentDescription("Abrir menú").performClick()
        pantalla.onNodeWithText(destino).performClick()
    }

    @Test fun menuNavegaYElResumenReflejaElRegistro() {
        esperarTexto("Resumen de la pizzería")
        navegar("Productos")
        esperarTexto("Nuestras pizzas")
        pantalla.onNodeWithText("Margarita").assertExists()
        navegar("Clientes")
        esperarTexto("Nombre")
        pantalla.onNodeWithText("Nombre").performTextInput("Ana")
        pantalla.onNodeWithText("Correo").performTextInput("ana@example.com")
        pantalla.onNodeWithText("Teléfono").performTextInput("569123456789")
        pantalla.onNodeWithText("Registrar cliente").performScrollTo().performClick()
        esperarTexto("Registrando cliente...")
        esperarTexto("Cliente registrado: Ana")
        navegar("Inicio")
        esperarTexto("Resumen de la pizzería")
        pantalla.onNodeWithText("Ana").assertExists()
        navegar("Pedidos")
        esperarTexto("Cliente del pedido")
        pantalla.onNodeWithText("Confirmar pedido").performScrollTo().performClick()
        esperarTexto("Registrando pedido...")
        esperarTexto("Pedido #1 · Ana")
        navegar("Inicio")
        esperarTexto("Resumen de la pizzería")
        pantalla.onAllNodesWithText("1").assertCountEquals(2)
    }
}
