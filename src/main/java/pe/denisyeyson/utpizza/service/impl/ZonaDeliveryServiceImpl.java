package pe.denisyeyson.utpizza.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.denisyeyson.utpizza.model.ZonaDelivery;
import pe.denisyeyson.utpizza.repository.ZonaDeliveryRepository;
import pe.denisyeyson.utpizza.service.ZonaDeliveryService;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class ZonaDeliveryServiceImpl implements ZonaDeliveryService {

    private final ZonaDeliveryRepository zonaDeliveryRepository;

    @Override
    public List<ZonaDelivery> listarTodos() {
        return ordenarPorNombre(zonaDeliveryRepository.findAll());
    }

    @Override
    public List<ZonaDelivery> listarActivas() {
        //return zonaDeliveryRepository.findByActivoTrueOrderByNombreAsc();
        List<ZonaDelivery> zonasActivas = new ArrayList<>();
        for(ZonaDelivery zona : zonaDeliveryRepository.findAll()) {
            if(zona.getActivo()) {
                zonasActivas.add(zona);
            }
        }
        return ordenarPorNombre(zonasActivas);
    }

    @Override
    public List<ZonaDelivery> buscarPorNombreOReferencia(String termino) {
        List<ZonaDelivery> zonasEncontradas = new ArrayList<>();
        if (termino == null || termino.isBlank()) {
            return listarTodos();
        }

        String criterio = termino.trim().toLowerCase();
        for (ZonaDelivery zona : zonaDeliveryRepository.findAll()) {
            if (zona.getNombre().toLowerCase().contains(criterio) || zona.getReferencia().toLowerCase().contains(criterio)) {
                zonasEncontradas.add(zona);
            }
        }
        return zonasEncontradas;
    }

    @Override
    public ZonaDelivery buscarPorId(Long id) {
        return zonaDeliveryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zona de delivery no encontrada con ID: " + id));
    }

    @Override
    public ZonaDelivery guardar(ZonaDelivery zonaDelivery) {
        if (zonaDelivery.getId() == null) {
            return zonaDeliveryRepository.save(zonaDelivery);
        }

        ZonaDelivery zonaExistente = buscarPorId(zonaDelivery.getId());
        zonaExistente.setNombre(zonaDelivery.getNombre());
        zonaExistente.setReferencia(zonaDelivery.getReferencia());
        zonaExistente.setCostoEnvio(zonaDelivery.getCostoEnvio());
        zonaExistente.setActivo(zonaDelivery.getActivo());
        return zonaDeliveryRepository.save(zonaExistente);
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
        ZonaDelivery zona = buscarPorId(id);
        zona.setActivo(activo);
        zonaDeliveryRepository.save(zona);
    }

    private List<ZonaDelivery> ordenarPorNombre(List<ZonaDelivery> zonas) {
        //return zonas.sort((zona1, zona2) -> zona1.getNombre().compareToIgnoreCase(zona2.getNombre()));
        //Ordenar por el método burbuja clásico con ciclo for
        for (int i = 0; i < zonas.size(); i++) {
            for (int j = 0; j < zonas.size() - 1; j++) {
                if (zonas.get(j).getNombre().compareToIgnoreCase(zonas.get(j + 1).getNombre()) > 0) {
                    ZonaDelivery temp = zonas.get(j);
                    zonas.set(j, zonas.get(j + 1));
                    zonas.set(j + 1, temp);
                }
            }
        }
        return zonas;
    }

}