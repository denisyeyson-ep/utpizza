package pe.denisyeyson.utpizza.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.denisyeyson.utpizza.model.Repartidor;
import pe.denisyeyson.utpizza.model.dto.RepartidorDto;
import pe.denisyeyson.utpizza.repository.RepartidorRepository;
import pe.denisyeyson.utpizza.service.RepartidorService;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class RepartidorServiceImpl implements RepartidorService {

    private final RepartidorRepository repartidorRepository;

    @Override
    public List<RepartidorDto> listarTodos() {
        return repartidorRepository.listarRepartidoresDto();
    }

    @Override
    public List<RepartidorDto> listarActivos() {
        List<RepartidorDto> repartidoresDto = new ArrayList<>();
        for(RepartidorDto repartidorDto: listarTodos()){
            if(repartidorDto.activo()){
                repartidoresDto.add(repartidorDto);
            }
        }
        return repartidoresDto;
    }

    @Override
    public Repartidor buscarPorId(Long id) {
        return repartidorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repartidor no encontrado"));
    }

    @Override
    public List<RepartidorDto> buscarPorNombreEstadoCelular(String termino) {
        List<RepartidorDto> repartidoresDto = new ArrayList<>();
        if (termino == null || termino.isBlank()) {
            return listarTodos();
        }

        String criterio = termino.trim().toUpperCase();
        for (RepartidorDto repartidor : listarTodos()) {
            if (repartidor.nombre().toUpperCase().contains(criterio) || repartidor.estadoDelivery().contains(criterio)
                    || repartidor.celular().replace(" ","").contains(criterio.replace(" ", ""))) {
                repartidoresDto.add(repartidor);
            }
        }
        return repartidoresDto;
    }

    @Override
    public Repartidor guardar(Repartidor repartidor) {
        if (repartidor.getId() == null) {
            Repartidor nuevoRepartidor = new Repartidor();
            nuevoRepartidor.setNombre(repartidor.getNombre().trim());
            nuevoRepartidor.setCelular(repartidor.getCelular().trim().replace(" ", ""));
            nuevoRepartidor.setActivo(true);
            return repartidorRepository.save(nuevoRepartidor);
        }

        Repartidor repartidorExistente = buscarPorId(repartidor.getId());
        repartidorExistente.setNombre(repartidor.getNombre().trim());
        repartidorExistente.setCelular(repartidor.getCelular().replace(" ", ""));
        repartidorExistente.setActivo(repartidor.getActivo());
        return repartidorRepository.save(repartidorExistente);
    }

    @Override
    public void activar(Long id) {
        cambiarEstado(id, true);
    }

    @Override
    public void desactivar(Long id) {
        cambiarEstado(id,false);
    }

    @Override
    public void cambiarEstado(Long id, boolean activo) {
        Repartidor repartidor = buscarPorId(id);
        repartidor.setActivo(activo);
        repartidorRepository.save(repartidor);
    }
}