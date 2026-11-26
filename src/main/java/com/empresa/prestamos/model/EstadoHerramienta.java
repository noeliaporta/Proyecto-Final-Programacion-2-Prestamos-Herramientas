package com.empresa.prestamos.model;

/**
 * Situacion fisica de la herramienta dentro del catalogo.
 * No confundir con el stock: una herramienta DISPONIBLE puede tener
 * cero unidades libres en este momento.
 */
public enum EstadoHerramienta {
    DISPONIBLE,
    EN_MANTENIMIENTO,
    FUERA_DE_SERVICIO
}
