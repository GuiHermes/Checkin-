package com.example.sistema.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class TokenRevogado {
    @Id
    @Column(length = 80)
    private String tokenId;

    @Column(nullable = false)
    private Instant expiraEm;

    public TokenRevogado() {}
    public TokenRevogado(String tokenId, Instant expiraEm) {
        this.tokenId = tokenId;
        this.expiraEm = expiraEm;
    }
    public String getTokenId() { return tokenId; }
    public void setTokenId(String tokenId) { this.tokenId = tokenId; }
    public Instant getExpiraEm() { return expiraEm; }
    public void setExpiraEm(Instant expiraEm) { this.expiraEm = expiraEm; }
}
