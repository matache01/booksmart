package biblioteca.libros.booksmart

abstract class Libro(
    val titulo: String,
    val autor: String,
    val precio: Int,
    val diasPrestamo: Int
) {
    abstract fun descripcion(): String
    open fun costoFinal(): Double = precio.toDouble()
}

class LibroFisico(
    titulo: String,
    autor: String,
    precio: Int,
    diasPrestamo: Int,
    val esReferencia: Boolean
) : Libro(titulo, autor, precio, diasPrestamo) {
    override fun descripcion(): String {
        val tipo = if (esReferencia) "Referencia" else "Fisico"
        return "$titulo - \$$precio ($tipo)"
    }
}

class LibroDigital(
    titulo: String,
    autor: String,
    precio: Int,
    diasPrestamo: Int,
    val drm: Boolean
) : Libro(titulo, autor, precio, diasPrestamo) {
    override fun descripcion(): String {
        val tipo = if (drm) "Digital DRM" else "Digital"
        return "$titulo - \$$precio ($tipo)"
    }
}