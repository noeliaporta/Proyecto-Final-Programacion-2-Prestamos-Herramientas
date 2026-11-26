package com.empresa.prestamos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/** Agrupacion del catalogo (perforacion, corte, soldadura, etc.). */
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @Size(max = 200)
    @Column(length = 200)
    private String descripcion;

    /**
     * Lado inverso de la relacion: no es duenio de la clave foranea.
     * Se mapea con mappedBy para que Hibernate no cree una columna extra.
     */
    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Herramienta> herramientas = new ArrayList<>();

    public Categoria() {
    }

    public Categoria(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public List<Herramienta> getHerramientas() { return herramientas; }
    public void setHerramientas(List<Herramienta> herramientas) { this.herramientas = herramientas; }
}
