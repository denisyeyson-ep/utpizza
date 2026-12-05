package pe.denisyeyson.utpizza.service.impl;

import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import pe.denisyeyson.utpizza.model.Cliente;
import pe.denisyeyson.utpizza.repository.ClienteRepository;
import pe.denisyeyson.utpizza.service.ClienteService;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private ClienteRepository clienteRepository;

    @Override
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @Override
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id).orElse(null);
    }

    @Override
    public Cliente buscarPorCelular(String celular) {
        if (celular == null || !celular.matches("\\d{9}")) {
            return null;
        }
        return clienteRepository.findByCelular(celular);
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        if (cliente.getId() == null) {
            return clienteRepository.save(cliente);
        }

        Cliente clienteExistente = buscarPorId(cliente.getId());
        clienteExistente.setNombre(cliente.getNombre());
        clienteExistente.setCelular(cliente.getCelular());
        clienteExistente.setEmail(cliente.getEmail());
        return clienteRepository.save(clienteExistente);
    }
}