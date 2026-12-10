package com.empresa.prestamos.service;

import com.empresa.prestamos.model.Herramienta;

import java.util.List;

public interface HerramientaService {

    List<Herramienta> listarTodas();

    Herramienta buscarPorId(Long id);

    Herramienta registrar(Herramienta herramienta);

    Herramienta modificar(Long id, Herramienta datos);

    void darDeBaja(Long id);
}