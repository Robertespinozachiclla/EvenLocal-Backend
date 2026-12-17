package com.reservas.eventspace.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CriteriaRepositoryTests {

    @Autowired
    private RepositoryLocal repositoryLocal;

    @Autowired
    private RepositoryReserva repositoryReserva;

    @Autowired
    private RepositoryBloqueoHorario repositoryBloqueoHorario;

    @Autowired
    private RepositoryResena repositoryResena;

    @Test
    void criteriaQueriesExecuteAndReturnNoMatchesForUnknownIds() {
        String unknownId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        assertThat(repositoryLocal.findByEstado("CRITERIA_TEST_NO_MATCH")).isEmpty();
        assertThat(repositoryLocal.findByIdUsuario(unknownId)).isEmpty();
        assertThat(repositoryLocal.buscarParaReservar(unknownId)).isEmpty();

        assertThat(repositoryReserva.findByParentUsuario_IdUsuario(unknownId)).isEmpty();
        assertThat(repositoryReserva.findByIdUsuario(unknownId)).isEmpty();
        assertThat(repositoryReserva.findByParentLocalIdUsuario(unknownId)).isEmpty();
        assertThat(repositoryReserva.findByEstadoAndFechaExpiracionBefore("CRITERIA_TEST_NO_MATCH", now)).isEmpty();
        assertThat(repositoryReserva.findByEstadoAndFechaFinBefore("CRITERIA_TEST_NO_MATCH", now)).isEmpty();
        assertThat(repositoryReserva.existeCruce(
                unknownId, now, now.plusHours(1), List.of("CRITERIA_TEST_NO_MATCH"))).isFalse();

        assertThat(repositoryBloqueoHorario.findByIdLocal(unknownId)).isEmpty();
        assertThat(repositoryBloqueoHorario.existeCruce(unknownId, now, now.plusHours(1))).isFalse();

        assertThat(repositoryResena.existsByIdReserva(unknownId)).isFalse();
        assertThat(repositoryResena.findByParentReservaIdLocalAndVisibleTrue(unknownId)).isEmpty();
    }
}
