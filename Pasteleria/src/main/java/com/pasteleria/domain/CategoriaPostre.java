package com.pasteleria.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "categoria_postre")
public class CategoriaPostre implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Integer idCategoria;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 40)
    @Column(nullable = false, unique = true, length = 40)
    private String nombre;

    @Size(max = 150)
    @Column(length = 150)
    private String descripcion;

    @Column(nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "categoriaPostre")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Postre> postres = new ArrayList<>();
}