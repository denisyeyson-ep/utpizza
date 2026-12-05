package pe.denisyeyson.utpizza.model.dto;

import pe.denisyeyson.utpizza.model.enums.Tamano;

import java.math.BigDecimal;
import java.util.List;

public record ProductoFormDto(
        Long id,
        String nombre,
        String descripcion,
        Long categoriaId,
        Boolean activo,
        List<TamanoFormDto> tamanos
) {
    public record TamanoFormDto(
            Long id,
            Tamano tamano,
            BigDecimal precio,
            Integer stock
    ) {
    }
}
