package com.pasteleria.controller;

import com.pasteleria.domain.Pedido;
import com.pasteleria.service.CarritoService;
import com.pasteleria.service.PedidoService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;
    private final CarritoService carritoService;

    @PostMapping("/confirmar")
    public String confirmar(
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Pedido pedido = pedidoService.confirmarPedido(
                    principal.getName(),
                    carritoService.obtenerCarrito());

            carritoService.vaciarCarrito();

            redirectAttributes.addFlashAttribute("exito",
                    "Pedido registrado correctamente");

            return "redirect:/pedidos/detalle/"
                    + pedido.getIdPedido();

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/carrito/listado";
        }
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Principal principal, Model model) {

        var pedidos = pedidoService.listarPedidosCliente(
                principal.getName());

        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());

        return "pedidos/listado";
    }

    @GetMapping("/detalle/{idPedido}")
    public String detalle(
            @PathVariable Integer idPedido,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            Pedido pedido = pedidoService.buscarPedidoCliente(
                    idPedido, principal.getName());

            model.addAttribute("pedido", pedido);

            return "pedidos/detalle";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/pedidos/mis-pedidos";
        }
    }
}