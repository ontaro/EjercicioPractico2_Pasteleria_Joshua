package com.pasteleria.controller;

import com.pasteleria.domain.Postre;
import com.pasteleria.domain.CategoriaPostre;
import com.pasteleria.service.PostreService;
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
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/postres")
@RequiredArgsConstructor
public class PostreController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;

    @GetMapping("/listado")
    public String listado(Model model) {

        var postres = postreService.listarPostres();

        var postre = new Postre();
        postre.setCategoriaPostre(new CategoriaPostre());

        model.addAttribute("postres", postres);
        model.addAttribute("totalPostres", postres.size());
        model.addAttribute("postre", postre);
        model.addAttribute("categorias",
                categoriaService.listarCategoriasActivas());

        return "postres/listado";
    }

    @GetMapping("/modificar/{idPostre}")
    public String modificar(
            @PathVariable Integer idPostre,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            var postre = postreService.buscarPostre(idPostre);

            model.addAttribute("postre", postre);
            model.addAttribute("categorias",
                    categoriaService.listarCategorias());

            return "postres/modificar";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/postres/listado";
        }
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("postre") Postre postre,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {

            model.addAttribute("categorias",
                    categoriaService.listarCategorias());

            return "postres/modificar";
        }

        try {
            postreService.guardarPostre(postre);

            redirectAttributes.addFlashAttribute(
                    "exito", "Postre guardado correctamente");

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("categorias",
                    categoriaService.listarCategorias());

            return "postres/modificar";
        }

        return "redirect:/postres/listado";
    }

    @PostMapping("/eliminar/{idPostre}")
    public String eliminar(
            @PathVariable Integer idPostre,
            RedirectAttributes redirectAttributes) {

        try {
            postreService.eliminarPostre(idPostre);

            redirectAttributes.addFlashAttribute(
                    "exito", "Postre eliminado correctamente");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/postres/listado";
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model) {

        model.addAttribute("postres",
                postreService.listarPostresActivos());

        return "postres/catalogo";
    }
}
