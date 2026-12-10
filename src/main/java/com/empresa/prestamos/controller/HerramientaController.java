package com.empresa.prestamos.controller;

import com.empresa.prestamos.exception.ReglaNegocioException;
import com.empresa.prestamos.model.Categoria;
import com.empresa.prestamos.model.EstadoHerramienta;
import com.empresa.prestamos.model.Herramienta;
import com.empresa.prestamos.repository.CategoriaRepository;
import com.empresa.prestamos.service.HerramientaService;
import com.empresa.prestamos.service.PrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/herramientas")
public class HerramientaController {

    private final HerramientaService herramientaService;
    private final CategoriaRepository categoriaRepository;
    private final PrestamoService prestamoService;

    public HerramientaController(
            HerramientaService herramientaService,
            CategoriaRepository categoriaRepository,
            PrestamoService prestamoService) {
        this.herramientaService = herramientaService;
        this.categoriaRepository = categoriaRepository;
        this.prestamoService = prestamoService;
    }

    @ModelAttribute("estadosHerramienta")
    public EstadoHerramienta[] estadosHerramienta() {
        return EstadoHerramienta.values();
    }

    @ModelAttribute("categorias")
    public List<Categoria> categorias() {
        return categoriaRepository.findAll();
    }

    @GetMapping
    public String listar(Model model) {
        List<Herramienta> herramientas = herramientaService.listarTodas();
        Map<Long, Integer> stockDisponible = new HashMap<>();
        for (Herramienta h : herramientas) {
            stockDisponible.put(h.getId(), prestamoService.calcularStockDisponible(h.getId()));
        }
        model.addAttribute("herramientas", herramientas);
        model.addAttribute("stockDisponible", stockDisponible);
        return "herramientas/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        Herramienta herramienta = new Herramienta();
        herramienta.setCategoria(new Categoria());
        model.addAttribute("herramienta", herramienta);
        model.addAttribute("edicion", false);
        return "herramientas/formulario";
    }

    @PostMapping
    public String registrar(
            @ModelAttribute("herramienta") Herramienta herramienta,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("edicion", false);

        if (resultado.hasErrors()) {
            model.addAttribute(
                    "error",
                    "Revisá los datos ingresados. Hay valores inválidos.");
            return "herramientas/formulario";
        }

        try {
            herramientaService.registrar(herramienta);
            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La herramienta se registró correctamente.");
            return "redirect:/herramientas";
        } catch (ReglaNegocioException exception) {
            model.addAttribute("error", exception.getMessage());
            return "herramientas/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(
            @PathVariable("id") Long id,
            Model model) {

        Herramienta herramienta = herramientaService.buscarPorId(id);
        if (herramienta.getCategoria() == null) {
            herramienta.setCategoria(new Categoria());
        }

        model.addAttribute("herramienta", herramienta);
        model.addAttribute("herramientaId", id);
        model.addAttribute("edicion", true);
        return "herramientas/formulario";
    }

    @PostMapping("/{id}")
    public String modificar(
            @PathVariable("id") Long id,
            @ModelAttribute("herramienta") Herramienta herramienta,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("herramientaId", id);
        model.addAttribute("edicion", true);

        if (resultado.hasErrors()) {
            model.addAttribute(
                    "error",
                    "Revisá los datos ingresados. Hay valores inválidos.");
            return "herramientas/formulario";
        }

        try {
            herramientaService.modificar(id, herramienta);
            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La herramienta se modificó correctamente.");
            return "redirect:/herramientas";
        } catch (ReglaNegocioException exception) {
            model.addAttribute("error", exception.getMessage());
            return "herramientas/formulario";
        }
    }

    @PostMapping("/{id}/baja")
    public String darDeBaja(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {
            herramientaService.darDeBaja(id);
            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La herramienta se dio de baja (fuera de servicio).");
        } catch (ReglaNegocioException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/herramientas";
    }
}