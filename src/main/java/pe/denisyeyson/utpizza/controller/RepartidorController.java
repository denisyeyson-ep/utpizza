package pe.denisyeyson.utpizza.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.ui.ModelMap;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.denisyeyson.utpizza.service.RepartidorService;
import pe.denisyeyson.utpizza.service.PedidoService;

@Controller
@RequestMapping("/repartidor")
public class RepartidorController {

    private final RepartidorService repartidorService;
    private final PedidoService pedidoService;

    public RepartidorController(RepartidorService repartidorService, PedidoService pedidoService) {
        this.repartidorService = repartidorService;
        this.pedidoService = pedidoService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(HttpSession session, ModelMap model) {
        Long repartidorId = (Long) session.getAttribute(LoginController.SESSION_REPARTIDOR_ID_ATTRIBUTE);
        var repartidor = repartidorService.buscarPorId(repartidorId);
        if (repartidor==null) {
            session.invalidate();
            return "redirect:/?error=repartidor";
        }
        model.addAttribute("repartidorNombre", repartidor.getNombre());
        model.addAttribute("pedidosAsignados",
                pedidoService.listarPedidosActivosPorRepartidor(repartidorId));
        model.addAttribute("entregasDelDia",
                pedidoService.listarEntregasDelDiaPorRepartidor(repartidorId));
        return "repartidor/dashboard";
    }

    @PostMapping("/pedidos/{pedidoId}/iniciar")
    public String iniciarReparto(
            @PathVariable Long pedidoId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long repartidorId = (Long) session.getAttribute(LoginController.SESSION_REPARTIDOR_ID_ATTRIBUTE);
        try {
            pedidoService.iniciarReparto(pedidoId, repartidorId);
            redirectAttributes.addFlashAttribute("mensajeReparto", "Reparto iniciado.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorReparto", exception.getMessage());
        }
        return "redirect:/repartidor/dashboard";
    }

    @PostMapping("/pedidos/{pedidoId}/entregado")
    public String confirmarEntrega(
            @PathVariable Long pedidoId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long repartidorId = (Long) session.getAttribute(LoginController.SESSION_REPARTIDOR_ID_ATTRIBUTE);
        try {
            pedidoService.confirmarEntrega(pedidoId, repartidorId);
            redirectAttributes.addFlashAttribute("mensajeReparto", "Entrega confirmada correctamente.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorReparto", exception.getMessage());
        }
        return "redirect:/repartidor/dashboard";
    }
}
