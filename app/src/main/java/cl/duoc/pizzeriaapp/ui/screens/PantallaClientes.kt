package cl.duoc.pizzeriaapp.ui.screens

import cl.duoc.pizzeriaapp.ui.viewmodel.*
import cl.duoc.pizzeriaapp.ui.components.*

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun ColumnScope.PantallaClientes(estado: EstadoRegistro, nombre: (String) -> Unit, correo: (String) -> Unit, telefono: (String) -> Unit, registrar: () -> Unit) {


    Titulo("Clientes")
    Campo(estado.nombre, nombre, "Nombre", !estado.ocupado)
    Campo(estado.correo, correo, "Correo", !estado.ocupado, KeyboardType.Email)
    Campo(estado.telefono, telefono, "Teléfono", !estado.ocupado, KeyboardType.Phone)
    Text("Formato del ejercicio: +56 (912) 345-6789", style = MaterialTheme.typography.bodySmall)
    Button(onClick = registrar,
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


