package com.empresa.prestamos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Item del catalogo.
 *
 * cantidadTotal es el stock fisico de la empresa. El disponible NO se guarda:
 * se calcula como cantidadTotal menos lo que esta en prestamos activos.
 */
@Entity
@Table(name = "herramienta")
public class Herramienta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nombre;

    @Size(max = 255)
    @Column(length = 255)
    private String descripcion;

    @Size(max = 60)
    @Column(length = 60)
    private String marca;

    @Size(max = 60)
    @Column(length = 60)
    private String modelo;

    @NotNull
    @DecimalMin(value = "0.01", message = "El precio por dia debe ser mayor que cero")
    @Column(name = "precio_por_dia", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioPorDia;

    @NotNull
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(name = "cantidad_total", nullable = false)
    private Integer cantidadTotal;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private EstadoHerramienta estado = EstadoHerramienta.DISPONIBLE;

    /** Lado propietario de la relacion: esta es la tabla que lleva categoria_id. */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    public Herramienta() {
    }

    public String getEtiqueta() {
        return nombre + " " + (marca == null ? "" : marca) + " " + (modelo == null ? "" : modelo);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public BigDecimal getPrecioPorDia() { return precioPorDia; }
    public void setPrecioPorDia(BigDecimal precioPorDia) { this.precioPorDia = precioPorDia; }
    public Integer getCantidadTotal() { return cantidadTotal; }
    public void setCantidadTotal(Integer cantidadTotal) { this.cantidadTotal = cantidadTotal; }
    public EstadoHerramienta getEstado() { return estado; }
    public void setEstado(EstadoHerramienta estado) { this.estado = estado; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
