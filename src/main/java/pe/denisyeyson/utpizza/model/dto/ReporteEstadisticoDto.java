package pe.denisyeyson.utpizza.model.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReporteEstadisticoDto(
        BigDecimal montoBruto,
        Integer cantidadPedidos,
        BigDecimal montoDelivery,
        List<MontoPorDia> montoPorDia,
        List<EntregasRepartidor> entregasRepartidor
) {
    public record MontoPorDia(
            String dia,
            BigDecimal monto
    ) {
    }

    public record EntregasRepartidor(
            String nombreRepartidor,
            Long cantidadRepartos
    ) {
    }
}
