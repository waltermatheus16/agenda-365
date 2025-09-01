package br.com.agendamento.controller;

import br.com.agendamento.model.Profissional;
import br.com.agendamento.repository.ProfissionalRepository;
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
@RequestMapping("/api/profissionais")
@Tag(name = "Profissionais", description = "API para gerenciamento de profissionais")
public class ProfissionalController {
    
    @Autowired
    private ProfissionalRepository profissionalRepository;
    
    @GetMapping
    @Operation(summary = "Listar todos os profissionais")
    public ResponseEntity<List<Profissional>> listarTodos() {
        List<Profissional> profissionais = profissionalRepository.findAll();
        return ResponseEntity.ok(profissionais);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Buscar profissional por ID")
    public ResponseEntity<Profissional> buscarPorId(@PathVariable Long id) {
        Optional<Profissional> profissional = profissionalRepository.findById(id);
        return profissional.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/busca")
    @Operation(summary = "Buscar profissionais por nome")
    public ResponseEntity<List<Profissional>> buscarPorNome(@RequestParam String nome) {
        List<Profissional> profissionais = profissionalRepository.findByNomeContaining(nome);
        return ResponseEntity.ok(profissionais);
    }
    
    @PostMapping
    @Operation(summary = "Criar novo profissional")
    public ResponseEntity<Profissional> criar(@Valid @RequestBody Profissional profissional) {
        Profissional profissionalCriado = profissionalRepository.save(profissional);
        return ResponseEntity.status(HttpStatus.CREATED).body(profissionalCriado);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar profissional")
    public ResponseEntity<Profissional> atualizar(@PathVariable Long id, 
                                                 @Valid @RequestBody Profissional profissional) {
        return profissionalRepository.findById(id)
                .map(prof -> {
                    prof.setNome(profissional.getNome());
                    return ResponseEntity.ok(profissionalRepository.save(prof));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar profissional")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (profissionalRepository.existsById(id)) {
            profissionalRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
