package com.example.sistema.service;

import com.example.sistema.dto.ApiDtos.EventoRequest;
import com.example.sistema.dto.ApiDtos.EventoResponse;
import com.example.sistema.model.Evento;
import com.example.sistema.model.Usuario;
import com.example.sistema.repository.EventoRepository;
import com.example.sistema.repository.InscricaoRepository;
import com.example.sistema.repository.ParticipanteRepository;
import com.example.sistema.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class EventoService {
    private final EventoRepository eventoRepository;
    private final ParticipanteRepository participanteLegadoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final UsuarioRepository usuarioRepository;

    public EventoService(EventoRepository eventoRepository,
                         ParticipanteRepository participanteLegadoRepository,
                         InscricaoRepository inscricaoRepository,
                         UsuarioRepository usuarioRepository) {
        this.eventoRepository = eventoRepository;
        this.participanteLegadoRepository = participanteLegadoRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> listarEventos() {
        return eventoRepository.findAll().stream()
                .map(evento -> EventoResponse.de(evento, inscricaoRepository.countByEventoId(evento.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse buscarEvento(Long id) {
        Evento evento = eventoRepository.findById(id).orElse(null);
        return evento == null ? null : EventoResponse.de(evento, inscricaoRepository.countByEventoId(id));
    }

    @Transactional
    public EventoResponse criarEvento(EventoRequest dados, String emailProprietario) {
        Usuario proprietario = usuarioRepository.findByEmailIgnoreCase(normalizarEmail(emailProprietario))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        Evento evento = new Evento();
        aplicarDados(evento, dados);
        evento.setProprietario(proprietario);
        evento.setCapacidadeTotal(dados.nParticipantes());
        evento = eventoRepository.save(evento);
        return EventoResponse.de(evento, 0);
    }

    @Transactional
    public EventoResponse atualizarEvento(Long id, EventoRequest dados, String emailUsuario, boolean superUsuario) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
        verificarProprietario(evento, emailUsuario, superUsuario);
        aplicarDados(evento, dados);
        Integer total = dados.nParticipantes() == null ? null
                : dados.nParticipantes() + Math.toIntExact(inscricaoRepository.countByEventoId(id));
        evento.setCapacidadeTotal(total);
        evento = eventoRepository.save(evento);
        return EventoResponse.de(evento, inscricaoRepository.countByEventoId(id));
    }

    @Transactional
    public void excluirEvento(Long id, String emailUsuario, boolean superUsuario) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
        verificarProprietario(evento, emailUsuario, superUsuario);
        if (inscricaoRepository.existsByEventoId(id)) {
            throw new ConflitoException("Remova as inscrições antes de excluir o evento.");
        }
        participanteLegadoRepository.deleteByEventoId(id);
        eventoRepository.delete(evento);
    }

    @Transactional
    public void migrarVagasDosEventosExistentes() {
        for (Evento evento : eventoRepository.findAll()) {
            if (evento.getCapacidadeTotal() == null && evento.getNParticipantes() != null) {
                int capacidade = evento.getNParticipantes();
                long inscritos = participanteLegadoRepository.countByEventoId(evento.getId());
                evento.setCapacidadeTotal(capacidade);
                evento.setNParticipantes((int) Math.max(0, capacidade - inscritos));
                eventoRepository.save(evento);
            }
        }
    }

    public void verificarProprietario(Evento evento, String emailUsuario, boolean superUsuario) {
        if (!superUsuario && (evento.getProprietario() == null
                || !evento.getProprietario().getEmail().equalsIgnoreCase(normalizarEmail(emailUsuario)))) {
            throw new PermissaoNegadaException("Somente o proprietário pode gerenciar este evento.");
        }
    }

    private void aplicarDados(Evento evento, EventoRequest dados) {
        evento.setTitulo(dados.titulo().trim());
        evento.setDescricao(dados.descricao());
        evento.setNParticipantes(dados.nParticipantes());
        evento.setOrgEvento(dados.orgEvento().trim());
        evento.setData(dados.data());
        evento.setHorario(dados.horario());
        evento.setLocal(dados.local().trim());
        evento.setMaioresDeIdade(Boolean.TRUE.equals(dados.maioresDeIdade()));
    }

    private String normalizarEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
