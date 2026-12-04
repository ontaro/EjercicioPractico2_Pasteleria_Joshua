package com.pasteleria.controller;

import com.pasteleria.dto.RegistroDTO;
import com.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
@RequiredArgsConstructor
public class RegistroController {

    private final UsuarioService usuarioService;

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("registro", new RegistroDTO());

        return "registro/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("registro") RegistroDTO registro,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "registro/nuevo";
        }

        try {

            usuarioService.registrarUsuario(registro);

            redirectAttributes.addFlashAttribute("exito",
                    "Registro exitoso. Revise su correo "
                    + "para activar su cuenta.");

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

        } catch (MailException e) {

            model.addAttribute("error",
                    "No fue posible enviar el correo de activación. "
                    + "Intente nuevamente.");
        }

        return "registro/nuevo";
    }

    @GetMapping("/activar")
    public String activar(
            @RequestParam String token,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.activarUsuario(token);

            redirectAttributes.addFlashAttribute("exito",
                    "Su cuenta fue activada correctamente. "
                    + "Ya puede iniciar sesión.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/login";
    }
}