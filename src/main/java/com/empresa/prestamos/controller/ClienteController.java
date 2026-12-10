package com.empresa.prestamos.controller;

import com.empresa.prestamos.exception.ReglaNegocioException;
import com.empresa.prestamos.model.Cliente;
import com.empresa.prestamos.model.TipoCliente;
import com.empresa.prestamos.service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @ModelAttribute("tiposCliente")
    public TipoCliente[] tiposCliente() {
        return TipoCliente.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteService.listarActivos());
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("edicion", false);
        return "clientes/formulario";
    }

    @PostMapping
    public String registrar(
            @ModelAttribute("cliente") Cliente cliente,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("edicion", false);

        if (resultado.hasErrors()) {
            model.addAttribute(
                    "error",
                    "Revisá los datos ingresados. Hay valores inválidos.");
            return "clientes/formulario";
        }

        try {
            clienteService.registrar(cliente);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El cliente se registró correctamente.");

            return "redirect:/clientes";

        } catch (ReglaNegocioException exception) {
            model.addAttribute("error", exception.getMessage());
            return "clientes/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(
            @PathVariable("id") Long id,
            Model model) {

        Cliente cliente = clienteService.buscarPorId(id);

        model.addAttribute("cliente", cliente);
        model.addAttribute("clienteId", id);
        model.addAttribute("edicion", true);

        return "clientes/formulario";
    }

    @PostMapping("/{id}")
    public String modificar(
            @PathVariable("id") Long id,
            @ModelAttribute("cliente") Cliente cliente,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("clienteId", id);
        model.addAttribute("edicion", true);

        if (resultado.hasErrors()) {
            model.addAttribute(
                    "error",
                    "Revisá los datos ingresados. Hay valores inválidos.");
            return "clientes/formulario";
        }

        try {
            clienteService.modificar(id, cliente);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El cliente se modificó correctamente.");

            return "redirect:/clientes";

        } catch (ReglaNegocioException exception) {
            model.addAttribute("error", exception.getMessage());
            return "clientes/formulario";
        }
    }
    @PostMapping("/{id}/baja")
    public String darDeBaja(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {
            clienteService.darDeBaja(id);
            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El cliente se dio de baja correctamente.");
        } catch (ReglaNegocioException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/clientes";
    }
}