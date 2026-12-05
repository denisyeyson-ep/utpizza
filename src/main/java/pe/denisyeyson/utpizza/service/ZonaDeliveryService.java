package pe.denisyeyson.utpizza.service;

import pe.denisyeyson.utpizza.model.ZonaDelivery;

import java.util.List;

public interface ZonaDeliveryService {

    List<ZonaDelivery> listarTodos();

    List<ZonaDelivery> listarActivas();

    List<ZonaDelivery> buscarPorNombreOReferencia(String termino);

    ZonaDelivery buscarPorId(Long id);

    ZonaDelivery guardar(ZonaDelivery zonaDelivery);

    void activar(Long id);

    void desactivar(Long id);

    void cambiarEstado(Long id, boolean activo);
}