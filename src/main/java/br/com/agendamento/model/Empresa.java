package br.com.agendamento.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "empresas")
public class Empresa {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Nome da empresa é obrigatório")
    @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres")
    private String nome;
    
    @NotBlank(message = "CNPJ é obrigatório")
    @Size(min = 14, max = 18, message = "CNPJ deve ter entre 14 e 18 caracteres")
    @Column(unique = true)
    private String cnpj;
    
    private String telefone;
    
    private String endereco;
    
    private String cidade;
    
    private String estado;
    
    private String cep;
    
    private String descricao;
    
    // Horários de funcionamento
    @Column(name = "hora_abertura")
    private LocalTime horaAbertura;
    
    @Column(name = "hora_fechamento")
    private LocalTime horaFechamento;
    
    @Column(name = "intervalo_minutos")
    private int intervaloMinutos = 30; // Intervalo padrão de 30 minutos
    
    @Column(name = "tipo_negocio")
    private String tipoNegocio; // BARBEARIA, QUADRA, CLINICA, SALAO, etc.
    
    private boolean ativa = true;
    
    // Construtores
    public Empresa() {}
    
    public Empresa(String nome, String cnpj) {
        this.nome = nome;
        this.cnpj = cnpj;
        // Horários padrão: 8:00 às 18:00
        this.horaAbertura = LocalTime.of(8, 0);
        this.horaFechamento = LocalTime.of(18, 0);
        this.intervaloMinutos = 30;
    }
    
    public Empresa(String nome, String cnpj, LocalTime horaAbertura, LocalTime horaFechamento, int intervaloMinutos) {
        this.nome = nome;
        this.cnpj = cnpj;
        this.horaAbertura = horaAbertura;
        this.horaFechamento = horaFechamento;
        this.intervaloMinutos = intervaloMinutos;
    }
    
    // Getters e Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getCnpj() {
        return cnpj;
    }
    
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }
    
    public String getTelefone() {
        return telefone;
    }
    
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
    
    public String getEndereco() {
        return endereco;
    }
    
    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }
    
    public String getCidade() {
        return cidade;
    }
    
    public void setCidade(String cidade) {
        this.cidade = cidade;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getCep() {
        return cep;
    }
    
    public void setCep(String cep) {
        this.cep = cep;
    }
    
    public String getDescricao() {
        return descricao;
    }
    
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    
    public boolean isAtiva() {
        return ativa;
    }
    
    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }
    
    // Getters e Setters para horários
    public LocalTime getHoraAbertura() {
        return horaAbertura != null ? horaAbertura : LocalTime.of(8, 0);
    }
    
    public void setHoraAbertura(LocalTime horaAbertura) {
        this.horaAbertura = horaAbertura;
    }
    
    public LocalTime getHoraFechamento() {
        return horaFechamento != null ? horaFechamento : LocalTime.of(18, 0);
    }
    
    public void setHoraFechamento(LocalTime horaFechamento) {
        this.horaFechamento = horaFechamento;
    }
    
    public int getIntervaloMinutos() {
        return intervaloMinutos > 0 ? intervaloMinutos : 30;
    }
    
    public void setIntervaloMinutos(int intervaloMinutos) {
        this.intervaloMinutos = intervaloMinutos;
    }
    
    public String getTipoNegocio() {
        return tipoNegocio;
    }
    
    public void setTipoNegocio(String tipoNegocio) {
        this.tipoNegocio = tipoNegocio;
    }
    
    // Método para obter o nome do recurso baseado no tipo de negócio
    public String getNomeRecurso() {
        String tipo = getTipoNegocio();
        if (tipo == null) {
            return "Profissional";
        }
        switch (tipo) {
            case "QUADRA":
                return "Quadra";
            case "CLINICA":
                return "Consultório";
            case "SALAO":
                return "Cadeira";
            case "SPA":
                return "Sala";
            case "ACADEMIA":
                return "Equipamento";
            default:
                return "Profissional";
        }
    }
    
    // Método para obter o nome plural do recurso
    public String getNomeRecursoPlural() {
        String tipo = getTipoNegocio();
        if (tipo == null) {
            return "Profissionais";
        }
        switch (tipo) {
            case "QUADRA":
                return "Quadras";
            case "CLINICA":
                return "Consultórios";
            case "SALAO":
                return "Cadeiras";
            case "SPA":
                return "Salas";
            case "ACADEMIA":
                return "Equipamentos";
            default:
                return "Profissionais";
        }
    }
    
    // Método para gerar horários baseado na configuração da empresa
    public List<LocalTime> gerarHorarios() {
        List<LocalTime> horarios = new ArrayList<>();
        LocalTime horaAtual = getHoraAbertura();
        LocalTime horaFim = getHoraFechamento();
        
        // Debug detalhado
        System.out.println("=== DEBUG GERAR HORÁRIOS ===");
        System.out.println("Hora Abertura (getHoraAbertura): " + getHoraAbertura());
        System.out.println("Hora Fechamento (getHoraFechamento): " + getHoraFechamento());
        System.out.println("Intervalo Minutos (getIntervaloMinutos): " + getIntervaloMinutos());
        System.out.println("Hora Atual (variável): " + horaAtual);
        System.out.println("Hora Fim (variável): " + horaFim);
        
        // Calcular quantos horários devem ser gerados
        long minutosEntreHoras = java.time.Duration.between(horaAtual, horaFim).toMinutes();
        int numeroHorarios = (int) (minutosEntreHoras / getIntervaloMinutos()) + 1;
        
        System.out.println("Minutos entre abertura e fechamento: " + minutosEntreHoras);
        System.out.println("Número de horários a gerar: " + numeroHorarios);
        
        // Proteção contra loop infinito
        int maxIteracoes = Math.min(1000, numeroHorarios + 10); // Máximo de 1000 horários ou número calculado + margem
        int iteracao = 0;
        
        while (iteracao < numeroHorarios && iteracao < maxIteracoes) {
            horarios.add(horaAtual);
            System.out.println("Adicionando horário: " + horaAtual + " (iteração " + iteracao + "/" + numeroHorarios + ")");
            
            // Avançar para o próximo horário
            horaAtual = horaAtual.plusMinutes(getIntervaloMinutos());
            iteracao++;
        }
        
        if (iteracao >= maxIteracoes) {
            System.err.println("❌ ERRO: Loop infinito detectado! Parando em " + maxIteracoes + " iterações");
        }
        
        System.out.println("Total de horários gerados: " + horarios.size());
        System.out.println("Total de iterações: " + iteracao);
        System.out.println("Horários: " + horarios);
        return horarios;
    }
}
