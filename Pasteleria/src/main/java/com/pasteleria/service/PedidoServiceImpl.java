package com.pasteleria.service;

import com.pasteleria.domain.Pedido;
import com.pasteleria.domain.DetallePedido;
import com.pasteleria.domain.Postre;
import com.pasteleria.domain.Usuario;
import com.pasteleria.dto.CarritoDTO;
import com.pasteleria.dto.ItemCarritoDTO;
import com.pasteleria.repository.PedidoRepository;
import com.pasteleria.repository.PostreRepository;
import com.pasteleria.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PostreRepository postreRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public Pedido confirmarPedido(String username, CarritoDTO carrito) {

        if (carrito == null || carrito.isVacio()) {

            throw new IllegalArgumentException(
                    "El carrito está vacío");
        }

        Usuario usuario = buscarCliente(username);

        Pedido pedido = new Pedido();

        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(Pedido.EstadoPedido.Activo);

        CarritoDTO carritoActualizado = new CarritoDTO();

        var itemsOrdenados = carrito.getItems()
                .stream()
                .sorted(Comparator.comparing(
                        ItemCarritoDTO::getIdPostre))
                .toList();

        for (ItemCarritoDTO item : itemsOrdenados) {

            Postre postre = postreRepository
                    .buscarPostreParaCompra(item.getIdPostre())
                    .orElseThrow(() -> new IllegalArgumentException(
                    "Uno de los postres ya no existe"));

            if (!postre.isActivo()) {

                throw new IllegalArgumentException(
                        "El postre " + postre.getNombre()
                        + " ya no está disponible");
            }

            if (item.getCantidad() <= 0) {

                throw new IllegalArgumentException(
                        "La cantidad solicitada no es válida");
            }

            if (item.getCantidad() > postre.getExistencias()) {

                throw new IllegalArgumentException(
                        "No hay suficientes existencias de "
                        + postre.getNombre());
            }

            // Validar que el precio no haya cambiado

            if (postre.getPrecio().compareTo(item.getPrecio()) != 0) {

                throw new IllegalArgumentException(
                        "El precio de " + postre.getNombre()
                        + " ha cambiado. Actualice su cantidad "
                        + "en el carrito antes de confirmar");
            }

            // Crear detalle del pedido

            DetallePedido detalle = new DetallePedido();

            detalle.setPedido(pedido);
            detalle.setPostre(postre);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioHistorico(postre.getPrecio());

            pedido.getDetalles().add(detalle);

            // Calcular las nuevas existencias

            postre.setExistencias(
                    postre.getExistencias() - item.getCantidad());

            postreRepository.save(postre);

            // Utilizar los datos actuales para calcular los totales

            ItemCarritoDTO itemActualizado = new ItemCarritoDTO();

            itemActualizado.setIdPostre(postre.getIdPostre());
            itemActualizado.setNombre(postre.getNombre());
            itemActualizado.setPrecio(postre.getPrecio());
            itemActualizado.setCantidad(item.getCantidad());
            itemActualizado.setExistencias(postre.getExistencias());

            carritoActualizado.getItems().add(itemActualizado);
        }

        // Establecer los totales del pedido

        pedido.setSubtotal(carritoActualizado.getSubtotal());
        pedido.setImpuesto(carritoActualizado.getImpuesto());
        pedido.setEnvio(carritoActualizado.getEnvio());
        pedido.setTotal(carritoActualizado.getTotal());

        // Guardar el pedido y sus detalles

        return pedidoRepository.save(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosCliente(String username) {

        Usuario usuario = buscarCliente(username);

        return pedidoRepository
                .findByUsuario_IdUsuarioOrderByFechaDesc(
                        usuario.getIdUsuario());
    }

    @Override
    @Transactional(readOnly = true)
    public Pedido buscarPedidoCliente(
            Integer idPedido, String username) {

        Usuario usuario = buscarCliente(username);

        Pedido pedido = pedidoRepository
                .findByIdPedidoAndUsuario_IdUsuario(
                        idPedido, usuario.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException(
                "El pedido no existe o no le pertenece"));

        // Cargar los detalles antes de finalizar la transacción

        pedido.getDetalles().size();

        return pedido;
    }

    private Usuario buscarCliente(String username) {

        Usuario usuario = usuarioRepository
                .findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                "El usuario no existe"));

        if (!usuario.isActivo()) {

            throw new IllegalArgumentException(
                    "El usuario se encuentra inactivo");
        }

        boolean esCliente = usuario.getRoles()
                .stream()
                .anyMatch(rol -> rol.getNombre().equals("CLIENTE"));

        if (!esCliente) {

            throw new IllegalArgumentException(
                    "El usuario no tiene permisos para realizar compras");
        }

        return usuario;
    }
}