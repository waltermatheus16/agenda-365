package br.com.agendamento.dto;

import br.com.agendamento.model.Agendamento;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class AgendamentoDTO {
    
    private Long id;
    
    private Long clienteId;
    
    private Long profissionalId;
    
    private Long recursoId;
    
    @NotNull(message = "Serviço é obrigatório")
    private Long servicoId;
    
    @NotNull(message = "Data é obrigatória")
    private LocalDate data;
    
    @NotNull(message = "Hora é obrigatória")
    private LocalTime hora;
    
    private String status;
    
    // Campos adicionais para exibição
    private String clienteNome;
    private String clienteTelefone;
    private String profissionalNome;
    private String servicoNome;
    private String servicoPreco;
    
    private Long empresaId;
    
    private String nomeCliente;
    
    private String tipoCliente;
    
    // Construtores
    public AgendamentoDTO() {}
    
    public AgendamentoDTO(Long id, Long clienteId, Long profissionalId, Long servicoId, 
                         LocalDate data, LocalTime hora, String status) {
        this.id = id;
        this.clienteId = clienteId;
        this.profissionalId = profissionalId;
        this.servicoId = servicoId;
        this.data = data;
        this.hora = hora;
        this.status = status;
    }
    
    public AgendamentoDTO(Long clienteId, Long profissionalId, Long servicoId, 
                         LocalDate data, LocalTime hora) {
        this.clienteId = clienteId;
        this.profissionalId = profissionalId;
        this.servicoId = servicoId;
        this.data = data;
        this.hora = hora;
        this.status = Agendamento.StatusAgendamento.AGENDADO.name();
    }
    
    // Getters e Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getClienteId() {
        return clienteId;
    }
    
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }
    
    public Long getProfissionalId() {
        return profissionalId;
    }
    
    public void setProfissionalId(Long profissionalId) {
        this.profissionalId = profissionalId;
    }
    
    public Long getRecursoId() {
        return recursoId;
    }
    
    public void setRecursoId(Long recursoId) {
        this.recursoId = recursoId;
    }
    
    public Long getServicoId() {
        return servicoId;
    }
    
    public void setServicoId(Long servicoId) {
        this.servicoId = servicoId;
    }
    
    public LocalDate getData() {
        return data;
    }
    
    public void setData(LocalDate data) {
        this.data = data;
    }
    
    public LocalTime getHora() {
        return hora;
    }
    
    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getClienteNome() {
        return clienteNome;
    }
    
    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }
    
    public String getClienteTelefone() {
        return clienteTelefone;
    }
    
    public void setClienteTelefone(String clienteTelefone) {
        this.clienteTelefone = clienteTelefone;
    }
    
    public String getProfissionalNome() {
        return profissionalNome;
    }
    
    public void setProfissionalNome(String profissionalNome) {
        this.profissionalNome = profissionalNome;
    }
    
    public String getServicoNome() {
        return servicoNome;
    }
    
    public void setServicoNome(String servicoNome) {
        this.servicoNome = servicoNome;
    }
    
    public String getServicoPreco() {
        return servicoPreco;
    }
    
    public void setServicoPreco(String servicoPreco) {
        this.servicoPreco = servicoPreco;
    }
    
    public Long getEmpresaId() {
        return empresaId;
    }
    
    public void setEmpresaId(Long empresaId) {
        this.empresaId = empresaId;
    }
    
    public String getNomeCliente() {
        return nomeCliente;
    }
    
    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }
    
    public String getTipoCliente() {
        return tipoCliente;
    }
    
    public void setTipoCliente(String tipoCliente) {
        this.tipoCliente = tipoCliente;
    }
    
    @Override
    public String toString() {
        return "AgendamentoDTO{" +
                "id=" + id +
                ", clienteId=" + clienteId +
                ", profissionalId=" + profissionalId +
                ", recursoId=" + recursoId +
                ", servicoId=" + servicoId +
                ", data=" + data +
                ", hora=" + hora +
                ", status='" + status + '\'' +
                ", tipoCliente='" + tipoCliente + '\'' +
                ", nomeCliente='" + nomeCliente + '\'' +
                ", empresaId=" + empresaId +
                '}';
    }
}
