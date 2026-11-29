package com.example.sistema.repository;

import com.example.sistema.model.Inscricao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
    boolean existsByUsuarioIdAndEventoId(Long usuarioId, Long eventoId);
    long countByEventoId(Long eventoId);
    List<Inscricao> findByEventoIdOrderByDataInscricaoAsc(Long eventoId);
    List<Inscricao> findByUsuarioIdOrderByDataInscricaoDesc(Long usuarioId);
    Optional<Inscricao> findByIdAndUsuarioId(Long inscricaoId, Long usuarioId);
    boolean existsByEventoId(Long eventoId);
}
