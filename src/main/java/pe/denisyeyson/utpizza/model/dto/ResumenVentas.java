package pe.denisyeyson.utpizza.model.dto;

import java.math.BigDecimal;

public record ResumenVentas(
        BigDecimal montoBruto,
        Integer cantidadVentas
) {
}
