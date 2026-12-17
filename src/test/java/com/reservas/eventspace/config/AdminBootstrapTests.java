package com.reservas.eventspace.config;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.staticdata.EnumRole;

class AdminBootstrapTests {
    private static final String EMAIL = "admin@example.com";
    private static final String PASSWORD = "new-secure-password";

    @Test
    void resetsPasswordOnlyForTheConfiguredAdministrator() {
        RepositoryUsuario repository = mock(RepositoryUsuario.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        EntityUsuario administrator = new EntityUsuario();
        administrator.setCorreo(EMAIL);
        administrator.setRol(EnumRole.ADMINISTRADOR.getCode());
        when(repository.findByCorreo(EMAIL)).thenReturn(Optional.of(administrator));
        AdminBootstrap bootstrap = createBootstrap(repository, encoder, true);

        bootstrap.run(mock(ApplicationArguments.class));

        assertTrue(encoder.matches(PASSWORD, administrator.getContrasena()));
        verify(repository).save(administrator);
        verify(repository, never()).existsByRol(EnumRole.ADMINISTRADOR.getCode());
    }

    @Test
    void refusesToResetANonAdministratorAccount() {
        RepositoryUsuario repository = mock(RepositoryUsuario.class);
        EntityUsuario user = new EntityUsuario();
        user.setCorreo(EMAIL);
        user.setRol(EnumRole.CLIENTE.getCode());
        when(repository.findByCorreo(EMAIL)).thenReturn(Optional.of(user));
        AdminBootstrap bootstrap = createBootstrap(repository, new BCryptPasswordEncoder(), true);

        assertThrows(IllegalStateException.class, () -> bootstrap.run(mock(ApplicationArguments.class)));
        verify(repository, never()).save(user);
    }

    private AdminBootstrap createBootstrap(
            RepositoryUsuario repository,
            BCryptPasswordEncoder encoder,
            boolean resetPassword) {
        return new AdminBootstrap(
            repository,
            encoder,
            true,
            EMAIL,
            PASSWORD,
            "Administrador",
            "Sistema",
            resetPassword);
    }
}
