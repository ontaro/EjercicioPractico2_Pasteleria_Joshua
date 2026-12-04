package com.pasteleria.service;

import com.pasteleria.domain.Usuario;
import com.pasteleria.dto.RegistroDTO;
import com.pasteleria.repository.UsuarioRepository;
import com.pasteleria.repository.RolRepository;
import com.pasteleria.domain.Rol;
import com.pasteleria.repository.PedidoRepository;
import java.util.List;
import java.util.HashSet;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;
    private final PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public void registrarUsuario(RegistroDTO registro) {

        String username = registro.getUsername().trim();
        String correo = registro.getCorreo().trim();

        // Validar que las contraseñas coincidan
        if (!registro.getPassword().equals(
                registro.getConfirmarPassword())) {

            throw new IllegalArgumentException(
                    "Las contraseñas no coinciden");
        }

        // Validar el límite de BCrypt
        if (registro.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "La contraseña supera la longitud permitida");
        }

        // Validar nombre de usuario
        if (usuarioRepository.existsByUsernameIgnoreCase(username)) {

            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado");
        }

        // Validar correo electrónico
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {

            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }

        // Obtener el rol CLIENTE
        var rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el rol CLIENTE"));

        // Generar token de activación
        String token = UUID.randomUUID().toString();

        // Crear usuario
        Usuario usuario = new Usuario();

        usuario.setUsername(username);
        usuario.setNombre(registro.getNombre().trim());
        usuario.setApellidos(registro.getApellidos().trim());
        usuario.setCorreo(correo);

        usuario.setPassword(
                passwordEncoder.encode(registro.getPassword()));

        usuario.setActivo(false);
        usuario.setTokenActivacion(token);

        usuario.getRoles().add(rolCliente);

        // Guardar usuario
        usuarioRepository.saveAndFlush(usuario);

        // Enviar correo de activación
        correoService.enviarCorreoActivacion(
                usuario.getCorreo(),
                usuario.getNombre(),
                token);
    }

    @Override
    @Transactional
    public void activarUsuario(String token) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "El token de activación no es válido");
        }

        Usuario usuario = usuarioRepository
                .findByTokenActivacion(token)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El enlace de activación no es válido "
                        + "o ya fue utilizado"));

        usuario.setActivo(true);
        usuario.setTokenActivacion(null);

        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {

        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {

        return rolRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarUsuario(Integer idUsuario) {

        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe"));
    }

    @Override
    @Transactional
    public void guardarUsuario(Usuario usuario) {

        Usuario existente = buscarUsuario(usuario.getIdUsuario());

        String username = usuario.getUsername().trim();
        String correo = usuario.getCorreo().trim();

        boolean usernameDuplicado = usuarioRepository.findAll()
                .stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username)
                        && !u.getIdUsuario().equals(usuario.getIdUsuario()));

        if (usernameDuplicado) {

            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado");
        }

        boolean correoDuplicado = usuarioRepository.findAll()
                .stream()
                .anyMatch(u -> u.getCorreo().equalsIgnoreCase(correo)
                        && !u.getIdUsuario().equals(usuario.getIdUsuario()));

        if (correoDuplicado) {

            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }

        if (usuario.getRoles() == null
                || usuario.getRoles().isEmpty()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar al menos un rol");
        }

        var rolesSeleccionados = new HashSet<Rol>();

        for (Rol rol : usuario.getRoles()) {

            Rol rolExistente = rolRepository.findById(rol.getIdRol())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El rol seleccionado no existe"));

            rolesSeleccionados.add(rolExistente);
        }

        existente.setUsername(username);
        existente.setNombre(usuario.getNombre().trim());
        existente.setApellidos(usuario.getApellidos().trim());
        existente.setCorreo(correo);
        existente.setRoles(rolesSeleccionados);

        usuarioRepository.save(existente);
    }

    @Override
    @Transactional
    public void cambiarEstado(Integer idUsuario) {

        Usuario usuario = buscarUsuario(idUsuario);

        usuario.setActivo(!usuario.isActivo());

        usuario.setTokenActivacion(null);

        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void eliminarUsuario(Integer idUsuario) {

        Usuario usuario = buscarUsuario(idUsuario);

        if (pedidoRepository.existsByUsuario_IdUsuario(idUsuario)) {

            throw new IllegalArgumentException(
                    "No se puede eliminar un usuario "
                    + "que tiene pedidos asociados");
        }

        usuario.getRoles().clear();

        usuarioRepository.delete(usuario);
    }
}
