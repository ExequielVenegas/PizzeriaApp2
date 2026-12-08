package cl.duoc.pizzeriaapp.ui.screens

import cl.duoc.pizzeriaapp.ui.viewmodel.*
import cl.duoc.pizzeriaapp.ui.components.*

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun ColumnScope.PantallaInicio(resumen: EstadoInicio, actualizar: () -> Unit, clientes: () -> Unit, pedidos: () -> Unit, repartidores: () -> Unit) {


    androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(cl.duoc.pizzeriaapp.R.drawable.logo_pizzeria), contentDescription = "Logotipo de Pizzería Duoc", modifier = Modifier.size(88.dp))
    Text("Bienvenidos a la mejor pizzería de la ciudad",
        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Text("Tu favorita, recién preparada.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    Tarjeta {
        Text("Resumen de la pizzería", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        FilaResumen("Clientes registrados", resumen.clientes.toString())
        FilaResumen("Pedidos realizados", resumen.pedidos.toString())
        FilaResumen("Último cliente", resumen.ultimoCliente)
    }
    Button(onClick = actualizar, enabled = !resumen.ocupado,
        modifier = Modifier.fillMaxWidth()) { Text("Actualizar resumen") }
    OutlinedButton(onClick = clientes, modifier = Modifier.fillMaxWidth()) { Text("Gestionar clientes") }
    OutlinedButton(onClick = pedidos, modifier = Modifier.fillMaxWidth()) { Text("Crear un pedido") }
    OutlinedButton(onClick = repartidores, modifier = Modifier.fillMaxWidth()) { Text("Seguimiento de repartidores") }

}



