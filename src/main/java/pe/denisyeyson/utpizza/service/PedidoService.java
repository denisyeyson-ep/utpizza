package pe.denisyeyson.utpizza.service;

import pe.denisyeyson.utpizza.model.Pedido;
import pe.denisyeyson.utpizza.model.dto.PedidoDto;
import pe.denisyeyson.utpizza.model.enums.EstadoPedido;

import java.util.List;

public interface PedidoService {

    // Registrar pedido con validación de stock, cálculo de totals/envío y código (RF01, RF05, RN04, RN13)
    Pedido registrar(PedidoDto pedidoDto);

    List<Pedido> listarPedidosDelDia();

    List<Pedido> listarPedidosParaCocina();

    List<Pedido> listarPedidosParaDespacho();

    List<Pedido> listarPedidosActivosPorRepartidor(Long repartidorId);

    List<Pedido> listarEntregasDelDiaPorRepartidor(Long repartidorId);

    // Buscar pedido por su código (RF10)
    Pedido buscarPorCodigo(String codigo);

    // Listar pedidos pendientes para la pantalla de cocina en orden de llegada (RF11)
    List<Pedido> listarPedidosPendientesCocina();

    // Listar pedidos asignados activamente a un repartidor (HU09)
    List<Pedido> listarPedidosPorRepartidor(Long repartidorId);

    // Cambiar estado respetando el orden del ciclo de vida (RN09)
    void cambiarEstado(Long pedidoId, EstadoPedido nuevoEstado);

    // Asignar repartidor a un pedido de delivery validando cupo máximo de 3 (RF07, RN07, RN14)
    void asignarRepartidor(Long pedidoId, Long repartidorId);

    void iniciarReparto(Long pedidoId, Long repartidorId);

    void confirmarEntrega(Long pedidoId, Long repartidorId);

    // Cancelar pedido y devolver el stock solo si está en 'RECIBIDO' (RF16, RN10)
    void cancelarPedido(Long pedidoId);

    void cancelar(Long pedidoId);

    // Validar si un pedido similar se registró en los últimos 10 minutos por el mismo teléfono (RN11, RF12)
    boolean esPosibleDuplicado(String telefonoCliente, List<Long> productoTamanoIds);

}