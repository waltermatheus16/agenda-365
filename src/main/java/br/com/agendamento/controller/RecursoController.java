package br.com.agendamento.controller;

import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.Empresa;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.Recurso;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.repository.ProfissionalRepository;
import br.com.agendamento.repository.RecursoRepository;
import br.com.agendamento.repository.AgendamentoRepository;
import br.com.agendamento.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/dashboard/recursos")
public class RecursoController {

    @Autowired
    private AuthService authService;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    @Autowired
    private RecursoRepository recursoRepository;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @GetMapping
    public String listarRecursos(Model model) {
        try {
            System.out.println("=== GET /dashboard/recursos ===");
            
            var empresaId = authService.getEmpresaIdAtual();
            System.out.println("Empresa ID do usuário logado: " + empresaId);
            
            if (empresaId == null) {
                System.out.println("Empresa ID é null, redirecionando para login");
                return "redirect:/auth/login";
            }

            var empresa = empresaRepository.findById(empresaId).orElse(null);
            System.out.println("Empresa encontrada: " + (empresa != null ? empresa.getNome() : "null"));
            System.out.println("Tipo de negócio: " + (empresa != null ? empresa.getTipoNegocio() : "null"));
            
            if (empresa == null) {
                System.out.println("Empresa não encontrada, redirecionando para login");
                return "redirect:/auth/login";
            }

            // Verificar se há recursos para esta empresa
            if ("QUADRA".equals(empresa.getTipoNegocio())) {
                var recursos = recursoRepository.findByEmpresaId(empresaId);
                System.out.println("Recursos encontrados para empresa QUADRA: " + recursos.size());
                recursos.forEach(r -> System.out.println("  - " + r.getNome() + " (ID: " + r.getId() + ")"));
            } else {
                var profissionais = profissionalRepository.findByEmpresaId(empresaId);
                System.out.println("Profissionais encontrados para empresa BARBEARIA: " + profissionais.size());
                profissionais.forEach(p -> System.out.println("  - " + p.getNome() + " (ID: " + p.getId() + ")"));
            }

            model.addAttribute("empresa", empresa);
            System.out.println("Empresa adicionada ao model: " + empresa.getNome());
            return "dashboard/recursos";

        } catch (Exception e) {
            System.out.println("Erro na página de recursos: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/auth/login";
        }
    }

    @GetMapping("/dados")
    @ResponseBody
    public List<Map<String, Object>> getDadosRecursos() {
        try {
            System.out.println("=== GET /dashboard/recursos/dados ===");
            
            var empresaId = authService.getEmpresaIdAtual();
            System.out.println("Empresa ID: " + empresaId);
            
            if (empresaId == null) {
                System.out.println("Empresa ID é null, retornando lista vazia");
                return List.of();
            }

            var empresa = empresaRepository.findById(empresaId).orElse(null);
            System.out.println("Empresa encontrada: " + (empresa != null ? empresa.getNome() : "null"));
            System.out.println("Tipo de negócio: " + (empresa != null ? empresa.getTipoNegocio() : "null"));
            
            if (empresa == null) {
                System.out.println("Empresa não encontrada, retornando lista vazia");
                return List.of();
            }

            List<Map<String, Object>> recursos = List.of();

            if ("QUADRA".equals(empresa.getTipoNegocio())) {
                System.out.println("Buscando recursos para empresa QUADRA...");
                // Para empresas de quadra, buscar recursos
                var recursosEncontrados = recursoRepository.findByEmpresaId(empresaId);
                System.out.println("Recursos encontrados: " + recursosEncontrados.size());
                
                recursos = recursosEncontrados.stream()
                    .map(recurso -> {
                        Map<String, Object> dados = new HashMap<>();
                        dados.put("id", recurso.getId());
                        dados.put("nome", recurso.getNome());
                        dados.put("descricao", recurso.getDescricao());
                        dados.put("ativo", recurso.getAtivo());
                        dados.put("tipoQuadra", recurso.getTipoQuadra());
                        
                        // Verificar se a quadra está ocupada hoje
                        boolean ocupado = agendamentoRepository.existsByRecursoIdAndDataAndStatus(
                            recurso.getId(), 
                            LocalDate.now(), 
                            Agendamento.StatusAgendamento.AGENDADO
                        );
                        dados.put("ocupado", ocupado);
                        return dados;
                    })
                    .collect(Collectors.toList());
            } else {
                System.out.println("Buscando profissionais para empresa BARBEARIA...");
                // Para barbearias, buscar profissionais
                var profissionaisEncontrados = profissionalRepository.findByEmpresaId(empresaId);
                System.out.println("Profissionais encontrados: " + profissionaisEncontrados.size());
                
                recursos = profissionaisEncontrados.stream()
                    .map(profissional -> {
                        Map<String, Object> dados = new HashMap<>();
                        dados.put("id", profissional.getId());
                        dados.put("nome", profissional.getNome());
                        dados.put("descricao", profissional.getDescricao());
                        dados.put("ativo", profissional.getAtivo());
                        dados.put("especialidade", profissional.getEspecialidade());
                        
                        // Verificar se o profissional está ocupado hoje
                        boolean ocupado = agendamentoRepository.existsByProfissionalIdAndDataAndStatus(
                            profissional.getId(), 
                            LocalDate.now(), 
                            Agendamento.StatusAgendamento.AGENDADO
                        );
                        dados.put("ocupado", ocupado);
                        return dados;
                    })
                    .collect(Collectors.toList());
            }

            System.out.println("Total de recursos retornados: " + recursos.size());
            System.out.println("Recursos: " + recursos);
            return recursos;

        } catch (Exception e) {
            System.out.println("Erro ao buscar recursos: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    @PostMapping
    @ResponseBody
    public ResponseEntity<Map<String, Object>> criarRecurso(@RequestBody Map<String, Object> dados) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Usuário não autenticado"));
            }

            var empresa = empresaRepository.findById(empresaId).orElse(null);
            if (empresa == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Empresa não encontrada"));
            }

            if ("QUADRA".equals(empresa.getTipoNegocio())) {
                // Criar recurso (quadra)
                Recurso recurso = new Recurso();
                recurso.setNome((String) dados.get("nome"));
                recurso.setDescricao((String) dados.get("descricao"));
                recurso.setAtivo(Boolean.parseBoolean((String) dados.get("ativo")));
                recurso.setTipoQuadra((String) dados.get("tipoQuadra"));
                recurso.setEmpresaId(empresaId);

                Recurso salvo = recursoRepository.save(recurso);
                return ResponseEntity.ok(Map.of(
                    "id", salvo.getId(),
                    "nome", salvo.getNome(),
                    "mensagem", "Quadra criada com sucesso"
                ));

            } else {
                // Criar profissional
                Profissional profissional = new Profissional();
                profissional.setNome((String) dados.get("nome"));
                profissional.setDescricao((String) dados.get("descricao"));
                profissional.setAtivo(Boolean.parseBoolean((String) dados.get("ativo")));
                profissional.setEspecialidade((String) dados.get("especialidade"));
                profissional.setEmpresaId(empresaId);

                Profissional salvo = profissionalRepository.save(profissional);
                return ResponseEntity.ok(Map.of(
                    "id", salvo.getId(),
                    "nome", salvo.getNome(),
                    "mensagem", "Profissional criado com sucesso"
                ));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Erro ao criar recurso: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> atualizarRecurso(@PathVariable Long id, @RequestBody Map<String, Object> dados) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Usuário não autenticado"));
            }

            var empresa = empresaRepository.findById(empresaId).orElse(null);
            if (empresa == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Empresa não encontrada"));
            }

            if ("QUADRA".equals(empresa.getTipoNegocio())) {
                // Atualizar recurso (quadra)
                var recurso = recursoRepository.findByIdAndEmpresaId(id, empresaId);
                if (recurso.isEmpty()) {
                    return ResponseEntity.notFound().build();
                }

                Recurso recursoAtual = recurso.get();
                recursoAtual.setNome((String) dados.get("nome"));
                recursoAtual.setDescricao((String) dados.get("descricao"));
                recursoAtual.setAtivo(Boolean.parseBoolean((String) dados.get("ativo")));
                recursoAtual.setTipoQuadra((String) dados.get("tipoQuadra"));

                Recurso salvo = recursoRepository.save(recursoAtual);
                return ResponseEntity.ok(Map.of(
                    "id", salvo.getId(),
                    "nome", salvo.getNome(),
                    "mensagem", "Quadra atualizada com sucesso"
                ));

            } else {
                // Atualizar profissional
                var profissional = profissionalRepository.findByIdAndEmpresaId(id, empresaId);
                if (profissional.isEmpty()) {
                    return ResponseEntity.notFound().build();
                }

                Profissional profissionalAtual = profissional.get();
                profissionalAtual.setNome((String) dados.get("nome"));
                profissionalAtual.setDescricao((String) dados.get("descricao"));
                profissionalAtual.setAtivo(Boolean.parseBoolean((String) dados.get("ativo")));
                profissionalAtual.setEspecialidade((String) dados.get("especialidade"));

                Profissional salvo = profissionalRepository.save(profissionalAtual);
                return ResponseEntity.ok(Map.of(
                    "id", salvo.getId(),
                    "nome", salvo.getNome(),
                    "mensagem", "Profissional atualizado com sucesso"
                ));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Erro ao atualizar recurso: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> excluirRecurso(@PathVariable Long id) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Usuário não autenticado"));
            }

            var empresa = empresaRepository.findById(empresaId).orElse(null);
            if (empresa == null) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Empresa não encontrada"));
            }

            if ("QUADRA".equals(empresa.getTipoNegocio())) {
                // Excluir recurso (quadra)
                var recurso = recursoRepository.findByIdAndEmpresaId(id, empresaId);
                if (recurso.isEmpty()) {
                    return ResponseEntity.notFound().build();
                }

                recursoRepository.deleteById(id);
                return ResponseEntity.ok(Map.of("mensagem", "Quadra excluída com sucesso"));

            } else {
                // Excluir profissional
                var profissional = profissionalRepository.findByIdAndEmpresaId(id, empresaId);
                if (profissional.isEmpty()) {
                    return ResponseEntity.notFound().build();
                }

                profissionalRepository.deleteById(id);
                return ResponseEntity.ok(Map.of("mensagem", "Profissional excluído com sucesso"));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Erro ao excluir recurso: " + e.getMessage()));
        }
    }
}
