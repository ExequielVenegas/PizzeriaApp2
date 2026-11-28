package cl.duoc.pizzeriaapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.modelo.Producto
import java.text.NumberFormat
import java.util.Locale

private enum class Seccion(val titulo: String) { INICIO("Inicio"), CLIENTES("Clientes"), PRODUCTOS("Productos"), PEDIDOS("Pedidos") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPizzeria(modelo: PizzeriaViewModel = viewModel()) {
    val estado by modelo.estado.observeAsState(EstadoPizzeria())
    var seccion by rememberSaveable { mutableStateOf(Seccion.INICIO) }
    var destino by rememberSaveable { mutableStateOf(Seccion.INICIO) }
    var menuAbierto by remember { mutableStateOf(false) }
    val transicion = remember { MutableTransitionState(false).apply { targetState = true } }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var seleccion by rememberSaveable { mutableStateOf(0) }
    var cantidad by rememberSaveable { mutableStateOf("1") }
    val moneda = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")) }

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
                                            Seccion.PRODUCTOS -> Icons.Default.List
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
            AnimatedVisibility(visible = estado.ocupado, enter = fadeIn(), exit = fadeOut()) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                        Text(estado.mensajeProgreso, style = MaterialTheme.typography.bodyMedium)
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
                            Seccion.INICIO -> {
                                Text("Bienvenidos a la mejor pizzería de la ciudad",
                                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Text("Tu favorita, recién preparada.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Tarjeta {
                                    Text("Resumen de la pizzería", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    FilaResumen("Clientes registrados", estado.clientes.size.toString())
                                    FilaResumen("Pedidos realizados", estado.pedidos.size.toString())
                                    FilaResumen("Último cliente", estado.clientes.lastOrNull()?.nombre ?: "Sin registros")
                                }
                                Button(onClick = modelo::actualizarResumen, enabled = !estado.ocupado,
                                    modifier = Modifier.fillMaxWidth()) { Text("Actualizar resumen") }
                                OutlinedButton(onClick = { navegar(Seccion.CLIENTES) }, modifier = Modifier.fillMaxWidth()) { Text("Gestionar clientes") }
                                OutlinedButton(onClick = { navegar(Seccion.PEDIDOS) }, modifier = Modifier.fillMaxWidth()) { Text("Crear un pedido") }
                            }
                            Seccion.CLIENTES -> {
                                Titulo("Clientes")
                                Campo(nombre, { nombre = it.take(200) }, "Nombre", !estado.ocupado)
                                Campo(correo, { correo = it.take(254) }, "Correo", !estado.ocupado, KeyboardType.Email)
                                Campo(telefono, { telefono = it.take(30) }, "Teléfono", !estado.ocupado, KeyboardType.Phone)
                                Text("Formato del ejercicio: +56 (912) 345-6789", style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { modelo.registrarCliente(nombre, correo, telefono) },
                                    enabled = !estado.ocupado, modifier = Modifier.fillMaxWidth()) { Text("Registrar cliente") }
                                if (estado.clientes.isEmpty()) Text("Todavía no hay clientes registrados.")
                                estado.clientes.forEach { cliente ->
                                    Tarjeta {
                                        Text(cliente.nombre, fontWeight = FontWeight.Bold)
                                        Text(cliente.correo)
                                        Text(cliente.telefono)
                                    }
                                }
                            }
                            Seccion.PRODUCTOS -> {
                                Titulo("Nuestras pizzas")
                                Text("Precios netos. El IVA y los descuentos se calculan al crear el pedido.")
                                modelo.catalogo.forEach { pizza ->
                                    Tarjeta {
                                        Text(pizza.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Text(pizza.ingredientes.keys.joinToString(" · "))
                                        Text(moneda.format(pizza.precio), color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Seccion.PEDIDOS -> {
                                Titulo("Pedidos")
                                if (estado.clientes.isEmpty()) {
                                    Text("Primero registra un cliente para crear su pedido.")
                                    Button(onClick = { navegar(Seccion.CLIENTES) }) { Text("Registrar cliente") }
                                } else {
                                    Text("Cliente del pedido", fontWeight = FontWeight.Bold)
                                    estado.clientes.forEach { cliente ->
                                        FilterChip(
                                            selected = cliente == estado.clienteSeleccionado,
                                            enabled = !estado.ocupado,
                                            onClick = { modelo.seleccionarCliente(cliente) },
                                            label = { Text("${cliente.nombre} · ${cliente.correo}") }
                                        )
                                    }
                                    modelo.catalogo.forEachIndexed { indice, pizza ->
                                        Card(
                                            onClick = { seleccion = indice }, enabled = !estado.ocupado,
                                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.dp, if (seleccion == indice) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                            colors = CardDefaults.cardColors(containerColor = if (seleccion == indice) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                                        ) {
                                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                                RadioButton(selected = seleccion == indice, onClick = null)
                                                Text(pizza.nombre, Modifier.weight(1f).padding(start = 12.dp), fontWeight = FontWeight.Bold)
                                                Text(moneda.format(pizza.precio))
                                            }
                                        }
                                    }
                                    Campo(cantidad, { cantidad = it.take(10) }, "Cantidad (1–100)", !estado.ocupado, KeyboardType.Number)
                                    val propuesta = modelo.cotizar(estado.clienteSeleccionado, seleccion, cantidad)
                                    if (propuesta != null) Tarjeta {
                                        FilaResumen("Subtotal", moneda.format(propuesta.subtotal))
                                        FilaResumen("Descuento", moneda.format(propuesta.descuento))
                                        FilaResumen("IVA · 19%", moneda.format(propuesta.impuestos))
                                        HorizontalDivider()
                                        FilaResumen("Total", moneda.format(propuesta.calcularTotal()))
                                    }
                                    Text("15% de descuento en pizzas · 1–30 nov. 2026. Aplicamos el mayor beneficio entre promoción y descuento por cantidad.",
                                        style = MaterialTheme.typography.bodySmall)
                                    Button(onClick = { modelo.confirmarPedido(seleccion, cantidad) },
                                        enabled = propuesta != null && !estado.ocupado,
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Confirmar pedido") }
                                }
                                Titulo("Pedidos registrados")
                                if (estado.pedidos.isEmpty()) Text("Todavía no hay pedidos.")
                                estado.pedidos.asReversed().forEach { pedido ->
                                    Tarjeta {
                                        Text("Pedido #${pedido.idPedido} · ${pedido.cliente.nombre}", fontWeight = FontWeight.Bold)
                                        Text("${pedido.productos.size} pizzas · ${pedido.estado.etiqueta}")
                                        Text(moneda.format(pedido.calcularTotal()), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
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

@Composable
private fun Titulo(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun Campo(valor: String, cambiar: (String) -> Unit, etiqueta: String, habilitado: Boolean, teclado: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value = valor, onValueChange = cambiar, label = { Text(etiqueta) },
        enabled = habilitado, singleLine = true, modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = teclado), shape = RoundedCornerShape(16.dp))
}

@Composable
private fun Tarjeta(contenido: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = contenido)
    }
}

@Composable
private fun FilaResumen(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(valor, fontWeight = FontWeight.Bold)
    }
}
