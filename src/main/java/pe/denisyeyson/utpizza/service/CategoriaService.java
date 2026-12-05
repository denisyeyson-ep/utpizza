package pe.denisyeyson.utpizza.service;

import pe.denisyeyson.utpizza.model.Categoria;

import java.util.List;

public interface CategoriaService {

    List<Categoria> listarTodo();

    List<Categoria> listarActivas();

    List<Categoria> buscarNombre(String buscar);

    Categoria buscarId(Long id);

    void guardar(Categoria categoria);
}
