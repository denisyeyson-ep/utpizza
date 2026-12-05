package pe.denisyeyson.utpizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.denisyeyson.utpizza.model.Pedido;
import pe.denisyeyson.utpizza.model.dto.ReporteDashboardDto;
import pe.denisyeyson.utpizza.model.dto.ReporteEstadisticoDto;
import pe.denisyeyson.utpizza.model.dto.ResumenVentas;
import pe.denisyeyson.utpizza.model.enums.TipoAtencion;
import pe.denisyeyson.utpizza.model.enums.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByCodigo(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> findByIdForUpdate(@Param("id") Long id);

    List<Pedido> findByEstadoOrderByFechaCreacionAsc(EstadoPedido estado); // Para cocina (RF11)

    List<Pedido> findByEstadoInOrderByFechaCreacionAsc(List<EstadoPedido> estados);

    List<Pedido> findByTipoAtencionAndEstadoInOrderByFechaCreacionAsc(
            TipoAtencion tipoAtencion, List<EstadoPedido> estados);

    List<Pedido> findByTipoAtencionAndEstadoAndRepartidorIsNullOrderByFechaCreacionAsc(
            TipoAtencion tipoAtencion, EstadoPedido estado);

    List<Pedido> findByFechaCreacionAfterOrderByFechaCreacionDesc(LocalDateTime fechaHora);

    List<Pedido> findByClienteIdAndFechaCreacionAfter(Long clienteId, LocalDateTime fechaHora);

    List<Pedido> findByRepartidorIdAndEstadoInOrderByFechaCreacionAsc(
            Long repartidorId, List<EstadoPedido> estados);

    List<Pedido> findByRepartidorIdAndEstadoAndFechaCreacionAfterOrderByFechaCreacionDesc(
            Long repartidorId, EstadoPedido estado, LocalDateTime fechaHora);

    long countByRepartidorIdAndEstadoIn(Long repartidorId, List<EstadoPedido> estadosActivos);

    @Query(value = """
            SELECT CAST(EXTRACT(HOUR FROM fecha_creacion) AS integer) AS hora,
                   SUM(total)                                         AS monto,
                   SUM(SUM(total)) OVER (ORDER BY EXTRACT(HOUR FROM fecha_creacion)) AS acumulado
            FROM pedido
            WHERE fecha_creacion >= :inicio
              AND fecha_creacion <  :fin
              AND estado <> 'CANCELADO'
            GROUP BY EXTRACT(HOUR FROM fecha_creacion)
            ORDER BY hora
            """, nativeQuery = true)
    List<ReporteDashboardDto.MontoPorHora> acumuladoPorHora(@Param("inicio") LocalDateTime inicio,
                                                            @Param("fin") LocalDateTime fin);

    @Query(value = """
            SELECT TO_CHAR(CAST(p.fecha_creacion AS date), 'YYYY-MM-DD') AS dia,
                   SUM(p.total) AS monto
            FROM pedido p
            WHERE p.fecha_creacion >= :inicio
              AND p.fecha_creacion <= :fin
              AND (CAST(:zonaId AS bigint) IS NULL OR p.zona_id = :zonaId)
              AND p.estado <> 'CANCELADO'
            GROUP BY CAST(p.fecha_creacion AS date)
            ORDER BY CAST(p.fecha_creacion AS date)
            """, nativeQuery = true)
    List<ReporteEstadisticoDto.MontoPorDia> montosPorDia(@Param("inicio") LocalDateTime inicio,
                                                         @Param("fin") LocalDateTime fin,
                                                         @Param("zonaId") Long zonaId);

    @Query(value = """
            SELECT r.nombre    AS nombrerepartidor,
                   COUNT(p.id) AS cantidadrepartos
            FROM pedido p
                     JOIN repartidor r ON r.id = p.repartidor_id
            WHERE p.estado = 'ENTREGADO'
              AND p.fecha_entrega >= :inicio
              AND p.fecha_entrega <= :fin
              AND (CAST(:zonaId AS bigint) IS NULL OR p.zona_id = :zonaId)
            GROUP BY r.id, r.nombre
            ORDER BY COUNT(p.id) DESC, r.nombre
            """, nativeQuery = true)
    List<ReporteEstadisticoDto.EntregasRepartidor> entregasPorRepartidor(@Param("inicio") LocalDateTime inicio,
                                                                         @Param("fin") LocalDateTime fin,
                                                                         @Param("zonaId") Long zonaId);

    @Query(value = """
            SELECT COALESCE(SUM(p.total), 0)
            FROM pedido p
            WHERE p.estado = :estado
              AND p.fecha_entrega BETWEEN :inicio AND :fin
              AND (CAST(:zonaId AS bigint) IS NULL OR p.zona_id = :zonaId)
            """, nativeQuery = true)
    BigDecimal sumTotalByEstadoAndFechaEntregaBetween(@Param("estado") String estado,
                                                      @Param("inicio") LocalDateTime inicio,
                                                      @Param("fin") LocalDateTime fin,
                                                      @Param("zonaId") Long zonaId);

    @Query(value = """
            SELECT COALESCE(SUM(p.total), 0)       AS montobruto,
                   CAST(COUNT(p.id) AS integer)    AS cantidadventas
            FROM pedido p
            WHERE p.estado <> 'CANCELADO'
              AND p.fecha_creacion >= :inicio
              AND p.fecha_creacion <= :fin
              AND (CAST(:zonaId AS bigint) IS NULL OR p.zona_id = :zonaId)
            """, nativeQuery = true)
    ResumenVentas resumenVentas(@Param("inicio") LocalDateTime inicio,
                                @Param("fin") LocalDateTime fin,
                                @Param("zonaId") Long zonaId);
}