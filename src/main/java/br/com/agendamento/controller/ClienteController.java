package br.com.agendamento.controller;

import br.com.agendamento.dto.ClienteDTO;
import br.com.agendamento.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "API para gerenciamento de clientes")
public class ClienteController {
    
    @Autowired
    private ClienteService clienteService;
    
    @GetMapping
    @Operation(summary = "Listar todos os clientes")
    public ResponseEntity<List<ClienteDTO>> listarTodos() {
        List<ClienteDTO> clientes = clienteService.listarTodos();
        return ResponseEntity.ok(clientes);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Buscar cliente por ID")
    public ResponseEntity<ClienteDTO> buscarPorId(@PathVariable Long id) {
        Optional<ClienteDTO> cliente = clienteService.buscarPorId(id);
        return cliente.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/telefone/{telefone}")
    @Operation(summary = "Buscar cliente por telefone")
    public ResponseEntity<ClienteDTO> buscarPorTelefone(@PathVariable String telefone) {
        Optional<ClienteDTO> cliente = clienteService.buscarPorTelefone(telefone);
        return cliente.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/busca")
    @Operation(summary = "Buscar clientes por nome")
    public ResponseEntity<List<ClienteDTO>> buscarPorNome(@RequestParam String nome) {
        List<ClienteDTO> clientes = clienteService.buscarPorNome(nome);
        return ResponseEntity.ok(clientes);
    }
    
    @PostMapping
    @Operation(summary = "Criar novo cliente")
    public ResponseEntity<ClienteDTO> criar(@Valid @RequestBody ClienteDTO clienteDTO) {
        ClienteDTO clienteCriado = clienteService.salvar(clienteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteCriado);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cliente")
    public ResponseEntity<ClienteDTO> atualizar(@PathVariable Long id, 
                                               @Valid @RequestBody ClienteDTO clienteDTO) {
        Optional<ClienteDTO> clienteAtualizado = clienteService.atualizar(id, clienteDTO);
        return clienteAtualizado.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar cliente")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        boolean deletado = clienteService.deletar(id);
        return deletado ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
    
    @PostMapping("/criar-ou-buscar")
    @Operation(summary = "Criar ou buscar cliente por telefone")
    public ResponseEntity<ClienteDTO> criarOuBuscarPorTelefone(@RequestParam String nome,
                                                               @RequestParam String telefone,
                                                               @RequestParam(required = false) String email) {
        ClienteDTO cliente = clienteService.criarOuBuscarPorTelefone(nome, telefone, email);
        return ResponseEntity.ok(cliente);
    }
}
