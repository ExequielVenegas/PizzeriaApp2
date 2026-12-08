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
fun PantallaPedidos(
    estado: EstadoRegistro, productos: EstadoConsulta,
    elegirCliente: (cl.duoc.pizzeriaapp.modelo.Cliente) -> Unit, elegirProducto: (Int) -> Unit,
    cantidad: (String) -> Unit, confirmar: () -> Unit, registrar: () -> Unit,
    avanzar: (Int) -> Unit, cancelar: (Int) -> Unit, compartir: (Int?) -> Unit,
    pedidoDestacado: Int?
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FormularioPedido(estado, productos, elegirCliente, elegirProducto, cantidad, confirmar, registrar)
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (estado.resultado.isNotBlank()) Text(estado.resultado, style = MaterialTheme.typography.bodySmall)
                if (pedidoDestacado != null) Text(
                    if (estado.pedidos.any { it.id == pedidoDestacado }) "Pedido solicitado: #$pedidoDestacado"
                    else "No existe el pedido #$pedidoDestacado en este dispositivo.",
                    color = MaterialTheme.colorScheme.primary
                )
                Titulo("Pedidos registrados")
                OutlinedButton(onClick = { compartir(null) }, enabled = estado.pedidos.isNotEmpty()) { Text("Exportar pedidos CSV") }
                if (estado.pedidos.isEmpty()) Text("Todavía no hay pedidos.")
            }
        }
        items(estado.pedidos.size, key = { estado.pedidos[it].id }) { indice ->
            val pedido = estado.pedidos[indice]
            Tarjeta {
                Text(pedido.titulo, fontWeight = FontWeight.Bold)
                Text(pedido.detalle)
                Text(pedido.total, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                if (pedido.estado !in setOf(cl.duoc.pizzeriaapp.modelo.EstadoPedido.ENTREGADO, cl.duoc.pizzeriaapp.modelo.EstadoPedido.CANCELADO)) {
                    Button(onClick = { avanzar(pedido.id) }, enabled = !estado.ocupado) { Text("Actualizar estado") }
                }
                if (pedido.estado in setOf(cl.duoc.pizzeriaapp.modelo.EstadoPedido.EN_PREPARACION, cl.duoc.pizzeriaapp.modelo.EstadoPedido.LISTO)) {
                    OutlinedButton(onClick = { cancelar(pedido.id) }, enabled = !estado.ocupado) { Text("Cancelar pedido") }
                }
                TextButton(onClick = { compartir(pedido.id) }) { Text("Compartir pedido") }
            }
        }
    }
}

@Composable
private fun ColumnScope.FormularioPedido(
    estado: EstadoRegistro, productos: EstadoConsulta,
    elegirCliente: (cl.duoc.pizzeriaapp.modelo.Cliente) -> Unit, elegirProducto: (Int) -> Unit,
    cantidad: (String) -> Unit, confirmar: () -> Unit, registrar: () -> Unit
) {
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
        Campo(estado.cantidad, cantidad, "Cantidad (1–100)", !estado.ocupado, KeyboardType.Number, estado.errorCantidad)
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

}
