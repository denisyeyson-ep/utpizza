package pe.denisyeyson.utpizza.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoDto(
        Long pedidoId,
        String pedidoCodigo,
        Long clienteId,
        String clienteNombre,
        String clienteCelular,
        String clienteEmail,
        Long zonaId,
        Long repartidorId,
        String tipoAtencion,
        Integer numeroMesa,
        String direccionEntrega,
        List<PedidoDetalleDto> detalles,
        BigDecimal costoEnvio,
        BigDecimal costoTotal,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaEntrega,
        boolean estado
) {
    public record PedidoDetalleDto(
            Long detalleId,
            Long productoTamanoId,
            Integer cantidad,
            BigDecimal productoPrecioUnitario
    ) {
    }
}
