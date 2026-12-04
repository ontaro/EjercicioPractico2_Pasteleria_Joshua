package com.pasteleria.repository;

import com.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostreRepository
        extends JpaRepository<Postre, Integer> {

    List<Postre> findByActivoTrueOrderByNombreAsc();

    boolean existsByCategoriaPostre_IdCategoria(Integer idCategoria);

    // Consulta derivada
    List<Postre> findByCategoriaPostre_IdCategoriaAndActivoTrueOrderByNombreAsc(
            Integer idCategoria);

    // Consulta JPQL
    @Query("""
           SELECT p FROM Postre p
           WHERE p.existencias > 0
           AND p.precio BETWEEN :minimo AND :maximo
           ORDER BY p.precio ASC
           """)
    List<Postre> consultarPorRangoPrecio(
            @Param("minimo") BigDecimal minimo,
            @Param("maximo") BigDecimal maximo);

    // Consulta SQL nativa
    @Query(value = """
           SELECT p.nombre AS nombre,
                  SUM(d.cantidad) AS unidadesVendidas,
                  SUM(d.cantidad * d.precio_historico) AS montoTotal
           FROM postre p
           INNER JOIN detalle_pedido d
               ON p.id_postre = d.id_postre
           INNER JOIN pedido pe
               ON d.id_pedido = pe.id_pedido
           WHERE pe.estado <> 'Anulado'
           GROUP BY p.id_postre, p.nombre
           ORDER BY montoTotal DESC
           """, nativeQuery = true)
    List<Object[]> generarReporteVentas();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Postre p WHERE p.idPostre = :idPostre")
    Optional<Postre> buscarPostreParaCompra(
            @Param("idPostre") Integer idPostre);
}
