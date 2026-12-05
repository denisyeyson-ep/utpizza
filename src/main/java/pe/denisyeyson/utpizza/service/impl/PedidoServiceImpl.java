package pe.denisyeyson.utpizza.service.impl;

import lombok.AllArgsConstructor;
import pe.denisyeyson.utpizza.model.*;
import pe.denisyeyson.utpizza.model.dto.PedidoDto;
import pe.denisyeyson.utpizza.model.enums.EstadoPedido;
import pe.denisyeyson.utpizza.model.enums.TipoAtencion;
import pe.denisyeyson.utpizza.repository.ClienteRepository;
import pe.denisyeyson.utpizza.repository.PedidoRepository;
import pe.denisyeyson.utpizza.repository.ProductoTamanoRepository;
import pe.denisyeyson.utpizza.repository.RepartidorRepository;
import pe.denisyeyson.utpizza.service.PedidoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.denisyeyson.utpizza.service.ZonaDeliveryService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoTamanoRepository productoTamanoRepository;
    private final ZonaDeliveryService zonaDeliveryService;
    private final RepartidorRepository repartidorRepository;
    private final ClienteRepository clienteRepository;

    @Override
    @Transactional
    public Pedido registrar(PedidoDto pedidoDto) {
        Pedido pedido = new Pedido();
        // Validar que al menos tenga un producto (RN05)
        if (pedidoDto.detalles()==null || pedidoDto.detalles().isEmpty()) {
            throw new IllegalArgumentException("Un pedido debe tener al menos un producto.");
        }

        Cliente cliente = clienteRepository.findByCelular(pedidoDto.clienteCelular());
        if (cliente == null) {
            pedido.setCliente(
                    clienteRepository.save(
                            new Cliente(
                                    pedidoDto.clienteNombre(),
                                    pedidoDto.clienteCelular(),
                                    pedidoDto.clienteEmail()
                            )
                    )
            );
        }else{
            pedido.setCliente(cliente);
        }

        // RN06: Validaciones de tipo de atención
        if (pedidoDto.tipoAtencion().equals(TipoAtencion.DELIVERY.toString())) {
            ZonaDelivery zonaDelivery= zonaDeliveryService.buscarPorId(pedidoDto.zonaId());
            if (zonaDelivery == null) {
                throw new IllegalArgumentException("Zona de envío no encontrada.");
            }
            pedido.setZonaDelivery(zonaDelivery);
            pedido.setCostoEnvio(zonaDelivery.getCostoEnvio());
            pedido.setNumeroMesa(null);
            if (pedidoDto.direccionEntrega() == null || pedidoDto.direccionEntrega().isBlank()) {
                throw new IllegalArgumentException("El servicio de Delivery exige una dirección y una zona de envío.");
            }
        } else if (pedidoDto.tipoAtencion().equals(TipoAtencion.SALON.toString())) {
            if (pedidoDto.numeroMesa()==null || pedidoDto.numeroMesa() <= 0) {
                throw new IllegalArgumentException("El servicio en Salón requiere un número de mesa válido.");
            }else{
                pedido.setZonaDelivery(null);
                pedido.setCostoEnvio(BigDecimal.valueOf(0.0));
                pedido.setNumeroMesa(pedidoDto.numeroMesa());
            }
        }
        pedido.setTipoAtencion(TipoAtencion.valueOf(pedidoDto.tipoAtencion()));
        pedido.setDireccionEntrega(pedidoDto.direccionEntrega());

        //Generar código único y asignaciones por defecto (RN13)
        pedido.setCodigo("PED-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        pedido.setEstado(EstadoPedido.RECIBIDO);
        pedido.setFechaCreacion(LocalDateTime.now());

        List<DetallePedido> detalles = new ArrayList<>();
        BigDecimal sumaSubtotales = BigDecimal.ZERO;

        // Procesar ítems y descontar stock (RF14, RF15, RN12)
        var detallesOrdenados = pedidoDto.detalles().stream()
                .sorted(Comparator.comparing(PedidoDto.PedidoDetalleDto::productoTamanoId)).toList();
        for (var item : detallesOrdenados) {
            Long ptId = item.productoTamanoId();
            Integer cantidad = item.cantidad();
            if (cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad de cada producto debe ser mayor que cero.");
            }

            ProductoTamano prodTamano = productoTamanoRepository.findById(ptId)
                    .orElseThrow(() -> new RuntimeException("Producto/Tamaño no encontrado con ID: " + ptId));

            if (!Boolean.TRUE.equals(prodTamano.getProducto().getActivo())
                    || !Boolean.TRUE.equals(prodTamano.getProducto().getCategoria().getActivo())) {
                throw new IllegalStateException("El producto seleccionado ya no está disponible.");
            }
            if (productoTamanoRepository.descontarStock(ptId, cantidad) != 1) {
                throw new IllegalStateException("Stock insuficiente para: "
                        + prodTamano.getProducto().getNombre() + " (" + prodTamano.getTamano() + ")");
            }

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProductoTamano(prodTamano);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(prodTamano.getPrecio());

            sumaSubtotales = sumaSubtotales.add(detalle.subtotal());
            detalles.add(detalle);
        }

        pedido.setDetalles(detalles);

        // Total = suma de subtotales + costo de envío (RN04)
        pedido.setTotal(sumaSubtotales.add(pedido.getCostoEnvio()));

        return pedidoRepository.save(pedido);
    }

    @Override
    public List<Pedido> listarPedidosDelDia() {
        return pedidoRepository.findByFechaCreacionAfterOrderByFechaCreacionDesc(
                LocalDateTime.now().toLocalDate().atStartOfDay());
    }

    @Override
    public Pedido buscarPorCodigo(String codigo) {
        return pedidoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RuntimeException("No se encontró el pedido con código: " + codigo));
    }

    @Override
    public List<Pedido> listarPedidosPendientesCocina() {
        // Muestra pedidos en RECIBIDO en orden de llegada (RF11)
        return pedidoRepository.findByEstadoOrderByFechaCreacionAsc(EstadoPedido.RECIBIDO);
    }

    @Override
    public List<Pedido> listarPedidosPorRepartidor(Long repartidorId) {
        return listarPedidosActivosPorRepartidor(repartidorId);
    }

    @Override
    public List<Pedido> listarPedidosParaCocina() {
        return pedidoRepository.findByEstadoInOrderByFechaCreacionAsc(
                List.of(EstadoPedido.RECIBIDO, EstadoPedido.EN_PREPARACION));
    }

    @Override
    public List<Pedido> listarPedidosParaDespacho() {
        return pedidoRepository.findByTipoAtencionAndEstadoAndRepartidorIsNullOrderByFechaCreacionAsc(
                TipoAtencion.DELIVERY, EstadoPedido.LISTO);
    }

    @Override
    public List<Pedido> listarPedidosActivosPorRepartidor(Long repartidorId) {
        return pedidoRepository.findByRepartidorIdAndEstadoInOrderByFechaCreacionAsc(
                repartidorId, List.of(EstadoPedido.LISTO, EstadoPedido.EN_REPARTO));
    }

    @Override
    public List<Pedido> listarEntregasDelDiaPorRepartidor(Long repartidorId) {
        return pedidoRepository.findByRepartidorIdAndEstadoAndFechaCreacionAfterOrderByFechaCreacionDesc(
                repartidorId, EstadoPedido.ENTREGADO, LocalDateTime.now().toLocalDate().atStartOfDay());
    }

    @Override
    @Transactional
    public void cambiarEstado(Long pedidoId, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        boolean transicionValida = switch (pedido.getEstado()) {
            case RECIBIDO -> nuevoEstado == EstadoPedido.EN_PREPARACION;
            case EN_PREPARACION -> nuevoEstado == EstadoPedido.LISTO;
            case LISTO -> nuevoEstado == EstadoPedido.EN_REPARTO;
            case EN_REPARTO -> nuevoEstado == EstadoPedido.ENTREGADO;
            default -> false;
        };
        if (!transicionValida) {
            throw new IllegalStateException("No se puede cambiar el pedido de "
                    + pedido.getEstado() + " a " + nuevoEstado + ".");
        }
        pedido.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoPedido.ENTREGADO) {
            pedido.setFechaEntrega(LocalDateTime.now());
        }
        pedidoRepository.save(pedido);
    }

    @Override
    @Transactional
    public void asignarRepartidor(Long pedidoId, Long repartidorId) {
        Pedido pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));

        if (!pedido.esDelivery()) {
            throw new IllegalStateException("Solo se puede asignar repartidores a pedidos de Delivery (RN14).");
        }
        if (pedido.getEstado() != EstadoPedido.LISTO) {
            throw new IllegalStateException("Solo se pueden asignar pedidos que ya estén listos.");
        }

        // RN07: Un repartidor no puede tener más de 3 pedidos activos al mismo tiempo
        List<EstadoPedido> estadosActivos = Arrays.asList(
                EstadoPedido.RECIBIDO, EstadoPedido.EN_PREPARACION,
                EstadoPedido.LISTO, EstadoPedido.EN_REPARTO);

        Repartidor repartidor = repartidorRepository.findByIdAndActivoTrue(repartidorId)
                .orElseThrow(() -> new IllegalArgumentException("El repartidor no existe o está inactivo."));

        long activos = pedidoRepository.countByRepartidorIdAndEstadoIn(repartidorId, estadosActivos);
        boolean yaAsignado = repartidorId.equals(
                pedido.getRepartidor() == null ? null : pedido.getRepartidor().getId());
        if (!yaAsignado && activos >= 3) {
            throw new IllegalStateException("El repartidor ya alcanzó el límite máximo de 3 pedidos activos.");
        }

        pedido.setRepartidor(repartidor);
        pedidoRepository.save(pedido);
    }

    @Override
    @Transactional
    public void iniciarReparto(Long pedidoId, Long repartidorId) {
        Pedido pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        validarPropietarioPedido(pedido, repartidorId);
        if (pedido.getEstado() != EstadoPedido.LISTO) {
            throw new IllegalStateException("Solo se puede iniciar el reparto de un pedido listo.");
        }
        cambiarEstado(pedidoId, EstadoPedido.EN_REPARTO);
    }

    @Override
    @Transactional
    public void confirmarEntrega(Long pedidoId, Long repartidorId) {
        Pedido pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        validarPropietarioPedido(pedido, repartidorId);
        if (pedido.getEstado() != EstadoPedido.EN_REPARTO) {
            throw new IllegalStateException("Solo se puede confirmar la entrega de un pedido en reparto.");
        }
        cambiarEstado(pedidoId, EstadoPedido.ENTREGADO);
    }

    private void validarPropietarioPedido(Pedido pedido, Long repartidorId) {
        if (pedido.getRepartidor() == null || !pedido.getRepartidor().getId().equals(repartidorId)) {
            throw new IllegalStateException("El pedido no está asignado a este repartidor.");
        }
        if (!pedido.esDelivery()) {
            throw new IllegalStateException("Solo se puede entregar un pedido de delivery.");
        }
    }

    @Override
    @Transactional
    public void cancelarPedido(Long pedidoId) {
        Pedido pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        // RN10: Solo se cancela si está en estado RECIBIDO
        if (!pedido.puedeCancelar()) {
            throw new IllegalStateException("No se puede cancelar un pedido que ya inició su preparación o entrega.");
        }

        // Devuelve el stock descontado previamente (RF16)
        for (DetallePedido detalle : pedido.getDetalles().stream()
                .sorted(Comparator.comparing(d -> d.getProductoTamano().getId())).toList()) {
            if (detalle.getCantidad() == null || detalle.getCantidad() <= 0
                    || productoTamanoRepository.devolverStock(detalle.getProductoTamano().getId(), detalle.getCantidad()) != 1) {
                throw new IllegalStateException("No se pudo devolver el stock del pedido.");
            }
        }

        pedido.setEstado(EstadoPedido.CANCELADO);
        pedidoRepository.save(pedido);
    }

    @Override
    @Transactional
    public void cancelar(Long pedidoId) {
        cancelarPedido(pedidoId);
    }

    @Override
    public boolean esPosibleDuplicado(String celular, List<Long> productoTamanoIds) {
        // RN11: Posible duplicado si fue pedido en los últimos 10 minutos por el mismo teléfono
        Cliente cliente = clienteRepository.findByCelular(celular);
        if (cliente == null) return false;

        LocalDateTime diezMinutosAtras = LocalDateTime.now().minusMinutes(10);
        List<Pedido> recientes = pedidoRepository.findByClienteIdAndFechaCreacionAfter(cliente.getId(), diezMinutosAtras);

        return !recientes.isEmpty();
    }
}