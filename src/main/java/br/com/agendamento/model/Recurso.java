package br.com.agendamento.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "recurso")
public class Recurso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Nome é obrigatório")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;
    
    @Column(name = "tipo_quadra", length = 50)
    private String tipoQuadra;
    
    @Column(name = "descricao", length = 500)
    private String descricao;
    
    @Column(name = "capacidade")
    private Integer capacidade;
    
    @NotNull(message = "Status é obrigatório")
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;
    
    @Column(name = "empresa_id")
    private Long empresaId;
    
    // Construtores
    public Recurso() {}
    
    public Recurso(String nome, String tipoQuadra, String descricao, Integer capacidade, Long empresaId) {
        this.nome = nome;
        this.tipoQuadra = tipoQuadra;
        this.descricao = descricao;
        this.capacidade = capacidade;
        this.empresaId = empresaId;
        this.ativo = true;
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
    
    public String getTipoQuadra() {
        return tipoQuadra;
    }
    
    public void setTipoQuadra(String tipoQuadra) {
        this.tipoQuadra = tipoQuadra;
    }
    
    public String getDescricao() {
        return descricao;
    }
    
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    
    public Integer getCapacidade() {
        return capacidade;
    }
    
    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }
    
    public Boolean getAtivo() {
        return ativo;
    }
    
    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
    
    public Long getEmpresaId() {
        return empresaId;
    }
    
    public void setEmpresaId(Long empresaId) {
        this.empresaId = empresaId;
    }
}
