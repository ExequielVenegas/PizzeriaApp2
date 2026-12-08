package cl.duoc.pizzeriaapp.android

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import cl.duoc.pizzeriaapp.PizzeriaApplication
import cl.duoc.pizzeriaapp.modelo.EstadoPedido
import kotlinx.coroutines.*

class EntregaService : Service() {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var trabajo: Job? = null
    private val app get() = application as PizzeriaApplication

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getIntExtra("pedido_id", -1) ?: -1
        val notificacion = Notificaciones.construir(this, id, "Preparando seguimiento de demostración...", true)
        if (Build.VERSION.SDK_INT >= 34) startForeground(Notificaciones.SERVICIO, notificacion, ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE)
        else startForeground(Notificaciones.SERVICIO, notificacion)
        if (trabajo?.isActive == true) return START_NOT_STICKY
        trabajo = alcance.launch {
            app.informarSeguimiento(id)
            try {
                val pedido = app.repositorio.consultarPedidos().find { it.idPedido == id }
                    ?: throw IllegalArgumentException("Pedido no encontrado.")
                if (intent?.getBooleanExtra("automatico", false) == true) {
                    require(pedido.estado == EstadoPedido.LISTO) { "El pedido debe estar listo." }
                    app.repositorio.avanzarPedido(id)
                    Notificaciones.avisar(this@EntregaService, id, "Tu pedido está en camino.")
                    delay(15_000)
                    if (pedido.estado == EstadoPedido.EN_CAMINO) app.repositorio.avanzarPedido(id)
                    Notificaciones.avisar(this@EntregaService, id, "Tu pedido ha llegado. ¡Buen provecho!")
                } else {
                    when (pedido.estado) {
                        EstadoPedido.EN_CAMINO -> Notificaciones.avisar(this@EntregaService, id, "Tu pedido está en camino.")
                        EstadoPedido.ENTREGADO -> Notificaciones.avisar(this@EntregaService, id, "Tu pedido ha llegado. ¡Buen provecho!")
                        else -> Unit
                    }
                }
            } catch (error: IllegalArgumentException) {
                Notificaciones.avisar(this@EntregaService, id, error.message ?: "No se pudo seguir el pedido.")
            } finally {
                app.informarSeguimiento(null)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int) { stopSelf() }
    override fun onTimeout(startId: Int, fgsType: Int) { stopSelf() }
    override fun onDestroy() {
        trabajo?.cancel()
        app.informarSeguimiento(null)
        alcance.cancel()
        super.onDestroy()
    }
}
