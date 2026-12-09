package com.empresa.prestamos.service.impl;

import com.empresa.prestamos.exception.RecursoNoEncontradoException;
import com.empresa.prestamos.exception.ReglaNegocioException;
import com.empresa.prestamos.model.Cliente;
import com.empresa.prestamos.model.TipoCliente;
import com.empresa.prestamos.repository.ClienteRepository;
import com.empresa.prestamos.service.ClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> listarActivos() {
        return clienteRepository.findByActivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un cliente con el id " + id));
    }

    @Override
    @Transactional
    public Cliente registrar(Cliente cliente) {
        validar(cliente);
        verificarCuitDisponible(cliente.getCuit(), null);

        cliente.setId(null);
        cliente.setActivo(true);
        if (cliente.getFechaAlta() == null) {
            cliente.setFechaAlta(LocalDateTime.now());
        }
        return clienteRepository.save(cliente);
    }

    @Override
    @Transactional
    public Cliente modificar(Long id, Cliente datos) {
        Cliente existente = buscarPorId(id);

        validar(datos);
        verificarCuitDisponible(datos.getCuit(), id);

        existente.setNombre(datos.getNombre());
        existente.setApellido(datos.getApellido());
        existente.setRazonSocial(datos.getRazonSocial());
        existente.setCuit(datos.getCuit());
        existente.setTelefono(datos.getTelefono());
        existente.setEmail(datos.getEmail());
        existente.setDireccion(datos.getDireccion());
        existente.setTipoCliente(datos.getTipoCliente());

        return clienteRepository.save(existente);
    }

    @Override
    @Transactional
    public void darDeBaja(Long id) {
        Cliente cliente = buscarPorId(id);
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    private void validar(Cliente cliente) {
        if (cliente == null) {
            throw new ReglaNegocioException("Los datos del cliente son obligatorios.");
        }
        if (cliente.getCuit() == null || cliente.getCuit().isBlank()) {
            throw new ReglaNegocioException("El CUIT es obligatorio.");
        }
        if (cliente.getTipoCliente() == null) {
            throw new ReglaNegocioException("El tipo de cliente es obligatorio.");
        }

        boolean esEmpresa = cliente.getTipoCliente() == TipoCliente.EMPRESA
                || cliente.getTipoCliente() == TipoCliente.OBRA;

        if (esEmpresa) {
            if (cliente.getRazonSocial() == null || cliente.getRazonSocial().isBlank()) {
                throw new ReglaNegocioException(
                        "Para un cliente de tipo empresa u obra, la razón social es obligatoria.");
            }
        } else {
            if (cliente.getNombre() == null || cliente.getNombre().isBlank()
                    || cliente.getApellido() == null || cliente.getApellido().isBlank()) {
                throw new ReglaNegocioException(
                        "Para un cliente particular, el nombre y el apellido son obligatorios.");
            }
        }
    }

    private void verificarCuitDisponible(String cuit, Long idPropio) {
        clienteRepository.findByCuit(cuit).ifPresent(encontrado -> {
            boolean esOtroCliente = idPropio == null
                    || !encontrado.getId().equals(idPropio);
            if (esOtroCliente) {
                throw new ReglaNegocioException(
                        "Ya existe un cliente con el CUIT " + cuit + ".");
            }
        });
    }
}