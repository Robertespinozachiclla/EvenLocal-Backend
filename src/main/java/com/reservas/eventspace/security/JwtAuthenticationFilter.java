package com.reservas.eventspace.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositoryUsuario;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Revisa el token de cada petición e identifica al usuario. */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final RepositoryUsuario repoUsuario;

    public JwtAuthenticationFilter(JwtService jwtService, RepositoryUsuario repoUsuario) {
        this.jwtService = jwtService;
        this.repoUsuario = repoUsuario;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String idUsuario = this.jwtService.obtenerIdUsuario(header.substring(7));

            if (idUsuario != null) {
                EntityUsuario usuario = this.repoUsuario.findById(idUsuario).orElse(null);

                // El rol y el estado se leen de la base de datos en cada petición
                if (usuario != null && Boolean.TRUE.equals(usuario.getEstado())) {
                    var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol()));
                    var authentication = new UsernamePasswordAuthenticationToken(idUsuario, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}