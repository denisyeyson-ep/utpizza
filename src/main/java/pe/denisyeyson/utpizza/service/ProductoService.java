package pe.denisyeyson.utpizza.service;

import pe.denisyeyson.utpizza.model.Producto;
import pe.denisyeyson.utpizza.model.dto.ProductoDto;
import pe.denisyeyson.utpizza.model.dto.ProductoFormDto;

import java.util.List;

public interface ProductoService {

    List<ProductoDto> listarActivos();

    List<ProductoDto> listarProductosTamano();

    Producto buscarPorId(Long id);

    List<ProductoDto> buscarProductos(String buscar, Long categoriaId);

    Producto guardar(Producto producto);

    Producto guardar(ProductoFormDto producto);

    void activar(Long id);

    void desactivar(Long id);

    void cambiarEstado(Long id, boolean activo);
}