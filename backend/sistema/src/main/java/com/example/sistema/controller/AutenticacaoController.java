package com.example.sistema.controller;

import com.example.sistema.dto.ApiDtos.AuthResponse;
import com.example.sistema.dto.ApiDtos.CadastroRequest;
import com.example.sistema.dto.ApiDtos.LoginRequest;
import com.example.sistema.dto.ApiDtos.UsuarioPerfil;
import com.example.sistema.repository.UsuarioRepository;
import com.example.sistema.service.AutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {
    private final AutenticacaoService autenticacaoService;
    private final UsuarioRepository usuarioRepository;

    public AutenticacaoController(AutenticacaoService autenticacaoService, UsuarioRepository usuarioRepository) {
        this.autenticacaoService = autenticacaoService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> cadastrar(@Valid @RequestBody CadastroRequest cadastro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autenticacaoService.cadastrar(cadastro));
    }

    @PostMapping("/login")
    public ResponseEntity<?> entrar(@Valid @RequestBody LoginRequest login) {
        try {
            return ResponseEntity.ok(autenticacaoService.entrar(login));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "E-mail ou senha incorretos."));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioPerfil> usuarioAtual(@AuthenticationPrincipal Jwt token) {
        return usuarioRepository.findByEmailIgnoreCase(token.getSubject())
                .map(UsuarioPerfil::de)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> sair(@AuthenticationPrincipal Jwt token) {
        Instant expiracao = token.getExpiresAt();
        autenticacaoService.sair(token.getId(), expiracao == null ? Instant.now() : expiracao);
        return ResponseEntity.noContent().build();
    }
}
