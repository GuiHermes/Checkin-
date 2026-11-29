package com.example.sistema.repository;

import com.example.sistema.model.TokenRevogado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface TokenRevogadoRepository extends JpaRepository<TokenRevogado, String> {
    void deleteByExpiraEmBefore(Instant instante);
}
