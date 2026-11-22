package cl.duoc.pizzeriaapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.pizzeriaapp.modelo.*
import cl.duoc.pizzeriaapp.servicio.Pizzeria
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    Text(
        text = "Bienvenidos a la mejor pizzería de la ciudad",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun PantallaPizzeria() {
    val modelo: cl.duoc.pizzeriaapp.ui.PizzeriaViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val estado by modelo.estado.observeAsState(cl.duoc.pizzeriaapp.ui.EstadoPizzeria())
    val catalogo = modelo.catalogo
    var seleccion by rememberSaveable { mutableStateOf(0) }
    var cantidad by rememberSaveable { mutableStateOf("1") }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    val propuesta = modelo.cotizar(estado.clienteSeleccionado, seleccion, cantidad)
    val valida = cantidad.toIntOrNull()?.let { it in 1..100 } == true
    val unidades = cantidad.toIntOrNull()
    val moneda = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")) }
    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("PIZZERÍA DUOC", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                    Text("Retiro en local", Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium)
                }
            }
            Greeting()
            Text("Tu favorita, recién preparada.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Resumen de la pizzería", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    FilaResumen("Clientes registrados", estado.clientes.size.toString())
                    FilaResumen("Pedidos realizados", estado.pedidos.size.toString())
                    FilaResumen("Último cliente", estado.clientes.lastOrNull()?.nombre ?: "Sin registros")
                }
            }
            Text("Registrar cliente", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it.take(200) }, label = { Text("Nombre") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = correo, onValueChange = { correo = it.take(254) }, label = { Text("Correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = telefono, onValueChange = { telefono = it.take(30) }, label = { Text("Teléfono") },
                supportingText = { Text("Formato del ejercicio: +56 (912) 345-6789") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )
            OutlinedButton(
                onClick = { modelo.registrarCliente(nombre, correo, telefono) },
                enabled = !estado.ocupado, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Registrar cliente") }
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (estado.clientes.isNotEmpty()) {
                Text("Cliente del pedido", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                estado.clientes.forEach { cliente ->
                    FilterChip(
                        selected = cliente == estado.clienteSeleccionado,
                        onClick = { modelo.seleccionarCliente(cliente) },
                        label = { Text("${cliente.nombre} · ${cliente.correo}") }
                    )
                }
            } else {
                Text("Registra un cliente para realizar su primer pedido.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Text("Elige tu pizza", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            val descripciones = listOf("Queso y tomate · un clásico", "Queso y pepperoni · llena de sabor", "Queso y tomate · una opción ligera")
            catalogo.forEachIndexed { indice, pizza ->
                val elegida = seleccion == indice
                Card(
                    onClick = { seleccion = indice },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (elegida) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(if (elegida) 2.dp else 1.dp,
                        if (elegida) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = elegida, onClick = null)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(pizza.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(descripciones[indice], style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(moneda.format(pizza.precio), style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
            OutlinedTextField(
                value = cantidad,
                onValueChange = { cantidad = it.take(10) },
                label = { Text("¿Cuántas pizzas?") },
                supportingText = { Text(if (valida) "Puedes pedir de 1 a 100 pizzas." else "Ingresa un número entero entre 1 y 100.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                isError = !valida,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (propuesta != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Tu pedido", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FilaResumen("$unidades × ${catalogo[seleccion].nombre}", moneda.format(propuesta.subtotal))
                        FilaResumen("Descuento", "− ${moneda.format(propuesta.descuento)}")
                        FilaResumen("IVA · 19%", moneda.format(propuesta.impuestos))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(moneda.format(propuesta.calcularTotal()), style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            Text("15% de descuento en pizzas · 1–30 nov. 2026",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Aplicamos el mayor beneficio entre promoción y descuento por cantidad.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                enabled = propuesta != null && !estado.ocupado,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp),
                onClick = { modelo.confirmarPedido(seleccion, cantidad) }
            ) { Text("Confirmar pedido", fontWeight = FontWeight.Bold) }

            if (estado.resultado.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Última operación", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(estado.resultado, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Datos de esta sesión · Se conservan al girar la pantalla y se reinician al cerrar la aplicación.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FilaResumen(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PizzeriaAppTheme { PantallaPizzeria() }
}


