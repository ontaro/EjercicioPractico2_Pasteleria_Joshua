package com.pasteleria.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 30)
    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Column(nullable = false, length = 100)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private String password;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 40)
    @Column(nullable = false, length = 40)
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Debe ingresar un correo valido")
    @Size(max = 75)
    @Column(nullable = false, unique = true, length = 75)
    private String correo;

    @Column(nullable = false)
    private boolean activo = false;

    @Column(name = "token_activacion", length = 64)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private String tokenActivacion;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "usuario_rol",
        joinColumns = @JoinColumn(name = "id_usuario"),
        inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Rol> roles = new HashSet<>();
}