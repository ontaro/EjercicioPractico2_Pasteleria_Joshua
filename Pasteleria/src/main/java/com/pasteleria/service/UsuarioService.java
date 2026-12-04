package com.pasteleria.service;

import com.pasteleria.domain.Usuario;
import com.pasteleria.domain.Rol;
import com.pasteleria.dto.RegistroDTO;
import java.util.List;

public interface UsuarioService {

    void registrarUsuario(RegistroDTO registro);

    void activarUsuario(String token);

    List<Usuario> listarUsuarios();

    List<Rol> listarRoles();

    Usuario buscarUsuario(Integer idUsuario);

    void guardarUsuario(Usuario usuario);

    void cambiarEstado(Integer idUsuario);

    void eliminarUsuario(Integer idUsuario);
}