package com.example.sistema.service;

import com.example.sistema.dto.ApiDtos.AuthResponse;
import com.example.sistema.dto.ApiDtos.CadastroRequest;
import com.example.sistema.dto.ApiDtos.LoginRequest;
import com.example.sistema.dto.ApiDtos.UsuarioPerfil;
import com.example.sistema.model.TokenRevogado;
import com.example.sistema.model.Usuario;
import com.example.sistema.repository.TokenRevogadoRepository;
import com.example.sistema.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarioRepository;
    private final TokenRevogadoRepository tokenRevogadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final long expiracaoSegundos;

    public AutenticacaoService(UsuarioRepository usuarioRepository,
                               TokenRevogadoRepository tokenRevogadoRepository,
                               PasswordEncoder passwordEncoder,
                               AuthenticationManager authenticationManager,
                               JwtEncoder jwtEncoder,
                               @Value("${security.jwt.expiration-seconds:3600}") long expiracaoSegundos) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRevogadoRepository = tokenRevogadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.expiracaoSegundos = expiracaoSegundos;
    }

    @Transactional
    public AuthResponse cadastrar(CadastroRequest cadastro) {
        String email = normalizarEmail(cadastro.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailDuplicadoException("Este e-mail já possui uma conta.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(cadastro.nome().trim());
        usuario.setEmail(email);
        usuario.setIdade(cadastro.idade());
        usuario.setSenhaHash(passwordEncoder.encode(cadastro.senha()));
        usuario = usuarioRepository.save(usuario);
        return criarToken(usuario);
    }

    public AuthResponse entrar(LoginRequest login) {
        String email = normalizarEmail(login.email());
        Authentication autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, login.senha()));
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
        return criarToken(usuario);
    }

    @Transactional
    public void sair(String tokenId, Instant expiraEm) {
        tokenRevogadoRepository.deleteByExpiraEmBefore(Instant.now());
        tokenRevogadoRepository.save(new TokenRevogado(tokenId, expiraEm));
    }

    private AuthResponse criarToken(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expiracao = agora.plus(expiracaoSegundos, ChronoUnit.SECONDS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("checkin-plus")
                .issuedAt(agora)
                .expiresAt(expiracao)
                .subject(usuario.getEmail())
                .id(UUID.randomUUID().toString())
                .claim("uid", usuario.getId())
                .claim("superUsuario", usuario.isSuperUsuario())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthResponse(token, "Bearer", expiracaoSegundos, UsuarioPerfil.de(usuario));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
