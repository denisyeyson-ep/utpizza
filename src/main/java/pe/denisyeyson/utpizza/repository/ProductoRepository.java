package pe.denisyeyson.utpizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.denisyeyson.utpizza.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
}