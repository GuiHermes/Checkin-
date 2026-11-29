package com.example.sistema.repository;

import com.example.sistema.model.Participante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParticipanteRepository extends JpaRepository<Participante, Long> {
    List<Participante> findByEventoId(Long eventoId);
    long countByEventoId(Long eventoId);
    boolean existsByEmailIgnoreCaseAndEventoId(String email, Long eventoId);
    boolean existsByEventoId(Long eventoId);
    void deleteByEventoId(Long eventoId);
}
