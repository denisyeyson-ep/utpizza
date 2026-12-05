package pe.denisyeyson.utpizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.denisyeyson.utpizza.model.ProductoTamano;
import pe.denisyeyson.utpizza.model.dto.ProductoDto;

import java.util.List;

@Repository
public interface ProductoTamanoRepository extends JpaRepository<ProductoTamano, Long> {

    @Modifying
    @Query("update ProductoTamano pt set pt.stock = pt.stock + :cantidad where pt.id = :id")
    int devolverStock(@Param("id") Long id, @Param("cantidad") int cantidad);

    @Modifying
    @Query("update ProductoTamano pt set pt.stock = pt.stock - :cantidad where pt.id = :id and pt.stock >= :cantidad")
    int descontarStock(@Param("id") Long id, @Param("cantidad") int cantidad);

    @Query(value = """
            SELECT pt.id          AS producto_tamano_id,
                   pt.tamano      AS producto_tamano_tamano,
                   pt.precio      AS producto_tamano_precio,
                   pt.stock       AS producto_tamano_stock,
                   p.id           AS producto_id,
                   p.nombre       AS producto_nombre,
                   p.descripcion  AS producto_descripcion,
                   p.activo       AS producto_activo,
                   c.id           AS categoria_id,
                   c.nombre       AS categoria_nombre
            FROM producto_tamano pt
            INNER JOIN producto p ON pt.producto_id = p.id
            INNER JOIN categoria c ON p.categoria_id = c.id
            """, nativeQuery = true)
    List<ProductoDto> listarProductosTamano();

    @Query(value = """
            SELECT pt.id          AS producto_tamano_id,
                   pt.tamano      AS producto_tamano_tamano,
                   pt.precio      AS producto_tamano_precio,
                   pt.stock       AS producto_tamano_stock,
                   p.id           AS producto_id,
                   p.nombre       AS producto_nombre,
                   p.descripcion  AS producto_descripcion,
                   p.activo       AS producto_activo,
                   c.id           AS categoria_id,
                   c.nombre       AS categoria_nombre
            FROM producto_tamano pt
            INNER JOIN producto p ON pt.producto_id = p.id
            INNER JOIN categoria c ON p.categoria_id = c.id
            WHERE p.activo = TRUE
              AND c.activo = TRUE
              AND pt.stock > 0
            ORDER BY c.nombre, p.nombre, pt.tamano
            """, nativeQuery = true)
    List<ProductoDto> listarActivos();

    @Query(value = """
            SELECT pt.id          AS producto_tamano_id,
                   pt.tamano      AS producto_tamano_tamano,
                   pt.precio      AS producto_tamano_precio,
                   pt.stock       AS producto_tamano_stock,
                   p.id           AS producto_id,
                   p.nombre       AS producto_nombre,
                   p.descripcion  AS producto_descripcion,
                   p.activo       AS producto_activo,
                   c.id           AS categoria_id,
                   c.nombre       AS categoria_nombre
            FROM producto_tamano pt
            INNER JOIN producto p ON pt.producto_id = p.id
            INNER JOIN categoria c ON p.categoria_id = c.id
            WHERE (:categoriaId IS NULL OR c.id = :categoriaId)
              AND (:filtro = '' OR CONCAT_WS(' ',
                            LOWER(p.nombre),
                            LOWER(COALESCE(p.descripcion, '')),
                            LOWER(c.nombre),
                            LOWER(pt.tamano)) ILIKE CONCAT('%', LOWER(:filtro), '%'))
        """, nativeQuery = true)
    List<ProductoDto> buscarProductos(
            @Param("filtro") String filtro,
            @Param("categoriaId") Long categoriaId);

}