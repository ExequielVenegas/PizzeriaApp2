package cl.duoc.pizzeriaapp

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.pizzeriaapp.android.ConexionReceiver
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComponentesAndroidTest {
    private val contexto get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun proveedorConsultaExportaYRechazaEscrituras() {
        val consulta = Uri.parse("content://cl.duoc.pizzeriaapp.pedidos/pedidos")
        contexto.contentResolver.query(consulta, arrayOf("_id", "cliente", "estado"), null, null, null)!!.use {
            assertEquals(listOf("_id", "cliente", "estado"), it.columnNames.toList())
        }
        contexto.contentResolver.openInputStream(Uri.parse("content://cl.duoc.pizzeriaapp.pedidos/export/pedidos.csv"))!!.use {
            assertTrue(it.bufferedReader().readText().startsWith("id,cliente,estado,total,productos"))
        }
        assertThrows(UnsupportedOperationException::class.java) { contexto.contentResolver.insert(consulta, ContentValues()) }
    }

    @Test fun enlaceExternoAbrePedidosActivity() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("pizzeria://pedido/1")).setPackage(contexto.packageName)
        val actividad = contexto.packageManager.resolveActivity(intent, 0)
        assertEquals(PedidosActivity::class.java.name, actividad?.activityInfo?.name)
        ActivityScenario.launch<PedidosActivity>(intent).use { escenario ->
            escenario.onActivity { assertEquals("pedido", it.intent.data?.host) }
        }
    }

    @Test fun receptorReflejaElEstadoDeConectividad() {
        val app = contexto.applicationContext as PizzeriaApplication
        ConexionReceiver().onReceive(contexto, Intent(android.net.ConnectivityManager.CONNECTIVITY_ACTION))
        assertTrue(app.conexion.value.contains("Wi-Fi"))
    }
}
