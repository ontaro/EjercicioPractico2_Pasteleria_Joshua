package com.pasteleria.service;

import com.pasteleria.domain.CategoriaPostre;
import com.pasteleria.repository.CategoriaPostreRepository;
import com.pasteleria.repository.PostreRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoriaPostreServiceImpl
        implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaRepository;
    private final PostreRepository postreRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> listarCategoriasActivas() {
        return categoriaRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaPostre buscarCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La categoria no existe"));
    }

    @Override
    @Transactional
    public void guardarCategoria(CategoriaPostre categoria) {

        categoria.setNombre(categoria.getNombre().trim());

        boolean nombreDuplicado = categoriaRepository.findAll()
                .stream()
                .anyMatch(c -> c.getNombre().equalsIgnoreCase(
                        categoria.getNombre())
                        && !c.getIdCategoria().equals(
                                categoria.getIdCategoria()));

        if (nombreDuplicado) {
            throw new IllegalArgumentException(
                    "Ya existe una categoria con ese nombre");
        }

        categoriaRepository.save(categoria);
    }

    @Override
    @Transactional
    public void eliminarCategoria(Integer idCategoria) {

        buscarCategoria(idCategoria);

        if (postreRepository.existsByCategoriaPostre_IdCategoria(
                idCategoria)) {

            throw new IllegalArgumentException(
                    "No se puede eliminar una categoria "
                    + "que contiene postres");
        }

        categoriaRepository.deleteById(idCategoria);
    }
}