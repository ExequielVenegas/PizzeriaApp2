package cl.duoc.pizzeriaapp

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.pizzeriaapp.servicio.PizzeriaRepository
import cl.duoc.pizzeriaapp.servicio.RepositorioPizzeria
import cl.duoc.pizzeriaapp.ui.viewmodel.*

class PizzeriaApplication : Application() {
    private val repositorio: PizzeriaRepository by lazy { RepositorioPizzeria() }
    val fabrica by lazy { PizzeriaViewModelFactory(repositorio) }
}

class PizzeriaViewModelFactory(private val repositorio: PizzeriaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val instancia = when (modelClass) {
            MainViewModel::class.java -> MainViewModel(repositorio)
            RegistroViewModel::class.java -> RegistroViewModel(repositorio)
            ConsultaViewModel::class.java -> ConsultaViewModel(repositorio)
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
        return requireNotNull(modelClass.cast(instancia))
    }
}

