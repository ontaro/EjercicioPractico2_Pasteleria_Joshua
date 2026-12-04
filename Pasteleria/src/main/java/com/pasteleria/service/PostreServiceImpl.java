package com.pasteleria.service;

import com.pasteleria.domain.CategoriaPostre;
import com.pasteleria.domain.Postre;
import com.pasteleria.repository.CategoriaPostreRepository;
import com.pasteleria.repository.DetallePedidoRepository;
import com.pasteleria.repository.PostreRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;
    private final CategoriaPostreRepository categoriaRepository;
    private final DetallePedidoRepository detalleRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Postre> listarPostres() {
        return postreRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> listarPostresActivos() {
        return postreRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Postre buscarPostre(Integer idPostre) {
        return postreRepository.findById(idPostre)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El postre no existe"));
    }

    @Override
    @Transactional
    public void guardarPostre(Postre postre) {

        if (postre.getPrecio() == null
                || postre.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El precio debe ser mayor a cero");
        }

        if (postre.getExistencias() < 0) {
            throw new IllegalArgumentException(
                    "Las existencias no pueden ser negativas");
        }

        if (postre.getCategoriaPostre() == null
                || postre.getCategoriaPostre().getIdCategoria() == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una categoria");
        }

        CategoriaPostre categoria = categoriaRepository
                .findById(postre.getCategoriaPostre().getIdCategoria())
                .orElseThrow(() -> new IllegalArgumentException(
                        "La categoria seleccionada no existe"));

        postre.setCategoriaPostre(categoria);

        postreRepository.save(postre);
    }

    @Override
    @Transactional
    public void eliminarPostre(Integer idPostre) {

        buscarPostre(idPostre);

        if (detalleRepository.existsByPostre_IdPostre(idPostre)) {

            throw new IllegalArgumentException(
                    "No se puede eliminar un postre "
                    + "asociado a pedidos anteriores");
        }

        postreRepository.deleteById(idPostre);
    }

    // Consulta derivada
    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultarPorCategoria(Integer idCategoria) {

        return postreRepository
                .findByCategoriaPostre_IdCategoriaAndActivoTrueOrderByNombreAsc(
                        idCategoria);
    }

    // Consulta JPQL
    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultarPorPrecio(
            BigDecimal minimo, BigDecimal maximo) {

        if (minimo == null || maximo == null
                || minimo.compareTo(BigDecimal.ZERO) < 0
                || minimo.compareTo(maximo) > 0) {

            throw new IllegalArgumentException(
                    "El rango de precios no es valido");
        }

        return postreRepository.consultarPorRangoPrecio(
                minimo, maximo);
    }

    // Consulta SQL nativa
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> obtenerReporteVentas() {

        return postreRepository.generarReporteVentas();
    }
}