package com.example.sistema;

import com.example.sistema.model.Usuario;
import com.example.sistema.model.Evento;
import com.example.sistema.model.Participante;
import com.example.sistema.repository.EventoRepository;
import com.example.sistema.repository.InscricaoRepository;
import com.example.sistema.repository.MigracaoConcluidaRepository;
import com.example.sistema.repository.ParticipanteRepository;
import com.example.sistema.repository.TokenRevogadoRepository;
import com.example.sistema.repository.UsuarioRepository;
import com.example.sistema.service.MigracaoParticipantesService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutenticacaoPermissoesIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired EventoRepository eventoRepository;
    @Autowired InscricaoRepository inscricaoRepository;
    @Autowired ParticipanteRepository participanteLegadoRepository;
    @Autowired TokenRevogadoRepository tokenRevogadoRepository;
    @Autowired MigracaoConcluidaRepository migracaoRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired MigracaoParticipantesService migracaoParticipantesService;

    @BeforeEach
    void limparBanco() {
        inscricaoRepository.deleteAllInBatch();
        participanteLegadoRepository.deleteAllInBatch();
        eventoRepository.deleteAllInBatch();
        usuarioRepository.deleteAllInBatch();
        tokenRevogadoRepository.deleteAllInBatch();
        migracaoRepository.deleteAllInBatch();
    }

    @Test
    void cadastroLoginCredenciaisInvalidasELogout() throws Exception {
        MvcResult registro = mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nome", "Guilherme", "email", "guilherme@example.com",
                                "senha", "senha-segura-123", "idade", 25))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.email").value("guilherme@example.com"))
                .andExpect(jsonPath("$.usuario.senhaHash").doesNotExist())
                .andReturn();

        String token = body(registro).get("token").asText();
        Usuario salvo = usuarioRepository.findByEmailIgnoreCase("guilherme@example.com").orElseThrow();
        assertNotEquals("senha-segura-123", salvo.getSenhaHash());
        assertTrue(passwordEncoder.matches("senha-segura-123", salvo.getSenhaHash()));

        mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nome", "Duplicado", "email", "GUILHERME@example.com", "senha", "senha-segura-123"))))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "guilherme@example.com", "senha", "senha-errada"))))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "guilherme@example.com", "senha", "senha-segura-123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Guilherme"));

        mvc.perform(post("/api/auth/logout").header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void somenteProprietarioGerenciaEventoEInscricoesLimitamVagas() throws Exception {
        String dono = cadastrarEObterToken("Dono", "dono@example.com", 30);
        String membro = cadastrarEObterToken("Membro", "membro@example.com", 22);
        String estranho = cadastrarEObterToken("Estranho", "estranho@example.com", 25);

        mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON).content(eventoJson()))
                .andExpect(status().isUnauthorized());

        MvcResult eventoCriado = mvc.perform(post("/api/eventos")
                        .header("Authorization", bearer(dono))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventoJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.proprietario.nome").value("Dono"))
                .andExpect(jsonPath("$.nParticipantes").value(1))
                .andReturn();
        long eventoId = body(eventoCriado).get("id").asLong();

        mvc.perform(put("/api/eventos/{id}", eventoId)
                        .header("Authorization", bearer(membro))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventoJson()))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/eventos/{id}", eventoId)
                        .header("Authorization", bearer(dono))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventoJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Evento de teste"));

        MvcResult inscricao = mvc.perform(post("/api/eventos/{id}/inscricoes", eventoId)
                        .header("Authorization", bearer(membro)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventoId").value(eventoId))
                .andReturn();
        long inscricaoId = body(inscricao).get("id").asLong();

        mvc.perform(get("/api/eventos/{id}", eventoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nParticipantes").value(0))
                .andExpect(jsonPath("$.inscritos").value(1));

        mvc.perform(post("/api/eventos/{id}/inscricoes", eventoId)
                        .header("Authorization", bearer(membro)))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/eventos/{id}/inscricoes", eventoId)
                        .header("Authorization", bearer(dono)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("membro@example.com"));
        mvc.perform(get("/api/eventos/{id}/inscricoes", eventoId)
                        .header("Authorization", bearer(membro)))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/eventos/{id}", eventoId)
                        .header("Authorization", bearer(dono)))
                .andExpect(status().isConflict());

        mvc.perform(delete("/api/inscricoes/{id}", inscricaoId)
                        .header("Authorization", bearer(estranho)))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/inscricoes/{id}", inscricaoId)
                        .header("Authorization", bearer(membro)))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/eventos/{id}", eventoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nParticipantes").value(1));

        MvcResult novaInscricao = mvc.perform(post("/api/eventos/{id}/inscricoes", eventoId)
                        .header("Authorization", bearer(membro)))
                .andExpect(status().isCreated()).andReturn();
        long novaInscricaoId = body(novaInscricao).get("id").asLong();

        mvc.perform(delete("/api/inscricoes/{id}", novaInscricaoId)
                        .header("Authorization", bearer(dono)))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/eventos/{id}", eventoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nParticipantes").value(1));

        mvc.perform(delete("/api/eventos/{id}", eventoId)
                        .header("Authorization", bearer(membro)))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/eventos/{id}", eventoId)
                        .header("Authorization", bearer(dono)))
                .andExpect(status().isNoContent());
    }

    @Test
    void eventoAdultoRejeitaUsuarioSemIdadeSuficiente() throws Exception {
        String dono = cadastrarEObterToken("Dono", "dono-adulto@example.com", 32);
        String menor = cadastrarEObterToken("Menor", "menor@example.com", 17);
        String adulto = cadastrarEObterToken("Adulto", "adulto@example.com", 18);
        String dadosAdulto = json(Map.of("titulo", "Evento 18+", "orgEvento", "Dono",
                "nParticipantes", 2, "data", "2026-12-15", "local", "Online", "maioresDeIdade", true));
        MvcResult criado = mvc.perform(post("/api/eventos").header("Authorization", bearer(dono))
                        .contentType(MediaType.APPLICATION_JSON).content(dadosAdulto))
                .andExpect(status().isCreated()).andReturn();
        long eventoId = body(criado).get("id").asLong();

        mvc.perform(post("/api/eventos/{id}/inscricoes", eventoId).header("Authorization", bearer(menor)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/eventos/{id}/inscricoes", eventoId).header("Authorization", bearer(adulto)))
                .andExpect(status().isCreated());
    }

    @Test
    void migracaoPreservaHashesEInscricoesLegadasSemDuplicarDados() {
        Evento evento = new Evento();
        evento.setTitulo("Legado");
        evento.setOrgEvento("Equipe antiga");
        evento.setData(java.time.LocalDate.of(2026, 12, 15));
        evento.setLocal("Online");
        evento.setNParticipantes(5);
        evento = eventoRepository.save(evento);

        String hashAntigo = passwordEncoder.encode("senha-legada-123");
        Participante legado = new Participante();
        legado.setNome("Guilherme");
        legado.setEmail("Guilherme@example.com");
        legado.setIdade(25);
        legado.setSenhaHash(hashAntigo);
        legado.setEvento(evento);
        participanteLegadoRepository.save(legado);

        migracaoParticipantesService.migrarParticipantesExistentes();
        migracaoParticipantesService.migrarParticipantesExistentes();

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase("guilherme@example.com").orElseThrow();
        assertTrue(passwordEncoder.matches("senha-legada-123", usuario.getSenhaHash()));
        assertEquals(1, inscricaoRepository.countByEventoId(evento.getId()));
        assertEquals(1, participanteLegadoRepository.count());
    }

    private String cadastrarEObterToken(String nome, String email, int idade) throws Exception {
        MvcResult resultado = mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nome", nome, "email", email, "senha", "senha-segura-123", "idade", idade))))
                .andExpect(status().isCreated()).andReturn();
        return body(resultado).get("token").asText();
    }

    private String eventoJson() throws Exception {
        return json(Map.of("titulo", "Evento de teste", "descricao", "Descrição do evento",
                "nParticipantes", 1, "orgEvento", "Equipe", "data", "2026-12-15",
                "horario", "18:30:00", "local", "Online", "maioresDeIdade", false));
    }

    private String json(Object objeto) throws Exception { return mapper.writeValueAsString(objeto); }
    private JsonNode body(MvcResult resultado) throws Exception { return mapper.readTree(resultado.getResponse().getContentAsString()); }
    private String bearer(String token) { return "Bearer " + token; }
}
