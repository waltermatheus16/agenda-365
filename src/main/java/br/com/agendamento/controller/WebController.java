package br.com.agendamento.controller;

import br.com.agendamento.dto.AgendamentoDTO;
import br.com.agendamento.dto.ClienteDTO;
import br.com.agendamento.dto.HorarioDisponivelDTO;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.Servico;
import br.com.agendamento.repository.ProfissionalRepository;
import br.com.agendamento.repository.ServicoRepository;
import br.com.agendamento.service.AgendamentoService;
import br.com.agendamento.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class WebController {
    
    @Autowired
    private ClienteService clienteService;
    
    @Autowired
    private AgendamentoService agendamentoService;
    
    @Autowired
    private ProfissionalRepository profissionalRepository;
    
    @Autowired
    private ServicoRepository servicoRepository;
    
    @GetMapping("/")
    public String home() {
        return "index";
    }
    
    @GetMapping("/login")
    public String login() {
        return "redirect:/auth/login";
    }
    
    @GetMapping("/cadastro")
    public String cadastro() {
        return "redirect:/auth/cadastro";
    }
    
    @GetMapping("/admin")
    public String admin(Model model) {
        // Buscar dados reais do banco
        LocalDate hoje = LocalDate.now();
        
        // Total de agendamentos hoje
        List<AgendamentoDTO> agendamentosHoje = agendamentoService.buscarPorData(hoje);
        int totalAgendamentosHoje = agendamentosHoje.size();
        
        // Total de clientes
        List<ClienteDTO> clientes = clienteService.listarTodos();
        int totalClientes = clientes.size();
        
        // Total de profissionais
        List<Profissional> profissionais = profissionalRepository.findAll();
        int totalProfissionais = profissionais.size();
        
        // Total de serviços
        List<Servico> servicos = servicoRepository.findAll();
        int totalServicos = servicos.size();
        
        // Agendamentos de hoje para exibir na lista - usando todos os agendamentos e filtrando
        List<AgendamentoDTO> todosAgendamentos = agendamentoService.listarTodos();
        List<AgendamentoDTO> agendamentosRecentes = new ArrayList<>();
        
        // Filtrar manualmente por data
        for (AgendamentoDTO agendamento : todosAgendamentos) {
            if (agendamento.getData() != null && agendamento.getData().equals(hoje)) {
                agendamentosRecentes.add(agendamento);
            }
        }
        
                        // Calcular horários livres (simplificado - 8 horários por dia)
                int horariosLivres = 8 - totalAgendamentosHoje;
                if (horariosLivres < 0) horariosLivres = 0;

                // Calcular receita do mês atual (simplificado)
                double receitaMes = 0.0;
                try {
                    // Para teste, vamos usar um valor fixo baseado nos agendamentos de hoje
                    List<AgendamentoDTO> agendamentosConcluidos = agendamentoService.listarTodos().stream()
                        .filter(agendamento -> "CONCLUIDO".equals(agendamento.getStatus()))
                        .collect(Collectors.toList());
                    
                    for (AgendamentoDTO agendamento : agendamentosConcluidos) {
                        if (agendamento.getServicoPreco() != null && !agendamento.getServicoPreco().isEmpty()) {
                            try {
                                receitaMes += Double.parseDouble(agendamento.getServicoPreco());
                            } catch (NumberFormatException e) {
                                // Ignora valores inválidos
                            }
                        }
                    }
                } catch (Exception e) {
                    receitaMes = 0.0;
                }

                // Adicionar dados ao modelo
                model.addAttribute("totalAgendamentosHoje", totalAgendamentosHoje);
                model.addAttribute("totalClientes", totalClientes);
                model.addAttribute("totalProfissionais", totalProfissionais);
                model.addAttribute("totalServicos", totalServicos);
                model.addAttribute("horariosLivres", horariosLivres);
                model.addAttribute("receitaMes", receitaMes);
                model.addAttribute("agendamentosRecentes", agendamentosRecentes);
        
        return "admin/index";
    }
    
    @GetMapping("/clientes")
    public String listarClientes(Model model) {
        List<ClienteDTO> clientes = clienteService.listarTodos();
        model.addAttribute("clientes", clientes);
        return "admin/clientes";
    }
    
    @GetMapping("/clientes/novo")
    public String novoCliente(Model model) {
        model.addAttribute("cliente", new ClienteDTO());
        return "admin/cliente-form";
    }
    
    @PostMapping("/clientes")
    public String salvarCliente(@ModelAttribute ClienteDTO cliente) {
        clienteService.salvar(cliente);
        return "redirect:/clientes";
    }
    
    @GetMapping("/agendamentos")
    public String listarAgendamentos(Model model) {
        List<AgendamentoDTO> agendamentos = agendamentoService.listarTodos();
        model.addAttribute("agendamentos", agendamentos);
        return "admin/agendamentos";
    }
    
    @GetMapping("/admin/agendamentos")
    public String listarAgendamentosAdmin(Model model) {
        List<AgendamentoDTO> agendamentos = agendamentoService.listarTodos();
        model.addAttribute("agendamentos", agendamentos);
        return "admin/agendamentos";
    }
    
    @GetMapping("/agendamentos/novo")
    public String novoAgendamento(Model model) {
        List<ClienteDTO> clientes = clienteService.listarTodos();
        List<Profissional> profissionais = profissionalRepository.findAll();
        List<Servico> servicos = servicoRepository.findAll();
        
        model.addAttribute("agendamento", new AgendamentoDTO());
        model.addAttribute("clientes", clientes);
        model.addAttribute("profissionais", profissionais);
        model.addAttribute("servicos", servicos);
        
        return "admin/agendamento-form";
    }
    
    @PostMapping("/agendamentos")
    public String salvarAgendamento(@ModelAttribute AgendamentoDTO agendamento) {
        try {
            agendamentoService.salvar(agendamento);
            return "redirect:/agendamentos";
        } catch (Exception e) {
            return "redirect:/agendamentos/novo?error=true";
        }
    }
    
    @GetMapping("/agendamentos/{id}/cancelar")
    public String cancelarAgendamento(@PathVariable Long id) {
        agendamentoService.cancelar(id);
        return "redirect:/agendamentos";
    }
    
    @GetMapping("/profissionais")
    public String listarProfissionais(Model model) {
        List<Profissional> profissionais = profissionalRepository.findAll();
        model.addAttribute("profissionais", profissionais);
        return "admin/profissionais";
    }
    
    @GetMapping("/profissionais/novo")
    public String novoProfissional(Model model) {
        model.addAttribute("profissional", new Profissional());
        return "admin/profissional-form";
    }
    
    @PostMapping("/profissionais")
    public String salvarProfissional(@ModelAttribute Profissional profissional) {
        profissionalRepository.save(profissional);
        return "redirect:/profissionais";
    }
    
    @GetMapping("/servicos")
    public String listarServicos(Model model) {
        List<Servico> servicos = servicoRepository.findAll();
        model.addAttribute("servicos", servicos);
        return "admin/servicos";
    }
    
    @GetMapping("/servicos/novo")
    public String novoServico(Model model) {
        model.addAttribute("servico", new Servico());
        return "admin/servico-form";
    }
    
    @PostMapping("/servicos")
    public String salvarServico(@ModelAttribute Servico servico) {
        servicoRepository.save(servico);
        return "redirect:/servicos";
    }
    
    // Páginas para clientes
    @GetMapping("/agendar")
    public String agendar(Model model) {
        List<Profissional> profissionais = profissionalRepository.findAll();
        List<Servico> servicos = servicoRepository.findAll();
        
        model.addAttribute("profissionais", profissionais);
        model.addAttribute("servicos", servicos);
        model.addAttribute("agendamento", new AgendamentoDTO());
        
        return "cliente/agendar";
    }
    
    @GetMapping("/horarios")
    @ResponseBody
    public List<HorarioDisponivelDTO> getHorariosDisponiveis(
            @RequestParam Long profissionalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return agendamentoService.listarHorariosDisponiveis(profissionalId, data);
    }
    
    @GetMapping("/consultar")
    public String consultarAgendamentos(@RequestParam(required = false) String telefone, Model model) {
        if (telefone != null && !telefone.isEmpty()) {
            List<AgendamentoDTO> agendamentos = agendamentoService.buscarPorTelefoneCliente(telefone);
            model.addAttribute("agendamentos", agendamentos);
        }
        return "cliente/consultar";
    }
}
