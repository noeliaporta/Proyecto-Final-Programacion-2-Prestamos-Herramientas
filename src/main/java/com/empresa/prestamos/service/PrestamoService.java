package com.empresa.prestamos.service;

import com.empresa.prestamos.model.Prestamo;

import java.time.LocalDate;
import java.util.List;

public interface PrestamoService {

    List<Prestamo> listarTodos();

    Prestamo buscarPorId(Long id);

    int calcularStockDisponible(Long herramientaId);

    Prestamo registrarPrestamo(
            Long clienteId,
            Long empleadoId,
            LocalDate fechaInicio,
            Integer cantidadDias,
            String observaciones,
            List<Long> herramientaIds,
            List<Integer> cantidades);

    Prestamo registrarDevolucion(Long prestamoId, LocalDate fechaDevolucion);
}