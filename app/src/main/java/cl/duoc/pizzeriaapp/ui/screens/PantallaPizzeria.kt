package cl.duoc.pizzeriaapp.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.*
import cl.duoc.pizzeriaapp.android.*
import cl.duoc.pizzeriaapp.ui.components.*
import cl.duoc.pizzeriaapp.ui.viewmodel.*

private enum class Seccion(val titulo: String) {
    INICIO("Inicio"), CLIENTES("Clientes"), PRODUCTOS("Productos"), PEDIDOS("Pedidos"), REPARTIDORES("Repartidores")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPizzeria(pagina: String = "INICIO", pedidoInicial: Int? = null, permisoNotificaciones: Boolean = true, solicitarPermiso: () -> Unit = {}) {
    val context = LocalContext.current
    val app = context.applicationContext as PizzeriaApplication
    val inicio: MainViewModel = viewModel(factory = app.fabrica)
    val registro: RegistroViewModel = viewModel(factory = app.fabrica)
    val consulta: ConsultaViewModel = viewModel(factory = app.fabrica)
    val resumen by inicio.estado.observeAsState(EstadoInicio())
    val estado by registro.estado.observeAsState(EstadoRegistro())
    val productos by consulta.estado.observeAsState(EstadoConsulta())
    val conexion by app.conexion.collectAsState()
    val seguimiento by app.seguimiento.collectAsState()
    val seccion = Seccion.valueOf(pagina)
    var destino by remember { mutableStateOf(seccion) }
    var menu by remember { mutableStateOf(false) }
    var mensajeAndroid by remember { mutableStateOf<String?>(null) }
    val transicion = remember { MutableTransitionState(false).apply { targetState = true } }

    fun navegar(nueva: Seccion) {
        menu = false
        if (nueva != seccion) {
            destino = nueva
            transicion.targetState = false
        }
    }

    LaunchedEffect(destino, transicion.isIdle, transicion.currentState) {
        if (destino != seccion && transicion.isIdle && !transicion.currentState) {
            val clase = when (destino) {
                Seccion.INICIO -> MainActivity::class.java
                Seccion.CLIENTES -> ClientesActivity::class.java
                Seccion.PRODUCTOS -> ProductosActivity::class.java
                Seccion.PEDIDOS -> PedidosActivity::class.java
                Seccion.REPARTIDORES -> RepartidoresActivity::class.java
            }
            context.startActivity(Intent(context, clase).apply {
                if (destino == Seccion.INICIO) addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
            destino = seccion
            transicion.targetState = true
        }
    }

    fun compartir(id: Int?) {
        try { compartirPedidos(context, id) }
        catch (_: android.content.ActivityNotFoundException) { mensajeAndroid = "No hay aplicaciones disponibles para compartir." }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Pizzería Duoc", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                if (seccion != Seccion.INICIO) IconButton(onClick = { (context as? Activity)?.finish() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.Menu, contentDescription = "Abrir menú") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        Seccion.entries.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion.titulo) }, onClick = { navegar(opcion) },
                                leadingIcon = {
                                    Icon(when(opcion) {
                                        Seccion.INICIO -> Icons.Default.Home
                                        Seccion.CLIENTES -> Icons.Default.Person
                                        Seccion.PRODUCTOS -> Icons.AutoMirrored.Filled.List
                                        Seccion.PEDIDOS -> Icons.Default.ShoppingCart
                                        Seccion.REPARTIDORES -> Icons.Default.Place
                                    }, contentDescription = null)
                                }
                            )
                        }
                    }
                }
            }
        )
    }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            AnimatedVisibility(estado.ocupado || resumen.ocupado, enter = fadeIn(), exit = fadeOut()) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                        Text(if (resumen.ocupado) "Generando resumen..." else estado.mensajeProgreso)
                    }
                }
            }
            if (!permisoNotificaciones) TextButton(onClick = solicitarPermiso, modifier = Modifier.fillMaxWidth()) { Text("Activar notificaciones de pedidos") }
            mensajeAndroid?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            AnimatedVisibility(visibleState = transicion, enter = fadeIn(tween(250)), exit = fadeOut(tween(180)), modifier = Modifier.weight(1f)) {
                when(seccion) {
                    Seccion.PEDIDOS -> PantallaPedidos(
                        estado, productos, registro::seleccionarCliente, registro::seleccionarProducto,
                        registro::cambiarCantidad, registro::confirmarPedido, { navegar(Seccion.CLIENTES) },
                        registro::avanzarPedido, registro::cancelarPedido, ::compartir, pedidoInicial
                    )
                    Seccion.REPARTIDORES -> PantallaRepartidores(estado, seguimiento) { id ->
                        if (!permisoNotificaciones) solicitarPermiso()
                        else try {
                            ContextCompat.startForegroundService(context, Intent(context, EntregaService::class.java)
                                .putExtra("pedido_id", id).putExtra("automatico", true))
                        } catch (_: IllegalStateException) { mensajeAndroid = "Inicia el seguimiento con la aplicación visible." }
                    }
                    else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        when(seccion) {
                            Seccion.INICIO -> {
                                PantallaInicio(resumen, inicio::actualizarResumen, { navegar(Seccion.CLIENTES) },
                                    { navegar(Seccion.PEDIDOS) }, { navegar(Seccion.REPARTIDORES) })
                                Tarjeta {
                                    Titulo("Conectividad")
                                    Text(conexion)
                                    Text("El receptor se actualiza al cambiar la conexión Wi-Fi.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Seccion.CLIENTES -> PantallaClientes(estado, registro::cambiarNombre, registro::cambiarCorreo, registro::cambiarTelefono, registro::registrarCliente)
                            Seccion.PRODUCTOS -> PantallaProductos(productos)
                            else -> Unit
                        }
                        estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (estado.resultado.isNotBlank()) Tarjeta {
                            Text("Última operación", fontWeight = FontWeight.Bold)
                            Text(estado.resultado, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
