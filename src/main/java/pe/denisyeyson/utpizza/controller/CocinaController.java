package pe.denisyeyson.utpizza.controller;

import lombok.AllArgsConstructor;
import org.springframework.ui.ModelMap;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.denisyeyson.utpizza.model.enums.EstadoPedido;
import pe.denisyeyson.utpizza.service.PedidoService;

@Controller
@AllArgsConstructor
@RequestMapping("/cocina")
public class CocinaController {

    private final PedidoService pedidoService;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(ModelMap model) {
        model.addAttribute("pedidosCocina", pedidoService.listarPedidosParaCocina());
        return "cocina/dashboard";
    }

    @PostMapping("/pedidos/{id}/preparar")
    public String iniciarPreparacion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.cambiarEstado(id, EstadoPedido.EN_PREPARACION);
            redirectAttributes.addFlashAttribute("mensajeCocina", "El pedido pasó a preparación.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorCocina", exception.getMessage());
        }
        return "redirect:/cocina/dashboard";
    }

    @PostMapping("/pedidos/{id}/listo")
    public String marcarListo(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.cambiarEstado(id, EstadoPedido.LISTO);
            redirectAttributes.addFlashAttribute("mensajeCocina", "El pedido está listo para despacho.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorCocina", exception.getMessage());
        }
        return "redirect:/cocina/dashboard";
    }
}
