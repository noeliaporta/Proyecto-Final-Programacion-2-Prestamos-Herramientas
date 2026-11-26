package com.empresa.prestamos.config;

import com.empresa.prestamos.repository.ClienteRepository;
import com.empresa.prestamos.repository.HerramientaRepository;
import com.empresa.prestamos.repository.PrestamoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Solo consulta: habilitar temporalmente el perfil verificacion. */
@Component
@Profile("verificacion")
public class VerificacionDatos implements CommandLineRunner {
    private final ClienteRepository clientes;
    private final HerramientaRepository herramientas;
    private final PrestamoRepository prestamos;

    public VerificacionDatos(ClienteRepository clientes,
                             HerramientaRepository herramientas,
                             PrestamoRepository prestamos) {
        this.clientes = clientes;
        this.herramientas = herramientas;
        this.prestamos = prestamos;
    }

    @Override
    public void run(String... args) {
        System.out.println("VERIFICACION: clientes=" + clientes.count()
                + ", herramientas=" + herramientas.count()
                + ", prestamos=" + prestamos.count());
    }
}
