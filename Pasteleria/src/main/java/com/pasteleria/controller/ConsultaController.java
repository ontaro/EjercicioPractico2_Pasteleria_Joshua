package com.pasteleria.controller;

import com.pasteleria.service.CategoriaPostreService;
import com.pasteleria.service.PostreService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
@RequiredArgsConstructor
public class ConsultaController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;

    @GetMapping("/postres")
    public String consultas(Model model) {

        model.addAttribute("categorias",
                categoriaService.listarCategoriasActivas());

        return "consultas/postres";
    }

    // Consulta derivada
    @GetMapping("/derivada")
    public String consultaDerivada(
            @RequestParam Integer idCategoria,
            Model model) {

        var postres = postreService.consultarPorCategoria(idCategoria);

        model.addAttribute("categorias",
                categoriaService.listarCategoriasActivas());

        model.addAttribute("resultadosDerivada", postres);
        model.addAttribute("idCategoria", idCategoria);

        return "consultas/postres";
    }

    // Consulta JPQL
    @GetMapping("/jpql")
    public String consultaJPQL(
            @RequestParam BigDecimal minimo,
            @RequestParam BigDecimal maximo,
            Model model) {

        model.addAttribute("categorias",
                categoriaService.listarCategoriasActivas());

        model.addAttribute("minimo", minimo);
        model.addAttribute("maximo", maximo);

        try {

            var postres = postreService.consultarPorPrecio(
                    minimo, maximo);

            model.addAttribute("resultadosJPQL", postres);

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
        }

        return "consultas/postres";
    }

    // Consulta SQL nativa
    @GetMapping("/reporte")
    public String reporte(Model model) {

        return "consultas/reporte";
    }

    @GetMapping("/reporte/ejecutar")
    public String consultaNativa(Model model) {

        var ventas = postreService.obtenerReporteVentas();

        model.addAttribute("resultadosVentas", ventas);

        return "consultas/reporte";
    }
}