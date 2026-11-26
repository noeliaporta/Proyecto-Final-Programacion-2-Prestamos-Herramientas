package com.empresa.prestamos.model;

/**
 * Ciclo de vida de un prestamo.
 * El estado VENCIDO no se persiste: se deduce comparando la fecha de
 * vencimiento con la fecha actual (ver Prestamo.estaVencido()).
 */
public enum EstadoPrestamo {
    ACTIVO,
    DEVUELTO,
    CANCELADO
}
