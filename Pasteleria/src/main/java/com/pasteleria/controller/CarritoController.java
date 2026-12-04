package com.pasteleria.controller;

import com.pasteleria.service.CarritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping("/listado")
    public String listado(Model model) {

        model.addAttribute("carrito",
                carritoService.obtenerCarrito());

        return "carrito/listado";
    }

    @PostMapping("/agregar")
    public String agregar(
            @RequestParam Integer idPostre,
            @RequestParam int cantidad,
            RedirectAttributes redirectAttributes) {

        try {

            carritoService.agregarPostre(idPostre, cantidad);

            redirectAttributes.addFlashAttribute("exito",
                    "Postre agregado al carrito correctamente");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/postres/catalogo";
    }

    @PostMapping("/actualizar")
    public String actualizar(
            @RequestParam Integer idPostre,
            @RequestParam int cantidad,
            RedirectAttributes redirectAttributes) {

        try {

            carritoService.actualizarCantidad(idPostre, cantidad);

            redirectAttributes.addFlashAttribute("exito",
                    "Cantidad actualizada correctamente");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/carrito/listado";
    }

    @PostMapping("/eliminar/{idPostre}")
    public String eliminar(
            @PathVariable Integer idPostre,
            RedirectAttributes redirectAttributes) {

        try {

            carritoService.eliminarPostre(idPostre);

            redirectAttributes.addFlashAttribute("exito",
                    "Postre eliminado del carrito");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/carrito/listado";
    }

    @PostMapping("/vaciar")
    public String vaciar(RedirectAttributes redirectAttributes) {

        carritoService.vaciarCarrito();

        redirectAttributes.addFlashAttribute("exito",
                "Carrito vaciado correctamente");

        return "redirect:/carrito/listado";
    }
}