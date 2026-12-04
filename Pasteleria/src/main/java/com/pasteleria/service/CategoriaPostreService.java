package com.pasteleria.service;

import com.pasteleria.domain.CategoriaPostre;
import java.util.List;

public interface CategoriaPostreService {

    List<CategoriaPostre> listarCategorias();

    List<CategoriaPostre> listarCategoriasActivas();

    CategoriaPostre buscarCategoria(Integer idCategoria);

    void guardarCategoria(CategoriaPostre categoria);

    void eliminarCategoria(Integer idCategoria);
}