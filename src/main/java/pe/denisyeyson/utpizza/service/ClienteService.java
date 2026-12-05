package pe.denisyeyson.utpizza.service;

import pe.denisyeyson.utpizza.model.Cliente;

import java.util.List;

public interface ClienteService {

    List<Cliente> listar();

    Cliente buscarPorId(Long id);

    Cliente buscarPorCelular(String celular);

    Cliente guardar(Cliente cliente);
}