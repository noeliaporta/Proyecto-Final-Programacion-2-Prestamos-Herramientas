package com.empresa.prestamos.service;

import com.empresa.prestamos.model.Cliente;

import java.util.List;

public interface ClienteService {

    List<Cliente> listarActivos();

    Cliente buscarPorId(Long id);

    Cliente registrar(Cliente cliente);

    Cliente modificar(Long id, Cliente datos);

    void darDeBaja(Long id);
}