package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.*
import cl.duoc.pizzeriaapp.modelo.Producto
import cl.duoc.pizzeriaapp.servicio.PizzeriaRepository

data class EstadoConsulta(val productos: List<Producto> = emptyList())

class ConsultaViewModel(repositorio: PizzeriaRepository) : ViewModel() {
    private val mutableEstado = MutableLiveData(EstadoConsulta(repositorio.catalogo))
    val estado: LiveData<EstadoConsulta> = mutableEstado
}

