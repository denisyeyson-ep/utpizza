package pe.denisyeyson.utpizza.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.denisyeyson.utpizza.model.*;
import pe.denisyeyson.utpizza.model.dto.PedidoDto;
import pe.denisyeyson.utpizza.model.enums.EstadoPedido;
import pe.denisyeyson.utpizza.model.enums.TipoAtencion;
import pe.denisyeyson.utpizza.repository.*;
import pe.denisyeyson.utpizza.service.ZonaDeliveryService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PedidoServiceImplTest {
    private final PedidoRepository pedidos = mock(PedidoRepository.class);
    private final ProductoTamanoRepository productos = mock(ProductoTamanoRepository.class);
    private final ZonaDeliveryService zonas = mock(ZonaDeliveryService.class);
    private final RepartidorRepository repartidores = mock(RepartidorRepository.class);
    private final ClienteRepository clientes = mock(ClienteRepository.class);
    private final PedidoServiceImpl service = new PedidoServiceImpl(pedidos, productos, zonas, repartidores, clientes);

    @BeforeEach
    void preparar() {
        Categoria categoria = new Categoria();
        categoria.setActivo(true);
        Producto producto = new Producto();
        producto.setActivo(true);
        producto.setCategoria(categoria);
        ProductoTamano tamano = new ProductoTamano();
        tamano.setProducto(producto);
        tamano.setPrecio(new BigDecimal("10.00"));
        tamano.setStock(5);
        when(productos.findById(1L)).thenReturn(Optional.of(tamano));
        when(productos.descontarStock(1L, 2)).thenReturn(1);
        when(clientes.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private PedidoDto dto(String tipo, String direccion) {
        return new PedidoDto(null, null, null, "Ana", "999999999", null, 2L, null,
                tipo, 3, direccion, List.of(new PedidoDto.PedidoDetalleDto(null, 1L, 2, null)),
                null, null, null, null, false);
    }

    @Test
    void salonCreaClienteCuandoNoExiste() {
        Pedido pedido = service.registrar(dto("SALON", null));
        assertEquals("999999999", pedido.getCliente().getCelular());
        assertEquals(TipoAtencion.SALON, pedido.getTipoAtencion());
        assertEquals(3, pedido.getNumeroMesa());
        assertEquals(0, new BigDecimal("20.00").compareTo(pedido.getTotal()));
        verify(clientes).save(any(Cliente.class));
        verify(clientes, never()).findById(any());
    }

    @Test
    void deliveryReutilizaClienteYGuardaDireccion() {
        Cliente cliente = new Cliente("Ana", "999999999", null);
        when(clientes.findByCelular("999999999")).thenReturn(cliente);
        ZonaDelivery zona = new ZonaDelivery();
        zona.setCostoEnvio(new BigDecimal("5.00"));
        when(zonas.buscarPorId(2L)).thenReturn(zona);
        Pedido pedido = service.registrar(dto("DELIVERY", "Calle 123"));
        assertSame(cliente, pedido.getCliente());
        assertEquals("Calle 123", pedido.getDireccionEntrega());
        assertEquals(0, new BigDecimal("25.00").compareTo(pedido.getTotal()));
        verify(clientes, never()).save(any(Cliente.class));
    }

    @Test
    void deliveryRechazaDireccionVacia() {
        ZonaDelivery zona = new ZonaDelivery();
        when(zonas.buscarPorId(2L)).thenReturn(zona);
        assertThrows(IllegalArgumentException.class, () -> service.registrar(dto("DELIVERY", "  ")));
        verify(pedidos, never()).save(any(Pedido.class));
    }

    @Test
    void fechaEntregaSoloSeAsignaAlConfirmarEntrega() {
        Pedido pedido = service.registrar(dto("SALON", null));
        assertNull(pedido.getFechaEntrega());
        pedido.setEstado(EstadoPedido.EN_REPARTO);
        when(pedidos.findByIdForUpdate(1L)).thenReturn(Optional.of(pedido));
        LocalDateTime antes = LocalDateTime.now();
        service.cambiarEstado(1L, EstadoPedido.ENTREGADO);
        LocalDateTime despues = LocalDateTime.now();
        assertNotNull(pedido.getFechaEntrega());
        assertFalse(pedido.getFechaEntrega().isBefore(antes));
        assertFalse(pedido.getFechaEntrega().isAfter(despues));
    }

    @Test
    void fechaEntregaPermitePedidosPendientesEnBaseDeDatos() throws Exception {
        assertTrue(Pedido.class.getDeclaredField("fechaEntrega")
                .getAnnotation(jakarta.persistence.Column.class).nullable());
    }

    @Test
    void cancelarDevuelveCadaDetalleYRechazaRepeticion() {
        Pedido pedido = new Pedido();
        pedido.setEstado(EstadoPedido.RECIBIDO);
        ProductoTamano tamano = new ProductoTamano();
        tamano.setId(1L);
        DetallePedido primero = new DetallePedido();
        primero.setProductoTamano(tamano);
        primero.setCantidad(2);
        DetallePedido segundo = new DetallePedido();
        segundo.setProductoTamano(tamano);
        segundo.setCantidad(3);
        pedido.setDetalles(List.of(primero, segundo));
        when(pedidos.findByIdForUpdate(1L)).thenReturn(Optional.of(pedido));
        when(productos.devolverStock(1L, 2)).thenReturn(1);
        when(productos.devolverStock(1L, 3)).thenReturn(1);

        service.cancelarPedido(1L);
        assertEquals(EstadoPedido.CANCELADO, pedido.getEstado());
        assertThrows(IllegalStateException.class, () -> service.cancelarPedido(1L));
        verify(productos).devolverStock(1L, 2);
        verify(productos).devolverStock(1L, 3);
        verify(pedidos).save(pedido);
    }

    @Test
    void cancelarRechazaEstadosDistintosDeRecibido() {
        for (EstadoPedido estado : EstadoPedido.values()) {
            if (estado == EstadoPedido.RECIBIDO) continue;
            Pedido pedido = new Pedido();
            pedido.setEstado(estado);
            when(pedidos.findByIdForUpdate(1L)).thenReturn(Optional.of(pedido));
            assertThrows(IllegalStateException.class, () -> service.cancelarPedido(1L));
        }
        verify(productos, never()).devolverStock(anyLong(), anyInt());
        verify(pedidos, never()).save(any());
    }

    @Test
    void cancelarRechazaPedidoInexistente() {
        when(pedidos.findByIdForUpdate(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.cancelarPedido(1L));
        verify(productos, never()).devolverStock(anyLong(), anyInt());
    }

    @Test
    void cancelarFallaSiNoPuedeDevolverStock() {
        Pedido pedido = new Pedido();
        ProductoTamano tamano = new ProductoTamano();
        tamano.setId(1L);
        DetallePedido detalle = new DetallePedido();
        detalle.setProductoTamano(tamano);
        detalle.setCantidad(2);
        pedido.setDetalles(List.of(detalle));
        when(pedidos.findByIdForUpdate(1L)).thenReturn(Optional.of(pedido));
        when(productos.devolverStock(1L, 2)).thenReturn(0);
        assertThrows(IllegalStateException.class, () -> service.cancelarPedido(1L));
        assertEquals(EstadoPedido.RECIBIDO, pedido.getEstado());
        verify(pedidos, never()).save(any());
    }
}