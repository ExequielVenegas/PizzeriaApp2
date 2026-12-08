package cl.duoc.pizzeriaapp.android

import android.content.Context
import cl.duoc.pizzeriaapp.servicio.*
import org.json.JSONArray
import org.json.JSONObject

class AlmacenLocal(context: Context) {
    private val preferencias = context.getSharedPreferences("pizzeria", Context.MODE_PRIVATE)

    fun cargar(): EstadoGuardado {
        val texto = preferencias.getString("datos", null) ?: return EstadoGuardado()
        return try {
            val raiz = JSONObject(texto)
            val clientes = raiz.getJSONArray("clientes")
            val pedidos = raiz.getJSONArray("pedidos")
            EstadoGuardado(
                List(clientes.length()) { i -> clientes.getJSONObject(i).let {
                    ClienteGuardado(it.getString("nombre"), it.getString("correo"), it.getString("telefono"))
                } },
                List(pedidos.length()) { i -> pedidos.getJSONObject(i).let {
                    val productos = it.getJSONArray("productos")
                    PedidoGuardado(it.getInt("id"), it.getInt("cliente"), List(productos.length()) { j -> productos.getInt(j) },
                        it.getString("fecha"), it.getString("estado"), it.optString("repartidor").takeIf { nombre -> nombre.isNotBlank() })
                } }
            )
        } catch (_: org.json.JSONException) { EstadoGuardado() }
    }

    fun guardar(estado: EstadoGuardado) {
        val clientes = JSONArray()
        estado.clientes.forEach { clientes.put(JSONObject().put("nombre", it.nombre).put("correo", it.correo).put("telefono", it.telefono)) }
        val pedidos = JSONArray()
        estado.pedidos.forEach {
            pedidos.put(JSONObject().put("id", it.id).put("cliente", it.cliente).put("productos", JSONArray(it.productos))
                .put("fecha", it.fecha).put("estado", it.estado).put("repartidor", it.repartidor))
        }
        preferencias.edit().putString("datos", JSONObject().put("clientes", clientes).put("pedidos", pedidos).toString()).apply()
    }
}

