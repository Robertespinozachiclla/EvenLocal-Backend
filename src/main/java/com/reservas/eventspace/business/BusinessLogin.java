package com.reservas.eventspace.business;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import com.reservas.eventspace.dto.request.RequestLogin;
import com.reservas.eventspace.dto.response.ResponseLogin;
import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessLogin {
    private final RepositoryUsuario repoUsuario;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final BusinessUsuario businessUsuario;

    public BusinessLogin(RepositoryUsuario repoUsuario, PasswordEncoder passwordEncoder,
            JwtService jwtService, BusinessUsuario businessUsuario) {
        this.repoUsuario = repoUsuario;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.businessUsuario = businessUsuario;
    }

    @Transactional(readOnly = true)
    public ResponseLogin ingresar(RequestLogin request) {
        String correo = request.getCorreo().trim().toLowerCase(Locale.ROOT);
        EntityUsuario usuario = repoUsuario.findByCorreo(correo).orElse(null);

        // El mismo mensaje en ambos casos, para no revelar qué correos existen
        if (usuario == null
                || request.getContrasena().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(request.getContrasena(), usuario.getContrasena())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta está desactivada");
        }

        ResponseLogin response = new ResponseLogin();
        response.setToken(jwtService.generarToken(usuario.getIdUsuario()));
        response.setUsuario(businessUsuario.obtener(usuario.getIdUsuario()));
        return response;
    }
}