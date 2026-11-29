package com.example.sistema.service;

import com.example.sistema.model.Inscricao;
import com.example.sistema.model.MigracaoConcluida;
import com.example.sistema.model.Participante;
import com.example.sistema.model.Usuario;
import com.example.sistema.repository.InscricaoRepository;
import com.example.sistema.repository.MigracaoConcluidaRepository;
import com.example.sistema.repository.ParticipanteRepository;
import com.example.sistema.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class MigracaoParticipantesService {
    private final ParticipanteRepository participanteRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscricaoRepository inscricaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final MigracaoConcluidaRepository migracaoRepository;

    public MigracaoParticipantesService(ParticipanteRepository participanteRepository,
                                       UsuarioRepository usuarioRepository,
                                       InscricaoRepository inscricaoRepository,
                                       PasswordEncoder passwordEncoder,
                                       MigracaoConcluidaRepository migracaoRepository) {
        this.participanteRepository = participanteRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.migracaoRepository = migracaoRepository;
    }

    @Transactional
    public void migrarParticipantesExistentes() {
        String nomeMigracao = "participantes-para-usuarios-inscricoes-v1";
        if (migracaoRepository.existsById(nomeMigracao)) return;

        for (Participante legado : participanteRepository.findAll()) {
            if (legado.getEmail() == null || legado.getEmail().isBlank()
                    || legado.getNome() == null || legado.getNome().isBlank()
                    || legado.getEvento() == null) {
                throw new IllegalStateException("Registro legado inválido; ID " + legado.getId()
                        + ". A migração foi cancelada sem apagar os dados existentes.");
            }
            String email = legado.getEmail().trim().toLowerCase(Locale.ROOT);
            Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
                Usuario novoUsuario = new Usuario();
                novoUsuario.setNome(legado.getNome());
                novoUsuario.setEmail(email);
                novoUsuario.setIdade(legado.getIdade());
                String hash = legado.getSenhaHash();
                novoUsuario.setSenhaHash(hash == null || hash.isBlank()
                        ? passwordEncoder.encode(UUID.randomUUID().toString())
                        : hash);
                return usuarioRepository.saveAndFlush(novoUsuario);
            });

            Long eventoId = legado.getEvento().getId();
            if (!inscricaoRepository.existsByUsuarioIdAndEventoId(usuario.getId(), eventoId)) {
                Inscricao inscricao = new Inscricao();
                inscricao.setUsuario(usuario);
                inscricao.setEvento(legado.getEvento());
                inscricao.setDataInscricao(legado.getDataConfirmacao() == null
                        ? LocalDateTime.now() : legado.getDataConfirmacao());
                inscricaoRepository.save(inscricao);
            }
        }
        migracaoRepository.save(new MigracaoConcluida(nomeMigracao, java.time.Instant.now()));
    }
}
