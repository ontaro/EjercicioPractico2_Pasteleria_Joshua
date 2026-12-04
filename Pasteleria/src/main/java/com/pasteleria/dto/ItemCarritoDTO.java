package com.pasteleria.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class ItemCarritoDTO implements Serializable {

    private Integer idPostre;

    private String nombre;

    private BigDecimal precio;

    private int cantidad;

    private int existencias;

    public BigDecimal getSubtotal() {

        return precio.multiply(
                BigDecimal.valueOf(cantidad));
    }
}