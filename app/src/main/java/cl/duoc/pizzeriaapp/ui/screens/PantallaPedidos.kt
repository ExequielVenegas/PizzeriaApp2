package cl.duoc.pizzeriaapp.ui.screens

import cl.duoc.pizzeriaapp.ui.viewmodel.*
import cl.duoc.pizzeriaapp.ui.components.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ColumnScope.PantallaPedidos(estado: EstadoRegistro, productos: EstadoConsulta, elegirCliente: (cl.duoc.pizzeriaapp.modelo.Cliente) -> Unit, elegirProducto: (Int) -> Unit, cantidad: (String) -> Unit, confirmar: () -> Unit, registrar: () -> Unit) {
    val moneda = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")) }

    Titulo("Pedidos")
    if (estado.clientes.isEmpty()) {
        Text("Primero registra un cliente para crear su pedido.")
        Button(onClick = registrar) { Text("Registrar cliente") }
    } else {
        Text("Cliente del pedido", fontWeight = FontWeight.Bold)
        estado.clientes.forEach { cliente ->
            FilterChip(
                selected = cliente == estado.clienteSeleccionado,
                enabled = !estado.ocupado,
                onClick = { elegirCliente(cliente) },
                label = { Text("${cliente.nombre} · ${cliente.correo}") }
            )
        }
        productos.productos.forEachIndexed { indice, pizza ->
            Card(
                onClick = { elegirProducto(indice) }, enabled = !estado.ocupado,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (estado.producto == indice) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = if (estado.producto == indice) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = estado.producto == indice, onClick = null)
                    Text(pizza.nombre, Modifier.weight(1f).padding(start = 12.dp), fontWeight = FontWeight.Bold)
                    Text(moneda.format(pizza.precio))
                }
            }
        }
        Campo(estado.cantidad, cantidad, "Cantidad (1–100)", !estado.ocupado, KeyboardType.Number)
        val propuesta = estado.cotizacion
        if (propuesta != null) Tarjeta {
            FilaResumen("Subtotal", propuesta.subtotal)
            FilaResumen("Descuento", propuesta.descuento)
            FilaResumen("IVA · 19%", propuesta.impuestos)
            HorizontalDivider()
            FilaResumen("Total", propuesta.total)
        }
        Text("15% de descuento en pizzas · 1–30 nov. 2026. Aplicamos el mayor beneficio entre promoción y descuento por cantidad.",
            style = MaterialTheme.typography.bodySmall)
        Button(onClick = confirmar,
            enabled = propuesta != null && !estado.ocupado,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Confirmar pedido") }
    }
    Titulo("Pedidos registrados")
    if (estado.pedidos.isEmpty()) Text("Todavía no hay pedidos.")
    estado.pedidos.forEach { pedido ->
        Tarjeta {
            Text(pedido.titulo, fontWeight = FontWeight.Bold)
            Text(pedido.detalle)
            Text(pedido.total, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }

}


