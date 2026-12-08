package cl.duoc.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.modelo.EstadoPedido
import cl.duoc.pizzeriaapp.ui.components.*
import cl.duoc.pizzeriaapp.ui.viewmodel.EstadoRegistro

@Composable
fun PantallaRepartidores(estado: EstadoRegistro, seguimiento: Int?, iniciar: (Int) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Titulo("Seguimiento de repartidores")
                Text("Camila y Diego entregan los pedidos según disponibilidad.")
                Text("Demostración local: un pedido listo pasa a en camino y se entrega 15 segundos después. Puedes dejar la app en segundo plano.")
                if (seguimiento != null) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Servicio activo: pedido #$seguimiento")
                }
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (estado.pedidos.isEmpty()) Text("Registra un pedido y avanza su estado hasta Listo.")
            }
        }
        items(estado.pedidos.size, key = { estado.pedidos[it].id }) { indice ->
            val pedido = estado.pedidos[indice]
            Tarjeta {
                Text(pedido.titulo)
                Text(pedido.detalle)
                if (pedido.estado == EstadoPedido.LISTO) {
                    Button(onClick = { iniciar(pedido.id) }, enabled = seguimiento == null && !estado.ocupado) { Text("Iniciar entrega de demostración") }
                }
            }
        }
    }
}
