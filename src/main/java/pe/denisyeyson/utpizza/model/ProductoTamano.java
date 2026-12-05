package pe.denisyeyson.utpizza.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import pe.denisyeyson.utpizza.model.enums.Tamano;

import java.math.BigDecimal;

@Entity
@Table(name = "producto_tamano")
@DynamicUpdate
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoTamano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tamano tamano; // PERSONAL, MEDIANA, FAMILIAR, UNICO

    @NotNull
    @Min(value = 0, message = "El precio debe ser mayor a 0")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal precio;

    @NotNull
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(nullable = false)
    private Integer stock;

    public boolean hayStock(int cantidadSolicitada) {
        return this.stock >= cantidadSolicitada;
    }

    public void descontarStock(int cantidadSolicitada) {
        if (hayStock(cantidadSolicitada)) {
            this.stock -= cantidadSolicitada;
        } else {
            throw new IllegalArgumentException("Stock insuficiente para el producto");
        }
    }

    public void devolverStock(int cantidadDevuelta) {
        this.stock += cantidadDevuelta;
    }
}