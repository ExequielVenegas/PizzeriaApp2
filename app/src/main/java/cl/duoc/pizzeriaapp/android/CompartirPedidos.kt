package cl.duoc.pizzeriaapp.android

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri

fun compartirPedidos(context: Context, id: Int? = null) {
    val uri = Uri.parse("content://${context.packageName}.pedidos/export/${id ?: "pedidos"}.csv")
    val compartir = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, if (id == null) "Pedidos de Pizzería Duoc" else "Pedido #$id")
        putExtra(Intent.EXTRA_TEXT, if (id == null) "Listado de pedidos de Pizzería Duoc." else "Consulta tu pedido: pizzeria://pedido/$id")
        clipData = ClipData.newRawUri("Pedidos", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(compartir, "Compartir pedidos"))
}
