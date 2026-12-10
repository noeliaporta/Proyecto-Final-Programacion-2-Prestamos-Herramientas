package com.empresa.prestamos.controller;

import com.empresa.prestamos.exception.ReglaNegocioException;
import com.empresa.prestamos.model.Prestamo;
import com.empresa.prestamos.repository.ClienteRepository;
import com.empresa.prestamos.repository.EmpleadoRepository;
import com.empresa.prestamos.repository.HerramientaRepository;
import com.empresa.prestamos.service.PrestamoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final HerramientaRepository herramientaRepository;

    public PrestamoController(
            PrestamoService prestamoService,
            ClienteRepository clienteRepository,
            EmpleadoRepository empleadoRepository,
            HerramientaRepository herramientaRepository) {
        this.prestamoService = prestamoService;
        this.clienteRepository = clienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.herramientaRepository = herramientaRepository;
    }

    private void cargarCombos(Model model) {
        model.addAttribute("clientes", clienteRepository.findByActivoTrue());
        model.addAttribute("empleados", empleadoRepository.findAll());
        model.addAttribute("herramientas", herramientaRepository.findAll());
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("prestamos", prestamoService.listarTodos());
        return "prestamos/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        cargarCombos(model);
        model.addAttribute("fechaInicio", LocalDate.now());
        model.addAttribute("cantidadDias", 1);
        return "prestamos/formulario";
    }

    @PostMapping
    public String registrar(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long empleadoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) Integer cantidadDias,
            @RequestParam(required = false) String observaciones,
            @RequestParam(name = "herramientaIds", required = false) List<Long> herramientaIds,
            @RequestParam(name = "cantidades", required = false) List<Integer> cantidades,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Prestamo creado = prestamoService.registrarPrestamo(
                    clienteId, empleadoId, fechaInicio, cantidadDias,
                    observaciones, herramientaIds, cantidades);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Préstamo #" + creado.getId() + " registrado. Total: $" + creado.getImporteTotal());
            return "redirect:/prestamos";

        } catch (ReglaNegocioException ex) {
            cargarCombos(model);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("fechaInicio", fechaInicio != null ? fechaInicio : LocalDate.now());
            model.addAttribute("cantidadDias", cantidadDias != null ? cantidadDias : 1);
            model.addAttribute("observaciones", observaciones);
            return "prestamos/formulario";
        }
    }

    @PostMapping("/{id}/devolver")
    public String devolver(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {
            prestamoService.registrarDevolucion(id, LocalDate.now());
            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Devolución registrada para el préstamo #" + id + ". Stock restituido.");
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/prestamos";
    }
}