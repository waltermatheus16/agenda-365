package br.com.agendamento.service;

import br.com.agendamento.dto.ClienteDTO;
import br.com.agendamento.model.Cliente;
import br.com.agendamento.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClienteService {
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    public List<ClienteDTO> listarTodos() {
        return clienteRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<ClienteDTO> buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .map(this::converterParaDTO);
    }
    
    public Optional<ClienteDTO> buscarPorTelefone(String telefone) {
        return clienteRepository.findByTelefone(telefone)
                .map(this::converterParaDTO);
    }
    
    public List<ClienteDTO> buscarPorNome(String nome) {
        return clienteRepository.findByNomeContaining(nome).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    public ClienteDTO salvar(ClienteDTO clienteDTO) {
        Cliente cliente = converterParaEntidade(clienteDTO);
        cliente = clienteRepository.save(cliente);
        return converterParaDTO(cliente);
    }
    
    public Optional<ClienteDTO> atualizar(Long id, ClienteDTO clienteDTO) {
        return clienteRepository.findById(id)
                .map(cliente -> {
                    cliente.setNome(clienteDTO.getNome());
                    cliente.setTelefone(clienteDTO.getTelefone());
                    cliente.setEmail(clienteDTO.getEmail());
                    return converterParaDTO(clienteRepository.save(cliente));
                });
    }
    
    public boolean deletar(Long id) {
        if (clienteRepository.existsById(id)) {
            clienteRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public ClienteDTO criarOuBuscarPorTelefone(String nome, String telefone, String email) {
        return clienteRepository.findByTelefone(telefone)
                .map(this::converterParaDTO)
                .orElseGet(() -> {
                    ClienteDTO novoCliente = new ClienteDTO(nome, telefone, email);
                    return salvar(novoCliente);
                });
    }
    
    private ClienteDTO converterParaDTO(Cliente cliente) {
        return new ClienteDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getEmail()
        );
    }
    
    private Cliente converterParaEntidade(ClienteDTO clienteDTO) {
        Cliente cliente = new Cliente();
        cliente.setId(clienteDTO.getId());
        cliente.setNome(clienteDTO.getNome());
        cliente.setTelefone(clienteDTO.getTelefone());
        cliente.setEmail(clienteDTO.getEmail());
        return cliente;
    }
}
