package com.pasteleria.service;

import com.pasteleria.domain.Postre;
import com.pasteleria.dto.CarritoDTO;
import com.pasteleria.dto.ItemCarritoDTO;
import com.pasteleria.repository.PostreRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CarritoServiceImpl implements CarritoService {

    private final PostreRepository postreRepository;
    private final HttpSession session;

    private static final String CARRITO_SESION = "carrito";

    @Override
    public CarritoDTO obtenerCarrito() {

        CarritoDTO carrito = (CarritoDTO)
                session.getAttribute(CARRITO_SESION);

        if (carrito == null) {

            carrito = new CarritoDTO();

            session.setAttribute(CARRITO_SESION, carrito);
        }

        return carrito;
    }

    @Override
    public void agregarPostre(Integer idPostre, int cantidad) {

        Postre postre = buscarPostreDisponible(idPostre);

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero");
        }

        CarritoDTO carrito = obtenerCarrito();

        ItemCarritoDTO itemExistente = carrito.getItems()
                .stream()
                .filter(i -> i.getIdPostre().equals(idPostre))
                .findFirst()
                .orElse(null);

        if (itemExistente != null) {

            long nuevaCantidad =
                    (long) itemExistente.getCantidad() + cantidad;

            if (nuevaCantidad > postre.getExistencias()) {

                throw new IllegalArgumentException(
                        "No hay suficientes existencias");
            }

            itemExistente.setCantidad((int) nuevaCantidad);
            itemExistente.setPrecio(postre.getPrecio());
            itemExistente.setNombre(postre.getNombre());
            itemExistente.setExistencias(postre.getExistencias());

        } else {

            validarCantidad(postre, cantidad);

            ItemCarritoDTO item = new ItemCarritoDTO();

            item.setIdPostre(postre.getIdPostre());
            item.setNombre(postre.getNombre());
            item.setPrecio(postre.getPrecio());
            item.setCantidad(cantidad);
            item.setExistencias(postre.getExistencias());

            carrito.getItems().add(item);
        }

        session.setAttribute(CARRITO_SESION, carrito);
    }

    @Override
    public void actualizarCantidad(Integer idPostre, int cantidad) {

        CarritoDTO carrito = obtenerCarrito();

        ItemCarritoDTO item = carrito.getItems()
                .stream()
                .filter(i -> i.getIdPostre().equals(idPostre))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                "El postre no se encuentra en el carrito"));

        Postre postre = buscarPostreDisponible(idPostre);

        validarCantidad(postre, cantidad);

        item.setCantidad(cantidad);
        item.setNombre(postre.getNombre());
        item.setPrecio(postre.getPrecio());
        item.setExistencias(postre.getExistencias());

        session.setAttribute(CARRITO_SESION, carrito);
    }

    @Override
    public void eliminarPostre(Integer idPostre) {

        CarritoDTO carrito = obtenerCarrito();

        boolean eliminado = carrito.getItems()
                .removeIf(i -> i.getIdPostre().equals(idPostre));

        if (!eliminado) {

            throw new IllegalArgumentException(
                    "El postre no se encuentra en el carrito");
        }

        session.setAttribute(CARRITO_SESION, carrito);
    }

    @Override
    public void vaciarCarrito() {

        session.removeAttribute(CARRITO_SESION);
    }

    private Postre buscarPostreDisponible(Integer idPostre) {

        Postre postre = postreRepository.findById(idPostre)
                .orElseThrow(() -> new IllegalArgumentException(
                "El postre no existe"));

        if (!postre.isActivo()) {

            throw new IllegalArgumentException(
                    "El postre no está disponible");
        }

        if (postre.getExistencias() <= 0) {

            throw new IllegalArgumentException(
                    "El postre está agotado");
        }

        return postre;
    }

    private void validarCantidad(Postre postre, int cantidad) {

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero");
        }

        if (cantidad > postre.getExistencias()) {

            throw new IllegalArgumentException(
                    "No hay suficientes existencias. "
                    + "Disponibles: " + postre.getExistencias());
        }
    }
}