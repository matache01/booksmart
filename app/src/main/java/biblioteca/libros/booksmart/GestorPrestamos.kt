package biblioteca.libros.booksmart

object GestorPrestamos {
    fun inicializarCatalogo(): List<Libro> = listOf(
        LibroFisico("Estructuras de Datos", "Goodrich", 12990, 7, esReferencia = false),
        LibroFisico("Diccionario Enciclopedico", "Varios", 15990, 0, esReferencia = false),
        LibroDigital("Programacion en Kotlin", "JetBrains", 9990, 5, drm = true),
        LibroDigital("Algoritmos Basicos", "Cormen", 11990, 10, drm = false),
        LibroFisico("Introduccion a la Inteligencia Artificial", "Nilsson", 14990, 6, esReferencia = false),
        LibroFisico("Manual de Botanica", "Varios", 17990, 0, esReferencia = true),
        LibroDigital("Redes de Computadores", "Tanenbaum", 12990, 7, drm = false),
        LibroDigital("Historia Universal", "Hobsbawm", 8990, 0, drm = false),
        LibroFisico("Sistemas Operativos", "Silberschatz", 13990, 5, esReferencia = false),
        LibroDigital("Criptografia y Seguridad", "Schneier", 11990, 4, drm = true)
    )

    fun validarPrestamos(libros: List<Libro>): List<String> {
        val errores = mutableListOf<String>()
        libros.forEach { libro ->
            if (libro is LibroFisico && libro.esReferencia)
                errores.add("El libro '${libro.titulo}' es de referencia y no se presta.")
            if (libro is LibroDigital && libro.drm)
                errores.add("El libro digital '${libro.titulo}' tiene DRM y no se presta.")
            if (libro.diasPrestamo <= 0)
                errores.add("El libro '${libro.titulo}' no tiene dias validos para prestamo.")
        }
        return errores
    }

    enum class TipoUsuario(val descuento: Double) {
        ESTUDIANTE(0.1),
        DOCENTE(0.15),
        EXTERNO(0.0)
    }

    data class Prestamo(
        val libro: Libro,
        val tipoUsuario: TipoUsuario,
        var diasRetraso: Int,
        var estado: EstadoPrestamo,
        var diasUsados: Int = 0 // Dias reales usados por el usuario
    )
}