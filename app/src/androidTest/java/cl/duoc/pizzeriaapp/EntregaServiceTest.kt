package cl.duoc.pizzeriaapp

import android.app.NotificationManager
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.pizzeriaapp.android.EntregaService
import cl.duoc.pizzeriaapp.modelo.EstadoPedido
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EntregaServiceTest {
    @Test fun entregaNotificaYTerminaConActividadEnSegundoPlano() {
        val instrumentacion = InstrumentationRegistry.getInstrumentation()
        val contexto = instrumentacion.targetContext
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            instrumentacion.uiAutomation.executeShellCommand("pm grant ${contexto.packageName} android.permission.POST_NOTIFICATIONS").close()
        }
        val app = contexto.applicationContext as PizzeriaApplication
        val sufijo = SystemClock.elapsedRealtime()
        val cliente = app.repositorio.registrarCliente("Entrega $sufijo", "entrega$sufijo@example.com", "569123456789")
        val pedido = app.repositorio.confirmar(cliente, 0, "1")
        app.repositorio.avanzarPedido(pedido.idPedido)
        ActivityScenario.launch(RepartidoresActivity::class.java).use { escenario ->
            escenario.onActivity {
                ContextCompat.startForegroundService(it, Intent(it, EntregaService::class.java)
                    .putExtra("pedido_id", pedido.idPedido).putExtra("automatico", true))
            }
            val limiteInicio = SystemClock.elapsedRealtime() + 5000
            while (pedido.estado != EstadoPedido.EN_CAMINO && SystemClock.elapsedRealtime() < limiteInicio) SystemClock.sleep(100)
            assertEquals(EstadoPedido.EN_CAMINO, pedido.estado)
            escenario.moveToState(Lifecycle.State.CREATED)
            val limite = SystemClock.elapsedRealtime() + 25000
            while (pedido.estado != EstadoPedido.ENTREGADO && SystemClock.elapsedRealtime() < limite) SystemClock.sleep(250)
            assertEquals(EstadoPedido.ENTREGADO, pedido.estado)
            val limiteFin = SystemClock.elapsedRealtime() + 3000
            while (app.seguimiento.value != null && SystemClock.elapsedRealtime() < limiteFin) SystemClock.sleep(100)
            assertNull(app.seguimiento.value)
            assertTrue(contexto.getSystemService(NotificationManager::class.java).activeNotifications.any { it.id == pedido.idPedido })
        }
    }
}
