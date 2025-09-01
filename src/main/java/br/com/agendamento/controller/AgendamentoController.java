package br.com.agendamento.controller;

import br.com.agendamento.model.Agendamento;
import br.com.agendamento.repository.AgendamentoRepository;
import br.com.agendamento.repository.ClienteRepository;
import br.com.agendamento.repository.ProfissionalRepository;
import br.com.agendamento.repository.ServicoRepository;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/dashboard/agendamentos")
public class AgendamentoController {
    
    @Autowired
    private AgendamentoRepository agendamentoRepository;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ProfissionalRepository profissionalRepository;
    
    @Autowired
    private ServicoRepository servicoRepository;
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    @Autowired
    private AuthService authService;

    @GetMapping
    public String listarAgendamentos(Model model, 
                                   @RequestParam(required = false) String data,
                                   @RequestParam(required = false) String status) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            if (usuario != null && empresaId != null) {
                // Buscar agendamentos da empresa do usuário logado (SEM FILTROS POR ENQUANTO)
                var todosAgendamentos = agendamentoRepository.findAll();
                var agendamentos = todosAgendamentos.stream()
                    .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                    .toList();
                
                // Debug urgente - mostrar TODOS os agendamentos da empresa
                System.out.println("=== DEBUG SIMPLIFICADO ===");
                System.out.println("Total agendamentos no banco: " + todosAgendamentos.size());
                System.out.println("Empresa ID do usuário: " + empresaId);
                System.out.println("Agendamentos da empresa " + empresaId + ": " + agendamentos.size());
                
                System.out.println("=== TODOS OS AGENDAMENTOS DA EMPRESA ===");
                for (var agend : agendamentos) {
                    System.out.println("ID: " + agend.getId() + 
                                     " | EmpresaID: " + agend.getEmpresaId() + 
                                     " | Cliente: " + (agend.getCliente() != null ? agend.getCliente().getNome() : "NULL") +
                                     " | Data: " + agend.getData());
                }
                

                
                // Buscar dados para filtros
                var clientes = clienteRepository.findAll().stream()
                    .filter(cliente -> cliente.getEmpresaId() != null && cliente.getEmpresaId().equals(empresaId))
                    .toList();
                
                var profissionais = profissionalRepository.findAll().stream()
                    .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                    .toList();
                
                var servicos = servicoRepository.findAll().stream()
                    .filter(servico -> servico.getEmpresaId() != null && servico.getEmpresaId().equals(empresaId))
                    .toList();
                
                // Buscar empresa para obter informações de tipo de negócio
                var empresa = empresaRepository.findById(empresaId).orElse(null);

                
                model.addAttribute("agendamentos", agendamentos);
                model.addAttribute("clientes", clientes);
                model.addAttribute("profissionais", profissionais);
                model.addAttribute("servicos", servicos);
                model.addAttribute("usuario", usuario);
                model.addAttribute("empresa", empresa);
                model.addAttribute("dataFiltro", LocalDate.now()); // Temporário
                model.addAttribute("statusFiltro", status);
                
                return "dashboard/agendamentos";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/auth/login";
        }
    }

    @GetMapping("/novo")
    public String novoAgendamento(Model model) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            if (usuario != null && empresaId != null) {
                var clientes = clienteRepository.findAll().stream()
                    .filter(cliente -> cliente.getEmpresaId() != null && cliente.getEmpresaId().equals(empresaId))
                    .toList();
                
                var profissionais = profissionalRepository.findAll().stream()
                    .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                    .toList();
                
                var servicos = servicoRepository.findAll().stream()
                    .filter(servico -> servico.getEmpresaId() != null && servico.getEmpresaId().equals(empresaId))
                    .toList();
                
                model.addAttribute("agendamento", new Agendamento());
                model.addAttribute("clientes", clientes);
                model.addAttribute("profissionais", profissionais);
                model.addAttribute("servicos", servicos);
                model.addAttribute("usuario", usuario);
                
                return "dashboard/agendamento-form";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            return "redirect:/auth/login";
        }
    }

    @PostMapping("/salvar")
    public String salvarAgendamento(@ModelAttribute Agendamento agendamento, RedirectAttributes redirectAttributes) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId != null) {
                agendamento.setEmpresaId(empresaId);
                agendamentoRepository.save(agendamento);
                redirectAttributes.addFlashAttribute("sucesso", "Agendamento salvo com sucesso!");
                return "redirect:/dashboard/agendamentos";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar agendamento: " + e.getMessage());
            return "redirect:/dashboard/agendamentos";
        }
    }

    @GetMapping("/editar/{id}")
    public String editarAgendamento(@PathVariable Long id, Model model) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            if (usuario != null && empresaId != null) {
                var agendamento = agendamentoRepository.findById(id);
                if (agendamento.isPresent() && agendamento.get().getEmpresaId().equals(empresaId)) {
                    var clientes = clienteRepository.findAll().stream()
                        .filter(cliente -> cliente.getEmpresaId() != null && cliente.getEmpresaId().equals(empresaId))
                        .toList();
                    
                    var profissionais = profissionalRepository.findAll().stream()
                        .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                        .toList();
                    
                    var servicos = servicoRepository.findAll().stream()
                        .filter(servico -> servico.getEmpresaId() != null && servico.getEmpresaId().equals(empresaId))
                        .toList();
                    
                    model.addAttribute("agendamento", agendamento.get());
                    model.addAttribute("clientes", clientes);
                    model.addAttribute("profissionais", profissionais);
                    model.addAttribute("servicos", servicos);
                    model.addAttribute("usuario", usuario);
                    
                    return "dashboard/agendamento-form";
                } else {
                    return "redirect:/dashboard/agendamentos";
                }
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            return "redirect:/dashboard/agendamentos";
        }
    }

    @PostMapping("/excluir/{id}")
    public String excluirAgendamento(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId != null) {
                var agendamento = agendamentoRepository.findById(id);
                if (agendamento.isPresent() && agendamento.get().getEmpresaId().equals(empresaId)) {
                    agendamentoRepository.deleteById(id);
                    redirectAttributes.addFlashAttribute("sucesso", "Agendamento excluído com sucesso!");
                } else {
                    redirectAttributes.addFlashAttribute("erro", "Agendamento não encontrado!");
                }
                return "redirect:/dashboard/agendamentos";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao excluir agendamento: " + e.getMessage());
            return "redirect:/dashboard/agendamentos";
        }
    }

    @PostMapping("/status/{id}")
    public String alterarStatus(@PathVariable Long id, 
                               @RequestParam String novoStatus, 
                               RedirectAttributes redirectAttributes) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId != null) {
                var agendamento = agendamentoRepository.findById(id);
                if (agendamento.isPresent() && agendamento.get().getEmpresaId().equals(empresaId)) {
                    var agend = agendamento.get();
                    agend.setStatus(Agendamento.StatusAgendamento.valueOf(novoStatus));
                    agendamentoRepository.save(agend);
                    redirectAttributes.addFlashAttribute("sucesso", "Status alterado com sucesso!");
                } else {
                    redirectAttributes.addFlashAttribute("erro", "Agendamento não encontrado!");
                }
                return "redirect:/dashboard/agendamentos";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao alterar status: " + e.getMessage());
            return "redirect:/dashboard/agendamentos";
        }
    }
    
    @GetMapping("/dados")
    @ResponseBody
    public List<Map<String, Object>> getDadosAgendamentos() {
        try {
            System.out.println("=== ENDPOINT /dados CHAMADO ===");
            
            var empresaId = authService.getEmpresaIdAtual();
            System.out.println("Empresa ID: " + empresaId);
            
            if (empresaId != null) {
                var todosAgendamentos = agendamentoRepository.findAll();
                System.out.println("Total de agendamentos no banco: " + todosAgendamentos.size());
                
                var agendamentos = todosAgendamentos.stream()
                    .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                    .map(agend -> {
                        Map<String, Object> dados = new HashMap<>();
                        dados.put("id", agend.getId());
                        dados.put("cliente", agend.getCliente() != null ? Map.of("nome", agend.getCliente().getNome(), "telefone", agend.getCliente().getTelefone()) : null);
                        dados.put("servico", agend.getServico() != null ? Map.of("nome", agend.getServico().getNome(), "preco", agend.getServico().getPreco()) : null);
                        // Verificar se é profissional ou recurso
                        if (agend.getProfissional() != null) {
                            dados.put("profissional", Map.of("nome", agend.getProfissional().getNome()));
                            dados.put("recurso", null);
                        } else if (agend.getRecurso() != null) {
                            dados.put("profissional", null);
                            dados.put("recurso", Map.of("nome", agend.getRecurso().getNome()));
                        } else {
                            dados.put("profissional", null);
                            dados.put("recurso", null);
                        }
                        dados.put("data", agend.getData());
                        dados.put("hora", agend.getHora() != null ? agend.getHora().toString() : null);
                        dados.put("status", agend.getStatus().toString());
                        return dados;
                    })
                    .toList();
                
                System.out.println("Agendamentos filtrados para empresa " + empresaId + ": " + agendamentos.size());
                System.out.println("Retornando: " + agendamentos);
                
                return agendamentos;
            } else {
                System.out.println("Empresa ID é null!");
                return new ArrayList<>();
            }
        } catch (Exception e) {
            System.err.println("Erro no endpoint /dados: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @GetMapping("/debug")
    @ResponseBody
    public Map<String, Object> debugAgendamentos() {
        Map<String, Object> debug = new HashMap<>();
        
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            debug.put("usuario", usuario != null ? Map.of(
                "id", usuario.getId(),
                "nome", usuario.getNome(),
                "email", usuario.getEmail(),
                "empresaId", usuario.getEmpresaId()
            ) : null);
            
            debug.put("empresaId", empresaId);
            
            // Buscar empresa
            if (empresaId != null) {
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                debug.put("empresa", empresa != null ? Map.of(
                    "id", empresa.getId(),
                    "nome", empresa.getNome(),
                    "cnpj", empresa.getCnpj()
                ) : null);
            }
            
            // Buscar TODOS os agendamentos
            var todosAgendamentos = agendamentoRepository.findAll();
            debug.put("totalAgendamentosNoBanco", todosAgendamentos.size());
            
            var agendamentosDetalhados = todosAgendamentos.stream()
                .map(agend -> Map.of(
                    "id", agend.getId(),
                    "empresaId", agend.getEmpresaId(),
                    "cliente", agend.getCliente() != null ? agend.getCliente().getNome() : "NULL",
                    "servico", agend.getServico() != null ? agend.getServico().getNome() : "NULL",
                    "profissional", agend.getProfissional() != null ? agend.getProfissional().getNome() : "NULL",
                    "data", agend.getData().toString(),
                    "hora", agend.getHora() != null ? agend.getHora().toString() : "NULL",
                    "status", agend.getStatus().toString()
                ))
                .toList();
            
            debug.put("todosAgendamentos", agendamentosDetalhados);
            
            // Filtrar apenas da empresa do usuário
            var agendamentosDaEmpresa = todosAgendamentos.stream()
                .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                .toList();
            
            debug.put("agendamentosDaEmpresa", agendamentosDaEmpresa.size());
            
            var agendamentosEmpresaDetalhados = agendamentosDaEmpresa.stream()
                .map(agend -> Map.of(
                    "id", agend.getId(),
                    "empresaId", agend.getEmpresaId(),
                    "cliente", agend.getCliente() != null ? agend.getCliente().getNome() : "NULL",
                    "servico", agend.getServico() != null ? agend.getServico().getNome() : "NULL",
                    "profissional", agend.getProfissional() != null ? agend.getProfissional().getNome() : "NULL",
                    "data", agend.getData().toString(),
                    "hora", agend.getHora() != null ? agend.getHora().toString() : "NULL",
                    "status", agend.getStatus().toString()
                ))
                .toList();
            
            debug.put("agendamentosEmpresaDetalhados", agendamentosEmpresaDetalhados);
            
        } catch (Exception e) {
            debug.put("erro", e.getMessage());
            e.printStackTrace();
        }
        
        return debug;
    }
}
