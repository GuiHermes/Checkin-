package com.example.sistema.config;

import com.example.sistema.service.EventoService;
import com.example.sistema.service.MigracaoParticipantesService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MigracaoVagasEventos {
    @Bean
    ApplicationRunner migrarDadosLegados(EventoService eventoService,
                                         MigracaoParticipantesService migracaoParticipantesService) {
        return args -> {
            eventoService.migrarVagasDosEventosExistentes();
            migracaoParticipantesService.migrarParticipantesExistentes();
        };
    }
}
