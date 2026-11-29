package com.example.sistema.service;

import com.example.sistema.dto.ApiDtos.InscricaoResumo;
import com.example.sistema.dto.ApiDtos.ParticipanteInscrito;
import com.example.sistema.model.Evento;
import com.example.sistema.model.Inscricao;
import com.example.sistema.model.Usuario;
import com.example.sistema.repository.EventoRepository;
import com.example.sistema.repository.InscricaoRepository;
import com.example.sistema.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class InscricaoService {
    private final InscricaoRepository inscricaoRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            EventoRepository eventoRepository,
                            UsuarioRepository usuarioRepository) {
        this.inscricaoRepository = inscricaoRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public InscricaoResumo inscrever(Long eventoId, String emailUsuario) {
        Evento evento = eventoRepository.findByIdParaAtualizacao(eventoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
        Usuario usuario = buscarUsuario(emailUsuario);
        if (inscricaoRepository.existsByUsuarioIdAndEventoId(usuario.getId(), eventoId)) {
            throw new EmailDuplicadoException("Você já está inscrito neste evento.");
        }
        if (evento.isMaioresDeIdade() && (usuario.getIdade() == null || usuario.getIdade() < 18)) {
            throw new RegraNegocioException("Este evento exige idade mínima de 18 anos no perfil.");
        }
        if (evento.getNParticipantes() != null && evento.getNParticipantes() <= 0) {
            throw new VagasEsgotadasException("Este evento não tem mais vagas disponíveis.");
        }

        if (evento.getNParticipantes() != null) {
            evento.setNParticipantes(evento.getNParticipantes() - 1);
            eventoRepository.save(evento);
        }
        Inscricao inscricao = new Inscricao();
        inscricao.setEvento(evento);
        inscricao.setUsuario(usuario);
        inscricao.setDataInscricao(LocalDateTime.now());
        return InscricaoResumo.de(inscricaoRepository.save(inscricao));
    }

    @Transactional(readOnly = true)
    public List<ParticipanteInscrito> listarDoEvento(Long eventoId, String emailUsuario, boolean superUsuario) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
        verificarProprietario(evento, emailUsuario, superUsuario);
        return inscricaoRepository.findByEventoIdOrderByDataInscricaoAsc(eventoId)
                .stream().map(ParticipanteInscrito::de).toList();
    }

    @Transactional(readOnly = true)
    public List<InscricaoResumo> listarMinhas(String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);
        return inscricaoRepository.findByUsuarioIdOrderByDataInscricaoDesc(usuario.getId())
                .stream().map(InscricaoResumo::de).toList();
    }

    @Transactional
    public void cancelar(Long inscricaoId, String emailUsuario, boolean superUsuario) {
        Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada."));
        String email = normalizarEmail(emailUsuario);
        boolean eParticipante = inscricao.getUsuario().getEmail().equalsIgnoreCase(email);
        boolean eProprietario = inscricao.getEvento().getProprietario() != null
                && inscricao.getEvento().getProprietario().getEmail().equalsIgnoreCase(email);
        if (!superUsuario && !eParticipante && !eProprietario) {
            throw new PermissaoNegadaException("Você só pode cancelar sua inscrição ou, como proprietário, remover inscritos do seu evento.");
        }
        Evento evento = eventoRepository.findByIdParaAtualizacao(inscricao.getEvento().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
        inscricaoRepository.delete(inscricao);
        if (evento.getCapacidadeTotal() != null && evento.getNParticipantes() != null) {
            evento.setNParticipantes(Math.min(evento.getCapacidadeTotal(), evento.getNParticipantes() + 1));
            eventoRepository.save(evento);
        }
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmailIgnoreCase(normalizarEmail(email))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
    }

    private void verificarProprietario(Evento evento, String emailUsuario, boolean superUsuario) {
        if (!superUsuario && (evento.getProprietario() == null
                || !evento.getProprietario().getEmail().equalsIgnoreCase(normalizarEmail(emailUsuario))) {
            throw new PermissaoNegadaException("Somente o proprietário pode consultar os inscritos.");
        }
    }

    private String normalizarEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
