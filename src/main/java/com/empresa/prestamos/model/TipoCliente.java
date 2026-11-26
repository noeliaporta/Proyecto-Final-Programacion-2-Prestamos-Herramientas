package com.empresa.prestamos.model;

/**
 * Tipo de cliente segun quien solicita el prestamo.
 * Se persiste como texto (EnumType.STRING) para que la base sea legible
 * y para que agregar un valor nuevo no rompa los datos existentes.
 */
public enum TipoCliente {
    PARTICULAR,
    EMPRESA,
    OBRA
}
