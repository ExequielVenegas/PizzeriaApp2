package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.*
import cl.duoc.pizzeriaapp.servicio.PizzeriaRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

data class EstadoInicio(val clientes: Int = 0, val pedidos: Int = 0, val ultimoCliente: String = "Sin registros", val ocupado: Boolean = false)

class MainViewModel(private val repositorio: PizzeriaRepository) : ViewModel() {
    private val mutableEstado = MutableLiveData(EstadoInicio())
    val estado: LiveData<EstadoInicio> = mutableEstado

    init {
        viewModelScope.launch {
            repositorio.datos.collect { datos ->
                mutableEstado.value = EstadoInicio(datos.clientes.size, datos.pedidos.size,
                    datos.clientes.lastOrNull()?.nombre ?: "Sin registros", mutableEstado.value?.ocupado == true)
            }
        }
    }

    fun actualizarResumen() {
        val actual = requireNotNull(mutableEstado.value)
        if (actual.ocupado) return
        mutableEstado.value = actual.copy(ocupado = true)
        viewModelScope.launch {
            try {
                delay(500)
                val datos = repositorio.datos.value
                mutableEstado.value = EstadoInicio(datos.clientes.size, datos.pedidos.size,
                    datos.clientes.lastOrNull()?.nombre ?: "Sin registros")
            } finally {
                mutableEstado.value = requireNotNull(mutableEstado.value).copy(ocupado = false)
            }
        }
    }
}

