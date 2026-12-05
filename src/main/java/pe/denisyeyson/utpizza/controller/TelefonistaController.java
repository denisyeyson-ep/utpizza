package pe.denisyeyson.utpizza.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.denisyeyson.utpizza.model.Cliente;
import pe.denisyeyson.utpizza.model.Pedido;
import pe.denisyeyson.utpizza.model.ZonaDelivery;
import pe.denisyeyson.utpizza.model.dto.PedidoDto;
import pe.denisyeyson.utpizza.model.dto.RepartidorDto;
import pe.denisyeyson.utpizza.model.enums.EstadoPedido;
import pe.denisyeyson.utpizza.model.enums.TipoAtencion;
import pe.denisyeyson.utpizza.service.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
@RequestMapping("/telefonista")
public class TelefonistaController {

    private final PedidoService pedidoService;
    private final ProductoService productoService;
    private final ZonaDeliveryService zonaDeliveryService;
    private final ClienteService clienteService;
    private final RepartidorService repartidorService;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(ModelMap model) {
        model.addAttribute("catalogo", productoService.listarActivos());
        model.addAttribute("zonasActivas", zonaDeliveryService.listarActivas());
        model.addAttribute("pedidosDelDia", pedidoService.listarPedidosDelDia());
        return "telefonista/dashboard";
    }

    @GetMapping("/clientes/buscar")
    @ResponseBody
    public ResponseEntity<Map<String, String>> buscarClientePorCelular(@RequestParam String celular) {
        Cliente cliente = clienteService.buscarPorCelular(celular);
        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "nombre", cliente.getNombre(),
                "email", cliente.getEmail() == null ? "" : cliente.getEmail()));
    }

    @PostMapping("/pedidos")
    public String registrarPedido(@ModelAttribute PedidoDto pedidoDto, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.registrar(pedidoDto);
            redirectAttributes.addFlashAttribute("mensajePedido", "Pedido registrado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorPedido", exception.getMessage());
        }
        return "redirect:/telefonista/dashboard";
    }

    @PostMapping("/pedidos/{pedidoId}/cancelar")
    public String cancelarPedido(@PathVariable Long pedidoId, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.cancelar(pedidoId);
            redirectAttributes.addFlashAttribute("mensajePedido", "Pedido cancelado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorPedido", exception.getMessage());
        }
        return "redirect:/telefonista/dashboard";
    }

    @GetMapping({"/seguimiento"})
    public String seguimiento(ModelMap model) {
        List<Pedido> pedidosDelivery = pedidoService.listarPedidosDelDia().stream()
                .filter(Pedido::esDelivery)
                .toList();
        model.addAttribute("pedidosDelDia", pedidosDelivery);
        model.addAttribute("cantidadPedidosEnRuta", pedidosDelivery.stream()
                .filter(pedido -> pedido.getEstado() == EstadoPedido.EN_REPARTO)
                .count());
        model.addAttribute("cantidadEntregados", pedidosDelivery.stream()
                .filter(pedido -> pedido.getEstado() == EstadoPedido.ENTREGADO)
                .count());
        return "telefonista/seguimiento";
    }

    @GetMapping("/despacho")
    public String vistaDespacho(ModelMap model) {
        List<RepartidorDto> repartidores = repartidorService.listarActivos();
        repartidores.removeIf(repartidor -> repartidor.cantEnviosPendientes() == 3);
        List<Pedido> pedidosDelDia = pedidoService.listarPedidosDelDia();

        model.addAttribute("pedidosParaDespacho", pedidoService.listarPedidosParaDespacho());
        model.addAttribute("pedidosEnRuta", pedidosDelDia.stream()
                .filter(Pedido::esDelivery)
                .filter(pedido -> pedido.getEstado() == EstadoPedido.EN_REPARTO
                        || (pedido.getEstado() == EstadoPedido.LISTO && pedido.getRepartidor() != null))
                .toList());
        model.addAttribute("repartidoresDisponibles", repartidores);
        model.addAttribute("cantidadRepartidoresDisponibles", repartidores.size());
        model.addAttribute("cantidadPedidosEnRuta", pedidosDelDia.stream()
                .filter(Pedido::esDelivery)
                .filter(pedido -> pedido.getEstado() == EstadoPedido.EN_REPARTO
                        || (pedido.getEstado() == EstadoPedido.LISTO && pedido.getRepartidor() != null))
                .count());
        return "telefonista/despacho";
    }

    @PostMapping("/despacho/pedidos/{pedidoId}/asignar")
    public String asignarRepartidor(
            @PathVariable Long pedidoId,
            @RequestParam Long repartidorId,
            RedirectAttributes redirectAttributes) {
        try {
            pedidoService.asignarRepartidor(pedidoId, repartidorId);
            redirectAttributes.addFlashAttribute("mensajeDespacho", "Repartidor asignado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorDespacho", exception.getMessage());
        }
        return "redirect:/telefonista/despacho";
    }
}
