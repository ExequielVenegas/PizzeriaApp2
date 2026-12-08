package cl.duoc.pizzeriaapp

import android.app.Application
import android.content.IntentFilter
import android.net.ConnectivityManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.pizzeriaapp.servicio.PizzeriaRepository
import cl.duoc.pizzeriaapp.servicio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.ui.viewmodel.*
import cl.duoc.pizzeriaapp.android.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PizzeriaApplication : Application() {
    val repositorio: PizzeriaRepository by lazy {
        val almacen = AlmacenLocal(this)
        RepositorioPizzeria(almacen.cargar(), almacen::guardar)
    }
    val fabrica by lazy { PizzeriaViewModelFactory(repositorio) { pedido ->
        if (pedido.estado in setOf(cl.duoc.pizzeriaapp.modelo.EstadoPedido.EN_CAMINO, cl.duoc.pizzeriaapp.modelo.EstadoPedido.ENTREGADO))
            Notificaciones.avisar(this, pedido.idPedido, "Tu pedido: ${pedido.estado.etiqueta.lowercase()}.")
    } }
    private val mutableConexion = MutableStateFlow("Esperando un evento de conectividad.")
    val conexion = mutableConexion.asStateFlow()
    private val mutableSeguimiento = MutableStateFlow<Int?>(null)
    val seguimiento = mutableSeguimiento.asStateFlow()

    fun informarConexion(mensaje: String) { mutableConexion.value = mensaje }
    fun informarSeguimiento(id: Int?) { mutableSeguimiento.value = id }

    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanales(this)
        ContextCompat.registerReceiver(this, ConexionReceiver(), IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED)
        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
            repositorio.datos.collect {
                contentResolver.notifyChange(android.net.Uri.parse("content://$packageName.pedidos/pedidos"), null)
            }
        }
    }
}

class PizzeriaViewModelFactory(private val repositorio: PizzeriaRepository, private val avisar: (cl.duoc.pizzeriaapp.modelo.Pedido) -> Unit = {}) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val instancia = when (modelClass) {
            MainViewModel::class.java -> MainViewModel(repositorio)
            RegistroViewModel::class.java -> RegistroViewModel(repositorio, avisar)
            ConsultaViewModel::class.java -> ConsultaViewModel(repositorio)
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
        return requireNotNull(modelClass.cast(instancia))
    }
}

