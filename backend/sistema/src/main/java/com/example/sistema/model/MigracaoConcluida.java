package com.example.sistema.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "migracao_concluida")
public class MigracaoConcluida {
    @Id
    private String nome;
    private Instant concluidaEm;

    public MigracaoConcluida() {}
    public MigracaoConcluida(String nome, Instant concluidaEm) {
        this.nome = nome;
        this.concluidaEm = concluidaEm;
    }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Instant getConcluidaEm() { return concluidaEm; }
    public void setConcluidaEm(Instant concluidaEm) { this.concluidaEm = concluidaEm; }
}
