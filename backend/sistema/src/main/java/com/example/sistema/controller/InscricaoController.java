package com.example.sistema.controller;

import com.example.sistema.dto.ApiDtos.InscricaoResumo;
import com.example.sistema.dto.ApiDtos.ParticipanteInscrito;
import com.example.sistema.service.InscricaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class InscricaoController {
    private final InscricaoService inscricaoService;

    public InscricaoController(InscricaoService inscricaoService) { this.inscricaoService = inscricaoService; }

    @PostMapping("/api/eventos/{eventoId}/inscricoes")
    public ResponseEntity<InscricaoResumo> inscrever(@PathVariable Long eventoId,
                                                      @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.status(201).body(inscricaoService.inscrever(eventoId, token.getSubject()));
    }

    @GetMapping("/api/eventos/{eventoId}/inscricoes")
    public List<ParticipanteInscrito> listarParticipantes(@PathVariable Long eventoId,
                                                           @AuthenticationPrincipal Jwt token) {
        return inscricaoService.listarDoEvento(eventoId, token.getSubject(), eSuperUsuario(token));
    }

    @GetMapping("/api/inscricoes/minhas")
    public List<InscricaoResumo> listarMinhas(@AuthenticationPrincipal Jwt token) {
        return inscricaoService.listarMinhas(token.getSubject());
    }

    @DeleteMapping("/api/inscricoes/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        inscricaoService.cancelar(id, token.getSubject(), eSuperUsuario(token));
        return ResponseEntity.noContent().build();
    }

    private boolean eSuperUsuario(Jwt token) {
        return Boolean.TRUE.equals(token.getClaim("superUsuario"));
    }
}
