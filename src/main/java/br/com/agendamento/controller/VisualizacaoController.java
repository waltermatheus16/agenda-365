package br.com.agendamento.controller;

import br.com.agendamento.service.AuthService;
import br.com.agendamento.repository.AgendamentoRepository;
import br.com.agendamento.repository.ProfissionalRepository;
import br.com.agendamento.repository.ClienteRepository;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.repository.RecursoRepository;
import br.com.agendamento.repository.ServicoRepository;
import br.com.agendamento.model.Agendamento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/dashboard/visualizacao")
public class VisualizacaoController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private AgendamentoRepository agendamentoRepository;
    
    @Autowired
    private ProfissionalRepository profissionalRepository;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    @Autowired
    private RecursoRepository recursoRepository;
    
    @Autowired
    private ServicoRepository servicoRepository;
    
    // Método auxiliar para obter recursos (profissionais ou outros recursos) baseado no tipo de empresa
    private List<Object> obterRecursosDaEmpresa(Long empresaId, String tipoNegocio) {
        List<Object> recursos = new ArrayList<>();
        
        if ("BARBEARIA".equals(tipoNegocio) || "SALAO".equals(tipoNegocio) || "CLINICA".equals(tipoNegocio)) {
            // Para barbearias, salões e clínicas, usar profissionais
            var profissionais = profissionalRepository.findAll().stream()
                .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                .collect(Collectors.toList());
            recursos.addAll(profissionais);
        } else {
            // Para quadras, academias, spa, etc., usar recursos
            var recursosEmpresa = recursoRepository.findAll().stream()
                .filter(rec -> rec.getEmpresaId() != null && rec.getEmpresaId().equals(empresaId) && rec.getAtivo())
                .collect(Collectors.toList());
            recursos.addAll(recursosEmpresa);
            
            // Se não tem recursos cadastrados, ainda mostrar profissionais como fallback
            if (recursos.isEmpty()) {
                var profissionais = profissionalRepository.findAll().stream()
                    .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                    .collect(Collectors.toList());
                recursos.addAll(profissionais);
            }
        }
        
        return recursos;
    }
    
    // Método auxiliar para criar maps
    private Map<String, Object> criarMapAgendamento(Agendamento agend) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", agend.getId());
        map.put("cliente", agend.getCliente() != null ? agend.getCliente().getNome() : "Cliente não informado");
        map.put("hora", agend.getHora());
        map.put("servico", agend.getServico() != null ? agend.getServico().getNome() : "Serviço não informado");
        map.put("status", agend.getStatus().toString());
        map.put("duracao", agend.getServico() != null ? agend.getServico().getDuracaoEmMinutos() : 30);
        
        // Adicionar informação do profissional
        if (agend.getProfissional() != null) {
            map.put("profissional", agend.getProfissional().getNome());
            map.put("profissionalId", agend.getProfissional().getId());
        } else if (agend.getRecurso() != null) {
            map.put("profissional", agend.getRecurso().getNome());
            map.put("profissionalId", agend.getRecurso().getId());
        } else {
            map.put("profissional", "Não atribuído");
            map.put("profissionalId", null);
        }
        
        return map;
    }
    
    // Método auxiliar para criar maps de erro
    private Map<String, Object> criarMapErro(String mensagem) {
        Map<String, Object> map = new HashMap<>();
        map.put("error", mensagem);
        return map;
    }
    
    @GetMapping
    public String visualizacaoDiaria(Model model, 
                                   @RequestParam(required = false) String data) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            if (usuario != null && empresaId != null) {
                // Data selecionada (padrão: hoje)
                LocalDate dataSelecionada = data != null ? LocalDate.parse(data) : LocalDate.now();
                
                System.out.println("=== INÍCIO VISUALIZAÇÃO ===");
                System.out.println("Usuário: " + usuario.getNome());
                System.out.println("Empresa ID: " + empresaId);
                System.out.println("Data selecionada: " + dataSelecionada);
                
                // Buscar empresa para obter tipo de negócio
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                if (empresa == null) {
                    return "redirect:/auth/login";
                }
                
                // Buscar recursos da empresa baseado no tipo de negócio
                var recursos = obterRecursosDaEmpresa(empresaId, empresa.getTipoNegocio());
                System.out.println("Total de " + empresa.getNomeRecursoPlural().toLowerCase() + " no banco: " + recursos.size());
                
                var recursosEmpresa = recursos.stream()
                    .filter(rec -> {
                        if (rec instanceof br.com.agendamento.model.Profissional) {
                            var prof = (br.com.agendamento.model.Profissional) rec;
                            return prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId);
                        } else if (rec instanceof br.com.agendamento.model.Recurso) {
                            var recEmp = (br.com.agendamento.model.Recurso) rec;
                            return recEmp.getEmpresaId() != null && recEmp.getEmpresaId().equals(empresaId) && recEmp.getAtivo();
                        }
                        return false;
                    })
                    .collect(Collectors.toList());
                
                System.out.println(empresa.getNomeRecursoPlural() + " da empresa " + empresaId + ": " + recursosEmpresa.size());
                recursosEmpresa.forEach(rec -> {
                    if (rec instanceof br.com.agendamento.model.Profissional) {
                        var prof = (br.com.agendamento.model.Profissional) rec;
                        System.out.println("  - " + prof.getNome() + " (ID: " + prof.getId() + ")");
                    } else if (rec instanceof br.com.agendamento.model.Recurso) {
                        var recEmp = (br.com.agendamento.model.Recurso) rec;
                        System.out.println("  - " + recEmp.getNome() + " (ID: " + recEmp.getId() + ")");
                    }
                });
                
                // Buscar agendamentos da data selecionada
                var todosAgendamentos = agendamentoRepository.findByData(dataSelecionada);
                System.out.println("Total de agendamentos na data " + dataSelecionada + ": " + todosAgendamentos.size());
                
                var agendamentos = todosAgendamentos.stream()
                    .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                    .collect(Collectors.toList());
                
                // Se não encontrou agendamentos na data específica, buscar de qualquer data para debug
                if (agendamentos.isEmpty()) {
                    System.out.println("Nenhum agendamento encontrado na data " + dataSelecionada + " para empresa " + empresaId);
                    System.out.println("Buscando agendamentos de qualquer data para debug...");
                    
                    var todosAgendamentosGeral = agendamentoRepository.findAll();
                    var agendamentosGeral = todosAgendamentosGeral.stream()
                        .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                        .collect(Collectors.toList());
                    
                    System.out.println("Agendamentos encontrados para empresa " + empresaId + " em qualquer data: " + agendamentosGeral.size());
                    agendamentosGeral.forEach(agend -> {
                        System.out.println("  Agendamento ID: " + agend.getId() + 
                                         " | Data: " + agend.getData() + 
                                         " | Empresa ID: " + agend.getEmpresaId() + 
                                         " | Cliente: " + (agend.getCliente() != null ? agend.getCliente().getNome() : "NULL"));
                    });
                    
                    // Usar os agendamentos de qualquer data para mostrar algo
                    if (!agendamentosGeral.isEmpty()) {
                        System.out.println("Usando agendamentos de qualquer data para mostrar na visualização");
                        // Criar uma nova lista em vez de modificar a variável
                        agendamentos = new ArrayList<>(agendamentosGeral);
                    }
                }
                
                // Criar uma lista final para usar nos lambdas
                final List<Agendamento> agendamentosFinal = new ArrayList<>(agendamentos);
                
                // Debug: Log dos dados
                System.out.println("=== DEBUG VISUALIZAÇÃO ===");
                System.out.println("Data selecionada: " + dataSelecionada);
                System.out.println("Empresa ID: " + empresaId);
                System.out.println("Total de agendamentos encontrados: " + agendamentos.size());
                System.out.println("Total de " + empresa.getNomeRecursoPlural().toLowerCase() + ": " + recursosEmpresa.size());
                
                for (var agend : agendamentos) {
                    System.out.println("Agendamento ID: " + agend.getId() + 
                                     " | Cliente: " + (agend.getCliente() != null ? agend.getCliente().getNome() : "NULL") +
                                     " | Profissional: " + (agend.getProfissional() != null ? agend.getProfissional().getNome() : "NULL") +
                                     " | Hora: " + agend.getHora() +
                                     " | Status: " + agend.getStatus());
                }
                
                // Organizar agendamentos por recurso
                Map<Long, List<Object>> agendamentosPorRecurso = recursosEmpresa.stream()
                    .collect(Collectors.toMap(
                        rec -> {
                            if (rec instanceof br.com.agendamento.model.Profissional) {
                                return ((br.com.agendamento.model.Profissional) rec).getId();
                            } else if (rec instanceof br.com.agendamento.model.Recurso) {
                                return ((br.com.agendamento.model.Recurso) rec).getId();
                            }
                            return 0L;
                        },
                        rec -> agendamentosFinal.stream()
                            .filter(agend -> {
                                if (rec instanceof br.com.agendamento.model.Profissional) {
                                    return agend.getProfissional() != null && 
                                           agend.getProfissional().getId().equals(((br.com.agendamento.model.Profissional) rec).getId());
                                } else if (rec instanceof br.com.agendamento.model.Recurso) {
                                    return agend.getRecurso() != null && 
                                           agend.getRecurso().getId().equals(((br.com.agendamento.model.Recurso) rec).getId());
                                }
                                return false;
                            })
                            .map(agend -> criarMapAgendamento(agend))
                            .collect(Collectors.toList())
                    ));
                
                // Debug: Log dos agendamentos por recurso
                System.out.println("=== AGENDAMENTOS POR " + empresa.getNomeRecursoPlural().toUpperCase() + " ===");
                agendamentosPorRecurso.forEach((recId, agends) -> {
                    System.out.println(empresa.getNomeRecurso() + " ID " + recId + ": " + agends.size() + " agendamentos");
                    agends.forEach(agend -> System.out.println("  - " + agend));
                });
                
                // Usar horários baseados na configuração da empresa
                List<LocalTime> horarios;
                System.out.println("=== GERANDO HORÁRIOS ===");
                System.out.println("Empresa encontrada: " + (empresa != null ? empresa.getNome() : "NULL"));
                
                if (empresa != null) {
                    System.out.println("Configurações da empresa:");
                    System.out.println("  - Hora Abertura: " + empresa.getHoraAbertura());
                    System.out.println("  - Hora Fechamento: " + empresa.getHoraFechamento());
                    System.out.println("  - Intervalo Minutos: " + empresa.getIntervaloMinutos());
                    
                    horarios = empresa.gerarHorarios();
                    System.out.println("Horários carregados para visualização (" + horarios.size() + " slots)");
                    System.out.println("Primeiros 5 horários: " + horarios.stream().limit(5).collect(Collectors.toList()));
                } else {
                    // Fallback: horários padrão de 30 em 30 minutos (8:00 às 18:00)
                    System.out.println("Empresa não encontrada, usando horários padrão");
                    horarios = new ArrayList<>();
                    LocalTime horaAtual = LocalTime.of(8, 0);
                    LocalTime horaFim = LocalTime.of(18, 0);
                    
                    while (!horaAtual.isAfter(horaFim)) {
                        horarios.add(horaAtual);
                        horaAtual = horaAtual.plusMinutes(30);
                    }
                    System.out.println("Usando horários padrão (fallback): " + horarios);
                }
                
                // Converter horários para strings para o JavaScript
                System.out.println("=== CONVERTENDO HORÁRIOS PARA STRING (PÁGINA) ===");
                System.out.println("Horários LocalTime originais: " + horarios);
                System.out.println("Tamanho da lista de horários: " + horarios.size());
                
                List<String> horariosStr = new ArrayList<>();
                if (horarios != null && !horarios.isEmpty()) {
                    horariosStr = horarios.stream()
                        .map(LocalTime::toString)
                        .map(hora -> hora.substring(0, 5)) // Formato HH:mm
                        .collect(Collectors.toList());
                }
                
                System.out.println("Horários convertidos para string: " + horariosStr);
                System.out.println("Total de horários string: " + horariosStr.size());
                System.out.println("Primeiros 5 horários string: " + horariosStr.stream().limit(5).collect(Collectors.toList()));
                
                model.addAttribute("usuario", usuario);
                model.addAttribute("empresa", empresa);
                model.addAttribute("dataSelecionada", dataSelecionada);
                model.addAttribute("profissionais", recursosEmpresa); // Usar recursos em vez de apenas profissionais
                model.addAttribute("agendamentosPorProfissional", agendamentosPorRecurso); // Renomear para manter compatibilidade
                model.addAttribute("horarios", horarios);
                model.addAttribute("horariosStr", horariosStr);
                model.addAttribute("horaAtual", LocalTime.now());
                
                // Adicionar dados para o JavaScript
                model.addAttribute("agendamentosJson", agendamentosPorRecurso);
                model.addAttribute("horariosJson", horariosStr);
                
                return "dashboard/visualizacao";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/auth/login";
        }
    }
    
    @GetMapping("/dados")
    @ResponseBody
    public Map<String, Object> getDadosVisualizacao(@RequestParam(required = false) String data) {
        try {
            System.out.println("=== ENDPOINT DADOS CHAMADO ===");
            
            var usuario = authService.getUsuarioAtual();
            System.out.println("Usuário encontrado: " + (usuario != null ? usuario.getNome() : "NULL"));
            
            var empresaId = authService.getEmpresaIdAtual();
            System.out.println("Empresa ID encontrado: " + empresaId);
            
            // Buscar informações da empresa para debug
            if (empresaId != null) {
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                System.out.println("Empresa encontrada: " + (empresa != null ? empresa.getNome() : "NULL"));
            }
            
            if (usuario != null && empresaId != null) {
                LocalDate dataSelecionada = data != null ? LocalDate.parse(data) : LocalDate.now();
                
                System.out.println("=== ENDPOINT DADOS ===");
                System.out.println("Data solicitada: " + data);
                System.out.println("Data selecionada: " + dataSelecionada);
                System.out.println("Empresa ID: " + empresaId);
                
                // Buscar empresa para obter tipo de negócio
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                if (empresa == null) {
                    return criarMapErro("Empresa não encontrada");
                }
                
                // Buscar recursos da empresa baseado no tipo de negócio
                var recursos = obterRecursosDaEmpresa(empresaId, empresa.getTipoNegocio());
                System.out.println("Total de " + empresa.getNomeRecursoPlural().toLowerCase() + " no banco: " + recursos.size());
                
                var recursosEmpresa = recursos.stream()
                    .filter(rec -> {
                        if (rec instanceof br.com.agendamento.model.Profissional) {
                            var prof = (br.com.agendamento.model.Profissional) rec;
                            return prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId);
                        } else if (rec instanceof br.com.agendamento.model.Recurso) {
                            var recEmp = (br.com.agendamento.model.Recurso) rec;
                            return recEmp.getEmpresaId() != null && recEmp.getEmpresaId().equals(empresaId) && recEmp.getAtivo();
                        }
                        return false;
                    })
                    .collect(Collectors.toList());
                
                System.out.println(empresa.getNomeRecursoPlural() + " da empresa " + empresaId + ": " + recursosEmpresa.size());
                recursosEmpresa.forEach(rec -> {
                    if (rec instanceof br.com.agendamento.model.Profissional) {
                        var prof = (br.com.agendamento.model.Profissional) rec;
                        System.out.println("  - " + prof.getNome() + " (ID: " + prof.getId() + ")");
                    } else if (rec instanceof br.com.agendamento.model.Recurso) {
                        var recEmp = (br.com.agendamento.model.Recurso) rec;
                        System.out.println("  - " + recEmp.getNome() + " (ID: " + recEmp.getId() + ")");
                    }
                });
                
                // Buscar agendamentos da data selecionada
                System.out.println("Buscando agendamentos para data: " + dataSelecionada + " (tipo: " + dataSelecionada.getClass().getSimpleName() + ")");
                System.out.println("Data de hoje no sistema: " + LocalDate.now());
                System.out.println("Data selecionada é igual à de hoje? " + dataSelecionada.equals(LocalDate.now()));
                
                var todosAgendamentos = agendamentoRepository.findByData(dataSelecionada);
                System.out.println("Agendamentos encontrados na data " + dataSelecionada + ": " + todosAgendamentos.size());
                
                // Mostrar todos os agendamentos para debug
                todosAgendamentos.forEach(agend -> {
                    System.out.println("  Agendamento ID: " + agend.getId() + 
                                     " | Empresa ID: " + agend.getEmpresaId() + 
                                     " | Cliente: " + (agend.getCliente() != null ? agend.getCliente().getNome() : "NULL") +
                                     " | Profissional: " + (agend.getProfissional() != null ? agend.getProfissional().getNome() : "NULL"));
                });
                
                var agendamentos = todosAgendamentos.stream()
                    .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                    .collect(Collectors.toList());
                
                System.out.println("Agendamentos filtrados para empresa " + empresaId + ": " + agendamentos.size());
                
                // Se não encontrou agendamentos, mostrar tabela vazia (sem fallback)
                if (agendamentos.isEmpty()) {
                    System.out.println("Nenhum agendamento encontrado na data " + dataSelecionada + " para empresa " + empresaId);
                    System.out.println("Mostrando tabela vazia para esta data");
                }
                
                // Criar uma lista final para usar nos lambdas
                final List<Agendamento> agendamentosFinal = new ArrayList<>(agendamentos);
                
                System.out.println("Agendamentos finais para renderização: " + agendamentosFinal.size());
                agendamentosFinal.forEach(agend -> {
                    System.out.println("  Final - ID: " + agend.getId() + 
                                     " | Data: " + agend.getData() + 
                                     " | Hora: " + agend.getHora() + 
                                     " | Profissional: " + (agend.getProfissional() != null ? agend.getProfissional().getId() : "NULL"));
                });
                
                // Organizar agendamentos por recurso
                Map<Long, List<Object>> agendamentosPorRecurso = recursosEmpresa.stream()
                    .collect(Collectors.toMap(
                        rec -> {
                            if (rec instanceof br.com.agendamento.model.Profissional) {
                                return ((br.com.agendamento.model.Profissional) rec).getId();
                            } else if (rec instanceof br.com.agendamento.model.Recurso) {
                                return ((br.com.agendamento.model.Recurso) rec).getId();
                            }
                            return 0L;
                        },
                        rec -> agendamentosFinal.stream()
                            .filter(agend -> {
                                if (rec instanceof br.com.agendamento.model.Profissional) {
                                    return agend.getProfissional() != null && 
                                           agend.getProfissional().getId().equals(((br.com.agendamento.model.Profissional) rec).getId());
                                } else if (rec instanceof br.com.agendamento.model.Recurso) {
                                    return agend.getRecurso() != null && 
                                           agend.getRecurso().getId().equals(((br.com.agendamento.model.Recurso) rec).getId());
                                }
                                return false;
                            })
                            .map(agend -> criarMapAgendamento(agend))
                            .collect(Collectors.toList())
                    ));
                
                // Debug: Log dos agendamentos por recurso
                System.out.println("=== AGENDAMENTOS POR " + empresa.getNomeRecursoPlural().toUpperCase() + " ===");
                agendamentosPorRecurso.forEach((recId, agends) -> {
                    System.out.println(empresa.getNomeRecurso() + " ID " + recId + ": " + agends.size() + " agendamentos");
                    agends.forEach(agend -> System.out.println("  - " + agend));
                });
                
                // Usar horários baseados na configuração da empresa
                List<LocalTime> horarios = empresa.gerarHorarios();
                System.out.println("Dados carregados para " + empresa.getNome() + " (" + horarios.size() + " slots)");
                
                // Converter horários para strings
                System.out.println("=== CONVERTENDO HORÁRIOS PARA STRING ===");
                System.out.println("Horários LocalTime originais: " + horarios);
                
                List<String> horariosStr = horarios.stream()
                    .map(LocalTime::toString)
                    .map(hora -> hora.substring(0, 5)) // Formato HH:mm
                    .collect(Collectors.toList());
                
                System.out.println("Horários convertidos para string: " + horariosStr);
                System.out.println("Total de horários string: " + horariosStr.size());
                
                Map<String, Object> resultado = new HashMap<>();
                resultado.put("agendamentosPorProfissional", agendamentosPorRecurso); // Manter nome para compatibilidade
                resultado.put("horarios", horariosStr);
                resultado.put("profissionais", recursosEmpresa.stream().map(rec -> {
                    Map<String, Object> recMap = new HashMap<>();
                    if (rec instanceof br.com.agendamento.model.Profissional) {
                        var prof = (br.com.agendamento.model.Profissional) rec;
                        recMap.put("id", prof.getId());
                        recMap.put("nome", prof.getNome());
                    } else if (rec instanceof br.com.agendamento.model.Recurso) {
                        var recEmp = (br.com.agendamento.model.Recurso) rec;
                        recMap.put("id", recEmp.getId());
                        recMap.put("nome", recEmp.getNome());
                    }
                    return recMap;
                }).collect(Collectors.toList()));
                resultado.put("data", dataSelecionada.toString());
                resultado.put("totalAgendamentosEmpresa", agendamentos.size());
                resultado.put("totalProfissionais", recursosEmpresa.size()); // Total de recursos
                resultado.put("empresa", empresa.getNome());
                resultado.put("horaAbertura", empresa.getHoraAbertura().toString());
                resultado.put("horaFechamento", empresa.getHoraFechamento().toString());
                resultado.put("intervaloMinutos", empresa.getIntervaloMinutos());
                resultado.put("tipoNegocio", empresa.getTipoNegocio());
                resultado.put("nomeRecurso", empresa.getNomeRecurso());
                resultado.put("nomeRecursoPlural", empresa.getNomeRecursoPlural());
                
                System.out.println("Resultado enviado: " + resultado);
                return resultado;
                
            } else {
                return criarMapErro("Usuário não autenticado");
            }
        } catch (Exception e) {
            System.err.println("Erro no endpoint /dados: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }
    
    @GetMapping("/teste")
    @ResponseBody
    public Map<String, Object> testeDados() {
        System.out.println("=== TESTE DADOS CHAMADO ===");
        
        try {
            System.out.println("=== TESTE DADOS ===");
            
            // Buscar todos os agendamentos
            var todosAgendamentos = agendamentoRepository.findAll();
            System.out.println("Total de agendamentos no banco: " + todosAgendamentos.size());
            
            // Buscar todos os profissionais
            var todosProfissionais = profissionalRepository.findAll();
            System.out.println("Total de profissionais no banco: " + todosProfissionais.size());
            
            // Buscar todos os clientes
            var todosClientes = clienteRepository.findAll();
            System.out.println("Total de clientes no banco: " + todosClientes.size());
            
            // Mostrar detalhes dos agendamentos
            todosAgendamentos.forEach(agend -> {
                System.out.println("Agendamento ID: " + agend.getId() + 
                                 " | Data: " + agend.getData() + 
                                 " | Hora: " + agend.getHora() + 
                                 " | Cliente: " + (agend.getCliente() != null ? agend.getCliente().getNome() : "NULL") +
                                 " | Profissional: " + (agend.getProfissional() != null ? agend.getProfissional().getNome() : "NULL") +
                                 " | Empresa ID: " + agend.getEmpresaId() +
                                 " | Status: " + agend.getStatus());
            });
            
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("totalAgendamentos", todosAgendamentos.size());
            resultado.put("totalProfissionais", todosProfissionais.size());
            resultado.put("totalClientes", todosClientes.size());
            resultado.put("agendamentos", todosAgendamentos.stream().map(agend -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", agend.getId());
                map.put("data", agend.getData().toString());
                map.put("hora", agend.getHora() != null ? agend.getHora().toString() : "NULL");
                map.put("cliente", agend.getCliente() != null ? agend.getCliente().getNome() : "NULL");
                map.put("profissional", agend.getProfissional() != null ? agend.getProfissional().getNome() : "NULL");
                map.put("empresaId", agend.getEmpresaId());
                map.put("status", agend.getStatus().toString());
                return map;
            }).collect(Collectors.toList()));
            
            System.out.println("Resultado do teste sendo enviado: " + resultado);
            System.out.println("Total de agendamentos: " + resultado.get("totalAgendamentos"));
            System.out.println("Total de profissionais: " + resultado.get("totalProfissionais"));
            System.out.println("Total de clientes: " + resultado.get("totalClientes"));
            
            return resultado;
            
        } catch (Exception e) {
            System.err.println("Erro no teste: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }
    
    @GetMapping("/teste-simples")
    @ResponseBody
    public Map<String, Object> testeSimples() {
        System.out.println("=== TESTE SIMPLES CHAMADO ===");
        
        try {
            // Verificar se há dados no banco
            var totalEmpresas = empresaRepository.count();
            var totalUsuarios = 0; // Não temos repositório de usuários aqui
            var totalAgendamentos = agendamentoRepository.count();
            var totalProfissionais = profissionalRepository.count();
            var totalClientes = clienteRepository.count();
            var totalServicos = servicoRepository.count();
            
            // Buscar alguns registros para verificar
            var empresas = empresaRepository.findAll();
            var agendamentos = agendamentoRepository.findAll();
            var profissionais = profissionalRepository.findAll();
            var clientes = clienteRepository.findAll();
            var servicos = servicoRepository.findAll();
            
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("totalEmpresas", totalEmpresas);
            resultado.put("totalUsuarios", totalUsuarios);
            resultado.put("totalAgendamentos", totalAgendamentos);
            resultado.put("totalProfissionais", totalProfissionais);
            resultado.put("totalClientes", totalClientes);
            resultado.put("totalServicos", totalServicos);
            
            // Detalhes dos agendamentos
            List<Map<String, Object>> agendamentosDetalhados = agendamentos.stream()
                .map(agend -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", agend.getId());
                    map.put("data", agend.getData().toString());
                    map.put("hora", agend.getHora().toString());
                    map.put("empresaId", agend.getEmpresaId());
                    map.put("clienteNome", agend.getCliente() != null ? agend.getCliente().getNome() : "NULL");
                    map.put("profissionalNome", agend.getProfissional() != null ? agend.getProfissional().getNome() : "NULL");
                    map.put("servicoNome", agend.getServico() != null ? agend.getServico().getNome() : "NULL");
                    map.put("status", agend.getStatus().toString());
                    return map;
                })
                .collect(Collectors.toList());
            
            resultado.put("agendamentosDetalhados", agendamentosDetalhados);
            
            // Detalhes dos profissionais
            List<Map<String, Object>> profissionaisDetalhados = profissionais.stream()
                .map(prof -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", prof.getId());
                    map.put("nome", prof.getNome());
                    map.put("empresaId", prof.getEmpresaId());
                    return map;
                })
                .collect(Collectors.toList());
            
            resultado.put("profissionaisDetalhados", profissionaisDetalhados);
            
            // Detalhes dos serviços
            List<Map<String, Object>> servicosDetalhados = servicos.stream()
                .map(serv -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", serv.getId());
                    map.put("nome", serv.getNome());
                    map.put("duracao", serv.getDuracaoEmMinutos());
                    map.put("preco", serv.getPreco());
                    map.put("empresaId", serv.getEmpresaId());
                    return map;
                })
                .collect(Collectors.toList());
            
            resultado.put("servicosDetalhados", servicosDetalhados);
            
            System.out.println("Resultado do teste simples: " + resultado);
            return resultado;
            
        } catch (Exception e) {
            System.err.println("Erro no teste simples: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }
    
    @GetMapping("/sessao")
    @ResponseBody
    public Map<String, Object> verificarSessao() {
        try {
            System.out.println("=== VERIFICANDO SESSÃO ===");
                System.out.println("SESSÃO - AuthService class: " + authService.getClass().getName());
                System.out.println("SESSÃO - AuthService hash: " + System.identityHashCode(authService));
            
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
                System.out.println("SESSÃO - Usuário: " + (usuario != null ? usuario.getNome() + " (ID: " + usuario.getId() + ")" : "NULL"));
                System.out.println("SESSÃO - Empresa ID: " + empresaId);
            
            if (empresaId != null) {
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                System.out.println("Empresa: " + (empresa != null ? empresa.getNome() : "NULL"));
            }
            
            // Verificar se há agendamentos para qualquer empresa
            var todosAgendamentos = agendamentoRepository.findAll();
            System.out.println("Total de agendamentos no banco: " + todosAgendamentos.size());
            
            todosAgendamentos.forEach(agend -> {
                System.out.println("  Agendamento ID: " + agend.getId() + 
                                 " | Data: " + agend.getData() + 
                                 " | Empresa ID: " + agend.getEmpresaId() + 
                                 " | Cliente: " + (agend.getCliente() != null ? agend.getCliente().getNome() : "NULL"));
            });
            
            Map<String, Object> resultado = new HashMap<>();
            if (usuario != null) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", usuario.getId());
                userMap.put("nome", usuario.getNome());
                userMap.put("email", usuario.getEmail());
                resultado.put("usuario", userMap);
            } else {
                resultado.put("usuario", null);
            }
            resultado.put("empresaId", empresaId);
            if (empresaId != null) {
                var empresaOpt = empresaRepository.findById(empresaId);
                if (empresaOpt.isPresent()) {
                    var emp = empresaOpt.get();
                    Map<String, Object> empMap = new HashMap<>();
                    empMap.put("id", emp.getId());
                    empMap.put("nome", emp.getNome());
                    resultado.put("empresa", empMap);
                } else {
                    resultado.put("empresa", null);
                }
            } else {
                resultado.put("empresa", null);
            }
            resultado.put("totalAgendamentos", todosAgendamentos.size());
            
            return resultado;
            
        } catch (Exception e) {
            System.err.println("Erro ao verificar sessão: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }

        @GetMapping("/debug-auth")
        @ResponseBody
        public Map<String, Object> debugAuth() {
            try {
                System.out.println("=== DEBUG AUTH SIMPLES ===");
                
                var usuario = authService.getUsuarioAtual();
                var empresaId = authService.getEmpresaIdAtual();
                
                System.out.println("Usuario: " + (usuario != null ? usuario.getNome() : "NULL"));
                System.out.println("EmpresaId: " + empresaId);
                
                Map<String, Object> result = new HashMap<>();
                result.put("usuario", usuario != null ? usuario.getNome() : "NULL");
                result.put("empresaId", empresaId);
                result.put("autenticado", usuario != null && empresaId != null);
                
                return result;
            } catch (Exception e) {
                System.err.println("Erro debug auth: " + e.getMessage());
                e.printStackTrace();
                return criarMapErro("Erro: " + e.getMessage());
            }
        }

        @GetMapping("/debug-dados")
        @ResponseBody
        public Map<String, Object> debugDadosVisualizacao(@RequestParam(required = false) String data) {
            try {
                System.out.println("=== DEBUG DADOS VISUALIZAÇÃO ===");
                System.out.println("DEBUG - AuthService class: " + authService.getClass().getName());
                System.out.println("DEBUG - AuthService hash: " + System.identityHashCode(authService));
                
                var usuario = authService.getUsuarioAtual();
                var empresaId = authService.getEmpresaIdAtual();
                
                System.out.println("DEBUG - Usuário atual: " + (usuario != null ? usuario.getNome() : "NULL"));
                System.out.println("DEBUG - Empresa ID atual: " + empresaId);
                System.out.println("DEBUG - Usuario null? " + (usuario == null));
                System.out.println("DEBUG - EmpresaId null? " + (empresaId == null));
                
                // TESTE: Usar exatamente a mesma lógica do /sessao
                if (usuario != null && empresaId != null) {
                LocalDate dataSelecionada = data != null ? LocalDate.parse(data) : LocalDate.now();
                
                // Buscar profissionais da empresa
                var todosProfissionais = profissionalRepository.findAll();
                var profissionais = todosProfissionais.stream()
                    .filter(prof -> prof.getEmpresaId() != null && prof.getEmpresaId().equals(empresaId))
                    .collect(Collectors.toList());
                
                // Buscar agendamentos da data selecionada
                var todosAgendamentos = agendamentoRepository.findByData(dataSelecionada);
                var agendamentos = todosAgendamentos.stream()
                    .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                    .collect(Collectors.toList());
                
                // Se não encontrou agendamentos na data específica, buscar de qualquer data
                if (agendamentos.isEmpty()) {
                    var todosAgendamentosGeral = agendamentoRepository.findAll();
                    agendamentos = todosAgendamentosGeral.stream()
                        .filter(agend -> agend.getEmpresaId() != null && agend.getEmpresaId().equals(empresaId))
                        .collect(Collectors.toList());
                }
                
                // Criar uma lista final para usar no stream
                final List<Agendamento> agendamentosFinal = new ArrayList<>(agendamentos);
                
                // Organizar agendamentos por profissional
                Map<Long, List<Object>> agendamentosPorProfissional = profissionais.stream()
                    .collect(Collectors.toMap(
                        prof -> prof.getId(),
                        prof -> agendamentosFinal.stream()
                            .filter(agend -> agend.getProfissional() != null && 
                                           agend.getProfissional().getId().equals(prof.getId()))
                            .map(agend -> criarMapAgendamento(agend))
                            .collect(Collectors.toList())
                    ));
                
                // TESTE: Usar exatamente a mesma lógica do /sessao
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                var todosAgendamentosGeral = agendamentoRepository.findAll();
                
                Map<String, Object> resultado = new HashMap<>();
                if (usuario != null) {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("id", usuario.getId());
                    userMap.put("nome", usuario.getNome());
                    userMap.put("email", usuario.getEmail());
                    resultado.put("usuario", userMap);
                } else {
                    resultado.put("usuario", null);
                }
                resultado.put("empresaId", empresaId);
                if (empresaId != null) {
                    var empresaOpt = empresaRepository.findById(empresaId);
                    if (empresaOpt.isPresent()) {
                        var emp = empresaOpt.get();
                        Map<String, Object> empMap = new HashMap<>();
                        empMap.put("id", emp.getId());
                        empMap.put("nome", emp.getNome());
                        resultado.put("empresa", empMap);
                    } else {
                        resultado.put("empresa", null);
                    }
                } else {
                    resultado.put("empresa", null);
                }
                resultado.put("totalAgendamentos", todosAgendamentosGeral.size());
                
                // Adicionar informações específicas da visualização
                resultado.put("dataSelecionada", dataSelecionada.toString());
                resultado.put("profissionais", profissionais.stream()
                    .map(prof -> Map.of("id", prof.getId(), "nome", prof.getNome()))
                    .collect(Collectors.toList()));
                resultado.put("agendamentosPorProfissional", agendamentosPorProfissional);
                resultado.put("totalAgendamentosEmpresa", agendamentos.size());
                
                return resultado;
            } else {
                // Retornar informações básicas mesmo sem autenticação
                Map<String, Object> debug = new HashMap<>();
                debug.put("empresaId", empresaId);
                debug.put("usuario", usuario != null ? usuario.getNome() : "NULL");
                debug.put("autenticado", false);
                debug.put("erro", "Usuário não autenticado ou empresa não encontrada");
                
                // Mostrar dados básicos do banco para debug
                var totalAgendamentos = agendamentoRepository.count();
                var totalProfissionais = profissionalRepository.count();
                debug.put("totalAgendamentosGeral", totalAgendamentos);
                debug.put("totalProfissionaisGeral", totalProfissionais);
                
                return debug;
            }
        } catch (Exception e) {
            System.err.println("Erro no debug: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }
    
    private List<Object> getAgendamentosDoProfissional(List<Agendamento> agendamentos, Long profissionalId) {
        List<Object> resultado = new ArrayList<>();
        for (var agend : agendamentos) {
            if (agend.getProfissional() != null && 
                agend.getProfissional().getId().equals(profissionalId)) {
                resultado.add(criarMapAgendamento(agend));
            }
        }
        return resultado;
    }
}
