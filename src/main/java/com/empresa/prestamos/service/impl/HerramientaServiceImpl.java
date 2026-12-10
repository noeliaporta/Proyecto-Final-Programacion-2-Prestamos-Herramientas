package com.empresa.prestamos.service.impl;

import com.empresa.prestamos.exception.RecursoNoEncontradoException;
import com.empresa.prestamos.exception.ReglaNegocioException;
import com.empresa.prestamos.model.Categoria;
import com.empresa.prestamos.model.EstadoHerramienta;
import com.empresa.prestamos.model.Herramienta;
import com.empresa.prestamos.repository.CategoriaRepository;
import com.empresa.prestamos.repository.HerramientaRepository;
import com.empresa.prestamos.service.HerramientaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class HerramientaServiceImpl implements HerramientaService {

    private final HerramientaRepository herramientaRepository;
    private final CategoriaRepository categoriaRepository;

    public HerramientaServiceImpl(
            HerramientaRepository herramientaRepository,
            CategoriaRepository categoriaRepository) {
        this.herramientaRepository = herramientaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Herramienta> listarTodas() {
        return herramientaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Herramienta buscarPorId(Long id) {
        return herramientaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la herramienta con ID: " + id));
    }

    @Override
    public Herramienta registrar(Herramienta herramienta) {
        validarDatos(herramienta);
        Categoria categoria = obtenerCategoriaValida(herramienta.getCategoria());

        herramienta.setCategoria(categoria);
        if (herramienta.getEstado() == null) {
            herramienta.setEstado(EstadoHerramienta.DISPONIBLE);
        }

        return herramientaRepository.save(herramienta);
    }

    @Override
    public Herramienta modificar(Long id, Herramienta datos) {
        Herramienta existente = buscarPorId(id);
        validarDatos(datos);
        Categoria categoria = obtenerCategoriaValida(datos.getCategoria());

        existente.setNombre(datos.getNombre().trim());
        existente.setDescripcion(datos.getDescripcion());
        existente.setMarca(datos.getMarca());
        existente.setModelo(datos.getModelo());
        existente.setPrecioPorDia(datos.getPrecioPorDia());
        existente.setCantidadTotal(datos.getCantidadTotal());
        existente.setEstado(datos.getEstado() != null ? datos.getEstado() : existente.getEstado());
        existente.setCategoria(categoria);

        return herramientaRepository.save(existente);
    }

    @Override
    public void darDeBaja(Long id) {
        Herramienta existente = buscarPorId(id);
        existente.setEstado(EstadoHerramienta.FUERA_DE_SERVICIO);
        herramientaRepository.save(existente);
    }

    private void validarDatos(Herramienta herramienta) {
        if (herramienta == null) {
            throw new ReglaNegocioException("Los datos de la herramienta son obligatorios.");
        }
        if (herramienta.getNombre() == null || herramienta.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre de la herramienta es obligatorio.");
        }
        if (herramienta.getPrecioPorDia() == null
                || herramienta.getPrecioPorDia().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El precio por día debe ser mayor que cero.");
        }
        if (herramienta.getCantidadTotal() == null || herramienta.getCantidadTotal() < 0) {
            throw new ReglaNegocioException("La cantidad total no puede ser negativa.");
        }
    }

    private Categoria obtenerCategoriaValida(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            throw new ReglaNegocioException("Debe seleccionar una categoría válida.");
        }
        return categoriaRepository.findById(categoria.getId())
                .orElseThrow(() -> new ReglaNegocioException(
                        "La categoría seleccionada no existe."));
    }
}