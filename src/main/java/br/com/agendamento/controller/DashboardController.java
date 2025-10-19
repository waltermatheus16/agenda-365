package br.com.agendamento.controller;

import br.com.agendamento.service.AuthService;
import br.com.agendamento.repository.AgendamentoRepository;
import br.com.agendamento.repository.ClienteRepository;
import br.com.agendamento.repository.ProfissionalRepository;
import br.com.agendamento.repository.ServicoRepository;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.repository.RecursoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import br.com.agendamento.dto.AgendamentoDTO;
import br.com.agendamento.service.AgendamentoService;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private AuthService authService;
    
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
    private RecursoRepository recursoRepository;
    
    @Autowired
    private AgendamentoService agendamentoService;
    
    @GetMapping("")
    public String dashboard(Model model) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            // Buscar informações da empresa para nomenclatura
            var empresa = empresaRepository.findById(empresaId).orElse(null);
            
            if (usuario != null) {
                // Buscar estatísticas da empresa do usuário logado
                var hoje = LocalDate.now();
                
                // Filtrar agendamentos apenas da empresa do usuário logado
                var todosAgendamentosHoje = agendamentoRepository.findByData(hoje);
                var agendamentosHoje = todosAgendamentosHoje.stream()
                    .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                    .toList();
                
                // Filtrar clientes apenas da empresa do usuário logado
                var todosClientes = clienteRepository.findAll();
                var clientesDaEmpresa = todosClientes.stream()
                    .filter(cliente -> cliente.getEmpresaId() != null && cliente.getEmpresaId().equals(empresaId))
                    .toList();
                var totalClientes = clientesDaEmpresa.size();
                
                // Filtrar profissionais apenas da empresa do usuário logado
                var todosProfissionais = profissionalRepository.findAll();
                var profissionaisDaEmpresa = todosProfissionais.stream()
                    .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                    .toList();
                var totalProfissionais = profissionaisDaEmpresa.size();
                
                // Filtrar serviços apenas da empresa do usuário
                var todosServicos = servicoRepository.findAll();
                var servicosDaEmpresa = todosServicos.stream()
                    .filter(servico -> servico.getEmpresaId() != null && servico.getEmpresaId().equals(empresaId))
                    .toList();
                var totalServicos = servicosDaEmpresa.size();
                
                // Calcular receita do mês (apenas dos serviços da empresa)
                var receitaMes = 0.0;
                var agendamentosConcluidos = agendamentoRepository.findByStatus(br.com.agendamento.model.Agendamento.StatusAgendamento.CONCLUIDO);
                for (var agend : agendamentosConcluidos) {
                    if (agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId)) {
                        // Usar o relacionamento direto com o serviço
                        var servico = agend.getServico();
                        if (servico != null && servico.getPreco() != null 
                            && servico.getEmpresaId() != null 
                            && servico.getEmpresaId().equals(empresaId)) {
                            receitaMes += servico.getPreco().doubleValue();
                        }
                    }
                }
                
                model.addAttribute("usuario", usuario);
                model.addAttribute("empresaId", empresaId);
                model.addAttribute("empresa", empresa);
                model.addAttribute("agendamentosHoje", agendamentosHoje);
                model.addAttribute("totalAgendamentosHoje", agendamentosHoje.size());
                model.addAttribute("totalClientes", totalClientes);
                model.addAttribute("totalProfissionais", totalProfissionais);
                model.addAttribute("totalServicos", totalServicos);
                model.addAttribute("receitaMes", receitaMes);
                
                return "dashboard/index";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/auth/login";
        }
    }
    
    // Endpoint para buscar clientes da empresa
    @GetMapping("/clientes")
    @ResponseBody
    public String getClientes() {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            var todosClientes = clienteRepository.findAll();
            var clientesDaEmpresa = todosClientes.stream()
                .filter(cliente -> cliente.getEmpresaId() != null && cliente.getEmpresaId().equals(empresaId))
                .toList();
            
            StringBuilder html = new StringBuilder();
            for (var cliente : clientesDaEmpresa) {
                html.append("<div data-cliente-id=\"").append(cliente.getId())
                    .append("\" data-cliente-nome=\"").append(cliente.getNome()).append("\"></div>");
            }
            return html.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    // Endpoint para buscar profissionais da empresa
    @GetMapping("/profissionais")
    @ResponseBody
    public String getProfissionais() {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            var todosProfissionais = profissionalRepository.findAll();
            var profissionaisDaEmpresa = todosProfissionais.stream()
                .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                .toList();
            
            StringBuilder html = new StringBuilder();
            for (var profissional : profissionaisDaEmpresa) {
                html.append("<div data-profissional-id=\"").append(profissional.getId())
                    .append("\" data-profissional-nome=\"").append(profissional.getNome()).append("\"></div>");
            }
            return html.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    // Endpoint para buscar serviços da empresa
    @GetMapping("/servicos-lista")
    @ResponseBody
    public String getServicos() {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            var todosServicos = servicoRepository.findAll();
            var servicosDaEmpresa = todosServicos.stream()
                .filter(servico -> servico.getEmpresaId() != null && servico.getEmpresaId().equals(empresaId))
                .toList();
            
            StringBuilder html = new StringBuilder();
            for (var servico : servicosDaEmpresa) {
                html.append("<div data-servico-id=\"").append(servico.getId())
                    .append("\" data-servico-nome=\"").append(servico.getNome()).append("\"></div>");
            }
            return html.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    // Endpoint para buscar recursos da empresa
    @GetMapping("/recursos-lista")
    @ResponseBody
    public String getRecursos() {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            var todosRecursos = recursoRepository.findAll();
            var recursosDaEmpresa = todosRecursos.stream()
                .filter(recurso -> recurso.getEmpresaId() != null && recurso.getEmpresaId().equals(empresaId))
                .toList();
            
            StringBuilder html = new StringBuilder();
            for (var recurso : recursosDaEmpresa) {
                html.append("<div data-recurso-id=\"").append(recurso.getId())
                    .append("\" data-recurso-nome=\"").append(recurso.getNome()).append("\"></div>");
            }
            return html.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    // Endpoint para criar novo agendamento
    @PostMapping("/agendamentos/novo")
    @ResponseBody
    public ResponseEntity<String> criarAgendamento(@RequestBody AgendamentoDTO agendamentoDTO) {
        try {
            System.out.println("=== RECEBENDO AGENDAMENTO ===");
            System.out.println("DTO recebido: " + agendamentoDTO);
            System.out.println("Tipo cliente: " + agendamentoDTO.getTipoCliente());
            System.out.println("Cliente ID: " + agendamentoDTO.getClienteId());
            System.out.println("Nome cliente: " + agendamentoDTO.getNomeCliente());
            System.out.println("Profissional ID: " + agendamentoDTO.getProfissionalId());
            System.out.println("Recurso ID: " + agendamentoDTO.getRecursoId());
            System.out.println("Serviço ID: " + agendamentoDTO.getServicoId());
            System.out.println("Data: " + agendamentoDTO.getData());
            System.out.println("Hora: " + agendamentoDTO.getHora());
            
            var empresaId = authService.getEmpresaIdAtual();
            System.out.println("Empresa ID: " + empresaId);
            
            if (empresaId == null) {
                System.out.println("Erro: Usuário não autenticado");
                return ResponseEntity.badRequest().body("Usuário não autenticado");
            }
            
            // Definir empresaId no DTO
            agendamentoDTO.setEmpresaId(empresaId);
            System.out.println("Empresa ID definido no DTO: " + agendamentoDTO.getEmpresaId());
            
            // Criar o agendamento
            System.out.println("Chamando agendamentoService.salvar...");
            var agendamento = agendamentoService.salvar(agendamentoDTO);
            System.out.println("Agendamento retornado: " + agendamento);
            
            if (agendamento != null) {
                System.out.println("Agendamento criado com sucesso!");
                return ResponseEntity.ok("Agendamento criado com sucesso");
            } else {
                System.out.println("Erro: Agendamento retornado null");
                return ResponseEntity.badRequest().body("Erro ao criar agendamento");
            }
        } catch (Exception e) {
            System.out.println("Exceção capturada: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Erro: " + e.getMessage());
        }
    }
}
