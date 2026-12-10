package com.empresa.prestamos.service.impl;

import com.empresa.prestamos.exception.RecursoNoEncontradoException;
import com.empresa.prestamos.exception.ReglaNegocioException;
import com.empresa.prestamos.model.*;
import com.empresa.prestamos.repository.*;
import com.empresa.prestamos.service.PrestamoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class PrestamoServiceImpl implements PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final HerramientaRepository herramientaRepository;

    public PrestamoServiceImpl(
            PrestamoRepository prestamoRepository,
            ClienteRepository clienteRepository,
            EmpleadoRepository empleadoRepository,
            HerramientaRepository herramientaRepository) {
        this.prestamoRepository = prestamoRepository;
        this.clienteRepository = clienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.herramientaRepository = herramientaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Prestamo> listarTodos() {
        return prestamoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Prestamo buscarPorId(Long id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el préstamo con ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public int calcularStockDisponible(Long herramientaId) {
        Herramienta herramienta = herramientaRepository.findById(herramientaId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la herramienta con ID: " + herramientaId));

        if (herramienta.getEstado() != EstadoHerramienta.DISPONIBLE) {
            return 0;
        }

        int prestadasActivas = 0;
        for (Prestamo prestamo : prestamoRepository.findAll()) {
            if (prestamo.getEstado() == EstadoPrestamo.ACTIVO) {
                for (DetallePrestamo detalle : prestamo.getDetalles()) {
                    if (detalle.getHerramienta() != null
                            && herramientaId.equals(detalle.getHerramienta().getId())) {
                        prestadasActivas += detalle.getCantidad();
                    }
                }
            }
        }

        int disponible = herramienta.getCantidadTotal() - prestadasActivas;
        return Math.max(disponible, 0);
    }

    @Override
    public Prestamo registrarPrestamo(
            Long clienteId,
            Long empleadoId,
            LocalDate fechaInicio,
            Integer cantidadDias,
            String observaciones,
            List<Long> herramientaIds,
            List<Integer> cantidades) {

        if (clienteId == null) {
            throw new ReglaNegocioException("Debe seleccionar un cliente.");
        }
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ReglaNegocioException("El cliente seleccionado no existe."));
        if (!cliente.isActivo()) {
            throw new ReglaNegocioException("El cliente seleccionado está inactivo.");
        }

        if (empleadoId == null) {
            throw new ReglaNegocioException("Debe seleccionar un empleado.");
        }
        Empleado empleado = empleadoRepository.findById(empleadoId)
                .orElseThrow(() -> new ReglaNegocioException("El empleado seleccionado no existe."));
        if (!empleado.isActivo()) {
            throw new ReglaNegocioException("El empleado seleccionado está inactivo.");
        }

        LocalDate inicio = (fechaInicio != null) ? fechaInicio : LocalDate.now();
        if (cantidadDias == null || cantidadDias <= 0) {
            throw new ReglaNegocioException("La cantidad de días debe ser mayor que cero.");
        }

        if (herramientaIds == null || cantidades == null
                || herramientaIds.isEmpty() || herramientaIds.size() != cantidades.size()) {
            throw new ReglaNegocioException("Debe agregar al menos una herramienta al préstamo.");
        }

        Prestamo prestamo = new Prestamo();
        prestamo.setCliente(cliente);
        prestamo.setEmpleado(empleado);
        prestamo.setFechaInicio(inicio);
        prestamo.setCantidadDias(cantidadDias);
        prestamo.setFechaVencimiento(inicio.plusDays(cantidadDias));
        prestamo.setEstado(EstadoPrestamo.ACTIVO);
        prestamo.setObservaciones(observaciones);

        Set<Long> herramientasYaAgregadas = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal diasBD = BigDecimal.valueOf(cantidadDias);

        for (int i = 0; i < herramientaIds.size(); i++) {
            Long hId = herramientaIds.get(i);
            Integer cant = cantidades.get(i);

            if (hId == null) {
                throw new ReglaNegocioException("Hay una fila sin herramienta seleccionada.");
            }
            if (!herramientasYaAgregadas.add(hId)) {
                throw new ReglaNegocioException(
                        "No repitas la misma herramienta en dos filas; sumá su cantidad en una sola línea.");
            }
            if (cant == null || cant <= 0) {
                throw new ReglaNegocioException("La cantidad solicitada debe ser mayor que cero.");
            }

            Herramienta herramienta = herramientaRepository.findById(hId)
                    .orElseThrow(() -> new ReglaNegocioException("Una de las herramientas no existe."));

            if (herramienta.getEstado() != EstadoHerramienta.DISPONIBLE) {
                throw new ReglaNegocioException(
                        "La herramienta '" + herramienta.getNombre() + "' no está disponible.");
            }

            int disponible = calcularStockDisponible(hId);
            if (cant > disponible) {
                throw new ReglaNegocioException(
                        "Stock insuficiente para '" + herramienta.getNombre()
                                + "'. Disponible: " + disponible + ", solicitado: " + cant + ".");
            }

            DetallePrestamo detalle = new DetallePrestamo(herramienta, cant);
            BigDecimal subtotal = detalle.getPrecioPorDia()
                    .multiply(BigDecimal.valueOf(cant))
                    .multiply(diasBD);
            detalle.setSubtotal(subtotal);
            prestamo.agregarDetalle(detalle);

            total = total.add(subtotal);
        }

        if (prestamo.getDetalles().isEmpty()) {
            throw new ReglaNegocioException("El préstamo debe contener al menos una herramienta.");
        }

        prestamo.setImporteTotal(total);
        return prestamoRepository.save(prestamo);
    }

    @Override
    public Prestamo registrarDevolucion(Long prestamoId, LocalDate fechaDevolucion) {
        Prestamo prestamo = buscarPorId(prestamoId);

        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {
            throw new ReglaNegocioException(
                    "Solo se pueden registrar devoluciones de préstamos en estado ACTIVO.");
        }

        prestamo.setFechaDevolucion(fechaDevolucion != null ? fechaDevolucion : LocalDate.now());
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);

        return prestamoRepository.save(prestamo);
    }
}