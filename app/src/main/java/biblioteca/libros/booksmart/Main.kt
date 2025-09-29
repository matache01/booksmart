package biblioteca.libros.booksmart

import kotlinx.coroutines.*

fun main() = runBlocking {
    val catalogo = GestorPrestamos.inicializarCatalogo().toMutableList()
    val prestamos = mutableListOf<GestorPrestamos.Prestamo>()

    println("==== SISTEMA BOOKSMART ====")
    println("Bienvenido al sistema de gestion de libros.")

    loop@while (true) {
        println("\nQue desea hacer?")
        println("1. Devolver libro")
        println("2. Pedir prestamo")
        println("0. Salir")
        val opcion = readLine()?.trim()

        when (opcion) {
            "1" -> { // Devolver libro
                val enPrestamo = prestamos.filter { it.estado is EstadoPrestamo.EnPrestamo }
                if (enPrestamo.isEmpty()) {
                    println("No hay libros en prestamo para devolver.")
                } else {
                    println("\nLibros en prestamo:")
                    enPrestamo.forEachIndexed { i, p -> println("${i + 1}. ${p.libro.titulo}") }
                    println("Seleccione los libros a devolver (numeros separados por coma), o 0 para cancelar:")
                    val seleccion = readLine()?.trim()
                    if (seleccion == "0") continue@loop
                    val indices = seleccion?.split(",")
                        ?.mapNotNull { it.trim().toIntOrNull() }
                        ?.filter { it in 1..enPrestamo.size }
                        ?: emptyList()
                    if (indices.isEmpty()) {
                        println("Ningun libro seleccionado para devolver.")
                    } else {
                        val devueltos = mutableListOf<GestorPrestamos.Prestamo>()
                        for (idx in indices) {
                            val prestamo = enPrestamo[idx - 1]
                            var diasTotales: Int
                            while (true) {
                                println("Ingrese el tiempo total que tuvo prestado '${prestamo.libro.titulo}' (dias):")
                                diasTotales = readLine()?.trim()?.toIntOrNull() ?: -1
                                if (diasTotales > 0) break
                                println("Tiempo invalido. Intente de nuevo.")
                            }
                            prestamo.diasUsados = diasTotales
                            val diasRetraso = if (diasTotales > prestamo.libro.diasPrestamo) diasTotales - prestamo.libro.diasPrestamo else 0
                            prestamo.diasRetraso = diasRetraso

                            println("Procesando devolucion de '${prestamo.libro.titulo}'...")
                            delay(if (prestamo.libro is LibroDigital) 1000 else 3000)
                            prestamo.estado = EstadoPrestamo.Devuelto
                            println("* '${prestamo.libro.titulo}' devuelto exitosamente. Estado: Devuelto")
                            devueltos.add(prestamo)
                        }
                        mostrarResumenDevolucion(devueltos)
                    }
                }
            }
            "2" -> { // Pedir prestamo
                println("\nCatalogo actual:")
                catalogo.forEachIndexed { i, libro -> println("${i + 1}. ${libro.descripcion()}") }

                var seleccionLibros: List<Int>
                while (true) {
                    println("\nSeleccione libros para prestamo (numeros separados por coma), o 0 para cancelar:")
                    val input = readLine()?.trim()
                    if (input == "0") continue@loop
                    seleccionLibros = input?.split(",")
                        ?.mapNotNull { it.trim().toIntOrNull() }
                        ?.filter { it in 1..catalogo.size }
                        ?: emptyList()
                    if (seleccionLibros.isNotEmpty()) break
                    println("Entrada invalida. Intente de nuevo.")
                }

                var tipoUsuario: GestorPrestamos.TipoUsuario? = null
                while (tipoUsuario == null) {
                    println("Tipo de usuario (estudiante/docente/externo):")
                    when (readLine()?.trim()?.lowercase()) {
                        "estudiante" -> tipoUsuario = GestorPrestamos.TipoUsuario.ESTUDIANTE
                        "docente" -> tipoUsuario = GestorPrestamos.TipoUsuario.DOCENTE
                        "externo" -> tipoUsuario = GestorPrestamos.TipoUsuario.EXTERNO
                        else -> println("Tipo de usuario invalido. Intente de nuevo.")
                    }
                }

                val librosSeleccionados = seleccionLibros
                    .mapNotNull { idx -> catalogo.getOrNull(idx - 1) }

                val errores = GestorPrestamos.validarPrestamos(librosSeleccionados)
                if (errores.isNotEmpty()) {
                    errores.forEach { println("* $it") }
                }

                val prestamosActuales = mutableListOf<GestorPrestamos.Prestamo>()
                for (libro in librosSeleccionados) {
                    val prestamoExistente = prestamos.find {
                        it.libro.titulo == libro.titulo && it.estado is EstadoPrestamo.EnPrestamo
                    }
                    if (prestamoExistente != null) {
                        println("El libro '${libro.titulo}' ya esta en prestamo. No se puede volver a prestar hasta que se devuelva.")
                        continue
                    }
                    if (libro is LibroFisico && libro.esReferencia) {
                        println("El libro '${libro.titulo}' es de referencia y solo puede leerse en la biblioteca.")
                        continue
                    }
                    if (libro is LibroDigital && libro.drm) {
                        println("El libro digital '${libro.titulo}' tiene DRM y solo puede leerse en la biblioteca.")
                        continue
                    }
                    if (libro.diasPrestamo <= 0) {
                        println("El libro '${libro.titulo}' tiene dias de prestamo invalidos y no se puede prestar.")
                        continue
                    }

                    val nuevoPrestamo = GestorPrestamos.Prestamo(libro, tipoUsuario, 0, EstadoPrestamo.Pendiente)
                    prestamosActuales.add(nuevoPrestamo)
                }

                if (prestamosActuales.isEmpty()) {
                    println("No hay libros validos para prestamo. Puede volver a intentar.")
                    continue
                }

                println("Procesando prestamo (Pendiente)...")
                prestamosActuales.forEach { prestamo ->
                    delay(if (prestamo.libro is LibroDigital) 1000 else 3000)
                    prestamo.estado = EstadoPrestamo.EnPrestamo
                    println("Prestamo de '${prestamo.libro.titulo}' realizado. Estado: En prestamo.")
                }

                prestamos.addAll(prestamosActuales)
                mostrarResumenPrestamo(prestamosActuales)
            }
            "0" -> {
                println("Gracias por usar BookSmart.")
                break@loop
            }
            else -> println("Opcion invalida. Intente de nuevo.")
        }
        if (opcion != "0") {
            println("\nDesea realizar otra operacion? (s/n):")
            val seguir = readLine()?.trim()?.lowercase()
            if (seguir == "s") continue@loop
            else if (seguir == "n") {
                println("Gracias por usar BookSmart.")
                break@loop
            } else {
                println("Opcion invalida. Por favor ingrese s para si o n para no.")
            }
        }
    }
}

// Resumen solo para prestamos
fun mostrarResumenPrestamo(prestamos: List<GestorPrestamos.Prestamo>) {
    println("\n==== RESUMEN DE PRESTAMO ====")
    if (prestamos.isEmpty()) {
        println("No hay prestamos registrados.")
        return
    }
    prestamos.forEach { println("* ${it.libro.descripcion()}") }
    val subtotal = prestamos.sumOf { it.libro.costoFinal() }
    val totalDescuento = prestamos.sumOf { it.libro.costoFinal() * it.tipoUsuario.descuento }
    val total = subtotal - totalDescuento
    val descuentoPorUsuario = prestamos.groupBy { it.tipoUsuario }
        .map { (tipo, list) -> "* Descuento ${tipo.name.lowercase()}: -$${String.format("%.0f", list.sumOf { it.libro.costoFinal() * tipo.descuento })}" }
        .joinToString("\n")

    println("Subtotal: $${subtotal}")
    println(descuentoPorUsuario)
    println("TOTAL: $${String.format("%.0f", total)}")
    println("Tiempo estimado para retiro o activacion digital: ${if (prestamos.any { it.libro is LibroDigital }) "1 s (digital), 3 s (fisico)" else "3 s"}")
}

// Resumen solo para devolucion
fun mostrarResumenDevolucion(prestamos: List<GestorPrestamos.Prestamo>) {
    println("\n==== RESUMEN DE DEVOLUCION ====")
    if (prestamos.isEmpty()) {
        println("No hay devoluciones registradas.")
        return
    }
    prestamos.forEach {
        val tipo = when (it.libro) {
            is LibroFisico -> if (it.libro.esReferencia) "Referencia" else "Fisico"
            is LibroDigital -> if (it.libro.drm) "Digital DRM" else "Digital"
            else -> "Libro"
        }
        println("* ${it.libro.titulo} ($tipo)")
        println("  Dias prestados: ${it.diasUsados} (Permitidos: ${it.libro.diasPrestamo})")
        println("  Multa por retraso: $${it.diasRetraso * 100}")
    }
    val totalMulta = prestamos.sumOf { if (it.diasRetraso > 0) it.diasRetraso * 100.0 else 0.0 }
    println("TOTAL: $${String.format("%.0f", totalMulta)}")
}