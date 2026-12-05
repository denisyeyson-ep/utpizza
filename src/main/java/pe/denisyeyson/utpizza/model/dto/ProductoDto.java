package pe.denisyeyson.utpizza.model.dto;

import java.math.BigDecimal;

public record ProductoDto(
        Long productoTamanoId,
        String productoTamanoTamano,
        BigDecimal productoTamanoPrecio,
        Integer productoTamanoStock,
        Long productoId,
        String productoNombre,
        String productoDescripcion,
        Boolean productoActivo,
        Long categoriaId,
        String categoriaNombre
) {
}
