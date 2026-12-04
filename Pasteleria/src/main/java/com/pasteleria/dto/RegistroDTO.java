package com.pasteleria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistroDTO {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 30)
    private String username;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 40)
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 60)
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Debe ingresar un correo válido")
    @Size(max = 75)
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 64,
            message = "La contraseña debe tener entre 8 y 64 caracteres")
    private String password;

    @NotBlank(message = "Debe confirmar la contraseña")
    private String confirmarPassword;
}