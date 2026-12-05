package pe.denisyeyson.utpizza.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Entity
@Table(name = "zona_delivery")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ZonaDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @NotBlank(message = "El nombre de la zona es obligatorio")
    @Column(nullable = false, unique = true, length = 50)
    String nombre;

    @Min(value = 0, message = "El costo de envío no puede ser negativo")
    @Column(name = "costo_envio", nullable = false, precision = 8, scale = 2)
    BigDecimal costoEnvio;

    @Size(max = 100)
    String referencia;

    Boolean activo = true;

    public void setReferencia(String referencia) {
        this.referencia = (referencia == null || referencia.isBlank()) ? null : referencia.trim();
    }
}