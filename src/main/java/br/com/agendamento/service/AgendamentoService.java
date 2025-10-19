package br.com.agendamento.service;

import br.com.agendamento.dto.AgendamentoDTO;
import br.com.agendamento.dto.HorarioDisponivelDTO;
import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.Cliente;
import br.com.agendamento.model.Empresa;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.Recurso;
import br.com.agendamento.model.Servico;
import br.com.agendamento.repository.AgendamentoRepository;
import br.com.agendamento.repository.ClienteRepository;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.repository.ProfissionalRepository;
import br.com.agendamento.repository.RecursoRepository;
import br.com.agendamento.repository.ServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AgendamentoService {
    
    @Autowired
    private AgendamentoRepository agendamentoRepository;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ProfissionalRepository profissionalRepository;
    
    @Autowired
    private ServicoRepository servicoRepository;
    
    @Autowired
    private RecursoRepository recursoRepository;
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    public List<AgendamentoDTO> listarTodos() {
        return agendamentoRepository.findAll().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<AgendamentoDTO> buscarPorId(Long id) {
        return agendamentoRepository.findById(id)
                .map(this::converterParaDTO);
    }
    
    public List<AgendamentoDTO> buscarPorClienteId(Long clienteId) {
        return agendamentoRepository.findByClienteId(clienteId).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    public List<AgendamentoDTO> buscarPorTelefoneCliente(String telefone) {
        return agendamentoRepository.findByClienteTelefone(telefone).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    public List<AgendamentoDTO> buscarPorData(LocalDate data) {
        return agendamentoRepository.findByData(data).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    public List<AgendamentoDTO> buscarPorProfissionalId(Long profissionalId) {
        return agendamentoRepository.findByProfissionalId(profissionalId).stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    public AgendamentoDTO salvar(AgendamentoDTO agendamentoDTO) {
        // Validar se o horário está disponível
        boolean horarioDisponivel = false;
        
        if (agendamentoDTO.getProfissionalId() != null) {
            // Validar disponibilidade para profissional
            horarioDisponivel = isHorarioDisponivel(agendamentoDTO.getProfissionalId(), 
                                                    agendamentoDTO.getData(), 
                                                    agendamentoDTO.getHora(), 
                                                    agendamentoDTO.getServicoId());
        } else if (agendamentoDTO.getRecursoId() != null) {
            // Validar disponibilidade para recurso
            horarioDisponivel = isHorarioDisponivelRecurso(agendamentoDTO.getRecursoId(), 
                                                           agendamentoDTO.getData(), 
                                                           agendamentoDTO.getHora(), 
                                                           agendamentoDTO.getServicoId(),
                                                           null);
        }
        
        if (!horarioDisponivel) {
            throw new RuntimeException("Horário não disponível para agendamento");
        }
        
        Agendamento agendamento = converterParaEntidade(agendamentoDTO);
        agendamento = agendamentoRepository.save(agendamento);
        return converterParaDTO(agendamento);
    }
    
    public Optional<AgendamentoDTO> atualizar(Long id, AgendamentoDTO agendamentoDTO) {
        return agendamentoRepository.findById(id)
                .map(agendamento -> {
                    // Validar se o novo horário está disponível (excluindo o próprio agendamento)
                    boolean horarioDisponivel = false;
                    
                    if (agendamentoDTO.getProfissionalId() != null) {
                        horarioDisponivel = isHorarioDisponivel(agendamentoDTO.getProfissionalId(), 
                                                               agendamentoDTO.getData(), 
                                                               agendamentoDTO.getHora(), 
                                                               agendamentoDTO.getServicoId(), 
                                                               id);
                    } else if (agendamentoDTO.getRecursoId() != null) {
                        horarioDisponivel = isHorarioDisponivelRecurso(agendamentoDTO.getRecursoId(), 
                                                                      agendamentoDTO.getData(), 
                                                                      agendamentoDTO.getHora(), 
                                                                      agendamentoDTO.getServicoId(), 
                                                                      id);
                    }
                    
                    if (!horarioDisponivel) {
                        throw new RuntimeException("Horário não disponível para agendamento");
                    }
                    
                    agendamento.setData(agendamentoDTO.getData());
                    agendamento.setHora(agendamentoDTO.getHora());
                    agendamento.setStatus(Agendamento.StatusAgendamento.valueOf(agendamentoDTO.getStatus()));
                    return converterParaDTO(agendamentoRepository.save(agendamento));
                });
    }
    
    public boolean cancelar(Long id) {
        return agendamentoRepository.findById(id)
                .map(agendamento -> {
                    agendamento.setStatus(Agendamento.StatusAgendamento.CANCELADO);
                    agendamentoRepository.save(agendamento);
                    return true;
                })
                .orElse(false);
    }
    
    public boolean concluir(Long id) {
        return agendamentoRepository.findById(id)
                .map(agendamento -> {
                    agendamento.setStatus(Agendamento.StatusAgendamento.CONCLUIDO);
                    agendamentoRepository.save(agendamento);
                    return true;
                })
                .orElse(false);
    }
    
    public boolean deletar(Long id) {
        if (agendamentoRepository.existsById(id)) {
            agendamentoRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public List<HorarioDisponivelDTO> listarHorariosDisponiveis(Long profissionalId, LocalDate data) {
        List<HorarioDisponivelDTO> horarios = new ArrayList<>();
        
        // Buscar profissional para obter a empresa
        Profissional profissional = profissionalRepository.findById(profissionalId).orElse(null);
        if (profissional == null || profissional.getEmpresaId() == null) {
            return horarios;
        }
        
        // Buscar empresa para obter configurações de horário
        Empresa empresa = empresaRepository.findById(profissional.getEmpresaId()).orElse(null);
        if (empresa == null) {
            // Fallback: horários padrão de 30 em 30 minutos (8:00 às 18:00)
            LocalTime horaInicio = LocalTime.of(8, 0);
            LocalTime horaFim = LocalTime.of(18, 0);
            LocalTime horaAtual = horaInicio;
            
            while (!horaAtual.isAfter(horaFim)) {
                boolean disponivel = isHorarioDisponivel(profissionalId, data, horaAtual, null);
                horarios.add(new HorarioDisponivelDTO(horaAtual, disponivel));
                horaAtual = horaAtual.plusMinutes(30);
            }
        } else {
            // Usar configurações da empresa
            LocalTime horaInicio = empresa.getHoraAbertura();
            LocalTime horaFim = empresa.getHoraFechamento();
            int intervalo = empresa.getIntervaloMinutos();
            
            LocalTime horaAtual = horaInicio;
            while (!horaAtual.isAfter(horaFim)) {
                boolean disponivel = isHorarioDisponivel(profissionalId, data, horaAtual, null);
                horarios.add(new HorarioDisponivelDTO(horaAtual, disponivel));
                horaAtual = horaAtual.plusMinutes(intervalo);
            }
        }
        
        return horarios;
    }
    
    private boolean isHorarioDisponivel(Long profissionalId, LocalDate data, LocalTime hora, Long servicoId) {
        return isHorarioDisponivel(profissionalId, data, hora, servicoId, null);
    }
    
    private boolean isHorarioDisponivel(Long profissionalId, LocalDate data, LocalTime hora, 
                                       Long servicoId, Long agendamentoIdExcluir) {
        List<Agendamento> agendamentosExistentes = agendamentoRepository
                .findAgendadosByProfissionalIdAndData(profissionalId, data);
        
        // Filtrar o agendamento que está sendo editado
        if (agendamentoIdExcluir != null) {
            agendamentosExistentes = agendamentosExistentes.stream()
                    .filter(a -> !a.getId().equals(agendamentoIdExcluir))
                    .collect(Collectors.toList());
        }
        
        // Obter duração do serviço
        int duracaoServico = 30; // padrão
        if (servicoId != null) {
            Optional<Servico> servico = servicoRepository.findById(servicoId);
            if (servico.isPresent()) {
                duracaoServico = servico.get().getDuracaoEmMinutos();
            }
        }
        
        // Verificar conflitos
        LocalTime horaFim = hora.plusMinutes(duracaoServico);
        
        for (Agendamento agendamento : agendamentosExistentes) {
            LocalTime inicioExistente = agendamento.getHora();
            LocalTime fimExistente = inicioExistente.plusMinutes(agendamento.getServico().getDuracaoEmMinutos());
            
            // Verificar se há sobreposição
            if (!(horaFim.isBefore(inicioExistente) || hora.isAfter(fimExistente))) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean isHorarioDisponivelRecurso(Long recursoId, LocalDate data, LocalTime hora, 
                                              Long servicoId, Long agendamentoIdExcluir) {
        List<Agendamento> agendamentosExistentes = agendamentoRepository
                .findAgendadosByRecursoIdAndData(recursoId, data);
        
        // Filtrar o agendamento que está sendo editado
        if (agendamentoIdExcluir != null) {
            agendamentosExistentes = agendamentosExistentes.stream()
                    .filter(a -> !a.getId().equals(agendamentoIdExcluir))
                    .collect(Collectors.toList());
        }
        
        // Obter duração do serviço
        int duracaoServico = 30; // padrão
        if (servicoId != null) {
            Optional<Servico> servico = servicoRepository.findById(servicoId);
            if (servico.isPresent()) {
                duracaoServico = servico.get().getDuracaoEmMinutos();
            }
        }
        
        // Verificar conflitos
        LocalTime horaFim = hora.plusMinutes(duracaoServico);
        
        for (Agendamento agendamento : agendamentosExistentes) {
            LocalTime inicioExistente = agendamento.getHora();
            LocalTime fimExistente = inicioExistente.plusMinutes(agendamento.getServico().getDuracaoEmMinutos());
            
            // Verificar se há sobreposição
            if (!(horaFim.isBefore(inicioExistente) || hora.isAfter(fimExistente))) {
                return false;
            }
        }
        
        return true;
    }
    
    private AgendamentoDTO converterParaDTO(Agendamento agendamento) {
        AgendamentoDTO dto = new AgendamentoDTO(
                agendamento.getId(),
                agendamento.getCliente().getId(),
                agendamento.getProfissional() != null ? agendamento.getProfissional().getId() : null,
                agendamento.getServico().getId(),
                agendamento.getData(),
                agendamento.getHora(),
                agendamento.getStatus().name()
        );
        
        // Adicionar informações adicionais
        dto.setClienteNome(agendamento.getCliente().getNome());
        dto.setClienteTelefone(agendamento.getCliente().getTelefone());
        
        if (agendamento.getProfissional() != null) {
            dto.setProfissionalNome(agendamento.getProfissional().getNome());
        } else if (agendamento.getRecurso() != null) {
            dto.setProfissionalNome(agendamento.getRecurso().getNome());
        }
        
        dto.setServicoNome(agendamento.getServico().getNome());
        dto.setServicoPreco(agendamento.getServico().getPreco().toString());
        
        return dto;
    }
    
    private Agendamento converterParaEntidade(AgendamentoDTO agendamentoDTO) {
        Cliente cliente;
        
        // Se tem nomeCliente, criar um novo cliente
        if (agendamentoDTO.getNomeCliente() != null && !agendamentoDTO.getNomeCliente().trim().isEmpty()) {
            cliente = new Cliente();
            cliente.setNome(agendamentoDTO.getNomeCliente().trim());
            cliente.setEmpresaId(agendamentoDTO.getEmpresaId());
            // Definir valores padrão para campos obrigatórios
            cliente.setTelefone("Não informado");
            cliente.setEmail("cliente@temp.com");
            // Salvar o novo cliente
            cliente = clienteRepository.save(cliente);
        } else {
            // Buscar cliente existente
            cliente = clienteRepository.findById(agendamentoDTO.getClienteId())
                    .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        }
        
        Profissional profissional = null;
        Recurso recurso = null;
        
        if (agendamentoDTO.getProfissionalId() != null) {
            profissional = profissionalRepository.findById(agendamentoDTO.getProfissionalId())
                    .orElseThrow(() -> new RuntimeException("Profissional não encontrado"));
        } else if (agendamentoDTO.getRecursoId() != null) {
            recurso = recursoRepository.findById(agendamentoDTO.getRecursoId())
                    .orElseThrow(() -> new RuntimeException("Recurso não encontrado"));
        } else {
            throw new RuntimeException("Profissional ou recurso deve ser informado");
        }
        
        Servico servico = servicoRepository.findById(agendamentoDTO.getServicoId())
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado"));
        
        Agendamento agendamento;
        if (profissional != null) {
            agendamento = new Agendamento(
                    cliente,
                    profissional,
                    servico,
                    agendamentoDTO.getData(),
                    agendamentoDTO.getHora()
            );
        } else {
            agendamento = new Agendamento(
                    cliente,
                    recurso,
                    servico,
                    agendamentoDTO.getData(),
                    agendamentoDTO.getHora()
            );
        }
        
        agendamento.setId(agendamentoDTO.getId());
        if (agendamentoDTO.getStatus() != null) {
            agendamento.setStatus(Agendamento.StatusAgendamento.valueOf(agendamentoDTO.getStatus()));
        }
        
        // Definir empresaId baseado no cliente
        if (cliente.getEmpresaId() != null) {
            agendamento.setEmpresaId(cliente.getEmpresaId());
        }
        
        return agendamento;
    }
}
