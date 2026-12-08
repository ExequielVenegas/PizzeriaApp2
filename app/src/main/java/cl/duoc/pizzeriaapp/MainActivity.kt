package cl.duoc.pizzeriaapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.*
import cl.duoc.pizzeriaapp.ui.screens.PantallaPizzeria
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme

open class PizzeriaActivity : ComponentActivity() {
    protected open val pagina = "INICIO"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val pedido = intent.data?.takeIf { it.scheme == "pizzeria" && it.host == "pedido" }?.lastPathSegment?.toIntOrNull()
            ?: intent.getIntExtra("pedido_id", -1).takeIf { it > 0 }
        setContent {
            var permiso by remember { mutableStateOf(Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) }
            val solicitar = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permiso = it }
            PizzeriaAppTheme {
                PantallaPizzeria(pagina, pedido, permiso) {
                    if (Build.VERSION.SDK_INT >= 33) solicitar.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }
}

class MainActivity : PizzeriaActivity()
class ClientesActivity : PizzeriaActivity() { override val pagina = "CLIENTES" }
class ProductosActivity : PizzeriaActivity() { override val pagina = "PRODUCTOS" }
class PedidosActivity : PizzeriaActivity() { override val pagina = "PEDIDOS" }
class RepartidoresActivity : PizzeriaActivity() { override val pagina = "REPARTIDORES" }
