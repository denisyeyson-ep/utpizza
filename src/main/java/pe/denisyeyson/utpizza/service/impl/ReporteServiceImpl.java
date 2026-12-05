package pe.denisyeyson.utpizza.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.denisyeyson.utpizza.model.Pedido;
import pe.denisyeyson.utpizza.model.dto.RepartidorDto;
import pe.denisyeyson.utpizza.model.dto.ReporteDashboardDto;
import pe.denisyeyson.utpizza.model.dto.ReporteEstadisticoDto;
import pe.denisyeyson.utpizza.model.dto.ResumenVentas;
import pe.denisyeyson.utpizza.model.enums.EstadoPedido;
import pe.denisyeyson.utpizza.repository.DetallePedidoRepository;
import pe.denisyeyson.utpizza.repository.PedidoRepository;
import pe.denisyeyson.utpizza.service.PedidoService;
import pe.denisyeyson.utpizza.service.RepartidorService;
import pe.denisyeyson.utpizza.service.ReporteService;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final RepartidorService repartidorService;
    private final PedidoService pedidoService;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    @Override
    public ReporteDashboardDto obtenerReporteDashboard() {

        List<ReporteDashboardDto.MontoPorHora> ventasPorHora = pedidoRepository.acumuladoPorHora(
                LocalDate.now().atTime(10, 0),
                LocalDate.now().atTime(23, 59)
        );

        List<ReporteDashboardDto.TopProductos> topProductos = detallePedidoRepository.topProductosHoy();

        List<Pedido> pedidos = pedidoService.listarPedidosDelDia();
        int cantidadPedidosEntregados = 0;
        double ventasAcumuladXDia = 0;
        int tiempoAcumulado = 0;
        int tiempoPromedioEntrega;
        for (Pedido pedido : pedidos) {
            if (pedido.getEstado().equals(EstadoPedido.ENTREGADO)) {
                cantidadPedidosEntregados++;
                ventasAcumuladXDia += pedido.getTotal().doubleValue();
                if (pedido.getTipoAtencion().equals(pe.denisyeyson.utpizza.model.enums.TipoAtencion.DELIVERY)) {
                    Duration duracion = Duration.between(pedido.getFechaEntrega(), pedido.getFechaCreacion());
                    tiempoAcumulado = (int) (tiempoAcumulado + duracion.toMinutes());
                }
            }
        }
        tiempoPromedioEntrega = (!pedidos.isEmpty()) ? tiempoAcumulado / pedidos.size() : 0;

        List<RepartidorDto> repartidores = repartidorService.listarActivos();
        int cantidadRepartidoresTotal = repartidores.size();

        repartidores.removeIf(repartidor -> repartidor.cantEnviosPendientes() == 3);
        int cantidadRepartidoresLibres = repartidores.size();

        return new ReporteDashboardDto(
                BigDecimal.valueOf(ventasAcumuladXDia),
                cantidadPedidosEntregados,
                tiempoPromedioEntrega,
                cantidadRepartidoresLibres,
                cantidadRepartidoresTotal,
                ventasPorHora,
                topProductos
        );
    }

    @Override
    public ReporteEstadisticoDto obtenerReporteEstadistico(LocalDateTime inicio, LocalDateTime fin, Long zonaId) {
        BigDecimal montoDelivery = pedidoRepository.sumTotalByEstadoAndFechaEntregaBetween(EstadoPedido.ENTREGADO.toString(), inicio, fin, zonaId);
        ResumenVentas resumenVentas = pedidoRepository.resumenVentas(inicio, fin, zonaId);
        List<ReporteEstadisticoDto.MontoPorDia> ventasPorDia = pedidoRepository.montosPorDia(inicio, fin, zonaId);
        List<ReporteEstadisticoDto.EntregasRepartidor> entregasPorRepartidor = pedidoRepository.entregasPorRepartidor(inicio, fin, zonaId);
        return new ReporteEstadisticoDto(
                resumenVentas.montoBruto(),
                resumenVentas.cantidadVentas(),
                montoDelivery,
                ventasPorDia,
                entregasPorRepartidor
        );
    }
}
