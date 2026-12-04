package com.pasteleria.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "detalle_pedido")
public class DetallePedido implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Integer idDetalle;

    @ManyToOne
    @JoinColumn(name = "id_pedido", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "id_postre", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Postre postre;

    @Column(name = "precio_historico", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal precioHistorico;

    @Column(nullable = false)
    private int cantidad;

    @Transient
    public BigDecimal getImporteDetalle() {
        return precioHistorico.multiply(
                BigDecimal.valueOf(cantidad));
    }
}