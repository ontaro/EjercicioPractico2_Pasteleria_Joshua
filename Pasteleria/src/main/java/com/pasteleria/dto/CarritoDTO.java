package com.pasteleria.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class CarritoDTO implements Serializable {

    private List<ItemCarritoDTO> items = new ArrayList<>();

    private static final BigDecimal IVA =
            new BigDecimal("0.13");

    private static final BigDecimal COSTO_ENVIO =
            new BigDecimal("1500.00");

    public BigDecimal getSubtotal() {

        return items.stream()
                .map(ItemCarritoDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getImpuesto() {

        return getSubtotal()
                .multiply(IVA)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getEnvio() {

        return items.isEmpty()
                ? BigDecimal.ZERO
                : COSTO_ENVIO;
    }

    public BigDecimal getTotal() {

        return getSubtotal()
                .add(getImpuesto())
                .add(getEnvio());
    }

    public int getTotalArticulos() {

        return items.stream()
                .mapToInt(ItemCarritoDTO::getCantidad)
                .sum();
    }

    public boolean isVacio() {

        return items.isEmpty();
    }
}