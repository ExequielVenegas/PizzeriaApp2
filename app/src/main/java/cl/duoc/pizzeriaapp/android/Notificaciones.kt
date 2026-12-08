package cl.duoc.pizzeriaapp.android

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.MainActivity
import cl.duoc.pizzeriaapp.PedidosActivity

object Notificaciones {
    const val CANAL = "estados_pedidos"
    const val SERVICIO = 9000

    fun crearCanales(context: Context) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CANAL, "Estado de pedidos", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    fun construir(context: Context, id: Int, texto: String, permanente: Boolean = false): Notification {
        val destino = PendingIntent.getActivity(context, id,
            Intent(context, PedidosActivity::class.java).putExtra("pedido_id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pizzería Duoc · Pedido #$id")
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(destino).setAutoCancel(!permanente).setOngoing(permanente).build()
    }

    fun avisar(context: Context, id: Int, texto: String) {
        if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            context.getSystemService(NotificationManager::class.java).notify(id, construir(context, id, texto))
        }
    }
}
