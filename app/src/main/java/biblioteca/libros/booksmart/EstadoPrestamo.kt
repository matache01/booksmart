package biblioteca.libros.booksmart

sealed class EstadoPrestamo {
    object Pendiente : EstadoPrestamo()
    object EnPrestamo : EstadoPrestamo()
    object Devuelto : EstadoPrestamo()
    class Error(val msg: String) : EstadoPrestamo()
}