package com.pasteleria.service;

import com.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;

public interface PostreService {

    List<Postre> listarPostres();

    List<Postre> listarPostresActivos();

    Postre buscarPostre(Integer idPostre);

    void guardarPostre(Postre postre);

    void eliminarPostre(Integer idPostre);

    List<Postre> consultarPorCategoria(Integer idCategoria);

    List<Postre> consultarPorPrecio(
            BigDecimal minimo, BigDecimal maximo);

    List<Object[]> obtenerReporteVentas();
}