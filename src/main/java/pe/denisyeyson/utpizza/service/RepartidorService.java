package pe.denisyeyson.utpizza.service;

import pe.denisyeyson.utpizza.model.Repartidor;
import pe.denisyeyson.utpizza.model.dto.RepartidorDto;

import java.util.List;

public interface RepartidorService {

    List<RepartidorDto> listarTodos();

    List<RepartidorDto> listarActivos();

    Repartidor buscarPorId(Long id);

    List<RepartidorDto> buscarPorNombreEstadoCelular(String termino);//El campo nombré puede ingresar el nombre o estado

    Repartidor guardar(Repartidor repartidor);

    void activar(Long id);

    void desactivar(Long id);

    void cambiarEstado(Long id, boolean activo);
}