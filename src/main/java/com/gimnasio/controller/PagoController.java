
package com.gimnasio.controller;

import com.gimnasio.model.Usuario;
import com.gimnasio.model.Pago;
import com.gimnasio.repository.UsuarioRepository;
import com.gimnasio.service.PagoService;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService pagoService;
    private final UsuarioRepository usuarioRepository;

    // Constructor para conectar los servicios y repositorios
    public PagoController(
            PagoService pagoService,
            UsuarioRepository usuarioRepository) {

        this.pagoService = pagoService;
        this.usuarioRepository = usuarioRepository;
    }

    // MUESTRA EL FORMULARIO PARA REGISTRAR UN PAGO
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/nuevo")
    public String nuevoPago(Model model) {

        List<Usuario> clientes = usuarioRepository.findAll()
                .stream()
                .filter(usuario -> "CLIENTE".equals(usuario.getRol()))
                .filter(usuario -> usuario.isActivo())
                .toList();

        model.addAttribute("clientes", clientes);
        model.addAttribute("fechaHoy", LocalDate.now());

        return "pagos/formulario";
    }

    // REGISTRAR UN PAGO
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/registrar")
    public String registrarPago(
            @RequestParam Long usuarioId,
            @RequestParam LocalDate fechaPago,
            @RequestParam BigDecimal monto,
            @RequestParam LocalDate fechaVencimiento,
            RedirectAttributes redirectAttributes) {

        try {

            pagoService.registrarPago(
                    usuarioId,
                    fechaPago,
                    monto,
                    fechaVencimiento);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El pago se registró correctamente");

            return "redirect:/pagos/nuevo";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/pagos/nuevo";
        }
    }

    // MUESTRA EL ESTADO DE PAGO Y EL HISTORIAL DEL CLIENTE
    @PreAuthorize("hasRole('CLIENTE')")
    @GetMapping("/mi-estado")
    public String miEstado(
            Model model,
            Principal principal) {

        Usuario cliente = usuarioRepository
                .findByUsername(principal.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuario no encontrado"));

        model.addAttribute("usuario", cliente);

        model.addAttribute(
                "estado",
                pagoService.obtenerEstadoPago(cliente.getId()));

        model.addAttribute(
                "pagos",
                pagoService.listarHistorial(cliente.getId()));

        return "pagos/mi-estado";
    }

    // MUESTRA EL LISTADO DE CLIENTES MOROSOS
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/morosos")
    public String listarMorosos(Model model) {

        model.addAttribute(
                "morosos",
                pagoService.listarMorosos());

        return "pagos/morosos";
    }

    // PERMITE AL ADMINISTRADOR CONSULTAR EL HISTORIAL DE UN CLIENTE
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/historial/{usuarioId}")
    public String historialCliente(
            @PathVariable Long usuarioId,
            Model model) {

        Usuario cliente = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cliente no encontrado"));

        if (!"CLIENTE".equals(cliente.getRol())) {
            throw new IllegalArgumentException("El usuario no es un cliente");
        }

        model.addAttribute("usuario", cliente);
        model.addAttribute(
                "pagos",
                pagoService.listarHistorial(usuarioId));

        model.addAttribute(
                "estado",
                pagoService.obtenerEstadoPago(usuarioId));

        return "pagos/historial";
    }
}
