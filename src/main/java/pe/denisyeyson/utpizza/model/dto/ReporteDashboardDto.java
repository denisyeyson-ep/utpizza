package pe.denisyeyson.utpizza.model.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReporteDashboardDto(
        BigDecimal montoVentasDia,
        Integer cantidadPedidos,
        Integer tiempoPromedioEntrega,
        Integer cantidadRepartidoresActivos,
        Integer cantidadRepartidoresTotal,
        List<MontoPorHora> ventasPorHora,
        List<TopProductos> topProductos

) {
    public record MontoPorHora(
            Integer hora,
            BigDecimal monto,
            BigDecimal montoAcumulado
    ) {
    }

    public record TopProductos(
            String nombreProducto,
            Long cantidadVendida
    ) {
    }
}
