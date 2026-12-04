package com.pasteleria.service;

import com.pasteleria.dto.CarritoDTO;

public interface CarritoService {

    CarritoDTO obtenerCarrito();

    void agregarPostre(Integer idPostre, int cantidad);

    void actualizarCantidad(Integer idPostre, int cantidad);

    void eliminarPostre(Integer idPostre);

    void vaciarCarrito();
}