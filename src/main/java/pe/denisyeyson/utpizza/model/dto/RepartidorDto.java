package pe.denisyeyson.utpizza.model.dto;

public record RepartidorDto(
        Long id,
        String nombre,
        String celular,
        long cantEnviosPendientes,
        String estadoDelivery,
        boolean activo) {
}
