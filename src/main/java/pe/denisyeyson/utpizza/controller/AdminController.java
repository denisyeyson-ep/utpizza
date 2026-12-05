package pe.denisyeyson.utpizza.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import pe.denisyeyson.utpizza.model.Categoria;
import pe.denisyeyson.utpizza.model.Pedido;
import pe.denisyeyson.utpizza.model.Repartidor;
import pe.denisyeyson.utpizza.model.ZonaDelivery;
import pe.denisyeyson.utpizza.model.dto.*;
import pe.denisyeyson.utpizza.service.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final ZonaDeliveryService zonaDeliveryService;
    private final RepartidorService repartidorService;
    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final ReporteService reporteService;
    private final PedidoService pedidoService;

    @GetMapping({"", "/", "dashboard"})
    public String dashboard(ModelMap model) {
        ReporteDashboardDto reporteDashboardDto = reporteService.obtenerReporteDashboard();
        List<Pedido> pedidosDelivery = pedidoService.listarPedidosDelDia();
        model.addAttribute("datosDashboard", reporteDashboardDto);
        model.addAttribute("pedidosDelDia", pedidosDelivery);
        return "/admin/dashboard";
    }

    @GetMapping("/productos")
    public String vistaProductos(
            @RequestParam(defaultValue = "") String buscarProducto,
            @RequestParam(required = false) Long categoriaId,
            ModelMap model) {
        List<Categoria> categorias = categoriaService.listarTodo();
        List<Categoria> categoriasActivas = categoriaService.listarActivas();
        List<ProductoDto> productos = productoService.buscarProductos(buscarProducto, categoriaId);
        model.addAttribute("categorias", categorias);
        model.addAttribute("categoriasActivas", categoriasActivas);
        model.addAttribute("productos", productos);
        model.addAttribute("buscarProducto", buscarProducto);
        model.addAttribute("categoriaId", categoriaId);
        return "/admin/productos";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute ProductoFormDto producto) {
        productoService.guardar(producto);
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/categoria/guardar")
    public String guardarCategoria(@ModelAttribute Categoria categoria) { // ajusta el nombre de tu entidad
        categoriaService.guardar(categoria);
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/activar/{id}")
    public String activarProducto(@PathVariable Long id) {
        productoService.activar(id);
        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/desactivar/{id}")
    public String desactivarProducto(@PathVariable Long id) {
        productoService.desactivar(id);
        return "redirect:/admin/productos";
    }

    //Controlador de repartidor
    @GetMapping("/repartidores")
    public String vistaRepartidores(@RequestParam(defaultValue = "") String buscarRepartidor, ModelMap model) {
        List<RepartidorDto> repartidoresDto = repartidorService.buscarPorNombreEstadoCelular(buscarRepartidor);
        model.addAttribute("repartidores", repartidoresDto);
        model.addAttribute("buscarRepartidor", buscarRepartidor);
        return "/admin/repartidores";
    }

    @PostMapping("/repartidores/activar/{id}")
    public String activarRepartidor(@PathVariable Long id) {
        repartidorService.activar(id);
        return "redirect:/admin/repartidores";
    }

    @PostMapping("/repartidores/desactivar/{id}")
    public String desactivarRepartidor(@PathVariable Long id) {
        repartidorService.desactivar(id);
        return "redirect:/admin/repartidores";
    }

    @PostMapping("/repartidores/guardar")
    public String guardarRepartidor(@ModelAttribute Repartidor repartidor) {
        repartidorService.guardar(repartidor);
        return "redirect:/admin/repartidores";
    }

    //Controlador de zonas
    @GetMapping("/zonas")
    public String vistaZonas(@RequestParam(defaultValue = "") String buscarZonaOReferencia, ModelMap model) {
        model.addAttribute("zonas", zonaDeliveryService.buscarPorNombreOReferencia(buscarZonaOReferencia));
        model.addAttribute("buscarZonaOReferencia", buscarZonaOReferencia);
        return "/admin/zonas";
    }

    @PostMapping("/zonas/activar/{id}")
    public String activarZona(@PathVariable Long id) {
        zonaDeliveryService.activar(id);
        return "redirect:/admin/zonas";
    }

    @PostMapping("/zonas/desactivar/{id}")
    public String desactivarZona(@PathVariable Long id) {
        zonaDeliveryService.desactivar(id);
        return "redirect:/admin/zonas";
    }

    @PostMapping("/zonas/guardar")
    public String guardarZona(@ModelAttribute ZonaDelivery zona) { // ajusta el nombre de tu entidad
        zonaDeliveryService.guardar(zona);
        return "redirect:/admin/zonas";
    }

    @GetMapping("/reportes")
    public String vistaReportes(@RequestParam(required = false) LocalDate fechaInicio,
                                @RequestParam(required = false) LocalDate fechaFin,
                                @RequestParam(required = false) Long zonaId,
                                ModelMap model) {
        LocalDate hoy = LocalDate.now();
        fechaInicio = fechaInicio != null ? fechaInicio : hoy.minusDays(10);
        fechaFin = fechaFin != null ? fechaFin : hoy;
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("zonaId", zonaId);
        model.addAttribute("listaZonas", zonaDeliveryService.listarActivas());
        model.addAttribute("reporteEstadistico", reporteService.obtenerReporteEstadistico(fechaInicio.atStartOfDay(), fechaFin.atTime(LocalTime.of(23, 59, 59, 999_999_000)), zonaId));
        return "/admin/reportes";
    }
}
