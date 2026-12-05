package pe.denisyeyson.utpizza.service.impl;

import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import pe.denisyeyson.utpizza.model.Categoria;
import pe.denisyeyson.utpizza.model.Producto;
import pe.denisyeyson.utpizza.model.ProductoTamano;
import pe.denisyeyson.utpizza.model.dto.ProductoDto;
import pe.denisyeyson.utpizza.model.dto.ProductoFormDto;
import pe.denisyeyson.utpizza.repository.ProductoRepository;
import pe.denisyeyson.utpizza.repository.ProductoTamanoRepository;
import pe.denisyeyson.utpizza.service.CategoriaService;
import pe.denisyeyson.utpizza.service.ProductoService;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoTamanoRepository productoTamanoRepository;
    private final CategoriaService categoriaService;

    @Override
    public List<ProductoDto> listarActivos() {
        return productoTamanoRepository.listarActivos();
    }

    @Override
    public List<ProductoDto> listarProductosTamano() {
        return productoTamanoRepository.listarProductosTamano();
    }

    @Override
    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con el ID: " + id));
    }

    @Override
    public List<ProductoDto> buscarProductos(String buscar, Long categoriaId) {
        String filtro = buscar == null ? "" : buscar.trim();
        return productoTamanoRepository.buscarProductos(filtro, categoriaId);
    }

    @Override
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Override
    public Producto guardar(ProductoFormDto formulario) {
        Producto producto = formulario.id() == null ? new Producto() : buscarPorId(formulario.id());

        Categoria categoria = categoriaService.buscarId(formulario.categoriaId());
        if (categoria == null) {
            throw new IllegalArgumentException("Categoría no encontrada con el ID: " + formulario.categoriaId());
        }

        producto.setNombre(formulario.nombre());
        producto.setDescripcion(formulario.descripcion());
        producto.setCategoria(categoria);
        if (formulario.activo() != null) {
            producto.setActivo(formulario.activo());
        }
        producto = productoRepository.save(producto);

        if (formulario.tamanos() != null) {
            for (ProductoFormDto.TamanoFormDto tamanoFormulario : formulario.tamanos()) {
                //Evita un NullPointerException si algún elemento de formulario.tamanos()
                //llega como null; si ocurre, continue lo omite y procesa el siguiente.
                if (tamanoFormulario == null) {
                    continue;
                }

                ProductoTamano productoTamano;
                if (tamanoFormulario.id() == null) {
                    productoTamano = new ProductoTamano();
                } else {
                    productoTamano = productoTamanoRepository.findById(tamanoFormulario.id())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Tamaño de producto no encontrado con el ID: " + tamanoFormulario.id()));
//                    if (!Objects.equals(productoTamano.getProducto().getId(), producto.getId())) {
//                        throw new IllegalArgumentException("El tamaño indicado no pertenece al producto");
//                    }
                }

                productoTamano.setProducto(producto);
                productoTamano.setTamano(tamanoFormulario.tamano());
                productoTamano.setPrecio(tamanoFormulario.precio());
                productoTamano.setStock(tamanoFormulario.stock());
                productoTamanoRepository.save(productoTamano);
            }
        }

        return producto;
    }

    @Override
    public void activar(Long id) {
        cambiarEstado(id, true);
    }

    @Override
    public void desactivar(Long id) {
        cambiarEstado(id, false);
    }

    @Override
    public void cambiarEstado(Long id, boolean activo) {
        Producto producto = buscarPorId(id);
        producto.setActivo(activo);
        productoRepository.save(producto);
    }
}