package com.empresa.prestamos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Una linea del prestamo: cuantas unidades de una herramienta y a que precio.
 *
 * precioPorDia se guarda aca ademas de en Herramienta porque es una foto
 * del precio pactado: si el catalogo cambia, el prestamo historico no cambia.
 *
 * El subtotal y el importe total los calcula PrestamoService (regla de negocio),
 * no la entidad ni el controlador.
 */
@Entity
@Table(name = "detalle_prestamo",
       uniqueConstraints = @UniqueConstraint(
               name = "uk_detalle_prestamo_herramienta",
               columnNames = {"prestamo_id", "herramienta_id"}))
public class DetallePrestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prestamo_id", nullable = false)
    private Prestamo prestamo;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "herramienta_id", nullable = false)
    private Herramienta herramienta;

    @NotNull
    @Min(value = 1, message = "La cantidad solicitada debe ser mayor que cero")
    @Column(nullable = false)
    private Integer cantidad;

    @NotNull
    @Column(name = "precio_por_dia", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioPorDia;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    public DetallePrestamo() {
    }

    public DetallePrestamo(Herramienta herramienta, Integer cantidad) {
        this.herramienta = herramienta;
        this.cantidad = cantidad;
        this.precioPorDia = herramienta.getPrecioPorDia();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Prestamo getPrestamo() { return prestamo; }
    public void setPrestamo(Prestamo prestamo) { this.prestamo = prestamo; }
    public Herramienta getHerramienta() { return herramienta; }
    public void setHerramienta(Herramienta herramienta) { this.herramienta = herramienta; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioPorDia() { return precioPorDia; }
    public void setPrecioPorDia(BigDecimal precioPorDia) { this.precioPorDia = precioPorDia; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
