package cl.duoc.pizzeriaapp.utilidades

object Validaciones {
        fun validarTelefono(valor: String): String {
            require(
                valor.trim().matches(Regex("\\+?[0-9 ()-]+"))
            ) { "Teléfono inválido: usa dígitos y separadores + ( ) -." }
            val digitos = valor.filter { it in '0'..'9' }
            require(digitos.length == 12) { "Teléfono inválido: ingresa 12 dígitos (2 de país y 10 nacionales), por ejemplo +56 (912) 345-6789." }
            return "+${digitos.take(2)} (${digitos.substring(2, 5)}) ${digitos.substring(5, 8)}-${digitos.substring(8)}"
        }

        fun validarCorreo(valor: String): String {
            val texto = valor.trim()
            require(texto.length <= 254 && texto.matches(Regex("[A-Za-z0-9_%+-]+(?:\\.[A-Za-z0-9_%+-]+)*@[A-Za-z0-9]+(?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9]+(?:[A-Za-z0-9-]*[A-Za-z0-9])?)+"))) {
                "Correo inválido. Usa el formato nombre@dominio.com."
            }
            return texto
        }
    }

