package cl.duoc.pizzeriaapp.ui.screens

import cl.duoc.pizzeriaapp.ui.viewmodel.*
import cl.duoc.pizzeriaapp.ui.components.*

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private enum class Seccion(val titulo: String) { INICIO("Inicio"), CLIENTES("Clientes"), PRODUCTOS("Productos"), PEDIDOS("Pedidos") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPizzeria() {
    val aplicacion = androidx.compose.ui.platform.LocalContext.current.applicationContext as cl.duoc.pizzeriaapp.PizzeriaApplication
    val inicio: MainViewModel = viewModel(factory = aplicacion.fabrica)
    val modelo: RegistroViewModel = viewModel(factory = aplicacion.fabrica)
    val consulta: ConsultaViewModel = viewModel(factory = aplicacion.fabrica)
    val resumen by inicio.estado.observeAsState(EstadoInicio())
    val productos by consulta.estado.observeAsState(EstadoConsulta())
    val estado by modelo.estado.observeAsState(EstadoRegistro())
    var seccion by rememberSaveable { mutableStateOf(Seccion.INICIO) }
    var destino by rememberSaveable { mutableStateOf(Seccion.INICIO) }
    var menuAbierto by remember { mutableStateOf(false) }
    val transicion = remember { MutableTransitionState(false).apply { targetState = true } }

    fun navegar(nueva: Seccion) {
        destino = nueva
        menuAbierto = false
    }

    LaunchedEffect(destino, transicion.isIdle, transicion.currentState) {
        if (destino != seccion) {
            transicion.targetState = false
            if (transicion.isIdle && !transicion.currentState) {
                seccion = destino
                transicion.targetState = true
            }
        } else if (transicion.isIdle && !transicion.currentState) {
            transicion.targetState = true
        }
    }
    BackHandler(enabled = destino != Seccion.INICIO) { navegar(Seccion.INICIO) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pizzería Duoc", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) { Icon(Icons.Default.Menu, contentDescription = "Abrir menú") }
                        DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                            Seccion.entries.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion.titulo) },
                                    onClick = { navegar(opcion) },
                                    leadingIcon = {
                                        Icon(when (opcion) {
                                            Seccion.INICIO -> Icons.Default.Home
                                            Seccion.CLIENTES -> Icons.Default.Person
                                            Seccion.PRODUCTOS -> Icons.AutoMirrored.Filled.List
                                            Seccion.PEDIDOS -> Icons.Default.ShoppingCart
                                        }, contentDescription = null)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            AnimatedVisibility(visible = estado.ocupado || resumen.ocupado, enter = fadeIn(), exit = fadeOut()) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                        Text(if (resumen.ocupado) "Generando resumen..." else estado.mensajeProgreso, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            AnimatedVisibility(
                visibleState = transicion,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(180))
            ) {
                key(seccion) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (seccion) {
                            Seccion.INICIO -> PantallaInicio(resumen, inicio::actualizarResumen, { navegar(Seccion.CLIENTES) }, { navegar(Seccion.PEDIDOS) })
                            Seccion.CLIENTES -> PantallaClientes(estado, modelo::cambiarNombre, modelo::cambiarCorreo, modelo::cambiarTelefono, modelo::registrarCliente)
                            Seccion.PRODUCTOS -> PantallaProductos(productos)
                            Seccion.PEDIDOS -> PantallaPedidos(estado, productos, modelo::seleccionarCliente, modelo::seleccionarProducto, modelo::cambiarCantidad, modelo::confirmarPedido, { navegar(Seccion.CLIENTES) })
                        }
                        AnimatedVisibility(visible = estado.error != null, enter = fadeIn(), exit = fadeOut()) {
                            Text(estado.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        }
                        AnimatedVisibility(visible = estado.resultado.isNotBlank(), enter = fadeIn(), exit = fadeOut()) {
                            Tarjeta {
                                Text("Última operación", fontWeight = FontWeight.Bold)
                                Text(estado.resultado, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}


