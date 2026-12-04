package com.pasteleria.controller;

import com.pasteleria.domain.Usuario;
import com.pasteleria.domain.Rol;
import com.pasteleria.service.UsuarioService;
import java.security.Principal;
import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/listado")
    public String listado(Model model) {

        var usuarios = usuarioService.listarUsuarios();

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());

        return "usuarios/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(
            @PathVariable Integer idUsuario,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            model.addAttribute("usuario",
                    usuarioService.buscarUsuario(idUsuario));

            model.addAttribute("roles",
                    usuarioService.listarRoles());

            return "usuarios/modificar";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/usuarios/listado";
        }
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam Integer idUsuario,
            @RequestParam String username,
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String correo,
            @RequestParam(required = false) List<Integer> idRoles,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario existente =
                    usuarioService.buscarUsuario(idUsuario);

            if (username.isBlank() || nombre.isBlank()
                    || apellidos.isBlank() || correo.isBlank()) {

                throw new IllegalArgumentException(
                        "Todos los campos son obligatorios");
            }

            if (username.length() > 30 || nombre.length() > 40
                    || apellidos.length() > 60
                    || correo.length() > 75) {

                throw new IllegalArgumentException(
                        "Los datos superan la longitud permitida");
            }

            if (idRoles == null || idRoles.isEmpty()) {

                throw new IllegalArgumentException(
                        "Debe seleccionar al menos un rol");
            }

            var rolesSeleccionados = new HashSet<Rol>();

            for (Rol rol : usuarioService.listarRoles()) {

                if (idRoles.contains(rol.getIdRol())) {
                    rolesSeleccionados.add(rol);
                }
            }

            // Proteger la cuenta del administrador actual
            if (existente.getUsername()
                    .equals(principal.getName())) {

                boolean conservaAdmin = rolesSeleccionados
                        .stream()
                        .anyMatch(r -> r.getNombre().equals("ADMIN"));

                if (!conservaAdmin) {

                    throw new IllegalArgumentException(
                            "No puede quitar su propio rol ADMIN");
                }

                if (!existente.getUsername().equals(username.trim())) {

                    throw new IllegalArgumentException(
                            "No puede cambiar su propio nombre de usuario");
                }
            }

            Usuario usuario = new Usuario();

            usuario.setIdUsuario(idUsuario);
            usuario.setUsername(username);
            usuario.setNombre(nombre);
            usuario.setApellidos(apellidos);
            usuario.setCorreo(correo);
            usuario.setRoles(rolesSeleccionados);

            usuarioService.guardarUsuario(usuario);

            redirectAttributes.addFlashAttribute("exito",
                    "Usuario modificado correctamente");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/usuarios/modificar/" + idUsuario;
        }

        return "redirect:/usuarios/listado";
    }

    @PostMapping("/estado/{idUsuario}")
    public String cambiarEstado(
            @PathVariable Integer idUsuario,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario usuario =
                    usuarioService.buscarUsuario(idUsuario);

            if (usuario.getUsername().equals(principal.getName())) {

                throw new IllegalArgumentException(
                        "No puede desactivar su propia cuenta");
            }

            usuarioService.cambiarEstado(idUsuario);

            redirectAttributes.addFlashAttribute("exito",
                    "Estado del usuario actualizado correctamente");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/usuarios/listado";
    }

    @PostMapping("/eliminar/{idUsuario}")
    public String eliminar(
            @PathVariable Integer idUsuario,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario usuario =
                    usuarioService.buscarUsuario(idUsuario);

            if (usuario.getUsername().equals(principal.getName())) {

                throw new IllegalArgumentException(
                        "No puede eliminar su propia cuenta");
            }

            usuarioService.eliminarUsuario(idUsuario);

            redirectAttributes.addFlashAttribute("exito",
                    "Usuario eliminado correctamente");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/usuarios/listado";
    }
}