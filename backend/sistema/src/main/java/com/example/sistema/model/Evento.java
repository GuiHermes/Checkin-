
package com.example.sistema.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 150)
    private String titulo;

    @Column(length = 2000)
    private String descricao;

    // Vagas disponiveis; o valor informado no cadastro inicia a capacidade do evento.
    @Min(0)
    private Integer nParticipantes;

    //organiazcodr do eenventoo 
    @NotBlank
    @Size(max = 150)
    private String orgEvento;

    @NotNull
    private LocalDate data;

    private LocalTime horario;

    @NotBlank
    @Size(max = 200)
    private String local;

    private Boolean maioresDeIdade = false;

    @JsonIgnore
    @Column(name = "capacidade_total")
    private Integer capacidadeTotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietario_id")
    private Usuario proprietario;

    
    public Evento() {
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Integer getNParticipantes() {
        return nParticipantes;
    }

    public void setNParticipantes(Integer nParticipantes) {
        this.nParticipantes = nParticipantes;
    }

    public String getOrgEvento() {
        return orgEvento;
    }

    public void setOrgEvento(String orgEvento) {
        this.orgEvento = orgEvento;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() { return horario; }
    public void setHorario(LocalTime horario) { this.horario = horario; }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public boolean isMaioresDeIdade() {
        return Boolean.TRUE.equals(maioresDeIdade);
    }

    public void setMaioresDeIdade(boolean maioresDeIdade) {
        this.maioresDeIdade = maioresDeIdade;
    }

    public Integer getCapacidadeTotal() {
        return capacidadeTotal;
    }

    public void setCapacidadeTotal(Integer capacidadeTotal) {
        this.capacidadeTotal = capacidadeTotal;
    }

    public Usuario getProprietario() { return proprietario; }
    public void setProprietario(Usuario proprietario) { this.proprietario = proprietario; }
}
