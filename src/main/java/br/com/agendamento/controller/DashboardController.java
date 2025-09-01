package br.com.agendamento.controller;

import br.com.agendamento.service.AuthService;
import br.com.agendamento.repository.AgendamentoRepository;
import br.com.agendamento.repository.ClienteRepository;
import br.com.agendamento.repository.ProfissionalRepository;
import br.com.agendamento.repository.ServicoRepository;
import br.com.agendamento.repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
}
