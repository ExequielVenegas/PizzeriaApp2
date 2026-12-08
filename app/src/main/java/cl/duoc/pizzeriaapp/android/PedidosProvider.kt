package cl.duoc.pizzeriaapp.android

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import cl.duoc.pizzeriaapp.PizzeriaApplication
import java.io.FileNotFoundException
import kotlin.concurrent.thread

class PedidosProvider : ContentProvider() {
    private val app get() = requireNotNull(context).applicationContext as PizzeriaApplication
    private val columnas = arrayOf("_id", "cliente", "estado", "total", "productos")

    override fun onCreate() = true

    private fun pedidos(uri: Uri) = app.repositorio.consultarPedidos().let { todos ->
        val ultimo = uri.lastPathSegment.orEmpty().removeSuffix(".csv")
        val id = ultimo.toIntOrNull()
        if (id != null) todos.filter { it.idPedido == id } else todos
    }

    override fun getType(uri: Uri): String = when (uri.pathSegments.firstOrNull()) {
        "export" -> "text/csv"
        "pedidos" -> if (uri.pathSegments.size == 1) "vnd.android.cursor.dir/vnd.cl.duoc.pedido" else "vnd.android.cursor.item/vnd.cl.duoc.pedido"
        else -> throw IllegalArgumentException("URI desconocida.")
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor {
        require(uri.pathSegments.firstOrNull() == "pedidos" && uri.pathSegments.size in 1..2) { "URI desconocida." }
        if (uri.pathSegments.size == 2) require(uri.lastPathSegment?.toIntOrNull() != null) { "Identificador inválido." }
        require(selection == null && selectionArgs == null && sortOrder == null) { "Consulta no admitida." }
        val solicitadas = projection?.toList()?.toTypedArray() ?: columnas
        require(solicitadas.all { it in columnas }) { "Columna desconocida." }
        return MatrixCursor(solicitadas).apply {
            pedidos(uri).forEach { pedido ->
                val fila = mapOf<String, Any>(
                    "_id" to pedido.idPedido, "cliente" to pedido.cliente.nombre, "estado" to pedido.estado.etiqueta,
                    "total" to pedido.calcularTotal().toPlainString(), "productos" to pedido.productos.joinToString { it.nombre }
                )
                addRow(solicitadas.map { fila[it] }.toTypedArray())
            }
            setNotificationUri(app.contentResolver, Uri.parse("content://${app.packageName}.pedidos/pedidos"))
        }
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (mode != "r" || uri.pathSegments.size != 2 || uri.pathSegments.first() != "export")
            throw FileNotFoundException("Solo se permite exportar en lectura.")
        val nombre = uri.lastPathSegment.orEmpty()
        if (nombre != "pedidos.csv" && nombre.removeSuffix(".csv").toIntOrNull() == null) throw FileNotFoundException("Archivo desconocido.")
        fun celda(valor: String): String {
            val seguro = if (valor.firstOrNull() in listOf('=', '+', '-', '@')) "'$valor" else valor
            return "\"" + seguro.replace("\"", "\"\"") + "\""
        }
        val csv = buildString {
            appendLine("id,cliente,estado,total,productos")
            pedidos(uri).forEach {
                appendLine(listOf(it.idPedido.toString(), it.cliente.nombre, it.estado.etiqueta,
                    it.calcularTotal().toPlainString(), it.productos.joinToString { producto -> producto.nombre }).joinToString(",", transform = ::celda))
            }
        }
        val tuberia = ParcelFileDescriptor.createPipe()
        thread(name = "exportar-pedidos") {
            try { ParcelFileDescriptor.AutoCloseOutputStream(tuberia[1]).bufferedWriter(Charsets.UTF_8).use { it.write(csv) } }
            catch (_: java.io.IOException) { tuberia[1].close() }
        }
        return tuberia[0]
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri = throw UnsupportedOperationException("Proveedor de solo lectura.")
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = throw UnsupportedOperationException("Proveedor de solo lectura.")
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = throw UnsupportedOperationException("Proveedor de solo lectura.")
}
