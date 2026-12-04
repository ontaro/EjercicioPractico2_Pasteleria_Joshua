package com.pasteleria.repository;

import com.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository
        extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuario_IdUsuarioOrderByFechaDesc(
            Integer idUsuario);

    Optional<Pedido> findByIdPedidoAndUsuario_IdUsuario(
            Integer idPedido, Integer idUsuario);

    boolean existsByUsuario_IdUsuario(Integer idUsuario);
}