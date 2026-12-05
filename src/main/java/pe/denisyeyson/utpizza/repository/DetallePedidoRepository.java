package pe.denisyeyson.utpizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.denisyeyson.utpizza.model.DetallePedido;
import pe.denisyeyson.utpizza.model.dto.ReporteDashboardDto;

import java.util.List;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    @Query(value = """
            SELECT p.nombre         AS nombre_producto,
                   SUM(d.cantidad)  AS cantidad_vendida
            FROM detalle_pedido d
                     JOIN pedido ped         ON ped.id = d.pedido_id
                     JOIN producto_tamano pt ON pt.id  = d.producto_tamano_id
                     JOIN producto p         ON p.id   = pt.producto_id
            WHERE ped.fecha_creacion >= CAST(CAST(now() AT TIME ZONE 'America/Lima' AS date) AS timestamp)
              AND ped.fecha_creacion <  CAST(CAST(now() AT TIME ZONE 'America/Lima' AS date) AS timestamp) + INTERVAL '1 day'
              AND ped.estado <> 'CANCELADO'
            GROUP BY p.id, p.nombre
            ORDER BY SUM(d.cantidad) DESC, p.nombre
            LIMIT 5
            """, nativeQuery = true)
    List<ReporteDashboardDto.TopProductos> topProductosHoy();
}
