package cl.duoc.pizzeriaapp.ui.screens

import cl.duoc.pizzeriaapp.ui.viewmodel.*
import cl.duoc.pizzeriaapp.ui.components.*

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ColumnScope.PantallaProductos(productos: EstadoConsulta) {
    val moneda = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")) }

    Titulo("Nuestras pizzas")
    Text("Precios netos. El IVA y los descuentos se calculan al crear el pedido.")
    productos.productos.forEach { pizza ->
        Tarjeta {
            Text(pizza.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(pizza.ingredientes.keys.joinToString(" · "))
            Text(moneda.format(pizza.precio), color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }

}


