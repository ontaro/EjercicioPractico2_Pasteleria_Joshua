package com.pasteleria.controller;

import com.pasteleria.domain.CategoriaPostre;
import com.pasteleria.service.CategoriaPostreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaService;

    @GetMapping("/listado")
    public String listado(Model model) {

        var categorias = categoriaService.listarCategorias();

        model.addAttribute("categorias", categorias);
        model.addAttribute("totalCategorias", categorias.size());
        model.addAttribute("categoria", new CategoriaPostre());

        return "categorias/listado";
    }

    @GetMapping("/modificar/{idCategoria}")
    public String modificar(
            @PathVariable Integer idCategoria,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            var categoria = categoriaService.buscarCategoria(idCategoria);
            model.addAttribute("categoria", categoria);

            return "categorias/modificar";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/categorias/listado";
        }
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("categoria") CategoriaPostre categoria,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            model.addAttribute("categoria", categoria);
            return "categorias/modificar";
        }

        try {
            categoriaService.guardarCategoria(categoria);

            redirectAttributes.addFlashAttribute(
                    "exito", "Categoría guardada correctamente");

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categoria", categoria);

            return "categorias/modificar";
        }

        return "redirect:/categorias/listado";
    }

    @PostMapping("/eliminar/{idCategoria}")
    public String eliminar(
            @PathVariable Integer idCategoria,
            RedirectAttributes redirectAttributes) {

        try {
            categoriaService.eliminarCategoria(idCategoria);

            redirectAttributes.addFlashAttribute(
                    "exito", "Categoría eliminada correctamente");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/categorias/listado";
    }
}