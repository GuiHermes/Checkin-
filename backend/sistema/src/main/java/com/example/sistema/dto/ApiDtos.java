package com.example.sistema.dto;

import com.example.sistema.model.Evento;
import com.example.sistema.model.Inscricao;
import com.example.sistema.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class ApiDtos {
    private ApiDtos() {}

    public record CadastroRequest(
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 100) String senha,
            @Min(0) Integer idade) {}

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 100) String senha) {}

    public record UsuarioResumo(Long id, String nome) {
        public static UsuarioResumo de(Usuario usuario) {
            return new UsuarioResumo(usuario.getId(), usuario.getNome());
        }
    }

    public record UsuarioPerfil(Long id, String nome, String email, Integer idade, boolean superUsuario) {
        public static UsuarioPerfil de(Usuario usuario) {
            return new UsuarioPerfil(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getIdade(),
                    usuario.isSuperUsuario());
        }
    }

    public record AuthResponse(String token, String tipo, long expiresIn, UsuarioPerfil usuario) {}

    public record EventoRequest(
            @NotBlank @Size(max = 150) String titulo,
            @Size(max = 2000) String descricao,
            @Min(0) Integer nParticipantes,
            @NotBlank @Size(max = 150) String orgEvento,
            @NotNull LocalDate data,
            LocalTime horario,
            @NotBlank @Size(max = 200) String local,
            Boolean maioresDeIdade) {}

    public record EventoResponse(
            Long id,
            String titulo,
            String descricao,
            Integer nParticipantes,
            String orgEvento,
            LocalDate data,
            LocalTime horario,
            String local,
            boolean maioresDeIdade,
            UsuarioResumo proprietario,
            long inscritos) {
        public static EventoResponse de(Evento evento, long inscritos) {
            return new EventoResponse(evento.getId(), evento.getTitulo(), evento.getDescricao(),
                    evento.getNParticipantes(), evento.getOrgEvento(), evento.getData(), evento.getHorario(),
                    evento.getLocal(), evento.isMaioresDeIdade(),
                    evento.getProprietario() == null ? null : UsuarioResumo.de(evento.getProprietario()), inscritos);
        }
    }

    public record InscricaoRequest(@NotNull Long eventoId) {}

    public record InscricaoResumo(Long id, Long eventoId, String tituloEvento,
                                  LocalDateTime dataInscricao) {
        public static InscricaoResumo de(Inscricao inscricao) {
            return new InscricaoResumo(inscricao.getId(), inscricao.getEvento().getId(),
                    inscricao.getEvento().getTitulo(), inscricao.getDataInscricao());
        }
    }

    public record ParticipanteInscrito(Long inscricaoId, Long usuarioId, String nome,
                                       String email, Integer idade, LocalDateTime dataInscricao) {
        public static ParticipanteInscrito de(Inscricao inscricao) {
            Usuario usuario = inscricao.getUsuario();
            return new ParticipanteInscrito(inscricao.getId(), usuario.getId(), usuario.getNome(),
                    usuario.getEmail(), usuario.getIdade(), inscricao.getDataInscricao());
        }
    }
}
