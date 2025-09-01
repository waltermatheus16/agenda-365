package br.com.agendamento.dto;

import java.time.LocalTime;

public class HorarioDisponivelDTO {
    
    private LocalTime hora;
    private boolean disponivel;
    private String motivoIndisponivel;
    
    // Construtores
    public HorarioDisponivelDTO() {}
    
    public HorarioDisponivelDTO(LocalTime hora, boolean disponivel) {
        this.hora = hora;
        this.disponivel = disponivel;
    }
    
    public HorarioDisponivelDTO(LocalTime hora, boolean disponivel, String motivoIndisponivel) {
        this.hora = hora;
        this.disponivel = disponivel;
        this.motivoIndisponivel = motivoIndisponivel;
    }
    
    // Getters e Setters
    public LocalTime getHora() {
        return hora;
    }
    
    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
    
    public boolean isDisponivel() {
        return disponivel;
    }
    
    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }
    
    public String getMotivoIndisponivel() {
        return motivoIndisponivel;
    }
    
    public void setMotivoIndisponivel(String motivoIndisponivel) {
        this.motivoIndisponivel = motivoIndisponivel;
    }
}
