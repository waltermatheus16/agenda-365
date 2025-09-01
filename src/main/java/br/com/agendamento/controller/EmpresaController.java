package br.com.agendamento.controller;

import br.com.agendamento.service.AuthService;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.model.Empresa;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/dashboard/empresa")
public class EmpresaController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    @GetMapping("/config")
    @ResponseBody
    public Map<String, Object> getConfigEmpresa() {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            
            if (empresaId != null) {
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                
                Map<String, Object> config = new HashMap<>();
                if (empresa != null) {
                    config.put("horaAbertura", empresa.getHoraAbertura().toString());
                    config.put("horaFechamento", empresa.getHoraFechamento().toString());
                    config.put("intervaloMinutos", empresa.getIntervaloMinutos());
                    config.put("tipoNegocio", empresa.getTipoNegocio());
                    config.put("nomeRecurso", empresa.getNomeRecurso());
                    config.put("nomeRecursoPlural", empresa.getNomeRecursoPlural());
                    config.put("nomeEmpresa", empresa.getNome());
                } else {
                    // Valores padrão se empresa não encontrada
                    config.put("horaAbertura", "08:00");
                    config.put("horaFechamento", "18:00");
                    config.put("intervaloMinutos", 30);
                    config.put("tipoNegocio", "BARBEARIA");
                    config.put("nomeRecurso", "Profissional");
                    config.put("nomeRecursoPlural", "Profissionais");
                    config.put("nomeEmpresa", "Empresa não encontrada");
                }
                
                return config;
            } else {
                return criarMapErro("Usuário não autenticado ou empresa não encontrada");
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar configurações da empresa: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }
    
    @GetMapping("/horarios")
    @ResponseBody
    public Map<String, Object> getHorariosEmpresa() {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            
            if (empresaId != null) {
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                
                Map<String, Object> horarios = new HashMap<>();
                if (empresa != null) {
                    horarios.put("horaAbertura", empresa.getHoraAbertura().toString());
                    horarios.put("horaFechamento", empresa.getHoraFechamento().toString());
                    horarios.put("intervaloMinutos", empresa.getIntervaloMinutos());
                    horarios.put("nomeEmpresa", empresa.getNome());
                } else {
                    // Valores padrão se empresa não encontrada
                    horarios.put("horaAbertura", "08:00");
                    horarios.put("horaFechamento", "18:00");
                    horarios.put("intervaloMinutos", 30);
                    horarios.put("nomeEmpresa", "Empresa não encontrada");
                }
                
                return horarios;
            } else {
                return criarMapErro("Usuário não autenticado ou empresa não encontrada");
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar horários da empresa: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }
    
    @PostMapping("/horarios")
    @ResponseBody
    public Map<String, Object> salvarHorariosEmpresa(@RequestBody Map<String, Object> dados) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            
            if (empresaId != null) {
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                
                if (empresa != null) {
                    // Extrair dados do request
                    String horaAberturaStr = (String) dados.get("horaAbertura");
                    String horaFechamentoStr = (String) dados.get("horaFechamento");
                    Integer intervaloMinutos = (Integer) dados.get("intervaloMinutos");
                    String tipoNegocio = (String) dados.get("tipoNegocio");
                    
                    System.out.println("=== SALVANDO HORÁRIOS DA EMPRESA ===");
                    System.out.println("Empresa ID: " + empresaId);
                    System.out.println("Hora Abertura: " + horaAberturaStr);
                    System.out.println("Hora Fechamento: " + horaFechamentoStr);
                    System.out.println("Intervalo: " + intervaloMinutos + " minutos");
                    
                    // Validações
                    if (horaAberturaStr == null || horaFechamentoStr == null || intervaloMinutos == null) {
                        return criarMapErro("Todos os campos são obrigatórios");
                    }
                    
                    LocalTime horaAbertura = LocalTime.parse(horaAberturaStr);
                    LocalTime horaFechamento = LocalTime.parse(horaFechamentoStr);
                    
                    if (!horaAbertura.isBefore(horaFechamento)) {
                        return criarMapErro("A hora de abertura deve ser menor que a hora de fechamento");
                    }
                    
                    if (intervaloMinutos < 5 || intervaloMinutos > 120) {
                        return criarMapErro("O intervalo deve estar entre 5 e 120 minutos");
                    }
                    
                    // Atualizar empresa
                    empresa.setHoraAbertura(horaAbertura);
                    empresa.setHoraFechamento(horaFechamento);
                    empresa.setIntervaloMinutos(intervaloMinutos);
                    
                    // Atualizar tipo de negócio se fornecido
                    if (tipoNegocio != null && !tipoNegocio.trim().isEmpty()) {
                        empresa.setTipoNegocio(tipoNegocio.toUpperCase());
                        System.out.println("Tipo de Negócio: " + tipoNegocio);
                    }
                    
                    // Salvar no banco
                    empresa = empresaRepository.save(empresa);
                    
                    System.out.println("Horários salvos com sucesso para empresa: " + empresa.getNome());
                    
                    // Retornar dados atualizados
                    Map<String, Object> resultado = new HashMap<>();
                    resultado.put("success", true);
                    resultado.put("message", "Configurações salvas com sucesso");
                    resultado.put("horaAbertura", empresa.getHoraAbertura().toString());
                    resultado.put("horaFechamento", empresa.getHoraFechamento().toString());
                    resultado.put("intervaloMinutos", empresa.getIntervaloMinutos());
                    resultado.put("tipoNegocio", empresa.getTipoNegocio());
                    resultado.put("nomeRecurso", empresa.getNomeRecurso());
                    resultado.put("nomeRecursoPlural", empresa.getNomeRecursoPlural());
                    resultado.put("nomeEmpresa", empresa.getNome());
                    
                    return resultado;
                } else {
                    return criarMapErro("Empresa não encontrada");
                }
            } else {
                return criarMapErro("Usuário não autenticado ou empresa não encontrada");
            }
        } catch (Exception e) {
            System.err.println("Erro ao salvar horários da empresa: " + e.getMessage());
            e.printStackTrace();
            return criarMapErro("Erro interno: " + e.getMessage());
        }
    }
    
    // Método auxiliar para criar maps de erro
    private Map<String, Object> criarMapErro(String mensagem) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", false);
        map.put("error", mensagem);
        return map;
    }
}
