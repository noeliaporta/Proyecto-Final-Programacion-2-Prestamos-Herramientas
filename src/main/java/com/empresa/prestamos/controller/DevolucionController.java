package com.empresa.prestamos.controller;

import com.empresa.prestamos.exception.ReglaNegocioException;
import com.empresa.prestamos.service.PrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/devoluciones")
public class DevolucionController {

    private final PrestamoService prestamoService;

    public DevolucionController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("prestamos", prestamoService.listarTodos());
        return "devoluciones/lista";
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
        return "redirect:/devoluciones";
    }
}