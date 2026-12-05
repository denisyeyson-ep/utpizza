package pe.denisyeyson.utpizza.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "repartidor")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Repartidor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del repartidor es obligatorio")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El celular del repartidor es obligatorio")
    @Column(nullable = false, length = 9)
    @Pattern(regexp = "\\d{9}", message = "El teléfono debe tener 9 dígitos")
    private String celular;

    @Column(nullable = false)
    private Boolean activo = true;

    public void setCelular(String celular) {
        this.celular = (celular == null || celular.isBlank()) ? null : celular.trim();
    }
}