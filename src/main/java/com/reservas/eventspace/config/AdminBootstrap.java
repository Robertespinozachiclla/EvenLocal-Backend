package com.reservas.eventspace.config;

import java.util.Locale;

import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.staticdata.EnumRole;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;

@Component 
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrap.class);

    private final RepositoryUsuario repoUsuario;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String correo;
    private final String contrasena;
    private final String nombres;
    private final String apellidos;
    private final boolean resetPassword;

    public AdminBootstrap(
        RepositoryUsuario repoUsuario,
        PasswordEncoder passwordEncoder,
        @Value("${app.bootstrap-admin.enabled:false}") boolean enabled,
        @Value("${app.bootstrap-admin.email:}") String correo,
        @Value("${app.bootstrap-admin.password:}") String contrasena,
        @Value("${app.bootstrap-admin.first-name:Administrador}") String nombres,
        @Value("${app.bootstrap-admin.sur-name:Sistema}") String apellidos,
        @Value("${app.bootstrap-admin.reset-password:false}") boolean resetPassword
    ) {
        this.repoUsuario = repoUsuario;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.correo = correo;
        this.contrasena = contrasena;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.resetPassword = resetPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if(!this.enabled || this.correo.isBlank() || this.contrasena.isBlank()) {
            return;
        }

        String correoNormalizado = this.correo.trim().toLowerCase(Locale.ROOT);

        if (this.resetPassword) {
            EntityUsuario administrator = this.repoUsuario.findByCorreo(correoNormalizado)
                .orElseThrow(() -> new IllegalStateException(
                    "No se puede restablecer la contraseña: la cuenta indicada no existe."));
            if (!EnumRole.ADMINISTRADOR.getCode().equals(administrator.getRol())) {
                throw new IllegalStateException(
                    "No se puede restablecer la contraseña: la cuenta indicada no es administradora.");
            }

            administrator.setContrasena(this.passwordEncoder.encode(this.contrasena));
            administrator.setUpdatedAt(LocalDateTime.now(ZoneId.of("America/Lima")));
            this.repoUsuario.save(administrator);
            LOGGER.warn("Contraseña del administrador {} restablecida.", correoNormalizado);
            return;
        }

        if(this.repoUsuario.existsByRol(EnumRole.ADMINISTRADOR.getCode())) {
            return;
        }

        if(this.repoUsuario.existsByCorreo(correoNormalizado)) {
            LOGGER.warn("No se creó el administrador: el correo {} ya está registrado.", correoNormalizado);
            return;
        }

        EntityUsuario entity = new EntityUsuario();
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Lima"));

        entity.setIdUsuario(UUID.randomUUID().toString());
        entity.setNombre(this.nombres);
        entity.setApellido(this.apellidos);
        entity.setCorreo(correoNormalizado);
        entity.setContrasena(this.passwordEncoder.encode(this.contrasena));
        entity.setRol(EnumRole.ADMINISTRADOR.getCode());
        entity.setEstado(true);
        entity.setCreatedAt(ahora);
        entity.setUpdatedAt(ahora);

        this.repoUsuario.save(entity);

        LOGGER.warn("Administrador inicial creado ({}). Desactive app.bootstrap-admin.enabled en produccion.", entity.getCorreo());
    }
}
