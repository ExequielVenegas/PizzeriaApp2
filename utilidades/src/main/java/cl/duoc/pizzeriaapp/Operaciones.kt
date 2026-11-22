package cl.duoc.pizzeriaapp.utilidades

fun validarCantidad(valor: String): Int {
    val cantidad = valor.toIntOrNull()
    require(cantidad != null && cantidad in 1..100) { "Ingresa una cantidad entre 1 y 100." }
    return cantidad
}

fun mensajeDeError(error: IllegalArgumentException): String =
    error.message ?: "Revisa los datos ingresados."
