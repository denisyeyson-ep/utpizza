package pe.denisyeyson.utpizza.service.impl;

import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import pe.denisyeyson.utpizza.model.Categoria;
import pe.denisyeyson.utpizza.repository.CategoriaRepository;
import pe.denisyeyson.utpizza.service.CategoriaService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Override
    public List<Categoria> listarTodo() {
        return categoriaRepository.findAll().stream()
                .peek(categoria -> categoria.setNombre(categoria.getNombre().toUpperCase()))
                .sorted(Comparator.comparing(Categoria::getNombre))
                .toList();
    }

    @Override
    public List<Categoria> listarActivas() {
        List<Categoria> categoriasActivas = new ArrayList<>();
        for (Categoria categoria : listarTodo()) {
            if (categoria.getActivo() == true) {
                categoriasActivas.add(categoria);
            }
        }
        return categoriasActivas;
    }

    @Override
    public List<Categoria> buscarNombre(String buscar) {
        List<Categoria> categoriasEncontradas = new ArrayList<>();
        if (buscar == null || buscar.isBlank()) {
            return listarTodo();
        }

        String criterio = buscar.toLowerCase();
        for (Categoria categoria : categoriaRepository.findAll()) {
            if (categoria.getNombre().toLowerCase().contains(criterio)) {
                categoriasEncontradas.add(categoria);
            }
        }
        return categoriasEncontradas;
    }

    @Override
    public Categoria buscarId(Long id) {
        return categoriaRepository.findById(id).orElse(null);
    }

    @Override
    public void guardar(Categoria categoria) {
        if (categoria.getId() == null) {
            categoria.setActivo(true);
            categoriaRepository.save(categoria);
        }

        Categoria categoriaExistente = buscarId(categoria.getId());
        categoriaExistente.setNombre(categoria.getNombre());
        categoriaExistente.setActivo(Boolean.TRUE.equals(categoria.getActivo()));
        categoriaRepository.save(categoriaExistente);
    }
}
