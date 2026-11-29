package com.example.sistema.controller;

import com.example.sistema.dto.ApiDtos.EventoRequest;
import com.example.sistema.dto.ApiDtos.EventoResponse;
import com.example.sistema.service.EventoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {
    private final EventoService eventoService;

    public EventoController(EventoService eventoService) { this.eventoService = eventoService; }

    @GetMapping
    public List<EventoResponse> listarEventos() { return eventoService.listarEventos(); }

    @GetMapping("/{id}")
    public ResponseEntity<EventoResponse> buscarEvento(@PathVariable Long id) {
        EventoResponse evento = eventoService.buscarEvento(id);
        return evento == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(evento);
    }

    @PostMapping
    public ResponseEntity<EventoResponse> criarEvento(@Valid @RequestBody EventoRequest dados,
                                                       @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.status(201).body(eventoService.criarEvento(dados, token.getSubject()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventoResponse> atualizarEvento(@PathVariable Long id,
                                                           @Valid @RequestBody EventoRequest dados,
                                                           @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(eventoService.atualizarEvento(id, dados, token.getSubject(), eSuperUsuario(token)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirEvento(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        eventoService.excluirEvento(id, token.getSubject(), eSuperUsuario(token));
        return ResponseEntity.noContent().build();
    }

    private boolean eSuperUsuario(Jwt token) {
        return Boolean.TRUE.equals(token.getClaim("superUsuario"));
    }
}
