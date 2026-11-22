package cl.duoc.pizzeriaapp.modelo

class Cliente(nombre: String, val direccion: String, telefono: String, correo: String) :
    Usuario(nombre.trim(), "${validarTelefono(telefono)} | ${validarCorreo(correo)}") {
    val telefono = validarTelefono(telefono)
    val correo = validarCorreo(correo)

    init {
        require(direccion.isNotBlank() && direccion.length <= 200) { "Indica una dirección de hasta 200 caracteres." }
    }

    override fun descripcion() = "Cliente: ${super.descripcion()} | Dirección: $direccion"
    operator fun component1() = nombre
    operator fun component2() = correo
    operator fun component3() = telefono
    override fun equals(other: Any?) = other is Cliente && nombre == other.nombre && correo == other.correo
    override fun hashCode() = 31 * nombre.hashCode() + correo.hashCode()

    companion object {
        fun validarTelefono(valor: String) = cl.duoc.pizzeriaapp.utilidades.Validaciones.validarTelefono(valor)
        fun validarCorreo(valor: String) = cl.duoc.pizzeriaapp.utilidades.Validaciones.validarCorreo(valor)
    }
}
