package pe.denisyeyson.utpizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.denisyeyson.utpizza.model.Repartidor;
import pe.denisyeyson.utpizza.model.dto.RepartidorDto;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepartidorRepository extends JpaRepository<Repartidor, Long> {

    List<Repartidor> findAllByOrderByNombre();

    List<Repartidor> findByActivoTrueOrderByNombreAsc();

    Optional<Repartidor> findById(Long id);

    Optional<Repartidor> findByIdAndActivoTrue(Long id);

    @Query(value = """
            SELECT r.id                                                         AS id,
                   r.nombre                                                     AS nombre,
                   regexp_replace(
                           regexp_replace(r.celular, '\\D', '', 'g'),
                           '(\\d{3})(\\d{3})(\\d{3})',
                           '\\1 \\2 \\3'
                   )                                                            AS celular,
                   COUNT(p.id)                                                  AS cantenviospendientes,
                   CASE WHEN COUNT(p.id) = 0 THEN 'LIBRE' ELSE 'EN_REPARTO' END AS estadodelivery,
                   r.activo                                                     AS activo
            FROM repartidor r
                     LEFT JOIN pedido p
                               ON r.id = p.repartidor_id
                                   AND p.estado NOT IN ('ENTREGADO', 'CANCELADO')
            GROUP BY r.id, r.nombre, r.celular, r.activo
            ORDER BY r.nombre;
            """, nativeQuery = true)
    List<RepartidorDto> listarRepartidoresDto();
}