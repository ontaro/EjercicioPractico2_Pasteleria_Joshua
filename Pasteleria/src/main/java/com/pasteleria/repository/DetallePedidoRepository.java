package com.pasteleria.repository;

import com.pasteleria.domain.DetallePedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository
        extends JpaRepository<DetallePedido, Integer> {

    List<DetallePedido> findByPedido_IdPedido(Integer idPedido);

    boolean existsByPostre_IdPostre(Integer idPostre);
}