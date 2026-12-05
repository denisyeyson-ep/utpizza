package pe.denisyeyson.utpizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.denisyeyson.utpizza.model.ZonaDelivery;

import java.util.List;

@Repository
public interface ZonaDeliveryRepository extends JpaRepository<ZonaDelivery, Long> {

    List<ZonaDelivery> findByNombreContainingIgnoreCaseOrReferenciaContainingIgnoreCase(
            String nombre, String referencia);

    List<ZonaDelivery> findByActivoTrueOrderByNombreAsc();
}