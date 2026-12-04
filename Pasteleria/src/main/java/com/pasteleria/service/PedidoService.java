package com.pasteleria.service;

import com.pasteleria.domain.Pedido;
import com.pasteleria.dto.CarritoDTO;
import java.util.List;

public interface PedidoService {

    Pedido confirmarPedido(String username, CarritoDTO carrito);

    List<Pedido> listarPedidosCliente(String username);

    Pedido buscarPedidoCliente(Integer idPedido, String username);
}