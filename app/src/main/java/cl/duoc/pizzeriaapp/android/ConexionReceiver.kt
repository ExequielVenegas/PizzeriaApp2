package cl.duoc.pizzeriaapp.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import cl.duoc.pizzeriaapp.PizzeriaApplication
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ConexionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ConnectivityManager.CONNECTIVITY_ACTION) return
        val gestor = context.getSystemService(ConnectivityManager::class.java)
        val wifi = gestor.allNetworks.any { red ->
            gestor.getNetworkCapabilities(red)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
        val hora = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        (context.applicationContext as PizzeriaApplication).informarConexion(
            if (wifi) "Wi-Fi conectado ($hora). Pedidos locales disponibles para exportar."
            else "Sin conexión Wi-Fi ($hora). Puedes seguir trabajando con los datos locales."
        )
    }
}
